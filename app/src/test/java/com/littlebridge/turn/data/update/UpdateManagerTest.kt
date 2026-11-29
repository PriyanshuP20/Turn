package com.littlebridge.turn.data.update

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UpdateManager orchestration coverage (audit P1-15). The version decision
 * engine itself has its own tests; these verify that the manager publishes
 * the right UI state and that a non-actionable state never launches Play.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class UpdateManagerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private class FakeVersionProvider(
        private val code: Long,
    ) : VersionProvider {
        override fun getVersionCode(): Long = code

        override fun getVersionName(): String = "1.0.7"
    }

    private fun manager(currentCode: Long): UpdateManager {
        // Seed the same cache the repository reads on construction, so the
        // manager decides from a real (offline) cached config.
        context
            .getSharedPreferences("update_config_cache", Context.MODE_PRIVATE)
            .edit()
            .putLong("cached_force_update_version", 9L)
            .putLong("cached_soft_update_version", 10L)
            .putLong("cached_config_fetched_at", System.currentTimeMillis())
            .apply()
        val provider = FakeVersionProvider(currentCode)
        return UpdateManager(
            configRepository = UpdateConfigRepository(context),
            checker = UpdateChecker(provider),
            versionProvider = provider,
            context = context,
        )
    }

    @Test
    fun belowForceThresholdPublishesForceState() {
        val manager = manager(8L)
        assertEquals(UpdateUiState.Checking, manager.state.value)

        manager.evaluate()

        assertEquals(UpdateUiState.ForceUpdate(9L, "1.0.7"), manager.state.value)
        assertTrue(manager.isForceUpdateRequired())
    }

    @Test
    fun atForceThresholdPublishesSoftState() {
        val manager = manager(9L)
        manager.evaluate()

        assertEquals(UpdateUiState.SoftUpdate(10L, "1.0.7"), manager.state.value)
        assertFalse(manager.isForceUpdateRequired())
    }

    @Test
    fun currentVersionPublishesUpToDate() {
        val manager = manager(10L)
        manager.evaluate()

        assertEquals(UpdateUiState.UpToDate, manager.state.value)
    }

    @Test
    fun recheckReevaluatesWithoutChangingAnUpToDateState() {
        val manager = manager(11L)
        manager.evaluate()
        manager.recheck()

        assertEquals(UpdateUiState.UpToDate, manager.state.value)
        assertFalse(manager.isForceUpdateRequired())
    }

    @Test
    fun startUpdateWithoutActionableStateIsANoOpButMarksAttempt() =
        runTest {
            val manager = manager(10L)
            manager.evaluate()

            val activity = Robolectric.buildActivity(android.app.Activity::class.java).setup().get()
            assertFalse(manager.startUpdate(activity))
            assertTrue(manager.wasUpdateAttempted())
            assertEquals(UpdateUiState.UpToDate, manager.state.value)
        }

    @Test
    fun fetchAndEvaluateUsesCachedConfigWhenFirebaseIsUnavailable() =
        runTest {
            val manager = manager(9L)
            manager.fetchAndEvaluate()

            assertEquals(UpdateUiState.SoftUpdate(10L, "1.0.7"), manager.state.value)
        }
}
