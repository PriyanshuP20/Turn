package com.littlebridge.turn.presentation.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.achievement.Achievements
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import java.time.LocalDate

private const val MAX_ACHIEVEMENT_PREVIEW = 8

/**
 * "Your Journey" (task 6.8 — premium gamified stats):
 *   HERO  — animated journey ring, rank badge, daily insight
 *   DRIVE — daily streak with a 7-day momentum strip
 *   WORLDS — per-world progress bars with star tallies
 *   CRAFT — signature stats grid (turns, balance, perfect rate, endless)
 *   STYLE — thinking-style persona
 *   TROPHY — achievement medal strip into the full trophy case
 *
 * Every number counts up and every bar sweeps on entry — unless reduced
 * motion is on, where everything snaps to its final value.
 */
@Composable
fun StatsScreen(
    onBackClick: () -> Unit,
    onAchievementsClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val adsManager = remember { context.turnApp.adsManager }
    val viewModel: StatsViewModel =
        viewModel(
            factory = rememberStatsViewModelFactory(),
        )
    val state by viewModel.state.collectAsStateWithLifecycle()

    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // ── Top bar ─────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                val backCd = stringResource(R.string.cd_back)
                Surface(
                    shape = CircleShape,
                    color = NightElevated.copy(alpha = 0.72f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
                    modifier =
                        Modifier
                            .size(48.dp)
                            .semantics {
                                contentDescription = backCd
                                role = Role.Button
                            }
                            .pressScale(backInteraction, pressedScale = 0.9f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = stringResource(R.string.glyph_back),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Snow,
                            modifier =
                                Modifier.clickable(
                                    interactionSource = backInteraction,
                                    indication = null,
                                ) {
                                    soundManager.back()
                                    onBackClick()
                                },
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.stats_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Snow,
                    )
                    Text(
                        text = stringResource(R.string.stats_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                    )
                }
            }

            if (state.isLoading) {
                Spacer(modifier = Modifier.height(80.dp))
                Text(
                    text = stringResource(R.string.stats_loading),
                    style = MaterialTheme.typography.labelLarge,
                    color = Mist,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(120.dp))
                return@TurnBackground
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ── HERO: journey ring + rank ───────────────────────
            PremiumCard {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(132.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JourneyRing(
                            progress =
                                if (state.totalLevels > 0) {
                                    state.levelsSolved.toFloat() / state.totalLevels
                                } else {
                                    0f
                                },
                            modifier = Modifier.fillMaxSize(),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CountUpText(
                                target = state.levelsSolved,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Snow,
                            )
                            Text(
                                text = stringResource(R.string.stats_levels_suffix, state.totalLevels),
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.rank.emoji}  ${state.rank.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Mint,
                        )
                        Text(
                            text = state.rank.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.star_filled),
                                style = MaterialTheme.typography.titleMedium,
                                color = Gold,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            CountUpText(
                                target = state.totalStars,
                                style = MaterialTheme.typography.titleMedium,
                                color = Snow,
                            )
                            Text(
                                text = stringResource(R.string.stats_max_stars, state.maxStars),
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist,
                            )
                        }
                        Text(
                            text = stringResource(R.string.stats_insight, state.insight),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── DRIVE: streak + week momentum ───────────────────
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.stats_streak, state.streakCurrent),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (state.streakCurrent > 0) Gold else Snow,
                            )
                            Text(
                                text = stringResource(R.string.stats_best_streak, state.streakBest, state.dailiesPlayed),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.weekCompleted.forEachIndexed { index, done ->
                            val isToday = index == state.weekCompleted.lastIndex
                            Box(
                                modifier =
                                    Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                done -> Mint.copy(alpha = 0.9f)
                                                isToday -> OutlineSoft
                                                else -> OutlineSoft.copy(alpha = 0.4f)
                                            },
                                        )
                                        .then(
                                            if (isToday && !done) {
                                                Modifier.border(1.5.dp, Violet, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        ),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.stats_week_dailies),
                        style = MaterialTheme.typography.labelSmall,
                        color = Mist,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── WORLDS: per-world progress ──────────────────────
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    SectionLabel(stringResource(R.string.stats_world_progress))
                    Spacer(modifier = Modifier.height(6.dp))
                    state.worlds.forEachIndexed { index, world ->
                        if (index > 0) Spacer(modifier = Modifier.height(12.dp))
                        WorldProgressRow(world)
                    }
                    if (state.worldsCompleted > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = pluralStringResource(R.plurals.worlds_conquered, state.worldsCompleted, state.worldsCompleted),
                            style = MaterialTheme.typography.labelSmall,
                            color = Mint,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── CRAFT: signature stats grid ─────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    label = stringResource(R.string.stat_turns_taken),
                    modifier = Modifier.weight(1f),
                ) {
                    CountUpText(
                        target = state.totalTurns,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Snow,
                    )
                }
                StatTile(
                    label = stringResource(R.string.stat_endless_best),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.stat_endless_icon) + " ", style = MaterialTheme.typography.titleMedium)
                        CountUpText(
                            target = state.endlessBest,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Snow,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    label = stringResource(R.string.stat_perfect_rate),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CountUpText(
                            target = state.perfectRate,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Mint,
                        )
                        Text("%", style = MaterialTheme.typography.titleMedium, color = Mint)
                    }
                }
                StatTile(
                    label = stringResource(R.string.stat_avg_turns),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = state.averageTurns?.toString() ?: stringResource(R.string.stat_empty),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Snow,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.stat_rotation_balance),
                            style = MaterialTheme.typography.labelSmall,
                            color = Mist,
                        )
                        Text(
                            text =
                                state.rotationBalance?.let {
                                    stringResource(R.string.stat_rotation_balance_format, it, 100 - it)
                                } ?: stringResource(R.string.stat_empty),
                            style = MaterialTheme.typography.labelSmall,
                            color = Snow,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val balance = (state.rotationBalance ?: 0) / 100f
                    val animatedBalance by animateFraction(target = balance)
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(OutlineSoft.copy(alpha = 0.4f)),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(animatedBalance)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(Violet, Mint)),
                                    ),
                        )
                    }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(R.string.stat_clockwise), style = MaterialTheme.typography.labelSmall, color = Mist)
                        Text(stringResource(R.string.stat_counter), style = MaterialTheme.typography.labelSmall, color = Mist)
                    }
                }
            }

            if (adsManager.canShow(AdPlacement.STATS_BOTTOM)) {
                AdsBanner(placement = AdPlacement.STATS_BOTTOM)
            }
            Spacer(modifier = Modifier.height(14.dp))

            // ── STYLE: thinking persona ─────────────────────────
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    SectionLabel(stringResource(R.string.stats_puzzle_style))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${state.style.emoji}  ${state.style.title}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Mint,
                    )
                    Text(
                        text = state.style.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── TROPHY: achievements preview ────────────────────
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel(stringResource(R.string.stats_trophy_case))
                        Text(
                            text = "${state.unlockedAchievements} / ${state.totalAchievements}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Gold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val unlockedSet = state.unlockedIds
                    val preview = Achievements.ALL.take(MAX_ACHIEVEMENT_PREVIEW)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(preview) { achievement ->
                            val isUnlocked = achievement.id in unlockedSet
                            val isSecret = achievement.id in Achievements.SECRET_IDS
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(76.dp),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isUnlocked) {
                                                    Gold.copy(alpha = 0.14f)
                                                } else {
                                                    OutlineSoft.copy(alpha = 0.3f)
                                                },
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isUnlocked) Gold else OutlineSoft,
                                                shape = CircleShape,
                                            ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text =
                                            when {
                                                isUnlocked -> stringResource(R.string.achievement_unlocked_emoji)
                                                isSecret -> stringResource(R.string.achievement_secret_emoji)
                                                else -> stringResource(R.string.achievement_locked_emoji)
                                            },
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text =
                                        when {
                                            isUnlocked -> Achievements.reveal(achievement.id)!!.title
                                            isSecret -> stringResource(R.string.achievement_secret_placeholder)
                                            else -> achievement.title
                                        },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUnlocked) Snow else Mist,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val achievementsInteraction = rememberPressInteraction()
                    Text(
                        text = stringResource(R.string.stats_view_trophies),
                        style = MaterialTheme.typography.labelLarge,
                        color = Mint,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = achievementsInteraction,
                                    indication = null,
                                ) {
                                    soundManager.tap()
                                    onAchievementsClick()
                                }
                                .padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (adsManager.canShow(AdPlacement.STATS_BOTTOM)) {
                AdsBanner(placement = AdPlacement.STATS_BOTTOM)
            }
            Spacer(modifier = Modifier.height(14.dp))

            // ── SEED OF WEEK ────────────────────────────────────
            PremiumCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    SectionLabel(stringResource(R.string.stats_seed_of_week))
                    Spacer(modifier = Modifier.height(4.dp))
                    val weekSeed = LocalDate.now().let { it.toEpochDay() / 7 * 7 }
                    Text(
                        text = com.littlebridge.turn.domain.generate.SeedCodec.encode(weekSeed),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Mint,
                    )
                    Text(
                        text = stringResource(R.string.stats_seed_description),
                        style = MaterialTheme.typography.labelSmall,
                        color = Mist,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (adsManager.canShow(AdPlacement.STATS_BOTTOM)) {
                AdsBanner(placement = AdPlacement.STATS_BOTTOM)
            }
        }
    }
}

@Composable
private fun rememberStatsViewModelFactory(): androidx.lifecycle.ViewModelProvider.Factory {
    val context = LocalContext.current
    return remember {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return StatsViewModel(
                    progressRepository = ProgressRepository(context),
                    statsRepository = StatsRepository(context),
                    dailyRepository = DailyRepository(context),
                    endlessRepository = EndlessRepository(context),
                    achievementRepository = AchievementRepository(context),
                    levelRepository = LevelRepository(context),
                ) as T
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// ANIMATED PRIMITIVES — count-ups and sweeps that honor reduced motion
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun animateFraction(target: Float): State<Float> {
    val reducedMotion = LocalReducedMotion.current
    return animateFloatAsState(
        targetValue = target,
        animationSpec = if (reducedMotion) snap() else tween(900, easing = FastOutSlowInEasing),
        label = "fraction",
    )
}

@Composable
private fun CountUpText(
    target: Int,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    var shown by remember(target) { mutableIntStateOf(if (reducedMotion) target else 0) }
    if (!reducedMotion) {
        LaunchedEffect(target) {
            animate(
                initialValue = 0f,
                targetValue = target.toFloat(),
                animationSpec = tween(900, easing = FastOutSlowInEasing),
            ) { value, _ -> shown = value.toInt() }
        }
    }
    Text(
        text = "%,d".format(shown),
        style = style,
        color = color,
        modifier = modifier,
    )
}

/** Sweeping progress ring — the journey completion dial. */
@Composable
private fun JourneyRing(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val sweep by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else tween(1000, easing = FastOutSlowInEasing),
        label = "journeySweep",
    )
    androidx.compose.foundation.Canvas(modifier = modifier.aspectRatio(1f)) {
        val stroke = size.minDimension * 0.075f
        val inset = stroke
        val arcSize = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2)
        val track = OutlineSoft.copy(alpha = 0.35f)
        drawArc(
            color = track,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(Violet, Mint, Gold, Violet)),
            startAngle = -90f,
            sweepAngle = 360f * sweep,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// PRESENTATION PIECES
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun PremiumCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = NightElevated.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        content()
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Violet,
    )
}

@Composable
private fun WorldProgressRow(world: WorldProgress) {
    val reducedMotion = LocalReducedMotion.current
    val fraction = if (world.total > 0) world.solved.toFloat() / world.total else 0f
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = if (reducedMotion) snap() else tween(800, easing = FastOutSlowInEasing),
        label = "worldFill",
    )
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "WORLD %02d".format(world.index),
                style = MaterialTheme.typography.labelMedium,
                color = Snow,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${world.solved}/${world.total}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Mist,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "★ ${world.stars}/${world.maxStars}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(OutlineSoft.copy(alpha = 0.4f)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(animated)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (fraction >= 1f) {
                                Brush.horizontalGradient(listOf(Gold, Mint))
                            } else {
                                Brush.horizontalGradient(listOf(Violet, Mint))
                            },
                        ),
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = NightElevated.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
            content()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Mist,
            )
        }
    }
}
