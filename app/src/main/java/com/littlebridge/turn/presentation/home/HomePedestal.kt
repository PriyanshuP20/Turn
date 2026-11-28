package com.littlebridge.turn.presentation.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.PlayGlow
import com.littlebridge.turn.ui.theme.PlayTop

/**
 * The stone stage the hero board rests on: a warm halo, a glowing ring and
 * four gold corner diamonds.
 *
 * Everything is rasterized once into a bitmap keyed by [size] and
 * [reducedMotion]. Composition only draws that bitmap, so no brush, shader or
 * path is allocated on a frame — the board loop can run at its own cadence
 * without adding per-frame work to the home screen.
 */
@Composable
internal fun HomePedestal(
    size: Dp,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val pedestal =
        remember(size, reducedMotion, density) {
            val px = with(density) { size.toPx() }.toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            paintPedestal(Canvas(bitmap), px, reducedMotion)
            bitmap.asImageBitmap()
        }
    Image(
        bitmap = pedestal,
        contentDescription = null,
        modifier = modifier,
    )
}

private fun paintPedestal(
    canvas: Canvas,
    px: Int,
    reducedMotion: Boolean,
) {
    val w = px.toFloat()
    val cx = w * 0.5f
    val glowPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader =
                RadialGradient(
                    cx,
                    w * 0.68f,
                    w * 0.50f,
                    PlayGlow.copy(alpha = if (reducedMotion) 0.20f else 0.30f).toArgb(),
                    PlayGlow.copy(alpha = 0f).toArgb(),
                    Shader.TileMode.CLAMP,
                )
        }
    canvas.drawCircle(cx, w * 0.68f, w * 0.50f, glowPaint)

    val ringPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.014f
            shader =
                LinearGradient(
                    w * 0.06f,
                    w * 0.68f,
                    w * 0.94f,
                    w * 0.68f,
                    intArrayOf(PlayTop.toArgb(), Gold.toArgb(), PlayGlow.toArgb()),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP,
                )
        }
    canvas.drawOval(RectF(w * 0.07f, w * 0.53f, w * 0.93f, w * 0.93f), ringPaint)

    val slabPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader =
                LinearGradient(
                    0f,
                    w * 0.70f,
                    0f,
                    w * 0.96f,
                    intArrayOf(Mist.copy(alpha = 0.38f).toArgb(), PlayGlow.copy(alpha = 0.22f).toArgb()),
                    null,
                    Shader.TileMode.CLAMP,
                )
        }
    val slab = RectF(w * 0.10f, w * 0.73f, w * 0.90f, w * 0.95f)
    canvas.drawRoundRect(slab, w * 0.05f, w * 0.05f, slabPaint)

    val rimPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.006f
            color = Gold.copy(alpha = 0.55f).toArgb()
        }
    canvas.drawRoundRect(slab, w * 0.05f, w * 0.05f, rimPaint)

    listOf(
        w * 0.13f to w * 0.77f,
        w * 0.87f to w * 0.77f,
        w * 0.13f to w * 0.91f,
        w * 0.87f to w * 0.91f,
    ).forEach { (x, y) -> drawDiamond(canvas, x, y, w * 0.028f) }
}

/** One static gold diamond; [radius] is its half-diagonal. */
private fun drawDiamond(
    canvas: Canvas,
    x: Float,
    y: Float,
    radius: Float,
) {
    val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Gold.toArgb()
        }
    val path =
        android.graphics.Path().apply {
            moveTo(x, y - radius)
            lineTo(x + radius, y)
            lineTo(x, y + radius)
            lineTo(x - radius, y)
            close()
        }
    canvas.drawPath(path, paint)
}
