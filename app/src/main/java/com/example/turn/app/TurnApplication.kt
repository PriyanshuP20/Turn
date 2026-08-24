package com.example.turn.app

import android.app.Application
import android.content.Context
import com.example.turn.data.progress.SettingsRepository
import com.example.turn.ui.audio.SoundManager

class TurnApplication : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val soundManager: SoundManager by lazy {
        SoundManager(this, settingsRepository.soundEnabled)
    }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
