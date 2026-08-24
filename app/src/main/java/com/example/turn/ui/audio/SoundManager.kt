package com.example.turn.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.turn.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Plays short UI/game sounds via SoundPool. All samples are CC0
 * (Kenney "Interface Sounds", kenney.nl) and live in res/raw.
 * Respects the user's sound preference from SettingsRepository.
 */
class SoundManager(
    context: Context,
    soundEnabled: Flow<Boolean>,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var enabled: Boolean = true

    private val loaded = mutableSetOf<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private var tapId: Int = 0
    private var backId: Int = 0
    private var rotateId: Int = 0
    private var undoId: Int = 0
    private var winId: Int = 0
    private var failId: Int = 0
    private var toggleId: Int = 0

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) synchronized(loaded) { loaded += sampleId }
        }
        tapId = soundPool.load(context, R.raw.snd_tap, 1)
        backId = soundPool.load(context, R.raw.snd_back, 1)
        rotateId = soundPool.load(context, R.raw.snd_rotate, 1)
        undoId = soundPool.load(context, R.raw.snd_undo, 1)
        winId = soundPool.load(context, R.raw.snd_win, 1)
        failId = soundPool.load(context, R.raw.snd_fail, 1)
        toggleId = soundPool.load(context, R.raw.snd_toggle, 1)

        soundEnabled
            .onEach { enabled = it }
            .launchIn(scope)
    }

    /** Generic button press. */
    fun tap() = play(tapId, volume = 0.6f)

    /** Back navigation. */
    fun back() = play(backId, volume = 0.7f)

    /** Board rotation; counter-clockwise is pitched down. */
    fun rotate(clockwise: Boolean) =
        play(rotateId, volume = 0.8f, rate = if (clockwise) 1f else 0.85f)

    /** Undo last move. */
    fun undo() = play(undoId, volume = 0.7f)

    /** Level solved. */
    fun win() = play(winId, volume = 0.9f)

    /** Level failed. */
    fun fail() = play(failId, volume = 0.8f)

    /** Settings switch flipped on. */
    fun toggle() = play(toggleId, volume = 0.7f)

    private fun play(soundId: Int, volume: Float, rate: Float = 1f) {
        if (!enabled) return
        val isLoaded = synchronized(loaded) { soundId in loaded }
        if (soundId == 0 || !isLoaded) return
        soundPool.play(soundId, volume, volume, 1, 0, rate)
    }

    fun release() {
        soundPool.release()
    }
}
