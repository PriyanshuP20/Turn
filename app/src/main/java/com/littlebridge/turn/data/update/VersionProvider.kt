package com.littlebridge.turn.data.update

import android.content.Context
import android.content.pm.PackageManager

/**
 * Single abstraction for retrieving the installed app version (PRD §25).
 * Never duplicate version-code retrieval throughout the application.
 */
interface VersionProvider {
    fun getVersionCode(): Long

    fun getVersionName(): String
}

/** Production implementation that reads from PackageManager. */
class PackageVersionProvider(private val context: Context) : VersionProvider {
    override fun getVersionCode(): Long {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
        } catch (e: PackageManager.NameNotFoundException) {
            0L
        }
    }

    override fun getVersionName(): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "Unknown"
        } catch (e: PackageManager.NameNotFoundException) {
            "Unknown"
        }
    }
}
