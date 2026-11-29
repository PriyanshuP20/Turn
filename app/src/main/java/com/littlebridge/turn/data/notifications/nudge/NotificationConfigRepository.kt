package com.littlebridge.turn.data.notifications.nudge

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
 * Reads local notification configuration from Firebase Remote Config (PRD §1, §13, §14).
 *
 * Remote keys:
 *   local_notification_enabled          (Boolean) — master kill switch
 *   local_notification_interval_minutes  (Long)    — minutes between notifications
 *   noti-1-text through noti-5-text      (String)  — 5 notification messages
 *
 * Fail-safe: if remote fetch fails, uses cached config. If no cache, returns disabled config.
 */
class NotificationConfigRepository(
    context: Context,
) {
    companion object {
        private const val TAG = "NudgeConfigRepo"
        private const val KEY_ENABLED = "local_notification_enabled"
        private const val KEY_INTERVAL = "local_notification_interval_minutes"
        private const val KEY_NOTI_1 = "noti_1_text"
        private const val KEY_NOTI_2 = "noti_2_text"
        private const val KEY_NOTI_3 = "noti_3_text"
        private const val KEY_NOTI_4 = "noti_4_text"
        private const val KEY_NOTI_5 = "noti_5_text"
        private const val PREFS_NAME = "nudge_config_cache"
        private const val PREF_ENABLED = "cached_nudge_enabled"
        private const val PREF_INTERVAL = "cached_nudge_interval"
        private const val PREF_NOTI_PREFIX = "cached_nudge_noti_"
        private const val PREF_FETCHED_AT = "cached_nudge_fetched_at"
        private val MESSAGE_KEYS = listOf(KEY_NOTI_1, KEY_NOTI_2, KEY_NOTI_3, KEY_NOTI_4, KEY_NOTI_5)
    }

    /** Null when Firebase isn't configured — nudges then run on cached config. */
    private val remoteConfig: FirebaseRemoteConfig? =
        runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(loadCachedConfig())
    val config: StateFlow<LocalNotificationConfig> = _config.asStateFlow()

    init {
        remoteConfig?.let { rc ->
            val settings =
                FirebaseRemoteConfigSettings
                    .Builder()
                    .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                    .build()
            rc.setConfigSettingsAsync(settings)
            rc.setDefaultsAsync(
                mapOf(
                    KEY_ENABLED to false,
                    KEY_INTERVAL to 1440L,
                    KEY_NOTI_1 to "",
                    KEY_NOTI_2 to "",
                    KEY_NOTI_3 to "",
                    KEY_NOTI_4 to "",
                    KEY_NOTI_5 to "",
                ),
            )
        }
    }

    /** Fetch remote config and update cached state. */
    suspend fun fetchAndActivate(): LocalNotificationConfig {
        val rc = remoteConfig ?: return _config.value
        return try {
            // One shared fetch owner; a later reader simply reuses the
            // activated template instead of issuing another network call.
            runCatching { RemoteConfigOwner.fetchAndActivate() }
            val newConfig = parseRemoteConfig()
            cacheConfig(newConfig)
            _config.value = newConfig
            Log.d(
                TAG,
                "Fetched config: enabled=${newConfig.enabled}, interval=${newConfig.intervalMinutes}, messages=${newConfig.messages.size}",
            )
            newConfig
        } catch (e: Exception) {
            Log.w(TAG, "Remote config fetch failed — reading activated values: ${e.message}")
            // Still try to read already-activated values
            val newConfig = parseRemoteConfig()
            if (newConfig.messages.isNotEmpty()) {
                cacheConfig(newConfig)
                _config.value = newConfig
            }
            _config.value
        }
    }

    /** Parse remote config values into LocalNotificationConfig. */
    private fun parseRemoteConfig(): LocalNotificationConfig {
        val rc = remoteConfig ?: return loadCachedConfig()
        val enabled = rc.getBoolean(KEY_ENABLED)
        val rawInterval = rc.getLong(KEY_INTERVAL)
        val messages = MESSAGE_KEYS.map { rc.getString(it) }.filter { it.isNotBlank() }

        // Validate interval (PRD §11)
        val interval =
            if (rawInterval < LocalNotificationConfig.MIN_INTERVAL_MINUTES) {
                Log.w(TAG, "Interval $rawInterval below minimum — using fallback")
                LocalNotificationConfig.FALLBACK_INTERVAL_MINUTES
            } else {
                rawInterval
            }

        return LocalNotificationConfig(
            enabled = enabled,
            intervalMinutes = interval,
            messages = messages,
        )
    }

    /** Cache config to SharedPreferences for offline fallback. */
    private fun cacheConfig(config: LocalNotificationConfig) {
        prefs.edit().apply {
            putBoolean(PREF_ENABLED, config.enabled)
            putLong(PREF_INTERVAL, config.intervalMinutes)
            config.messages.forEachIndexed { index, msg ->
                putString(PREF_NOTI_PREFIX + index, msg)
            }
            // Clear any extra cached messages beyond current count
            for (i in config.messages.size until MESSAGE_KEYS.size) {
                remove(PREF_NOTI_PREFIX + i)
            }
            putLong(PREF_FETCHED_AT, System.currentTimeMillis())
            apply()
        }
    }

    /** Load cached config from SharedPreferences. */
    private fun loadCachedConfig(): LocalNotificationConfig {
        val enabled = prefs.getBoolean(PREF_ENABLED, false)
        val interval = prefs.getLong(PREF_INTERVAL, LocalNotificationConfig.FALLBACK_INTERVAL_MINUTES)
        val messages = mutableListOf<String>()
        for (i in 0 until MESSAGE_KEYS.size) {
            prefs.getString(PREF_NOTI_PREFIX + i, null)?.let { msg ->
                if (msg.isNotBlank()) messages.add(msg)
            }
        }
        return LocalNotificationConfig(enabled, interval, messages)
    }

    /** Compute a config fingerprint hash for change detection (PRD §29). */
    fun configHash(config: LocalNotificationConfig): String =
        "${config.enabled}|${config.intervalMinutes}|${config.messages.joinToString("|")}"
}
