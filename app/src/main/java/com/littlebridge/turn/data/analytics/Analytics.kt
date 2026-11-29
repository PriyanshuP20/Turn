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
import com.littlebridge.turn.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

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
    const val UPDATE_DOWNLOAD_COMPLETED = "update_download_completed"
    const val UPDATE_RESTART_TAPPED = "update_restart_tapped"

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

    // ── Screen engagement & navigation tracking ─────────────────────

    /** A screen became visible. Params: screen_name, source (where the user came from). */
    const val SCREEN_VIEW = "screen_view"

    /** A screen was left. Params: screen_name, duration_seconds (time spent). */
    const val SCREEN_EXIT = "screen_exit"

    /** A navigation button was tapped. Params: action (e.g. "home_play", "levels_back"). */
    const val NAVIGATION_TAP = "navigation_tap"

    /** A home screen mode card was tapped. Params: mode ("levels", "daily", "endless"). */
    const val HOME_MODE_TAP = "home_mode_tap"

    /** A secondary bar item was tapped. Params: item ("characters", "create", "stats", "settings"). */
    const val HOME_SECONDARY_TAP = "home_secondary_tap"

    /** The hero board on home was tapped (entering play). */
    const val HOME_BOARD_TAP = "home_board_tap"

    // ── Gameplay interaction tracking ───────────────────────────────

    /** A rotation was made. Params: direction ("cw" / "ccw"), level, move_number. */
    const val ROTATION = "rotation"

    /** Undo was used. Params: level, move_number (which move was undone). */
    const val UNDO_USED = "undo_used"

    /** The player became stuck (no ball can move). Params: level, rotation, move_number. */
    const val STUCK_DETECTED = "stuck_detected"

    /** The player was stuck for a prolonged period. Params: level, stuck_seconds. */
    const val STUCK_PERSISTED = "stuck_persisted"

    /** The player left a level while stuck (gave up). Params: level, stuck_seconds. */
    const val STUCK_ABANDONED = "stuck_abandoned"

    // ── Win overlay interaction tracking ────────────────────────────

    /** A win overlay link was tapped. Params: action ("experiment", "watch_replay", "show_optimal", "replay", "share"). */
    const val WIN_OVERLAY_TAP = "win_overlay_tap"

    /** The next-level CTA was tapped from the win overlay. Params: level (the level just won). */
    const val NEXT_LEVEL_TAP = "next_level_tap"

    /** The difficulty rating was submitted. Params: level, rating (1-5). */
    const val DIFFICULTY_RATED = "difficulty_rated"

    // ── Level select tracking ───────────────────────────────────────

    /** A level was selected from the level select screen. Params: level, world, is_locked. */
    const val LEVEL_SELECTED = "level_selected"

    /** A world was scrolled to in the level select. Params: world. */
    const val WORLD_SCROLLED = "world_scrolled"

    // ── Dialog / info interaction ───────────────────────────────────

    /** The element info dialog was opened. Params: level, element_count. */
    const val ELEMENT_INFO_OPENED = "element_info_opened"

    /** The new element introduction dialog was shown. Params: level, new_elements. */
    const val NEW_ELEMENT_DIALOG_SHOWN = "new_element_dialog_shown"

    /** The new element introduction dialog was dismissed. Params: level, duration_seconds. */
    const val NEW_ELEMENT_DIALOG_DISMISSED = "new_element_dialog_dismissed"

    // ── Coin collection tracking ────────────────────────────────────

    /** A coin was collected. Params: level, total_collected (this run), remaining. */
    const val COIN_COLLECTED = "coin_collected"
}

private val Context.analyticsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_analytics")

/**
 * Analytics sink (task 1.12). Every event is:
 *  1. Logged to Logcat for development.
 *  2. Persisted to DataStore as a bounded ring buffer (capped at 100).
 *  3. Mirrored to Firebase Analytics for production insights.
 *
 * Crash reporting is handled by Firebase Crashlytics. Both Firebase sinks are
 * gated behind [setMeasurementEnabled]: collection stays off until UMP consent
 * is known, so no measurement data leaves the device before a decision. Local
 * logging and the on-device ring buffer are unaffected by the gate and are
 * always available for debugging. Non-fatal exceptions can be recorded via
 * [recordException].
 */
class Analytics(
    context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val applicationContext = context.applicationContext

    private val firebaseAnalytics: FirebaseAnalytics? by lazy {
        runCatching { FirebaseAnalytics.getInstance(applicationContext) }.getOrNull()
    }

    private val crashlytics: FirebaseCrashlytics? by lazy {
        runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()
    }

    /**
     * Fail-closed measurement gate. Defaults to false: the app boot path can
     * log events before UMP has answered, and those must never reach Firebase.
     */
    @Volatile
    private var measurementEnabled = false

    /** Crashlytics stays disabled in debug builds, even after consent. */
    private val crashlyticsAllowed: Boolean get() = measurementEnabled && !BuildConfig.DEBUG

    /** Keys set before consent are replayed once collection is enabled. */
    private val cachedCrashlyticsKeys = ConcurrentHashMap<String, String>()

    @Volatile
    private var cachedCrashlyticsUserId: String? = null

    /**
     * Enable or disable Firebase Analytics / Crashlytics collection.
     * Call whenever the UMP consent state changes; disabling also stops the
     * SDKs at source, not just this facade.
     */
    fun setMeasurementEnabled(enabled: Boolean) {
        measurementEnabled = enabled
        runCatching {
            firebaseAnalytics?.setAnalyticsCollectionEnabled(enabled)
            crashlytics?.setCrashlyticsCollectionEnabled(crashlyticsAllowed)
        }
        if (crashlyticsAllowed) {
            cachedCrashlyticsKeys.forEach { (key, value) ->
                runCatching { crashlytics?.setCustomKey(key, value) }
            }
            cachedCrashlyticsUserId?.let { id -> runCatching { crashlytics?.setUserId(id) } }
        }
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
        Log.d(TAG, "$event ${formatParams(params)}")
        logToFirebase(event, params)
        persistEvent(event, params)
    }

    /** Logcat detail line — identical rendering to the previous inline version. */
    private fun formatParams(params: Map<String, Any>): String =
        params.entries.joinToString(prefix = "[", postfix = "]") { (k, v) ->
            "$k=$v"
        }

    /** Mirror to Firebase only after consent; never initializes the SDK early. */
    private fun logToFirebase(
        event: String,
        params: Map<String, Any>,
    ) {
        if (!measurementEnabled) return
        val fa = firebaseAnalytics ?: return
        fa.logEvent(event, eventBundle(params))
    }

    /** Convert supported event params into a Firebase bundle. */
    private fun eventBundle(params: Map<String, Any>): Bundle {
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
        return bundle
    }

    /** Persist to the bounded on-device ring buffer (unaffected by consent). */
    private fun persistEvent(
        event: String,
        params: Map<String, Any>,
    ) {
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

    /** Record a non-fatal exception to Crashlytics (consent-gated). */
    fun recordException(
        throwable: Throwable,
        key: String? = null,
    ) {
        if (crashlyticsAllowed) {
            crashlytics?.recordException(throwable)
            if (key != null) {
                crashlytics?.setCustomKey("context", key)
            }
        }
        Log.e(TAG, "Non-fatal exception: ${throwable.message}", throwable)
    }

    /** Set a user identifier in Crashlytics for debugging (not PII). */
    fun setCrashlyticsUserId(userId: String) {
        cachedCrashlyticsUserId = userId
        if (crashlyticsAllowed) crashlytics?.setUserId(userId)
    }

    /**
     * Set a single custom key on Crashlytics for crash debugging.
     * These persist across the session and appear in every crash report.
     */
    fun setCrashlyticsKey(
        key: String,
        value: Any?,
    ) {
        cachedCrashlyticsKeys[key] = value?.toString() ?: ""
        if (!crashlyticsAllowed) return
        crashlytics?.setCustomKey(key, cachedCrashlyticsKeys.getValue(key))
    }

    /**
     * Batch-set multiple custom keys at once — convenient for updating
     * session state that changes over time (progress, settings, etc.).
     */
    fun setCrashlyticsKeys(keys: Map<String, Any?>) {
        keys.forEach { (k, v) -> setCrashlyticsKey(k, v) }
    }

    /** Compact, readable one-line encoding (JSON-ish, dependency-free). */
    private fun jsonLine(map: Map<String, Any>): String =
        map.entries.joinToString(separator = ",") { (k, v) -> "$k=${v.toString().replace('"', '\'')}" }

    companion object {
        private const val TAG = "TurnAnalytics"
    }
}

/**
 * Tracks screen view duration. Call [enter] when a screen appears and
 * [exit] when it disappears — the elapsed time is logged as a
 * [AnalyticsEvents.SCREEN_EXIT] event.
 *
 * Usage from a Composable:
 * ```
 * val tracker = rememberScreenTracker("home")
 * DisposableEffect(Unit) {
 *     tracker.enter()
 *     onDispose { tracker.exit() }
 * }
 * ```
 */
class ScreenTracker(
    private val analytics: Analytics,
    private val screenName: String,
) {
    private var enterTimeMs: Long = 0L

    fun enter(source: String? = null) {
        enterTimeMs = System.currentTimeMillis()
        analytics.log(
            AnalyticsEvents.SCREEN_VIEW,
            buildMap {
                put("screen_name", screenName)
                if (source != null) put("source", source)
            },
        )
    }

    fun exit() {
        if (enterTimeMs == 0L) return
        val durationSeconds = (System.currentTimeMillis() - enterTimeMs) / 1000
        analytics.log(
            AnalyticsEvents.SCREEN_EXIT,
            mapOf(
                "screen_name" to screenName,
                "duration_seconds" to durationSeconds.toInt(),
            ),
        )
        enterTimeMs = 0L
    }
}
