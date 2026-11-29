package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.JourneyTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolves a pure [JourneyInsight] into the current locale's sentence.
 * `stringResource` takes a vararg, so argument arity is dispatched explicitly
 * rather than spreading an array. Journey insights use at most one value.
 */
@Composable
internal fun localizedInsight(insight: JourneyInsight): String {
    val args = insight.args
    return when (args.size) {
        0 -> stringResource(insight.textRes)
        1 -> stringResource(insight.textRes, args[0])
        2 -> stringResource(insight.textRes, args[0], args[1])
        3 -> stringResource(insight.textRes, args[0], args[1], args[2])
        else -> error("Journey insight ${insight.textRes} has ${args.size} args; at most 3 are supported")
    }
}

/** HERO — level medallion, rank title, star tally, progress bar, portal art. */
@Composable
fun ExplorerProgressCard(state: StatsUiState) {
    val currentWorld = state.worlds.firstOrNull { it.solved < it.total } ?: state.worlds.lastOrNull()
    JourneyCard(glowA = JourneyTheme.violet, glowB = JourneyTheme.gold) {
        Column(modifier = Modifier.padding(JourneyTheme.cardPadding)) {
            // Rank title spans the full card width — single-word ranks
            // (EXPLORER, PATHFINDER, …) can never mid-word-wrap on narrow
            // screens, in any locale.
            Text(
                text = "${state.rank.emoji}  ${stringResource(state.rank.titleRes)}",
                style = JourneyTheme.rankTitle,
                color = JourneyTheme.royalPurple,
            )
            Text(
                text = stringResource(state.rank.subtitleRes),
                style = JourneyTheme.body,
                color = JourneyTheme.textSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelMedal(
                    levelsSolved = state.levelsSolved,
                    ribbon = stringResource(R.string.stats_ribbon_format, state.levelsSolved, state.totalLevels),
                    modifier = Modifier.size(width = 80.dp, height = 100.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "★", style = JourneyTheme.statNumber, color = JourneyTheme.starGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        CountUpText(target = state.totalStars, style = JourneyTheme.statNumber, color = JourneyTheme.textPrimary)
                        Text(
                            text = stringResource(R.string.stats_max_stars, state.maxStars),
                            style = JourneyTheme.label,
                            color = JourneyTheme.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "●", style = JourneyTheme.statNumber, color = JourneyTheme.starGold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        CountUpText(target = state.totalCoins, style = JourneyTheme.statNumber, color = JourneyTheme.textPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.journey_stats_coins_collected),
                            style = JourneyTheme.label,
                            color = JourneyTheme.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    JourneyProgressBar(
                        fraction = if (state.totalLevels > 0) state.levelsSolved.toFloat() / state.totalLevels else 0f,
                        fill = JourneyTheme.progressBrush,
                        track = JourneyTheme.heroTrack,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.stats_insight, localizedInsight(state.insight)),
                        style = JourneyTheme.label,
                        color = JourneyTheme.textSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                PortalArt(
                    worldIndex = currentWorld?.index ?: 0,
                    modifier = Modifier.size(width = 60.dp, height = 84.dp),
                )
            }
        }
    }
}

/** Ornate level medallion: gold ring, violet disc, laurel and ribbon. */
@Composable
internal fun LevelMedal(
    levelsSolved: Int,
    ribbon: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawMedal(size)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(18.dp))
            CountUpText(target = levelsSolved, style = JourneyTheme.medalNumber, color = Color.White)
            Text(
                text = stringResource(R.string.stats_level_label),
                style = JourneyTheme.ribbon,
                color = Color.White.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = JourneyTheme.ribbonPurple,
                modifier = Modifier.shadow(4.dp, RoundedCornerShape(6.dp)),
            ) {
                Text(
                    text = ribbon,
                    style = JourneyTheme.ribbon,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
    }
}

/** Gold ring + violet disc + laurel wreath, drawn in one static pass. */
private fun DrawScope.drawMedal(size: Size) {
    val cx = size.width / 2f
    val cy = size.height * 0.42f
    val disc = size.minDimension * 0.34f

    // Soft lilac bloom behind the medal.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(JourneyTheme.glowLilac.copy(alpha = 0.6f), Color.Transparent),
                center = Offset(cx, cy),
            ),
        radius = size.minDimension * 0.52f,
        center = Offset(cx, cy),
    )

    // Laurel wreath — small gold leaves along the lower rim.
    for (i in 0..3) {
        val deg = 25f + i * 22f
        for (angleDeg in listOf(deg, 180f - deg)) {
            val rad = Math.toRadians(angleDeg.toDouble())
            val lx = cx + cos(rad).toFloat() * disc * 1.08f
            val ly = cy + sin(rad).toFloat() * disc * 1.06f
            rotate(degrees = angleDeg + 90f, pivot = Offset(lx, ly)) {
                drawOval(
                    color = JourneyTheme.medalRingBottom,
                    topLeft = Offset(lx - disc * 0.09f, ly - disc * 0.17f),
                    size = Size(disc * 0.18f, disc * 0.36f),
                )
            }
        }
    }

    // Gold ring.
    drawCircle(
        brush =
            Brush.sweepGradient(
                listOf(JourneyTheme.medalRingTop, JourneyTheme.medalRingBottom, JourneyTheme.medalRingTop),
            ),
        radius = disc,
        center = Offset(cx, cy),
        style = Stroke(width = disc * 0.16f),
    )

    // Violet disc with a top-lit radial gradient.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(JourneyTheme.medalDiscTop, JourneyTheme.medalDiscBottom),
                center = Offset(cx - disc * 0.3f, cy - disc * 0.35f),
                radius = disc * 2.1f,
            ),
        radius = disc * 0.92f,
        center = Offset(cx, cy),
    )

    // Specular highlight.
    drawCircle(
        Color.White.copy(alpha = 0.28f),
        radius = disc * 0.22f,
        center = Offset(cx - disc * 0.32f, cy - disc * 0.32f),
    )
}

/** Painted world art framed as a magical portal. */
@Composable
internal fun PortalArt(
    worldIndex: Int,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
    Box(
        modifier =
            modifier
                .shadow(
                    10.dp,
                    shape,
                    ambientColor = JourneyTheme.royalPurple.copy(alpha = 0.25f),
                    spotColor = JourneyTheme.violet.copy(alpha = 0.3f),
                ).border(1.5.dp, Color.White.copy(alpha = 0.9f), shape)
                .clip(shape),
    ) {
        Image(
            painter = painterResource(journeyWorldArt(worldIndex)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                JourneyTheme.royalPurple.copy(alpha = 0.30f),
                            ),
                        ),
                    ),
        )
    }
}
