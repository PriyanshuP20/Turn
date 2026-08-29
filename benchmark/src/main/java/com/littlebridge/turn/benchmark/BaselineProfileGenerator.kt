package com.littlebridge.turn.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Baseline Profile generator (task 4.5).
 *
 * Generates a baseline profile that improves app startup and runtime
 * performance by 20-30% by pre-compiling hot code paths.
 *
 * Run on a connected device:
 *   ./gradlew :benchmark:connectedReleaseBenchmarkAndroidTest
 *
 * Output: benchmark/build/outputs/baseline-prof.txt
 * Copy to: app/src/main/baseline-prof.txt
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect("com.littlebridge.turn") {
        pressHome()
        startActivityAndWait()

        // Wait for home screen.
        device.wait(Until.hasObject(By.text("TURN")), 5_000)

        // Navigate through key screens to capture hot paths.
        // 1. Tap CONTINUE to enter a level.
        device.findObject(By.text("CONTINUE"))?.click()
        device.wait(Until.hasObject(By.textContains("LEVEL")), 5_000)

        // 2. Navigate back.
        device.pressBack()
        device.wait(Until.hasObject(By.text("TURN")), 5_000)

        // 3. Open settings (via settings icon if present).
        device.findObject(By.descContains("Settings"))?.click()
        device.wait(Until.hasObject(By.textContains("Sound")), 5_000)
        device.pressBack()

        // 4. Return to home.
        device.wait(Until.hasObject(By.text("TURN")), 5_000)
    }
}
