package com.littlebridge.turn.data.notifications.nudge

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Handles POST_NOTIFICATIONS permission (PRD §7).
 *
 * Permission UX is handled separately from the notification engine.
 * The engine only checks whether permission is granted.
 */
class NotificationPermissionManager(private val context: Context) {

    /** True if notification permission is granted. */
    fun hasPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Pre-Android 13 — permission granted at install time
        }
    }

    /** Request notification permission from an Activity. */
    fun requestPermission(activity: Activity) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_CODE,
            )
        }
    }

    companion object {
        const val REQUEST_CODE = 1001
    }
}
