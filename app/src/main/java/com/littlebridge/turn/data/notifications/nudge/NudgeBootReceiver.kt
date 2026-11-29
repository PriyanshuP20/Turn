package com.littlebridge.turn.data.notifications.nudge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Reschedules nudge notifications after device reboot (PRD §24).
 *
 * WorkManager automatically persists work across reboots, but this receiver
 * ensures the scheduler is re-initialized with the latest cached config
 * in case WorkManager's persistence was cleared.
 */
class NudgeBootReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "NudgeBootReceiver"
    }

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.MY_PACKAGE_REPLACED"
        ) {
            Log.d(TAG, "Boot/replaced received — rescheduling nudge")
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            scope.launch {
                val configRepo = NotificationConfigRepository(context)
                val analytics =
                    NotificationAnalytics(
                        com.littlebridge.turn.data.analytics
                            .Analytics(context),
                    )
                val persistence = NotificationPersistence(context)
                val scheduler = LocalNudgeScheduler(context, configRepo, analytics, persistence)
                scheduler.initialize()
            }
        }
    }
}
