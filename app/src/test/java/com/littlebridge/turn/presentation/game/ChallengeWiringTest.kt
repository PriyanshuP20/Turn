package com.littlebridge.turn.presentation.game

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.app.PersistedGameState
import com.littlebridge.turn.app.StringResolver
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Position
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * FX-23 / challenge wiring: challenge flags are ViewModel state, applied on
 * every load, and enforced in the action itself — not just by a disabled button.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeWiringTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val resolver = StringResolver { id, _ -> "string($id)" }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(progressRepository: ProgressRepository? = null): GameViewModel =
        GameViewModel(
            progressRepository = progressRepository,
            stringResolver = resolver,
            solverDispatcher = Dispatchers.Unconfined,
        )

    @Test
    fun mirrorFlagSurvivesLoad() {
        val vm = viewModel()
        // A ball boxed in by the wall at (4,2): a rightward rotation alone
        // cannot move it, but MIRROR reflects it to column 4 where it sticks.
        val state =
            LevelParser.parseToGameState(
                "mirror",
                listOf(
                    "######",
                    "#r   #",
                    "#    #",
                    "#    #",
                    "#R#  #",
                    "######",
                ),
            )
        // GameScreen's challenge effect can run before the level-load effect.
        vm.setMirror(true)
        vm.loadLevel(1, state)

        assertTrue(vm.currentGameState()!!.mirrorMode)
        vm.onAction(GameAction.RotateClockwise)

        val ball =
            vm
                .currentGameState()!!
                .objects
                .filterIsInstance<Ball>()
                .single()
        assertEquals(Position(4, 4), ball.position)
    }

    @Test
    fun setMirrorIsIdentityPreservingWhenUnchanged() {
        val vm = viewModel()
        val state =
            LevelParser.parseToGameState(
                "mirror",
                listOf("###", "#r#", "#R#", "###"),
            )
        vm.setMirror(true)
        vm.loadLevel(1, state)
        val anchor = vm.currentGameState()!!

        // A repeated LaunchedEffect emission must not rebuild the anchor —
        // solver/preview guards rely on state identity.
        vm.setMirror(true)
        assertSame(anchor, vm.currentGameState())
    }

    @Test
    fun maxTurnsSurvivesReloadAndRestore() {
        val vm = viewModel()
        val state =
            LevelParser.parseToGameState(
                "capped",
                listOf(
                    "#####",
                    "#R  #",
                    "#   #",
                    "#  r#",
                    "#####",
                ),
            )
        vm.setMaxTurns(7)
        vm.loadLevel(1, state)

        assertEquals(7, vm.uiState.value.maxTurns)

        val json = Json { ignoreUnknownKeys = true }
        val persisted = PersistedGameState.from(vm.currentGameState()!!, maxTurns = vm.currentMaxTurns())
        val restored =
            json.decodeFromString(
                PersistedGameState.serializer(),
                json.encodeToString(PersistedGameState.serializer(), persisted),
            )
        val reloaded = viewModel()
        reloaded.setMaxTurns(restored.maxTurns)
        reloaded.loadLevel(1, restored.applyTo(state))

        assertEquals(7, reloaded.uiState.value.maxTurns)
    }

    @Test
    fun maxTurnsUseSolverOptimumNotDeclaredPar() =
        runTest {
            // Hold the solver so the par-only first frame is observable: the
            // cap must stay unarmed until the real optimum lands.
            val dispatcher = StandardTestDispatcher(testScheduler)
            val vm =
                GameViewModel(
                    stringResolver = resolver,
                    solverDispatcher = dispatcher,
                )
            val state =
                LevelParser
                    .parseToGameState(
                        "capped",
                        listOf(
                            "####",
                            "#r #",
                            "# R#",
                            "####",
                        ),
                    ).copy(declaredMaxMoves = 9)
            vm.loadLevel(1, state)

            assertEquals(9, vm.uiState.value.optimalMoves)
            assertFalse(vm.uiState.value.solverCompleted)
            assertEquals(-1, resolveMaxTurns(vm.uiState.value, restoredCap = -1))

            runCurrent() // solver lands with the true optimum

            assertEquals(2, vm.uiState.value.optimalMoves)
            assertTrue(vm.uiState.value.solverCompleted)
            val cap = resolveMaxTurns(vm.uiState.value, restoredCap = -1)
            assertEquals(4, cap)
            assertNotEquals(11, cap)
            vm.setMaxTurns(cap)
            assertEquals(4, vm.currentMaxTurns())
        }

    @Test
    fun maxTurnsRemainArmedAfterFirstRotation() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val vm =
                GameViewModel(
                    stringResolver = resolver,
                    solverDispatcher = dispatcher,
                )
            val state =
                LevelParser
                    .parseToGameState(
                        "capped",
                        listOf(
                            "####",
                            "#r #",
                            "# R#",
                            "####",
                        ),
                    ).copy(declaredMaxMoves = 9)
            vm.loadLevel(1, state)

            // Effect before the solver lands: par-only frame arms no cap.
            vm.setMaxTurns(resolveMaxTurns(vm.uiState.value, restoredCap = -1))
            assertEquals(-1, vm.currentMaxTurns())

            runCurrent()

            val armed = resolveMaxTurns(vm.uiState.value, restoredCap = -1)
            assertEquals(4, armed)
            vm.setMaxTurns(armed)
            assertEquals(4, vm.uiState.value.maxTurns)

            vm.onAction(GameAction.RotateClockwise)

            assertTrue(vm.uiState.value.solverCompleted)
            assertEquals(4, vm.uiState.value.maxTurns)
            assertEquals(4, vm.currentMaxTurns())

            // The effect re-runs after the action rebuild — arming must be
            // idempotent, not disarm the live cap.
            vm.setMaxTurns(resolveMaxTurns(vm.uiState.value, restoredCap = -1))
            assertEquals(4, vm.currentMaxTurns())
            assertNotEquals(-1, vm.currentMaxTurns())
        }

    @Test
    fun solverCompletedSurvivesUndoAndRestart() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            val vm =
                GameViewModel(
                    stringResolver = resolver,
                    solverDispatcher = dispatcher,
                )
            vm.loadLevel(
                1,
                LevelParser
                    .parseToGameState(
                        "capped",
                        listOf(
                            "####",
                            "#r #",
                            "# R#",
                            "####",
                        ),
                    ).copy(declaredMaxMoves = 9),
            )
            runCurrent()
            assertTrue(vm.uiState.value.solverCompleted)

            vm.onAction(GameAction.RotateClockwise)
            assertTrue(vm.uiState.value.solverCompleted)
            vm.onAction(GameAction.Undo)
            assertTrue(vm.uiState.value.solverCompleted)
            vm.onAction(GameAction.Restart)
            assertTrue(vm.uiState.value.solverCompleted)
            assertEquals(2, vm.uiState.value.optimalMoves)
        }

    @Test
    fun restoredMaxTurnsCapWinsOverSolverOptimum() {
        val ui = GameUiState(optimalMoves = 2, solverCompleted = true)
        assertEquals(9, resolveMaxTurns(ui, restoredCap = 9))
    }

    @Test
    fun undoBlockedWhenLevelDisallowsIt() {
        val vm = viewModel()
        val state =
            LevelParser
                .parseToGameState(
                    "no_undo",
                    listOf(
                        "#####",
                        "#R  #",
                        "#   #",
                        "#  r#",
                        "#####",
                    ),
                ).copy(allowUndo = false)
        vm.loadLevel(1, state)

        vm.onAction(GameAction.RotateClockwise)
        val afterRotate = vm.currentGameState()!!
        assertTrue(afterRotate.history.isNotEmpty())

        vm.onAction(GameAction.Undo)

        assertSame(afterRotate, vm.currentGameState())
        assertEquals(afterRotate.moveCount, vm.uiState.value.moveCount)
        assertEquals(afterRotate.history.size, vm.uiState.value.moveHistory.size)
        assertFalse(vm.uiState.value.usedUndo)
    }

    @Test
    fun sandboxStartSolvedStaysPlaying() {
        val vm = viewModel()
        val parsed =
            LevelParser.parseToGameState(
                "sandbox",
                listOf("###", "#r#", "#R#", "###"),
            )
        val ball = parsed.objects.filterIsInstance<Ball>().single()
        val target = parsed.targets.single()
        vm.setSandbox(true)
        vm.loadLevel(0, parsed.copy(objects = listOf(ball.copy(position = target.position))))

        assertEquals(GameStatus.PLAYING, vm.uiState.value.status)
        assertNull(vm.uiState.value.resultEvent)
    }

    @Test
    fun playbackWinDoesNotRecordCampaignProgress() =
        runTest {
            Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
            val repo = ProgressRepository(context)
            val vm = viewModel(repo)
            val state =
                LevelParser.parseToGameState(
                    "level_001",
                    listOf(
                        "#####",
                        "#  r#",
                        "#   #",
                        "#R  #",
                        "#####",
                    ),
                )
            vm.loadLevel(1, state)

            vm.onAction(GameAction.StartPlayback)
            vm.onAction(GameAction.Restart)
            repeat(4) {
                if (vm.uiState.value.status == GameStatus.PLAYING) {
                    vm.onAction(GameAction.PlaybackRotation(clockwise = true))
                }
            }
            assertTrue(vm.uiState.value.isWon)
            assertNull(vm.uiState.value.resultEvent)
            assertEquals(Int.MAX_VALUE, repo.getLevelProgress("level_001").first().bestMoves)

            vm.onAction(GameAction.EndPlayback)
            assertNull(vm.uiState.value.resultEvent)
        }

    @Test
    fun realWinEmitsOneResultEvent() {
        val vm = viewModel()
        vm.loadLevel(
            1,
            LevelParser.parseToGameState(
                "level_001",
                listOf(
                    "#####",
                    "#  r#",
                    "#   #",
                    "#R  #",
                    "#####",
                ),
            ),
        )
        vm.onAction(GameAction.RotateClockwise)
        vm.onAction(GameAction.RotateClockwise)
        val event = vm.uiState.value.resultEvent
        assertNotNull(event)
        assertTrue(event!!.won)
        vm.endExperiment() // no-op when not experimenting — must not duplicate
        assertEquals(event, vm.uiState.value.resultEvent)
    }

    @Test
    fun startSolvedStateTransitionsToWonAtZeroMoves() =
        runTest {
            Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
            val repo = ProgressRepository(context)
            val vm = viewModel(progressRepository = repo)
            val parsed =
                LevelParser.parseToGameState(
                    "level_001",
                    listOf("###", "#r#", "#R#", "###"),
                )
            val ball = parsed.objects.filterIsInstance<Ball>().single()
            val target = parsed.targets.single()
            val solved = parsed.copy(objects = listOf(ball.copy(position = target.position)))

            vm.loadLevel(1, solved)

            assertEquals(GameStatus.WON, vm.uiState.value.status)
            assertEquals(0, vm.uiState.value.moveCount)
            // A load is not a win: no campaign progress may be recorded.
            assertEquals(Int.MAX_VALUE, repo.getLevelProgress("level_001").first().bestMoves)
        }
}
