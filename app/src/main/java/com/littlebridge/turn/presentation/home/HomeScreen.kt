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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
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

            RotatingMiniBoard(modifier = Modifier.fillMaxWidth(0.52f))

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "ROTATE THE WORLD",
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            PlayPill(onClick = { soundManager.tap(); onPlayClick() })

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
 * screen should communicate the mechanic before a single tap.
 */
@Composable
private fun RotatingMiniBoard(modifier: Modifier = Modifier) {
    var step by remember { mutableIntStateOf(0) }
    val angle = remember { Animatable(0f) }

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

    Surface(
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 16.dp,
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationZ = angle.value
                cameraDistance = 14f * density
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.width / 5f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(BoardSurface, Color(0xFF20253F)),
                ),
                cornerRadius = CornerRadius(size.width * 0.14f),
            )

            // A couple of stone walls.
            drawRoundRect(
                color = WallBase,
                topLeft = Offset(cell * 3f, cell),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.24f),
            )
            drawRoundRect(
                color = WallBase.darkenMini(0.82f),
                topLeft = Offset(cell * 1f, cell * 3f),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.24f),
            )

            // Glowing mint target.
            drawCircle(
                color = Color(0xFF48E0A4).copy(alpha = 0.20f),
                radius = cell * 0.46f,
                center = Offset(cell * 1.5f, cell * 1.5f),
            )
            drawCircle(
                color = Color(0xFF48E0A4),
                radius = cell * 0.30f,
                center = Offset(cell * 1.5f, cell * 1.5f),
                style = Stroke(width = cell * 0.08f),
            )
            drawCircle(
                color = Color(0xFF48E0A4).copy(alpha = 0.75f),
                radius = cell * 0.13f,
                center = Offset(cell * 1.5f, cell * 1.5f),
            )

            // Glossy violet ball.
            drawCircle(
                brush = Brush.radialGradient(
                    *arrayOf(
                        0.0f to Violet.copy(red = 1f, green = 0.85f, blue = 1f),
                        0.55f to Violet,
                        1.0f to Color(0xFF4A3DB8),
                    ),
                    center = Offset(cell * 3.38f, cell * 3.62f),
                    radius = cell * 0.62f,
                ),
                radius = cell * 0.34f,
                center = Offset(cell * 3.5f, cell * 3.5f),
            )
            drawCircle(
                color = Snow.copy(alpha = 0.65f),
                radius = cell * 0.08f,
                center = Offset(cell * 3.36f, cell * 3.34f),
            )
        }
    }
}

@Composable
private fun PlayPill(onClick: () -> Unit) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        shadowElevation = 12.dp,
        modifier = Modifier
            .width(240.dp)
            .height(60.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Violet, Color(0xFF6857E8))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "PLAY",
                style = MaterialTheme.typography.labelLarge,
                color = Snow,
            )
        }
    }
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

private fun Color.darkenMini(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)
