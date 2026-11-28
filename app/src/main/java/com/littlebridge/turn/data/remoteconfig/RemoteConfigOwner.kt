package com.littlebridge.turn.data.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/**
 * Single owner of the Firebase Remote Config fetch (audit P1-10).
 *
 * Ads, updates, nudges and monetization used to each call
 * `fetchAndActivate()` on cold start — four concurrent network fetches
 * against the same singleton. All readers now go through this owner: the
 * first call performs one fetch, later calls immediately read whatever was
 * activated. A failed attempt is not retried inside the same process, so a
 * cold start never blocks on (or thrashes) the backend.
 */
object RemoteConfigOwner {
    private val fetchMutex = Mutex()

    @Volatile
    private var attemptCompleted = false

    /** True when a newly downloaded template was activated. */
    suspend fun fetchAndActivate(): Boolean {
        if (attemptCompleted) return false
        return fetchMutex.withLock {
            if (attemptCompleted) return@withLock false
            val activated =
                runCatching { FirebaseRemoteConfig.getInstance().fetchAndActivate().await() }
                    .getOrDefault(false)
            attemptCompleted = true
            activated
        }
    }
}
