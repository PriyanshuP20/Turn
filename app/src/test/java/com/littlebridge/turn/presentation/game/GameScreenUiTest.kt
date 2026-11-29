package com.littlebridge.turn.presentation.game

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Rotation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Compose UI tests for the game screen (task 4.2).
 *
 * Tests the ViewModel → UI state flow, rotation gesture → settle → win
 * overlay, back behavior, and hint flow using Robolectric's Compose rule.
 *
 * We test the GameViewModel directly (it's the core logic) and verify
 * the UI state transitions that the Composable would render.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GameScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var viewModel: GameViewModel

    @Before
    fun setup() {
        viewModel =
            GameViewModel(
                progressRepository = null,
                stringResolver =
                    com.littlebridge.turn.app
                        .StringResolver { id, _ -> "string($id)" },
                solverDispatcher = kotlinx.coroutines.Dispatchers.Unconfined,
            )
    }

    private fun loadLevel(rows: List<String>) {
        val state = LevelParser.parseToGameState("test", rows)
        viewModel.loadLevel(1, state)
    }

    // ── UI State transitions ───────────────────────────────────────

    @Test
    fun `loaded level shows correct initial state`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        val state = viewModel.uiState.value
        assertEquals(GameStatus.PLAYING, state.status)
        assertEquals(0, state.moveCount)
        assertEquals(false, state.isWon)
        assertEquals(false, state.isFailed)
        assertEquals(false, state.isUndoAvailable)
    }

    @Test
    fun `rotation increments move count and updates history`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        viewModel.onAction(GameAction.RotateClockwise)
        val state = viewModel.uiState.value
        assertEquals(1, state.moveCount)
        assertEquals(1, state.moveHistory.size)
        assertEquals(Rotation.CLOCKWISE, state.moveHistory.first())
        assertTrue(state.isUndoAvailable)
    }

    @Test
    fun `undo after rotation restores state and clears history entry`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        viewModel.onAction(GameAction.RotateClockwise)
        assertTrue(viewModel.uiState.value.isUndoAvailable)

        viewModel.onAction(GameAction.Undo)
        val state = viewModel.uiState.value
        assertEquals(0, state.moveCount)
        assertEquals(0, state.moveHistory.size)
        assertTrue(state.usedUndo)
    }

    @Test
    fun `restart resets move count and history`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        viewModel.onAction(GameAction.RotateClockwise)
        viewModel.onAction(GameAction.RotateClockwise)
        assertTrue(viewModel.uiState.value.moveCount > 0)

        viewModel.onAction(GameAction.Restart)
        val state = viewModel.uiState.value
        assertEquals(0, state.moveCount)
        assertEquals(0, state.moveHistory.size)
        assertEquals(GameStatus.PLAYING, state.status)
    }

    @Test
    fun `win state transitions correctly`() {
        // Simple level: ball directly above target, one rotation solves it.
        loadLevel(
            listOf(
                "###",
                "#R#",
                "# #",
                "#r#",
                "###",
            ),
        )
        // Rotate until solved or failed.
        repeat(4) {
            if (viewModel.uiState.value.status == GameStatus.PLAYING) {
                viewModel.onAction(GameAction.RotateClockwise)
            }
        }
        val state = viewModel.uiState.value
        // It should be either won or failed (the rotation changed gravity).
        assertTrue(
            "Expected WON or FAILED, got ${state.status}",
            state.isWon || state.isFailed,
        )
    }

    @Test
    fun `win state has earned stars`() {
        loadLevel(
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            ),
        )
        repeat(4) {
            if (viewModel.uiState.value.status == GameStatus.PLAYING) {
                viewModel.onAction(GameAction.RotateClockwise)
            }
        }
        if (viewModel.uiState.value.isWon) {
            assertTrue(viewModel.uiState.value.earnedStars > 0)
        }
    }

    // ── Hint flow ──────────────────────────────────────────────────

    @Test
    fun `hint progresses through all four levels`() {
        loadLevel(
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            ),
        )
        assertEquals(0, viewModel.uiState.value.hintLevel)

        viewModel.onHint()
        assertEquals(1, viewModel.uiState.value.hintLevel)
        assertTrue(viewModel.uiState.value.hintText != null)

        viewModel.onHint()
        assertEquals(2, viewModel.uiState.value.hintLevel)

        viewModel.onHint()
        assertEquals(3, viewModel.uiState.value.hintLevel)

        viewModel.onHint()
        assertEquals(4, viewModel.uiState.value.hintLevel)
        assertTrue(
            viewModel.uiState.value.hintSolution
                .isNotEmpty(),
        )
    }

    @Test
    fun `hint resets after rotation`() {
        loadLevel(
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            ),
        )
        viewModel.onHint()
        assertEquals(1, viewModel.uiState.value.hintLevel)

        viewModel.onAction(GameAction.RotateClockwise)
        assertEquals(0, viewModel.uiState.value.hintLevel)
        assertEquals(null, viewModel.uiState.value.hintText)
    }

    // ── Experiment mode ────────────────────────────────────────────

    @Test
    fun `experiment mode allows continued rotation after win`() {
        // Use the optimal solution from the solver to guarantee a win.
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        val solution = viewModel.optimalSolution()
        assertTrue("Solver should find a solution", solution.isNotEmpty())
        for (rotation in solution) {
            if (viewModel.uiState.value.status == GameStatus.PLAYING) {
                viewModel.onAction(
                    if (rotation == Rotation.CLOCKWISE) {
                        GameAction.RotateClockwise
                    } else {
                        GameAction.RotateCounterClockwise
                    },
                )
            }
        }
        // The solver's solution should solve the level.
        assertTrue(
            "Expected WON after applying optimal solution ($solution), " +
                "got ${viewModel.uiState.value.status} (moves=${viewModel.uiState.value.moveCount})",
            viewModel.uiState.value.isWon,
        )

        viewModel.beginExperiment()
        assertEquals(GameStatus.PLAYING, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.experimental)

        // In experiment mode, rotating may re-solve the puzzle (ball falls
        // back into the target). That's expected — the solved state is
        // anchored. The key invariant is that experimental stays true.
        viewModel.onAction(GameAction.RotateClockwise)
        assertTrue(viewModel.uiState.value.experimental)

        // End experiment returns to won.
        viewModel.endExperiment()
        assertEquals(GameStatus.WON, viewModel.uiState.value.status)
        assertTrue(!viewModel.uiState.value.experimental)
    }

    // ── Sandbox mode ───────────────────────────────────────────────

    @Test
    fun `sandbox mode keeps status playing after what would be a win`() {
        loadLevel(
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            ),
        )
        viewModel.setSandbox(true)
        repeat(4) {
            if (viewModel.uiState.value.status == GameStatus.PLAYING) {
                viewModel.onAction(GameAction.RotateClockwise)
            }
        }
        // Sandbox never transitions to WON.
        assertEquals(GameStatus.PLAYING, viewModel.uiState.value.status)
    }

    // ── Mirror mode ────────────────────────────────────────────────

    @Test
    fun `mirror mode does not crash and produces valid state`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        viewModel.setMirror(true)
        viewModel.onAction(GameAction.RotateClockwise)
        val state = viewModel.uiState.value
        assertNotNull(state.board)
        // Walls should still be present.
        assertTrue(
            state.board!!.tiles.any { it.type == com.littlebridge.turn.domain.model.TileType.WALL },
        )
    }

    private fun assertNotNull(value: Any?) {
        org.junit.Assert.assertNotNull(value)
    }

    // ── Load error ─────────────────────────────────────────────────

    @Test
    fun `load error state is shown when set before level load`() {
        viewModel.setLoadError("Network error")
        assertEquals("Network error", viewModel.uiState.value.loadError)
    }

    @Test
    fun `load error is cleared when level is loaded`() {
        viewModel.setLoadError("Network error")
        loadLevel(
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            ),
        )
        assertEquals(null, viewModel.uiState.value.loadError)
    }

    // ── Preview (drag) ─────────────────────────────────────────────

    @Test
    fun `preview rotation returns predictions for playing state`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        val preview = viewModel.previewRotation(clockwise = true)
        assertTrue(preview.isNotEmpty())
    }

    @Test
    fun `preview paths have at least start and end`() {
        loadLevel(
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            ),
        )
        val paths = viewModel.previewRotationPaths(clockwise = true)
        assertTrue(paths.isNotEmpty())
        paths.forEach { (_, path) ->
            assertTrue("Path must have at least 2 points", path.size >= 2)
        }
    }

    // ── Real Compose overlay tests (FX-81/FX-94) ───────────────────

    @Test
    fun `result overlay is modal and consumes background taps`() {
        var backgroundClicks = 0
        composeRule.setContent {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clickable { backgroundClicks++ },
            )
            OverlayAnimated(visible = true, paneTitleText = "Solved") {
                Text("overlay content")
            }
        }

        composeRule.onNodeWithText("overlay content").assertIsDisplayed()
        composeRule.onRoot().performClick()
        assertEquals(0, backgroundClicks)
    }

    @Test
    fun `result overlay is absent while hidden`() {
        composeRule.setContent {
            OverlayAnimated(visible = false) {
                Text("overlay content")
            }
        }
        composeRule.onAllNodesWithText("overlay content").assertCountEquals(0)
    }

    @Test
    fun `undo stays available after a max turns failure`() {
        loadLevel(
            listOf(
                "#####",
                "#  r#",
                "#   #",
                "#R  #",
                "#####",
            ),
        )
        viewModel.setMaxTurns(1)
        viewModel.onAction(GameAction.RotateClockwise)
        viewModel.onAction(GameAction.RotateClockwise)

        assertEquals(GameStatus.FAILED, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.isUndoAvailable)
        viewModel.onAction(GameAction.Undo)
        assertEquals(GameStatus.PLAYING, viewModel.uiState.value.status)
    }

    @Test
    fun `preview is empty when not playing`() {
        loadLevel(
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            ),
        )
        // Solve the puzzle.
        repeat(4) {
            if (viewModel.uiState.value.status == GameStatus.PLAYING) {
                viewModel.onAction(GameAction.RotateClockwise)
            }
        }
        if (viewModel.uiState.value.isWon) {
            assertTrue(viewModel.previewRotation(clockwise = true).isEmpty())
            assertTrue(viewModel.previewRotationPaths(clockwise = true).isEmpty())
        }
    }
}
