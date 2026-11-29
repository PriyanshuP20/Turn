package com.littlebridge.turn.data.notifications.nudge

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationManagerCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.coroutines.EmptyCoroutineContext

/**
 * On-device smoke for the local-notification path (audit P1-15). JVM tests
 * use Robolectric shadows; this one proves the real NotificationManager
 * receives the configured content on a device.
 */
@RunWith(AndroidJUnit4::class)
class NotificationSmokeTest {
    @Test
    fun nudgeNotificationPostsConfiguredContent() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context: Context = ApplicationProvider.getApplicationContext()
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        val permission = android.Manifest.permission.POST_NOTIFICATIONS
        if (context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            // UiAutomation may already be held by another harness on a shared
            // device; when that happens the permission must be granted out of
            // band (`adb shell pm grant <pkg> android.permission.POST_NOTIFICATIONS`).
            runCatching { instrumentation.uiAutomation.grantRuntimePermission(context.packageName, permission) }
        }
        assertTrue(
            "POST_NOTIFICATIONS is required for this smoke; grant it via adb if UiAutomation is busy",
            context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED,
        )
        val notificationId = 6001
        notificationManager.cancel(notificationId)
        try {
            LocalNudgeWorker.ensureChannel(context)
            val worker = LocalNudgeWorker(context, workerParameters(context))
            val posted = worker.fireNotification(context, "Turn smoke message", 42, notificationId)

            assertEquals(true, posted)
            val active =
                notificationManager.activeNotifications.firstOrNull { it.id == notificationId }
            val channel = notificationManager.getNotificationChannel(LocalNudgeWorker.CHANNEL_ID)
            assertNotNull(
                "notification $notificationId missing (enabled=${NotificationManagerCompat.from(context).areNotificationsEnabled()}, " +
                    "channelImportance=${channel?.importance}, active=${notificationManager.activeNotifications.size})",
                active,
            )
            assertEquals(
                "Turn smoke message",
                active!!
                    .notification.extras
                    .getCharSequence(Notification.EXTRA_TEXT)
                    ?.toString(),
            )
        } finally {
            notificationManager.cancel(notificationId)
        }
    }

    private fun workerParameters(context: Context): WorkerParameters {
        val serialExecutor =
            object : androidx.work.impl.utils.taskexecutor.SerialExecutor {
                private val delegate = Executors.newSingleThreadExecutor()

                override fun execute(command: Runnable) = delegate.execute(command)

                override fun hasPendingTasks(): Boolean = false
            }
        val taskExecutor =
            object : androidx.work.impl.utils.taskexecutor.TaskExecutor {
                private val mainExecutor = Executor { it.run() }

                override fun getMainThreadExecutor(): Executor = mainExecutor

                override fun getSerialTaskExecutor(): androidx.work.impl.utils.taskexecutor.SerialExecutor = serialExecutor
            }
        return WorkerParameters(
            UUID.randomUUID(),
            Data.EMPTY,
            emptyList<String>(),
            WorkerParameters.RuntimeExtras(),
            0,
            0,
            Executor { it.run() },
            EmptyCoroutineContext,
            taskExecutor,
            object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker? = null
            },
            object : androidx.work.ProgressUpdater {
                override fun updateProgress(
                    context: Context,
                    id: UUID,
                    data: Data,
                ): ListenableFuture<Void?> = SettableFuture.create<Void?>().apply { set(null) }
            },
            object : androidx.work.ForegroundUpdater {
                override fun setForegroundAsync(
                    context: Context,
                    id: UUID,
                    foregroundInfo: ForegroundInfo,
                ): ListenableFuture<Void?> = SettableFuture.create<Void?>().apply { set(null) }
            },
        )
    }
}
