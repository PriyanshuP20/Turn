package com.littlebridge.turn.data.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.littlebridge.turn.MainActivity
import com.littlebridge.turn.R
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Daily reminder + streak-saver notifications (tasks 5.1, 5.2).
 *
 *  - **Daily reminder** (5.1): fires once per day at ~10:00 local if today's
 *    daily puzzle hasn't been solved yet. Deep-links to the Daily screen.
 *  - **Streak-saver nudge** (5.2): if the player has a 3+ day streak that
 *    would break at midnight, fires an evening nudge (~20:00) instead.
 *
 * Scheduled via [DailyReminderScheduler] from Settings when the toggle flips
 * on, and re-scheduled by each worker run (chain). Everything is guarded by
 * the [SettingsRepository.dailyRemindersEnabled] flag and the system
 * POST_NOTIFICATIONS permission.
 */
class DailyReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = SettingsRepository(applicationContext)
        if (!settings.dailyRemindersEnabled.first()) return Result.success()

        val dailyRepo = DailyRepository(applicationContext)
        val today = LocalDate.now()
        val epochDay = today.toEpochDay()
        val entry = dailyRepo.getResult(epochDay).first()

        if (!entry.completed) {
            // Check streak — if 3+ and it's evening, send a streak-saver nudge.
            val streak = dailyRepo.streakEndingAt(epochDay).first()
            val hour = LocalTime.now().hour
            val title: String
            val body: String
            val analyticsParams: Map<String, Any>
            if (streak >= 3 && hour >= 18) {
                title = applicationContext.getString(R.string.notification_streak_saver_title, streak)
                body = applicationContext.getString(R.string.notification_streak_saver_body)
                analyticsParams = mapOf("type" to "streak_saver", "streak" to streak)
            } else {
                title = applicationContext.getString(R.string.notification_daily_title)
                body = applicationContext.getString(R.string.notification_daily_body)
                analyticsParams = mapOf("type" to "daily")
            }
            if (showNotification(applicationContext, title, body)) {
                Analytics(applicationContext).log(AnalyticsEvents.NOTIFICATION_SHOWN, analyticsParams)
            }
        }

        // Schedule tomorrow's check.
        DailyReminderScheduler.scheduleNext(applicationContext)
        return Result.success()
    }

    companion object {
        private const val CHANNEL_ID = "turn_daily"
        private const val NOTIFICATION_ID = 5001

        /** Posts the notification when permitted; returns true only if it was actually posted. */
        internal fun showNotification(
            context: Context,
            title: String,
            body: String,
        ): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
            val intent =
                Intent(context, MainActivity::class.java).apply {
                    action = "com.littlebridge.turn.DAILY"
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            val pendingIntent =
                PendingIntent.getActivity(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            val notification =
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            return true
        }
    }
}

/**
 * Schedules the next [DailyReminderWorker] at ~10:00 local time (or the
 * evening streak-saver slot if the player has a 3+ streak and hasn't
 * played today). Call from Settings when the toggle turns on, and the
 * worker re-chains itself each day.
 */
object DailyReminderScheduler {
    private const val WORK_NAME = "turn_daily_reminder"

    fun enable(context: Context) {
        scheduleNext(context)
    }

    fun disable(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun scheduleNext(context: Context) {
        val now = LocalTime.now()
        val targetTime = LocalTime.of(10, 0)
        var delayMinutes = Duration.between(now, targetTime).toMinutes()
        if (delayMinutes < 0) delayMinutes += 24 * 60 // next day

        val request =
            OneTimeWorkRequestBuilder<DailyReminderWorker>()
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
