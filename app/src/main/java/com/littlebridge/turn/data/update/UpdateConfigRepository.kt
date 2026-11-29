package com.littlebridge.turn.data.update

import android.content.Context
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.data.remoteconfig.RemoteConfigOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Fetches update configuration from Firebase Remote Config with caching (PRD §20-22).
 *
 * Remote keys:
 *   force_update_version (Long) — minimum versionCode to avoid mandatory update
 *   soft_update_version  (Long) — minimum versionCode recommended for users
 *
 * Fail-open policy (PRD §20): if remote fetch fails and no cached config exists,
 * the app continues without update enforcement.
 */
class UpdateConfigRepository(
    context: Context,
) {
    companion object {
        private const val TAG = "UpdateConfigRepo"
        private const val KEY_FORCE = "force_update_version"
        private const val KEY_SOFT = "soft_update_version"
        private const val PREFS_NAME = "update_config_cache"
        private const val PREF_FORCE = "cached_force_update_version"
        private const val PREF_SOFT = "cached_soft_update_version"
        private const val PREF_FETCHED_AT = "cached_config_fetched_at"
        private const val CACHE_VALIDITY_MS = 24 * 60 * 60 * 1000L // 24 hours
    }

    /** Null when Firebase isn't configured — update checks fall back to cache. */
    private val remoteConfig: FirebaseRemoteConfig? =
        runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(loadCachedConfig())
    val config: StateFlow<UpdateConfig?> = _config.asStateFlow()

    init {
        remoteConfig?.let { rc ->
            // Set minimum fetch interval to 1 hour in production, 0 in debug
            val settings =
                FirebaseRemoteConfigSettings
                    .Builder()
                    .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                    .build()
            rc.setConfigSettingsAsync(settings)
            // Set defaults so the first fetch has something to work with
            rc.setDefaultsAsync(
                mapOf(
                    KEY_FORCE to 0L,
                    KEY_SOFT to 0L,
                ),
            )
        }
    }

    /** Fetch remote config and update the cached state. Call on startup and periodically. */
    suspend fun fetchAndActivate(): UpdateConfig? {
        val rc = remoteConfig ?: return _config.value
        return try {
            RemoteConfigOwner.fetchAndActivate()
            val force = rc.getLong(KEY_FORCE)
            val soft = rc.getLong(KEY_SOFT)
            val newConfig = UpdateConfig(forceUpdateVersion = force, softUpdateVersion = soft)

            if (newConfig.isValid) {
                // Cache valid config
                prefs
                    .edit()
                    .putLong(PREF_FORCE, force)
                    .putLong(PREF_SOFT, soft)
                    .putLong(PREF_FETCHED_AT, System.currentTimeMillis())
                    .apply()
                _config.value = newConfig
                Log.d(TAG, "Fetched config: force=$force, soft=$soft")
                newConfig
            } else {
                Log.w(TAG, "Remote config invalid: force=$force, soft=$soft — using cached")
                _config.value
            }
        } catch (e: Exception) {
            Log.w(TAG, "Remote config fetch failed — using cached: ${e.message}")
            _config.value
        }
    }

    /** Load cached config from SharedPreferences. Returns null if no valid cache exists. */
    private fun loadCachedConfig(): UpdateConfig? {
        val force = prefs.getLong(PREF_FORCE, 0L)
        val soft = prefs.getLong(PREF_SOFT, 0L)
        val fetchedAt = prefs.getLong(PREF_FETCHED_AT, 0L)

        if (force == 0L || soft == 0L) return null

        // If cache is older than validity window, still return it but log
        val age = System.currentTimeMillis() - fetchedAt
        if (age > CACHE_VALIDITY_MS) {
            Log.d(TAG, "Cached config is stale (age=${age / 1000 / 60}min) but using as fallback")
        }

        val config = UpdateConfig(forceUpdateVersion = force, softUpdateVersion = soft)
        return if (config.isValid) config else null
    }
}
