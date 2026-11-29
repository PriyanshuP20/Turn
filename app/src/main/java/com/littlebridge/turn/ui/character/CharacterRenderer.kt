package com.littlebridge.turn.ui.character

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.littlebridge.turn.ui.theme.Snow
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * Character physics & animation spec (task: "12 new characters, each
 * meaningful with proper animation and physics").
 *
 * Everything here is cosmetics-only: the engine sees an identical ball.
 * The renderer consumes shared motion signals — impact squash, the ambient
 * phase clock, movement direction — and expresses them per personality:
 *
 *   squashGain  impact squash multiplier (springy > heavy)
 *   wobbleAmp   idle jelly deformation (slime wobbles, metal doesn't)
 *   bobAmp      idle float amplitude (ghosts hover, grounders don't)
 *   blinkHz     blink frequency on the ambient phase clock
 *   trail       particles emitted behind the body while moving
 *   accessory   leaf, wings, antennae, crown, orbiting moon…
 *   face        dot eyes, pixel squares, sleepy lids
 *   shape       round, teardrop, bubble, square bodies
 */

enum class FaceStyle { DOT_EYES, PIXEL_EYES, SLEEPY_EYES }

enum class Trail { NONE, EMBERS, SPARKLE, SMOKE, GLITTER, BUBBLES }

enum class Accessory { NONE, LEAF, WINGS, ANTENNAE, MOON, CROWN }

enum class BodyShape { ROUND, TEARDROP, BUBBLE, SQUARE }

data class CharacterPersona(
    val identityColor: Color,
    val squashGain: Float,
    val wobbleAmp: Float,
    val bobAmp: Float,
    val blinkHz: Float,
    val trail: Trail,
    val accessory: Accessory,
    val face: FaceStyle,
    val shape: BodyShape,
    val translucent: Boolean = false,
)

private val EmberGlow = Color(0xFFFF7A45)
private val IcePale = Color(0xFFBFE8FF)
private val SlimeGreen = Color(0xFF7BE86B)
private val StarGold = Color(0xFFFFE08A)
private val SmokeGray = Color(0xFF565B80)
private val RetroGreen = Color(0xFF7CFF9B)
private val BeeYellow = Color(0xFFFFD34D)
private val BubbleAqua = Color(0xFF9FE8FF)
private val CosmosIndigo = Color(0xFF8B7BFF)
private val InkEye = Color(0xFF141830)
private val StemGreen = Color(0xFF5FA84D)
private val LeafGreen = Color(0xFF7BD95F)

/**
 * The persona table — one entry per character, all distinct. Colors are
 * identity colors for portraits; gameplay keeps the ball's own color so
 * target matching stays readable.
 */
fun characterPersona(id: CharacterId): CharacterPersona =
    when (id) {
        CharacterId.MILO -> {
            CharacterPersona(
                identityColor = Color(0xFFFF647C),
                squashGain = 1.2f,
                wobbleAmp = 0.08f,
                bobAmp = 0f,
                blinkHz = 0.22f,
                trail = Trail.NONE,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.WISP -> {
            CharacterPersona(
                identityColor = Color(0xFFC9BFFF),
                squashGain = 1.05f,
                wobbleAmp = 0.06f,
                bobAmp = 0.055f,
                blinkHz = 0.22f,
                trail = Trail.SMOKE,
                accessory = Accessory.NONE,
                face = FaceStyle.SLEEPY_EYES,
                shape = BodyShape.TEARDROP,
                translucent = true,
            )
        }

        CharacterId.SPROUT -> {
            CharacterPersona(
                identityColor = Color(0xFF8FE06B),
                squashGain = 1.15f,
                wobbleAmp = 0.07f,
                bobAmp = 0f,
                blinkHz = 0.3f,
                trail = Trail.NONE,
                accessory = Accessory.LEAF,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.BOUNCE -> {
            CharacterPersona(
                identityColor = Color(0xFFFF8FA3),
                squashGain = 1.4f,
                wobbleAmp = 0.05f,
                bobAmp = 0f,
                blinkHz = 0.5f,
                trail = Trail.NONE,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.MAGMA -> {
            CharacterPersona(
                identityColor = EmberGlow,
                squashGain = 0.72f,
                wobbleAmp = 0.02f,
                bobAmp = 0f,
                blinkHz = 0.12f,
                trail = Trail.EMBERS,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.FROST -> {
            CharacterPersona(
                identityColor = IcePale,
                squashGain = 0.9f,
                wobbleAmp = 0.01f,
                bobAmp = 0f,
                blinkHz = 0.15f,
                trail = Trail.GLITTER,
                accessory = Accessory.CROWN,
                face = FaceStyle.SLEEPY_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.GLOOP -> {
            CharacterPersona(
                identityColor = SlimeGreen,
                squashGain = 1.25f,
                wobbleAmp = 0.11f,
                bobAmp = 0f,
                blinkHz = 0.26f,
                trail = Trail.NONE,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.TEARDROP,
            )
        }

        CharacterId.NOVA -> {
            CharacterPersona(
                identityColor = StarGold,
                squashGain = 1.0f,
                wobbleAmp = 0.03f,
                bobAmp = 0.03f,
                blinkHz = 0.4f,
                trail = Trail.SPARKLE,
                accessory = Accessory.CROWN,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.UMBRA -> {
            CharacterPersona(
                identityColor = Color(0xFF3A3F66),
                squashGain = 1.0f,
                wobbleAmp = 0.04f,
                bobAmp = 0.025f,
                blinkHz = 0.18f,
                trail = Trail.SMOKE,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.BIT -> {
            CharacterPersona(
                identityColor = RetroGreen,
                squashGain = 1.1f,
                wobbleAmp = 0f,
                bobAmp = 0f,
                blinkHz = 0.45f,
                trail = Trail.NONE,
                accessory = Accessory.NONE,
                face = FaceStyle.PIXEL_EYES,
                shape = BodyShape.SQUARE,
            )
        }

        CharacterId.BUMBLE -> {
            CharacterPersona(
                identityColor = BeeYellow,
                squashGain = 1.12f,
                wobbleAmp = 0.05f,
                bobAmp = 0.02f,
                blinkHz = 0.35f,
                trail = Trail.NONE,
                accessory = Accessory.WINGS,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        CharacterId.BUBBLES -> {
            CharacterPersona(
                identityColor = BubbleAqua,
                squashGain = 1.18f,
                wobbleAmp = 0.04f,
                bobAmp = 0.045f,
                blinkHz = 0.28f,
                trail = Trail.BUBBLES,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.BUBBLE,
                translucent = true,
            )
        }

        CharacterId.ASTRA -> {
            CharacterPersona(
                identityColor = CosmosIndigo,
                squashGain = 1.0f,
                wobbleAmp = 0.03f,
                bobAmp = 0.035f,
                blinkHz = 0.2f,
                trail = Trail.SPARKLE,
                accessory = Accessory.MOON,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }

        else -> {
            CharacterPersona(
                identityColor = Snow,
                squashGain = 1f,
                wobbleAmp = 0f,
                bobAmp = 0f,
                blinkHz = 0.3f,
                trail = Trail.NONE,
                accessory = Accessory.NONE,
                face = FaceStyle.DOT_EYES,
                shape = BodyShape.ROUND,
            )
        }
    }

/**
 * Personas are immutable and looked up for every ball on every frame —
 * cache them once instead of rebuilding the data class per draw (audit P1-8).
 */
private val cachedPersonas: Map<CharacterId, CharacterPersona> =
    CharacterId.entries.associateWith { characterPersona(it) }

private fun personaOf(id: CharacterId): CharacterPersona = cachedPersonas[id] ?: characterPersona(id)

/**
 * One expressive ball on the board. `phase` is the shared ambient clock
 * (0..1); `moving` is true while the ball slides/bounces; `look` is the
 * unit vector toward the matching target (or along motion); `squash` is
 * the shared impact squash (1 = rest).
 */
fun DrawScope.drawCharacterCreature(
    id: CharacterId,
    cellPos: Offset,
    base: Color,
    cell: Float,
    appear: Float,
    highContrast: Boolean,
    squash: Float,
    look: Offset,
    onTarget: Boolean,
    moving: Boolean,
    phase: Float,
    ballHash: Int,
) {
    val p = personaOf(id)
    val cx0 = cellPos.x * cell + cell / 2
    val cy0 = cellPos.y * cell + cell / 2
    val radius = cell * 0.33f * (0.6f + 0.4f * appear)

    // Idle float (ghosts/bubbles hover), applied to the whole body.
    val bob =
        if (!moving) {
            sin((phase + (ballHash and 7) / 7f) * 6.28318f).toFloat() * p.bobAmp * cell
        } else {
            0f
        }
    val cy = cy0 + bob

    // Impact squash (shared physics) shaped by personality, with volume
    // preservation: narrow when squashed, wide when stretched. Wobble adds
    // an idle jelly oscillation on top.
    val wobble = sin((phase + (ballHash and 3) / 3f) * 6.28318f).toFloat() * p.wobbleAmp
    val s = ((squash - 1f) * p.squashGain + 1f) * (1f + wobble)
    val height = radius * s
    val width = radius / sqrt(s.coerceAtLeast(0.2f))

    if (moving && p.trail != Trail.NONE && appear > 0.3f) {
        drawTrail(p.trail, Offset(cx0, cy), look, radius, cell, phase, ballHash)
    }

    // Contact shadow, weakened for floaters and transparent bodies.
    val groundGap = bob.coerceAtLeast(0f)
    val shadowAlpha =
        0.28f * appear *
            (1f - (groundGap / (cell * 0.2f)).coerceIn(0f, 1f)) *
            (if (p.translucent) 0.5f else 1f)
    drawOval(
        color = Color.Black.copy(alpha = shadowAlpha),
        topLeft = Offset(cx0 - width * 0.95f, cy0 + height * 0.55f),
        size = Size(width * 1.9f / s, height * 0.38f),
    )

    val bodyTop = Offset(cx0 - width, cy - height)
    val bodySize = Size(width * 2f, height * 2f)
    val bodyBrush =
        Brush.radialGradient(
            0.0f to base.lighten(1.32f),
            0.55f to base,
            1.0f to base.darken(0.60f),
            center = Offset(cx0 - width * 0.3f, cy - height * 0.42f),
            radius = radius * 1.7f,
        )
    val alpha = if (p.translucent) 0.72f else 1f

    when (p.shape) {
        BodyShape.SQUARE -> {
            drawRoundRect(
                brush = bodyBrush,
                topLeft = bodyTop,
                size = bodySize,
                cornerRadius = CornerRadius(radius * 0.3f),
                alpha = alpha,
            )
        }

        BodyShape.TEARDROP -> {
            // Slime/ghost: rounded top melting into a wider settle skirt.
            val blob =
                Path().apply {
                    moveTo(cx0 - width, cy + height * 0.2f)
                    quadraticBezierTo(cx0 - width, cy - height * 1.25f, cx0, cy - height)
                    quadraticBezierTo(cx0 + width, cy - height * 1.25f, cx0 + width, cy + height * 0.2f)
                    quadraticBezierTo(cx0, cy + height * 0.85f, cx0 - width, cy + height * 0.2f)
                    close()
                }
            drawPath(blob, bodyBrush, alpha = alpha)
            if (id == CharacterId.WISP) {
                // Wispy tail flickers behind the ghost.
                val tailSway = sin(phase * 12.566f).toFloat() * width * 0.3f
                drawPath(
                    path =
                        Path().apply {
                            moveTo(cx0 - width * 0.5f, cy + height * 0.35f)
                            quadraticBezierTo(
                                cx0 + tailSway,
                                cy + height * 0.9f,
                                cx0 + width * 0.5f,
                                cy + height * 0.3f,
                            )
                        },
                    color = base.copy(alpha = 0.45f * appear),
                    style = Stroke(width = radius * 0.22f, cap = StrokeCap.Round),
                )
            }
            if (id == CharacterId.GLOOP) {
                // A drip that slides down as the phase advances.
                val dripT = (phase * 2f) % 1f
                drawCircle(
                    color = base.copy(alpha = 0.8f * appear),
                    radius = radius * 0.12f * (1f - dripT * 0.5f),
                    center = Offset(cx0 + width * 0.45f, cy + height * (0.55f + dripT * 0.5f)),
                )
            }
        }

        BodyShape.BUBBLE -> {
            // Translucent soap film: faint fill, iridescent rim, glint arc.
            drawCircle(
                brush =
                    Brush.radialGradient(
                        0.0f to Color.White.copy(alpha = 0.05f),
                        0.7f to base.copy(alpha = 0.14f),
                        1.0f to base.copy(alpha = 0.4f),
                        center = Offset(cx0 - width * 0.25f, cy - height * 0.3f),
                        radius = radius * 1.3f,
                    ),
                radius = width,
                center = Offset(cx0, cy),
            )
            drawCircle(
                color = base.copy(alpha = 0.85f * appear),
                radius = width,
                center = Offset(cx0, cy),
                style = Stroke(width = radius * 0.09f),
            )
            drawArc(
                color = Color.White.copy(alpha = 0.5f * appear),
                startAngle = 200f,
                sweepAngle = 40f,
                useCenter = false,
                topLeft = bodyTop,
                size = bodySize,
                style = Stroke(width = radius * 0.07f, cap = StrokeCap.Round),
            )
        }

        BodyShape.ROUND -> {
            drawCircle(brush = bodyBrush, radius = width, center = Offset(cx0, cy), alpha = alpha)
            // Magma: glowing cracks pulsing over cooled crust.
            if (id == CharacterId.MAGMA) {
                val glow = 0.55f + 0.45f * sin(phase * 6.28318f).toFloat()
                repeat(3) { i ->
                    val a = (i * 120f + (ballHash % 97)) * (Math.PI / 180).toFloat()
                    val dir = Offset(cos(a), sin(a))
                    drawLine(
                        color = EmberGlow.copy(alpha = 0.85f * glow),
                        start = Offset(cx0 + dir.x * radius * 0.15f, cy + dir.y * radius * 0.15f),
                        end = Offset(cx0 + dir.x * radius * 0.75f, cy + dir.y * radius * 0.75f),
                        strokeWidth = radius * 0.09f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            // Astra: galaxy swirl + orbiting moon (secondary physics).
            if (id == CharacterId.ASTRA) {
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            listOf(Color.Transparent, CosmosIndigo.copy(alpha = 0.55f)),
                            center = Offset(cx0, cy),
                            radius = width,
                        ),
                    radius = width * 0.9f,
                    center = Offset(cx0, cy),
                )
                val moonAngle = phase * 6.28318f
                drawCircle(
                    color = Snow,
                    radius = radius * 0.09f,
                    center =
                        Offset(
                            cx0 + cos(moonAngle.toDouble()).toFloat() * width * 0.62f,
                            cy + sin(moonAngle.toDouble()).toFloat() * height * 0.62f,
                        ),
                )
            }
            // Frost: crystalline facet lines.
            if (id == CharacterId.FROST) {
                repeat(3) { i ->
                    val a = (i * 60f + 15f) * (Math.PI / 180).toFloat()
                    val dir = Offset(cos(a), sin(a))
                    drawLine(
                        color = Color.White.copy(alpha = 0.4f),
                        start = Offset(cx0 - dir.x * radius * 0.7f, cy - dir.y * radius * 0.7f),
                        end = Offset(cx0 + dir.x * radius * 0.7f, cy + dir.y * radius * 0.7f),
                        strokeWidth = radius * 0.045f,
                    )
                }
            }
        }
    }

    if (highContrast) {
        drawBodyOutline(p.shape, bodyTop, bodySize, cx0, cy, width)
    }

    // ── Accessories ─────────────────────────────────────────────

    // Wings (Bumble): rapid flutter, faster while moving.
    if (p.accessory == Accessory.WINGS) {
        val flap = if (moving) phase * 40f else phase * 10f
        val wingStretch = abs(sin(flap * 6.28318f)).toFloat() * 0.5f + 0.5f
        val wingColor = Color.White.copy(alpha = 0.55f * appear)
        repeat(2) { side ->
            val dirX = if (side == 0) -1f else 1f
            drawOval(
                color = wingColor,
                topLeft =
                    Offset(
                        cx0 + dirX * width * (0.75f + (1f - wingStretch) * 0.2f),
                        cy - height * (0.85f + wingStretch * 0.15f),
                    ),
                size = Size(width * (0.35f + 0.3f * wingStretch), height * 0.4f),
            )
        }
    }

    // Leaf (Sprout): stem with a leaf, swaying in the ambient wind.
    if (p.accessory == Accessory.LEAF) {
        val sway = sin(phase * 6.28318f).toFloat() * radius * 0.16f
        val stemTop = Offset(cx0 + sway, cy - height * 1.32f)
        drawLine(
            color = StemGreen,
            start = Offset(cx0, cy - height * 0.95f),
            end = stemTop,
            strokeWidth = radius * 0.09f,
            cap = StrokeCap.Round,
        )
        drawOval(
            color = LeafGreen.copy(alpha = 0.95f),
            topLeft = Offset(stemTop.x - radius * 0.34f + sway * 0.4f, stemTop.y - radius * 0.3f),
            size = Size(radius * 0.68f, radius * 0.34f),
        )
    }

    // Antennae (reserved for future bees/critters — unused today).
    if (p.accessory == Accessory.ANTENNAE) {
        repeat(2) { side ->
            val dirX = if (side == 0) -0.35f else 0.35f
            drawLine(
                color = base.darken(0.5f),
                start = Offset(cx0 + width * dirX, cy - height * 0.92f),
                end = Offset(cx0 + width * dirX * 1.8f, cy - height * 1.28f),
                strokeWidth = radius * 0.06f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = base.darken(0.35f),
                radius = radius * 0.07f,
                center = Offset(cx0 + width * dirX * 1.8f, cy - height * 1.28f),
            )
        }
    }

    // Crown (Nova/Frost): tiny three-point crown.
    if (p.accessory == Accessory.CROWN) {
        val crownY = cy - height * 1.12f
        val crownColor = if (id == CharacterId.NOVA) StarGold else Color.White.copy(alpha = 0.8f)
        drawLine(
            color = crownColor,
            start = Offset(cx0 - width * 0.42f, crownY + radius * 0.16f),
            end = Offset(cx0 + width * 0.42f, crownY + radius * 0.16f),
            strokeWidth = radius * 0.055f,
        )
        repeat(3) { i ->
            val x = cx0 + width * (0.3f * (i - 1))
            drawLine(
                color = crownColor,
                start = Offset(x, crownY + radius * 0.14f),
                end = Offset(x, crownY - radius * (if (i == 1) 0.22f else 0.1f)),
                strokeWidth = radius * 0.055f,
            )
        }
    }

    // ── Face ────────────────────────────────────────────────────
    val blinkWindow = 0.06f
    val blink = ((phase * p.blinkHz + (ballHash and 7) / 14f) % 1f) < blinkWindow
    val eyeY = cy - height * 0.12f + look.y * radius * 0.14f
    val eyeSpread = width * 0.34f
    val pupilShift = look * radius * 0.12f

    when (p.face) {
        FaceStyle.DOT_EYES -> {
            repeat(2) { side ->
                val ex = cx0 + if (side == 0) -eyeSpread else eyeSpread
                if (blink && !onTarget) {
                    drawLine(
                        color = InkEye,
                        start = Offset(ex - radius * 0.1f, eyeY),
                        end = Offset(ex + radius * 0.1f, eyeY),
                        strokeWidth = radius * 0.07f,
                        cap = StrokeCap.Round,
                    )
                } else {
                    drawCircle(
                        color = InkEye,
                        radius = radius * 0.13f,
                        center = Offset(ex + pupilShift.x, eyeY + pupilShift.y),
                    )
                    drawCircle(
                        color = Snow.copy(alpha = 0.9f),
                        radius = radius * 0.04f,
                        center = Offset(ex + pupilShift.x - radius * 0.04f, eyeY + pupilShift.y - radius * 0.05f),
                    )
                }
            }
            // A tiny happy mouth when resting on the matching target.
            if (onTarget) {
                drawArc(
                    color = InkEye,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx0 - radius * 0.16f, eyeY + radius * 0.22f),
                    size = Size(radius * 0.32f, radius * 0.26f),
                    style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round),
                )
            }
        }

        FaceStyle.SLEEPY_EYES -> {
            repeat(2) { side ->
                val ex = cx0 + if (side == 0) -eyeSpread else eyeSpread
                drawArc(
                    color = InkEye,
                    startAngle = if (blink) 15f else 190f,
                    sweepAngle = if (blink) 150f else 160f,
                    useCenter = false,
                    topLeft = Offset(ex - radius * 0.14f, eyeY - radius * (if (blink) 0.12f else 0.02f)),
                    size = Size(radius * 0.28f, radius * 0.3f),
                    style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round),
                )
            }
        }

        FaceStyle.PIXEL_EYES -> {
            val px = radius * 0.11f
            val lit = !blink
            repeat(2) { side ->
                val ex = cx0 + if (side == 0) -eyeSpread else eyeSpread
                if (lit) {
                    drawRect(
                        color = Color(0xFF0B1A10),
                        topLeft = Offset(ex - px, eyeY - px + pupilShift.y),
                        size = Size(px * 2f, px * 2f),
                    )
                } else {
                    drawRect(
                        color = Color(0xFF0B1A10).copy(alpha = 0.6f),
                        topLeft = Offset(ex - px, eyeY),
                        size = Size(px * 2f, px * 0.5f),
                    )
                }
            }
            drawRect(
                color = Color(0xFF0B1A10).copy(alpha = 0.85f),
                topLeft = Offset(cx0 - px, eyeY + px * 2.2f),
                size = Size(px * 2f, px * 0.7f),
            )
        }
    }
}

private fun DrawScope.drawBodyOutline(
    shape: BodyShape,
    bodyTop: Offset,
    bodySize: Size,
    cx: Float,
    cy: Float,
    width: Float,
) {
    when (shape) {
        BodyShape.SQUARE -> {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = bodyTop,
                size = bodySize,
                cornerRadius = CornerRadius(bodySize.width * 0.15f),
                style = Stroke(width = bodySize.width * 0.05f),
            )
        }

        BodyShape.BUBBLE -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = width,
                center = Offset(cx, cy),
                style = Stroke(width = width * 0.09f),
            )
        }

        else -> {
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = bodyTop,
                size = bodySize,
                style = Stroke(width = bodySize.width * 0.05f),
            )
        }
    }
}

private fun DrawScope.drawTrail(
    trail: Trail,
    center: Offset,
    moveDir: Offset,
    radius: Float,
    cell: Float,
    phase: Float,
    ballHash: Int,
) {
    val dir = if (moveDir != Offset.Zero) moveDir else Offset(0f, 1f)
    repeat(3) { i ->
        val t = (phase * 3f + i / 3f + (ballHash and 3) / 4f) % 1f
        val back = center - dir * (radius * (0.9f + i * 0.5f)) - Offset(0f, cell * 0.05f * t)
        val jitterX = sin((t + i) * 12.566f).toFloat() * radius * 0.12f
        val alpha = (1f - t) * 0.5f
        when (trail) {
            Trail.EMBERS -> {
                drawCircle(
                    color = EmberGlow.copy(alpha = alpha),
                    radius = radius * (0.14f - 0.05f * t),
                    center = back + Offset(jitterX, -cell * 0.08f * t),
                )
            }

            Trail.SPARKLE -> {
                drawCircle(
                    color = StarGold.copy(alpha = alpha),
                    radius = radius * (0.1f - 0.03f * t),
                    center = back + Offset(jitterX * 2f, cell * 0.04f * t),
                )
            }

            Trail.SMOKE -> {
                drawCircle(
                    color = SmokeGray.copy(alpha = alpha * 0.8f),
                    radius = radius * (0.2f + 0.15f * t),
                    center = back + Offset(jitterX, 0f),
                )
            }

            Trail.GLITTER -> {
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = radius * (0.08f - 0.02f * t),
                    center = back + Offset(jitterX * 3f, -cell * 0.03f * t),
                )
            }

            Trail.BUBBLES -> {
                drawCircle(
                    color = BubbleAqua.copy(alpha = alpha * 0.9f),
                    radius = radius * (0.12f - 0.04f * t),
                    center = back + Offset(jitterX * 2f, -cell * 0.06f * t),
                    style = Stroke(width = radius * 0.04f),
                )
            }

            Trail.NONE -> {
                Unit
            }
        }
    }
}

/**
 * Fixed-color portrait body for the collection screen (identity color, not
 * the gameplay ball color). Maps the portrait canvas onto the creature
 * renderer so the roster looks exactly like the in-game companions.
 */
fun DrawScope.drawCharacterPortrait(
    id: CharacterId,
    cx: Float,
    cy: Float,
    r: Float,
    cycle: Float,
    sway: Float,
) {
    val cell = r / 0.33f
    drawCharacterCreature(
        id = id,
        cellPos = Offset(cx / cell - 0.5f, cy / cell - 0.5f),
        base = personaOf(id).identityColor,
        cell = cell,
        appear = 1f,
        highContrast = false,
        squash = 1f,
        look = Offset(sway * 0.4f, 0f),
        onTarget = false,
        moving = false,
        phase = cycle,
        ballHash = id.hashCode(),
    )
}

private fun Color.lighten(factor: Float): Color =
    Color(
        red = (red * factor).coerceAtMost(1f),
        green = (green * factor).coerceAtMost(1f),
        blue = (blue * factor).coerceAtMost(1f),
        alpha = alpha,
    )

private fun Color.darken(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)
