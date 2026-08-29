package com.littlebridge.turn.data.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.progress.StatsRepository
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Weekly recap notification (task 5.3).
 *
 * Fires every Sunday evening (~18:00 local) with a summary of the
 * player's week: dailies completed, streak status, total turns.
 * Deep-links to the Stats screen so the player can see their full
 * journey.
 *
 * Scheduled alongside the daily reminder — re-chains itself each week.
 * Guarded by the same [SettingsRepository.dailyRemindersEnabled] flag.
 */
class WeeklyRecapWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = com.littlebridge.turn.data.progress.SettingsRepository(applicationContext)
        if (!settings.dailyRemindersEnabled.first()) return Result.success()

        val dailyRepo = DailyRepository(applicationContext)
        val statsRepo = StatsRepository(applicationContext)
        val today = LocalDate.now()

        // Count dailies completed this week (Mon–Sun).
        val weekStart = today.with(DayOfWeek.MONDAY)
        var dailiesThisWeek = 0
        var d = weekStart
        while (!d.isAfter(today)) {
            val entry = dailyRepo.getResult(d.toEpochDay()).first()
            if (entry.completed) dailiesThisWeek++
            d = d.plusDays(1)
        }

        val streak = dailyRepo.streakEndingAt(today.toEpochDay()).first()
        val totalTurns = statsRepo.totalTurns.first()

        // Build the recap message.
        val title = applicationContext.getString(com.littlebridge.turn.R.string.app_name) + " · Week"
        val body =
            buildString {
                append("📊 This week: $dailiesThisWeek/7 daily puzzles")
                if (streak > 0) append(" · $streak🔥 streak")
                append(" · $totalTurns total turns")
                if (dailiesThisWeek == 7) {
                    append(" · Perfect week! 🏆")
                } else if (dailiesThisWeek >= 5) {
                    append(" · Great pace! 💪")
                }
            }

        DailyReminderWorker.showNotification(applicationContext, title, body)

        // Schedule next week's recap.
        WeeklyRecapScheduler.scheduleNext(applicationContext)
        return Result.success()
    }
}

object WeeklyRecapScheduler {
    private const val WORK_NAME = "turn_weekly_recap"

    fun enable(context: Context) {
        scheduleNext(context)
    }

    fun disable(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun scheduleNext(context: Context) {
        val now = LocalTime.now()
        val targetTime = LocalTime.of(18, 0)
        var delayMinutes = Duration.between(now, targetTime).toMinutes()
        if (delayMinutes < 0) delayMinutes += 24 * 60

        // Add days until next Sunday.
        val today = LocalDate.now()
        val daysUntilSunday = (7 - today.dayOfWeek.value) % 7
        delayMinutes += daysUntilSunday * 24 * 60

        // If today is Sunday and it's before 18:00, use today.
        if (daysUntilSunday == 0 && delayMinutes < 24 * 60) {
            // Already calculated correctly.
        }

        val request =
            OneTimeWorkRequestBuilder<WeeklyRecapWorker>()
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .setInputData(workDataOf("scheduled_at" to System.currentTimeMillis()))
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}
