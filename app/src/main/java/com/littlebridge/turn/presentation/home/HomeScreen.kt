package com.littlebridge.turn.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.HoleVoid
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.VioletDeep
import com.littlebridge.turn.ui.theme.WallBase
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onDailyClick: () -> Unit = {},
    onEndlessClick: () -> Unit = {},
    onCreateClick: () -> Unit = {},
    onCharactersClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val soundManager = LocalContext.current.turnApp.soundManager
    val secretRepository = remember { SecretRepository(context) }
    val scope = rememberCoroutineScope()
    var secretToast by remember { mutableStateOf<String?>(null) }

    TurnBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1.1f))

            Text(
                text = "TURN",
                style = MaterialTheme.typography.displayLarge,
                color = Snow,
                modifier = Modifier.combinedClickable(
                    onLongClick = {
                        scope.launch {
                            val newly = secretRepository.unlockSecret()
                            secretToast = if (newly) {
                                soundManager.win()
                                "✨ SECRET WORLD UNLOCKED"
                            } else {
                                "The void already knows you."
                            }
                        }
                    },
                    onClick = {},
                ),
            )

            Spacer(modifier = Modifier.height(28.dp))

            RotatingMiniBoard(
                modifier = Modifier.fillMaxWidth(0.52f),
                onClick = { soundManager.tap(); onPlayClick() },
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "TAP THE WORLD TO BEGIN",
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            Spacer(modifier = Modifier.height(14.dp))

            SecondaryLink(label = "DAILY TURN", onClick = { soundManager.tap(); onDailyClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "LEVELS", onClick = { soundManager.tap(); onLevelsClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "ENDLESS", onClick = { soundManager.tap(); onEndlessClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "CREATE", onClick = { soundManager.tap(); onCreateClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "CHARACTERS", onClick = { soundManager.tap(); onCharactersClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "SETTINGS", onClick = { soundManager.tap(); onSettingsClick() })
            Spacer(modifier = Modifier.height(6.dp))
            SecondaryLink(label = "STATS", onClick = { soundManager.tap(); onStatsClick() })

            Spacer(modifier = Modifier.weight(0.55f))
        }
    }

    LaunchedEffect(secretToast) {
        secretToast?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            secretToast = null
        }
    }
}

/**
 * Small floating board that turns 90° every few seconds (doc §7): the home
 * screen should communicate the mechanic before a single tap.  The board
 * illustration mirrors the app icon — 3×3 grid, dark hole, violet/mint/gold
 * balls — with a static violet rotation arrow orbiting the upper-right.
 */
@Composable
private fun RotatingMiniBoard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    var step by remember { mutableIntStateOf(0) }
    val angle = remember { Animatable(0f) }
    val interaction = rememberPressInteraction()

    LaunchedEffect(Unit) {
        while (true) {
            delay(2_600L)
            step = (step + 1).mod(4)
            angle.animateTo(
                step * 90f,
                tween(durationMillis = GameMotion.BOARD_ROTATION_MS + 120, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Static rotation arrow orbiting the board (does not rotate with it).
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val arcRadius = size.width * 0.46f
            val thickness = size.width * 0.045f

            // Arc from upper-left to upper-right (clockwise turn cue).
            drawArc(
                color = Violet,
                startAngle = -82f,
                sweepAngle = 74f,
                useCenter = false,
                topLeft = Offset(cx - arcRadius, cy - arcRadius),
                size = Size(arcRadius * 2, arcRadius * 2),
                style = Stroke(width = thickness, cap = StrokeCap.Round),
            )

            // Arrowhead at the end of the arc (upper-right).
            val endAngle = Math.toRadians(-8.0)
            val tipX = cx + arcRadius * kotlin.math.cos(endAngle).toFloat()
            val tipY = cy + arcRadius * kotlin.math.sin(endAngle).toFloat()
            val tangentX = -kotlin.math.sin(endAngle).toFloat()
            val tangentY = kotlin.math.cos(endAngle).toFloat()
            val baseX = tipX - thickness * 1.6f * tangentX
            val baseY = tipY - thickness * 1.6f * tangentY
            val normalX = -tangentY
            val normalY = tangentX
            val halfWidth = thickness * 1.1f
            drawIntoCanvas { canvas ->
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(tipX, tipY)
                    lineTo(baseX + halfWidth * normalX, baseY + halfWidth * normalY)
                    lineTo(baseX - halfWidth * normalX, baseY - halfWidth * normalY)
                    close()
                }
                canvas.drawPath(path, androidx.compose.ui.graphics.Paint().apply {
                    color = Violet
                    isAntiAlias = true
                })
            }
        }

        // Rotating board (mirrors the app icon illustration).
        Surface(
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxSize(0.72f)
                .graphicsLayer {
                    rotationZ = angle.value
                    cameraDistance = 14f * density
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = size.width / 3f
                val cornerR = size.width * 0.12f

                // Board body.
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(BoardSurface, Color(0xFF20253F)),
                    ),
                    cornerRadius = CornerRadius(cornerR),
                )
                // Board outline.
                drawRoundRect(
                    color = WallBase,
                    cornerRadius = CornerRadius(cornerR),
                    style = Stroke(width = size.width * 0.018f),
                )

                // 3×3 grid lines.
                for (i in 1..2) {
                    val pos = cell * i
                    drawLine(
                        color = OutlineSoft,
                        start = Offset(pos, cornerR * 0.6f),
                        end = Offset(pos, size.width - cornerR * 0.6f),
                        strokeWidth = size.width * 0.012f,
                    )
                    drawLine(
                        color = OutlineSoft,
                        start = Offset(cornerR * 0.6f, pos),
                        end = Offset(size.width - cornerR * 0.6f, pos),
                        strokeWidth = size.width * 0.012f,
                    )
                }

                val ballR = cell * 0.30f
                val holeR = cell * 0.28f

                // Cell centers: (row, col) → top-left offset
                fun center(row: Int, col: Int) =
                    Offset(cell * (col + 0.5f), cell * (row + 0.5f))

                // Dark hole — bottom-left (row 2, col 0).
                val holeC = center(2, 0)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF02030C), HoleVoid, Color(0xFF10173A)),
                        center = Offset(holeC.x, holeC.y - holeR * 0.15f),
                        radius = holeR * 1.2f,
                    ),
                    radius = holeR,
                    center = holeC,
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.5f),
                    radius = holeR,
                    center = holeC,
                    style = Stroke(width = size.width * 0.01f),
                )

                // Violet ball — top-left (row 0, col 0).
                drawBall(center(0, 0), ballR, Violet.copy(red = 1f, green = 0.85f, blue = 1f), Violet, VioletDeep)

                // Mint ball — top-right (row 0, col 2).
                drawBall(center(0, 2), ballR, Color(0xFFBEF8DD), Mint, Color(0xFF2BB888))

                // Gold ball — bottom-right (row 2, col 2).
                drawBall(center(2, 2), ballR, Color(0xFFFFEBA8), Gold, Color(0xFFE8B03C))
            }
        }
    }
}

/** Draws a glossy ball with radial gradient + specular highlight. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBall(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    deep: Color,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, mid, deep),
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
            radius = radius * 1.35f,
        ),
        radius = radius,
        center = center,
    )
    // Rim shadow.
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.06f),
    )
    // Specular highlight.
    drawCircle(
        color = Snow.copy(alpha = 0.55f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.38f),
    )
}

@Composable
private fun SecondaryLink(
    label: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = Mist,
        modifier = Modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

