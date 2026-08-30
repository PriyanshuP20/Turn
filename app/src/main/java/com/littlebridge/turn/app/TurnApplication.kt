package com.littlebridge.turn.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.daily.LeaderboardRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.sync.CloudSyncRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.audio.SoundManager
import com.littlebridge.turn.ui.theme.GameMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TurnApplication : Application() {
    /** App-lifetime scope for fire-and-forget work (auth at launch, sync). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    /** Guest/Google identity (BACKEND_TRACKER §7 Phase B). */
    val authRepository: AuthRepository by lazy { AuthRepository(this) }

    /** Firebase Analytics + Crashlytics sink. */
    val analytics: Analytics by lazy { Analytics(this) }

    /** Cloud save / restore of the local DataStores (BACKEND_TRACKER §7 Phase C). */
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, authRepository, analytics, applicationScope)
    }

    /** Daily puzzle global leaderboard (task 5.5). */
    val leaderboardRepository: LeaderboardRepository by lazy {
        LeaderboardRepository(authRepository, analytics)
    }

    /** Community levels: upload, browse, like (task 5.7). */
    val communityRepository: com.littlebridge.turn.data.community.CommunityRepository by lazy {
        com.littlebridge.turn.data.community.CommunityRepository(authRepository, analytics)
    }

    /** Tracks whether [soundManager] was ever created, so teardown skips
     *  lazy construction only to immediately release it (task 1.10). */
    var soundManagerInitialized: Boolean = false
        private set

    val soundManager: SoundManager by lazy {
        soundManagerInitialized = true
        SoundManager(this, settingsRepository.soundEnabled)
    }

    val hapticsManager: HapticsManager by lazy { HapticsManager(this) }

    override fun onCreate() {
        super.onCreate()

        // Per-device animation calibration (task 2.8): scale animation
        // durations based on display refresh rate and device capability.
        @Suppress("DEPRECATION")
        val refreshRate =
            (getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager)
                .defaultDisplay?.refreshRate ?: 60f
        val isLowEnd =
            (getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager).isLowRamDevice
        GameMotion.configureForDevice(refreshRate = refreshRate, isLowEnd = isLowEnd)

        // Notification channel for daily reminders (task 5.1).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    "turn_daily",
                    "Daily Turn reminders",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Reminds you when today's daily puzzle is ready"
                }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        // Zero-friction guest session (§7 B.1): best-effort, silent when the
        // backend is unconfigured or offline — local play never depends on it.
        applicationScope.launch { authRepository.signInAnonymously() }

        // Set Crashlytics user ID when auth state changes (not PII — just
        // the Firebase UID, so we can correlate crashes with a user).
        applicationScope.launch {
            authRepository.state.collect { state ->
                val uid = when (state) {
                    is AuthState.Anonymous -> state.uid
                    is AuthState.Google -> state.uid
                    AuthState.SignedOut -> null
                }
                if (uid != null) {
                    analytics.setCrashlyticsUserId(uid)
                }
            }
        }

        // Cloud save on app background (§7 C.1, tracker #2 spec).
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStop(owner: LifecycleOwner) {
                    applicationScope.launch { cloudSyncRepository.syncOnBackground() }
                }
            },
        )
    }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
