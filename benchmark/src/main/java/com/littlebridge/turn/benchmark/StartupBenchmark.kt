package com.littlebridge.turn.benchmark

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Startup benchmark (task 4.5): measures cold start time.
 *
 * Run on a connected device:
 *   ./gradlew :benchmark:connectedBenchmarkAndroidTest
 *
 * Results are written to:
 *   benchmark/build/outputs/connected_android_test_additional_output/
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @Test
    fun coldStartup() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageName = "com.littlebridge.turn"

        // Kill the app for a true cold start.
        device.executeShellCommand("am force-stop $packageName")

        // Get the launch intent.
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)!!
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)

        // Measure startup.
        val startTime = System.currentTimeMillis()
        context.startActivity(intent)

        // Wait for the home screen to appear.
        device.wait(
            Until.hasObject(By.text("TURN")),
            10_000,
        )
        val endTime = System.currentTimeMillis()

        println("StartupBenchmark: cold start = ${endTime - startTime}ms")
    }

    @Test
    fun warmStartup() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageName = "com.littlebridge.turn"

        // App should already be running from coldStartup — press home.
        device.pressHome()

        // Get the launch intent.
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)!!
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)

        // Measure warm start.
        val startTime = System.currentTimeMillis()
        context.startActivity(intent)

        // Wait for the home screen.
        device.wait(
            Until.hasObject(By.text("TURN")),
            5_000,
        )
        val endTime = System.currentTimeMillis()

        println("StartupBenchmark: warm start = ${endTime - startTime}ms")
    }
}
