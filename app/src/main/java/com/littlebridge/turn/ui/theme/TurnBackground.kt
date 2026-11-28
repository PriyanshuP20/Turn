package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * Deep midnight-indigo backdrop with two almost imperceptible ambient glows
 * drifting over 15-20s (doc §42 "Background"). Every screen composes this.
 * Unlockable world themes recolor the gradient (doc: "Board Collectibles").
 *
 * Perf (task 1.2): the glows are pre-rendered once into small bitmaps.
 * Previously a Paint and two RadialGradient shaders were allocated on EVERY
 * frame of EVERY screen.
 *
 * Perf (task 1.5): the drift is driven by a manual frame loop that request-
 * suspends entirely while the app is not RESUMED — zero animation work or
 * redraws when backgrounded.
 *
 * Perf (task 1.6): the glows are rendered as static `Image` composables with
 * `graphicsLayer` translation. The drift values are read inside the
 * `graphicsLayer` block (draw-phase), so the GPU moves the compositing layer
 * without any Canvas redraw — the background Canvas draws the gradient once
 * and never invalidates again.
 */

/**
 * Per-screen environment backdrop ("Screen color worlds").
 *
 * By default the backdrop follows the player's unlocked world theme, but
 * any screen can pass its own [palette] — home lives at sunset, gameplay
 * in forest-teal, settings on warm cream — and [hills] layers green
 * terrain silhouettes along the bottom edge so the screen reads as a
 * landscape rather than a gradient.
 *
 * Perf (tasks 1.2/1.5/1.6): glows and hills are pre-rendered bitmaps;
 * drift is GPU-only via graphicsLayer and suspends off-RESUME.
 * Perf (audit P1-9): bitmap construction runs on Dispatchers.Default, never
 * in composition on the main thread.
 */
@Composable
fun TurnBackground(
    modifier: Modifier = Modifier,
    palette: WorldThemeColors? = null,
    hills: Boolean = false,
    content: @Composable () -> Unit,
) {
    val theme = LocalBackgroundTheme.current
    val colors = palette ?: worldThemeColors(theme)
    val topColor = colors.top
    val glowA = colors.glowA
    val glowB = colors.glowB

    val reducedMotion = LocalReducedMotion.current
    val resumed = rememberAppResumed()
    val density = LocalDensity.current

    val driftA =
        rememberDrift(
            start = -0.1f,
            end = 0.12f,
            oneWayMs = 18_000L,
            reducedMotionValue = 0f,
            reducedMotion = reducedMotion,
            resumed = resumed,
        )
    val driftB =
        rememberDrift(
            start = 0.9f,
            end = 1.08f,
            oneWayMs = 24_000L,
            reducedMotionValue = 1f,
            reducedMotion = reducedMotion,
            resumed = resumed,
        )

    // One-time cached gradient — rebuilt only on theme change.
    val backgroundBrush =
        remember(topColor, colors.bottom) {
            Brush.verticalGradient(colors = listOf(topColor, colors.bottom))
        }

    // Track canvas size for glow positioning.
    var canvasWidth by remember { mutableIntStateOf(0) }
    var canvasHeight by remember { mutableIntStateOf(0) }

    // Bitmap construction is off the main thread (audit P1-9): a full-screen
    // star field allocated during composition showed up as cold-start jank.
    // produceState keeps the last image until the new size is ready, so a
    // resize never flashes an empty background.
    val glowABitmap by produceState<ImageBitmap?>(null, canvasWidth, glowA) {
        value = withContext(Dispatchers.Default) { buildGlowBitmap(canvasWidth, glowA)?.asImageBitmap() }
    }
    val glowBBitmap by produceState<ImageBitmap?>(null, canvasWidth, glowB) {
        value = withContext(Dispatchers.Default) { buildGlowBitmap(canvasWidth, glowB)?.asImageBitmap() }
    }
    // Static star field — drawn once into a bitmap, composited every frame
    // for free. Gives every screen a night-sky texture instead of flat color.
    val starsBitmap by produceState<ImageBitmap?>(null, canvasWidth, canvasHeight) {
        value = withContext(Dispatchers.Default) { buildStarsBitmap(canvasWidth, canvasHeight)?.asImageBitmap() }
    }

    // Pre-compute glow display sizes in dp for the Image composables.
    val glowASizeDp =
        remember(canvasWidth, density) {
            if (canvasWidth <= 0) 0.dp else with(density) { (canvasWidth * 1.5f).toDp() }
        }
    val glowBSizeDp =
        remember(canvasWidth, density) {
            if (canvasWidth <= 0) 0.dp else with(density) { (canvasWidth * 1.3f).toDp() }
        }

    Box(modifier = modifier.fillMaxSize()) {
        // Background gradient — static Canvas, draws once and never
        // redraws for drift (no drift state reads inside it).
        Canvas(
            modifier =
                Modifier
                    .fillMaxSize()
                    .onSizeChanged {
                        canvasWidth = it.width
                        canvasHeight = it.height
                    },
        ) {
            drawRect(brush = backgroundBrush)
        }

        // Star field — static bitmap, no per-frame cost. Fades out on
        // bright screens (cream) where stars would read as dirt.
        val stars = starsBitmap
        if (stars != null && canvasWidth > 0 && canvasHeight > 0 && !hills) {
            Image(
                bitmap = stars,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Layered green hills — the bottom of the screen becomes a
        // landscape. Two silhouettes with a warm rim light.
        if (hills && canvasWidth > 0 && canvasHeight > 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHillLayers(canvasWidth.toFloat(), canvasHeight.toFloat())
            }
        }

        // Glow A — static bitmap, GPU-translated via graphicsLayer.
        // The drift read inside graphicsLayer is a draw-phase operation:
        // the compositing layer moves on the GPU without invalidating
        // the background Canvas.
        val glowAImage = glowABitmap
        if (glowAImage != null && canvasWidth > 0 && canvasHeight > 0) {
            val glowSizePx = canvasWidth * 1.5f
            Image(
                bitmap = glowAImage,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(glowASizeDp)
                        .graphicsLayer {
                            val cx = canvasWidth * (0.28f + driftA)
                            val cy = canvasHeight * 0.18f
                            translationX = cx - glowSizePx / 2f
                            translationY = cy - glowSizePx / 2f
                        },
            )
        }

        // Glow B — static bitmap, GPU-translated via graphicsLayer.
        val glowBImage = glowBBitmap
        if (glowBImage != null && canvasWidth > 0 && canvasHeight > 0) {
            val glowSizePx = canvasWidth * 1.3f
            Image(
                bitmap = glowBImage,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(glowBSizeDp)
                        .graphicsLayer {
                            val cx = canvasWidth * (0.78f + (driftB - 1f))
                            val cy = canvasHeight * 0.86f
                            translationX = cx - glowSizePx / 2f
                            translationY = cy - glowSizePx / 2f
                        },
            )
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
 * Ambient triangle-wave drift that advances only while the app is visible.
 *
 * Equivalent of the old `rememberInfiniteTransition` + Reverse tween (start →
 * end → start → …), but the frame loop *suspends entirely* when the app is
 * backgrounded or reduced-motion is on — no Choreographer work, no redraws.
 * Elapsed time is preserved across pauses, so the glow resumes exactly where
 * it left off instead of jumping.
 */
@Composable
private fun rememberDrift(
    start: Float,
    end: Float,
    oneWayMs: Long,
    reducedMotionValue: Float,
    reducedMotion: Boolean,
    resumed: Boolean,
): Float {
    val drift = remember { mutableFloatStateOf(reducedMotionValue) }
    val elapsed = remember { mutableLongStateOf(0L) }

    LaunchedEffect(reducedMotion, resumed) {
        if (reducedMotion) {
            drift.floatValue = reducedMotionValue
            elapsed.longValue = 0L
            return@LaunchedEffect
        }
        if (!resumed) return@LaunchedEffect
        var lastFrame = -1L
        while (true) {
            val now = withFrameNanos { it }
            if (lastFrame < 0L) {
                lastFrame = now
                continue
            }
            val dt = now - lastFrame
            lastFrame = now
            elapsed.longValue += dt
            val full = oneWayMs * 2L
            val t = ((elapsed.longValue / 1_000_000L) % full).toFloat() / full.toFloat()
            val k = if (t < 0.5f) t * 2f else (1f - t) * 2f // triangle: 0→1→0
            drift.floatValue = start + (end - start) * k
        }
    }
    return drift.floatValue
}

/**
 * Pre-render one soft radial glow into a small bitmap. [widthPx] is the
 * canvas width the glow's radius is derived from (0 → not laid out yet).
 * Returns null before first layout so nothing draws at the wrong scale.
 */
private fun buildGlowBitmap(
    widthPx: Int,
    color: Color,
): android.graphics.Bitmap? {
    if (widthPx <= 0) return null
    val radius = widthPx * 0.75f
    val side = (radius / 4f).toInt().coerceIn(2, 512)
    val bitmap =
        android.graphics.Bitmap.createBitmap(
            side,
            side,
            android.graphics.Bitmap.Config.ARGB_8888,
        )
    val canvas = android.graphics.Canvas(bitmap)
    val paint =
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader =
                android.graphics.RadialGradient(
                    side / 2f,
                    side / 2f,
                    side / 2f,
                    intArrayOf(color.toArgb(), android.graphics.Color.TRANSPARENT),
                    floatArrayOf(0f, 1f),
                    android.graphics.Shader.TileMode.CLAMP,
                )
        }
    canvas.drawCircle(side / 2f, side / 2f, side / 2f, paint)
    return bitmap
}

/**
 * Pre-render a sparse star field across the full canvas — tiny white dots
 * with varied size and alpha, denser toward the top. Drawn once; the
 * bitmap is composited for free every frame afterwards.
 */
private fun buildStarsBitmap(
    widthPx: Int,
    heightPx: Int,
): android.graphics.Bitmap? {
    if (widthPx <= 0 || heightPx <= 0) return null
    val bitmap =
        android.graphics.Bitmap.createBitmap(
            widthPx,
            heightPx,
            android.graphics.Bitmap.Config.ARGB_8888,
        )
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val random = java.util.Random(widthPx * 31L + heightPx)
    val count = (widthPx / 26f).toInt().coerceIn(24, 90)
    repeat(count) {
        val x = random.nextFloat() * widthPx
        // Denser near the top of the screen.
        val y = random.nextFloat() * random.nextFloat() * heightPx * 0.9f
        val radius = 1f + random.nextFloat() * 2.2f
        paint.color = android.graphics.Color.WHITE
        paint.alpha = (40f + random.nextFloat() * 90f).toInt().coerceAtMost(255)
        canvas.drawCircle(x, y, radius, paint)
    }
    return bitmap
}

/**
 * Two green hill silhouettes along the bottom edge — far (deep, hazy) and
 * near (richer green with a warm rim). Deterministic shapes; drawn as one
 * static Canvas pass.
 */
private fun DrawScope.drawHillLayers(
    width: Float,
    height: Float,
) {
    val farTop = height * 0.80f
    val nearTop = height * 0.88f

    // Far hills — deep green.
    drawPath(
        path =
            androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, height)
                lineTo(0f, farTop + height * 0.02f)
                cubicTo(
                    width * 0.18f,
                    farTop - height * 0.05f,
                    width * 0.30f,
                    farTop + height * 0.03f,
                    width * 0.5f,
                    farTop,
                )
                cubicTo(
                    width * 0.68f,
                    farTop - height * 0.04f,
                    width * 0.82f,
                    farTop + height * 0.02f,
                    width,
                    farTop + height * 0.01f,
                )
                lineTo(width, height)
                close()
            },
        color = Color(0xFF2E4A2E),
    )

    // Near hills — richer green with a sunlit rim.
    drawPath(
        path =
            Path().apply {
                moveTo(0f, height)
                lineTo(0f, nearTop + height * 0.03f)
                cubicTo(
                    width * 0.3f,
                    nearTop - height * 0.045f,
                    width * 0.62f,
                    nearTop + height * 0.025f,
                    width,
                    nearTop - height * 0.015f,
                )
                lineTo(width, height)
                close()
            },
        brush =
            Brush.verticalGradient(
                listOf(Color(0xFF4E7A3A), Color(0xFF2E5230)),
                startY = nearTop - height * 0.05f,
                endY = height,
            ),
    )

    // Warm rim light along the far ridge.
    drawLine(
        Color(0xFFFFD9A0).copy(alpha = 0.35f),
        Offset(0f, farTop + height * 0.02f),
        Offset(width, farTop + height * 0.01f),
        strokeWidth = 3f,
    )
}
