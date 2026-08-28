package com.littlebridge.turn.app

import android.app.Application
import android.content.Context
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.audio.SoundManager

class TurnApplication : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    /** Tracks whether [soundManager] was ever created, so teardown skips
     *  lazy construction only to immediately release it (task 1.10). */
    var soundManagerInitialized: Boolean = false
        private set

    val soundManager: SoundManager by lazy {
        soundManagerInitialized = true
        SoundManager(this, settingsRepository.soundEnabled)
    }

    val hapticsManager: HapticsManager by lazy { HapticsManager(this) }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
