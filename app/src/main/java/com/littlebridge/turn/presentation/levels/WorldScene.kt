package com.littlebridge.turn.presentation.levels

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.sin

/**
 * Static SVG world scenes with Compose animation overlays (Option 1).
 *
 * The SVGs render statically via Coil's SVG decoder — gradients, masks,
 * and <use> are all handled; only SMIL motion is dropped. The overlays
 * below rebuild that motion as a [Canvas] layer on top, additive to
 * whatever is baked into the SVG.
 *
 * Motion is gated by both [LocalReducedMotion] (app setting) and the
 * system animator-duration-scale (developer option), so the overlays
 * are skipped entirely when motion is disabled — zero animation frames.
 *
 * Scene coordinates are in SVG artboard space (1500 x 330) and scaled
 * independently on X/Y so the overlays align regardless of the
 * container's aspect ratio.
 */
private const val SCENE_W = 1500f
private const val SCENE_H = 330f

/** World indices that have SVG scene assets in assets/worlds/. */
private val svgWorldIndices = setOf(0, 1, 2)

/** Returns the asset path for a world's SVG scene, or null if none. */
internal fun worldSceneAssetPath(worldIndex: Int): String? =
    if (worldIndex in svgWorldIndices) {
        "worlds/world_${(worldIndex + 1).toString().padStart(2, '0')}.svg"
    } else {
        null
    }

@Composable
private fun rememberSvgLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context).components { add(SvgDecoder.Factory()) }.build()
    }
}

/**
 * Renders a static SVG world scene with an optional animation overlay.
 *
 * The SVG is stretched via [ContentScale.FillBounds] to fill [modifier].
 * The [overlay] is drawn on top and is only composed when motion is
 * enabled. If the SVG asset doesn't exist, [fallback] is rendered
 * instead.
 */
@Composable
internal fun WorldScene(
    assetPath: String,
    modifier: Modifier = Modifier,
    overlay: @Composable () -> Unit = {},
    fallback: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val reducedMotion = LocalReducedMotion.current
    val motionOk = remember(reducedMotion) {
        !reducedMotion &&
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) > 0f
    }
    val assetExists = remember(assetPath) {
        runCatching { context.assets.open(assetPath).use { } }.isSuccess
    }

    if (!assetExists) {
        fallback()
        return
    }

    Box(modifier) {
        AsyncImage(
            model = "file:///android_asset/$assetPath",
            imageLoader = rememberSvgLoader(),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
        )
        if (motionOk) overlay()
    }
}

/**
 * Returns the appropriate overlay composable for a world index,
 * or null if the world has no overlay.
 */
@Composable
internal fun worldSceneOverlay(worldIndex: Int): (@Composable () -> Unit)? =
    when (worldIndex) {
        0 -> { -> World1Overlay() }
        1 -> { -> World2Overlay() }
        2 -> { -> World3Overlay() }
        else -> null
    }

// ═══════════════════════════════════════════════════════════════════
// World 1 — pulsing sun glow, heat shimmer, drifting dust
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun World1Overlay() {
    val t = rememberInfiniteTransition(label = "w1")
    val glow by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )
    val shimmer by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "shimmer",
    )
    val dustT by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(13000, easing = LinearEasing)),
        label = "dust",
    )

    Canvas(Modifier.fillMaxSize()) {
        val sx = size.width / SCENE_W
        val sy = size.height / SCENE_H
        val sun = Offset(745f * sx, 232f * sy)

        // pulsing glow over the baked-in sun
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFF6D8).copy(alpha = 0.25f + 0.25f * glow),
                1f to Color.Transparent,
                center = sun, radius = 130f * sx,
            ),
            radius = 130f * sx, center = sun,
        )
        drawCircle(
            Color(0xFFFFF1BD).copy(alpha = 0.35f * glow),
            radius = (46f + 3f * glow) * sx,
            center = sun,
        )

        // heat shimmer on the horizon
        val mistC = Offset(750f * sx, 252f * sy)
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFE9CF).copy(alpha = 0.18f + 0.14f * shimmer),
                1f to Color.Transparent,
                center = mistC, radius = 480f * sx,
            ),
            radius = 480f * sx, center = mistC,
        )

        // dust motes drifting right, fading in/out
        listOf(Triple(500f, 250f, 0f), Triple(860f, 262f, .4f), Triple(1100f, 240f, .75f))
            .forEach { (x0, y, phase) ->
                val p = (dustT + phase) % 1f
                val fade = if (p < .15f) p / .15f else if (p > .7f) (1f - p) / .3f else 1f
                drawCircle(
                    Color(0xFFFFEDD2).copy(alpha = .85f * fade), 2f * sx,
                    Offset((x0 + 170f * p) * sx, (y - 10f * sin(p * PI).toFloat()) * sy),
                )
            }
    }
}

// ═══════════════════════════════════════════════════════════════════
// World 2 — shooting star, rolling mist, fireflies
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun World2Overlay() {
    val t = rememberInfiniteTransition(label = "w2")
    val cycle by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(15000, easing = LinearEasing)),
        label = "cycle",
    )
    val mist1 by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(16000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "m1",
    )
    val mist2 by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(21000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "m2",
    )
    val blink by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "blink",
    )
    val wander by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "wander",
    )

    Canvas(Modifier.fillMaxSize()) {
        val sx = size.width / SCENE_W
        val sy = size.height / SCENE_H

        // shooting star, visible for ~2s of every 15s
        val p = ((cycle - 0.5f) / 0.13f).coerceIn(0f, 1f)
        if (p > 0f && p < 1f) {
            val pos = Offset((1560f - 320f * p) * sx, (18f + 104f * p) * sy)
            drawLine(
                Color.White.copy(alpha = .35f), pos,
                Offset(pos.x + 46f * sx, pos.y - 15f * sy),
                2f * sx, StrokeCap.Round,
            )
            drawCircle(Color.White, 2.2f * sx, pos)
        }

        // rolling ground mist
        listOf(400f to mist1, 1000f to mist2).forEach { (cx, m) ->
            val c = Offset((cx + 55f * m) * sx, 288f * sy)
            drawCircle(
                Brush.radialGradient(
                    0f to Color(0xFFCBB6F0).copy(alpha = 0.35f),
                    1f to Color.Transparent,
                    center = c, radius = 320f * sx,
                ),
                radius = 320f * sx, center = c,
            )
        }

        // two wandering, blinking fireflies
        listOf(0f to 0f, 0.5f to 340f).forEach { (phase, x0) ->
            val q = (wander + phase) % 1f
            val pos = Offset(
                (x0 + 70f * sin(2 * PI * q).toFloat() + 30f * sin(4 * PI * q).toFloat()) * sx,
                (282f + 22f * sin(3 * PI * q).toFloat()) * sy,
            )
            drawCircle(Color(0xFFD6FF7A).copy(alpha = 0.25f * blink), 4.5f * sx, pos)
            drawCircle(Color(0xFFEAFF9E).copy(alpha = 0.4f + 0.6f * blink), 1.5f * sx, pos)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// World 3 — flowing river ripples + jumping fish
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun World3Overlay() {
    val t = rememberInfiniteTransition(label = "w3")
    val ripple by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "ripple",
    )
    val fishT by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "fish",
    )

    Canvas(Modifier.fillMaxSize()) {
        val sx = size.width / SCENE_W
        val sy = size.height / SCENE_H

        // ripple streaks flowing down-river
        listOf(570f to 296f, 640f to 306f, 600f to 318f, 700f to 296f).forEachIndexed { i, (x, y) ->
            val p = (ripple + i * 0.28f) % 1f
            val a = if (p < .25f) p / .25f else if (p > .7f) (1f - p) / .3f else 1f
            val ox = x + 22f * p
            val oy = y + 16f * p
            val path = Path().apply {
                moveTo(ox * sx, oy * sy)
                quadraticBezierTo((ox + 18f) * sx, (oy - 6f) * sy, (ox + 38f) * sx, (oy - 1f) * sy)
            }
            drawPath(path, Color(0xFFEAF7FB).copy(alpha = .8f * a), style = Stroke(2.5f * sx, cap = StrokeCap.Round))
        }

        // fish arc every 9s
        val fp = (fishT - 0.55f) / 0.13f
        if (fp in 0f..1f) {
            val arc = 4f * fp * (1f - fp) // parabola 0->1->0
            val fx = (620f + 56f * fp) * sx
            val fy = (306f - 44f * arc) * sy
            rotate(degrees = -60f + 120f * fp, pivot = Offset(fx, fy)) {
                drawOval(Color(0xFFF2A25C), Offset(fx - 9f * sx, fy - 4.5f * sy), Size(18f * sx, 9f * sy))
            }
        }
    }
}
