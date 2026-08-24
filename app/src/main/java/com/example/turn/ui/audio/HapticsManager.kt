package com.example.turn.ui.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticsManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun rotate() {
        vibrate(20)
    }

    fun collision() {
        vibrate(10)
    }

    fun target() {
        vibrate(longArrayOf(0, 15, 30, 15), null)
    }

    fun success() {
        vibrate(longArrayOf(0, 50, 100, 50, 200, 100), null)
    }

    fun fail() {
        vibrate(longArrayOf(0, 30, 50, 30, 50, 30), null)
    }

    private fun vibrate(durationMs: Long) {
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun vibrate(timings: LongArray, amplitudes: IntArray?) {
        if (amplitudes == null) {
            vibrator?.vibrate(VibrationEffect.createWaveform(timings, -1))
        } else {
            vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        }
    }
}
