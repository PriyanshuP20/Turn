package com.littlebridge.turn.ui.perf

import android.util.Log
import androidx.compose.runtime.Composable
import com.littlebridge.turn.BuildConfig

private const val TAG = "FrameTimeQA"

/**
 * Debug/QA entry point for the frame-time gate (audit P1-7).
 *
 * Installed once at the root of the composition in debug builds only. It
 * logs a sampled summary roughly every two seconds at 60Hz:
 *
 *   adb logcat -s FrameTimeQA
 *
 * The gate threshold is the one already defined by [FrameTimeMonitor.Stats]:
 * P95 above 30ms is logged as a regression. Release builds compile the call
 * to a no-op; no frame listener is registered there.
 */
@Composable
fun FrameTimeQaMonitor() {
    if (!BuildConfig.DEBUG) return
    rememberFrameTimeStats { stats ->
        val message =
            "frames=${stats.totalFrames} avg=${stats.avgFrameMs}ms p95=${stats.p95FrameMs}ms " +
                "p99=${stats.p99FrameMs}ms max=${stats.maxFrameMs}ms " +
                "jankPct=${(stats.jankRate * 100f).toInt()} severeJankPct=${(stats.severeJankRate * 100f).toInt()}"
        if (stats.isRegression) {
            Log.w(TAG, "P95 regression (>${FrameTimeMonitor.Stats.REGRESSION_THRESHOLD_MS}ms): $message")
        } else {
            Log.d(TAG, message)
        }
    }
}
