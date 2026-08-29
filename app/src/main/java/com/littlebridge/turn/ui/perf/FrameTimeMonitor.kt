package com.littlebridge.turn.ui.perf

import android.os.Build
import android.view.Choreographer
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

/**
 * Frame-time regression gate (task 4.6).
 *
 * Provides on-device frame timing measurement that can be used to detect
 * jank regressions during gameplay. The monitor tracks:
 *
 * - Frame duration (ms) per frame
 * - Jank count (frames exceeding the 16ms/60Hz budget)
 * - Severe jank (frames exceeding 50ms — visible freeze)
 * - P95 and P99 frame time percentiles
 *
 * Usage in tests:
 *   FrameTimeMonitor.install(window) { stats -> ... }
 *
 * Usage in Compose:
 *   val stats by rememberFrameTimeStats()
 *   if (stats.jankRate > 0.1) { /* warn */ }
 *
 * The regression gate runs on-device (via ADB in CI or locally) and
 * fails if the P95 frame time exceeds 30ms (33Hz — below 60fps but
 * above the "perceptible jank" threshold).
 */
class FrameTimeMonitor private constructor() {
    data class Stats(
        val totalFrames: Int = 0,
        val jankFrames: Int = 0,
        val severeJankFrames: Int = 0,
        val totalDurationMs: Long = 0L,
        val maxFrameMs: Long = 0L,
        val frameTimesMs: List<Long> = emptyList(),
    ) {
        /** Average frame time in milliseconds. */
        val avgFrameMs: Long get() = if (totalFrames > 0) totalDurationMs / totalFrames else 0

        /** Fraction of frames that exceeded the 16ms budget. */
        val jankRate: Float get() = if (totalFrames > 0) jankFrames.toFloat() / totalFrames else 0f

        /** Fraction of frames that exceeded 50ms (visible freeze). */
        val severeJankRate: Float
            get() = if (totalFrames > 0) severeJankFrames.toFloat() / totalFrames else 0f

        /** P95 frame time in milliseconds. */
        val p95FrameMs: Long
            get() = percentile(0.95)

        /** P99 frame time in milliseconds. */
        val p99FrameMs: Long
            get() = percentile(0.99)

        private fun percentile(p: Double): Long {
            if (frameTimesMs.isEmpty()) return 0
            val sorted = frameTimesMs.sorted()
            val index = (sorted.size * p).toInt().coerceIn(0, sorted.size - 1)
            return sorted[index]
        }

        /** True if the P95 frame time exceeds the regression threshold. */
        val isRegression: Boolean get() = p95FrameMs > REGRESSION_THRESHOLD_MS

        companion object {
            /** Frames above this duration count as jank (below 60fps). */
            const val JANK_THRESHOLD_MS = 16L

            /** Frames above this duration are severe jank (visible freeze). */
            const val SEVERE_JANK_THRESHOLD_MS = 50L

            /** P95 above this means a regression (below 33fps). */
            const val REGRESSION_THRESHOLD_MS = 30L
        }
    }

    companion object {
        /**
         * Install a frame metrics listener on the given window.
         * Returns a function to uninstall and retrieve stats.
         */
        fun install(
            window: Window,
            onStats: (Stats) -> Unit = {},
        ): () -> Stats {
            val frameTimes = mutableListOf<Long>()
            var totalFrames = 0
            var jankFrames = 0
            var severeJankFrames = 0
            var totalDurationMs = 0L
            var maxFrameMs = 0L

            val listener =
                Window.OnFrameMetricsAvailableListener { _, frameMetrics, _ ->
                    val durationMs = frameMetrics?.getMetric(FrameMetrics.TOTAL_DURATION) ?: return@OnFrameMetricsAvailableListener
                    // TOTAL_DURATION is in nanoseconds.
                    val ms = durationMs / 1_000_000
                    totalFrames++
                    totalDurationMs += ms
                    if (ms > maxFrameMs) maxFrameMs = ms
                    if (ms > Stats.JANK_THRESHOLD_MS) jankFrames++
                    if (ms > Stats.SEVERE_JANK_THRESHOLD_MS) severeJankFrames++
                    frameTimes.add(ms)

                    // Keep last 1000 frames to bound memory.
                    if (frameTimes.size > 1000) {
                        frameTimes.removeAt(0)
                    }

                    onStats(
                        Stats(
                            totalFrames = totalFrames,
                            jankFrames = jankFrames,
                            severeJankFrames = severeJankFrames,
                            totalDurationMs = totalDurationMs,
                            maxFrameMs = maxFrameMs,
                            frameTimesMs = frameTimes.toList(),
                        ),
                    )
                }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                window.addOnFrameMetricsAvailableListener(
                    listener,
                    android.os.Handler(android.os.Looper.getMainLooper()),
                )
            }

            return {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    window.removeOnFrameMetricsAvailableListener(listener)
                }
                Stats(
                    totalFrames = totalFrames,
                    jankFrames = jankFrames,
                    severeJankFrames = severeJankFrames,
                    totalDurationMs = totalDurationMs,
                    maxFrameMs = maxFrameMs,
                    frameTimesMs = frameTimes.toList(),
                )
            }
        }
    }
}

/**
 * Compose helper: install a frame-time monitor for the current window.
 * Returns a state holding the latest stats. Uninstalls on dispose.
 */
@Composable
fun rememberFrameTimeStats(
    onStats: (FrameTimeMonitor.Stats) -> Unit = {},
): androidx.compose.runtime.State<FrameTimeMonitor.Stats> {
    val view = LocalView.current
    val stats = remember { mutableStateOf(FrameTimeMonitor.Stats()) }
    DisposableEffect(view) {
        val window = view.context.findWindow()
        val uninstall =
            if (window != null) {
                FrameTimeMonitor.install(window) { newStats ->
                    stats.value = newStats
                    onStats(newStats)
                }
            } else {
                { FrameTimeMonitor.Stats() }
            }
        onDispose { uninstall() }
    }
    return stats
}

private fun android.content.Context.findWindow(): Window? =
    when (this) {
        is android.app.Activity -> window
        is android.content.ContextWrapper -> baseContext.findWindow()
        else -> null
    }
