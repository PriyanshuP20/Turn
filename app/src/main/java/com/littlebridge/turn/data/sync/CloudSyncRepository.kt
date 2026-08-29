package com.littlebridge.turn.data.sync

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.auth.AuthState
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
    private val scope: CoroutineScope,
) {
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
            for (store in MergeEngine.SYNCED_STORES) {
                val cloud = fetchStore(db, uid, store)
                if (cloud.isEmpty()) continue
                val local = snapshotOf(store)
                val merged = MergeEngine.merge(store, local, cloud)
                applyOf(store, merged)
                if (thenPush) pushStore(db, uid, store, merged)
                lastUploaded[store] = merged.hashCode()
            }
            _status.value = SyncStatus.Synced(System.currentTimeMillis())
        }.onFailure {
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
            for (store in MergeEngine.SYNCED_STORES) {
                val snapshot = snapshotOf(store)
                if (lastUploaded[store] == snapshot.hashCode()) continue
                pushStore(db, uid, store, snapshot)
                lastUploaded[store] = snapshot.hashCode()
            }
            _status.value = SyncStatus.Synced(System.currentTimeMillis())
        }.onFailure {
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
        db.collection(USERS).document(uid)
            .collection(STORES).document(store)
            .set(encoded, SetOptions.merge()).await()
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
        const val USERS = "users"
        const val STORES = "stores"
        const val POST_WIN_DEBOUNCE_MS = 30_000L
    }
}
