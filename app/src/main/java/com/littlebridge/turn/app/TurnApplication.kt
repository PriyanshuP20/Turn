package com.littlebridge.turn.app

import android.app.Application
import android.content.Context
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.audio.SoundManager

class TurnApplication : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val soundManager: SoundManager by lazy {
        SoundManager(this, settingsRepository.soundEnabled)
    }

    val hapticsManager: HapticsManager by lazy { HapticsManager(this) }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
