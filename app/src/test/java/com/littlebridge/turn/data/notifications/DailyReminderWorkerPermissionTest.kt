package com.littlebridge.turn.data.notifications

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DailyReminderWorkerPermissionTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadowApp by lazy { Shadows.shadowOf(context.applicationContext as Application) }
    private val shadowNotificationManager by lazy {
        Shadows.shadowOf(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
    }

    @Before
    fun setUp() {
        shadowNotificationManager.allNotifications.clear()
    }

    @Test
    fun deniedPermissionDoesNotPost() {
        shadowApp.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

        val posted = DailyReminderWorker.showNotification(context, "Title", "Body")

        assertFalse(posted)
        assertTrue(shadowNotificationManager.allNotifications.isEmpty())
    }

    @Test
    fun grantedPermissionPosts() {
        shadowApp.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

        val posted = DailyReminderWorker.showNotification(context, "Title", "Body")

        assertTrue(posted)
        assertEquals(1, shadowNotificationManager.allNotifications.size)
    }
}
