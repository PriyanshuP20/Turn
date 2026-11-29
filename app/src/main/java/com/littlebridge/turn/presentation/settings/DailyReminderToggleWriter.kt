package com.littlebridge.turn.presentation.settings

import android.content.Context
import android.util.Log
import com.littlebridge.turn.data.notifications.DailyReminderScheduler
import com.littlebridge.turn.data.notifications.WeeklyRecapScheduler

/**
 * Write-through for the Daily reminders toggle.
 *
 * Enable schedules both jobs first and only persists the preference when
 * scheduling succeeded. A failed schedule rolls back any partial work and
 * leaves the stored flag unchanged so the toggle stays off.
 *
 * Scheduler functions are injectable so failure handling can be exercised
 * without depending on WorkManager's process-wide singleton in JVM tests.
 */
internal class DailyReminderToggleWriter(
    private val context: Context,
    private val onPersist: (Boolean) -> Unit,
    private val onScheduleFailed: () -> Unit,
    private val scheduleDaily: (Context) -> Unit = DailyReminderScheduler::enable,
    private val scheduleWeekly: (Context) -> Unit = WeeklyRecapScheduler::enable,
    private val cancelDaily: (Context) -> Unit = DailyReminderScheduler::disable,
    private val cancelWeekly: (Context) -> Unit = WeeklyRecapScheduler::disable,
) {
    fun enable() {
        try {
            scheduleDaily(context)
            scheduleWeekly(context)
        } catch (failure: IllegalStateException) {
            Log.w(TAG, "Daily reminder scheduling failed; keeping toggle off", failure)
            // A partially scheduled chain must not fire while the setting is off.
            runCatching { cancelDaily(context) }
            runCatching { cancelWeekly(context) }
            onScheduleFailed()
            return
        }
        onPersist(true)
    }

    fun disable() {
        onPersist(false)
        cancelDaily(context)
        cancelWeekly(context)
    }

    private companion object {
        const val TAG = "DailyReminderToggle"
    }
}
