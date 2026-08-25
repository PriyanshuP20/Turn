package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.toArgb
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween

/**
 * Deep midnight-indigo backdrop with two almost imperceptible ambient glows
 * drifting over 15-20s (doc §42 "Background"). Every screen composes this.
 * Unlockable world themes recolor the gradient (doc: "Board Collectibles").
 */
@Composable
fun TurnBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = LocalBackgroundTheme.current
    val topColor = when (theme) {
        "aurora" -> Color(0xFF0B2230)
        "sunset" -> Color(0xFF2B1533)
        else -> Color(0xFF171C32)
    }
    val glowA = when (theme) {
        "aurora" -> Mint.copy(alpha = 0.10f)
        "sunset" -> Color(0xFFFF8A65).copy(alpha = 0.10f)
        else -> Violet.copy(alpha = 0.10f)
    }
    val glowB = when (theme) {
        "aurora" -> Violet.copy(alpha = 0.08f)
        "sunset" -> Gold.copy(alpha = 0.08f)
        else -> Cyan.copy(alpha = 0.07f)
    }

    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "ambient")

    val driftA by transition.animateFloat(
        initialValue = if (reducedMotion) 0f else -0.1f,
        targetValue = if (reducedMotion) 0f else 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) Int.MAX_VALUE else 18_000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftA",
    )
    val driftB by transition.animateFloat(
        initialValue = if (reducedMotion) 1f else 0.9f,
        targetValue = if (reducedMotion) 1f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) Int.MAX_VALUE else 24_000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftB",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, Night),
                ),
            )

            drawIntoCanvas { canvas ->
                val glowPaint = Paint()
                // Soft glow, upper area.
                drawGlow(
                    canvas = canvas,
                    paint = glowPaint,
                    center = Offset(size.width * (0.28f + driftA), size.height * 0.18f),
                    radius = size.width * 0.75f,
                    color = glowA,
                )
                // Soft glow, lower area.
                drawGlow(
                    canvas = canvas,
                    paint = glowPaint,
                    center = Offset(size.width * (0.78f + (driftB - 1f)), size.height * 0.86f),
                    radius = size.width * 0.65f,
                    color = glowB,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            content()
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlow(
    canvas: androidx.compose.ui.graphics.Canvas,
    paint: Paint,
    center: Offset,
    radius: Float,
    color: Color,
) {
    paint.asFrameworkPaint().apply {
        isAntiAlias = true
        shader = android.graphics.RadialGradient(
            center.x,
            center.y,
            radius,
            intArrayOf(color.toArgb(), Color.Transparent.toArgb()),
            floatArrayOf(0f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
        )
    }
    canvas.drawCircle(center, radius, paint)
}
