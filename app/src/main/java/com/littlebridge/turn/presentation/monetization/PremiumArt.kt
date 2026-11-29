package com.littlebridge.turn.presentation.monetization

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.littlebridge.turn.ui.theme.PremiumTheme

/*
 * Canvas artwork for the "Go Premium" screen: a light magical backdrop with
 * blooms and sparkles, the crown-in-orb hero, and a small gift-box glyph.
 * Everything is flat storybook color in static passes; motion lives in the
 * composables that wrap these (floating, glow pulse) and honors reduced
 * motion.
 */

/** Light lavender → warm white → pale pink stage with blooms and sparkles. */
@Composable
fun PremiumBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPremiumScenery(size.width, size.height)
        }
        Box(modifier = Modifier.fillMaxSize()) { content() }
    }
}

private fun DrawScope.drawPremiumScenery(
    width: Float,
    height: Float,
) {
    drawRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(PremiumTheme.screenTop, PremiumTheme.screenMid, PremiumTheme.screenBottom),
            ),
    )
    // Violet bloom behind the hero orb.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(PremiumTheme.glowViolet.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(width * 0.5f, height * 0.14f),
            ),
        radius = width * 0.55f,
        center = Offset(width * 0.5f, height * 0.14f),
    )
    // Warm peach glow on the right, pink bloom low-left.
    drawCircle(
        PremiumTheme.glowPeach.copy(alpha = 0.30f),
        width * 0.30f,
        Offset(width * 1.02f, height * 0.34f),
    )
    drawCircle(
        PremiumTheme.glowPink.copy(alpha = 0.22f),
        width * 0.34f,
        Offset(width * -0.02f, height * 0.72f),
    )
    // Faint curved light trails.
    drawTrail(width, height, Offset(width * 0.08f, height * 0.30f), Offset(width * 0.55f, height * 0.16f))
    drawTrail(width, height, Offset(width * 0.95f, height * 0.62f), Offset(width * 0.45f, height * 0.80f))
    // Scattered sparkles.
    val spots =
        listOf(
            Quadruple(0.10f, 0.10f, 0.012f, PremiumTheme.gold),
            Quadruple(0.24f, 0.045f, 0.008f, PremiumTheme.magenta),
            Quadruple(0.78f, 0.06f, 0.010f, PremiumTheme.gold),
            Quadruple(0.92f, 0.16f, 0.008f, PremiumTheme.cyan),
            Quadruple(0.06f, 0.46f, 0.009f, PremiumTheme.pink),
            Quadruple(0.94f, 0.44f, 0.009f, PremiumTheme.gold),
            Quadruple(0.12f, 0.86f, 0.010f, PremiumTheme.gold),
            Quadruple(0.88f, 0.90f, 0.009f, PremiumTheme.magenta),
        )
    spots.forEach { spot ->
        drawPremiumSparkle(
            Offset(width * spot.x, height * spot.y),
            width * spot.r,
            spot.color.copy(alpha = 0.6f),
        )
    }
}

private data class Quadruple(
    val x: Float,
    val y: Float,
    val r: Float,
    val color: Color,
)

/** A thin curved light trail between two points. */
private fun DrawScope.drawTrail(
    width: Float,
    height: Float,
    start: Offset,
    end: Offset,
) {
    val path =
        Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(
                (start.x + end.x) / 2f + width * 0.08f,
                (start.y + end.y) / 2f - height * 0.05f,
                end.x,
                end.y,
            )
        }
    drawPath(
        path,
        Color.White.copy(alpha = 0.5f),
        style = Stroke(width = width * 0.004f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
}

/** Four-point sparkle. */
internal fun DrawScope.drawPremiumSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path =
        Path().apply {
            moveTo(center.x, center.y - radius)
            quadraticTo(center.x + radius * 0.18f, center.y - radius * 0.18f, center.x + radius, center.y)
            quadraticTo(center.x + radius * 0.18f, center.y + radius * 0.15f, center.x, center.y + radius)
            quadraticTo(center.x - radius * 0.18f, center.y + radius * 0.15f, center.x - radius, center.y)
            quadraticTo(center.x - radius * 0.15f, center.y - radius * 0.15f, center.x, center.y - radius)
            close()
        }
    drawPath(path, color)
}

/** The hero: a polished gold crown inside a violet orb with rim and glow. */
fun DrawScope.drawCrownOrb(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val orb = size.minDimension * 0.36f
    // Bloom behind the orb.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(PremiumTheme.glowViolet.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = size.minDimension * 0.52f,
        center = Offset(cx, cy),
    )
    // Orb body.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(Color(0xFFA98BFF), PremiumTheme.violetDeep),
                center = Offset(cx - orb * 0.35f, cy - orb * 0.4f),
                radius = orb * 2.3f,
            ),
        radius = orb,
        center = Offset(cx, cy),
    )
    // Gold rim.
    drawCircle(
        brush = Brush.sweepGradient(listOf(PremiumTheme.gold, PremiumTheme.goldDeep, PremiumTheme.gold)),
        radius = orb,
        center = Offset(cx, cy),
        style = Stroke(width = orb * 0.13f),
    )
    // Inner rim light.
    drawCircle(
        Color.White.copy(alpha = 0.35f),
        radius = orb * 0.94f,
        center = Offset(cx, cy),
        style = Stroke(width = orb * 0.03f),
    )
    // Specular highlight.
    drawCircle(
        Color.White.copy(alpha = 0.45f),
        radius = orb * 0.16f,
        center = Offset(cx - orb * 0.42f, cy - orb * 0.45f),
    )
    drawCrown(cx, cy - orb * 0.06f, orb * 0.62f)
    // Tiny companion sparkles.
    drawPremiumSparkle(Offset(cx + orb * 1.25f, cy - orb * 0.9f), orb * 0.16f, PremiumTheme.gold)
    drawPremiumSparkle(Offset(cx - orb * 1.3f, cy + orb * 0.5f), orb * 0.12f, Color.White.copy(alpha = 0.85f))
}

/** A polished gold crown: band, three spikes, tip balls and jewels. */
private fun DrawScope.drawCrown(
    cx: Float,
    cy: Float,
    crown: Float,
) {
    val gold =
        Brush.verticalGradient(
            listOf(Color(0xFFFFE9A8), PremiumTheme.gold, PremiumTheme.goldDeep),
            startY = cy - crown,
            endY = cy + crown * 0.8f,
        )
    // Crown body — three spikes rising from a band.
    val body =
        Path().apply {
            moveTo(cx - crown, cy + crown * 0.35f)
            lineTo(cx - crown * 0.95f, cy - crown * 0.55f)
            lineTo(cx - crown * 0.45f, cy - crown * 0.1f)
            lineTo(cx, cy - crown * 0.95f)
            lineTo(cx + crown * 0.45f, cy - crown * 0.1f)
            lineTo(cx + crown * 0.95f, cy - crown * 0.55f)
            lineTo(cx + crown, cy + crown * 0.35f)
            close()
        }
    drawPath(body, gold)
    // Base band.
    drawRoundRect(
        brush = gold,
        topLeft = Offset(cx - crown * 1.02f, cy + crown * 0.42f),
        size = Size(crown * 2.04f, crown * 0.34f),
        cornerRadius =
            androidx.compose.ui.geometry
                .CornerRadius(crown * 0.12f),
    )
    // Tip balls.
    listOf(-0.95f, 0f, 0.95f).forEach { dx ->
        val tipY = if (dx == 0f) cy - crown * 0.95f else cy - crown * 0.55f
        drawCircle(Color(0xFFFFE9A8), crown * 0.11f, Offset(cx + crown * dx, tipY))
    }
    // Jewels — center diamond on the band, side dots on the body.
    val jewel =
        Path().apply {
            moveTo(cx, cy + crown * 0.14f)
            lineTo(cx + crown * 0.14f, cy + crown * 0.30f)
            lineTo(cx, cy + crown * 0.46f)
            lineTo(cx - crown * 0.14f, cy + crown * 0.30f)
            close()
        }
    drawPath(jewel, Color(0xFFB14BF4))
    drawCircle(Color(0xFFFF8BD4), crown * 0.07f, Offset(cx - crown * 0.5f, cy + crown * 0.1f))
    drawCircle(Color(0xFFFF8BD4), crown * 0.07f, Offset(cx + crown * 0.5f, cy + crown * 0.1f))
}

/** Small gift box for the plans-pending banner. */
fun DrawScope.drawGiftBox(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val w = size.minDimension * 0.30f
    // Glow.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(PremiumTheme.gold.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = size.minDimension * 0.55f,
        center = Offset(cx, cy),
    )
    // Box body.
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFB14BF4), Color(0xFF7C3FC0))),
        topLeft = Offset(cx - w, cy),
        size = Size(w * 2f, w * 1.5f),
        cornerRadius =
            androidx.compose.ui.geometry
                .CornerRadius(w * 0.16f),
    )
    // Lid.
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFC97BF7), Color(0xFF9D5BE8))),
        topLeft = Offset(cx - w * 1.12f, cy - w * 0.52f),
        size = Size(w * 2.24f, w * 0.56f),
        cornerRadius =
            androidx.compose.ui.geometry
                .CornerRadius(w * 0.14f),
    )
    // Ribbon.
    drawRect(PremiumTheme.gold, topLeft = Offset(cx - w * 0.16f, cy), size = Size(w * 0.32f, w * 1.5f))
    drawRect(PremiumTheme.gold, topLeft = Offset(cx - w * 1.12f, cy - w * 0.52f), size = Size(w * 2.24f, w * 0.16f))
    // Bow.
    drawCircle(PremiumTheme.gold, w * 0.16f, Offset(cx - w * 0.28f, cy - w * 0.72f))
    drawCircle(PremiumTheme.gold, w * 0.16f, Offset(cx + w * 0.28f, cy - w * 0.72f))
    drawCircle(Color(0xFFFFE9A8), w * 0.07f, Offset(cx, cy - w * 0.72f))
    // Sparkle.
    drawPremiumSparkle(Offset(cx + w * 1.15f, cy - w * 0.9f), w * 0.22f, PremiumTheme.gold)
}
