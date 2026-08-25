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
 */
object GameMotion {
    const val ANTICIPATION_MS = 70
    const val BOARD_ROTATION_MS = 320
    const val BALL_MOVE_MS = 180
    const val MAX_BALL_TRAVEL_MS = 460
    const val IMPACT_MS = 40
    const val TARGET_PULSE_MS = 350
    const val GRAVITY_HINT_MS = 480
    const val SCREEN_TRANSITION_MS = 250

    // Physicality (doc: "board UX realism"):
    const val BOARD_LIFT_MS = 80          // Phase 2 — lift off the surface
    const val BOARD_DEPTH_FRACTION = 0.10f // side thickness as fraction of a cell
    const val SETTLE_DROP_PX = 1.6f       // the settle thump (~1px)
    const val GRAB_MS = 60                // grab response duration
    const val GRAB_SCALE = 0.995f         // finger grabs the object
    const val BALL_ANTICIPATION_SCALE = 0.88f // squash before movement
    const val ROTATE_DAMPING = 0.62f      // spring: slight overshoot
    const val ROTATE_STIFFNESS = 340f
    const val DRAG_MAX_DEGREES = 60f      // finger-follow range (doc: "75% → ~70°")
    const val COMMIT_THRESHOLD_DP = 72    // drag distance that commits a turn
    const val FLICK_MIN_PROGRESS = 0.28f  // minimum drag fraction a flick can commit
    const val FLICK_VELOCITY_DP_MS = 1.1f // flick speed that overrides distance

    // Cinematic camera (doc: "Cinematic Camera"): zoom breathes with action.
    const val CAMERA_ROTATE_ZOOM = 1.035f // zoom while the board turns
    const val CAMERA_TRAVEL_ZOOM = 1.02f  // extra zoom on long ball falls
    const val CAMERA_EASE_MS = 140        // zoom in/out ease

    // Rotation trail (doc: "Rotation Trails"): ghost slabs trail the turn.
    const val TRAIL_GHOSTS = 3            // ghost copies behind the slab
    const val TRAIL_ALPHA = 0.05f         // per-ghost alpha at peak activity

    // Living world (doc: "The 'Living World' Board"): idle dust motes.
    const val DUST_MOTES = 9              // particles drifting inside the slab
    const val DUST_CYCLE_MS = 9000        // one drift loop; nearly imperceptible

    // Ball impact bounce (doc: "Let the ball have momentum").
    const val BALL_BOUNCE_FRACTION = 0.12f // overshoot as fraction of a cell
    const val BALL_BOUNCE_MS = 110

    // Absorb / hole effects (doc: "Target Design", "Hole Design").
    const val ABSORB_RIPPLE_MS = 320
    const val HOLE_SHRINK_MS = 240

    // Gravity waits for the lock, then a short beat before balls fall
    // (doc: "rotation → 50–100 ms pause → physics").
    const val GRAVITY_WAKE_PAUSE_MS = 70L

    // Ultra-premium foundation (doc: "Ultra premium feel").
    const val ROTATE_RESISTANCE_MS = 60L   // §2: the board resists, then gives
    const val TILT_MAX_DEGREES = 5f        // §3: perspective lean into the turn
    const val TILT_IN_MS = 110             // tilt-in as rotation starts
    const val SLAB_APPEAR_SCALE = 0.96f    // §10: the board arrives slightly small
    const val PERFECT_FLASH_MS = 300       // §22: brightness flash on 3-star
    const val WIN_ZOOM_OUT = 0.97f         // §4: cinematic settle on solve
    const val IDLE_THINKING_S = 6f         // §8: thinking mode onset (seconds)
    const val IDLE_THINKING_FULL_S = 10f
    const val IDLE_AMBIENT_S = 14f         // §9: ambient pause onset
    const val IDLE_AMBIENT_FULL_S = 20f
    const val UI_AMBIENT_ALPHA = 0.12f     // HUD fade during ambient pause

    // Fail shake (doc: "Hole Design": tiny restrained screen shake).
    const val FAIL_SHAKE_MS = 300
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
): Modifier = composed {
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
