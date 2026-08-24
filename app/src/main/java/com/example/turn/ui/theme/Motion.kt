package com.example.turn.ui.theme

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
    const val IMPACT_MS = 100
    const val TARGET_PULSE_MS = 350
    const val GRAVITY_HINT_MS = 480
    const val SCREEN_TRANSITION_MS = 250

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
