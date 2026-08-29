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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.HoleVoid
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.VioletDeep
import com.littlebridge.turn.ui.theme.WallBase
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

    TurnBackground {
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
                HeroPuzzleBoard(
                    size = boardSize,
                    onClick = {
                        soundManager.tap()
                        onPlayClick()
                    },
                    reducedMotion = reducedMotion,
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
    onSecretLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.app_name_logo),
            style = HomeTheme.logo,
            color = HomeTheme.textPrimary,
            modifier =
                Modifier.combinedClickable(
                    onLongClick = onSecretLongPress,
                    onClick = {},
                ),
        )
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
@Composable
private fun HeroPuzzleBoard(
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val angle = remember { Animatable(0f) }
    // Diegetic ball drift (task 6.6): balls gently slide as the board
    // rotates, making the home screen feel like a living puzzle. Each
    // ball has a fractional offset that shifts with the current rotation
    // quadrant — simulating gravity without a full physics engine.
    val ballDrift = remember { Animatable(0f) }
    val interaction = rememberPressInteraction()

    // Smooth auto-rotation: turn 90° clockwise, pause, repeat forever.
    // The angle accumulates so the motion is always forward and fluid —
    // no snap-back, no direction reversal, no jitter.
    LaunchedEffect(Unit) {
        if (reducedMotion) return@LaunchedEffect
        var turns = 0
        while (true) {
            delay(HomeTheme.IDLE_PAUSE_MS)
            turns++
            angle.animateTo(
                turns * HomeTheme.IDLE_TURN_DEGREES,
                tween(HomeTheme.IDLE_TURN_MS, easing = FastOutSlowInEasing),
            )
            // After the board settles, balls drift to their new gravity
            // resting positions over a short settle animation.
            ballDrift.snapTo(0f)
            ballDrift.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier =
            modifier
                .size(size)
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Rotating board (mirrors the app icon illustration).
        Surface(
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 12.dp,
            modifier =
                Modifier
                    .fillMaxWidth(0.72f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        rotationZ = angle.value
                        cameraDistance = 14f * density
                    },
        ) {
            Canvas(modifier = Modifier.fillMaxWidth()) {
                drawHeroBoard(ballDrift.value)
            }
        }
    }
}

private fun DrawScope.drawHeroBoard(ballDrift: Float = 0f) {
    val cell = size.width / 3f
    val cornerR = size.width * 0.12f

    // Board body.
    drawRoundRect(
        brush =
            Brush.verticalGradient(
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

    fun center(
        row: Int,
        col: Int,
    ) = Offset(cell * (col + 0.5f), cell * (row + 0.5f))

    // Dark hole — bottom-left (row 2, col 0).
    val holeC = center(2, 0)
    drawCircle(
        brush =
            Brush.radialGradient(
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

    // Diegetic ball drift (task 6.6): balls slide toward gravity after
    // the board settles. The drift is a 0→1 interpolation from the
    // pre-rotation position to the post-rotation resting position.
    // Since the board itself rotates via graphicsLayer, we simulate the
    // gravity shift by moving balls within the grid cells.
    val drift = ballDrift
    val wobble = kotlin.math.sin(drift * Math.PI.toFloat()) * 0.5f

    // Violet ball — drifts from top-left toward bottom-left (gravity down).
    val violetStart = center(0, 0)
    val violetEnd = center(2, 0)
    val violetPos = Offset(
        violetStart.x + (violetEnd.x - violetStart.x) * drift,
        violetStart.y + (violetEnd.y - violetStart.y) * drift,
    )
    drawBall(violetPos, ballR, Violet.copy(red = 1f, green = 0.85f, blue = 1f), Violet, VioletDeep)

    // Mint ball — drifts from top-right toward bottom-right.
    val mintStart = center(0, 2)
    val mintEnd = center(2, 2)
    val mintPos = Offset(
        mintStart.x + (mintEnd.x - mintStart.x) * drift,
        mintStart.y + (mintEnd.y - mintStart.y) * drift,
    )
    drawBall(mintPos, ballR, Color(0xFFBEF8DD), Mint, Color(0xFF2BB888))

    // Gold ball — stays at bottom-right (already at gravity rest).
    drawBall(center(2, 2), ballR, Color(0xFFFFEBA8), Gold, Color(0xFFE8B03C))
}

/** Glossy ball with radial gradient + specular highlight (matches app icon). */
private fun DrawScope.drawBall(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    deep: Color,
) {
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(highlight, mid, deep),
                center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
                radius = radius * 1.35f,
            ),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.06f),
    )
    drawCircle(
        color = Snow.copy(alpha = 0.55f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.38f),
    )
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 24.dp),
                    ) {
                        HomeIcon(
                            kind = HomeIconKind.PLAY,
                            tint = HomeTheme.textPrimary,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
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
            HomeIcon(
                kind = icon,
                tint = accent,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
            )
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
            tint = HomeTheme.textSecondary,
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
