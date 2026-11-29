package com.littlebridge.turn.data.notifications.nudge

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class NotificationPermissionManagerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Config(sdk = [30])
    fun permissionAbsentBelowTiramisu() {
        val manager = NotificationPermissionManager(context)
        assertTrue(manager.hasPermission())
    }

    @Test
    @Config(sdk = [33])
    fun permissionHonoredOnTiramisu() {
        val shadowApp = Shadows.shadowOf(context.applicationContext as Application)
        val manager = NotificationPermissionManager(context)

        shadowApp.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(manager.hasPermission())

        shadowApp.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(manager.hasPermission())
    }
}
