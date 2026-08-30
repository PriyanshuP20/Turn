package com.littlebridge.turn.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Central animation timing for the whole game (doc: "Animation System").
 * Durations are never tuned ad-hoc in screens.
 *
 * Per-device calibration (task 2.8): [speedFactor] scales all animation
 * durations based on the device's display refresh rate and capability.
 * A 120Hz display gets a 0.85x factor (animations feel snappier on fast
 * panels), a 60Hz display stays at 1.0x, and low-end devices get 1.15x
 * (slower, more forgiving).  Set once at app startup via [configure].
 */
object GameMotion {
    /** Base (unscaled) durations — the design-time values. */
    private const val BASE_ANTICIPATION_MS = 70
    private const val BASE_BOARD_ROTATION_MS = 320
    private const val BASE_BALL_MOVE_MS = 180
    private const val BASE_MAX_BALL_TRAVEL_MS = 460
    private const val BASE_IMPACT_MS = 40
    private const val BASE_TARGET_PULSE_MS = 350
    private const val BASE_GRAVITY_HINT_MS = 480
    private const val BASE_SCREEN_TRANSITION_MS = 250
    private const val BASE_BOARD_LIFT_MS = 80
    private const val BASE_GRAB_MS = 60
    private const val BASE_CAMERA_EASE_MS = 140
    private const val BASE_DUST_CYCLE_MS = 9000
    private const val BASE_BALL_BOUNCE_MS = 80
    private const val BASE_ABSORB_RIPPLE_MS = 320
    private const val BASE_HOLE_SHRINK_MS = 240
    private const val BASE_GRAVITY_WAKE_PAUSE_MS = 70L
    private const val BASE_ROTATE_RESISTANCE_MS = 60L
    private const val BASE_TILT_IN_MS = 110
    private const val BASE_PERFECT_FLASH_MS = 300
    private const val BASE_FAIL_SHAKE_MS = 300

    /**
     * Multiplier applied to all time-based durations.  <1 = faster,
     * >1 = slower.  Configured once at startup from [configureForDevice].
     */
    var speedFactor: Float = 1.0f
        private set

    /**
     * Calibrate animation speeds for this device.  Called once from
     * [TurnApplication.onCreate].  Factors:
     * - 120Hz+ display → 0.85 (snappier, high-refresh panels show
     *   intermediate frames clearly so shorter durations still look smooth)
     * - 90Hz display → 0.93
     * - 60Hz display → 1.0 (design baseline)
     * - Low-end (sustained performance < 60fps indicator) → 1.15
     *   (slower animations give the GPU more headroom)
     */
    fun configureForDevice(
        refreshRate: Float,
        isLowEnd: Boolean,
    ) {
        speedFactor =
            when {
                isLowEnd -> 1.15f
                refreshRate >= 110f -> 0.85f
                refreshRate >= 85f -> 0.93f
                else -> 1.0f
            }
    }

    /** Scaled duration helpers. */
    private fun ms(base: Int): Int = (base * speedFactor).toInt().coerceAtLeast(1)

    private fun msL(base: Long): Long = (base * speedFactor).toLong().coerceAtLeast(1L)

    // Core animation durations (scaled by speedFactor).
    val ANTICIPATION_MS: Int get() = ms(BASE_ANTICIPATION_MS)
    val BOARD_ROTATION_MS: Int get() = ms(BASE_BOARD_ROTATION_MS)
    val BALL_MOVE_MS: Int get() = ms(BASE_BALL_MOVE_MS)
    val MAX_BALL_TRAVEL_MS: Int get() = ms(BASE_MAX_BALL_TRAVEL_MS)
    val IMPACT_MS: Int get() = ms(BASE_IMPACT_MS)
    val TARGET_PULSE_MS: Int get() = ms(BASE_TARGET_PULSE_MS)
    val GRAVITY_HINT_MS: Int get() = ms(BASE_GRAVITY_HINT_MS)
    val SCREEN_TRANSITION_MS: Int get() = ms(BASE_SCREEN_TRANSITION_MS)

    // Physicality (doc: "board UX realism"):
    val BOARD_LIFT_MS: Int get() = ms(BASE_BOARD_LIFT_MS) // Phase 2 — lift off the surface
    const val BOARD_DEPTH_FRACTION = 0.10f // side thickness as fraction of a cell
    const val SETTLE_DROP_PX = 1.6f // the settle thump (~1px)
    val GRAB_MS: Int get() = ms(BASE_GRAB_MS) // grab response duration
    const val GRAB_SCALE = 0.995f // finger grabs the object
    const val BALL_ANTICIPATION_SCALE = 0.88f // squash before movement
    const val ROTATE_DAMPING = 0.62f // spring: slight overshoot
    const val ROTATE_STIFFNESS = 340f
    const val DRAG_MAX_DEGREES = 60f // finger-follow range (doc: "75% → ~70°")
    const val COMMIT_THRESHOLD_DP = 72 // drag distance that commits a turn
    const val FLICK_MIN_PROGRESS = 0.35f // minimum drag fraction a flick can commit
    const val FLICK_VELOCITY_DP_MS = 1.1f // flick speed that overrides distance

    // Cinematic camera (doc: "Cinematic Camera"): zoom breathes with action.
    const val CAMERA_ROTATE_ZOOM = 1.035f // zoom while the board turns
    const val CAMERA_TRAVEL_ZOOM = 1.02f // extra zoom on long ball falls
    val CAMERA_EASE_MS: Int get() = ms(BASE_CAMERA_EASE_MS) // zoom in/out ease

    // Rotation trail (doc: "Rotation Trails"): ghost slabs trail the turn.
    const val TRAIL_GHOSTS = 3 // ghost copies behind the slab
    const val TRAIL_ALPHA = 0.05f // per-ghost alpha at peak activity

    // Living world (doc: "The 'Living World' Board"): idle dust motes.
    const val DUST_MOTES = 9 // particles drifting inside the slab
    val DUST_CYCLE_MS: Int get() = ms(BASE_DUST_CYCLE_MS) // one drift loop; nearly imperceptible

    // Ball impact bounce (doc: "Let the ball have momentum").
    const val BALL_BOUNCE_FRACTION = 0.12f // overshoot as fraction of a cell
    val BALL_BOUNCE_MS: Int get() = ms(BASE_BALL_BOUNCE_MS)

    // Absorb / hole effects (doc: "Target Design", "Hole Design").
    val ABSORB_RIPPLE_MS: Int get() = ms(BASE_ABSORB_RIPPLE_MS)
    val HOLE_SHRINK_MS: Int get() = ms(BASE_HOLE_SHRINK_MS)

    // Gravity waits for the lock, then a short beat before balls fall
    // (doc: "rotation → 50–100 ms pause → physics").
    val GRAVITY_WAKE_PAUSE_MS: Long get() = msL(BASE_GRAVITY_WAKE_PAUSE_MS)

    // Ultra-premium foundation (doc: "Ultra premium feel").
    val ROTATE_RESISTANCE_MS: Long get() = msL(BASE_ROTATE_RESISTANCE_MS) // §2: the board resists, then gives
    const val TILT_MAX_DEGREES = 5f // §3: perspective lean into the turn
    val TILT_IN_MS: Int get() = ms(BASE_TILT_IN_MS) // tilt-in as rotation starts
    const val SLAB_APPEAR_SCALE = 0.96f // §10: the board arrives slightly small
    val PERFECT_FLASH_MS: Int get() = ms(BASE_PERFECT_FLASH_MS) // §22: brightness flash on 3-star
    const val WIN_ZOOM_OUT = 0.97f // §4: cinematic settle on solve
    const val IDLE_THINKING_S = 6f // §8: thinking mode onset (seconds)
    const val IDLE_THINKING_FULL_S = 10f
    const val IDLE_AMBIENT_S = 14f // §9: ambient pause onset
    const val IDLE_AMBIENT_FULL_S = 20f
    const val UI_AMBIENT_ALPHA = 0.12f // HUD fade during ambient pause

    // Fail shake (doc: "Hole Design": tiny restrained screen shake).
    val FAIL_SHAKE_MS: Int get() = ms(BASE_FAIL_SHAKE_MS)
    const val FAIL_SHAKE_AMPLITUDE_DP = 2.5f

    const val PRESS_SCALE = 0.94f
}

/**
 * Tactile press feedback: subtle shrink while touched (doc: "Button Interaction").
 *
 * Pass the same [interactionSource] to your clickable/Button so both share
 * the press state.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = GameMotion.PRESS_SCALE,
): Modifier =
    composed {
        val pressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) pressedScale else 1f,
            animationSpec = tween(durationMillis = GameMotion.IMPACT_MS, easing = LinearEasing),
            label = "pressScale",
        )
        graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }

@Composable
fun rememberPressInteraction(): MutableInteractionSource = remember { MutableInteractionSource() }
