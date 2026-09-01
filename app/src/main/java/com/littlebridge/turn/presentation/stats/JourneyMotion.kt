package com.littlebridge.turn.presentation.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.littlebridge.turn.ui.theme.LocalReducedMotion

/*
 * Animated primitives for the journey screen — count-ups and sweeps that
 * honor the reduced-motion accessibility setting (they snap to final values
 * when it is on). Shared by every journey card.
 */

/** Animates a 0..1 fraction towards [target] (snaps under reduced motion). */
@Composable
internal fun animateFraction(
    target: Float,
    label: String,
): State<Float> {
    val reducedMotion = LocalReducedMotion.current
    return animateFloatAsState(
        targetValue = target,
        animationSpec = if (reducedMotion) snap() else tween(900, easing = FastOutSlowInEasing),
        label = label,
    )
}

/** Integer that counts up on entry (honors reduced motion). */
@Composable
internal fun CountUpText(
    target: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    var shown by remember(target) { mutableIntStateOf(if (reducedMotion) target else 0) }
    if (!reducedMotion) {
        LaunchedEffect(target) {
            animate(
                initialValue = 0f,
                targetValue = target.toFloat(),
                animationSpec = tween(900, easing = FastOutSlowInEasing),
            ) { value, _ -> shown = value.toInt() }
        }
    }
    Text(
        text = "%,d".format(shown),
        style = style,
        color = color,
        modifier = modifier,
    )
}
