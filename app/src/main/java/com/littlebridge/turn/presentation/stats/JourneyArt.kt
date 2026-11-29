package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.JourneyTheme

/** Painted world art for the hero portal / world thumbnails, 0-indexed. */
private val worldArtIds =
    listOf(
        R.drawable.map_bg_w01,
        R.drawable.map_bg_w02,
        R.drawable.map_bg_w03,
        R.drawable.map_bg_w04,
        R.drawable.map_bg_w05,
        R.drawable.map_bg_w06,
        R.drawable.map_bg_w07,
        R.drawable.map_bg_w08,
        R.drawable.map_bg_w09,
        R.drawable.map_bg_w10,
        R.drawable.map_bg_w11,
        R.drawable.map_bg_w12,
        R.drawable.map_bg_w13,
        R.drawable.map_bg_w14,
        R.drawable.map_bg_w15,
        R.drawable.map_bg_w16,
        R.drawable.map_bg_w17,
        R.drawable.map_bg_w18,
        R.drawable.map_bg_w19,
        R.drawable.map_bg_w20,
    )

fun journeyWorldArt(worldIndex: Int): Int = worldArtIds[worldIndex % worldArtIds.size]

/**
 * The journey environment: a very pale lavender sky with a soft peach sun,
 * scattered sparkles and a faint violet bloom — light, airy, magical.
 * One static Canvas pass; only re-runs on size change.
 */
@Composable
fun JourneyBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawJourneyScenery(size.width, size.height)
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            content()
        }
    }
}

private fun DrawScope.drawJourneyScenery(
    width: Float,
    height: Float,
) {
    // Very pale lavender sky.
    drawRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(JourneyTheme.screenTop, JourneyTheme.screenBottom),
            ),
    )

    // Soft peach sun — flat disc, no glow.
    drawCircle(
        JourneyTheme.glowPeach.copy(alpha = 0.35f),
        radius = width * 0.13f,
        center = Offset(width * 0.92f, height * 0.06f),
    )

    // Faint violet bloom behind the hero area.
    drawCircle(JourneyTheme.violet.copy(alpha = 0.10f), width * 0.45f, Offset(width * 0.12f, height * 0.14f))
    drawCircle(JourneyTheme.magenta.copy(alpha = 0.05f), width * 0.4f, Offset(width * 0.95f, height * 0.55f))

    // Scattered sparkles.
    val colors =
        listOf(
            JourneyTheme.gold,
            JourneyTheme.magenta,
            JourneyTheme.cyan,
            JourneyTheme.violet,
        )
    val spots =
        listOf(
            Triple(0.08f, 0.05f, 0.011f),
            Triple(0.30f, 0.032f, 0.008f),
            Triple(0.52f, 0.05f, 0.007f),
            Triple(0.75f, 0.028f, 0.010f),
            Triple(0.90f, 0.12f, 0.009f),
            Triple(0.05f, 0.38f, 0.008f),
            Triple(0.95f, 0.40f, 0.008f),
            Triple(0.05f, 0.60f, 0.008f),
            Triple(0.95f, 0.66f, 0.009f),
            Triple(0.50f, 0.92f, 0.008f),
        )
    spots.forEachIndexed { i, (x, y, r) ->
        drawSparkle(
            center = Offset(width * x, height * y),
            radius = width * r,
            color = colors[i % 4].copy(alpha = 0.5f),
        )
    }
}

/** Four-point sparkle: a tapered diamond star. */
internal fun DrawScope.drawSparkle(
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
