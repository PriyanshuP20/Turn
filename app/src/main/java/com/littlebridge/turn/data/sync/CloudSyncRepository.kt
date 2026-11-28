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
 * Merge policy lives in [MergeEngine] (pure, unit-tested): a restore never
 * loses a best — stars max, moves min, unlocks OR-win.
 */
class CloudSyncRepository(
    private val context: Context,
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
    private val scope: CoroutineScope,
) : GuestMigration {
    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    private val firestore: FirebaseFirestore? by lazy {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    private val progressRepo by lazy { ProgressRepository(context) }
    private val statsRepo by lazy { StatsRepository(context) }
    private val dailyRepo by lazy { DailyRepository(context) }
    private val achievementsRepo by lazy { AchievementRepository(context) }
    private val settingsRepo by lazy { SettingsRepository(context) }
    private val secretsRepo by lazy { SecretRepository(context) }
    private val endlessRepo by lazy { EndlessRepository(context) }

    /** Per-store hash of the last uploaded snapshot — skip identical writes. */
    private val lastUploaded = mutableMapOf<String, Int>()
    private var postWinJob: Job? = null

    init {
        // Restore once per new Google account (§7 C.3): when the player links
        // Google on a fresh device, pull cloud → merge → apply → push back.
        scope.launch {
            authRepository.state.collect { state ->
                if (state !is AuthState.Google) return@collect
                val syncedUid = settingsRepo.cloudSyncedUid.first()
                if (syncedUid != state.uid) {
                    restoreFromCloud(thenPush = true)
                    settingsRepo.setCloudSyncedUid(state.uid)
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
        val db =
            firestore ?: run {
                Log.w(TAG, "migrateGuestToAccount: firestore is null")
                return false
            }
        return runCatching {
            for (store in MergeEngine.SYNCED_STORES) {
                val guestSnapshot = snapshotOf(store)
                if (guestSnapshot.isEmpty()) continue
                val existing = fetchStore(db, newUid, store)
                val merged = MergeEngine.merge(store, guestSnapshot, existing)
                pushStore(db, newUid, store, merged)
                lastUploaded[store] = merged.hashCode()
            }
            analytics.log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "migration_success"))
            true
        }.getOrElse {
            Log.e(TAG, "migrateGuestToAccount: FAILED", it)
            analytics.recordException(it, "migrateGuestToAccount")
            analytics.log(AnalyticsEvents.CLOUD_SYNC_RESTORE, mapOf("result" to "migration_error"))
            false
        }
    }

    /** Called from the app-background observer (TurnApplication.onStop). */
    suspend fun syncOnBackground() {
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

    /** Manual "Restore from cloud" (Settings ACCOUNT) and post-link restore. */
    suspend fun restoreFromCloud(thenPush: Boolean = false) {
        Log.i(TAG, "restoreFromCloud: start (thenPush=$thenPush)")
        val db =
            firestore ?: run {
                Log.w(TAG, "restoreFromCloud: firestore is null — Offline")
                analytics.log(AnalyticsEvents.CLOUD_SYNC_RESTORE, mapOf("result" to "offline"))
                _status.value = SyncStatus.Offline
                return
            }
        val uid =
            authRepository.currentUid() ?: run {
                Log.w(TAG, "restoreFromCloud: currentUid() is null — Offline")
                analytics.log(AnalyticsEvents.CLOUD_SYNC_RESTORE, mapOf("result" to "no_uid"))
                _status.value = SyncStatus.Offline
                return
            }
        Log.i(TAG, "restoreFromCloud: uid=$uid, stores=${MergeEngine.SYNCED_STORES.toList()}")
        _status.value = SyncStatus.Syncing
        runCatching {
            var totalEntries = 0
            for (store in MergeEngine.SYNCED_STORES) {
                val cloud = fetchStore(db, uid, store)
                Log.i(TAG, "restoreFromCloud: store=$store cloudEntries=${cloud.size}")
                if (cloud.isEmpty()) continue
                val local = snapshotOf(store)
                Log.i(TAG, "restoreFromCloud: store=$store localEntries=${local.size}")
                val merged = MergeEngine.merge(store, local, cloud)
                Log.i(TAG, "restoreFromCloud: store=$store mergedEntries=${merged.size}")
                applyOf(store, merged)
                if (thenPush) pushStore(db, uid, store, merged)
                lastUploaded[store] = merged.hashCode()
                totalEntries += merged.size
            }
            _status.value = SyncStatus.Synced(System.currentTimeMillis())
            Log.i(TAG, "restoreFromCloud: done — Synced ($totalEntries entries)")
            analytics.log(
                AnalyticsEvents.CLOUD_SYNC_RESTORE,
                mapOf("result" to "success", "entries" to totalEntries, "then_push" to thenPush),
            )
        }.onFailure {
            Log.e(TAG, "restoreFromCloud: FAILED", it)
            analytics.recordException(it, "restoreFromCloud")
            analytics.log(
                AnalyticsEvents.CLOUD_SYNC_RESTORE,
                mapOf("result" to "error", "message" to (it.message ?: "unknown")),
            )
            _status.value = SyncStatus.Error(it.message ?: "Restore failed")
        }
    }

    private suspend fun pushAllStores() {
        val db =
            firestore ?: run {
                _status.value = SyncStatus.Offline
                return
            }
        val uid =
            authRepository.currentUid() ?: run {
                _status.value = SyncStatus.Offline
                return
            }
        _status.value = SyncStatus.Syncing
        runCatching {
            var pushed = 0
            for (store in MergeEngine.SYNCED_STORES) {
                val snapshot = snapshotOf(store)
                if (lastUploaded[store] == snapshot.hashCode()) continue
                pushStore(db, uid, store, snapshot)
                lastUploaded[store] = snapshot.hashCode()
                pushed++
            }
            _status.value = SyncStatus.Synced(System.currentTimeMillis())
            if (pushed > 0) {
                analytics.log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "success", "stores" to pushed))
            }
        }.onFailure {
            Log.e(TAG, "pushAllStores: FAILED", it)
            analytics.recordException(it, "pushAllStores")
            analytics.log(AnalyticsEvents.CLOUD_SYNC_PUSH, mapOf("result" to "error", "message" to (it.message ?: "unknown")))
            _status.value = SyncStatus.Error(it.message ?: "Sync failed")
        }
    }

    private suspend fun snapshotOf(store: String): Map<String, SyncEntry> =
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

    private suspend fun applyOf(
        store: String,
        entries: Map<String, SyncEntry>,
    ) = when (store) {
        MergeEngine.STORE_PROGRESS -> progressRepo.applySyncEntries(entries)
        MergeEngine.STORE_STATS -> statsRepo.applySyncEntries(entries)
        MergeEngine.STORE_DAILY -> dailyRepo.applySyncEntries(entries)
        MergeEngine.STORE_ACHIEVEMENTS -> achievementsRepo.applySyncEntries(entries)
        MergeEngine.STORE_SETTINGS -> settingsRepo.applySyncEntries(entries)
        MergeEngine.STORE_SECRETS -> secretsRepo.applySyncEntries(entries)
        MergeEngine.STORE_ENDLESS -> endlessRepo.applySyncEntries(entries)
        else -> Unit
    }

    private suspend fun pushStore(
        db: FirebaseFirestore,
        uid: String,
        store: String,
        entries: Map<String, SyncEntry>,
    ) {
        val encoded = entries.mapValues { (_, e) -> mapOf("t" to e.type, "v" to firestoreSafe(e.value)) }
        // Full-snapshot overwrite — NOT merge: merge() would resurrect keys
        // deleted locally (e.g. "Reset progress" would come back on the next
        // restore). Every push already carries the complete store snapshot.
        db.collection(USERS).document(uid)
            .collection(STORES).document(store)
            .set(encoded).await()
    }

    private suspend fun fetchStore(
        db: FirebaseFirestore,
        uid: String,
        store: String,
    ): Map<String, SyncEntry> {
        val doc =
            db.collection(USERS).document(uid)
                .collection(STORES).document(store).get().await()
        val data = doc.data ?: return emptyMap()
        return data.mapNotNull { (name, raw) ->
            (raw as? Map<*, *>)?.let { m ->
                val type = m["t"] as? String ?: return@mapNotNull null
                val value = m["v"] ?: return@mapNotNull null
                name to SyncEntry(type, value)
            }
        }.toMap()
    }

    /** Firestore stores Int as Long, Float as Double, Set as List. */
    private fun firestoreSafe(v: Any): Any =
        when (v) {
            is Int -> v.toLong()
            is Float -> v.toDouble()
            is Set<*> -> v.toList()
            else -> v
        }

    private companion object {
        const val TAG = "CloudSync"
        const val USERS = "users"
        const val STORES = "stores"
        const val POST_WIN_DEBOUNCE_MS = 30_000L
    }
}
