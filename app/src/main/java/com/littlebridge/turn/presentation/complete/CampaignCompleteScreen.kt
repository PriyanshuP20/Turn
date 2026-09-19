package com.littlebridge.turn.presentation.complete

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Night
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val ConfettiColors =
    listOf(Gold, Mint, Violet, Color(0xFFFF8BD4), Color(0xFF9D7BFF), Color(0xFFFFD76A))

private class ConfettiBit(
    val x: Float,
    val speed: Float,
    val phase: Float,
    val size: Float,
    val color: Color,
    val sway: Float,
)

/**
 * Campaign-completion screen — the celebration a player sees after solving
 * the last campaign level (world 10, level 100).  Confetti, trophy, stats
 * and two onward doors: Endless mode or the Journey map.
 */
@Composable
fun CampaignCompleteScreen(
    onEndless: () -> Unit,
    onJourney: () -> Unit,
) {
    val context = LocalContext.current
    val progress = remember { context.turnApp.progressRepository }
    val levelsDone by progress.totalLevelsCompleted.collectAsState(initial = 0)
    val stars by progress.totalStars.collectAsState(initial = 0)
    val perfect by progress.perfectLevels.collectAsState(initial = 0)
    val reducedMotion = LocalReducedMotion.current

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF241447), Night, Color(0xFF1A0F2E)),
                    ),
                )
                .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        ConfettiField(reducedMotion)

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Trophy in a glowing gold disc.
            val transition = rememberInfiniteTransition(label = "trophy")
            val halo by transition.animateFloat(
                initialValue = 0.5f,
                targetValue = 0.9f,
                animationSpec =
                    infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "halo",
            )
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier =
                        Modifier
                            .size(150.dp)
                            .graphicsLayer { alpha = if (reducedMotion) 0.5f else halo }
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.22f)),
                )
                Box(
                    modifier =
                        Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFE08A), Color(0xFFE8A02E)),
                                ),
                            )
                            .border(3.dp, Color(0xFFFFF3C4), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_stat_trophy),
                        contentDescription = null,
                        tint = Color(0xFF6B4409),
                        modifier = Modifier.size(52.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.complete_title),
                color = Gold,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.complete_subtitle),
                color = Mist,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Stat chips.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatChip(label = stringResource(R.string.complete_stat_levels), value = "$levelsDone/100", modifier = Modifier.weight(1f))
                StatChip(label = stringResource(R.string.complete_stat_stars), value = "$stars/300", modifier = Modifier.weight(1f))
                StatChip(label = stringResource(R.string.complete_stat_perfect), value = "$perfect", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(38.dp))

            // Gold CTA into endless — the post-campaign mode.
            Surface(
                onClick = onEndless,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(2.dp, Color(0xFFFFF3C4)),
                modifier = Modifier.fillMaxWidth().height(58.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFE9A8), Color(0xFFFFD159), Color(0xFFE89A1F)),
                                ),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.complete_endless),
                        color = Color(0xFF6B4409),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = onJourney,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, Mist.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(R.string.complete_map),
                        color = Snow,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightElevated.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = value, color = Snow, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, color = Mist, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Falling confetti particles across the whole screen. */
@Composable
private fun ConfettiField(reducedMotion: Boolean) {
    val bits =
        remember {
            List(70) {
                ConfettiBit(
                    x = Random.nextFloat(),
                    speed = 0.25f + Random.nextFloat() * 0.75f,
                    phase = Random.nextFloat(),
                    size = 5f + Random.nextFloat() * 9f,
                    color = ConfettiColors[it % ConfettiColors.size],
                    sway = 10f + Random.nextFloat() * 30f,
                )
            }
        }
    val transition = rememberInfiniteTransition(label = "confetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Restart),
        label = "fall",
    )
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        bits.forEach { bit ->
            // Reduced-motion: pin the field at a static scatter — still
            // festive, just not moving.
            val cycle = if (reducedMotion) bit.phase else (t * bit.speed + bit.phase) % 1f
            val x = bit.x * size.width + sin(cycle * 2 * PI.toFloat()) * bit.sway
            val y = cycle * (size.height + 60f) - 30f
            drawCircle(
                color = bit.color.copy(alpha = if (reducedMotion) 0.5f else 0.9f),
                radius = bit.size / 2f,
                center = Offset(if (reducedMotion) bit.x * size.width else x, y),
            )
        }
    }
}
