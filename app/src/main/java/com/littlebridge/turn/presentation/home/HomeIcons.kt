package com.littlebridge.turn.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * Custom, consistent icon system for the home screen (doc §33 "Iconography").
 * Every icon shares the same stroke weight, rounded caps/joins and visual
 * size so the set reads as one family. Drawn with Canvas paths rather than
 * emoji or Material icons to keep the game's hand-crafted identity.
 */
enum class HomeIconKind {
    PLAY,
    LEVELS,
    DAILY,
    ENDLESS,
    CHARACTER,
    CREATE,
    STATS,
    SETTINGS,
    STAR,
    ARROW,
    COMMUNITY,
}

@Composable
fun HomeIcon(
    kind: HomeIconKind,
    tint: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = Dp(2f),
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val sw = strokeWidth.toPx().coerceAtMost(s * 0.09f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            HomeIconKind.PLAY -> drawPlay(s, tint, stroke)
            HomeIconKind.LEVELS -> drawLevels(s, tint, stroke)
            HomeIconKind.DAILY -> drawDaily(s, tint, stroke)
            HomeIconKind.ENDLESS -> drawEndless(s, tint, stroke)
            HomeIconKind.CHARACTER -> drawCharacter(s, tint, stroke)
            HomeIconKind.CREATE -> drawCreate(s, tint, stroke)
            HomeIconKind.STATS -> drawStats(s, tint, stroke)
            HomeIconKind.SETTINGS -> drawSettings(s, tint, stroke)
            HomeIconKind.STAR -> drawStar(s, tint, stroke)
            HomeIconKind.ARROW -> drawArrow(s, tint, stroke)
            HomeIconKind.COMMUNITY -> drawStar(s, tint, stroke) // reuse star for community
        }
    }
}

private fun DrawScope.drawPlay(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    val m = s * 0.24f
    val path =
        Path().apply {
            moveTo(m, m * 0.85f)
            lineTo(s - m * 0.7f, s / 2f)
            lineTo(m, s - m * 0.85f)
            close()
        }
    drawPath(path, color)
}

private fun DrawScope.drawLevels(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // Three nodes connected by a winding path (the world map motif).
    val r = s * 0.085f
    val cx = s / 2f
    val pts =
        listOf(
            Offset(s * 0.30f, s * 0.72f),
            Offset(cx, s * 0.40f),
            Offset(s * 0.70f, s * 0.26f),
        )
    drawLine(color, pts[0], pts[1], strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(color, pts[1], pts[2], strokeWidth = stroke.width, cap = StrokeCap.Round)
    pts.forEach { drawCircle(color, r, it, style = Stroke(width = stroke.width)) }
    drawCircle(color, r * 0.5f, pts[2])
}

private fun DrawScope.drawDaily(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // A sun / calendar-day hybrid: ring with rays + a center dot.
    val cx = s / 2f
    val cy = s * 0.52f
    val r = s * 0.20f
    drawCircle(color, r, Offset(cx, cy), style = Stroke(width = stroke.width))
    drawCircle(color, r * 0.42f, Offset(cx, cy))
    val rayLen = s * 0.10f
    val rayInner = r + s * 0.05f
    for (i in 0 until 8) {
        val a = (i * 45).toDouble()
        val dx = kotlin.math.cos(Math.toRadians(a)).toFloat()
        val dy = kotlin.math.sin(Math.toRadians(a)).toFloat()
        drawLine(
            color,
            Offset(cx + dx * rayInner, cy + dy * rayInner),
            Offset(cx + dx * (rayInner + rayLen), cy + dy * (rayInner + rayLen)),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawEndless(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // Infinity / lemniscate approximated by two overlapping loops.
    val cy = s / 2f
    val r = s * 0.18f
    val gap = s * 0.04f
    drawCircle(color, r, Offset(s * 0.34f, cy), style = Stroke(width = stroke.width))
    drawCircle(color, r, Offset(s * 0.66f, cy), style = Stroke(width = stroke.width))
    // Cross-over lines at the middle.
    drawLine(
        color,
        Offset(s * 0.34f + r * 0.70f, cy - r * 0.70f),
        Offset(s * 0.66f - r * 0.70f, cy + r * 0.70f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(s * 0.34f + r * 0.70f, cy + r * 0.70f),
        Offset(s * 0.66f - r * 0.70f, cy - r * 0.70f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawCharacter(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // A ball with a subtle face dot — the player object.
    val cx = s / 2f
    val cy = s / 2f
    val r = s * 0.27f
    drawCircle(color, r, Offset(cx, cy), style = Stroke(width = stroke.width))
    // Specular highlight.
    drawCircle(color, r * 0.22f, Offset(cx - r * 0.4f, cy - r * 0.4f))
}

private fun DrawScope.drawCreate(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // A pencil diagonal with a small tip.
    val m = s * 0.22f
    val path =
        Path().apply {
            moveTo(m, s - m)
            lineTo(s - m, m)
        }
    drawPath(path, color, style = stroke)
    // Tip (lower-left).
    drawLine(
        color,
        Offset(m, s - m),
        Offset(m * 0.7f, s - m * 0.7f),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
    // Nib triangle.
    val tip =
        Path().apply {
            moveTo(m * 0.55f, s - m * 0.55f)
            lineTo(m * 0.78f, s - m * 0.78f)
            lineTo(m * 0.92f, s - m * 0.62f)
            close()
        }
    drawPath(tip, color)
}

private fun DrawScope.drawStats(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // Three ascending bars.
    val base = s * 0.78f
    val bw = s * 0.12f
    val gap = s * 0.08f
    val startX = s * 0.24f
    val heights = floatArrayOf(s * 0.20f, s * 0.34f, s * 0.50f)
    heights.forEachIndexed { i, h ->
        val x = startX + i * (bw + gap)
        drawLine(
            color,
            Offset(x, base),
            Offset(x, base - h),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
    drawLine(
        color,
        Offset(s * 0.20f, base),
        Offset(s * 0.80f, base),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawSettings(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    // Gear: outer ring with 8 teeth + center hole.
    val cx = s / 2f
    val cy = s / 2f
    val r = s * 0.24f
    val teeth = 8
    val toothLen = s * 0.08f
    for (i in 0 until teeth) {
        val a = Math.toRadians((i * (360.0 / teeth)).toDouble())
        val dx = kotlin.math.cos(a).toFloat()
        val dy = kotlin.math.sin(a).toFloat()
        drawLine(
            color,
            Offset(cx + dx * r, cy + dy * r),
            Offset(cx + dx * (r + toothLen), cy + dy * (r + toothLen)),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(color, r, Offset(cx, cy), style = Stroke(width = stroke.width))
    drawCircle(color, r * 0.34f, Offset(cx, cy), style = Stroke(width = stroke.width))
}

private fun DrawScope.drawStar(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    val cx = s / 2f
    val cy = s / 2f
    val outer = s * 0.30f
    val inner = outer * 0.42f
    val path = Path()
    for (i in 0 until 10) {
        val a = Math.toRadians((-90.0 + i * 36.0))
        val rad = if (i % 2 == 0) outer else inner
        val x = cx + (kotlin.math.cos(a) * rad).toFloat()
        val y = cy + (kotlin.math.sin(a) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawArrow(
    s: Float,
    color: Color,
    stroke: Stroke,
) {
    val cy = s / 2f
    val m = s * 0.26f
    drawLine(
        color,
        Offset(m, cy),
        Offset(s - m, cy),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round,
    )
    val path =
        Path().apply {
            moveTo(s - m, cy)
            lineTo(s - m * 1.7f, cy - m * 0.7f)
            lineTo(s - m * 1.7f, cy + m * 0.7f)
            close()
        }
    drawPath(path, color)
}
