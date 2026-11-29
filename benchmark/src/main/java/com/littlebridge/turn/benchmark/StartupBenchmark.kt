package com.littlebridge.turn.benchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real Macrobenchmark startup measurement (audit P1-7).
 *
 * Run on a connected device (API 33+ or rooted):
 *   ./gradlew :benchmark:connectedBenchmarkAndroidTest
 *
 * Results (including `frameDurationCpuMs` percentiles used by the CI
 * frame-time gate) are written to:
 *   benchmark/build/outputs/connected_android_test_additional_output/
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun coldStartup() =
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
            startupMode = StartupMode.COLD,
            iterations = ITERATIONS,
        ) {
            pressHome()
            shellStartAndWaitForHome()
        }

    @Test
    fun warmStartup() =
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
            startupMode = StartupMode.WARM,
            iterations = ITERATIONS,
        ) {
            pressHome()
            shellStartAndWaitForHome()
        }

    /**
     * Steady-state frame-time gate. Startup frames are excluded so the
     * existing 30ms P95 threshold applies to the same kind of frames the
     * in-app FrameTimeMonitor samples during gameplay.
     */
    @Test
    fun homeFrameTime() =
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            startupMode = StartupMode.WARM,
            iterations = ITERATIONS,
            setupBlock = {
                pressHome()
                shellStartAndWaitForHome()
            },
        ) {
            // Hold the home board still long enough to collect steady frames.
            Thread.sleep(STEADY_STATE_MS)
        }

    private companion object {
        const val ITERATIONS = 5
        const val STEADY_STATE_MS = 2_000L
    }
}

/**
 * Some devices don't implement the gfxinfo-based launch confirmation used
 * by [androidx.benchmark.macro.MacrobenchmarkScope.startActivityAndWait].
 * An explicit shell start + UiAutomator wait works everywhere and still
 * exercises the full cold-start path (audit P1-7).
 */
private fun androidx.benchmark.macro.MacrobenchmarkScope.shellStartAndWaitForHome() {
    device.executeShellCommand("am start -n $TARGET_PACKAGE/$TARGET_PACKAGE.MainActivity")
    device.wait(Until.hasObject(By.text("TURN")), 10_000)
}

private const val TARGET_PACKAGE = "com.littlebridge.turn"
