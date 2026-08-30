package com.littlebridge.turn.data.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Canonical event names — mirrored to Firebase Analytics. */
object AnalyticsEvents {
    const val LEVEL_START = "level_start"
    const val LEVEL_WIN = "level_win"
    const val LEVEL_FAIL = "level_fail"
    const val LEVEL_RESTART = "level_restart"
    const val HINT_USED = "hint_used"
    const val DAILY_COMPLETE = "daily_complete"
    const val CLOUD_SYNC_RESTORE = "cloud_sync_restore"
    const val CLOUD_SYNC_PUSH = "cloud_sync_push"
    const val GOOGLE_SIGN_IN = "google_sign_in"
    const val SIGN_OUT = "sign_out"
    const val ACHIEVEMENT_UNLOCKED = "achievement_unlocked"
    const val COMMUNITY_UPLOAD = "community_upload"
    const val COMMUNITY_LIKE = "community_like"
    const val COMMUNITY_RATE = "community_rate"
    const val LEADERBOARD_SCORE = "leaderboard_score"
    const val CUSTOM_LEVEL_CREATED = "custom_level_created"
    const val CUSTOM_LEVEL_DELETED = "custom_level_deleted"
    const val CUSTOM_LEVEL_IMPORTED = "custom_level_imported"
    const val SETTINGS_CHANGE = "settings_change"
    const val CHARACTER_SELECTED = "character_selected"
    const val RESET_PROGRESS = "reset_progress"
    const val ACCOUNT_DELETION_REQUESTED = "account_deletion_requested"
    const val NOTIFICATION_SHOWN = "notification_shown"

    // App Update events (PRD §35)
    const val UPDATE_CHECK_STARTED = "update_check_started"
    const val UPDATE_CHECK_SUCCESS = "update_check_success"
    const val UPDATE_CHECK_FAILED = "update_check_failed"
    const val UPDATE_REQUIRED_FORCE = "update_required_force"
    const val UPDATE_AVAILABLE_SOFT = "update_available_soft"
    const val UPDATE_CTA_CLICKED = "update_cta_clicked"
    const val UPDATE_DISMISSED = "update_dismissed"
    const val UPDATE_FLOW_STARTED = "update_flow_started"
    const val UPDATE_FLOW_FAILED = "update_flow_failed"
    const val UPDATE_FLOW_CANCELLED = "update_flow_cancelled"
    const val UPDATE_BLOCKER_SHOWN = "update_blocker_shown"
    const val UPDATE_BLOCKER_RESHOWN = "update_blocker_reshown"

    // Monetization / Premium events (PREMIUM_USER_FLOW_SPEC §11)
    const val PREMIUM_SCREEN_VIEWED = "premium_screen_viewed"
    const val PREMIUM_PLAN_SELECTED = "premium_plan_selected"
    const val PURCHASE_FLOW_STARTED = "purchase_flow_started"
    const val PURCHASE_SUCCESS = "purchase_success"
    const val PURCHASE_FAILED = "purchase_failed"
    const val PURCHASE_CANCELLED = "purchase_cancelled"
    const val PURCHASE_PENDING = "purchase_pending"
    const val ENTITLEMENT_GRANTED = "entitlement_granted"
    const val ENTITLEMENT_REVOKED = "entitlement_revoked"
    const val ENTITLEMENT_EXPIRED = "entitlement_expired"
    const val RESTORE_PURCHASES_TAPPED = "restore_purchases_tapped"
    const val RESTORE_PURCHASES_SUCCESS = "restore_purchases_success"
    const val RESTORE_PURCHASES_EMPTY = "restore_purchases_empty"
    const val PAYWALL_SHOWN = "paywall_shown"
    const val PAYWALL_DISMISSED = "paywall_dismissed"
    const val ADS_SUPPRESSED = "ads_suppressed"

    // Local Notification Nudging events (PRD §30)
    const val NUDGE_CONFIG_LOADED = "local_notification_config_loaded"
    const val NUDGE_CONFIG_INVALID = "local_notification_config_invalid"
    const val NUDGE_CONFIG_CHANGED = "local_notification_config_changed"
    const val NUDGE_SCHEDULED = "local_notification_scheduled"
    const val NUDGE_SCHEDULE_FAILED = "local_notification_schedule_failed"
    const val NUDGE_CANCELLED = "local_notification_cancelled"
    const val NUDGE_FIRED = "local_notification_fired"
    const val NUDGE_OPENED = "local_notification_opened"
}

private val Context.analyticsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_analytics")

/**
 * Analytics sink (task 1.12). Every event is:
 *  1. Logged to Logcat for development.
 *  2. Persisted to DataStore as a bounded ring buffer (capped at 100).
 *  3. Mirrored to Firebase Analytics for production insights.
 *
 * Crash reporting is handled by Firebase Crashlytics, which is enabled
 * automatically via the Crashlytics Gradle plugin. Non-fatal exceptions
 * can be recorded via [recordException].
 */
class Analytics(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val applicationContext = context.applicationContext

    private val firebaseAnalytics: FirebaseAnalytics? by lazy {
        runCatching { FirebaseAnalytics.getInstance(applicationContext) }.getOrNull()
    }

    private val crashlytics: FirebaseCrashlytics? by lazy {
        runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()
    }

    private object Keys {
        val ring = stringPreferencesKey("ring")
    }

    /** Persisted ring buffer cap — events beyond this drop the oldest. */
    private val RING_CAP = 100

    fun log(
        event: String,
        params: Map<String, Any> = emptyMap(),
    ) {
        val detail =
            params.entries.joinToString(prefix = "[", postfix = "]") { (k, v) ->
                "$k=$v"
            }
        Log.d(TAG, "$event $detail")

        // Mirror to Firebase Analytics.
        firebaseAnalytics?.let { fa ->
            val bundle = Bundle()
            params.forEach { (key, value) ->
                when (value) {
                    is String -> bundle.putString(key, value)
                    is Int -> bundle.putInt(key, value)
                    is Long -> bundle.putLong(key, value)
                    is Double -> bundle.putDouble(key, value)
                    is Float -> bundle.putFloat(key, value)
                    is Boolean -> bundle.putBoolean(key, value)
                }
            }
            fa.logEvent(event, bundle)
        }

        // Persist to local ring buffer.
        scope.launch {
            val line = mapOf("t" to System.currentTimeMillis(), "e" to event) + params
            applicationContext.analyticsStore.edit { prefs ->
                val current = prefs[Keys.ring] ?: ""
                val appended =
                    if (current.isBlank()) {
                        jsonLine(line)
                    } else {
                        current + "\n" + jsonLine(line)
                    }
                val lines = appended.split("\n")
                // Bounded ring: keep the newest RING_CAP entries.
                prefs[Keys.ring] =
                    if (lines.size > RING_CAP) {
                        lines.takeLast(RING_CAP).joinToString("\n")
                    } else {
                        appended
                    }
            }
        }
    }

    /** Record a non-fatal exception to Crashlytics. */
    fun recordException(throwable: Throwable, key: String? = null) {
        crashlytics?.recordException(throwable)
        if (key != null) {
            crashlytics?.setCustomKey("context", key)
        }
        Log.e(TAG, "Non-fatal exception: ${throwable.message}", throwable)
    }

    /** Set a user identifier in Crashlytics for debugging (not PII). */
    fun setCrashlyticsUserId(userId: String) {
        crashlytics?.setUserId(userId)
    }

    /** Compact, readable one-line encoding (JSON-ish, dependency-free). */
    private fun jsonLine(map: Map<String, Any>): String =
        map.entries.joinToString(separator = ",") { (k, v) -> "$k=${v.toString().replace('"', '\'')}" }

    companion object {
        private const val TAG = "TurnAnalytics"
    }
}
