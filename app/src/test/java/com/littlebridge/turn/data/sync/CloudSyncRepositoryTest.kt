package com.littlebridge.turn.data.sync

import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.SyncSession
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sync integrity at the repository boundary (P0-6, P1-5/6, P2-10): serialized
 * operations, uid-aware dedupe, and "restore finished" before the synced-uid
 * flag is written. All I/O is faked so the ordering is deterministic.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CloudSyncRepositoryTest {
    private class FakeSession : SyncSession {
        private val _state = MutableStateFlow<AuthState>(AuthState.Anonymous("guest-uid"))
        override val state: StateFlow<AuthState> = _state.asStateFlow()
        var sdkUid: String? = "guest-uid"
        var unclaimedLocalData = false

        override fun hasUnclaimedLocalData(): Boolean = unclaimedLocalData

        override fun currentUid(): String? =
            when (val s = _state.value) {
                is AuthState.Anonymous -> s.uid
                is AuthState.Google -> s.uid
                AuthState.SignedOut -> null
            }

        override fun currentFirebaseUid(): String? = sdkUid

        fun signIn(uid: String) {
            sdkUid = uid
            _state.value = AuthState.Google(uid, null, null)
        }
    }

    private class FakeCloud : SyncCloudStore {
        val docs = mutableMapOf<String, MutableMap<String, SyncEntry>>()
        val pushes = mutableListOf<Triple<String, String, Map<String, SyncEntry>>>()
        var onFetch: (suspend (String, String) -> Unit)? = null
        var onPush: (suspend () -> Unit)? = null
        var failuresRemaining = 0
        var fetchCount = 0

        override suspend fun fetch(
            uid: String,
            store: String,
        ): Map<String, SyncEntry>? {
            fetchCount++
            onFetch?.invoke(uid, store)
            if (failuresRemaining > 0) {
                failuresRemaining--
                error("transient firestore failure")
            }
            return docs["$uid|$store"]?.toMap()
        }

        override suspend fun push(
            uid: String,
            store: String,
            entries: Map<String, SyncEntry>,
        ) {
            onPush?.invoke()
            pushes += Triple(uid, store, entries)
            val doc = docs.getOrPut("$uid|$store") { mutableMapOf() }
            doc.clear()
            doc.putAll(entries)
        }

        fun put(
            uid: String,
            store: String,
            vararg pairs: Pair<String, SyncEntry>,
        ) {
            docs.getOrPut("$uid|$store") { mutableMapOf() }.putAll(pairs)
        }
    }

    private class FakeLocal : SyncLocalStore {
        val data = mutableMapOf<String, MutableMap<String, SyncEntry>>()
        var onSnapshot: (suspend () -> Unit)? = null
        var onApply: (suspend () -> Unit)? = null
        var onApplyEntries: (suspend (String, Map<String, SyncEntry>, Boolean) -> Unit)? = null
        val applyLog = mutableListOf<Pair<String, Map<String, SyncEntry>>>()

        override suspend fun snapshot(store: String): Map<String, SyncEntry> {
            onSnapshot?.invoke()
            return data.getOrPut(store) { mutableMapOf() }.toMap()
        }

        override suspend fun apply(
            store: String,
            entries: Map<String, SyncEntry>,
            replaceAll: Boolean,
        ) {
            onApply?.invoke()
            onApplyEntries?.invoke(store, entries, replaceAll)
            applyLog += store to entries
            val target = data.getOrPut(store) { mutableMapOf() }
            if (replaceAll) target.clear()
            target.putAll(entries)
        }

        fun put(
            store: String,
            vararg pairs: Pair<String, SyncEntry>,
        ) {
            data.getOrPut(store) { mutableMapOf() }.putAll(pairs)
        }
    }

    private class FakeSyncedUid(
        initial: String = "",
    ) : SyncedUidStore {
        private val _flow = MutableStateFlow(initial)
        override val cloudSyncedUid: Flow<String> = _flow.asStateFlow()
        val written = mutableListOf<String>()

        override suspend fun setCloudSyncedUid(uid: String) {
            written += uid
            _flow.value = uid
        }
    }

    private class FakeFingerprints : SyncFingerprintStore {
        val values = mutableMapOf<String, String>()

        override suspend fun get(
            uid: String,
            store: String,
        ): String? = values["$uid|$store"]

        override suspend fun set(
            uid: String,
            store: String,
            fingerprint: String,
        ) {
            values["$uid|$store"] = fingerprint
        }
    }

    private class Fixture(
        val session: FakeSession = FakeSession(),
        val cloud: FakeCloud = FakeCloud(),
        val local: FakeLocal = FakeLocal(),
        val syncedUid: FakeSyncedUid = FakeSyncedUid(),
        val fingerprints: FakeFingerprints = FakeFingerprints(),
    ) {
        fun repository(
            scope: CoroutineScope,
            retryDelays: List<Long> = listOf(0L),
            overrideFingerprints: FakeFingerprints = fingerprints,
        ) = CloudSyncRepository(
            session = session,
            analytics = null,
            scope = scope,
            cloud = cloud,
            local = local,
            syncedUid = syncedUid,
            fingerprints = overrideFingerprints,
            retryDelays = retryDelays,
        )
    }

    @Test
    fun uidChangeResetsDedupeCache() =
        runTest {
            val f = Fixture()
            f.local.put(MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            f.session.signIn("uid-a")
            val repo = f.repository(backgroundScope)
            f.syncedUid.setCloudSyncedUid("uid-a")

            repo.syncOnBackground()
            assertEquals(1, f.cloud.pushes.count { it.first == "uid-a" })
            assertTrue(f.fingerprints.values.containsKey("uid-a|${MergeEngine.STORE_PROGRESS}"))

            // Same local fingerprint, different account: a fresh push is required.
            f.syncedUid.setCloudSyncedUid("uid-b")
            f.session.signIn("uid-b")
            repo.syncOnBackground()

            assertEquals(1, f.cloud.pushes.count { it.first == "uid-b" })
            assertTrue(f.fingerprints.values.containsKey("uid-b|${MergeEngine.STORE_PROGRESS}"))
            assertEquals(1, f.fingerprints.values.count { it.key.startsWith("uid-a|") })
        }

    @Test
    fun restoreAwaitedBeforeSyncedFlag() =
        runTest {
            val f = Fixture()
            f.cloud.put("google-uid", MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            val gate = CompletableDeferred<Unit>()
            f.cloud.onFetch = { _, _ -> gate.await() }
            val repo = f.repository(backgroundScope)

            f.session.signIn("google-uid")
            runCurrent()

            assertTrue(f.syncedUid.written.isEmpty())
            assertTrue(repo.status.value is SyncStatus.Syncing)

            gate.complete(Unit)
            runCurrent()

            assertEquals(listOf("google-uid"), f.syncedUid.written)
            assertTrue(repo.status.value is SyncStatus.Synced)
        }

    @Test
    fun restoreRetriesThenMarksSynced() =
        runTest {
            val f = Fixture()
            f.cloud.failuresRemaining = 2
            val repo = f.repository(backgroundScope, retryDelays = listOf(0L, 0L, 0L))

            val ok = repo.restoreFromCloud()

            assertTrue(ok)
            assertTrue(repo.status.value is SyncStatus.Synced)
            // Two failed fetches, then one complete successful pass.
            assertEquals(2 + MergeEngine.SYNCED_STORES.size, f.cloud.fetchCount)
        }

    @Test
    fun concurrentRestoreAndPushSerialized() =
        runTest {
            val f = Fixture()
            // Same epoch, but a local-only key: the push side must actually
            // write to the cloud, not be deduped away by the restore.
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "level_001_stars" to SyncEntry.ofInt(3),
                "local_only_stars" to SyncEntry.ofInt(5),
            )
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "level_001_stars" to SyncEntry.ofInt(1),
            )
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            var active = 0
            var maxActive = 0
            var touched = 0

            suspend fun enter() {
                active++
                if (active > maxActive) maxActive = active
                touched++
                delay(5)
            }

            fun exit() {
                active--
            }
            // Instrument both sides of the boundary: a mutex that guarded
            // only cloud calls (or only restore) would fail this assertion.
            val touch: suspend () -> Unit = {
                enter()
                exit()
            }
            f.cloud.onFetch = { _, _ -> touch() }
            f.cloud.onPush = { touch() }
            f.local.onSnapshot = { touch() }
            f.local.onApply = { touch() }
            val repo = f.repository(backgroundScope)

            // Start the push first so it performs a real cloud.push while the
            // concurrent restore waits for the same mutex.
            val push = launch { repo.syncOnBackground() }
            val restore = launch { repo.restoreFromCloud(thenPush = true) }
            push.join()
            restore.join()

            assertEquals(1, maxActive)
            assertTrue(touched >= 4)
            assertTrue(f.cloud.pushes.isNotEmpty())
            assertTrue(f.cloud.pushes.any { it.third.containsKey("local_only_stars") })
        }

    @Test
    fun higherEpochRestoreClearsTombstonedLocalKeys() =
        runTest {
            val f = Fixture()
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "level_001_stars" to SyncEntry.ofInt(3),
            )
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_002_stars" to SyncEntry.ofInt(1),
            )
            f.session.signIn("google-uid")
            val repo = f.repository(backgroundScope)

            assertTrue(repo.restoreFromCloud())

            val restored = f.local.data[MergeEngine.STORE_PROGRESS]!!
            assertEquals(2, restored[MergeEngine.RESET_EPOCH]!!.asInt())
            assertEquals(1, restored["level_002_stars"]!!.asInt())
            assertFalse(restored.containsKey("level_001_stars"))
        }

    @Test
    fun restoreUnionsCoinLedgerSoCloudCreditsSurvive() =
        runTest {
            val f = Fixture()
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                "coin_ledger" to SyncEntry.ofStringSet(setOf("level_001|1,2")),
                "coin_ledger_seeded" to SyncEntry.ofBoolean(true),
            )
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                "coin_ledger" to SyncEntry.ofStringSet(setOf("level_001|1,2", "level_002|3,4")),
                "coin_ledger_seeded" to SyncEntry.ofBoolean(true),
            )
            f.session.signIn("google-uid")
            val repo = f.repository(backgroundScope)

            assertTrue(repo.restoreFromCloud())

            val restored = f.local.data[MergeEngine.STORE_PROGRESS]!!
            assertEquals(
                setOf("level_001|1,2", "level_002|3,4"),
                restored["coin_ledger"]!!.asStringSet(),
            )
            assertTrue(restored["coin_ledger_seeded"]!!.asBoolean())
        }

    @Test
    fun pushRefusesToOverwriteNewerCloudEpoch() =
        runTest {
            val f = Fixture()
            // Device B still at epoch 1 with a fresh local best; device A has
            // already reset to epoch 2. A background push must not resurrect
            // the cleared progress by overwriting the newer cloud doc.
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "level_001_stars" to SyncEntry.ofInt(5),
            )
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_001_stars" to SyncEntry.ofInt(1),
            )
            f.syncedUid.setCloudSyncedUid("google-uid")
            f.session.signIn("google-uid")
            val repo = f.repository(backgroundScope)

            repo.syncOnBackground()

            assertTrue(f.cloud.pushes.isEmpty())
            assertEquals(
                1,
                f.cloud.docs["google-uid|${MergeEngine.STORE_PROGRESS}"]!!["level_001_stars"]!!.asInt(),
            )
            // The conflict path restores the newer epoch locally instead of
            // pushing the stale snapshot.
            assertEquals(2, f.local.data[MergeEngine.STORE_PROGRESS]!![MergeEngine.RESET_EPOCH]!!.asInt())
        }

    @Test
    fun migrationFailurePausesCloudWritesUntilSessionMatches() =
        runTest {
            val f = Fixture()
            f.local.put(MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            // Task 6 failure window: SDK is on the Google account while the
            // app still exposes the guest uid — writes to the guest doc would
            // be rejected, so sync pauses instead of issuing them.
            f.session.sdkUid = "google-uid"
            val repo = f.repository(backgroundScope)

            repo.syncOnBackground()

            assertTrue(f.cloud.pushes.isEmpty())
            assertTrue(f.syncedUid.written.isEmpty())

            f.syncedUid.setCloudSyncedUid("google-uid")
            f.session.signIn("google-uid")
            repo.syncOnBackground()

            assertEquals(1, f.cloud.pushes.size)
        }

    @Test
    fun migrationUsesHigherEpochAndNewUidFingerprint() =
        runTest {
            val f = Fixture()
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(5),
                "level_001_stars" to SyncEntry.ofInt(1),
            )
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_001_stars" to SyncEntry.ofInt(3),
                "level_002_stars" to SyncEntry.ofInt(3),
            )
            val repo = f.repository(backgroundScope)

            val ok = repo.migrateGuestToAccount("guest-uid", "google-uid")

            assertTrue(ok)
            val pushed = f.cloud.pushes.single { it.second == MergeEngine.STORE_PROGRESS }
            assertEquals("google-uid", pushed.first)
            assertEquals(5, pushed.third[MergeEngine.RESET_EPOCH]!!.asInt())
            assertEquals(1, pushed.third["level_001_stars"]!!.asInt())
            assertFalse(pushed.third.containsKey("level_002_stars"))
            assertTrue(f.fingerprints.values.containsKey("google-uid|${MergeEngine.STORE_PROGRESS}"))
            assertFalse(
                f.fingerprints.values.keys
                    .any { it.startsWith("guest-uid|") },
            )
        }

    @Test
    fun equalEpochPushMergesBothDevicesSnapshots() =
        runTest {
            val f = Fixture()
            f.session.signIn("shared-uid")
            f.syncedUid.setCloudSyncedUid("shared-uid")

            // Device A pushes its snapshot first.
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "device_a_stars" to SyncEntry.ofInt(3),
                "shared_stars" to SyncEntry.ofInt(2),
            )
            f.repository(backgroundScope).syncOnBackground()

            // Device B never restored: it has a disjoint key and a worse shared
            // best. Its equal-epoch push must merge, not erase device A's data.
            f.local.data[MergeEngine.STORE_PROGRESS]!!.clear()
            f.local.put(
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(1),
                "device_b_stars" to SyncEntry.ofInt(5),
                "shared_stars" to SyncEntry.ofInt(1),
            )
            f.repository(backgroundScope, overrideFingerprints = FakeFingerprints()).syncOnBackground()

            val cloud = f.cloud.docs["shared-uid|${MergeEngine.STORE_PROGRESS}"]!!
            assertEquals(3, cloud["device_a_stars"]!!.asInt())
            assertEquals(5, cloud["device_b_stars"]!!.asInt())
            assertEquals(2, cloud["shared_stars"]!!.asInt())
        }

    @Test
    fun throwingCloudDuringBackgroundPushBecomesError() =
        runTest {
            val f = Fixture()
            f.local.put(MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            f.cloud.onFetch = { _, _ -> error("offline") }
            val repo = f.repository(backgroundScope)

            repo.syncOnBackground() // must not throw into the app scope

            val status = repo.status.value
            assertTrue(status is SyncStatus.Error)
            assertEquals("offline", (status as SyncStatus.Error).message)
        }

    @Test
    fun throwingCloudDuringPostWinPushBecomesError() =
        runTest {
            val f = Fixture()
            f.local.put(MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            f.cloud.onFetch = { _, _ -> error("post-win offline") }
            val repo = f.repository(backgroundScope)

            repo.syncAfterWin()
            advanceTimeBy(30_000L)
            runCurrent()

            val status = repo.status.value
            assertTrue(status is SyncStatus.Error)
            assertEquals("post-win offline", (status as SyncStatus.Error).message)
        }

    @Test
    fun stagedRestoreAppliesResetEpochLast() =
        runTest {
            val f = Fixture()
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_002_stars" to SyncEntry.ofInt(1),
            )
            f.cloud.put("google-uid", MergeEngine.STORE_STATS, "total_turns" to SyncEntry.ofInt(9))
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            val repo = f.repository(backgroundScope)

            assertTrue(repo.restoreFromCloud())

            val last = f.local.applyLog.last()
            assertEquals(MergeEngine.STORE_PROGRESS, last.first)
            assertEquals(setOf(MergeEngine.RESET_EPOCH), last.second.keys)
            assertEquals(2, last.second[MergeEngine.RESET_EPOCH]!!.asInt())
        }

    @Test
    fun stagingFailureLeavesLocalUntouched() =
        runTest {
            val f = Fixture()
            f.cloud.put(
                "google-uid",
                MergeEngine.STORE_PROGRESS,
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_002_stars" to SyncEntry.ofInt(1),
            )
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            var fetches = 0
            f.cloud.onFetch = { _, _ ->
                fetches++
                if (fetches == 2) error("mid-pass failure")
            }
            val repo = f.repository(backgroundScope)

            assertFalse(repo.restoreFromCloud())

            assertTrue(f.local.applyLog.isEmpty())
            assertTrue(repo.status.value is SyncStatus.Error)
        }

    @Test
    fun unclaimedLocalDataBlocksPushRestorePushAndImport() =
        runTest {
            val f = Fixture()
            f.local.put(MergeEngine.STORE_PROGRESS, "level_001_stars" to SyncEntry.ofInt(3))
            f.session.signIn("google-uid")
            f.syncedUid.setCloudSyncedUid("google-uid")
            f.session.unclaimedLocalData = true
            val repo = f.repository(backgroundScope)

            repo.syncOnBackground()
            assertTrue(f.cloud.pushes.isEmpty())
            assertFalse(repo.migrateGuestToAccount("guest-uid", "google-uid"))

            f.cloud.put("google-uid", MergeEngine.STORE_PROGRESS, "level_002_stars" to SyncEntry.ofInt(1))
            assertTrue(repo.restoreFromCloud(thenPush = true))
            assertTrue(f.cloud.pushes.isEmpty())
        }
}
