package com.littlebridge.turn.data.update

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
import com.littlebridge.turn.R

/**
 * System-notification companion for flexible (soft) updates.
 *
 * Shows live download progress while the update downloads and swaps to a
 * "ready to install" notification once Play reports DOWNLOADED. Silent,
 * low-importance channel — the in-app banner/snackbar stays the primary
 * UI; this keeps the state visible if the user leaves the app mid-download.
 */
class UpdateNotifier(
    private val context: Context,
) {
    companion object {
        private const val TAG = "UpdateNotifier"
        private const val CHANNEL_ID = "turn_app_update"
        private const val NOTIFICATION_ID = 7301
    }

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.update_notification_channel),
                    NotificationManager.IMPORTANCE_LOW,
                )
            context
                .getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }

    /** Progress notification; [percent] null → indeterminate spinner. */
    fun showProgress(percent: Int?) {
        if (!canNotify()) return
        val builder =
            baseBuilder()
                .setContentTitle(context.getString(R.string.update_notification_downloading))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
        if (percent != null) {
            builder
                .setContentText(context.getString(R.string.update_notification_progress, percent))
                .setProgress(100, percent, false)
        } else {
            builder.setProgress(0, 0, true)
        }
        post(builder)
    }

    /** Download finished — the in-app snackbar is the primary restart path. */
    fun showReadyToInstall() {
        if (!canNotify()) return
        post(
            baseBuilder()
                .setContentTitle(context.getString(R.string.update_notification_ready_title))
                .setContentText(context.getString(R.string.update_notification_ready_body))
                .setAutoCancel(true),
        )
    }

    fun cancel() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    private fun baseBuilder(): NotificationCompat.Builder =
        NotificationCompat
            .Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openAppIntent())

    private fun openAppIntent(): PendingIntent? {
        val intent =
            context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: return null
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun post(builder: NotificationCompat.Builder) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        }.onFailure { Log.w(TAG, "notify failed: ${it.message}") }
    }
}
