package com.littlebridge.turn.data.notifications.nudge

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.littlebridge.turn.data.notifications.TurnWorkManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Schedules and manages the local notification nudge lifecycle (PRD §9, §12, §13).
 *
 * Responsibilities:
 * - Schedule periodic nudge notifications via WorkManager
 * - Cancel scheduled work when feature is disabled
 * - Reschedule when config changes (interval, messages, enable flag)
 * - Handle foreground awareness (don't fire while app is active)
 */
class LocalNudgeScheduler(
    context: Context,
    private val configRepo: NotificationConfigRepository,
    private val analytics: NotificationAnalytics,
    private val persistence: NotificationPersistence,
) {
    companion object {
        private const val TAG = "NudgeScheduler"

        /**
         * Process-wide foreground flag (PRD §20/§21 — "don't fire while the
         * app is active").  Lives on the companion so [LocalNudgeWorker] —
         * which has no reference to the scheduler instance — can read it.
         */
        @Volatile
        var isAppInForeground: Boolean = false
            private set

        internal fun setForeground(foreground: Boolean) {
            isAppInForeground = foreground
        }
    }

    private val appContext = context.applicationContext

    /** Current scheduler state (PRD §27). */
    @Volatile
    var state: NotificationSchedulerState = NotificationSchedulerState.DISABLED
        private set

    /** Whether the app is currently in the foreground (PRD §20, §21). */
    val appInForeground: Boolean
        get() = isAppInForeground

    /**
     * Initialize the scheduler — call on app startup.
     * Fetches config, checks preconditions, and schedules if appropriate.
     */
    suspend fun initialize() {
        Log.d(TAG, "Initializing nudge scheduler")
        val config = configRepo.fetchAndActivate()
        analytics.logConfigLoaded(config.enabled, config.intervalMinutes, config.messages.size)

        if (config.isValid) {
            schedule(config)
        } else {
            Log.d(TAG, "Config invalid or disabled — not scheduling")
            state =
                if (!config.enabled) {
                    NotificationSchedulerState.DISABLED
                } else {
                    NotificationSchedulerState.ERROR
                }
            if (!config.enabled) {
                cancel()
            }
        }
    }

    /**
     * Schedule or reschedule based on current config.
     */
    suspend fun schedule(config: LocalNotificationConfig) {
        if (!config.isValid) {
            Log.w(TAG, "Cannot schedule — config invalid")
            analytics.logScheduleFailed("invalid_config")
            state = NotificationSchedulerState.ERROR
            return
        }

        // Check config hash for change detection (PRD §29)
        val newHash = configRepo.configHash(config)
        val oldHash = persistence.configHash.first()
        val configUnchanged = newHash == oldHash
        if (!configUnchanged) {
            Log.d(TAG, "Config changed — rescheduling")
            analytics.logConfigChanged(oldHash, newHash)
            persistence.setConfigHash(newHash)
            cancel()
        }

        val request =
            OneTimeWorkRequestBuilder<LocalNudgeWorker>()
                .setInitialDelay(config.intervalMinutes, TimeUnit.MINUTES)
                .build()

        val workManager =
            workManagerOrNull() ?: run {
                Log.w(TAG, "WorkManager unavailable — cannot schedule")
                analytics.logScheduleFailed("workmanager_unavailable")
                state = NotificationSchedulerState.ERROR
                return
            }
        // REPLACE on every cold start resets the countdown (audit P1-12).
        // If the config is unchanged, KEEP preserves the in-flight timer;
        // only a real config change replaces it.
        workManager.enqueueUniqueWork(
            LocalNudgeWorker.WORK_NAME,
            if (configUnchanged) ExistingWorkPolicy.KEEP else ExistingWorkPolicy.REPLACE,
            request,
        )

        state = NotificationSchedulerState.SCHEDULED
        analytics.logScheduled(0, config.intervalMinutes)
        Log.d(TAG, "Scheduled nudge in ${config.intervalMinutes} minutes")
    }

    /**
     * Cancel all scheduled nudge work (PRD §12).
     */
    fun cancel() {
        workManagerOrNull()?.cancelUniqueWork(LocalNudgeWorker.WORK_NAME)
        state = NotificationSchedulerState.DISABLED
        analytics.logCancelled("disabled")
        Log.d(TAG, "Cancelled nudge work")
    }

    /**
     * WorkManager can be unavailable (provider disabled, test environments)
     * — never let it crash the app boot chain.
     */
    private fun workManagerOrNull(): WorkManager? = runCatching { TurnWorkManager.get(appContext) }.getOrNull()

    /**
     * Fire a notification immediately (debug only — PRD §32).
     */
    suspend fun fireNow() {
        Log.d(TAG, "Debug: firing nudge now")
        val config = configRepo.config.value
        if (config.messages.isEmpty()) {
            Log.w(TAG, "No messages configured — cannot fire")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "No notification permission — skipping debug fire")
            return
        }

        val messageProvider = NotificationMessageProvider()
        val lastKey = persistence.lastMessageKey.first()
        val selection = messageProvider.getRandomMessage(config.messages, lastKey)
        if (selection != null) {
            val (index, text) = selection
            val notificationId = 6999 // Debug notification ID
            LocalNudgeWorker.ensureChannel(appContext)

            val intent =
                android.content.Intent(appContext, com.littlebridge.turn.MainActivity::class.java).apply {
                    action = "com.littlebridge.turn.NUDGE"
                    flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("notification_id", notificationId)
                    putExtra("message_key", index)
                }
            val pendingIntent =
                android.app.PendingIntent.getActivity(
                    appContext,
                    notificationId,
                    intent,
                    android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT,
                )

            val notification =
                androidx.core.app.NotificationCompat
                    .Builder(appContext, LocalNudgeWorker.CHANNEL_ID)
                    .setSmallIcon(com.littlebridge.turn.R.mipmap.ic_launcher)
                    .setContentTitle(appContext.getString(com.littlebridge.turn.R.string.app_name))
                    .setContentText(text)
                    .setStyle(
                        androidx.core.app.NotificationCompat
                            .BigTextStyle()
                            .bigText(text),
                    ).setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

            androidx.core.app.NotificationManagerCompat
                .from(appContext)
                .notify(notificationId, notification)
            persistence.recordNotification(index)
            analytics.logFired(index, "local_nudge_debug")
            Log.d(TAG, "Debug notification fired: messageIndex=$index")
        }
    }

    /** Called when app enters foreground (PRD §20, §21). */
    fun onForeground() {
        setForeground(true)
        Log.d(TAG, "App entered foreground")
    }

    /** Called when app enters background (PRD §20, §21). */
    fun onBackground() {
        setForeground(false)
        Log.d(TAG, "App entered background")
    }
}

/** Scheduler states (PRD §27). */
enum class NotificationSchedulerState {
    DISABLED,
    WAITING_FOR_PERMISSION,
    SCHEDULED,
    RUNNING,
    PAUSED,
    ERROR,
}
