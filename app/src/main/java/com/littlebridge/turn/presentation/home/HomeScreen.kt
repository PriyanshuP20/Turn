package com.littlebridge.turn.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.MiloMascot
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Home screen ("storybook cream" redesign).
 *
 * Composition follows the reference art:
 *   LOGO + MASCOT → HERO BOARD → PRIMARY ACTION → PROGRESS →
 *   MODE CARDS → SECONDARY BAR → ADS → PREMIUM
 *
 * Every value is data-driven via [HomeViewModel]; the layout is responsive
 * and edge-to-edge. All prior behaviour is preserved: navigation callbacks,
 * tap sounds, the secret long-press on the TURN logo, the bottom banner ad
 * gate and the premium entitlement gate.
 */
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
    onPremiumClick: () -> Unit = {},
    viewModel: HomeViewModel =
        viewModel(
            factory =
                HomeViewModelFactory(
                    ProgressRepository(LocalContext.current),
                    LevelRepository(LocalContext.current),
                    SettingsRepository(LocalContext.current),
                    DailyRepository(LocalContext.current),
                ),
        ),
) {
    val context = LocalContext.current
    val soundManager = context.turnApp.soundManager
    val adsManager = remember { context.turnApp.adsManager }
    val secretRepository = remember { SecretRepository(context) }
    val scope = rememberCoroutineScope()
    var secretToast by remember { mutableStateOf<String?>(null) }
    val reducedMotion = LocalReducedMotion.current

    val secretUnlockedToast = stringResource(R.string.secret_world_unlocked_toast)
    val secretAlreadyKnownToast = stringResource(R.string.secret_already_known_toast)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // ── Entry animation ────────────────────────────────────────────
    val logoAnim = remember { Animatable(0f) }
    val boardAnim = remember { Animatable(0f) }
    val ctaAnim = remember { Animatable(0f) }
    val modesAnim = remember { Animatable(0f) }
    val secondaryAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            listOf(logoAnim, boardAnim, ctaAnim, modesAnim, secondaryAnim).forEach {
                it.snapTo(1f)
            }
            return@LaunchedEffect
        }
        logoAnim.animateTo(1f, tween(HomeTheme.ENTRY_LOGO_MS, easing = FastOutSlowInEasing))
        boardAnim.animateTo(1f, tween(HomeTheme.ENTRY_BOARD_MS, easing = FastOutSlowInEasing))
        delay(HomeTheme.ENTRY_STAGGER_MS.toLong())
        ctaAnim.animateTo(1f, tween(HomeTheme.ENTRY_CTA_MS, easing = FastOutSlowInEasing))
        delay(HomeTheme.ENTRY_STAGGER_MS.toLong())
        modesAnim.animateTo(1f, tween(HomeTheme.ENTRY_MODES_MS, easing = FastOutSlowInEasing))
        delay(HomeTheme.ENTRY_STAGGER_MS.toLong())
        secondaryAnim.animateTo(
            1f,
            tween(HomeTheme.ENTRY_SECONDARY_MS, easing = FastOutSlowInEasing),
        )
    }

    HomeBackdrop {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HomeTheme.horizontalPadding)
                    .padding(top = 20.dp, bottom = HomeTheme.bottomSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GameLogo(
                reducedMotion = reducedMotion,
                onSecretLongPress = {
                    scope.launch {
                        val newly = secretRepository.unlockSecret()
                        secretToast =
                            if (newly) {
                                soundManager.win()
                                secretUnlockedToast
                            } else {
                                secretAlreadyKnownToast
                            }
                    }
                },
                modifier =
                    Modifier.graphicsLayer {
                        alpha = logoAnim.value
                        translationY = (1f - logoAnim.value) * -12f
                    },
            )

            Spacer(modifier = Modifier.height(HomeTheme.heroTopSpacing))

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val boardSize =
                    (maxWidth * HomeTheme.heroBoardWidthFraction)
                        .coerceIn(HomeTheme.heroBoardMin, HomeTheme.heroBoardMax)
                HomeBoard(
                    size = boardSize,
                    onClick = {
                        soundManager.tap()
                        onPlayClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = boardAnim.value
                            scaleX = 0.94f + 0.06f * boardAnim.value
                            scaleY = 0.94f + 0.06f * boardAnim.value
                        },
                )
            }

            Spacer(modifier = Modifier.height(HomeTheme.ctaTopSpacing))

            PrimaryAction(
                state = state,
                onClick = {
                    soundManager.tap()
                    onPlayClick()
                },
                modifier =
                    Modifier.graphicsLayer {
                        alpha = ctaAnim.value
                        translationY = (1f - ctaAnim.value) * 12f
                    },
            )

            Spacer(modifier = Modifier.height(HomeTheme.modesTopSpacing))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HomeTheme.cardSpacing),
            ) {
                GameModeCard(
                    icon = HomeIconKind.LEVELS,
                    title = stringResource(R.string.home_levels_title),
                    subtitle = stringResource(R.string.home_levels_subtitle, state.completedLevels, state.totalLevels),
                    style =
                        ModeCardStyle(
                            skyTop = HomeTheme.levelsSkyTop,
                            skyBottom = HomeTheme.levelsSkyBottom,
                            iconTint = HomeTheme.levelsIconTint,
                            scenery = ModeScenery.HILLS,
                        ),
                    onClick = {
                        soundManager.tap()
                        onLevelsClick()
                    },
                    modifier =
                        Modifier.weight(1f).graphicsLayer {
                            alpha = modesAnim.value
                            translationY = (1f - modesAnim.value) * 14f
                        },
                )
                GameModeCard(
                    icon = HomeIconKind.DAILY,
                    title = stringResource(R.string.home_daily_title),
                    subtitle =
                        when {
                            state.dailyStreak > 0 -> stringResource(R.string.home_daily_streak_subtitle, state.dailyStreak)
                            state.dailyCompletedToday -> stringResource(R.string.home_daily_done_today)
                            else -> stringResource(R.string.home_daily_todays_puzzle)
                        },
                    style =
                        ModeCardStyle(
                            skyTop = HomeTheme.dailySkyTop,
                            skyBottom = HomeTheme.dailySkyBottom,
                            iconTint = if (state.dailyAvailable) HomeTheme.dailyIconTint else HomeTheme.meterFill,
                            scenery = ModeScenery.DESERT,
                        ),
                    onClick = {
                        soundManager.tap()
                        onDailyClick()
                    },
                    modifier =
                        Modifier.weight(1f).graphicsLayer {
                            alpha = modesAnim.value
                            translationY = (1f - modesAnim.value) * 14f
                        },
                )
                GameModeCard(
                    icon = HomeIconKind.ENDLESS,
                    title = stringResource(R.string.home_endless_title),
                    subtitle = stringResource(R.string.home_endless_subtitle),
                    style =
                        ModeCardStyle(
                            skyTop = HomeTheme.endlessSkyTop,
                            skyBottom = HomeTheme.endlessSkyBottom,
                            iconTint = HomeTheme.endlessIconTint,
                            scenery = ModeScenery.SPACE,
                        ),
                    onClick = {
                        soundManager.tap()
                        onEndlessClick()
                    },
                    modifier =
                        Modifier.weight(1f).graphicsLayer {
                            alpha = modesAnim.value
                            translationY = (1f - modesAnim.value) * 14f
                        },
                )
            }

            Spacer(modifier = Modifier.height(HomeTheme.secondaryTopSpacing))

            SecondaryBar(
                items =
                    listOf(
                        SecondaryItemSpec(
                            icon = HomeIconKind.CHARACTER,
                            label = stringResource(R.string.home_characters_label),
                            tint = HomeTheme.charactersTint,
                            onClick = {
                                soundManager.tap()
                                onCharactersClick()
                            },
                        ),
                        SecondaryItemSpec(
                            icon = HomeIconKind.CREATE,
                            label = stringResource(R.string.home_create_label),
                            tint = HomeTheme.createTint,
                            onClick = {
                                soundManager.tap()
                                onCreateClick()
                            },
                        ),
                        SecondaryItemSpec(
                            icon = HomeIconKind.STATS,
                            label = stringResource(R.string.home_stats_label),
                            tint = HomeTheme.statsTint,
                            onClick = {
                                soundManager.tap()
                                onStatsClick()
                            },
                        ),
                        SecondaryItemSpec(
                            icon = HomeIconKind.SETTINGS,
                            label = stringResource(R.string.home_settings_label),
                            tint = HomeTheme.settingsTint,
                            onClick = {
                                soundManager.tap()
                                onSettingsClick()
                            },
                        ),
                    ),
                modifier =
                    Modifier.graphicsLayer {
                        alpha = secondaryAnim.value
                        translationY = (1f - secondaryAnim.value) * 10f
                    },
            )

            if (adsManager.canShow(AdPlacement.HOME_BOTTOM)) {
                Spacer(modifier = Modifier.height(12.dp))
                AdsBanner(placement = AdPlacement.HOME_BOTTOM)
            }

            // Go Premium — only for free users.
            val monetizationManager = remember(context) { context.turnApp.monetizationManager }
            val entitlementType by monetizationManager.entitlementType.collectAsStateWithLifecycle(
                initialValue = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
            )
            if (entitlementType == com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE) {
                Spacer(modifier = Modifier.height(12.dp))
                PremiumCard(onClick = {
                    soundManager.tap()
                    onPremiumClick()
                })
            }
        }
    }

    LaunchedEffect(secretToast) {
        secretToast?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            secretToast = null
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// GAME LOGO
// ═══════════════════════════════════════════════════════════════════

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GameLogo(
    reducedMotion: Boolean,
    onSecretLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Milo bobs beside the wordmark — the world already feels inhabited.
    val mascotTransition = rememberAmbientTransition(enabled = !reducedMotion, label = "logoMascot")
    val mascotBreath =
        mascotTransition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
            label = "mascotBreath",
        )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            // The wordmark painted in the reference's rainbow — orange
            // blooming through pink and violet into open sky.
            Text(
                text = stringResource(R.string.app_name_logo),
                style =
                    HomeTheme.logo.copy(
                        brush = Brush.horizontalGradient(HomeTheme.logoColors),
                    ),
                modifier =
                    Modifier.combinedClickable(
                        onLongClick = onSecretLongPress,
                        onClick = {},
                    ),
            )
            Spacer(modifier = Modifier.width(10.dp))
            MiloMascot(
                breathPhase = mascotBreath,
                modifier = Modifier.size(width = 46.dp, height = 42.dp),
            )
        }
        Spacer(modifier = Modifier.height(HomeTheme.taglineTopPadding))
        Text(
            text = stringResource(R.string.home_tagline),
            style = HomeTheme.tagline,
            color = HomeTheme.textMuted,
            textAlign = TextAlign.Center,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// PRIMARY ACTION + PROGRESS
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun PrimaryAction(
    state: HomeUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .widthIn(min = HomeTheme.ctaWidthMin, max = HomeTheme.ctaWidthMax)
                    .height(HomeTheme.ctaHeight)
                    .pressScale(interaction)
                    .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(HomeTheme.ctaHeight / 2),
                color = HomeTheme.ctaBottom,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(
                                brush =
                                    Brush.horizontalGradient(
                                        colors =
                                            listOf(
                                                HomeTheme.ctaTop,
                                                HomeTheme.ctaMid,
                                                HomeTheme.ctaBottom,
                                            ),
                                    ),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 24.dp),
                    ) {
                        // Play glyph in a white disc — instantly readable.
                        Box(
                            modifier =
                                Modifier
                                    .size(30.dp)
                                    .background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            HomeIcon(
                                kind = HomeIconKind.PLAY,
                                tint = HomeTheme.ctaMid,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text =
                                if (state.hasProgress) {
                                    stringResource(R.string.home_cta_continue)
                                } else {
                                    stringResource(R.string.home_cta_start)
                                },
                            style = HomeTheme.ctaLabel,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(HomeTheme.progressTopSpacing))
        ProgressSummary(state = state)
    }
}

@Composable
private fun ProgressSummary(state: HomeUiState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (state.hasProgress) {
            Text(
                text = stringResource(R.string.home_progress_level_format, state.currentLevelNumber, state.currentWorldName),
                style = HomeTheme.progressPrimary,
                color = HomeTheme.progressText,
                textAlign = TextAlign.Center,
            )
            CampaignMeter(state = state)
        } else {
            Text(
                text = stringResource(R.string.home_progress_begin),
                style = HomeTheme.progressSecondary,
                color = HomeTheme.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CampaignMeter(state: HomeUiState) {
    val progress = state.campaignProgress
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(120.dp)
                    .height(5.dp)
                    .background(HomeTheme.meterTrack, RoundedCornerShape(3.dp)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progress)
                        .height(5.dp)
                        .background(HomeTheme.meterFill, RoundedCornerShape(3.dp)),
            )
        }
        Text(
            text = "${state.completedLevels}/${state.totalLevels}",
            style = HomeTheme.progressSecondary,
            color = HomeTheme.meterText,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// GAME MODE CARD
// ═══════════════════════════════════════════════════════════════════

/** The little storybook scene painted at the bottom of each mode card. */
private enum class ModeScenery { HILLS, DESERT, SPACE }

/** Visual identity of one mode card: sky gradient, icon hue and scenery. */
private data class ModeCardStyle(
    val skyTop: Color,
    val skyBottom: Color,
    val iconTint: Color,
    val scenery: ModeScenery,
)

@Composable
private fun GameModeCard(
    icon: HomeIconKind,
    title: String,
    subtitle: String,
    style: ModeCardStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = style.skyBottom,
        shadowElevation = 6.dp,
        modifier =
            modifier
                .height(HomeTheme.cardHeight)
                .pressScale(interaction, pressedScale = 0.98f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Flat storybook scenery — sky gradient plus a small landscape.
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawModeScenery(style.scenery, style.skyTop, style.skyBottom)
            }
            Column(
                modifier =
                    Modifier
                        .padding(HomeTheme.cardInnerPadding)
                        .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // White badge — every mode owns a hue.
                Box(
                    modifier =
                        Modifier
                            .size(HomeTheme.cardBadgeSize)
                            .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    HomeIcon(
                        kind = icon,
                        tint = style.iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = HomeTheme.cardTitle,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = subtitle,
                        style = HomeTheme.cardSubtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawModeScenery(
    scenery: ModeScenery,
    skyTop: Color,
    skyBottom: Color,
) {
    val w = size.width
    val h = size.height
    drawRect(brush = Brush.verticalGradient(listOf(skyTop, skyBottom)))
    when (scenery) {
        ModeScenery.HILLS -> drawHillScenery(w, h)
        ModeScenery.DESERT -> drawDesertScenery(w, h)
        ModeScenery.SPACE -> drawSpaceScenery(w, h)
    }
}

private fun DrawScope.drawHillScenery(
    w: Float,
    h: Float,
) {
    drawPath(
        path =
            Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.70f)
                quadraticTo(w * 0.30f, h * 0.50f, w * 0.55f, h * 0.72f)
                quadraticTo(w * 0.78f, h * 0.90f, w, h * 0.68f)
                lineTo(w, h)
                close()
            },
        color = Color(0xFF3E7A46).copy(alpha = 0.9f),
    )
    drawPath(
        path =
            Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.88f)
                quadraticTo(w * 0.45f, h * 0.72f, w, h * 0.86f)
                lineTo(w, h)
                close()
            },
        color = Color(0xFF2E5E38),
    )
}

private fun DrawScope.drawDesertScenery(
    w: Float,
    h: Float,
) {
    // Low sun.
    drawCircle(Color(0xFFFFE9B8).copy(alpha = 0.85f), w * 0.085f, Offset(w * 0.78f, h * 0.26f))
    // Dunes.
    drawPath(
        path =
            Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.80f)
                quadraticTo(w * 0.45f, h * 0.62f, w, h * 0.80f)
                lineTo(w, h)
                close()
            },
        color = Color(0xFFD9742F).copy(alpha = 0.9f),
    )
    drawPath(
        path =
            Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.92f)
                quadraticTo(w * 0.5f, h * 0.80f, w, h * 0.92f)
                lineTo(w, h)
                close()
            },
        color = Color(0xFFB85C22).copy(alpha = 0.9f),
    )
}

private fun DrawScope.drawSpaceScenery(
    w: Float,
    h: Float,
) {
    // Sparse stars.
    listOf(
        Offset(w * 0.18f, h * 0.20f),
        Offset(w * 0.44f, h * 0.14f),
        Offset(w * 0.66f, h * 0.30f),
        Offset(w * 0.86f, h * 0.16f),
        Offset(w * 0.24f, h * 0.44f),
    ).forEachIndexed { index, c ->
        drawCircle(Color.White.copy(alpha = 0.7f), w * 0.014f, c)
    }
    // Ringed planet resting in the corner, clear of the label.
    val planet = Offset(w * 0.82f, h * 0.88f)
    drawCircle(Color(0xFFC9A0E8), w * 0.10f, planet)
    drawCircle(
        Color(0xFF8A56C8),
        w * 0.10f,
        planet,
        style = Stroke(width = w * 0.012f),
    )
    drawOval(
        color = Color(0xFFE8D0F8).copy(alpha = 0.9f),
        topLeft = Offset(planet.x - w * 0.16f, planet.y - w * 0.035f),
        size = androidx.compose.ui.geometry.Size(w * 0.32f, w * 0.06f),
        style = Stroke(width = w * 0.010f),
    )
}

// ═══════════════════════════════════════════════════════════════════
// SECONDARY BAR
// ═══════════════════════════════════════════════════════════════════

private data class SecondaryItemSpec(
    val icon: HomeIconKind,
    val label: String,
    val tint: Color,
    val onClick: () -> Unit,
)

@Composable
private fun SecondaryBar(
    items: List<SecondaryItemSpec>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = HomeTheme.barSurface,
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = HomeTheme.barVerticalPadding),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top,
        ) {
            items.forEach { item -> SecondaryAction(item = item) }
        }
    }
}

@Composable
private fun SecondaryAction(
    item: SecondaryItemSpec,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Column(
        modifier =
            modifier
                .widthIn(min = 64.dp)
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HomeTheme.secondarySpacing),
    ) {
        HomeIcon(
            kind = item.icon,
            tint = item.tint,
            modifier = Modifier.size(HomeTheme.secondaryIconSize),
        )
        Text(
            text = item.label,
            style = HomeTheme.secondaryLabel,
            color = HomeTheme.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// PREMIUM CARD
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun PremiumCard(onClick: () -> Unit) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = HomeTheme.premiumSurface,
        shadowElevation = 3.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction, pressedScale = 0.98f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Crown medallion.
            Box(
                modifier =
                    Modifier
                        .size(42.dp)
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    listOf(HomeTheme.premiumCrownTop, HomeTheme.premiumCrownBottom),
                                ),
                            shape = CircleShape,
                        ),
            contentAlignment = Alignment.Center,
            ) {
                HomeIcon(
                    kind = HomeIconKind.CROWN,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.premium_title),
                    style = HomeTheme.premiumTitleStyle,
                    color = HomeTheme.premiumTitle,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.home_premium_subtitle),
                    style = HomeTheme.premiumBodyStyle,
                    color = HomeTheme.premiumBody,
                    maxLines = 2,
                )
            }
            // Upgrade pill.
            UpgradePill()
        }
    }
}

@Composable
private fun UpgradePill() {
    Box(
        modifier =
            Modifier
                .background(
                    brush =
                        Brush.verticalGradient(
                            listOf(HomeTheme.premiumUpgradeTop, HomeTheme.premiumUpgradeBottom),
                        ),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HomeIcon(
                kind = HomeIconKind.CROWN,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(R.string.home_premium_upgrade),
                style = HomeTheme.premiumUpgradeStyle,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}
