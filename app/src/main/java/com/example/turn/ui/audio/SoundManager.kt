package com.example.turn.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class SoundManager(context: Context) {

    private val soundPool: SoundPool
    private var rotateId: Int = 0
    private var collisionId: Int = 0
    private var targetId: Int = 0
    private var successId: Int = 0
    private var failId: Int = 0

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()

        // Load short system-generated sounds via tone generator approach
        // For MVP we use generated tones. In production, replace with .ogg assets.
    }

    fun playRotate() {
        soundPool.play(rotateId, 0.5f, 0.5f, 1, 0, 1f)
    }

    fun playCollision() {
        soundPool.play(collisionId, 0.3f, 0.3f, 1, 0, 1f)
    }

    fun playTarget() {
        soundPool.play(targetId, 0.6f, 0.6f, 1, 0, 1.2f)
    }

    fun playSuccess() {
        soundPool.play(successId, 0.7f, 0.7f, 1, 0, 1f)
    }

    fun playFail() {
        soundPool.play(failId, 0.5f, 0.5f, 1, 0, 0.8f)
    }

    fun release() {
        soundPool.release()
    }
}
