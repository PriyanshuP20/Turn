package com.example.turn.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.turn.app.turnApp
import com.example.turn.data.level.LevelRepository
import com.example.turn.data.progress.ProgressRepository
import com.example.turn.data.progress.SettingsRepository
import com.example.turn.data.progress.StatsRepository
import com.example.turn.domain.model.GameStatus
import com.example.turn.domain.model.Rotation
import com.example.turn.presentation.game.components.PuzzleBoard
import com.example.turn.ui.theme.Coral
import com.example.turn.ui.theme.GameMotion
import com.example.turn.ui.theme.Gold
import com.example.turn.ui.theme.LocalReducedMotion
import com.example.turn.ui.theme.Mint
import com.example.turn.ui.theme.Mist
import com.example.turn.ui.theme.Night
import com.example.turn.ui.theme.NightElevated
import com.example.turn.ui.theme.OutlineSoft
import com.example.turn.ui.theme.Snow
import com.example.turn.ui.theme.TurnBackground
import com.example.turn.ui.theme.Violet
import com.example.turn.ui.theme.pressScale
import com.example.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val SWIPE_THRESHOLD_DP = 50

@Composable
fun GameScreen(
    levelId: String,
    onBackClick: () -> Unit,
    onNextLevel: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(
            ProgressRepository(LocalContext.current),
        ),
    ),
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundManager = remember { context.turnApp.soundManager }

    val levelRepository = remember(context) { LevelRepository(context) }
    val settingsRepository = remember(context) { SettingsRepository(context) }
    val statsRepository = remember(context) { StatsRepository(context) }
    val hapticsEnabled by settingsRepository.hapticsEnabled.collectAsState(initial = true)
    val rotateHintSeen by settingsRepository.rotateHintSeen.collectAsState(initial = true)
    val scope = rememberCoroutineScope()

    // Input is locked while the board rotates and balls settle, then released.
    // Keyed on moveCount so it recovers even when the status value repeats.
    var awaitingSettle by remember { mutableStateOf(false) }
    var lastMoveSeen by remember { mutableStateOf(-1) }
    val reducedMotion = LocalReducedMotion.current

    LaunchedEffect(state.moveCount, state.status) {
        if (state.moveCount != lastMoveSeen) {
            lastMoveSeen = state.moveCount
            if (state.moveCount > 0) {
                awaitingSettle = true
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                if (!rotateHintSeen) {
                    scope.launch { settingsRepository.setRotateHintSeen(true) }
                }
                delay(if (reducedMotion) 60L else SETTLE_DURATION_MS)
                awaitingSettle = false
            }
        } else {
            awaitingSettle = false
        }
    }

    LaunchedEffect(state.status) {
        when (state.status) {
            GameStatus.WON -> soundManager.win()
            GameStatus.FAILED -> soundManager.fail()
            else -> Unit
        }
    }

    LaunchedEffect(state.status, hapticsEnabled) {
        if (!hapticsEnabled) return@LaunchedEffect
        when (state.status) {
            GameStatus.WON -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            GameStatus.FAILED -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            else -> Unit
        }
    }

    LaunchedEffect(levelId) {
        val levelNumber = levelId.removePrefix("level_").toIntOrNull() ?: 1
        val level = levelRepository.getLevelById(levelId)
        if (level != null) {
            viewModel.loadLevel(levelNumber, level.toGameState())
        } else {
            viewModel.setLoadError("Level $levelId could not be loaded")
        }
    }

    TurnBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, bottom = 20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Minimal top bar: back - level - menu.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            soundManager.back()
                            onBackClick()
                        },
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "LEVEL",
                            style = MaterialTheme.typography.labelMedium,
                            color = Mist,
                        )
                        Text(
                            text = "%02d".format(state.levelNumber),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Snow,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HintButton(
                            enabled = state.status == GameStatus.PLAYING,
                            onClick = {
                                soundManager.tap()
                                viewModel.onHint()
                            },
                        )
                        CircleIconButton(
                            icon = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            onClick = {
                                soundManager.tap()
                                onSettingsClick()
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = turnLabel(state.moveCount),
                    style = MaterialTheme.typography.titleMedium,
                    color = Violet,
                )

                Spacer(modifier = Modifier.height(4.dp))

                TurnHistoryStrip(
                    history = state.moveHistory,
                    modifier = Modifier.height(18.dp),
                )

                HintPanel(
                    hintText = state.hintText,
                    hintSolution = state.hintSolution,
                )

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    state.loadError != null -> {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = state.loadError.orEmpty(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Coral,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(32.dp),
                            )
                        }
                    }

                    state.board != null -> {
                        val swipeThresholdPx = with(LocalDensity.current) {
                            SWIPE_THRESHOLD_DP.dp.toPx()
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            PuzzleBoard(
                                board = state.board!!,
                                objects = state.objects,
                                targets = state.targets,
                                rotation = state.rotation,
                                highlightBallId = state.highlightedBallId,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .pointerInput(awaitingSettle) {
                                        if (awaitingSettle) return@pointerInput
                                        var totalX = 0f
                                        var totalY = 0f
                                        var triggered = false
                                        detectDragGestures(
                                            onDragStart = {
                                                totalX = 0f
                                                totalY = 0f
                                                triggered = false
                                            },
                                            onDragEnd = {},
                                            onDragCancel = {},
                                        ) { change, dragAmount ->
                                            change.consume()
                                            if (triggered) return@detectDragGestures
                                            totalX += dragAmount.x
                                            totalY += dragAmount.y
                                            if (abs(totalX) > swipeThresholdPx || abs(totalY) > swipeThresholdPx) {
                                                triggered = true
                                                val clockwise =
                                                    if (abs(totalX) > abs(totalY)) totalX > 0 else totalY > 0
                                                soundManager.rotate(clockwise)
                                                scope.launch { statsRepository.recordRotation(clockwise) }
                                                viewModel.onAction(
                                                    if (clockwise) {
                                                        GameAction.RotateClockwise
                                                    } else {
                                                        GameAction.RotateCounterClockwise
                                                    },
                                                )
                                                awaitingSettle = true
                                            }
                                        }
                                    },
                            )
                        }

                        // Teach through play: hint only until first rotation ever.
                        AnimatedVisibility(visible = showRotateHint(state, rotateHintSeen)) {
                            Text(
                                text = "SWIPE TO ROTATE THE WORLD",
                                style = MaterialTheme.typography.labelMedium,
                                color = Mist,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                        }

                        // Bottom controls: subtle, board is the hero.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp)
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ControlButton(
                                label = "↶",
                                enabled = state.isUndoAvailable && state.status == GameStatus.PLAYING,
                                onClick = {
                                    awaitingSettle = false
                                    soundManager.undo()
                                    viewModel.onAction(GameAction.Undo)
                                },
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                ControlButton(
                                    label = "↺",
                                    accent = true,
                                    enabled = state.status == GameStatus.PLAYING,
                                    onClick = {
                                        soundManager.rotate(false)
                                        scope.launch { statsRepository.recordRotation(false) }
                                        viewModel.onAction(GameAction.RotateCounterClockwise)
                                    },
                                )
                                ControlButton(
                                    label = "↻",
                                    accent = true,
                                    enabled = state.status == GameStatus.PLAYING,
                                    onClick = {
                                        soundManager.rotate(true)
                                        scope.launch { statsRepository.recordRotation(true) }
                                        viewModel.onAction(GameAction.RotateClockwise)
                                    },
                                )
                            }
                        }
                    }

                    else -> {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }

            OverlayAnimated(visible = state.isWon) {
                WinOverlay(
                    moveCount = state.moveCount,
                    stars = state.earnedStars,
                    isNewBest = state.isNewBest,
                    onNextLevel = {
                        soundManager.tap()
                        onNextLevel()
                    },
                    onReplay = {
                        soundManager.tap()
                        awaitingSettle = false
                        viewModel.onAction(GameAction.Restart)
                    },
                )
            }

            OverlayAnimated(visible = state.isFailed) {
                FailOverlay(
                    onRetry = {
                        soundManager.tap()
                        awaitingSettle = false
                        viewModel.onAction(GameAction.Restart)
                    },
                )
            }
        }
    }
}

// Locks input through anticipation + rotation + the bulk of gravity travel.
// The engine settles instantly, so unlocking slightly early is always safe.
private const val SETTLE_DURATION_MS =
    (GameMotion.ANTICIPATION_MS + GameMotion.BOARD_ROTATION_MS + GameMotion.BALL_MOVE_MS * 2).toLong()

private fun showRotateHint(state: GameUiState, rotateHintSeen: Boolean): Boolean =
    !rotateHintSeen &&
        state.board != null &&
        state.moveCount == 0 &&
        state.status == GameStatus.PLAYING

private fun turnLabel(moves: Int): String =
    if (moves == 1) "1 TURN" else "%d TURNS".format(moves)

/** Recent rotation history (doc: "Undo History"): oldest first, latest emphasized. */
@Composable
private fun TurnHistoryStrip(
    history: List<Rotation>,
    modifier: Modifier = Modifier,
) {
    val visible = history.takeLast(8)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visible.forEachIndexed { index, rotation ->
            val isLatest = index == visible.lastIndex
            Text(
                text = if (rotation == Rotation.CLOCKWISE) "↻" else "↺",
                style = MaterialTheme.typography.labelLarge,
                color = if (isLatest) Snow else Mist.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun HintButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = CircleShape,
        color = NightElevated.copy(alpha = if (enabled) 0.85f else 0.45f),
        shadowElevation = if (enabled) 4.dp else 0.dp,
        modifier = Modifier
            .size(46.dp)
            .pressScale(interaction),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "💡",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    ),
            )
        }
    }
}

@Composable
private fun HintPanel(
    hintText: String?,
    hintSolution: List<Rotation>,
) {
    AnimatedVisibility(visible = hintText != null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NightElevated.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = hintText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Mist,
                    textAlign = TextAlign.Center,
                )
                if (hintSolution.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hintSolution
                            .map { if (it == Rotation.CLOCKWISE) "↻" else "↺" }
                            .joinToString("  "),
                        style = MaterialTheme.typography.titleMedium,
                        color = Snow,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlayAnimated(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(GameMotion.SCREEN_TRANSITION_MS)) +
            slideInVertically(animationSpec = androidx.compose.animation.core.tween(GameMotion.SCREEN_TRANSITION_MS)) { it / 4 },
        exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(GameMotion.SCREEN_TRANSITION_MS)) +
            slideOutVertically(animationSpec = androidx.compose.animation.core.tween(GameMotion.SCREEN_TRANSITION_MS)) { it / 4 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Night.copy(alpha = 0.55f)),
        ) {
            content()
        }
    }
}

@Composable
private fun WinOverlay(
    moveCount: Int,
    stars: Int,
    isNewBest: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(bottom = 44.dp),
        ) {
            Text(
                text = "SOLVED",
                style = MaterialTheme.typography.headlineLarge,
                color = Snow,
            )

            Spacer(modifier = Modifier.height(14.dp))

            StarRow(stars)

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = turnLabel(moveCount),
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
            )

            if (isNewBest) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Mint.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "NEW BEST",
                        style = MaterialTheme.typography.labelMedium,
                        color = Mint,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            PillButton(
                label = "NEXT LEVEL",
                container = Violet,
                contentColor = Snow,
                onClick = onNextLevel,
            )

            Spacer(modifier = Modifier.height(10.dp))

            val replayInteraction = rememberPressInteraction()
            Text(
                text = "Replay",
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
                modifier = Modifier
                    .pressScale(replayInteraction)
                    .clickable(interactionSource = replayInteraction, indication = null, onClick = onReplay),
            )
        }
    }
}

@Composable
private fun StarRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { index ->
            val earned = index < stars
            Text(
                text = "★",
                style = MaterialTheme.typography.headlineLarge,
                color = if (earned) Gold else OutlineSoft,
                modifier = Modifier.graphicsLayer {
                    scaleX = if (earned) 1f else 0.9f
                    scaleY = if (earned) 1f else 0.9f
                },
            )
        }
    }
}

@Composable
private fun FailOverlay(
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(bottom = 44.dp),
        ) {
            Text(
                text = "FELL",
                style = MaterialTheme.typography.headlineLarge,
                color = Coral,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "The ball fell into a hole",
                style = MaterialTheme.typography.bodyLarge,
                color = Mist,
            )

            Spacer(modifier = Modifier.height(24.dp))

            PillButton(
                label = "TRY AGAIN",
                container = NightElevated,
                contentColor = Snow,
                onClick = onRetry,
                outlined = true,
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = CircleShape,
        color = NightElevated.copy(alpha = 0.85f),
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(46.dp)
            .pressScale(interaction),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Snow,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    ),
            )
        }
    }
}

@Composable
private fun ControlButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    accent: Boolean = false,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = CircleShape,
        color = when {
            !enabled -> NightElevated.copy(alpha = 0.45f)
            accent -> Violet.copy(alpha = 0.92f)
            else -> NightElevated.copy(alpha = 0.85f)
        },
        shadowElevation = if (enabled) 6.dp else 0.dp,
        modifier = Modifier
            .size(64.dp)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium,
                color = if (enabled) Snow else Mist,
            )
        }
    }
}

@Composable
private fun PillButton(
    label: String,
    container: Color,
    contentColor: Color,
    onClick: () -> Unit,
    outlined: Boolean = false,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        border = if (outlined) {
            androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft)
        } else {
            null
        },
        shadowElevation = if (outlined) 0.dp else 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

private class GameViewModelFactory(
    private val progressRepository: ProgressRepository,
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return GameViewModel(progressRepository) as T
    }
}
