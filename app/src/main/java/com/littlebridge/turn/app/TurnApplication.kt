package com.littlebridge.turn.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.sync.CloudSyncRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.audio.SoundManager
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

    /** Cloud save / restore of the local DataStores (BACKEND_TRACKER §7 Phase C). */
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, authRepository, applicationScope)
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

        // Zero-friction guest session (§7 B.1): best-effort, silent when the
        // backend is unconfigured or offline — local play never depends on it.
        applicationScope.launch { authRepository.signInAnonymously() }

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
