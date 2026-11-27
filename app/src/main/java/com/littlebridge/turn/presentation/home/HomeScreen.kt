package com.littlebridge.turn.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.HomeBackdrop
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.MiloMascot
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.launch

/**
 * Home screen ("storybook cream" redesign).
 *
 * Composition follows the reference art:
 *   LOGO + MASCOT → HERO BOARD → PRIMARY ACTION → PROGRESS →
 *   MODE CARDS → SECONDARY BAR → ADS → PREMIUM
 *
 * No-scroll responsive budget: the whole screen always fits the available
 * window (insets already excluded by [HomeBackdrop]). Gaps compress first,
 * then the hero board, then cards / bottom nav; typography only minimally
 * and last. The CTA never drops below 48.dp, the banner keeps its fixed
 * height, and the premium card is always fully visible.
 *
 * Every value is data-driven via [HomeViewModel]; all prior behaviour is
 * preserved: navigation callbacks, tap sounds, the secret long-press on the
 * TURN logo, the bottom banner ad gate and the premium entitlement gate.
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
    onProfileClick: () -> Unit = {},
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
    val authState by context.turnApp.authRepository.state.collectAsStateWithLifecycle()
    val profileInitial: String? =
        remember(authState) {
            when (val s = authState) {
                is AuthState.Google -> (s.displayName?.takeIf { it.isNotBlank() } ?: s.email)?.firstOrNull()?.uppercase()
                else -> null
            }
        }
    val profilePhotoUrl: String? =
        remember(authState) {
            (authState as? AuthState.Google)?.photoUrl
        }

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
        // Every section enters together — the options must never wait on a
        // sequential stagger before becoming visible.
        listOf(logoAnim, boardAnim, ctaAnim, modesAnim, secondaryAnim).forEach {
            launch { it.animateTo(1f, tween(HomeTheme.ENTRY_BOARD_MS, easing = FastOutSlowInEasing)) }
        }
    }

    // Reactive ad gate: canShow() depends on Remote Config + consent + premium
    // which all settle async after first composition. Collect them as state so
    // the banner appears once eligibility flips to ALLOWED instead of being
    // frozen at the first-composition value.
    val adsConfig by adsManager.config.collectAsStateWithLifecycle()
    val isPremiumAd by adsManager.entitlementRepository.isPremium.collectAsStateWithLifecycle(initialValue = false)
    val consentGathered by adsManager.consentManager().consentGathered.collectAsStateWithLifecycle(initialValue = false)
    val canRequestPersonalized by adsManager.consentManager().canRequestPersonalizedAds.collectAsStateWithLifecycle(
        initialValue = false,
    )
    val canShowHomeAd =
        remember(adsConfig, isPremiumAd, consentGathered, canRequestPersonalized) {
            adsManager.canShow(AdPlacement.HOME_BOTTOM)
        }

    // Go Premium gate — hoisted so the layout budget knows whether the
    // premium slot (and its spacer) occupies vertical space.
    val monetizationManager = remember(context) { context.turnApp.monetizationManager }
    val entitlementType by monetizationManager.entitlementType.collectAsStateWithLifecycle(
        initialValue = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
    )
    val showPremium = entitlementType == com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE

    // Photo background: resolved by name so the app builds before the art
    // file lands (res/drawable-nodpi/home_bg.jpg). 0 → cream fallback.
    val homeBgId =
        remember {
            context.resources.getIdentifier("home_bg", "drawable", context.packageName)
        }
    val onPhotoBg = homeBgId != 0

    HomeBackdrop(artId = homeBgId) {
        // The fixed vertical budget: maxHeight/maxWidth already exclude the
        // status bar, navigation bar, cutouts and gesture insets via
        // HomeBackdrop's safeDrawing padding — never physical-device consts.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val layout = homeLayout(availableHeight = maxHeight)
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = HomeTheme.horizontalPadding)
                        .padding(top = layout.topPadding, bottom = layout.bottomPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top row: profile entry on the left, premium owns the right.
                // The row nudges everything below it down a little.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileButton(
                        initial = profileInitial,
                        photoUrl = profilePhotoUrl,
                        onClick = {
                            soundManager.tap()
                            onProfileClick()
                        },
                    )
                    if (showPremium) {
                        PremiumPillButton(onClick = {
                            soundManager.tap()
                            onPremiumClick()
                        })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                GameLogo(
                    layout = layout,
                    onPhoto = onPhotoBg,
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

                Spacer(modifier = Modifier.height(layout.heroGap))

                // Primary compression target: the only weighted slot, so it
                // absorbs every leftover/squeezed pixel. Square by
                // construction; capped by the slot so it can never overflow.
                BoxWithConstraints(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val desired =
                        (maxWidth * HomeTheme.heroBoardWidthFraction)
                            .coerceIn(layout.boardMin, layout.boardMax)
                    HomeBoard(
                        size = minOf(desired, maxHeight),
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

                Spacer(modifier = Modifier.height(layout.ctaGap))

                PrimaryAction(
                    state = state,
                    layout = layout,
                    onPhoto = onPhotoBg,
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

                Spacer(modifier = Modifier.height(layout.modesGap))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HomeTheme.cardSpacing),
                ) {
                    GameModeCard(
                        icon = HomeIconKind.LEVELS,
                        layout = layout,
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
                        layout = layout,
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
                        layout = layout,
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

                Spacer(modifier = Modifier.height(layout.secondaryGap))

                // Banner sits above the navigation bar. Slides in with fade
                // + expand once eligibility settles — the weighted hero board
                // above absorbs the growth smoothly, no layout pop.
                AnimatedVisibility(
                    visible = canShowHomeAd,
                    enter = fadeIn(tween(400)) + expandVertically(tween(400)),
                    exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AdsBanner(placement = AdPlacement.HOME_BOTTOM)
                        Spacer(modifier = Modifier.height(layout.footerGap))
                    }
                }

                SecondaryBar(
                    layout = layout,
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
    layout: HomeLayout,
    onPhoto: Boolean,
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
                        fontSize = layout.logoFontSize,
                        lineHeight = layout.logoLineHeight,
                        letterSpacing = layout.logoLetterSpacing,
                    ),
                modifier =
                    Modifier.combinedClickable(
                        onLongClick = onSecretLongPress,
                        onClick = {},
                    ),
            )
            Spacer(modifier = Modifier.width(layout.logoMascotGap))
            MiloMascot(
                breathPhase = mascotBreath,
                modifier = Modifier.size(width = layout.mascotWidth, height = layout.mascotHeight),
            )
        }
        Spacer(modifier = Modifier.height(layout.taglineTop))
        Text(
            text = stringResource(R.string.home_tagline),
            style = if (onPhoto) HomeTheme.tagline.copy(shadow = PhotoTextShadow) else HomeTheme.tagline,
            color = if (onPhoto) Color.White else HomeTheme.textMuted,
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
    layout: HomeLayout,
    onPhoto: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val ctaHeight = layout.ctaHeight

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .widthIn(min = HomeTheme.ctaWidthMin, max = HomeTheme.ctaWidthMax)
                    .height(ctaHeight)
                    .pressScale(interaction)
                    .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(ctaHeight / 2),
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

        Spacer(modifier = Modifier.height(layout.progressGap))
        ProgressSummary(state = state, onPhoto = onPhoto)
    }
}

@Composable
private fun ProgressSummary(
    state: HomeUiState,
    onPhoto: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (state.hasProgress) {
            Text(
                text = stringResource(R.string.home_progress_level_format, state.currentLevelNumber, state.currentWorldName),
                style = if (onPhoto) HomeTheme.progressPrimary.copy(shadow = PhotoTextShadow) else HomeTheme.progressPrimary,
                color = if (onPhoto) Color.White else HomeTheme.progressText,
                textAlign = TextAlign.Center,
            )
            CampaignMeter(state = state, onPhoto = onPhoto)
        } else {
            Text(
                text = stringResource(R.string.home_progress_begin),
                style = if (onPhoto) HomeTheme.progressSecondary.copy(shadow = PhotoTextShadow) else HomeTheme.progressSecondary,
                color = if (onPhoto) Color.White.copy(alpha = 0.92f) else HomeTheme.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CampaignMeter(
    state: HomeUiState,
    onPhoto: Boolean,
) {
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
            style = if (onPhoto) HomeTheme.progressSecondary.copy(shadow = PhotoTextShadow) else HomeTheme.progressSecondary,
            color = if (onPhoto) Color.White else HomeTheme.meterText,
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
    layout: HomeLayout,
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
        // Glass edge — crisp frosted rim over the blurred art.
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
        modifier =
            modifier
                .height(layout.cardHeight)
                .pressScale(interaction, pressedScale = 0.98f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Flat storybook scenery — sky gradient plus a small landscape.
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawModeScenery(style.scenery, style.skyTop, style.skyBottom)
            }
            // Glass sheen — soft top light washing over the artwork.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            Color.White.copy(alpha = 0.22f),
                                            Color.White.copy(alpha = 0.05f),
                                            Color.Transparent,
                                        ),
                                ),
                        ),
            )
            Column(
                modifier =
                    Modifier
                        .padding(layout.cardInner)
                        .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // White badge — every mode owns a hue.
                Box(
                    modifier =
                        Modifier
                            .size(layout.cardBadge)
                            .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    HomeIcon(
                        kind = icon,
                        tint = style.iconTint,
                        modifier = Modifier.size(layout.cardIcon),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style =
                            HomeTheme.cardTitle.copy(
                                fontSize = layout.cardTitleSize,
                                lineHeight = layout.cardTitleLine,
                            ),
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = subtitle,
                        style =
                            HomeTheme.cardSubtitle.copy(
                                fontSize = layout.cardSubSize,
                                lineHeight = layout.cardSubLine,
                            ),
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
    layout: HomeLayout,
    items: List<SecondaryItemSpec>,
    modifier: Modifier = Modifier,
) {
    // Dark neon pill: deep-navy glass, neon rim (bright top edge melting
    // into cyan sides and violet base), top gloss, glowing end bolts.
    val rimBrush =
        Brush.verticalGradient(
            colors =
                listOf(
                    Color.White.copy(alpha = 0.9f),
                    HomeTheme.barNeonCyan.copy(alpha = 0.55f),
                    HomeTheme.barNeonViolet.copy(alpha = 0.65f),
                ),
        )
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = HomeTheme.barNeonCyan.copy(alpha = 0.55f),
                    spotColor = Color.Black,
                )
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                        ),
                    shape = RoundedCornerShape(28.dp),
                )
                .border(BorderStroke(1.5.dp, rimBrush), RoundedCornerShape(28.dp)),
    ) {
        // Top gloss — a whisper of light; kept shallow so the icon +
        // label group reads vertically centered instead of top-biased.
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(
                        brush =
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = 0.16f),
                                        Color.Transparent,
                                    ),
                            ),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    ),
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = layout.barVPadding),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                SecondaryAction(
                    item = item,
                    layout = layout,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SecondaryAction(
    item: SecondaryItemSpec,
    layout: HomeLayout,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val pressed by interaction.collectIsPressedAsState()
    Column(
        modifier =
            modifier
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
                .padding(vertical = layout.itemVPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        // Negative gap tucks the label into the halo's lower fade, cutting
        // the bar's height while keeping the glow visible around the glyph.
        verticalArrangement = Arrangement.spacedBy(layout.secondaryItemGap - layout.secondaryIcon * 0.5f),
    ) {
        // Neon halo behind the glyph, tinted per action. Hugs the icon so
        // the icon + label unit stays compact and centered in the bar.
        Box(
            modifier = Modifier.size(layout.secondaryIcon * 1.4f),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            brush =
                                Brush.radialGradient(
                                    colors =
                                        listOf(
                                            item.tint.copy(alpha = 0.45f),
                                            Color.Transparent,
                                        ),
                                ),
                            shape = CircleShape,
                        ),
            )
            HomeIcon(
                kind = item.icon,
                tint = item.tint,
                modifier = Modifier.size(layout.secondaryIcon),
            )
        }
        Text(
            text = item.label,
            style =
                HomeTheme.secondaryLabel.copy(
                    letterSpacing = HomeTheme.secondaryLabel.letterSpacing * 0.5f,
                    shadow = if (pressed) PhotoTextShadow else null,
                ),
            color = if (pressed) Color.White else HomeTheme.barLabelIdle,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// PROFILE ENTRY
// ═══════════════════════════════════════════════════════════════════

/**
 * Circular profile entry for the home top row: the Google account initial
 * when signed in, a person glyph for guests. Navy glass matches the bottom
 * navigation bar.
 */
@Composable
private fun ProfileButton(
    initial: String?,
    photoUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Box(
        modifier =
            modifier
                .size(44.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = HomeTheme.barNeonCyan.copy(alpha = 0.5f),
                    spotColor = Color.Black,
                )
                .clip(CircleShape)
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                        ),
                )
                .border(BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f)), CircleShape)
                .pressScale(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClickLabel = stringResource(R.string.profile_title),
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (initial != null) {
            Text(
                text = initial,
                style = HomeTheme.ctaLabel.copy(fontSize = 20.sp, lineHeight = 24.sp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        } else {
            HomeIcon(
                kind = HomeIconKind.CHARACTER,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// RESPONSIVE BUDGET — one centralized configuration, no device hacks
// ═══════════════════════════════════════════════════════════════════

/** Soft shadow keeping on-photo text readable over the home artwork. */
private val PhotoTextShadow =
    Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 2f),
        blurRadius = 6f,
    )

/** Design height where the screen shows full-size metrics. */
private val HomeFullHeight = 800.dp

/** Height where maximum compression applies. Anything shorter holds minimums. */
private val HomeCompactHeight = 600.dp

/**
 * Per-section responsive metrics derived from the actual available height.
 *
 * Compression priority (never uniform scaling):
 * gaps/padding → hero board → cards/bottom nav → logo type (minimal).
 * CTA height (≥48.dp), banner height, label readability and all tap targets
 * are never compromised.
 */
private data class HomeLayout(
    val topPadding: Dp,
    val bottomPadding: Dp,
    val heroGap: Dp,
    val ctaGap: Dp,
    val modesGap: Dp,
    val secondaryGap: Dp,
    val footerGap: Dp,
    val boardMin: Dp,
    val boardMax: Dp,
    val logoFontSize: TextUnit,
    val logoLineHeight: TextUnit,
    val logoLetterSpacing: TextUnit,
    val mascotWidth: Dp,
    val mascotHeight: Dp,
    val logoMascotGap: Dp,
    val taglineTop: Dp,
    val ctaHeight: Dp,
    val progressGap: Dp,
    val cardHeight: Dp,
    val cardBadge: Dp,
    val cardIcon: Dp,
    val cardInner: Dp,
    val cardTitleSize: TextUnit,
    val cardTitleLine: TextUnit,
    val cardSubSize: TextUnit,
    val cardSubLine: TextUnit,
    val barVPadding: Dp,
    val secondaryIcon: Dp,
    val secondaryItemGap: Dp,
    val itemVPadding: Dp,
    val premiumCompact: Boolean,
)

private fun homeLayout(availableHeight: Dp): HomeLayout {
    // Continuous 0 (compact) → 1 (full); no stepped breakpoints.
    val t = ((availableHeight - HomeCompactHeight) / (HomeFullHeight - HomeCompactHeight)).coerceIn(0f, 1f)
    return HomeLayout(
        topPadding = lerpDp(6.dp, 20.dp, t),
        bottomPadding = lerpDp(8.dp, 32.dp, t),
        heroGap = lerpDp(10.dp, 32.dp, t),
        ctaGap = lerpDp(8.dp, 26.dp, t),
        modesGap = lerpDp(4.dp, 18.dp, t),
        secondaryGap = lerpDp(4.dp, 14.dp, t),
        footerGap = lerpDp(6.dp, 12.dp, t),
        boardMin = 110.dp,
        boardMax = lerpDp(200.dp, 300.dp, t),
        logoFontSize = lerpSp(38, 44, t),
        logoLineHeight = lerpSp(42, 48, t),
        logoLetterSpacing = lerpSp(6, 8, t),
        mascotWidth = lerpDp(38.dp, 46.dp, t),
        mascotHeight = lerpDp(34.dp, 42.dp, t),
        logoMascotGap = lerpDp(8.dp, 10.dp, t),
        taglineTop = lerpDp(4.dp, 8.dp, t),
        ctaHeight = lerpDp(48.dp, 56.dp, t),
        progressGap = lerpDp(6.dp, 12.dp, t),
        cardHeight = lerpDp(84.dp, 112.dp, t),
        cardBadge = lerpDp(26.dp, 32.dp, t),
        cardIcon = lerpDp(15.dp, 18.dp, t),
        cardInner = lerpDp(8.dp, 12.dp, t),
        cardTitleSize = lerpSp(12, 13, t),
        cardTitleLine = lerpSp(15, 17, t),
        cardSubSize = lerpSp(9, 10, t),
        cardSubLine = lerpSp(12, 13, t),
        barVPadding = lerpDp(5.dp, 10.dp, t),
        secondaryIcon = lerpDp(22.dp, 24.dp, t),
        secondaryItemGap = lerpDp(4.dp, 6.dp, t),
        itemVPadding = lerpDp(2.dp, 4.dp, t),
        premiumCompact = t < 0.5f,
    )
}

private fun lerpDp(
    a: Dp,
    b: Dp,
    t: Float,
): Dp = a + (b - a) * t

private fun lerpSp(
    a: Int,
    b: Int,
    t: Float,
): TextUnit = (a + (b - a) * t).sp
