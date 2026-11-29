package com.littlebridge.turn.data.notifications.nudge

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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

/**
 * `LocalNudgeWorker.doWork()` must always reschedule the chain, including
 * every early-out (audit P1-15 / KNOWN_ISSUES #33). The notification content
 * is asserted, not just the number of posts.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class LocalNudgeWorkerSchedulingTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadowApp by lazy { Shadows.shadowOf(context.applicationContext as Application) }
    private val shadowNotificationManager by lazy {
        Shadows.shadowOf(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
    }

    @Before
    fun setUp() {
        runCatching { WorkManager.initialize(context, Configuration.Builder().build()) }
        shadowNotificationManager.allNotifications.clear()
        shadowApp.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        LocalNudgeScheduler.setForeground(false)
    }

    private fun seedConfig(
        enabled: Boolean,
        intervalMinutes: Long = 30L,
        message: String? = "Keep going!",
    ) {
        context
            .getSharedPreferences("nudge_config_cache", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("cached_nudge_enabled", enabled)
            .putLong("cached_nudge_interval", intervalMinutes)
            .putString("cached_nudge_noti_0", message)
            .apply()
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

    private fun scheduledWork(): List<WorkInfo> =
        WorkManager
            .getInstance(context)
            .getWorkInfosForUniqueWork(LocalNudgeWorker.WORK_NAME)
            .get()

    @Test
    fun disabledConfigStillSchedulesTheNextRun() =
        runBlocking {
            seedConfig(enabled = false)

            assertEquals(ListenableWorker.Result.success(), createWorker().doWork())

            assertEquals(1, scheduledWork().size)
            assertEquals(WorkInfo.State.ENQUEUED, scheduledWork().first().state)
            assertTrue(shadowNotificationManager.allNotifications.isEmpty())
        }

    @Test
    fun permissionDeniedFiresNothingButStillSchedules() =
        runBlocking {
            seedConfig(enabled = true)

            assertEquals(ListenableWorker.Result.success(), createWorker().doWork())

            assertTrue(shadowNotificationManager.allNotifications.isEmpty())
            assertEquals(1, scheduledWork().size)
        }

    @Test
    fun grantedPermissionPostsConfiguredMessageAndSchedules() =
        runBlocking {
            seedConfig(enabled = true)
            shadowApp.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

            assertEquals(ListenableWorker.Result.success(), createWorker().doWork())

            val posted = shadowNotificationManager.allNotifications.single()
            assertEquals("Keep going!", posted.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
            assertEquals(1, scheduledWork().size)
        }
}
