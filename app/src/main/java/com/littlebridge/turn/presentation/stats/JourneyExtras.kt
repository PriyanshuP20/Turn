package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.achievement.Achievements
import com.littlebridge.turn.ui.theme.JourneyTheme

/** STYLE — the player's thinking persona with a crystal orb. */
@Composable
fun PuzzleStyleCard(
    state: StatsUiState,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier =
            modifier
                .shadow(
                    14.dp,
                    shape,
                    ambientColor = JourneyTheme.violet.copy(alpha = 0.18f),
                    spotColor = JourneyTheme.violet.copy(alpha = 0.24f),
                ).clip(shape)
                .background(Brush.verticalGradient(listOf(JourneyTheme.styleSurface, Color.White)))
                .border(1.dp, JourneyTheme.styleBorder, shape),
    ) {
        CardGlowBackdrop(
            accentA = JourneyTheme.violet,
            accentB = JourneyTheme.magenta,
            modifier = Modifier.matchParentSize(),
        )
        Row(
            modifier = Modifier.fillMaxHeight().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(title = stringResource(R.string.stats_puzzle_style), tint = JourneyTheme.violet)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${state.style.emoji}  ${stringResource(state.style.titleRes)}",
                    style = JourneyTheme.rankTitle,
                    color = JourneyTheme.royalPurple,
                )
                Text(
                    text = stringResource(state.style.subtitleRes),
                    style = JourneyTheme.body,
                    color = JourneyTheme.textSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CrystalOrb(modifier = Modifier.size(62.dp))
        }
    }
}

/** TROPHY — achievement medal strip into the full trophy case. */
@Composable
fun TrophyCaseCard(
    state: StatsUiState,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier =
            modifier
                .shadow(
                    14.dp,
                    shape,
                    ambientColor = JourneyTheme.gold.copy(alpha = 0.20f),
                    spotColor = JourneyTheme.gold.copy(alpha = 0.26f),
                ).clip(shape)
                .background(Brush.verticalGradient(listOf(Color.White, JourneyTheme.cardBottom)))
                .border(1.dp, JourneyTheme.cardBorder, shape),
    ) {
        CardGlowBackdrop(
            accentA = JourneyTheme.gold,
            accentB = JourneyTheme.violet,
            modifier = Modifier.matchParentSize(),
        )
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionHeader(title = stringResource(R.string.stats_trophy_case), tint = JourneyTheme.gold)
                Text(
                    text = "${state.unlockedAchievements} / ${state.totalAchievements}",
                    style = JourneyTheme.label,
                    color = JourneyTheme.starGold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            val unlockedSet = state.unlockedIds
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Achievements.ALL.take(TROPHY_PREVIEW).forEach { achievement ->
                    val isUnlocked = achievement.id in unlockedSet
                    val isSecret = achievement.id in Achievements.SECRET_IDS
                    TrophyBadge(
                        unlocked = isUnlocked,
                        label =
                            when {
                                isUnlocked -> stringResource(Achievements.reveal(achievement.id)!!.titleRes)
                                isSecret -> stringResource(R.string.achievement_secret_placeholder)
                                else -> stringResource(achievement.titleRes)
                            },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(JourneyTheme.purpleButton)
                        .clickable(onClick = onViewAll)
                        .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.stats_view_trophies),
                    style = JourneyTheme.ribbon,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** One hexagonal medal: gold and glowing when earned, sealed violet when not. */
@Composable
private fun TrophyBadge(
    unlocked: Boolean,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .let {
                        if (unlocked) {
                            it.shadow(
                                8.dp,
                                HexShape,
                                ambientColor = JourneyTheme.gold.copy(alpha = 0.5f),
                                spotColor = JourneyTheme.gold.copy(alpha = 0.55f),
                            )
                        } else {
                            it
                        }
                    }.clip(HexShape)
                    .background(
                        if (unlocked) {
                            JourneyTheme.goldBrush
                        } else {
                            Brush.verticalGradient(listOf(JourneyTheme.trophyLocked, JourneyTheme.trophyLockedDeep))
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (unlocked) R.drawable.ic_stat_trophy else R.drawable.ic_set_lock),
                contentDescription = null,
                tint = if (unlocked) Color(0xFF8A5A12) else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = JourneyTheme.label,
            color = if (unlocked) JourneyTheme.textPrimary else JourneyTheme.textMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/** SEED OF THE WEEK — the shared weekly puzzle code with a sprout. */
@Composable
fun SeedOfWeekCard(modifier: Modifier = Modifier) {
    JourneyCard(modifier = modifier, glowA = JourneyTheme.emerald, glowB = JourneyTheme.cyan) {
        Row(
            modifier = Modifier.padding(JourneyTheme.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(title = stringResource(R.string.stats_seed_of_week), tint = JourneyTheme.emerald)
                Spacer(modifier = Modifier.height(4.dp))
                val weekSeed =
                    java.time.LocalDate
                        .now()
                        .let { it.toEpochDay() / 7 * 7 }
                Text(
                    text =
                        com.littlebridge.turn.domain.generate.SeedCodec
                            .encode(weekSeed),
                    style = JourneyTheme.seedCode,
                    color = JourneyTheme.seedGreen,
                )
                Text(
                    text = stringResource(R.string.stats_seed_description),
                    style = JourneyTheme.label,
                    color = JourneyTheme.textSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SproutArt(modifier = Modifier.size(64.dp))
        }
    }
}

/** Glowing crystal ball on a gold stand. */
@Composable
internal fun CrystalOrb(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.42f
        val r = w * 0.30f
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(JourneyTheme.violet.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(cx, cy),
                ),
            radius = w * 0.5f,
            center = Offset(cx, cy),
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(Color(0xFFB79CFF), Color(0xFF6C3FD8)),
                    center = Offset(cx - r * 0.3f, cy - r * 0.3f),
                    radius = r * 2.2f,
                ),
            radius = r,
            center = Offset(cx, cy),
        )
        drawCircle(Color.White.copy(alpha = 0.5f), r * 0.22f, Offset(cx - r * 0.35f, cy - r * 0.35f))
        // Gold stand.
        drawPath(
            path =
                Path().apply {
                    moveTo(cx - r * 0.72f, h * 0.76f)
                    lineTo(cx + r * 0.72f, h * 0.76f)
                    lineTo(cx + r * 0.5f, h * 0.94f)
                    lineTo(cx - r * 0.5f, h * 0.94f)
                    close()
                },
            brush = JourneyTheme.goldBrush,
        )
        drawSparkle(Offset(cx + r * 0.95f, cy - r * 0.85f), w * 0.07f, JourneyTheme.gold)
        drawSparkle(Offset(cx - r * 1.05f, cy + r * 0.3f), w * 0.055f, JourneyTheme.magenta)
    }
}

/** Little sprout in a terracotta pot. */
@Composable
internal fun SproutArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(JourneyTheme.emerald.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(cx, h * 0.5f),
                ),
            radius = w * 0.48f,
            center = Offset(cx, h * 0.5f),
        )
        // Stem.
        drawPath(
            path =
                Path().apply {
                    moveTo(cx, h * 0.62f)
                    quadraticTo(cx - w * 0.02f, h * 0.45f, cx, h * 0.30f)
                },
            color = JourneyTheme.seedGreen,
            style =
                Stroke(
                    width = w * 0.045f,
                    cap = StrokeCap.Round,
                ),
        )
        // Two leaves.
        drawLeafShape(Offset(cx, h * 0.34f), Offset(cx - w * 0.30f, h * 0.20f), w * 0.13f, JourneyTheme.emerald)
        drawLeafShape(Offset(cx, h * 0.34f), Offset(cx + w * 0.30f, h * 0.22f), w * 0.13f, JourneyTheme.seedGreen)
        // Pot.
        drawPath(
            path =
                Path().apply {
                    moveTo(cx - w * 0.26f, h * 0.64f)
                    lineTo(cx + w * 0.26f, h * 0.64f)
                    lineTo(cx + w * 0.19f, h * 0.92f)
                    lineTo(cx - w * 0.19f, h * 0.92f)
                    close()
                },
            brush = Brush.verticalGradient(listOf(Color(0xFFE89A6B), Color(0xFFC9713F)), startY = h * 0.64f, endY = h * 0.92f),
        )
        drawRoundRect(
            color = Color(0xFFE89A6B),
            topLeft = Offset(cx - w * 0.30f, h * 0.58f),
            size = Size(w * 0.60f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.05f),
        )
        drawSparkle(Offset(cx + w * 0.34f, h * 0.16f), w * 0.06f, JourneyTheme.gold)
    }
}

/** Teardrop leaf helper for the sprout art. */
private fun DrawScope.drawLeafShape(
    base: Offset,
    tip: Offset,
    width: Float,
    color: Color,
) {
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy)
    if (len <= 0f) return
    val px = -dy / len
    val py = dx / len
    drawPath(
        path =
            Path().apply {
                moveTo(base.x, base.y)
                quadraticTo(base.x + dx * 0.5f + px * width, base.y + dy * 0.5f + py * width, tip.x, tip.y)
                quadraticTo(base.x + dx * 0.5f - px * width, base.y + dy * 0.5f - py * width, base.x, base.y)
                close()
            },
        color = color,
    )
}

private const val TROPHY_PREVIEW = 5
