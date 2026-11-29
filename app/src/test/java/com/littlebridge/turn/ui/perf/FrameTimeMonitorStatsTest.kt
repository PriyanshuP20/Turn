package com.littlebridge.turn.ui.perf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure stats checks for the frame-time gate (audit P1-7). */
class FrameTimeMonitorStatsTest {
    @Test
    fun p95RegressionUsesTheExistingThirtyMillisecondThreshold() {
        val fast =
            FrameTimeMonitor.Stats(
                totalFrames = 100,
                frameTimesMs = List(100) { 12L },
            )
        val janky =
            FrameTimeMonitor.Stats(
                totalFrames = 100,
                frameTimesMs = List(99) { 12L } + listOf(45L),
            )

        assertFalse(fast.isRegression)
        // P95 of 99 twelve-ms frames + 1 forty-five-ms frame is still 12ms;
        // a sustained regression must exceed the threshold at P95.
        assertFalse(janky.isRegression)
        assertTrue(
            FrameTimeMonitor
                .Stats(
                    totalFrames = 100,
                    frameTimesMs = List(94) { 12L } + List(6) { 45L },
                ).isRegression,
        )
        assertEquals(30L, FrameTimeMonitor.Stats.REGRESSION_THRESHOLD_MS)
    }

    @Test
    fun averagesAndJankRatesAreComputedFromAllFrames() {
        val stats =
            FrameTimeMonitor.Stats(
                totalFrames = 4,
                jankFrames = 1,
                severeJankFrames = 1,
                totalDurationMs = 80L,
                maxFrameMs = 55L,
                frameTimesMs = listOf(10L, 10L, 15L, 45L),
            )

        assertEquals(20L, stats.avgFrameMs)
        assertEquals(0.25f, stats.jankRate)
        assertEquals(0.25f, stats.severeJankRate)
        assertEquals(55L, stats.maxFrameMs)
    }
}
