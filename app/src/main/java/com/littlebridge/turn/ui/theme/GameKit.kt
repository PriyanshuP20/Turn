package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// GameKit — the shared tactile component language ("Playful Cosmos").
//
// Every interactive element in the game is built from the same recipe:
// a bright gradient face, a deeper bottom edge that reads as physical
// depth, a glossy top highlight, and a press that pushes the face down
// onto its edge. Colors come from the per-element gradient pairs in
// Color.kt so home, map, HUD and overlays all speak one language.

/** A paired gradient + glow for one element family. */
data class GameGradient(
    val top: Color,
    val bottom: Color,
    val glow: Color,
) {
    val brush: Brush
        get() = Brush.verticalGradient(listOf(top, bottom))
}

object GameGradients {
    val Play = GameGradient(PlayTop, PlayBottom, PlayGlow)
    val Daily = GameGradient(DailyTop, DailyBottom, DailyGlow)
    val Endless = GameGradient(EndlessTop, EndlessBottom, EndlessGlow)
    val Character = GameGradient(CharacterTop, CharacterBottom, CharacterGlow)
    val Create = GameGradient(CreateTop, CreateBottom, CreateGlow)
    val Stats = GameGradient(StatsTop, StatsBottom, StatsGlow)
    val Success = GameGradient(SuccessTop, SuccessBottom, CharacterGlow)
}

/**
 * The primary tactile button: gradient face, darker depth edge, gloss
 * highlight, and a press that pushes the face down onto its edge.
 */
@Composable
fun GameButton(
    label: String,
    gradient: GameGradient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    labelColor: Color = Color.White,
    enabled: Boolean = true,
) {
    val height = 58.dp
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val depth = height * 0.16f
    val faceOffset by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (pressed) depth * 0.55f else 0.dp,
        animationSpec =
            androidx.compose.animation.core
                .tween(GameMotion.IMPACT_MS, easing = androidx.compose.animation.core.LinearEasing),
        label = "gameButtonFace",
    )
    val edgeColor = gradient.bottom.darken(0.42f)

    Box(modifier = modifier.height(height + depth)) {
        // Depth edge — the button's "side", visible below the face.
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxSize()
                    .background(edgeColor, RoundedCornerShape(height / 2f + depth / 2f)),
        )
        // Face — slides down onto the edge when pressed.
        Surface(
            shape = RoundedCornerShape(50),
            shadowElevation = if (pressed) 2.dp else 8.dp,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxSize()
                    .padding(bottom = depth)
                    .offset(y = faceOffset)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    ),
        ) {
            GameButtonFace(label, gradient, leading, labelColor, enabled)
        }
    }
}

/** The gradient face: gloss highlight + label row. */
@Composable
private fun GameButtonFace(
    label: String,
    gradient: GameGradient,
    leading: (@Composable () -> Unit)?,
    labelColor: Color,
    enabled: Boolean,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(gradient.brush),
        contentAlignment = Alignment.Center,
    ) {
        // Gloss highlight along the top of the face.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRoundRect(
                            brush =
                                Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.32f),
                                    0.5f to Color.White.copy(alpha = 0.05f),
                                    1f to Color.Transparent,
                                ),
                            cornerRadius = CornerRadius(size.height / 2f),
                        )
                    },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            leading?.invoke()
            Text(
                text = label,
                style =
                    TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 2.sp,
                    ),
                color = if (enabled) labelColor else labelColor.copy(alpha = 0.6f),
                maxLines = 1,
            )
        }
    }
}

private fun Color.darken(fraction: Float): Color = Color(red * (1f - fraction), green * (1f - fraction), blue * (1f - fraction), alpha)

/** Circular gradient badge that makes any icon pop out of a card. */
@Composable
fun IconBadge(
    gradient: GameGradient,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier
                .size(size)
                .background(
                    Brush.verticalGradient(
                        listOf(gradient.top.copy(alpha = 0.28f), gradient.bottom.copy(alpha = 0.28f)),
                    ),
                    CircleShape,
                ).border(1.dp, gradient.top.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * Milo — the one-eyed companion — as a standalone mascot. Drawn with the
 * same visual language as the map companion so the character reads as one
 * being across screens. Gently bobs when [breathPhase] is provided.
 */
@Composable
fun MiloMascot(
    modifier: Modifier = Modifier,
    breathPhase: State<Float>? = null,
    bodyTint: GameGradient = GameGradients.Character,
) {
    Canvas(modifier = modifier) {
        drawMiloBody(
            breath = breathPhase?.value ?: 0.25f,
            animate = breathPhase != null,
            bodyTop = bodyTint.top,
            bodyDeep = bodyTint.bottom,
        )
    }
}

internal fun DrawScope.drawMiloBody(
    breath: Float,
    animate: Boolean,
    bodyTop: Color,
    bodyDeep: Color,
) {
    val radius = size.minDimension * 0.40f
    val cx = size.width / 2f
    val bob = if (animate) abs(sin(breath * 2f * PI.toFloat())) * radius * 0.10f else 0f
    val cy = size.height * 0.56f - bob
    val breathScale = 1f + 0.02f * sin(breath * 2f * PI.toFloat())
    val sway = if (animate) sin(breath * 2f * PI.toFloat()).toFloat() * 0.12f else 0f

    // Contact shadow.
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(cx - radius * 0.9f, cy + radius * 0.78f),
        size = Size(radius * 1.8f, radius * 0.42f),
    )

    // Ribbon trailing in the wind.
    val ribbonLen = radius * 1.1f
    val ribbonDir = Offset(0.35f + sway, 0.9f)
    val perp = Offset(-ribbonDir.y, ribbonDir.x)
    val ribbonBase = Offset(cx, cy - radius * 0.72f)
    val ribbonEnd = ribbonBase + ribbonDir * ribbonLen
    val ribbonMid = ribbonBase + ribbonDir * (ribbonLen * 0.5f) + perp * (radius * 0.4f * sway)
    drawPath(
        Path().apply {
            moveTo(ribbonBase.x, ribbonBase.y)
            quadraticTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
        },
        Mint,
        style = Stroke(width = radius * 0.16f, cap = StrokeCap.Round),
    )

    // Body — bright gradient face with a deeper belly.
    drawOval(
        brush =
            Brush.radialGradient(
                colors = listOf(bodyTop, bodyTop, bodyDeep),
                center = Offset(cx - radius * 0.3f, cy - radius * 0.4f),
                radius = radius * 1.6f,
            ),
        topLeft = Offset(cx - radius * 1.05f, cy - radius * 0.9f * breathScale),
        size = Size(radius * 2.1f, radius * 1.85f * breathScale),
    )

    // One large eye — the signature Milo feature.
    val eyeCenter = Offset(cx + sway * radius * 0.12f, cy - radius * 0.08f)
    val eyeRadius = radius * 0.48f
    val blinkCycle = (breath * 3f) % 1f
    if (animate && blinkCycle > 0.94f) {
        drawLine(
            Color(0xFF141830),
            Offset(eyeCenter.x - eyeRadius * 0.6f, eyeCenter.y),
            Offset(eyeCenter.x + eyeRadius * 0.6f, eyeCenter.y),
            strokeWidth = radius * 0.09f,
            cap = StrokeCap.Round,
        )
    } else {
        drawCircle(Snow, eyeRadius, eyeCenter)
        drawCircle(Color(0xFF141830), eyeRadius * 0.52f, eyeCenter)
        drawCircle(
            Snow.copy(alpha = 0.9f),
            eyeRadius * 0.14f,
            eyeCenter - Offset(eyeRadius * 0.16f, eyeRadius * 0.18f),
        )
    }

    // Cheek glow + specular highlight keep him friendly and glossy.
    drawCircle(
        Color(0xFFFF8BD4).copy(alpha = 0.20f),
        radius * 0.16f,
        Offset(cx - radius * 0.62f, cy + radius * 0.18f),
    )
    drawCircle(
        Snow.copy(alpha = 0.4f),
        radius * 0.12f,
        Offset(cx - radius * 0.4f, cy - radius * 0.5f),
    )
}
