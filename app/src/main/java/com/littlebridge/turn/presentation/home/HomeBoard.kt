package com.littlebridge.turn.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.Dp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAppResumed
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay

// ═══════════════════════════════════════════════════════════════════
// HOME BOARD — the real game board as a living showcase
// ═══════════════════════════════════════════════════════════════════
//
// No mock physics, no mock drawing: this is real campaign level 1 state
// advanced by the real PhysicsEngine and rendered by the real PuzzleBoard
// renderer — the exact opening board, motion and artwork a new player sees
// in-game. The idle loop turns the world 90° clockwise and settles with
// genuine gravity; every full turn resets to the opening frame so the loop
// is seamless.

/** Campaign level showcased on home (5x5, one ball, one target, no holes). */
private const val HOME_LEVEL_NUMBER = 1

/** Pause between idle turns — matches the in-game rotation cadence. */
private const val HOME_IDLE_TURN_MS = 2800L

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
    val reducedMotion = LocalReducedMotion.current
    val resumed = rememberAppResumed()
    val physics = remember { PhysicsEngine() }
    val interaction = rememberPressInteraction()
    val previewDescription = stringResource(R.string.home_board_preview)

    // Single asset read — never the 100-file scan.
    val initialState =
        remember(context) {
            LevelRepository(context).getLevelByNumber(HOME_LEVEL_NUMBER)?.toGameState()
                ?: LevelParser.parseToGameState("home_demo", DEMO_TILES)
        }
    var state by remember { mutableStateOf(initialState) }

    // The loop closes over [initialState]; keying on it too prevents a stale
    // reset frame after the showcased level is replaced (audit P1-10).
    LaunchedEffect(reducedMotion, initialState) {
        if (reducedMotion) return@LaunchedEffect
        var turns = 0
        while (true) {
            delay(HOME_IDLE_TURN_MS)
            // Zero showcase work while backgrounded — wakeups only.
            if (!resumed) continue
            turns++
            state =
                if (turns % 4 == 0) {
                    initialState
                } else {
                    physics.settle(state.copy(rotation = state.rotation.rotateClockwise()))
                }
        }
    }

    Box(
        modifier =
            modifier
                .size(size)
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .clearAndSetSemantics {
                    // The renderer's TalkBack text describes in-game rotate
                    // buttons that don't exist here — replace with a preview
                    // label that announces the tap-to-play action instead.
                    contentDescription = previewDescription
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        PuzzleBoard(
            board = state.board,
            objects = state.objects,
            targets = state.targets,
            rotation = state.rotation,
            bouncePaths = state.bouncePaths,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
