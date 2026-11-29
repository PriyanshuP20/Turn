package com.littlebridge.turn.data.notifications.nudge

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.littlebridge.turn.MainActivity
import com.littlebridge.turn.R
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.notifications.TurnWorkManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Worker that fires a local notification nudge (PRD §8, §9).
 *
 * Flow:
 * 1. Load config from NotificationConfigRepository
 * 2. Check all preconditions (enabled, permission, messages, anti-spam)
 * 3. Select a random message (with anti-repeat)
 * 4. Fire notification
 * 5. Record state
 * 6. Schedule next notification
 */
class LocalNudgeWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    companion object {
        private const val TAG = "LocalNudgeWorker"
        const val WORK_NAME = "turn_local_nudge"
        const val CHANNEL_ID = "user_nudges"
        private const val NOTIFICATION_ID_BASE = 6000

        internal fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel =
                    NotificationChannel(
                        CHANNEL_ID,
                        "Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = "Re-engagement reminders"
                    }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Nudge worker running")
        val context = applicationContext

        val configRepo = NotificationConfigRepository(context)
        val config = configRepo.config.value

        // Every early-out MUST still schedule the next run — returning
        // without scheduleNext silently ends the whole nudge chain.
        // 1. Check if enabled
        if (!config.enabled) {
            Log.d(TAG, "Notifications disabled — skipping")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        // 2. Check permission
        if (!NotificationPermissionManager(context).hasPermission()) {
            Log.d(TAG, "No notification permission — skipping")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        // 2b. Don't fire while the app is in the foreground (PRD §20/§21) —
        //     a nudge popping up mid-game is noise, not re-engagement.
        if (LocalNudgeScheduler.isAppInForeground) {
            Log.d(TAG, "App in foreground — skipping this tick")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        // 3. Check valid messages
        if (config.messages.isEmpty()) {
            Log.d(TAG, "No valid messages — skipping")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        // 4. Check anti-spam (daily count)
        val persistence = NotificationPersistence(context)
        val dailyCount = persistence.getDailyCount()
        if (dailyCount >= config.maxPerDay) {
            Log.d(TAG, "Daily limit reached ($dailyCount/${config.maxPerDay}) — skipping")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        // 5. Select random message with anti-repeat
        val messageProvider = NotificationMessageProvider()
        val lastKey = persistence.lastMessageKey.first()
        val selection = messageProvider.getRandomMessage(config.messages, lastKey)
        if (selection == null) {
            Log.w(TAG, "Message selection failed — skipping")
            scheduleNext(context, config.intervalMinutes)
            return Result.success()
        }

        val (messageIndex, messageText) = selection
        val notificationId = NOTIFICATION_ID_BASE + System.currentTimeMillis().toInt() % 1000

        // 6. Fire notification
        ensureChannel(context)
        val fired = fireNotification(context, messageText, messageIndex, notificationId)

        if (fired) {
            // 7. Record state
            persistence.recordNotification(messageIndex)

            // 8. Analytics
            val analytics = NotificationAnalytics(Analytics(context))
            analytics.logFired(messageIndex, "local_nudge_$notificationId")

            Log.d(TAG, "Notification fired: id=$notificationId, messageIndex=$messageIndex")
        }

        // 9. Schedule next
        scheduleNext(context, config.intervalMinutes)
        return Result.success()
    }

    internal fun fireNotification(
        context: Context,
        messageText: String,
        messageIndex: Int,
        notificationId: Int,
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "No notification permission — not firing")
            return false
        }

        val intent =
            Intent(context, MainActivity::class.java).apply {
                action = "com.littlebridge.turn.NUDGE"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("notification_id", notificationId)
                putExtra("message_key", messageIndex)
            }
        val pendingIntent =
            PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(messageText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    internal fun scheduleNext(
        context: Context,
        intervalMinutes: Long,
    ) {
        val effectiveInterval =
            if (intervalMinutes < LocalNotificationConfig.MIN_INTERVAL_MINUTES) {
                LocalNotificationConfig.FALLBACK_INTERVAL_MINUTES
            } else {
                intervalMinutes
            }

        val request =
            OneTimeWorkRequestBuilder<LocalNudgeWorker>()
                .setInitialDelay(effectiveInterval, TimeUnit.MINUTES)
                .setInputData(workDataOf("scheduled_at" to System.currentTimeMillis()))
                .build()

        TurnWorkManager.get(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
        Log.d(TAG, "Scheduled next nudge in $effectiveInterval minutes")
    }
}
