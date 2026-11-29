package com.littlebridge.turn.presentation.achievements

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Random

/*
 * Canvas artwork for the Achievements trophy room: a midnight fantasy
 * environment (nebula sky, stars, light rays, corner crystals). Static
 * passes only — motion lives in the composables and honors reduced motion.
 */

/** Midnight indigo → violet stage with atmosphere and crystal formations. */
@Composable
fun AchievementBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAchievementScenery(size.width, size.height)
        }
        Box(modifier = Modifier.fillMaxSize()) { content() }
    }
}

private fun DrawScope.drawAchievementScenery(
    width: Float,
    height: Float,
) {
    drawRect(
        brush =
            Brush.verticalGradient(
                listOf(Color(0xFF0D0722), Color(0xFF1A0F38), Color(0xFF1E1044), Color(0xFF120A28)),
            ),
    )
    drawNebulaCloud(width * 0.20f, height * 0.10f, width * 0.55f, Color(0xFF6A3CB4), 0.32f)
    drawNebulaCloud(width * 0.85f, height * 0.30f, width * 0.45f, Color(0xFFB14BF4), 0.16f)
    drawNebulaCloud(width * 0.12f, height * 0.55f, width * 0.45f, Color(0xFF3EC8F0), 0.08f)
    drawNebulaCloud(width * 0.20f, height * 0.94f, width * 0.45f, Color(0xFF34C98E), 0.08f)
    drawStars(width, height)
    drawLightRays(width, height)
    drawCornerCrystals(width, height)
    drawDustParticles(width, height)
}

private fun DrawScope.drawNebulaCloud(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    alpha: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center = Offset(cx, cy)),
        radius = radius,
        center = Offset(cx, cy),
    )
}

private fun DrawScope.drawStars(
    width: Float,
    height: Float,
) {
    val random = Random(0xAC11E5)
    repeat(80) {
        val x = random.nextFloat() * width
        val y = random.nextFloat() * random.nextFloat() * height
        val r = 0.8f + random.nextFloat() * 1.6f
        drawCircle(Color.White.copy(alpha = 0.2f + random.nextFloat() * 0.6f), r, Offset(x, y))
    }
    listOf(
        Pair(0.12f, 0.06f),
        Pair(0.74f, 0.06f),
        Pair(0.30f, 0.16f),
        Pair(0.86f, 0.34f),
    ).forEach { (x, y) ->
        drawSparkle(Offset(width * x, height * y), width * 0.011f, Color.White.copy(alpha = 0.85f))
    }
}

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

private fun DrawScope.drawLightRays(
    width: Float,
    height: Float,
) {
    listOf(0.28f, 0.52f, 0.74f).forEach { x ->
        drawRect(
            brush =
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.05f), Color.Transparent),
                    startY = 0f,
                    endY = height * 0.5f,
                ),
            topLeft = Offset(width * x - width * 0.02f, 0f),
            size = Size(width * 0.05f, height * 0.5f),
        )
    }
}

private fun DrawScope.drawShard(
    cx: Float,
    baseY: Float,
    height: Float,
    color: Color,
) {
    val halfW = height * 0.26f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(color.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(cx, baseY - height * 0.5f),
            ),
        radius = height * 1.4f,
        center = Offset(cx, baseY - height * 0.5f),
    )
    val shard =
        Path().apply {
            moveTo(cx, baseY - height)
            lineTo(cx + halfW, baseY - height * 0.3f)
            lineTo(cx + halfW * 0.35f, baseY)
            lineTo(cx - halfW * 0.4f, baseY)
            lineTo(cx - halfW, baseY - height * 0.3f)
            close()
        }
    drawPath(
        shard,
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.8f), color, color.copy(alpha = 0.55f)),
            startY = baseY - height,
            endY = baseY,
        ),
    )
    drawPath(shard, Color.White.copy(alpha = 0.3f), style = Stroke(width = height * 0.035f))
}

private fun DrawScope.drawCornerCrystals(
    width: Float,
    height: Float,
) {
    // Bottom-left cluster: purple, pink, gold.
    drawShard(width * 0.05f, height * 0.80f, height * 0.11f, Color(0xFFB14BF4))
    drawShard(width * 0.15f, height * 0.80f, height * 0.07f, Color(0xFF9A6BE0))
    drawShard(width * 0.025f, height * 0.84f, height * 0.05f, Color(0xFFFF6AC8))
    drawShard(width * 0.22f, height * 0.83f, height * 0.04f, Color(0xFFFFC24B))
    // Bottom-right cluster: cyan + purple + gold.
    drawShard(width * 0.95f, height * 0.66f, height * 0.09f, Color(0xFF7BE8FF))
    drawShard(width * 0.86f, height * 0.82f, height * 0.06f, Color(0xFF9A6BE0))
    drawShard(width * 0.975f, height * 0.80f, height * 0.045f, Color(0xFF7BE8FF))
    drawShard(width * 0.80f, height * 0.86f, width * 0.035f, Color(0xFFFFC24B))
}

private fun DrawScope.drawDustParticles(
    width: Float,
    height: Float,
) {
    val random = Random(0xD057)
    repeat(26) {
        val x = random.nextFloat() * width
        val y = random.nextFloat() * height
        val color =
            when (random.nextInt(4)) {
                0 -> Color(0xFFFF6AC8)
                1 -> Color(0xFF7BE8FF)
                2 -> Color(0xFFFFC24B)
                else -> Color(0xFFC89AF5)
            }
        drawCircle(color.copy(alpha = 0.2f + random.nextFloat() * 0.3f), width * 0.0035f, Offset(x, y))
    }
}

// ── UI element artwork ──────────────────────────────────────────────────

/** Premium circular back button: translucent base, purple gradient, rim, glow. */
internal fun DrawScope.drawCircularButton(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF8A5CF6).copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = r * 1.4f,
        center = Offset(cx, cy),
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF4A2DB8), Color(0xFF2A1854)),
                center = Offset(cx - r * 0.3f, cy - r * 0.3f),
            ),
        radius = r * 0.92f,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = Color(0xFFC9B8FF),
        radius = r * 0.92f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.08f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.25f),
        radius = r * 0.75f,
        center = Offset(cx - r * 0.15f, cy - r * 0.15f),
        style = Stroke(width = r * 0.06f),
    )
}

/** Small diamond ornament for the title divider. */
internal fun DrawScope.drawDiamondOrnament(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFFFFE08A).copy(alpha = 0.4f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = r * 1.6f,
        center = Offset(cx, cy),
    )
    val diamond =
        Path().apply {
            moveTo(cx, cy - r * 0.7f)
            lineTo(cx + r * 0.7f, cy)
            lineTo(cx, cy + r * 0.7f)
            lineTo(cx - r * 0.7f, cy)
            close()
        }
    drawPath(diamond, Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFC77E12))))
    drawPath(diamond, Color(0xFF6C4BF4), style = Stroke(width = r * 0.12f))
    drawCircle(Color.White, r * 0.08f, Offset(cx - r * 0.2f, cy - r * 0.2f))
}

/** Soft glow behind the progress hero card. */
internal fun DrawScope.drawHeroGlow(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF8A5CF6).copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = size.width * 0.6f,
        center = Offset(cx, cy),
    )
}

/** Gold trophy emblem: shield, gold rim, trophy, laurel, highlight. */
internal fun DrawScope.drawTrophyEmblem(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val m = size.minDimension
    // Outer glow.
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFFFFC24B).copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = m * 0.52f,
        center = Offset(cx, cy),
    )
    // Shield body.
    val shield =
        Path().apply {
            moveTo(cx, cy - m * 0.44f)
            cubicTo(cx + m * 0.30f, cy - m * 0.36f, cx + m * 0.34f, cy - m * 0.1f, cx + m * 0.26f, cy + m * 0.12f)
            quadraticTo(cx + m * 0.18f, cy + m * 0.26f, cx, cy + m * 0.30f)
            quadraticTo(cx - m * 0.18f, cy + m * 0.16f, cx - m * 0.26f, cy - m * 0.02f)
            lineTo(cx - m * 0.30f, cy - m * 0.42f)
            close()
        }
    drawPath(shield, Brush.verticalGradient(listOf(Color(0xFF8A5CF6), Color(0xFF4A2DB8)), startY = cy - m * 0.3f, endY = cy + m * 0.2f))
    drawPath(shield, Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFC77E12))), style = Stroke(width = m * 0.045f))
    // Gold trophy cup.
    val t = m * 0.14f
    val gold = Brush.verticalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFFFC24B), Color(0xFFC77E12)), startY = cy - t, endY = cy + t)
    val cup =
        Path().apply {
            moveTo(cx - t * 0.72f, cy - t * 0.9f)
            lineTo(cx + t * 0.9f, cy - t * 0.9f)
            lineTo(cx + t * 0.86f, cy + t * 0.05f)
            quadraticTo(cx + t * 0.72f, cy + t * 0.85f, cx, cy + t * 1.05f)
            quadraticTo(cx - t * 0.86f, cy + t * 0.9f, cx - t, cy - t * 0.85f)
            close()
        }
    drawPath(cup, gold)
    drawRoundRect(
        brush = gold,
        topLeft = Offset(cx - t * 0.09f, cy + t * 1.05f),
        size = Size(t * 0.36f, t * 0.5f),
        cornerRadius = CornerRadius(t * 0.08f),
    )
    drawRoundRect(
        brush = gold,
        topLeft = Offset(cx - t * 0.66f, cy + t * 1.1f),
        size = Size(t * 2f, t * 0.26f),
        cornerRadius = CornerRadius(t * 0.14f),
    )
    drawCircle(Color.White.copy(alpha = 0.85f), t * 0.09f, Offset(cx - t * 0.42f, cy - t * 0.55f))
    // Crystal highlight on shield.
    drawCircle(Color.White.copy(alpha = 0.9f), m * 0.018f, Offset(cx - m * 0.17f, cy - m * 0.22f))
}

/** Sparkle at the progress bar endpoint. */
internal fun DrawScope.drawProgressSparkle(
    size: Size,
    fraction: Float,
) {
    val x = size.width * fraction
    val cy = size.height / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.8f), Color.Transparent),
                center = Offset(x, cy),
            ),
        radius = size.height * 0.8f,
        center = Offset(x, cy),
    )
}

/** Outer glow for an unlocked card. */
internal fun DrawScope.drawCardGlow(
    size: Size,
    accent: Color,
    alpha: Float,
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(accent.copy(alpha = alpha), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = size.width * 0.55f,
        center = Offset(cx, cy),
    )
}

/** Thin gradient border — energy frame, not a plain stroke. */
internal fun DrawScope.drawCardBorder(
    size: Size,
    isUnlocked: Boolean,
    accent: Color,
) {
    val w = size.width
    val corner = w * 0.06f
    val borderColors =
        if (isUnlocked) {
            listOf(accent.copy(alpha = 0.6f), Color(0xFFFFE08A).copy(alpha = 0.4f), accent.copy(alpha = 0.6f))
        } else {
            listOf(Color(0xFF4A3A78).copy(alpha = 0.5f), Color(0xFF6E5FA8).copy(alpha = 0.3f), Color(0xFF4A3A78).copy(alpha = 0.5f))
        }
    drawRoundRect(
        brush = Brush.horizontalGradient(borderColors),
        topLeft = Offset(0f, 0f),
        size = size,
        cornerRadius = CornerRadius(corner),
        style = Stroke(width = w * 0.008f),
    )
    // Top highlight.
    drawLine(
        color = Color.White.copy(alpha = if (isUnlocked) 0.15f else 0.06f),
        start = Offset(corner, w * 0.008f),
        end = Offset(w - corner, w * 0.008f),
        strokeWidth = w * 0.004f,
    )
}

/** 3D collectible badge: outer glow, gold rim, inner gradient, highlight. */
internal fun DrawScope.drawBadge(
    size: Size,
    accent: Color,
    isUnlocked: Boolean,
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    // Outer glow.
    if (isUnlocked) {
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                ),
            radius = r * 1.3f,
            center = Offset(cx, cy),
        )
    }
    // Inner gradient body.
    drawCircle(
        brush =
            Brush.radialGradient(
                if (isUnlocked) {
                    listOf(Color(0xFF4A3390), Color(0xFF241647))
                } else {
                    listOf(Color(0xFF2A1F50), Color(0xFF150D2C))
                },
                center = Offset(cx - r * 0.3f, cy - r * 0.3f),
            ),
        radius = r * 0.88f,
        center = Offset(cx, cy),
    )
    // Metallic rim.
    drawCircle(
        brush =
            if (isUnlocked) {
                Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFC77E12)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFF6E5FA8), Color(0xFF3A2A64)))
            },
        radius = r * 0.88f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.12f),
    )
    // Upper-left specular highlight.
    drawCircle(
        color = Color.White.copy(alpha = if (isUnlocked) 0.3f else 0.12f),
        radius = r * 0.65f,
        center = Offset(cx - r * 0.18f, cy - r * 0.18f),
        style = Stroke(width = r * 0.05f),
    )
}

/** Glowing emerald check ring. */
internal fun DrawScope.drawCheckRing(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF3BC98B).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = r * 1.2f,
        center = Offset(cx, cy),
    )
    drawCircle(
        brush = Brush.verticalGradient(listOf(Color(0xFF5FF0A8), Color(0xFF23B888))),
        radius = r * 0.85f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.14f),
    )
}

/** Muted lock ring for locked achievements. */
internal fun DrawScope.drawLockRing(size: Size) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF8A5CF6).copy(alpha = 0.15f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = r * 1.1f,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = Color(0xFF6E5FA8),
        radius = r * 0.85f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.12f),
    )
}
