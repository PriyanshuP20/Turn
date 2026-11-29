package com.littlebridge.turn.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAppResumed
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs

// ═══════════════════════════════════════════════════════════════════
// HOME BOARD — the real game board as a living showcase
// ═══════════════════════════════════════════════════════════════════
//
// No mock physics, no mock drawing: this is real campaign level 1 state
// advanced by the real PhysicsEngine and rendered by the real PuzzleBoard
// renderer — the exact opening board, motion and artwork a new player sees
// in-game. The loop turns the world clockwise, settles with genuine gravity,
// holds a visible SOLVED beat when the ball reaches its target, then resets
// to the opening frame.

/** Campaign level showcased on home (5x5, one ball, one target, no holes). */
private const val HOME_LEVEL_NUMBER = 1

/** Pause between idle turns — matches the in-game rotation cadence. */
private const val HOME_IDLE_TURN_MS = 2800L

/** Visible SOLVED beat before the opening frame returns. */
private const val SOLVED_HOLD_MS = 1200L

/** Manual drag pause before the auto-loop resumes. */
private const val MANUAL_PAUSE_MS = 6000L

/** Three extra frames at 60Hz after the renderer's animation budget. */
private const val HOME_REVEAL_MARGIN_MS = 60L

/**
 * Time for the board rotation, ball travel and impact to finish before the
 * SOLVED caption may appear. Derived from the renderer's own motion budget so
 * a device-specific speed factor cannot make the caption lead the ball again.
 */
private val HOME_REVEAL_DELAY_MS: Long
    get() =
        GameMotion.BOARD_ROTATION_MS.toLong() +
            GameMotion.MAX_BALL_TRAVEL_MS +
            GameMotion.IMPACT_MS +
            HOME_REVEAL_MARGIN_MS

/** Drag distance (px) that counts as a deliberate rotation, not a tap. */
private const val DRAG_THRESHOLD_PX = 48f

private const val BOARD_SURFACE_TAG = "home_board_surface"
private const val LEARN_CAPTION_TAG = "home_learn_caption"
private const val LEARN_CHIP_TAG = "home_learn_chip"

/** Emergency fallback grid (level 1 layout) if the asset is ever missing. */
private val DEMO_TILES =
    listOf(
        "#####",
        "##r.#",
        "#...#",
        "#.R##",
        "#####",
    )

/**
 * The hero board on the home screen — real level, real physics, real renderer.
 */
@Composable
fun HomeBoard(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // FX-05: the level asset read is disk I/O; doing it in `remember` blocked
    // the main thread on first composition. Show the tiny, pure-CPU fallback
    // grid immediately and swap in the real campaign level once loaded.
    val fallbackState = remember { LevelParser.parseToGameState("home_demo", DEMO_TILES) }
    var initialState by remember(context) { mutableStateOf(fallbackState) }
    LaunchedEffect(context) {
        val loaded =
            withContext(Dispatchers.IO) {
                LevelRepository(context).getLevelByNumber(HOME_LEVEL_NUMBER)?.toGameState()
            }
        if (loaded != null) initialState = loaded
    }

    HomeBoardPreview(
        initialState = initialState,
        onClick = onClick,
        reducedMotion = LocalReducedMotion.current,
        resumed = rememberAppResumed(),
        size = size,
        modifier = modifier,
    )
}

/** Optional observers for tests; production leaves both no-ops. */
internal data class HomePreviewObservers(
    val onDemoState: (HomeDemoState) -> Unit = {},
    val onManualPauseChanged: (Boolean) -> Unit = {},
)

/**
 * The board plus its learning beat. Kept separate from [HomeBoard] so the
 * loop, gesture precedence and Learn state can be driven by injected flags in
 * unit tests without touching the shipped lifecycle or asset loading.
 */
@Composable
internal fun HomeBoardPreview(
    initialState: GameState,
    onClick: () -> Unit,
    reducedMotion: Boolean,
    resumed: Boolean,
    observers: HomePreviewObservers = HomePreviewObservers(),
    size: Dp = 240.dp,
    modifier: Modifier = Modifier,
) {
    val physics = remember { PhysicsEngine() }
    val interaction = rememberPressInteraction()
    val previewDescription = stringResource(R.string.home_board_preview)

    var demo by
        remember(initialState, reducedMotion) {
            mutableStateOf(
                if (reducedMotion) {
                    staticSolvedDemo(initialState, physics)
                } else {
                    HomeDemoState(initialState, HomeDemoPhase.PLAYING, 0)
                },
            )
        }
    var manualPaused by remember { mutableStateOf(false) }

    // FX-83: the delayed beat must advance the *latest* demo, not the value
    // captured at effect start. Tapping Learn during the 2.8s idle beat used
    // to be overwritten by the stale `tipIndex`; `rememberUpdatedState` keeps
    // the new tip while the phase/game transition still follows the beat.
    val latestDemo = rememberUpdatedState(demo)

    LaunchedEffect(demo) { observers.onDemoState(demo) }
    LaunchedEffect(manualPaused) { observers.onManualPauseChanged(manualPaused) }

    // Keyed on the beat and board, not the tip index: tapping Learn must not
    // restart the solved hold or the idle turn timer.
    LaunchedEffect(demo.phase, demo.game, resumed, reducedMotion, manualPaused, initialState) {
        if (reducedMotion || !resumed || manualPaused) return@LaunchedEffect
        val wait = homeBeatDelayMs(demo.phase)
        if (wait > 0L) {
            delay(wait)
            if (!resumed || manualPaused) return@LaunchedEffect
        }
        demo = nextDemoState(latestDemo.value, physics, initialState)
    }

    LaunchedEffect(manualPaused, resumed) {
        if (!manualPaused || !resumed) return@LaunchedEffect
        delay(MANUAL_PAUSE_MS)
        manualPaused = false
    }

    val onRotate: () -> Unit = {
        // SETTLING is a visual reveal in progress: ignore the drag so the
        // caption cannot lead the ball on this user-initiated path either.
        if (!reducedMotion && demo.phase != HomeDemoPhase.SETTLING) {
            manualPaused = true
            demo = rotatedByDrag(demo, physics, initialState)
        }
    }
    val rotateAfterDrag = rememberUpdatedState(onRotate)

    val surfaceModifier =
        Modifier
            .fillMaxSize()
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .pointerInput(reducedMotion) {
                if (reducedMotion) return@pointerInput
                var travel = 0f
                detectDragGestures(
                    onDragStart = { travel = 0f },
                    onDragEnd = {
                        if (abs(travel) >= DRAG_THRESHOLD_PX) rotateAfterDrag.value()
                    },
                    onDragCancel = { travel = 0f },
                ) { _, amount -> travel += amount.x + amount.y }
            }.clearAndSetSemantics {
                contentDescription = previewDescription
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
    BoardStage(
        size = size,
        reducedMotion = reducedMotion,
        demo = demo,
        onNextTip = {
            demo = demo.copy(tipIndex = (demo.tipIndex + 1) % HOME_LEARN_TIPS.size)
        },
        surfaceModifier = surfaceModifier,
        modifier = modifier,
    )
}

/** Delay before each beat advances; RESET rolls straight into PLAYING. */
private fun homeBeatDelayMs(phase: HomeDemoPhase): Long =
    when (phase) {
        HomeDemoPhase.PLAYING -> HOME_IDLE_TURN_MS
        HomeDemoPhase.SETTLING -> HOME_REVEAL_DELAY_MS
        HomeDemoPhase.SOLVED -> SOLVED_HOLD_MS
        HomeDemoPhase.RESET -> 0L
    }

/** A drag cuts the SOLVED beat short; otherwise a real turn is applied. */
private fun rotatedByDrag(
    current: HomeDemoState,
    physics: PhysicsEngine,
    initial: GameState,
): HomeDemoState =
    if (current.phase == HomeDemoPhase.SOLVED) {
        nextDemoState(current, physics, initial)
    } else {
        nextDemoState(current.copy(phase = HomeDemoPhase.PLAYING), physics, initial)
    }

/**
 * Presentation only: the cached stone stage, the real rendered puzzle surface
 * and the reserved learning strip. Gesture modifiers are supplied by the
 * caller so tap / drag precedence stays in one place.
 */
@Composable
private fun BoardStage(
    size: Dp,
    reducedMotion: Boolean,
    demo: HomeDemoState,
    onNextTip: () -> Unit,
    surfaceModifier: Modifier,
    modifier: Modifier = Modifier,
) {
    // The learning strip is reserved space below the square board: caption
    // and chip can never cover the puzzle's bottom row of cells.
    val learnReserve = 44.dp
    val boardSide = size - learnReserve
    val caption =
        if (demo.phase == HomeDemoPhase.SOLVED) {
            stringResource(R.string.home_solved_caption)
        } else {
            stringResource(HOME_LEARN_TIPS[demo.tipIndex])
        }

    Box(modifier = modifier.size(size)) {
        HomePedestal(
            size = size,
            reducedMotion = reducedMotion,
            modifier = Modifier.fillMaxSize(),
        )
        // Tag sits outside the cleared surface so tests can target the board
        // without changing its TalkBack button label.
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .size(boardSide)
                    .testTag(BOARD_SURFACE_TAG),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = surfaceModifier, contentAlignment = Alignment.Center) {
                PuzzleBoard(
                    board = demo.game.board,
                    objects = demo.game.objects,
                    targets = demo.game.targets,
                    rotation = demo.game.rotation,
                    bouncePaths = demo.game.bouncePaths,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        LearnStrip(
            caption = caption,
            chipLabel = stringResource(R.string.home_learn_chip),
            onNextTip = onNextTip,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .height(learnReserve),
        )
    }
}

/** Caption + Learn chip in their own reserved strip, never over the cells. */
@Composable
private fun LearnStrip(
    caption: String,
    chipLabel: String,
    onNextTip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The strip sits over the pedestal's lower rim; a dark scrim keeps the
    // learning copy legible without adding a row to the fixed-height stage.
    val scrim = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier =
                Modifier
                    .background(scrim, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp)
                    .testTag(LEARN_CAPTION_TAG),
        )
        Text(
            text = chipLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier =
                Modifier
                    .padding(top = 4.dp)
                    .background(scrim, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp)
                    .clickable(onClick = onNextTip)
                    .semantics { role = Role.Button }
                    .testTag(LEARN_CHIP_TAG),
        )
    }
}
