package com.littlebridge.turn.data.notifications.nudge

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.littlebridge.turn.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.UUID
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.coroutines.EmptyCoroutineContext

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LocalNudgeWorkerPermissionTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadowApp by lazy { Shadows.shadowOf(context.applicationContext as Application) }
    private val shadowNotificationManager by lazy {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        Shadows.shadowOf(notificationManager)
    }

    @Before
    fun setUp() {
        shadowNotificationManager.allNotifications.clear()
    }

    private fun createWorker(): LocalNudgeWorker {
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
        val params =
            WorkerParameters(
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
        return LocalNudgeWorker(context, params)
    }

    @Test
    fun deniedPermissionDoesNotPost() {
        shadowApp.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

        val worker = createWorker()
        val result = worker.fireNotification(context, "Hello", 0, 6001)

        assertFalse(result)
        assertTrue(shadowNotificationManager.allNotifications.isEmpty())
    }

    @Test
    fun grantedPermissionPosts() {
        shadowApp.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

        val worker = createWorker()
        val result = worker.fireNotification(context, "Hello", 0, 6001)

        assertTrue(result)
        val posted = shadowNotificationManager.allNotifications.single()
        assertEquals(
            context.getString(R.string.app_name),
            posted.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
        )
        assertEquals("Hello", posted.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
        assertEquals("Hello", posted.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString())
    }
}
