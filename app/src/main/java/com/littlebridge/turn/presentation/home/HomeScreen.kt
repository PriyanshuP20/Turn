package com.littlebridge.turn.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.littlebridge.turn.ui.theme.CharacterGlow
import com.littlebridge.turn.ui.theme.CreateGlow
import com.littlebridge.turn.ui.theme.GameGradient
import com.littlebridge.turn.ui.theme.GameGradients
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.HomeSunsetTheme
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.IconBadge
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.MiloMascot
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.StatsGlow
import com.littlebridge.turn.ui.theme.StatsTop
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Premium home screen (doc: "Home Screen Revamp").
 *
 * Composition establishes a clear hierarchy:
 *   GAME IDENTITY → PLAY → PROGRESS → MODES → SECONDARY FEATURES
 *
 * Every value is data-driven via [HomeViewModel]; the layout is responsive
 * and edge-to-edge (handled by [TurnBackground]). The hero board
 * communicates the rotation mechanic before a single tap, and a long-press
 * on the TURN logo still unlocks the secret world.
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

    // ── Entry animation (doc §27) ──────────────────────────────────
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

    TurnBackground(palette = HomeSunsetTheme, hills = true) {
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

            Spacer(modifier = Modifier.height(HomeTheme.dividerTopSpacing))
            HomeDivider(
                modifier =
                    Modifier.graphicsLayer {
                        alpha = modesAnim.value * HomeTheme.dividerAlpha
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
                    gradient = GameGradients.Play,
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
                    accent = if (state.dailyAvailable) HomeTheme.accent else HomeTheme.accentMint,
                    gradient = GameGradients.Daily,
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
                    gradient = GameGradients.Endless,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top,
            ) {
                SecondaryAction(
                    icon = HomeIconKind.CHARACTER,
                    label = stringResource(R.string.home_characters_label),
                    tint = CharacterGlow,
                    onClick = {
                        soundManager.tap()
                        onCharactersClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = secondaryAnim.value
                            translationY = (1f - secondaryAnim.value) * 10f
                        },
                )
                SecondaryAction(
                    icon = HomeIconKind.CREATE,
                    label = stringResource(R.string.home_create_label),
                    tint = CreateGlow,
                    onClick = {
                        soundManager.tap()
                        onCreateClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = secondaryAnim.value
                            translationY = (1f - secondaryAnim.value) * 10f
                        },
                )
                SecondaryAction(
                    icon = HomeIconKind.STATS,
                    label = stringResource(R.string.home_stats_label),
                    tint = StatsGlow,
                    onClick = {
                        soundManager.tap()
                        onStatsClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = secondaryAnim.value
                            translationY = (1f - secondaryAnim.value) * 10f
                        },
                )
                SecondaryAction(
                    icon = HomeIconKind.SETTINGS,
                    label = stringResource(R.string.home_settings_label),
                    onClick = {
                        soundManager.tap()
                        onSettingsClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = secondaryAnim.value
                            translationY = (1f - secondaryAnim.value) * 10f
                        },
                )
            }

            if (adsManager.canShow(AdPlacement.HOME_BOTTOM)) {
                AdsBanner(placement = AdPlacement.HOME_BOTTOM)
            }

            // Go Premium button — only for free users
            val monetizationManager = remember(context) { context.turnApp.monetizationManager }
            val entitlementType by monetizationManager.entitlementType.collectAsStateWithLifecycle(
                initialValue = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
            )
            if (entitlementType == com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE) {
                Spacer(modifier = Modifier.height(12.dp))
                PremiumPillButton(onClick = {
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
// PREMIUM PILL BUTTON
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun PremiumPillButton(onClick: () -> Unit) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Gold.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
        modifier = Modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "✨", fontSize = 16.sp)
            Text(
                text = "Go Premium",
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
                fontWeight = FontWeight.Bold,
            )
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
            // The wordmark painted in the game's signature gradient — the
            // identity color of "play".
            Text(
                text = stringResource(R.string.app_name_logo),
                style =
                    HomeTheme.logo.copy(
                        brush =
                            Brush.verticalGradient(
                                listOf(PlayTop, PlayBottom, StatsTop),
                            ),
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
// HERO PUZZLE BOARD
// ═══════════════════════════════════════════════════════════════════

/**
 * The hero element of the home screen (doc §6–10). A miniature puzzle
 * board — the world the player rotates. Idle motion is a smooth, calm
 * auto-rotation: the board turns 90° (the game's actual mechanic), rests,
 * then turns again in a continuous loop. This communicates "this world
 * rotates" without any separate icon or arrow.
 */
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
    val pressed by interaction.collectIsPressedAsState()
    val brightness by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = tween(GameMotion.IMPACT_MS, easing = LinearEasing),
        label = "ctaBrightness",
    )

    // Subtle glow breathing — draws the eye to the primary action. Paused
    // entirely while the app is not RESUMED (perf task 1.5b); reduced motion
    // holds a calm static halo instead of pulsing.
    val reducedMotion = LocalReducedMotion.current
    val glowTransition = rememberAmbientTransition(enabled = !reducedMotion, label = "ctaGlow")
    val glowAlphaState =
        glowTransition?.animateFloat(
            initialValue = 0.18f,
            targetValue = 0.42f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(HomeTheme.CTA_PULSE_MS, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "glowAlpha",
        )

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
            // Glow halo behind the button. Paint + shader are cached and
            // rebuilt only when the canvas size changes (perf task 1.3) —
            // previously allocated on every draw pass.
            var glowSize by remember { mutableStateOf(android.util.Size(0, 0)) }
            val glowPaint =
                remember(glowSize) {
                    if (glowSize.width == 0) {
                        null
                    } else {
                        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            shader =
                                android.graphics.RadialGradient(
                                    glowSize.width / 2f, glowSize.height / 2f, glowSize.width * 0.55f,
                                    intArrayOf(
                                        HomeTheme.ctaGlow.toArgb(),
                                        Color.Transparent.toArgb(),
                                    ),
                                    floatArrayOf(0f, 1f),
                                    android.graphics.Shader.TileMode.CLAMP,
                                )
                        }
                    }
                }
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(HomeTheme.ctaHeight + 24.dp)
                        .onSizeChanged { glowSize = android.util.Size(it.width, it.height) }
                        .graphicsLayer { alpha = glowAlphaState?.value ?: 0.30f },
            ) {
                glowPaint?.let { paint ->
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawCircle(
                            size.width / 2f,
                            size.height / 2f,
                            size.width * 0.55f,
                            paint,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(HomeTheme.ctaHeight / 2),
                color = HomeTheme.ctaGradientBottom,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = brightness }
                            .background(
                                brush =
                                    Brush.horizontalGradient(
                                        colors =
                                            listOf(
                                                HomeTheme.ctaGradientTop,
                                                HomeTheme.ctaGradientMid,
                                                HomeTheme.ctaGradientBottom,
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
                        // Play glyph in a bright disc — instantly readable.
                        Box(
                            modifier =
                                Modifier
                                    .size(30.dp)
                                    .background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            HomeIcon(
                                kind = HomeIconKind.PLAY,
                                tint = HomeTheme.ctaGradientMid,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text =
                                if (state.hasProgress) {
                                    stringResource(
                                        R.string.home_cta_continue,
                                    )
                                } else {
                                    stringResource(R.string.home_cta_start)
                                },
                            style = HomeTheme.ctaLabel,
                            color = HomeTheme.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
            // Subtle top highlight line.
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp)
                        .background(HomeTheme.ctaHighlight.copy(alpha = 0.30f)),
            )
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
                color = HomeTheme.textSecondary,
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
                    .height(4.dp)
                    .background(HomeTheme.cardBorder, RoundedCornerShape(2.dp)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progress)
                        .height(4.dp)
                        .background(HomeTheme.accent, RoundedCornerShape(2.dp)),
            )
        }
        Text(
            text = "${state.completedLevels}/${state.totalLevels}",
            style = HomeTheme.progressSecondary,
            color = HomeTheme.textMuted,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// DIVIDER
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun HomeDivider(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(0.9f)
                    .height(1.dp)
                    .background(
                        brush =
                            Brush.horizontalGradient(
                                colors =
                                    listOf(
                                        Color.Transparent,
                                        HomeTheme.cardBorder,
                                        Color.Transparent,
                                    ),
                            ),
                    ),
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// GAME MODE CARD
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun GameModeCard(
    icon: HomeIconKind,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = HomeTheme.accent,
    gradient: GameGradient = GameGradients.Play,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = HomeTheme.cardSurface,
        shadowElevation = 6.dp,
        modifier =
            modifier
                .height(HomeTheme.cardHeight)
                .pressScale(interaction, pressedScale = 0.98f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Column(
            modifier =
                Modifier
                    .padding(HomeTheme.cardInnerPadding)
                    .fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Icon in its own gradient badge — every mode owns a color.
            IconBadge(
                gradient = gradient,
                size = 34.dp,
            ) {
                HomeIcon(
                    kind = icon,
                    tint = gradient.top,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = HomeTheme.cardTitle,
                    color = HomeTheme.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = HomeTheme.cardSubtitle,
                    color = HomeTheme.textSecondary,
                    maxLines = 2,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// SECONDARY ACTION
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SecondaryAction(
    icon: HomeIconKind,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = HomeTheme.textSecondary,
) {
    val interaction = rememberPressInteraction()
    Column(
        modifier =
            modifier
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HomeTheme.secondarySpacing),
    ) {
        HomeIcon(
            kind = icon,
            tint = tint,
            modifier = Modifier.size(HomeTheme.secondaryIconSize),
            strokeWidth = 2.dp,
        )
        Text(
            text = label,
            style = HomeTheme.secondaryLabel,
            color = HomeTheme.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
