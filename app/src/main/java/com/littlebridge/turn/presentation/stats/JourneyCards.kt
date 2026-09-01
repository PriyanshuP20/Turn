package com.littlebridge.turn.presentation.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.ui.theme.JourneyTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion

/** White glass card with a soft colored shadow, thin border and optional glow art. */
@Composable
internal fun JourneyCard(
    modifier: Modifier = Modifier,
    background: Brush =
        Brush.verticalGradient(listOf(JourneyTheme.cardTop, JourneyTheme.cardBottom)),
    glowA: Color? = null,
    glowB: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(JourneyTheme.cardCorner)
    Box(
        modifier =
            modifier
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = JourneyTheme.royalPurple.copy(alpha = 0.16f),
                    spotColor = JourneyTheme.royalPurple.copy(alpha = 0.22f),
                )
                .clip(shape)
                .background(brush = background)
                .border(1.dp, JourneyTheme.cardBorder, shape),
    ) {
        if (glowA != null && glowB != null) {
            CardGlowBackdrop(accentA = glowA, accentB = glowB, modifier = Modifier.matchParentSize())
        }
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

/**
 * Soft "gaming" backdrop drawn behind a card's content: two tinted radial
 * glows in the section's accent colors plus a few quiet sparkles.
 */
@Composable
internal fun CardGlowBackdrop(
    accentA: Color,
    accentB: Color,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(accentA.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.02f),
                ),
            radius = size.minDimension * 0.8f,
            center = Offset(w * 0.10f, h * 0.02f),
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(accentB.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.95f, h * 1.05f),
                ),
            radius = size.minDimension * 0.75f,
            center = Offset(w * 0.95f, h * 1.05f),
        )
        drawSparkle(Offset(w * 0.87f, h * 0.10f), w * 0.016f, accentA.copy(alpha = 0.55f))
        drawSparkle(Offset(w * 0.07f, h * 0.88f), w * 0.013f, accentB.copy(alpha = 0.50f))
        drawSparkle(Offset(w * 0.52f, h * 0.05f), w * 0.009f, accentB.copy(alpha = 0.40f))
    }
}

/** Section title with a small colored sparkle dot. */
@Composable
internal fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    tint: Color = JourneyTheme.royalPurple,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "✦", style = TextStyle(fontSize = 9.sp), color = tint)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = JourneyTheme.sectionTitle,
            color = JourneyTheme.textPrimary,
        )
    }
}

/** Sweeping rounded progress bar with a gradient fill and glass highlight. */
@Composable
internal fun JourneyProgressBar(
    fraction: Float,
    fill: Brush,
    modifier: Modifier = Modifier,
    track: Color = JourneyTheme.cardTrack,
    height: Dp = 8.dp,
) {
    val reducedMotion = LocalReducedMotion.current
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else tween(900, easing = FastOutSlowInEasing),
        label = "journeyFill",
    )
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(track),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.02f))
                    .height(height)
                    .clip(RoundedCornerShape(4.dp))
                    .background(fill),
        )
    }
}
