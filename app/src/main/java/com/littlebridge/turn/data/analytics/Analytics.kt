package com.littlebridge.turn.data.analytics

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Canonical event names — swap-ready for Firebase Analytics / Crashlytics. */
object AnalyticsEvents {
    const val LEVEL_START = "level_start"
    const val LEVEL_WIN = "level_win"
    const val LEVEL_FAIL = "level_fail"
    const val LEVEL_RESTART = "level_restart"
    const val HINT_USED = "hint_used"
    const val DAILY_COMPLETE = "daily_complete"
}

private val Context.analyticsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_analytics")

/**
 * Minimal analytics sink (task 1.12). Every event is logged to Logcat for
 * development and persisted to DataStore as a bounded ring buffer, so the
 * event *layer* is real and testable today. Swapping in Firebase Analytics
 * means mirroring `log()` calls to `FirebaseAnalytics` — the call sites
 * (`GameScreen` win/fail/hint flows) never change.
 *
 * Crash reporting (Crashlytics/Bugsnag) still needs a backend project +
 * `google-services.json` / API key — tracked in [docs/BACKEND_TRACKER.md].
 */
class Analytics(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val applicationContext = context.applicationContext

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

    /** Compact, readable one-line encoding (JSON-ish, dependency-free). */
    private fun jsonLine(map: Map<String, Any>): String =
        map.entries.joinToString(separator = ",") { (k, v) -> "$k=${v.toString().replace('"', '\'')}" }

    companion object {
        private const val TAG = "TurnAnalytics"
    }
}
