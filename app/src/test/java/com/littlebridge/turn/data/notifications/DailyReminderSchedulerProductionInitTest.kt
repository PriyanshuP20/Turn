package com.littlebridge.turn.data.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.littlebridge.turn.app.TurnApplication
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Production WorkManager path: [TurnApplication] is the sole initializer and
 * the test must not call `WorkManager.initialize()` itself. If the startup
 * initializer is removed without the app providing Configuration.Provider,
 * enable() throws and nothing is queued.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = TurnApplication::class)
class DailyReminderSchedulerProductionInitTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun enableQueuesDailyReminderWithoutTestTimeInitialization() {
        DailyReminderScheduler.enable(context)

        val queued = queuedDailyReminders()
        assertEquals(1, queued.size)
        assertEquals(WorkInfo.State.ENQUEUED, queued.single().state)
    }

    private fun queuedDailyReminders(): List<WorkInfo> =
        WorkManager
            .getInstance(context)
            .getWorkInfosForUniqueWork("turn_daily_reminder")
            .get()
}
