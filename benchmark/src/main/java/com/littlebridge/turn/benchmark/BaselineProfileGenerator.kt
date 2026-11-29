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
 * Generates a baseline profile by pre-compiling measured hot code paths.
 * The improvement is **unmeasured** until a Macrobenchmark A/B run with and
 * without the packaged profile has been performed on a target device.
 *
 * Generation is an EXTERNAL, device-backed action (API 33+ or rooted):
 *   ./gradlew :app:generateBaselineProfile -Pturn.measurementSigning=true
 *
 * FX-72: the generator no longer writes into `src`. The plugin outputs to
 * `app/build/` only (`saveInSrc = false`). A real profile must be reviewed
 * and committed as `app/src/main/baseline-prof.txt` before AGP packages AOT
 * hot-path hints into release builds. No fabricated profile is committed;
 * SM-X115 currently rejects BaselineProfileRule's pm dump-profiles output.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect("com.littlebridge.turn") {
        pressHome()
        // Explicit shell start: some devices don't implement the gfxinfo
        // launch confirmation used by startActivityAndWait().
        device.executeShellCommand("am start -n com.littlebridge.turn/com.littlebridge.turn.MainActivity")
        device.wait(Until.hasObject(By.text("TURN")), 10_000)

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
