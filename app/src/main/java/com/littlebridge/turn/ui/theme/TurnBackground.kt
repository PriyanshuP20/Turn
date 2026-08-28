package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Deep midnight-indigo backdrop with two almost imperceptible ambient glows
 * drifting over 15-20s (doc §42 "Background"). Every screen composes this.
 * Unlockable world themes recolor the gradient (doc: "Board Collectibles").
 *
 * Perf (task 1.2): the glows are pre-rendered once into small bitmaps and
 * translated per frame. Previously a Paint and two RadialGradient shaders
 * were allocated on EVERY frame of EVERY screen; now steady-state drawing
 * allocates nothing — only two cached-RectF bitmap blits.
 *
 * Perf (task 1.5): the drift is driven by a manual frame loop that request-
 * suspends entirely while the app is not RESUMED — zero animation work or
 * redraws when backgrounded (the old rememberInfiniteTransition kept ticking
 * at 60/120Hz forever).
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

    // Lifecycle-aware drift (perf task 1.5): when the app leaves RESUMED the
    // driver loop suspends, so the background stops requesting frames.
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = event == Lifecycle.Event.ON_RESUME
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val driftA = rememberDrift(
        start = -0.1f,
        end = 0.12f,
        oneWayMs = 18_000L,
        reducedMotionValue = 0f,
        reducedMotion = reducedMotion,
        resumed = resumed,
    )
    val driftB = rememberDrift(
        start = 0.9f,
        end = 1.08f,
        oneWayMs = 24_000L,
        reducedMotionValue = 1f,
        reducedMotion = reducedMotion,
        resumed = resumed,
    )

    // One-time cached draw resources — rebuilt only on theme or size change.
    val backgroundBrush = remember(topColor) {
        Brush.verticalGradient(colors = listOf(topColor, Night))
    }
    val glowPaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            isFilterBitmap = true
        }
    }
    val dstA = remember { android.graphics.RectF() }
    val dstB = remember { android.graphics.RectF() }
    var canvasWidth by remember { mutableIntStateOf(0) }
    // Glows rendered at 1/4 resolution — a soft blur upscales losslessly,
    // and quarter-res bitmaps cost ~16x less memory than full-res.
    val glowABitmap = remember(canvasWidth, glowA) { buildGlowBitmap(canvasWidth, glowA) }
    val glowBBitmap = remember(canvasWidth, glowB) { buildGlowBitmap(canvasWidth, glowB) }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasWidth = it.width },
        ) {
            drawRect(brush = backgroundBrush)

            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                val w = size.width
                val h = size.height
                // Soft glow, upper area.
                glowABitmap?.let { bmp ->
                    val r = w * 0.75f
                    val cx = w * (0.28f + driftA)
                    val cy = h * 0.18f
                    dstA.set(cx - r, cy - r, cx + r, cy + r)
                    native.drawBitmap(bmp, null, dstA, glowPaint)
                }
                // Soft glow, lower area.
                glowBBitmap?.let { bmp ->
                    val r = w * 0.65f
                    val cx = w * (0.78f + (driftB - 1f))
                    val cy = h * 0.86f
                    dstB.set(cx - r, cy - r, cx + r, cy + r)
                    native.drawBitmap(bmp, null, dstB, glowPaint)
                }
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
private fun buildGlowBitmap(widthPx: Int, color: Color): android.graphics.Bitmap? {
    if (widthPx <= 0) return null
    val radius = widthPx * 0.75f
    val side = (radius / 4f).toInt().coerceIn(2, 512)
    val bitmap = android.graphics.Bitmap.createBitmap(
        side, side, android.graphics.Bitmap.Config.ARGB_8888,
    )
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.RadialGradient(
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
