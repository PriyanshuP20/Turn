package com.littlebridge.turn.ui.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Haptic choreography (doc: "Add micro-haptics", "Haptic Language").
 *
 * A vocabulary, not a switch — each gameplay event gets its own subtle
 * signature. Premium haptics are quiet: the player should never consciously
 * notice them, only feel that the world is physical.
 *
 *   grab      ·        the board notices the finger
 *   rotateStart ··     resistance gives way
 *   lock      ·        the 90° click
 *   collision ·        a ball lands (scaled by fall distance)
 *   target    ···      ball absorbed by its socket
 *   hole      —·       heavy drop into a void
 *   success   ····     solve resolution pattern
 */
class HapticsManager(
    context: Context,
) {
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** Finger touches the board: barely-there tick (amp ~12%). */
    fun grab() {
        waveform(longArrayOf(0, 10), intArrayOf(0, 32))
    }

    /** Rotation begins: two quick light taps as resistance gives way. */
    fun rotateStart() {
        waveform(longArrayOf(0, 14, 36, 14), intArrayOf(0, 48, 0, 60))
    }

    /** The 90° lock: one crisp tap — the mechanical CLICK of the turn. */
    fun lock() {
        waveform(longArrayOf(0, 16), intArrayOf(0, 104))
    }

    /** Ball impact; [strength] 0..1 scales with fall distance. */
    fun collision(strength: Float = 0.4f) {
        val amp = (34 + 46 * strength.coerceIn(0f, 1f)).toInt()
        waveform(longArrayOf(0, 12), intArrayOf(0, amp))
    }

    /** Ball enters target: soft rising double-pulse (medium). */
    fun target() {
        waveform(longArrayOf(0, 18, 46, 22), intArrayOf(0, 70, 0, 120))
    }

    /** Ball falls into a hole: heavy low drop. */
    fun hole() {
        waveform(longArrayOf(0, 46), intArrayOf(0, 200))
    }

    /** Level solved: success resolution pattern. */
    fun success() {
        vibrate(longArrayOf(0, 50, 100, 50, 200, 100), null)
    }

    /** Level failed: restrained triple pulse. */
    fun fail() {
        vibrate(longArrayOf(0, 30, 50, 30, 50, 30), null)
    }

    private fun waveform(
        timings: LongArray,
        amplitudes: IntArray,
    ) {
        runCatching {
            vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        }
    }

    private fun vibrate(
        timings: LongArray,
        amplitudes: IntArray?,
    ) {
        runCatching {
            if (amplitudes == null) {
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            }
        }
    }
}
