package com.littlebridge.turn.presentation.settings

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.littlebridge.turn.app.TurnApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Daily reminders toggle must never persist `true` when scheduling
 * fails, and must roll back a partially scheduled chain.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class DailyReminderToggleWriterTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun enableDoesNotPersistWhenSchedulingFails() {
        var persisted: Boolean? = null
        var failures = 0
        var cancellations = 0

        DailyReminderToggleWriter(
            context = context,
            onPersist = { persisted = it },
            onScheduleFailed = { failures++ },
            scheduleDaily = { throw IllegalStateException("scheduling failed") },
            cancelDaily = { cancellations++ },
            cancelWeekly = { cancellations++ },
        ).enable()

        assertEquals(null, persisted)
        assertEquals(1, failures)
        assertEquals(2, cancellations)
    }
}

/** Success counterpart, using the real app initialization path. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = TurnApplication::class)
class DailyReminderToggleWriterSuccessTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun enablePersistsOnlyAfterBothSchedulersQueueTheirWork() {
        var persisted: Boolean? = null
        var failures = 0

        DailyReminderToggleWriter(
            context = context,
            onPersist = { persisted = it },
            onScheduleFailed = { failures++ },
        ).enable()

        assertEquals(true, persisted)
        assertEquals(0, failures)
        assertTrue(queued("turn_daily_reminder").single().state == WorkInfo.State.ENQUEUED)
        assertTrue(queued("turn_weekly_recap").single().state == WorkInfo.State.ENQUEUED)
    }

    private fun queued(name: String): List<WorkInfo> = WorkManager.getInstance(context).getWorkInfosForUniqueWork(name).get()
}
