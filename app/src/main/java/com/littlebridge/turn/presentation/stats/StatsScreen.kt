package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.ui.theme.JourneyTheme
import com.littlebridge.turn.ui.theme.maxContentWidth
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/**
 * "Your Journey" — premium light redesign:
 *   TOP BAR → HERO (level medal + rank + portal) → STREAK (flame) →
 *   WORLDS (hex badges) → STATS GRID → ROTATION RING →
 *   STYLE + TROPHY → SEED OF THE WEEK.
 *
 * Every number counts up and every bar sweeps on entry — unless reduced
 * motion is on, where everything snaps to its final value. All data comes
 * from [StatsViewModel]; ads, sounds and navigation behave exactly as before.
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

    JourneyBackdrop {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = JourneyTheme.screenHorizontalPadding)
                    .maxContentWidth(),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            JourneyTopBar(
                onBackClick = {
                    soundManager.back()
                    onBackClick()
                },
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (state.isLoading) {
                LoadingJourney()
            } else {
                JourneySections(
                    state = state,
                    showAd = adsManager.canShow(AdPlacement.STATS_BOTTOM),
                    onAchievementsClick = {
                        soundManager.tap()
                        onAchievementsClick()
                    },
                    onRingTap = { soundManager.tap() },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** All scrollable journey sections in order, with the banner ad slots. */
@Composable
private fun JourneySections(
    state: StatsUiState,
    showAd: Boolean,
    onAchievementsClick: () -> Unit,
    onRingTap: () -> Unit,
) {
    ExplorerProgressCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    StreakCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    WorldProgressCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    StatsGrid(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    RotationBalanceCard(state, onRingTap = onRingTap)
    if (showAd) {
        Spacer(modifier = Modifier.height(14.dp))
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PuzzleStyleCard(state, modifier = Modifier.weight(1.15f).fillMaxHeight())
        TrophyCaseCard(
            state = state,
            onViewAll = onAchievementsClick,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
    if (showAd) {
        Spacer(modifier = Modifier.height(14.dp))
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    SeedOfWeekCard()
    Spacer(modifier = Modifier.height(24.dp))
    if (showAd) {
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(12.dp))
}

/** Top bar: circular back button, centered title with sparkles, badge. */
@Composable
private fun JourneyTopBar(onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        BackButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart))
        TitleBlock(modifier = Modifier.align(Alignment.Center))
        DecorBadge(modifier = Modifier.align(Alignment.CenterEnd))
    }
}

/** Circular white back button. */
@Composable
private fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val backCd = stringResource(R.string.cd_back)
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, JourneyTheme.cardBorder),
        shadowElevation = 8.dp,
        modifier =
            modifier
                .size(46.dp)
                .semantics {
                    contentDescription = backCd
                    role = Role.Button
                }
                .pressScale(interaction, pressedScale = 0.9f),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = stringResource(R.string.glyph_back),
                style = JourneyTheme.rankTitle,
                color = JourneyTheme.textPrimary,
                modifier =
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    ),
            )
        }
    }
}

/** Centered title with flanking sparkles and the tagline. */
@Composable
private fun TitleBlock(modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Sparkle(tint = JourneyTheme.gold)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.stats_title),
                style = JourneyTheme.screenTitle,
                color = JourneyTheme.royalPurple,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Sparkle(tint = JourneyTheme.magenta)
        }
        Text(
            text = stringResource(R.string.stats_subtitle),
            style = JourneyTheme.screenSubtitle,
            color = JourneyTheme.textSecondary,
        )
    }
}

/** Decorative sparkle badge on the trailing edge of the top bar. */
@Composable
private fun DecorBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, JourneyTheme.cardBorder),
        shadowElevation = 8.dp,
        modifier = modifier.size(46.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Sparkle(tint = JourneyTheme.gold, size = 20.dp)
        }
    }
}

/** Small four-point sparkle icon. */
@Composable
private fun Sparkle(
    tint: Color,
    size: Dp = 13.dp,
) {
    Icon(
        painter = painterResource(R.drawable.ic_home_sparkle),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(size),
    )
}

/** Loading state — the stars are still being consulted. */
@Composable
private fun LoadingJourney() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 120.dp, bottom = 160.dp),
    ) {
        Text(
            text = stringResource(R.string.stats_loading),
            style = JourneyTheme.sectionTitle,
            color = JourneyTheme.textSecondary,
            textAlign = TextAlign.Center,
        )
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
