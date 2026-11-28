package com.littlebridge.turn.data.sync

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GuestMigration
import com.littlebridge.turn.data.auth.SyncSession
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/** Cloud-sync state surfaced in Settings (BACKEND_TRACKER §7 C.4). */
sealed interface SyncStatus {
    data object Idle : SyncStatus

    data object Syncing : SyncStatus

    data class Synced(val atEpochMs: Long) : SyncStatus

    /** No usable session / backend not configured — sync is a no-op. */
    data object Offline : SyncStatus

    data class Error(val message: String) : SyncStatus
}

/** Firestore side of sync — injectable so ordering can be tested deterministically. */
internal interface SyncCloudStore {
    /** Null means the document does not exist (as opposed to an empty doc). */
    suspend fun fetch(
        uid: String,
        store: String,
    ): Map<String, SyncEntry>?

    suspend fun push(
        uid: String,
        store: String,
        entries: Map<String, SyncEntry>,
    )
}

/** Local DataStores side of sync; [replaceAll] applies a newer epoch's tombstones. */
internal interface SyncLocalStore {
    suspend fun snapshot(store: String): Map<String, SyncEntry>

    suspend fun apply(
        store: String,
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    )
}

/**
 * Cloud save / restore across the 7 syncable DataStores (BACKEND_TRACKER
 * §7 Phase C, tracker #2). One Firestore doc per store at
 * `users/{uid}/stores/{store}` holding a flat typed key/value map.
 *
 * Triggers: Google sign-in link (restore + push), app background
 * (TurnApplication observer), and post-win debounced writes. Everything is
 * guarded — with no backend configured the repository just reports
 * [SyncStatus.Offline] and the app remains fully local.
 *
 * All cloud/local operations are serialized by [syncMutex] (P1-5): a restore
 * and a push can never interleave and overwrite each other with a stale
 * snapshot. Merge policy lives in [MergeEngine] (pure, unit-tested): a restore
 * never loses a best, except that a higher reset epoch tombstones old data.
 */
class CloudSyncRepository internal constructor(
    private val session: SyncSession,
    private val analytics: Analytics?,
    private val scope: CoroutineScope,
    private val cloud: SyncCloudStore,
    private val local: SyncLocalStore,
    private val syncedUid: SyncedUidStore,
    private val fingerprints: SyncFingerprintStore,
    private val retryDelays: List<Long> = DEFAULT_RETRY_DELAYS,
) : GuestMigration {
    /** Production wiring; the injected constructor above is the test seam. */
    constructor(
        context: Context,
        authRepository: AuthRepository,
        analytics: Analytics,
        scope: CoroutineScope,
    ) : this(
        session = authRepository,
        analytics = analytics,
        scope = scope,
        cloud = FirestoreSyncCloudStore(),
        local = DataStoreSyncLocalStore(context),
        syncedUid = SettingsRepository(context),
        fingerprints = PreferencesSyncFingerprintStore(context),
    )

    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    /** One mutex for every cloud/local operation, regardless of store or trigger. */
    private val syncMutex = Mutex()
    private var postWinJob: Job? = null

    init {
        // Restore once per new Google account (§7 C.3): when the player links
        // Google on a fresh device, pull cloud → merge → apply → push back.
        // The flag is written only after this suspend call completes AND
        // succeeded (P0-6) — never before the restore has actually landed.
        scope.launch {
            session.state.collect { state ->
                if (state !is AuthState.Google) return@collect
                if (syncedUid.cloudSyncedUid.first() == state.uid) return@collect
                if (restoreFromCloud(thenPush = true)) {
                    syncedUid.setCloudSyncedUid(state.uid)
                }
            }
        }
    }

    /**
     * Carry the guest's local progress into an existing Google account before
     * the app switches uid (P0-5). Local snapshots are the authoritative guest
     * data; each store is best-merged with whatever the account already has in
     * the cloud so a second device's progress is never overwritten.
     *
     * Returns false (and leaves state untouched) if any store cannot be read
     * or written, so the caller can refuse the uid switch rather than orphan
     * the guest's progress.
     */
    override suspend fun migrateGuestToAccount(
        oldUid: String,
        newUid: String,
    ): Boolean {
        if (oldUid == newUid) return true
        return syncMutex.withLock {
            runCatching {
                for (store in MergeEngine.SYNCED_STORES) {
                    val guestSnapshot = local.snapshot(store)
                    if (guestSnapshot.isEmpty()) continue
                    val existing = cloud.fetch(newUid, store) ?: emptyMap()
                    val merged = MergeEngine.merge(store, guestSnapshot, existing)
                    pushLocked(newUid, store, merged)
                }
                log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "migration_success"))
                true
            }.getOrElse {
                Log.e(TAG, "migrateGuestToAccount: FAILED", it)
                record(it, "migrateGuestToAccount")
                log(AnalyticsEvents.CLOUD_SYNC_RESTORE, mapOf("result" to "migration_error"))
                false
            }
        }
    }

    /**
     * Called from the app-background observer (TurnApplication.onStop).
     * A queued post-win push is superseded by this pass: cancel it so the
     * seven DataStores are not snapshotted twice on backgrounding (audit
     * P1-10). Fingerprint dedupe in [pushLocked] still skips unchanged
     * stores, so this removes redundant reads without changing merge or
     * mutex semantics from Task 7.
     */
    suspend fun syncOnBackground() {
        postWinJob?.cancel()
        postWinJob = null
        pushAllStores()
    }

    /**
     * Called after a win (level/daily). Debounced: pushes at most once per
     * [POST_WIN_DEBOUNCE_MS] of quiet time so rapid wins batch into one write.
     */
    fun syncAfterWin() {
        postWinJob?.cancel()
        postWinJob =
            scope.launch {
                delay(POST_WIN_DEBOUNCE_MS)
                pushAllStores()
            }
    }

    /**
     * Manual "Restore from cloud" (Settings ACCOUNT) and post-link restore.
     * Bounded retry with backoff; returns true only when a full pass succeeded.
     */
    suspend fun restoreFromCloud(thenPush: Boolean = false): Boolean {
        var failure: Throwable? = null
        repeat(retryDelays.size) { attempt ->
            if (attempt > 0) delay(retryDelays[attempt - 1])
            val result = runCatching { restoreOnce(thenPush) }
            if (result.getOrDefault(false)) return true
            failure = result.exceptionOrNull() ?: failure
        }
        Log.e(TAG, "restoreFromCloud: FAILED after ${retryDelays.size} attempt(s)", failure)
        failure?.let { record(it, "restoreFromCloud") }
        log(
            AnalyticsEvents.CLOUD_SYNC_RESTORE,
            mapOf("result" to "error", "message" to (failure?.message ?: "restore failed")),
        )
        if (_status.value !is SyncStatus.Error) {
            _status.value = SyncStatus.Error(failure?.message ?: "Restore failed")
        }
        return false
    }

    /** One full restore pass, guarded by the global sync mutex. */
    private suspend fun restoreOnce(thenPush: Boolean): Boolean =
        syncMutex.withLock {
            val uid =
                session.currentUid()
                    ?: run {
                        offline("restore", "no_uid")
                        return@withLock false
                    }
            if (!sessionMatches(uid)) {
                offline("restore", "session_mismatch")
                return@withLock false
            }
            Log.i(TAG, "restoreFromCloud: uid=$uid, stores=${MergeEngine.SYNCED_STORES.toList()}")
            _status.value = SyncStatus.Syncing
            var totalEntries = 0
            for (store in MergeEngine.SYNCED_STORES) {
                val cloudEntries = cloud.fetch(uid, store) ?: continue
                val localEntries = local.snapshot(store)
                val merged = MergeEngine.merge(store, localEntries, cloudEntries)
                // A newer epoch means the incoming snapshot is the whole truth:
                // keys absent from it are tombstones and must be removed locally.
                val replaceAll = epochOf(cloudEntries) > epochOf(localEntries)
                local.apply(store, merged.withoutEpochFor(store), replaceAll)
                if (thenPush) pushLocked(uid, store, merged)
                totalEntries += merged.size
            }
            _status.value = SyncStatus.Synced(System.currentTimeMillis())
            Log.i(TAG, "restoreFromCloud: done — Synced ($totalEntries entries)")
            log(
                AnalyticsEvents.CLOUD_SYNC_RESTORE,
                mapOf("result" to "success", "entries" to totalEntries, "then_push" to thenPush),
            )
            true
        }

    private data class PushOutcome(
        val pushed: Int,
        val newerCloudEpoch: Boolean,
    )

    private enum class PushResult {
        Unchanged,
        Pushed,
        NewerCloudEpoch,
    }

    private suspend fun pushAllStores() {
        val outcome =
            syncMutex.withLock {
                val uid =
                    session.currentUid()
                        ?: run {
                            offline("push", "no_uid")
                            return@withLock PushOutcome(0, false)
                        }
                if (!sessionMatches(uid)) {
                    offline("push", "session_mismatch")
                    return@withLock PushOutcome(0, false)
                }
                _status.value = SyncStatus.Syncing
                var count = 0
                var newerCloudEpoch = false
                for (store in MergeEngine.SYNCED_STORES) {
                    val snapshot = local.snapshot(store)
                    if (snapshot.isEmpty()) continue
                    when (pushLocked(uid, store, snapshot)) {
                        PushResult.Pushed -> count++
                        PushResult.NewerCloudEpoch -> newerCloudEpoch = true
                        PushResult.Unchanged -> Unit
                    }
                }
                // Never report success when at least one store was protected
                // from overwriting a newer cloud epoch.
                if (!newerCloudEpoch) _status.value = SyncStatus.Synced(System.currentTimeMillis())
                PushOutcome(count, newerCloudEpoch)
            }
        if (outcome.newerCloudEpoch) {
            // Another device reset after this device last synced. Adopt its
            // epoch locally (without re-pushing stale data) before any later
            // push is allowed, so progress cleared by that reset stays cleared.
            Log.i(TAG, "pushAllStores: newer cloud epoch detected — restoring before retrying")
            restoreFromCloud(thenPush = false)
        } else if (outcome.pushed > 0) {
            log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "success", "stores" to outcome.pushed))
        }
    }

    /**
     * Push only when the uid-scoped canonical fingerprint changed AND the
     * cloud document is not from a newer epoch. A stale device must never
     * overwrite a reset performed elsewhere with its own lower-epoch snapshot.
     */
    private suspend fun pushLocked(
        uid: String,
        store: String,
        entries: Map<String, SyncEntry>,
    ): PushResult {
        val fingerprint = canonicalFingerprint(entries)
        if (fingerprints.get(uid, store) == fingerprint) return PushResult.Unchanged
        val cloudEntries = cloud.fetch(uid, store)
        if (cloudEntries != null && epochOf(cloudEntries) > epochOf(entries)) {
            Log.w(TAG, "pushLocked: cloud epoch newer for $uid/$store — refusing overwrite")
            _status.value = SyncStatus.Offline
            log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "newer_cloud_epoch", "store" to store))
            return PushResult.NewerCloudEpoch
        }
        cloud.push(uid, store, entries)
        fingerprints.set(uid, store, fingerprint)
        return PushResult.Pushed
    }

    /**
     * Firebase Auth can be signed into the Google account while [session]
     * still reports the guest after a failed migration (Task 6). Writing a
     * doc keyed to the guest uid would be rejected by Firestore rules, so
     * pause cloud operations until the two identities agree again.
     */
    private fun sessionMatches(uid: String): Boolean {
        val sdkUid = session.currentFirebaseUid()
        return sdkUid == null || sdkUid == uid
    }

    private fun offline(
        operation: String,
        reason: String,
    ) {
        Log.w(TAG, "$operation: Offline ($reason)")
        _status.value = SyncStatus.Offline
        log(AnalyticsEvents.CLOUD_SYNC_RESTORE, mapOf("result" to reason))
    }

    private fun log(
        event: String,
        params: Map<String, Any>,
    ) {
        analytics?.log(event, params)
    }

    private fun record(
        throwable: Throwable,
        context: String,
    ) {
        analytics?.recordException(throwable, context)
    }

    private fun epochOf(entries: Map<String, SyncEntry>): Long =
        entries[MergeEngine.RESET_EPOCH]?.let { (it.value as? Number)?.toLong() } ?: 0L

    /** The epoch lives only in the progress store; other docs carry it for merging only. */
    private fun Map<String, SyncEntry>.withoutEpochFor(store: String): Map<String, SyncEntry> =
        if (store == MergeEngine.STORE_PROGRESS) this else filterKeys { it != MergeEngine.RESET_EPOCH }

    /** Production Firestore adapter: validates `(t,v)` pairs on the way in and out. */
    private class FirestoreSyncCloudStore : SyncCloudStore {
        private val firestore: FirebaseFirestore? by lazy {
            runCatching { FirebaseFirestore.getInstance() }.getOrNull()
        }

        override suspend fun fetch(
            uid: String,
            store: String,
        ): Map<String, SyncEntry>? {
            val db = firestore ?: error("Firestore unavailable")
            val doc =
                db.collection(USERS).document(uid)
                    .collection(STORES).document(store).get().await()
            val data = doc.data ?: return null
            return data.mapNotNull { (name, raw) ->
                (raw as? Map<*, *>)?.let { m ->
                    val type = m["t"] as? String ?: return@mapNotNull null
                    val value = m["v"] ?: return@mapNotNull null
                    val entry = SyncEntry(type, value)
                    if (entry.isValidSyncEntry()) name to entry else null
                }
            }.toMap()
        }

        override suspend fun push(
            uid: String,
            store: String,
            entries: Map<String, SyncEntry>,
        ) {
            val db = firestore ?: error("Firestore unavailable")
            val encoded =
                entries.filterValues { it.isValidSyncEntry() }.mapValues { (_, e) ->
                    mapOf("t" to e.type, "v" to firestoreSafe(e.value))
                }
            // Full-snapshot overwrite — NOT merge: merge() would resurrect keys
            // deleted locally (e.g. "Reset progress" would come back on the
            // next restore). Every push already carries the complete store.
            db.collection(USERS).document(uid)
                .collection(STORES).document(store)
                .set(encoded).await()
        }

        /** Firestore stores Int as Long, Float as Double, Set as List. */
        private fun firestoreSafe(v: Any): Any =
            when (v) {
                is Int -> v.toLong()
                is Float -> v.toDouble()
                is Set<*> -> v.toList()
                else -> v
            }
    }

    /** Production DataStore adapter: all snapshots carry the global reset epoch. */
    private class DataStoreSyncLocalStore(
        context: Context,
    ) : SyncLocalStore {
        private val progressRepo by lazy { ProgressRepository(context) }
        private val statsRepo by lazy { StatsRepository(context) }
        private val dailyRepo by lazy { DailyRepository(context) }
        private val achievementsRepo by lazy { AchievementRepository(context) }
        private val settingsRepo by lazy { SettingsRepository(context) }
        private val secretsRepo by lazy { SecretRepository(context) }
        private val endlessRepo by lazy { EndlessRepository(context) }

        override suspend fun snapshot(store: String): Map<String, SyncEntry> {
            val base =
                when (store) {
                    MergeEngine.STORE_PROGRESS -> progressRepo.syncSnapshot()
                    MergeEngine.STORE_STATS -> statsRepo.syncSnapshot()
                    MergeEngine.STORE_DAILY -> dailyRepo.syncSnapshot()
                    MergeEngine.STORE_ACHIEVEMENTS -> achievementsRepo.syncSnapshot()
                    MergeEngine.STORE_SETTINGS -> settingsRepo.syncSnapshot()
                    MergeEngine.STORE_SECRETS -> secretsRepo.syncSnapshot()
                    MergeEngine.STORE_ENDLESS -> endlessRepo.syncSnapshot()
                    else -> emptyMap()
                }
            return base.filterKeys { it != MergeEngine.RESET_EPOCH } +
                (MergeEngine.RESET_EPOCH to SyncEntry.ofLong(progressRepo.resetEpoch.first()))
        }

        override suspend fun apply(
            store: String,
            entries: Map<String, SyncEntry>,
            replaceAll: Boolean,
        ) {
            val toApply = if (store == MergeEngine.STORE_PROGRESS) entries else entries.filterKeys { it != MergeEngine.RESET_EPOCH }
            when (store) {
                MergeEngine.STORE_PROGRESS -> progressRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_STATS -> statsRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_DAILY -> dailyRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_ACHIEVEMENTS -> achievementsRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_SETTINGS -> settingsRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_SECRETS -> secretsRepo.applySyncEntries(toApply, replaceAll)
                MergeEngine.STORE_ENDLESS -> endlessRepo.applySyncEntries(toApply, replaceAll)
            }
        }
    }

    private companion object {
        const val TAG = "CloudSync"
        const val USERS = "users"
        const val STORES = "stores"
        const val POST_WIN_DEBOUNCE_MS = 30_000L

        /** Bounded retry: 3 attempts, 300 ms then 900 ms backoff. */
        val DEFAULT_RETRY_DELAYS = listOf(0L, 300L, 900L)
    }
}
