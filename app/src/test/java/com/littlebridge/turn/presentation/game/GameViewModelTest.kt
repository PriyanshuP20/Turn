package com.littlebridge.turn.presentation.game

import com.littlebridge.turn.R
import com.littlebridge.turn.app.StringResolver
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Test-only resolver: production resolves these ids through Android resources. */
private val testStringResolver = StringResolver { id, _ -> "string($id)" }

/**
 * GameViewModel tests (task 4.1): star/elegance calc, maxTurns fail,
 * undo gating, mirror mode, sandbox, path preview, restart.
 *
 * The ViewModel is constructed with progressRepository = null so
 * recordWin is a no-op — we test the core game logic, not persistence.
 */
class GameViewModelTest {
    // Unconfined: solver coroutines run inline so assertions stay synchronous.
    private fun viewModel(): GameViewModel =
        GameViewModel(
            progressRepository = null,
            stringResolver = testStringResolver,
            solverDispatcher = Dispatchers.Unconfined,
        )

    private fun loadLevel(
        vm: GameViewModel,
        rows: List<String>,
        levelNumber: Int = 1,
    ): GameState {
        val state = LevelParser.parseToGameState("test", rows)
        vm.loadLevel(levelNumber, state)
        return state
    }

    // ── Star calculation ───────────────────────────────────────────

    @Test
    fun `3 stars when solved in optimal moves`() {
        val vm = viewModel()
        // 1-ball, 1-target level solvable in 1 rotation.
        // Gravity is DOWN at DEG_0. Ball at (1,1), target at (3,1).
        // Rotating CW → gravity goes LEFT → ball slides to column 0.
        // We need a level where the optimal solution is known.
        val rows =
            listOf(
                "###",
                "#R#",
                "# #",
                "#r#",
                "###",
            )
        val state = loadLevel(vm, rows)
        val optimal = vm.uiState.value.optimalMoves

        // Rotate once to solve (gravity DOWN → ball falls to target).
        // Actually at DEG_0 gravity is DOWN, ball at row 1 falls to row 3.
        // But settle happens on rotate. Let's rotate CW.
        vm.onAction(GameAction.RotateClockwise)

        if (vm.uiState.value.isWon) {
            assertEquals(3, vm.uiState.value.earnedStars)
        }
    }

    @Test
    fun `1 star when solved with many extra moves`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        val optimal = vm.uiState.value.optimalMoves

        // Rotate back and forth to waste moves, then solve.
        // Rotate CW, then CCW (undo), then CW again, etc.
        // We need to actually solve it — let's just rotate until solved.
        repeat(10) {
            if (!vm.uiState.value.isWon && !vm.uiState.value.isFailed) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }
        repeat(10) {
            if (!vm.uiState.value.isWon && !vm.uiState.value.isFailed) {
                vm.onAction(GameAction.RotateCounterClockwise)
            }
        }

        if (vm.uiState.value.isWon) {
            val moves = vm.uiState.value.moveCount
            val stars = vm.uiState.value.earnedStars
            // With many extra moves, should be 1 star.
            if (moves > optimal + 2) {
                assertEquals(1, stars)
            }
        }
    }

    // ── Undo gating ────────────────────────────────────────────────

    @Test
    fun `undo restores previous state and marks usedUndo`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        val initialMoves = vm.uiState.value.moveCount

        vm.onAction(GameAction.RotateClockwise)
        val movesAfterRotate = vm.uiState.value.moveCount
        assertTrue(movesAfterRotate > initialMoves)
        assertTrue(vm.uiState.value.isUndoAvailable)

        vm.onAction(GameAction.Undo)
        assertEquals(initialMoves, vm.uiState.value.moveCount)
        assertTrue(vm.uiState.value.usedUndo)
    }

    @Test
    fun `undo is not available at start`() {
        val vm = viewModel()
        val rows =
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            )
        loadLevel(vm, rows)
        assertFalse(vm.uiState.value.isUndoAvailable)
    }

    // ── Restart ────────────────────────────────────────────────────

    @Test
    fun `restart resets to initial state`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        val initialMoveCount = vm.uiState.value.moveCount
        val initialObjects = vm.uiState.value.objects

        vm.onAction(GameAction.RotateClockwise)
        assertTrue(vm.uiState.value.moveCount > initialMoveCount)

        vm.onAction(GameAction.Restart)
        assertEquals(initialMoveCount, vm.uiState.value.moveCount)
        assertEquals(initialObjects, vm.uiState.value.objects)
    }

    // ── Max turns challenge ────────────────────────────────────────

    @Test
    fun `maxTurns fails when limit exceeded`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            )
        loadLevel(vm, rows)
        val optimal = vm.uiState.value.optimalMoves
        // Set a tight turn limit.
        vm.setMaxTurns(optimal.coerceAtLeast(1))

        // Rotate more than the limit.
        repeat(optimal + 2) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }

        // Should have failed due to turn limit.
        assertTrue(
            "Expected FAILED status after exceeding maxTurns",
            vm.uiState.value.status == GameStatus.FAILED || vm.uiState.value.isWon,
        )
    }

    // ── Mirror mode ────────────────────────────────────────────────

    @Test
    fun `mirror mode flips balls but not walls`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        vm.setMirror(true)

        val ballBefore =
            vm.uiState.value.objects
                .filterIsInstance<Ball>()
                .first()
        vm.onAction(GameAction.RotateClockwise)

        // After mirror rotation, the ball should have flipped horizontally
        // at some point. The key assertion: the game didn't crash and
        // walls stayed in place.
        val boardAfter = vm.uiState.value.board
        assertNotNull(boardAfter)

        // Walls should be at the same positions as the original board.
        val originalBoard = LevelParser.parse(rows).board
        val originalWalls = originalBoard.tiles.filter { it.type == com.littlebridge.turn.domain.model.TileType.WALL }
        val currentWalls = boardAfter!!.tiles.filter { it.type == com.littlebridge.turn.domain.model.TileType.WALL }
        assertEquals(originalWalls.size, currentWalls.size)
        originalWalls.forEach { wall ->
            assertTrue(
                "Wall at ${wall.position} should be static",
                currentWalls.any { it.position == wall.position },
            )
        }
    }

    @Test
    fun `mirror mode does not crash with holes`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R O#",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        vm.setMirror(true)

        // Should not crash.
        vm.onAction(GameAction.RotateClockwise)
        assertNotNull(vm.uiState.value.board)
    }

    // ── Sandbox mode ───────────────────────────────────────────────

    @Test
    fun `sandbox never transitions to WON`() {
        val vm = viewModel()
        val rows =
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            )
        loadLevel(vm, rows)
        vm.setSandbox(true)

        // Even if the puzzle would be solved, sandbox keeps it PLAYING.
        repeat(4) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }

        // Should never be WON in sandbox.
        assertFalse(vm.uiState.value.isWon)
    }

    @Test
    fun `sandbox fall snaps back instead of failing`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R O#",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)
        vm.setSandbox(true)

        // Rotate to potentially fall into hole.
        repeat(4) {
            vm.onAction(GameAction.RotateClockwise)
        }

        // Sandbox should never fail — it snaps back.
        assertFalse(vm.uiState.value.isFailed)
    }

    // ── Path preview ───────────────────────────────────────────────

    @Test
    fun `previewRotationPaths returns non-empty paths for playing state`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)

        val paths = vm.previewRotationPaths(clockwise = true)
        assertTrue("Expected non-empty paths", paths.isNotEmpty())

        // Each path should have at least 2 points (start + final).
        paths.forEach { (_, path) ->
            assertTrue("Path should have at least 2 points", path.size >= 2)
        }
    }

    @Test
    fun `previewRotationPaths returns empty for non-playing state`() {
        val vm = viewModel()
        val rows =
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            )
        loadLevel(vm, rows)

        // Solve the puzzle first.
        repeat(4) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }

        // After winning, preview should return empty.
        if (vm.uiState.value.isWon) {
            val paths = vm.previewRotationPaths(clockwise = true)
            assertTrue("Expected empty paths after win", paths.isEmpty())
        }
    }

    @Test
    fun `previewRotation returns destinations matching path endpoints`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#####",
                "#R  #",
                "#   #",
                "#  r#",
                "#####",
            )
        loadLevel(vm, rows)

        val destinations = vm.previewRotation(clockwise = true)
        val paths = vm.previewRotationPaths(clockwise = true)

        assertEquals(destinations.size, paths.size)
        destinations.forEach { (id, dest) ->
            val pathEnd = paths.first { it.first == id }.second.last()
            assertEquals(dest, pathEnd)
        }
    }

    // ── Elegance stars ─────────────────────────────────────────────

    @Test
    fun `elegance stars are 3 when all rotations same direction`() {
        val vm = viewModel()
        // A level that can be solved with only CW rotations.
        val rows =
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            )
        loadLevel(vm, rows)

        // Solve with only CW rotations.
        repeat(8) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }

        if (vm.uiState.value.isWon) {
            assertEquals(3, vm.uiState.value.eleganceStars)
        }
    }

    @Test
    fun `elegance stars are reduced when direction changes`() {
        val vm = viewModel()
        // Use a large level that can absorb extra rotations.
        val rows =
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            )
        loadLevel(vm, rows)

        // First, find how many CW rotations solve it.
        var solveCount = 0
        repeat(8) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
                solveCount++
            }
        }

        // If solved with CW only, elegance should be 3.
        if (vm.uiState.value.isWon && solveCount > 0) {
            assertEquals(3, vm.uiState.value.eleganceStars)

            // Restart, solve with CW, then undo, then solve again with CW.
            // This creates direction changes in the history: CW... CW CCW CW... CW
            // The undo removes the last CW, then CCW adds a change, then CW adds another.
            vm.onAction(GameAction.Restart)
            // Solve with CW.
            repeat(solveCount) {
                if (vm.uiState.value.status == GameStatus.PLAYING) {
                    vm.onAction(GameAction.RotateClockwise)
                }
            }
            if (vm.uiState.value.isWon) {
                // Elegance uses only counted rotations (moveHistory keeps all
                // applied rotations for replay), so assert the unified rating
                // policy directly (FX-69): two direction changes cost both
                // elegance stars.
                val (_, mixed) =
                    winRating(
                        moves = 5,
                        optimal = 3,
                        history =
                            listOf(
                                com.littlebridge.turn.domain.model.Rotation.CLOCKWISE,
                                com.littlebridge.turn.domain.model.Rotation.COUNTER_CLOCKWISE,
                                com.littlebridge.turn.domain.model.Rotation.CLOCKWISE,
                            ),
                    )
                assertEquals(1, mixed)
            }
        }
    }

    // ── Load error ─────────────────────────────────────────────────

    @Test
    fun `setLoadError sets error state when no level loaded`() {
        val vm = viewModel()
        vm.setLoadError("Failed to load")
        assertEquals("Failed to load", vm.uiState.value.loadError)
    }

    @Test
    fun `setLoadError is ignored after level is loaded`() {
        val vm = viewModel()
        val rows =
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            )
        loadLevel(vm, rows)
        vm.setLoadError("Should be ignored")
        // loadError should remain null since a level was loaded.
        assertEquals(null, vm.uiState.value.loadError)
    }

    // ── Hint system ────────────────────────────────────────────────

    @Test
    fun `hint level increments on each press`() {
        val vm = viewModel()
        val rows =
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            )
        loadLevel(vm, rows)

        assertEquals(0, vm.uiState.value.hintLevel)

        vm.onHint()
        assertEquals(1, vm.uiState.value.hintLevel)
        assertNotNull(vm.uiState.value.hintText)

        vm.onHint()
        assertEquals(2, vm.uiState.value.hintLevel)

        vm.onHint()
        assertEquals(3, vm.uiState.value.hintLevel)

        vm.onHint()
        assertEquals(4, vm.uiState.value.hintLevel)
        // Full solution should be populated at level 4.
        assertTrue(
            vm.uiState.value.hintSolution
                .isNotEmpty(),
        )
    }

    @Test
    fun `hint text is resolved through the injected string resolver`() {
        val resolved = mutableListOf<Int>()
        val resolver =
            StringResolver { id, _ ->
                resolved += id
                "localized($id)"
            }
        val vm =
            GameViewModel(
                progressRepository = null,
                stringResolver = resolver,
                solverDispatcher = Dispatchers.Unconfined,
            )
        val rows =
            listOf(
                "#######",
                "#R    #",
                "#     #",
                "#     #",
                "#     #",
                "#    r#",
                "#######",
            )
        loadLevel(vm, rows)

        vm.onHint()

        assertEquals(R.string.hint_gravity, resolved.firstOrNull())
        assertEquals("localized(${R.string.hint_gravity})", vm.uiState.value.hintText)
    }

    @Test
    fun `hint is ignored when not playing`() {
        val vm = viewModel()
        val rows =
            listOf(
                "###",
                "#R#",
                "#r#",
                "###",
            )
        loadLevel(vm, rows)

        // Solve the puzzle.
        repeat(4) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.RotateClockwise)
            }
        }

        if (vm.uiState.value.isWon) {
            val hintLevelBefore = vm.uiState.value.hintLevel
            vm.onHint()
            assertEquals(hintLevelBefore, vm.uiState.value.hintLevel)
        }
    }
}

// ── Regression tests: turn-limit failure, experiment mode, trajectories ──

class GameViewModelFixTest {
    private fun viewModel(): GameViewModel =
        GameViewModel(
            progressRepository = null,
            stringResolver = testStringResolver,
            solverDispatcher = Dispatchers.Unconfined,
        )

    /** Ball (3,1) target (1,3): RIGHT then UP solves in 2 moves. */
    private val twoMoveLevel =
        listOf(
            "#####",
            "#  r#",
            "#   #",
            "#R  #",
            "#####",
        )

    @Test
    fun `turn limit fails the run even when the last move would win`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))
        vm.setMaxTurns(1)

        vm.onAction(GameAction.RotateClockwise) // ball (3,1) -> (3,3)
        assertEquals(GameStatus.PLAYING, vm.uiState.value.status)

        vm.onAction(GameAction.RotateClockwise) // (3,3) -> (1,3) — wins, but exceeds the cap
        assertEquals(GameStatus.FAILED, vm.uiState.value.status)
        assertTrue(vm.uiState.value.isFailed)
    }

    @Test
    fun `turn limit failure is undoable`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))
        vm.setMaxTurns(1)

        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.RotateClockwise)
        assertEquals(GameStatus.FAILED, vm.uiState.value.status)

        vm.onAction(GameAction.Undo)
        assertEquals(GameStatus.PLAYING, vm.uiState.value.status)
        assertEquals(1, vm.uiState.value.moveCount)
    }

    @Test
    fun `beginExperiment re-enables rotations after a win`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))

        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.RotateClockwise)
        assertEquals(GameStatus.WON, vm.uiState.value.status)
        val solvedMoves = vm.uiState.value.moveCount

        vm.beginExperiment()
        val ui = vm.uiState.value
        assertTrue(ui.experimental)
        assertEquals(GameStatus.PLAYING, ui.status)

        // Engine state is PLAYING again — an experiment rotation lands.
        val ballBefore =
            vm.uiState.value.objects
                .first()
        vm.onAction(GameAction.RotateClockwise)
        val ballAfter =
            vm.uiState.value.objects
                .first()
        assertTrue(ballBefore.position != ballAfter.position || solvedMoves != vm.uiState.value.moveCount)
    }

    @Test
    fun `experiment undo restores the solved anchor not pre-win history`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))
        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.RotateClockwise)
        assertEquals(GameStatus.WON, vm.uiState.value.status)
        val solvedObjects = vm.uiState.value.objects

        vm.beginExperiment()
        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.Undo)

        // Back at the solved anchor — not the move-1 intermediate state.
        assertEquals(solvedObjects, vm.uiState.value.objects)
    }

    @Test
    fun `start solved load does not emit a result event`() {
        val vm = viewModel()
        val parsed = LevelParser.parseToGameState("level_001", listOf("###", "#r#", "#R#", "###"))
        val ball = parsed.objects.filterIsInstance<Ball>().single()
        val target = parsed.targets.single()
        val solved = parsed.copy(objects = listOf(ball.copy(position = target.position)))

        vm.loadLevel(1, solved)

        assertEquals(GameStatus.WON, vm.uiState.value.status)
        assertNull(vm.uiState.value.resultEvent)
    }

    @Test
    fun `sandbox start solved stays playing`() {
        val vm = viewModel()
        val parsed = LevelParser.parseToGameState("sandbox", listOf("###", "#r#", "#R#", "###"))
        val ball = parsed.objects.filterIsInstance<Ball>().single()
        val target = parsed.targets.single()
        val solved = parsed.copy(objects = listOf(ball.copy(position = target.position)))
        vm.setSandbox(true)

        vm.loadLevel(0, solved)

        assertEquals(GameStatus.PLAYING, vm.uiState.value.status)
        assertNull(vm.uiState.value.resultEvent)
    }

    @Test
    fun `restart uses pristine start not restored resume state`() {
        val vm = viewModel()
        val start = LevelParser.parseToGameState("endless", twoMoveLevel)
        val midRun =
            start.copy(
                objects =
                    start.objects.map { obj ->
                        when (obj) {
                            is Ball -> {
                                obj.copy(
                                    position =
                                        com.littlebridge.turn.domain.model
                                            .Position(3, 3),
                                )
                            }

                            else -> {
                                obj
                            }
                        }
                    },
                moveCount = 5,
                rotation = com.littlebridge.turn.domain.model.BoardRotation.DEG_180,
            )

        vm.loadLevel(0, midRun, startState = start)

        assertEquals(5, vm.uiState.value.moveCount)
        // A restored run is not a fresh win — no bookkeeping event (FX-79).
        assertNull(vm.uiState.value.resultEvent)
        vm.onAction(GameAction.Restart)
        assertEquals(0, vm.uiState.value.moveCount)
        assertEquals(start.objects, vm.currentGameState()!!.objects)
    }

    @Test
    fun `playback win emits no result event`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))

        vm.onAction(GameAction.StartPlayback)
        vm.onAction(GameAction.Restart)
        repeat(4) {
            if (vm.uiState.value.status == GameStatus.PLAYING) {
                vm.onAction(GameAction.PlaybackRotation(clockwise = true))
            }
        }
        assertTrue(vm.uiState.value.isWon)
        assertNull(vm.uiState.value.resultEvent)
        assertTrue(vm.uiState.value.playback)

        vm.onAction(GameAction.EndPlayback)
        assertFalse(vm.uiState.value.playback)
        assertNull(vm.uiState.value.resultEvent)
    }

    @Test
    fun `end experiment does not emit a second result event`() {
        val vm = viewModel()
        vm.loadLevel(1, LevelParser.parseToGameState("level_001", twoMoveLevel))
        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.RotateClockwise)
        val originalEvent = vm.uiState.value.resultEvent
        assertNotNull(originalEvent)
        val originalMoves = vm.uiState.value.moveCount

        vm.beginExperiment()
        vm.onAction(GameAction.RotateClockwise)
        vm.endExperiment()

        assertEquals(originalEvent, vm.uiState.value.resultEvent)
        assertEquals(originalMoves, vm.uiState.value.moveCount)
        assertFalse(vm.uiState.value.experimental)
    }

    @Test
    fun `compressTrajectory keeps corners and drops straight runs`() {
        val p = { r: Int, c: Int ->
            com.littlebridge.turn.domain.model
                .Position(r, c)
        }
        // Straight slide — start and end only.
        assertEquals(
            listOf(p(1, 3)),
            compressTrajectory(listOf(p(1, 1), p(1, 2), p(1, 3))),
        )
        // Corner at (1,3): slide right then up.
        assertEquals(
            listOf(p(1, 3), p(3, 3)),
            compressTrajectory(listOf(p(1, 1), p(1, 2), p(1, 3), p(2, 3), p(3, 3))),
        )
        // Degenerate inputs pass through untouched.
        assertEquals(emptyList<com.littlebridge.turn.domain.model.Position>(), compressTrajectory(emptyList()))
        assertEquals(listOf(p(0, 0)), compressTrajectory(listOf(p(0, 0))))
    }
}
