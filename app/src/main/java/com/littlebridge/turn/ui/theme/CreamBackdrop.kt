package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * Shared storybook cream environment (home + settings) ("storybook cream"): a warm paper sky with soft
 * peach suns, a hanging leaf sprig in the top corner, tropical foliage in
 * the bottom corners and rolling green hills along the bottom edge — the
 * palette of the reference art.
 *
 * Everything is flat, calm color: no glows, no drift, no stars. The scene is
 * drawn in one static Canvas pass that only re-runs when the size changes.
 */
@Composable
fun CreamBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawHomeScenery(size.width, size.height)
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

/**
 * Home background: full-screen photo artwork, softly blurred with a dark overlay.
 *
 * The artwork is resolved by the caller via
 * `resources.getIdentifier("home_bg", "drawable", packageName)` so the app
 * compiles and runs before the file lands — drop the art at
 * `res/drawable-nodpi/home_bg.jpg` to enable it. Until then the original
 * cream scenery is drawn, pixel-identical to [CreamBackdrop].
 *
 * The blur (static layer; no-op below API 31) plus the scrim keep the art as
 * ambient scenery that never competes with the logo, CTA, cards or ads.
 * Screens must render on-photo text in light colors (see HomeScreen).
 */
@Composable
fun HomeBackdrop(
    artId: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (artId != 0) {
            Image(
                painter = painterResource(artId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                // Soft-focus the art (rendered once; ignored below API 31, where
                // the scrim alone keeps content legible) so it never competes.
                modifier = Modifier.fillMaxSize().blur(14.dp),
            )
            // Dark overlay — ambient, not a blackout.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            brush =
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            Color.Black.copy(alpha = 0.52f),
                                            Color.Black.copy(alpha = 0.34f),
                                            Color.Black.copy(alpha = 0.38f),
                                            Color.Black.copy(alpha = 0.58f),
                                        ),
                                ),
                        ),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHomeScenery(size.width, size.height)
            }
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

private fun DrawScope.drawHomeScenery(
    width: Float,
    height: Float,
) {
    // Warm cream sky.
    drawRect(
        brush =
            androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(HomeTheme.screenTop, HomeTheme.screenBottom),
            ),
    )

    // Soft peach suns — flat discs, no glow.
    drawCircle(HomeTheme.glowPeach.copy(alpha = 0.38f), width * 0.14f, Offset(width * 0.92f, height * 0.07f))
    drawCircle(HomeTheme.glowPeach.copy(alpha = 0.30f), width * 0.11f, Offset(width * 1.02f, height * 0.33f))

    // Hanging sprig — top-left corner.
    drawSprig(
        base = Offset(width * 0.03f, -height * 0.012f),
        tip = Offset(width * 0.15f, height * 0.07f),
        leafLength = width * 0.055f,
    )

    // Corner foliage — peeking from behind the hills.
    drawFoliageCluster(Offset(width * 0.015f, height * 0.85f), width, mirrored = false)
    drawFoliageCluster(Offset(width * 0.985f, height * 0.83f), width, mirrored = true)

    // Rolling green hills.
    drawHomeHills(width, height)
}

/** Teardrop leaf from [base] to [tip]; [width] is the half-width at the belly. */
private fun DrawScope.drawLeaf(
    base: Offset,
    tip: Offset,
    width: Float,
    color: Color,
) {
    val delta = tip - base
    val len = kotlin.math.sqrt(delta.x * delta.x + delta.y * delta.y)
    if (len <= 0f) return
    val dir = delta / len
    val perp = Offset(-dir.y, dir.x)
    drawPath(
        path =
            Path().apply {
                moveTo(base.x, base.y)
                quadraticTo(
                    (base + dir * (len * 0.5f) + perp * width).x,
                    (base + dir * (len * 0.5f) + perp * width).y,
                    tip.x,
                    tip.y,
                )
                quadraticTo(
                    (base + dir * (len * 0.5f) - perp * width).x,
                    (base + dir * (len * 0.5f) - perp * width).y,
                    base.x,
                    base.y,
                )
                close()
            },
        color = color,
    )
}

/** A curved stem with alternating leaves, hanging from the top-left corner. */
private fun DrawScope.drawSprig(
    base: Offset,
    tip: Offset,
    leafLength: Float,
) {
    val delta = tip - base
    val len = kotlin.math.sqrt(delta.x * delta.x + delta.y * delta.y)
    if (len <= 0f) return
    val dir = delta / len
    val perp = Offset(-dir.y, dir.x)

    drawPath(
        path =
            Path().apply {
                moveTo(base.x, base.y)
                quadraticTo(
                    base.x + delta.x * 0.5f + perp.x * len * 0.10f,
                    base.y + delta.y * 0.5f + perp.y * len * 0.10f,
                    tip.x,
                    tip.y,
                )
            },
        color = Color(0xFF4E8E4A),
        style =
            androidx.compose.ui.graphics.drawscope.Stroke(
                width = len * 0.018f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
    )

    // Alternating leaves along the stem.
    for (i in 1..6) {
        val t = i / 7f
        val anchor = base + delta * t + perp * len * 0.04f * (if (i % 2 == 0) 1f else -1f)
        val stemAngle = kotlin.math.atan2(dir.y, dir.x) * 180f / kotlin.math.PI.toFloat()
        val side = if (i % 2 == 0) 1f else -1f
        val leafAngle = stemAngle + side * 58f
        val leafLen = leafLength * (0.65f + 0.35f * (1f - t))
        val rad = Math.toRadians(leafAngle.toDouble())
        val leafTip =
            anchor +
                Offset(
                    kotlin.math.cos(rad).toFloat(),
                    kotlin.math.sin(rad).toFloat(),
                ) * leafLen
        drawLeaf(
            base = anchor,
            tip = leafTip,
            width = leafLength * 0.30f,
            color = if (i % 2 == 0) Color(0xFF5FAE5A) else Color(0xFF3E8E4A),
        )
    }
}

/** A fan of broad tropical leaves rising from a bottom corner. */
private fun DrawScope.drawFoliageCluster(
    corner: Offset,
    width: Float,
    mirrored: Boolean,
) {
    val fan =
        listOf(
            Triple(64f, 0.20f, Color(0xFFE8654F)),
            Triple(42f, 0.18f, Color(0xFFF09A4A)),
            Triple(40f, 0.22f, Color(0xFF5FAE5A)),
            Triple(18f, 0.20f, Color(0xFF3E7A46)),
            Triple(16f, 0.17f, Color(0xFFE8654F)),
        )
    fan.forEach { (angleDeg, lengthFraction, color) ->
        val screenAngle = if (mirrored) 180f - angleDeg else angleDeg
        val rad = Math.toRadians(screenAngle.toDouble())
        val tip =
            corner +
                Offset(
                    kotlin.math.cos(rad).toFloat(),
                    -kotlin.math.sin(rad).toFloat(),
                ) * width * lengthFraction
        drawLeaf(
            base = corner,
            tip = tip,
            width = width * lengthFraction * 0.30f,
            color = color,
        )
    }
}

/** Two rolling green hills along the bottom edge — fresh, calm, flat. */
private fun DrawScope.drawHomeHills(
    width: Float,
    height: Float,
) {
    // Far hill — light fresh green.
    drawPath(
        path =
            Path().apply {
                moveTo(0f, height)
                lineTo(0f, height * 0.855f)
                cubicTo(
                    width * 0.22f,
                    height * 0.80f,
                    width * 0.44f,
                    height * 0.88f,
                    width * 0.60f,
                    height * 0.855f,
                )
                cubicTo(
                    width * 0.78f,
                    height * 0.83f,
                    width * 0.86f,
                    height * 0.855f,
                    width,
                    height * 0.845f,
                )
                lineTo(width, height)
                close()
            },
        color = Color(0xFF9CCB6E),
    )
    // Near hill — deeper green.
    drawPath(
        path =
            Path().apply {
                moveTo(0f, height)
                lineTo(0f, height * 0.92f)
                cubicTo(
                    width * 0.3f,
                    height * 0.87f,
                    width * 0.62f,
                    height * 0.92f,
                    width,
                    height * 0.885f,
                )
                lineTo(width, height)
                close()
            },
        color = Color(0xFF6DB354),
    )
}
