package com.littlebridge.turn.presentation.update

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Cyan
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayGlow
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Symbol rendered inside the update orb. */
enum class UpdateOrbSymbol { REFRESH, SPARKLE }

/**
 * Premium 3D glass orb with a refresh/sparkle symbol, soft light bloom
 * underneath and tiny floating sparkles — the shared hero illustration
 * for update sheets.
 */
@Composable
fun UpdateOrb(
    modifier: Modifier = Modifier,
    symbol: UpdateOrbSymbol = UpdateOrbSymbol.REFRESH,
    accentTop: Color = PlayTop,
    accentBottom: Color = PlayBottom,
    glowColor: Color = PlayGlow,
) {
    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "updateOrb")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "orbDrift",
    )
    val phase = if (reducedMotion) 0.25f else drift

    Canvas(modifier.size(132.dp)) {
        val c = center
        val orbR = size.minDimension * 0.29f

        // Light bloom beneath the orb.
        val bloomC = Offset(c.x, c.y + orbR * 1.05f)
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(glowColor.copy(alpha = 0.38f), Color.Transparent),
                    center = bloomC,
                    radius = orbR * 1.9f,
                ),
            center = bloomC,
            radius = orbR * 1.9f,
        )

        // Ambient halo.
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(glowColor.copy(alpha = 0.25f), Color.Transparent),
                    center = c,
                    radius = orbR * 1.8f,
                ),
            center = c,
            radius = orbR * 1.8f,
        )

        // Glass body — light lavender top-left falling into deep indigo.
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Color(0xFFD7CBFF), Color(0xFF9C79FA), Color(0xFF4A3194)),
                    center = Offset(c.x - orbR * 0.35f, c.y - orbR * 0.5f),
                    radius = orbR * 2.3f,
                ),
            radius = orbR,
            center = c,
        )

        // Lower inner shading for depth.
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFF160D2C).copy(alpha = 0.5f)),
                    center = Offset(c.x, c.y + orbR * 0.75f),
                    radius = orbR * 1.4f,
                ),
            radius = orbR,
            center = c,
        )

        // Rim light.
        drawCircle(
            brush =
                Brush.sweepGradient(
                    listOf(
                        Snow.copy(alpha = 0.65f),
                        accentTop.copy(alpha = 0.15f),
                        Snow.copy(alpha = 0.06f),
                        accentTop.copy(alpha = 0.35f),
                        Snow.copy(alpha = 0.65f),
                    ),
                    center = c,
                ),
            radius = orbR,
            center = c,
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Specular highlight.
        val specC = Offset(c.x - orbR * 0.42f, c.y - orbR * 0.52f)
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Snow.copy(alpha = 0.5f), Color.Transparent),
                    center = specC,
                    radius = orbR * 0.5f,
                ),
            radius = orbR * 0.5f,
            center = specC,
        )

        when (symbol) {
            UpdateOrbSymbol.REFRESH -> drawRefreshSymbol(c, orbR)
            UpdateOrbSymbol.SPARKLE -> drawSparkleSymbol(c, orbR, phase)
        }

        drawFloatingSparkles(size, phase)
    }
}

/** Two curved arrows forming a circular refresh symbol. */
private fun DrawScope.drawRefreshSymbol(
    c: Offset,
    orbR: Float,
) {
    val r = orbR * 0.52f
    val strokeW = orbR * 0.13f
    val arcStyle = Stroke(width = strokeW, cap = StrokeCap.Round)
    val topLeft = Offset(c.x - r, c.y - r)
    val arcSize = Size(r * 2f, r * 2f)

    drawArc(Snow, startAngle = 205f, sweepAngle = 115f, useCenter = false, topLeft = topLeft, size = arcSize, style = arcStyle)
    drawArrowHead(c, r, 320f, strokeW)

    drawArc(Snow, startAngle = 25f, sweepAngle = 115f, useCenter = false, topLeft = topLeft, size = arcSize, style = arcStyle)
    drawArrowHead(c, r, 140f, strokeW)
}

private fun DrawScope.drawArrowHead(
    c: Offset,
    r: Float,
    angleDeg: Float,
    size: Float,
) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val dir = Offset(cos(rad).toFloat(), sin(rad).toFloat())
    val tangent = Offset(-dir.y, dir.x)
    val base = Offset(c.x + dir.x * r, c.y + dir.y * r)
    val tip = base + tangent * (size * 1.5f)
    val normal = Offset(-tangent.y, tangent.x)
    val half = size * 0.9f
    val b1 = base + normal * half
    val b2 = base - normal * half
    drawPath(
        Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(b1.x, b1.y)
            lineTo(b2.x, b2.y)
            close()
        },
        Snow,
    )
}

/** Four-point sparkle symbol with a gentle breathing scale. */
private fun DrawScope.drawSparkleSymbol(
    c: Offset,
    orbR: Float,
    phase: Float,
) {
    val breathe = 0.94f + 0.06f * sin((phase * 2f * PI).toFloat())
    val r = orbR * 0.55f * breathe
    drawFourPointStar(c, r, r * 0.28f, Snow)
    drawCircle(Snow.copy(alpha = 0.9f), orbR * 0.05f, c)
}

/** Tiny colorful sparkles floating around the orb. */
private fun DrawScope.drawFloatingSparkles(
    size: Size,
    phase: Float,
) {
    val w = size.width
    val h = size.height
    val specs =
        listOf(
            Triple(0.12f, 0.22f, Snow),
            Triple(0.88f, 0.14f, Coral),
            Triple(0.07f, 0.58f, Cyan),
            Triple(0.92f, 0.55f, PlayTop),
            Triple(0.30f, 0.04f, Gold),
        )
    specs.forEachIndexed { i, (fx, fy, color) ->
        val bob = sin(((phase + i * 0.19f) * 2f * PI).toFloat()) * size.minDimension * 0.02f
        val twinkle = 0.5f + 0.5f * sin(((phase + i * 0.31f) * 2f * PI).toFloat())
        val alpha = 0.45f + 0.45f * twinkle
        val c = Offset(w * fx, h * fy + bob)
        if (i % 2 == 0) {
            drawFourPointStar(c, size.minDimension * 0.035f, size.minDimension * 0.013f, color.copy(alpha = alpha))
        } else {
            drawCircle(color.copy(alpha = alpha), size.minDimension * 0.018f, c)
        }
    }
}

internal fun DrawScope.drawFourPointStar(
    c: Offset,
    outer: Float,
    inner: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * PI / 4 - PI / 2).toFloat()
        val r = if (i % 2 == 0) outer else inner
        val x = c.x + cos(angle) * r
        val y = c.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

/**
 * Animated status ring for the "opening update" state — a gradient arc
 * spinning around a softly pulsing core.
 */
@Composable
fun UpdateProgressRing(
    modifier: Modifier = Modifier,
    ringSize: Dp = 64.dp,
) {
    val transition = rememberInfiniteTransition(label = "updateRing")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "ringRot",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "ringPulse",
    )

    Canvas(modifier.size(ringSize)) {
        val c = center
        val r = size.minDimension / 2f - 4.dp.toPx()

        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(PlayGlow.copy(alpha = 0.30f), Color.Transparent),
                    center = c,
                    radius = r * 1.6f,
                ),
            center = c,
            radius = r * 1.6f,
        )
        drawCircle(OutlineSoft.copy(alpha = 0.4f), r, c, style = Stroke(3.dp.toPx()))
        rotate(rotation, c) {
            drawArc(
                brush =
                    Brush.sweepGradient(
                        listOf(Color.Transparent, PlayTop, PlayBottom),
                        center = c,
                    ),
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        val coreR = r * (0.34f + 0.08f * sin(pulse * 2f * PI).toFloat())
        drawCircle(Brush.radialGradient(listOf(Snow, PlayTop), c, coreR), coreR, c)
    }
}

/** Coral warning illustration for the error state — glass disc with an exclamation mark. */
@Composable
fun UpdateWarningIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.size(72.dp)) {
        val c = center
        val r = size.minDimension * 0.36f

        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Coral.copy(alpha = 0.30f), Color.Transparent),
                    center = c,
                    radius = r * 1.9f,
                ),
            center = c,
            radius = r * 1.9f,
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Color(0xFF4A2438), Color(0xFF2A1424)),
                    center = c,
                    radius = r,
                ),
            radius = r,
            center = c,
        )
        drawCircle(
            brush =
                Brush.sweepGradient(
                    listOf(
                        Coral.copy(alpha = 0.5f),
                        Color.Transparent,
                        Coral.copy(alpha = 0.25f),
                        Color.Transparent,
                        Coral.copy(alpha = 0.5f),
                    ),
                    center = c,
                ),
            radius = r,
            center = c,
            style = Stroke(1.2.dp.toPx()),
        )

        val barW = r * 0.22f
        drawRoundRect(
            Coral,
            topLeft = Offset(c.x - barW / 2f, c.y - r * 0.55f),
            size = Size(barW, r * 0.75f),
            cornerRadius = CornerRadius(barW / 2f),
        )
        drawCircle(Coral, barW * 0.62f, Offset(c.x, c.y + r * 0.45f))
    }
}

/** Tiny padlock used in the mandatory-update footer note. */
@Composable
fun UpdateLockIcon(
    modifier: Modifier = Modifier,
    tint: Color = Mist,
) {
    Canvas(modifier.size(11.dp)) {
        val w = size.width
        val h = size.height
        drawArc(
            tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.25f, h * 0.08f),
            size = Size(w * 0.5f, w * 0.5f),
            style = Stroke(w * 0.16f, cap = StrokeCap.Round),
        )
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.12f, h * 0.42f),
            size = Size(w * 0.76f, h * 0.5f),
            cornerRadius = CornerRadius(w * 0.16f),
        )
    }
}

/** Small download glyph for the primary CTA. */
@Composable
fun UpdateDownloadIcon(
    modifier: Modifier = Modifier,
    tint: Color = Snow,
) {
    Canvas(modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.11f
        val cx = w / 2f
        drawLine(tint, Offset(cx, h * 0.10f), Offset(cx, h * 0.52f), strokeW, StrokeCap.Round)
        drawPath(
            Path().apply {
                moveTo(w * 0.28f, h * 0.34f)
                lineTo(cx, h * 0.55f)
                lineTo(w * 0.72f, h * 0.34f)
            },
            tint,
            style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            Path().apply {
                moveTo(w * 0.15f, h * 0.58f)
                lineTo(w * 0.15f, h * 0.82f)
                lineTo(w * 0.85f, h * 0.82f)
                lineTo(w * 0.85f, h * 0.58f)
            },
            tint,
            style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
