package com.littlebridge.turn.data.update

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.tasks.await

/**
 * Handles Google Play In-App Updates (PRD §8, §9, §17, §18).
 *
 * - Force update → AppUpdateType.IMMEDIATE
 * - Soft update → AppUpdateType.FLEXIBLE
 *
 * Falls back to opening the Play Store listing if the in-app update API
 * is unavailable (PRD §18).
 */
class PlayUpdateHandler(
    private val appUpdateManager: AppUpdateManager,
) {
    companion object {
        private const val TAG = "PlayUpdateHandler"
    }

    /** Check if an update is available via Play Store. */
    suspend fun getUpdateInfo(): AppUpdateInfo? =
        try {
            appUpdateManager.appUpdateInfo.await()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get update info: ${e.message}")
            null
        }

    /** Start an immediate (force) update flow. Returns true if launched successfully. */
    suspend fun startImmediateUpdate(activity: Activity): Boolean {
        val info = getUpdateInfo() ?: return fallbackToPlayStore(activity)

        val isAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
        val isAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

        if (!isAvailable || !isAllowed) {
            Log.w(TAG, "Immediate update not available (avail=${info.updateAvailability()}, allowed=$isAllowed)")
            return fallbackToPlayStore(activity)
        }

        return try {
            appUpdateManager
                .startUpdateFlow(
                    info,
                    activity,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                ).await()
            Log.d(TAG, "Immediate update flow started")
            true
        } catch (e: Exception) {
            Log.w(TAG, "Immediate update flow failed: ${e.message}")
            fallbackToPlayStore(activity)
        }
    }

    /** Start a flexible (soft) update flow. Returns true if launched successfully. */
    suspend fun startFlexibleUpdate(activity: Activity): Boolean {
        val info = getUpdateInfo() ?: return fallbackToPlayStore(activity)

        val isAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
        val isAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

        if (!isAvailable || !isAllowed) {
            Log.w(TAG, "Flexible update not available (avail=${info.updateAvailability()}, allowed=$isAllowed)")
            return fallbackToPlayStore(activity)
        }

        return try {
            appUpdateManager
                .startUpdateFlow(
                    info,
                    activity,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                ).await()
            Log.d(TAG, "Flexible update flow started")
            true
        } catch (e: Exception) {
            Log.w(TAG, "Flexible update flow failed: ${e.message}")
            fallbackToPlayStore(activity)
        }
    }

    /** Observe flexible download progress / completion (DOWNLOADING, DOWNLOADED, …). */
    fun registerInstallListener(listener: InstallStateUpdatedListener) {
        appUpdateManager.registerListener(listener)
    }

    fun unregisterInstallListener(listener: InstallStateUpdatedListener) {
        appUpdateManager.unregisterListener(listener)
    }

    /**
     * One-shot install-status check — recovers a DOWNLOADING / DOWNLOADED
     * state after process death, which the listener alone can't see
     * (it only observes transitions that happen while registered).
     */
    fun fetchInstallStatus(onResult: (status: Int, bytesDownloaded: Long, totalBytes: Long) -> Unit) {
        try {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    onResult(info.installStatus(), info.bytesDownloaded(), info.totalBytesToDownload())
                }.addOnFailureListener { e ->
                    Log.w(TAG, "Failed to fetch install status: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch install status: ${e.message}")
        }
    }

    /** Complete a downloaded flexible update — installs it and restarts the app. */
    fun completeUpdate() {
        try {
            appUpdateManager.completeUpdate()
        } catch (e: Exception) {
            Log.w(TAG, "completeUpdate failed: ${e.message}")
        }
    }

    /** Check if an immediate update is in progress (PRD §11 — post-update validation). */
    fun resumeImmediateUpdateIfNeeded(activity: Activity) {
        try {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                        appUpdateManager.startUpdateFlow(
                            info,
                            activity,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                        )
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to resume update: ${e.message}")
        }
    }

    /** Fallback: open the app's Play Store listing (PRD §18). */
    private fun fallbackToPlayStore(activity: Activity): Boolean {
        val packageName = activity.packageName
        return try {
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            marketIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (marketIntent.resolveActivity(activity.packageManager) != null) {
                activity.startActivity(marketIntent)
                Log.d(TAG, "Opened Play Store via market:// intent")
                return true
            }
            val httpsIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
                )
            httpsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.startActivity(httpsIntent)
            Log.d(TAG, "Opened Play Store via HTTPS URL")
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Play Store unavailable: ${e.message}")
            false
        }
    }
}
