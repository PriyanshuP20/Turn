package com.littlebridge.turn.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.domain.model.Direction
import kotlin.math.cos
import kotlin.math.sin

/**
 * Miniature Canvas-based icons that replicate the EXACT visual rendering of
 * each board element from [PuzzleBoard.kt], scaled down to a small icon size.
 *
 * These are the visual source of truth — the same drawing logic, colors,
 * shapes, and layering as the board, just in a smaller Canvas.
 *
 * Used by [ElementInfoDialog] and [NewElementDialog] to show element icons
 * that match what the player sees on the board.
 */

@Composable
fun ElementIcon(
    element: ElementInfo,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cell = this.size.width
        drawElementIcon(element, cell)
    }
}

private fun DrawScope.drawElementIcon(
    element: ElementInfo,
    cell: Float,
) {
    when (element) {
        ElementInfo.HOLE -> drawHoleIcon(cell)
        ElementInfo.ICE -> drawIceIcon(cell)
        ElementInfo.SWITCH -> drawSwitchIcon(cell)
        ElementInfo.DOOR -> drawDoorIcon(cell)
        ElementInfo.COIN -> drawCoinIcon(cell)
        ElementInfo.PORTAL -> drawPortalIcon(cell)
        ElementInfo.MAGNET -> drawMagnetIcon(cell)
        ElementInfo.WIND -> drawWindIcon(cell)
    }
}

// --- HOLE: deep black/purple void with inner glow ---
private fun DrawScope.drawHoleIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val r = cell * 0.40f
    drawCircle(Color(0xFF4A1080).copy(alpha = 0.3f), r * 1.15f, Offset(cx, cy))
    drawCircle(Color(0xFF0A0410), r, Offset(cx, cy))
    drawCircle(Color(0xFF2A0850).copy(alpha = 0.5f), r * 0.6f, Offset(cx, cy))
    drawCircle(Color(0xFF000000), r * 0.35f, Offset(cx, cy))
}

// --- ICE: 3D glossy ice crystal with depth, facets, light refraction ---
private fun DrawScope.drawIceIcon(cell: Float) {
    val x = 0f
    val y = 0f
    val cx = cell / 2
    val cy = cell / 2
    val inset = cell * 0.04f
    val sz = Size(cell - inset * 2, cell - inset * 2)
    val corner = CornerRadius(cell * 0.08f)
    drawRoundRect(Color(0xFF2060A0).copy(alpha = 0.5f), Offset(x + inset, y + inset), sz, corner)
    drawRoundRect(
        Color(0xFF60A0E0).copy(alpha = 0.4f),
        Offset(x + inset + cell * 0.03f, y + inset + cell * 0.03f),
        Size(cell - inset * 2 - cell * 0.06f, cell - inset * 2 - cell * 0.06f),
        CornerRadius(cell * 0.06f),
    )
    drawRoundRect(
        Color(0xFFC0F0FF).copy(alpha = 0.35f),
        Offset(x + inset + cell * 0.06f, y + inset + cell * 0.06f),
        Size(cell - inset * 2 - cell * 0.12f, cell - inset * 2 - cell * 0.12f),
        CornerRadius(cell * 0.04f),
    )
    drawLine(
        Color.White.copy(alpha = 0.35f),
        Offset(x + cell * 0.15f, y + cell * 0.85f),
        Offset(x + cell * 0.85f, y + cell * 0.15f),
        cell * 0.02f,
    )
    drawLine(
        Color.White.copy(alpha = 0.25f),
        Offset(x + cell * 0.20f, y + cell * 0.20f),
        Offset(x + cell * 0.80f, y + cell * 0.80f),
        cell * 0.015f,
    )
    drawLine(
        Color.White.copy(alpha = 0.6f),
        Offset(x + cell * 0.12f, y + cell * 0.12f),
        Offset(x + cell * 0.88f, y + cell * 0.12f),
        cell * 0.025f,
    )
    drawLine(
        Color.White.copy(alpha = 0.6f),
        Offset(x + cell * 0.12f, y + cell * 0.12f),
        Offset(x + cell * 0.12f, y + cell * 0.88f),
        cell * 0.025f,
    )
    drawOval(
        Color.White.copy(alpha = 0.4f),
        Offset(x + cell * 0.15f, y + cell * 0.10f),
        Size(cell * 0.35f, cell * 0.15f),
    )
    drawLine(
        Color.White.copy(alpha = 0.8f),
        Offset(cx + cell * 0.15f, cy - cell * 0.05f),
        Offset(cx + cell * 0.25f, cy - cell * 0.05f),
        cell * 0.015f,
    )
    drawLine(
        Color.White.copy(alpha = 0.8f),
        Offset(cx + cell * 0.20f, cy - cell * 0.10f),
        Offset(cx + cell * 0.20f, cy),
        cell * 0.015f,
    )
}

// --- SWITCH: premium raised metallic button with LED glow, beveled chrome ring ---
private fun DrawScope.drawSwitchIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val r = cell * 0.40f
    drawCircle(Color.Black.copy(alpha = 0.3f), r, Offset(cx + cell * 0.02f, cy + cell * 0.03f))
    drawCircle(Color(0xFF404048), r, Offset(cx, cy))
    drawCircle(Color(0xFF9090A0), r * 0.93f, Offset(cx, cy))
    drawCircle(Color(0xFFD0D0E0), r * 0.88f, Offset(cx, cy))
    drawCircle(Color(0xFF202028), r * 0.78f, Offset(cx, cy))
    drawCircle(Color(0xFFB07010), r * 0.70f, Offset(cx, cy))
    drawCircle(Color(0xFFE8A030), r * 0.62f, Offset(cx, cy))
    drawCircle(Color(0xFFFFD060), r * 0.48f, Offset(cx, cy))
    drawOval(
        Color.White.copy(alpha = 0.4f),
        Offset(cx - r * 0.35f, cy - r * 0.45f),
        Size(r * 0.7f, r * 0.25f),
    )
    drawCircle(Color(0xFFFFE080).copy(alpha = 0.5f), r * 0.20f, Offset(cx, cy))
    drawCircle(Color(0xFFFFF0A0), r * 0.12f, Offset(cx, cy))
    drawCircle(Color.White, r * 0.06f, Offset(cx, cy))
}

// --- DOOR: ornate magical gate with golden arch, runic frame, glowing center ---
private fun DrawScope.drawDoorIcon(cell: Float) {
    val x = 0f
    val y = 0f
    val cx = cell / 2
    val cy = cell / 2
    val inset = cell * 0.03f
    val w = cell - inset * 2
    val h = cell - inset * 2
    drawRoundRect(
        Color.Black.copy(alpha = 0.3f),
        Offset(x + inset + cell * 0.02f, y + inset + cell * 0.03f),
        Size(w, h),
        CornerRadius(cell * 0.08f),
    )
    drawRoundRect(
        Color(0xFF8B6914),
        Offset(x + inset, y + inset),
        Size(w, h),
        CornerRadius(cell * 0.08f),
    )
    drawRoundRect(
        Color(0xFFD4A830),
        Offset(x + inset + cell * 0.02f, y + inset + cell * 0.02f),
        Size(w - cell * 0.04f, h - cell * 0.04f),
        CornerRadius(cell * 0.06f),
    )
    drawRoundRect(
        Color(0xFFFFD060),
        Offset(x + inset + cell * 0.04f, y + inset + cell * 0.04f),
        Size(w - cell * 0.08f, h - cell * 0.08f),
        CornerRadius(cell * 0.05f),
    )
    drawRoundRect(
        Color(0xFF2A0A40),
        Offset(x + inset + cell * 0.07f, y + inset + cell * 0.07f),
        Size(w - cell * 0.14f, h - cell * 0.14f),
        CornerRadius(cell * 0.03f),
    )
    drawRoundRect(
        Color(0xFF502080).copy(alpha = 0.5f),
        Offset(x + inset + cell * 0.09f, y + inset + cell * 0.09f),
        Size(w - cell * 0.18f, h - cell * 0.18f),
        CornerRadius(cell * 0.02f),
    )
    for (rx in listOf(x + cell * 0.12f, x + cell * 0.88f)) {
        for (ry in listOf(y + cell * 0.12f, y + cell * 0.88f)) {
            drawCircle(Color(0xFFFFD060), cell * 0.025f, Offset(rx, ry))
            drawCircle(Color(0xFFFFE8A0), cell * 0.012f, Offset(rx, ry))
        }
    }
    drawCircle(Color(0xFF6020A0), cell * 0.11f, Offset(cx, cy))
    drawCircle(Color(0xFFA050D0), cell * 0.08f, Offset(cx, cy))
    drawCircle(Color(0xFFD080FF), cell * 0.05f, Offset(cx, cy))
    drawCircle(Color.White, cell * 0.02f, Offset(cx - cell * 0.02f, cy - cell * 0.02f))
    drawLine(
        Color.White.copy(alpha = 0.4f),
        Offset(x + cell * 0.15f, y + cell * 0.08f),
        Offset(x + cell * 0.85f, y + cell * 0.08f),
        cell * 0.02f,
    )
}

// --- COIN: thick polished gold coin with raised star emblem, specular highlights ---
private fun DrawScope.drawCoinIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val baseR = cell * 0.28f
    // Static face-on view (no spin animation in icon)
    val spinW = 0.85f
    val coinW = baseR * spinW
    val coinH = baseR
    drawCircle(
        Color(0xFFFFD700).copy(alpha = 0.15f + 0.20f),
        baseR * 1.6f,
        Offset(cx, cy),
    )
    drawOval(
        Color(0xFFC08020),
        Offset(cx - coinW, cy - coinH),
        Size(coinW * 2, coinH * 2),
    )
    drawOval(
        Color(0xFFFFD040),
        Offset(cx - coinW * 0.85f, cy - coinH * 0.85f),
        Size(coinW * 1.7f, coinH * 1.7f),
    )
    // Star emblem
    val starColor = Color(0xFFB06010)
    val starR = coinH * 0.55f
    for (i in 0..4) {
        val outerAngle = Math.toRadians((i * 72.0 - 90)).toFloat()
        val innerAngle = Math.toRadians((i * 72.0 - 90 + 36)).toFloat()
        val ox = cx + starR * cos(outerAngle) * spinW
        val oy = cy + starR * sin(outerAngle)
        val ix = cx + starR * 0.4f * cos(innerAngle) * spinW
        val iy = cy + starR * 0.4f * sin(innerAngle)
        if (i == 0) {
            drawLine(starColor, Offset(ox, oy), Offset(ix, iy), cell * 0.02f)
        }
        val nextOuterAngle = Math.toRadians(((i + 1) * 72.0 - 90)).toFloat()
        val nox = cx + starR * cos(nextOuterAngle) * spinW
        val noy = cy + starR * sin(nextOuterAngle)
        drawLine(starColor, Offset(ix, iy), Offset(nox, noy), cell * 0.02f)
    }
    drawCircle(
        Color.White.copy(alpha = 0.6f),
        coinW * 0.2f,
        Offset(cx - coinW * 0.3f, cy - coinH * 0.3f),
    )
}

// --- PORTAL: glowing electric-blue oval portal with bright rim and energy particles ---
private fun DrawScope.drawPortalIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val r = cell * 0.36f
    drawCircle(Color(0xFF00B0FF).copy(alpha = 0.2f), r * 1.3f, Offset(cx, cy))
    drawCircle(Color(0xFF00D0FF), r, Offset(cx, cy), style = Stroke(cell * 0.06f))
    drawCircle(Color(0xFF001030), r * 0.85f, Offset(cx, cy))
    drawCircle(Color(0xFF0080D0).copy(alpha = 0.5f), r * 0.65f, Offset(cx, cy))
    drawCircle(Color(0xFF00B0FF).copy(alpha = 0.4f), r * 0.45f, Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.7f), r * 0.15f, Offset(cx, cy))
    // Static energy particles at fixed positions
    for (i in 0..3) {
        val pa = i * (Math.PI.toFloat() / 2f)
        val px = cx + r * 0.9f * cos(pa)
        val py = cy + r * 0.9f * sin(pa)
        drawCircle(Color(0xFF80E0FF).copy(alpha = 0.6f), cell * 0.03f, Offset(px, py))
    }
}

// --- MAGNET: premium glossy horseshoe — red left, blue right, chrome tips ---
private fun DrawScope.drawMagnetIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val r = cell * 0.34f
    drawCircle(Color(0xFF3060FF).copy(alpha = 0.10f), r * 1.4f, Offset(cx, cy))
    drawCircle(Color(0xFF4080FF).copy(alpha = 0.08f), r * 1.1f, Offset(cx, cy))
    drawCircle(Color.Black.copy(alpha = 0.25f), r * 0.5f, Offset(cx + cell * 0.02f, cy + r * 0.4f))
    // Left arm — deep red shadow
    drawRoundRect(
        Color(0xFF801010),
        Offset(cx - r * 0.52f, cy - r * 0.65f),
        Size(r * 0.30f, r * 1.05f),
        CornerRadius(cell * 0.03f),
    )
    drawRoundRect(
        Color(0xFFE02020),
        Offset(cx - r * 0.50f, cy - r * 0.65f),
        Size(r * 0.26f, r * 1.0f),
        CornerRadius(cell * 0.025f),
    )
    drawRoundRect(
        Color(0xFFFF6060),
        Offset(cx - r * 0.48f, cy - r * 0.60f),
        Size(r * 0.08f, r * 0.9f),
        CornerRadius(cell * 0.02f),
    )
    // Right arm — deep blue shadow
    drawRoundRect(
        Color(0xFF101080),
        Offset(cx + r * 0.22f, cy - r * 0.65f),
        Size(r * 0.30f, r * 1.05f),
        CornerRadius(cell * 0.03f),
    )
    drawRoundRect(
        Color(0xFF2040E0),
        Offset(cx + r * 0.24f, cy - r * 0.65f),
        Size(r * 0.26f, r * 1.0f),
        CornerRadius(cell * 0.025f),
    )
    drawRoundRect(
        Color(0xFF6080FF),
        Offset(cx + r * 0.26f, cy - r * 0.60f),
        Size(r * 0.08f, r * 0.9f),
        CornerRadius(cell * 0.02f),
    )
    // Bottom connector
    drawCircle(Color(0xFF501030), r * 0.38f, Offset(cx, cy + r * 0.32f))
    drawRect(
        Color(0xFF501030),
        Offset(cx - r * 0.38f, cy + r * 0.05f),
        Size(r * 0.76f, r * 0.35f),
    )
    drawRect(
        Color(0xFFC01020),
        Offset(cx - r * 0.38f, cy + r * 0.05f),
        Size(r * 0.38f, r * 0.35f),
    )
    drawRect(
        Color(0xFF1030C0),
        Offset(cx, cy + r * 0.05f),
        Size(r * 0.38f, r * 0.35f),
    )
    // Silver pole tips
    drawRoundRect(
        Color(0xFF888890),
        Offset(cx - r * 0.52f, cy - r * 0.65f),
        Size(r * 0.30f, r * 0.20f),
        CornerRadius(cell * 0.02f),
    )
    drawRoundRect(
        Color(0xFFE0E0E8),
        Offset(cx - r * 0.50f, cy - r * 0.63f),
        Size(r * 0.26f, r * 0.14f),
        CornerRadius(cell * 0.015f),
    )
    drawRoundRect(
        Color(0xFF888890),
        Offset(cx + r * 0.22f, cy - r * 0.65f),
        Size(r * 0.30f, r * 0.20f),
        CornerRadius(cell * 0.02f),
    )
    drawRoundRect(
        Color(0xFFE0E0E8),
        Offset(cx + r * 0.24f, cy - r * 0.63f),
        Size(r * 0.26f, r * 0.14f),
        CornerRadius(cell * 0.015f),
    )
    // Chrome specular highlights
    drawLine(
        Color.White.copy(alpha = 0.7f),
        Offset(cx - r * 0.44f, cy - r * 0.58f),
        Offset(cx - r * 0.30f, cy - r * 0.58f),
        cell * 0.015f,
    )
    drawLine(
        Color.White.copy(alpha = 0.7f),
        Offset(cx + r * 0.30f, cy - r * 0.58f),
        Offset(cx + r * 0.44f, cy - r * 0.58f),
        cell * 0.015f,
    )
}

// --- WIND: shows all 4 directional arrows (green up, cyan down, violet left, golden right) ---
private fun DrawScope.drawWindIcon(cell: Float) {
    val cx = cell / 2
    val cy = cell / 2
    val r = cell * 0.42f
    // Draw all 4 wind directions as a composite icon
    val directions =
        listOf(
            Triple(Direction.UP, Color(0xFF00E060), Color(0xFF008030)),
            Triple(Direction.DOWN, Color(0xFF00D0FF), Color(0xFF0060A0)),
            Triple(Direction.LEFT, Color(0xFFB060FF), Color(0xFF6020A0)),
            Triple(Direction.RIGHT, Color(0xFFFFC020), Color(0xFFA07010)),
        )
    // Dark base disc
    drawCircle(Color(0xFF0A0A1A).copy(alpha = 0.4f), r * 0.85f, Offset(cx, cy))
    // Draw 4 small arrows pointing outward from center
    val arrowR = r * 0.55f
    val arrowSw = cell * 0.06f
    for ((dir, arrowColor, darkColor) in directions) {
        val (dx, dy) =
            when (dir) {
                Direction.UP -> 0f to -1f
                Direction.DOWN -> 0f to 1f
                Direction.LEFT -> -1f to 0f
                Direction.RIGHT -> 1f to 0f
            }
        val tailX = cx + dx * arrowR * 0.2f
        val tailY = cy + dy * arrowR * 0.2f
        val tipX = cx + dx * arrowR * 0.7f
        val tipY = cy + dy * arrowR * 0.7f
        // Dark outline
        drawLine(darkColor, Offset(tailX, tailY), Offset(tipX, tipY), arrowSw + cell * 0.01f)
        // Bright arrow
        drawLine(arrowColor, Offset(tailX, tailY), Offset(tipX, tipY), arrowSw)
        // Arrowhead
        val headLen = arrowR * 0.2f
        val headAngle = 2.4f
        val aRad = Math.atan2(dy.toDouble(), dx.toDouble()).toFloat()
        drawLine(
            darkColor,
            Offset(tipX, tipY),
            Offset(
                tipX - headLen * cos(aRad + headAngle),
                tipY - headLen * sin(aRad + headAngle),
            ),
            arrowSw + cell * 0.01f,
        )
        drawLine(
            darkColor,
            Offset(tipX, tipY),
            Offset(
                tipX - headLen * cos(aRad - headAngle),
                tipY - headLen * sin(aRad - headAngle),
            ),
            arrowSw + cell * 0.01f,
        )
        drawLine(
            arrowColor,
            Offset(tipX, tipY),
            Offset(
                tipX - headLen * cos(aRad + headAngle),
                tipY - headLen * sin(aRad + headAngle),
            ),
            arrowSw,
        )
        drawLine(
            arrowColor,
            Offset(tipX, tipY),
            Offset(
                tipX - headLen * cos(aRad - headAngle),
                tipY - headLen * sin(aRad - headAngle),
            ),
            arrowSw,
        )
    }
}
