package com.littlebridge.turn.presentation.home

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.R
import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.ui.theme.GameMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The living preview must really solve the showcased campaign puzzle, hold a
 * visible SOLVED beat, then reset — and conflicting signals must not corrupt
 * that beat.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeBoardLoopTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val initial =
        LevelParser.parseToGameState(
            "level_001",
            listOf(
                "#####",
                "##r.#",
                "#...#",
                "#.R##",
                "#####",
            ),
        )

    private val engine = GameEngine()
    private val observed = mutableListOf<HomeDemoState>()

    /** Renderer rotation + travel + impact, plus a three-frame margin at 60Hz. */
    private val revealDelay =
        GameMotion.BOARD_ROTATION_MS.toLong() +
            GameMotion.MAX_BALL_TRAVEL_MS +
            GameMotion.IMPACT_MS +
            60L

    private fun render(
        reducedMotion: Boolean = false,
        resumedState: MutableState<Boolean> = mutableStateOf(true),
        reducedMotionState: MutableState<Boolean> = mutableStateOf(reducedMotion),
        onManualPauseChanged: (Boolean) -> Unit = {},
    ) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            HomeBoardPreview(
                initialState = initial,
                onClick = {},
                reducedMotion = reducedMotionState.value,
                resumed = resumedState.value,
                observers =
                    HomePreviewObservers(
                        onDemoState = { observed += it },
                        onManualPauseChanged = onManualPauseChanged,
                    ),
            )
        }
        advance(16L)
    }

    /** One frame after the requested time so state emissions are observed too. */
    private fun advance(timeMs: Long) {
        composeRule.mainClock.advanceTimeBy(timeMs)
        composeRule.mainClock.advanceTimeBy(16L)
    }

    @Test
    fun selfSolvingLoopReachesSolvedAndResets() {
        render()

        // Level 1 solves after two real clockwise rotations (gravity UP),
        // then waits for the renderer to finish its visual travel.
        advance(2800L * 2 + revealDelay)
        assertTrue("Expected a SETTLING beat", observed.any { it.phase == HomeDemoPhase.SETTLING })
        val solved = observed.firstOrNull { it.phase == HomeDemoPhase.SOLVED }
        assertNotNull("Expected a visible SOLVED beat", solved)
        assertTrue("SOLVED must be a real target match", engine.isSolved(solved!!.game))

        advance(1200L + 100L)
        val reset = observed.firstOrNull { it.phase == HomeDemoPhase.RESET }
        assertNotNull("Expected a RESET frame after the SOLVED hold", reset)
        assertEquals(initial, reset!!.game)
    }

    @Test
    fun precedenceRules() {
        val resumed = mutableStateOf(true)
        val reducedMotion = mutableStateOf(false)
        render(resumedState = resumed, reducedMotionState = reducedMotion)

        advance(2800L * 2 + revealDelay + 100L)
        assertTrue(observed.any { it.phase == HomeDemoPhase.SOLVED })
        observed.clear()

        // A drag during SOLVED cuts the 1.2s beat short instead of waiting.
        composeRule.onNodeWithTag("home_board_surface").performTouchInput { swipeRight() }
        advance(16L)
        assertTrue(
            "Drag during SOLVED must emit RESET immediately: $observed",
            observed.any { it.phase == HomeDemoPhase.RESET },
        )

        // Background freezes the clock: no phase change while resumed is false.
        observed.clear()
        resumed.value = false
        advance(2800L + 1200L + 100L)
        assertTrue("Background must freeze timers: $observed", observed.isEmpty())

        // On return the manual pause must finish before the loop resumes —
        // the frozen phase is kept, never an old SOLVED frame.
        resumed.value = true
        advance(6000L + 100L)
        assertTrue("Resume must continue the loop: $observed", observed.isNotEmpty())
        assertEquals(HomeDemoPhase.PLAYING, observed.last().phase)

        // Reduced motion keeps the static preview phase no matter the clock.
        observed.clear()
        reducedMotion.value = true
        advance(16L)
        val staticPhase = observed.last().phase
        advance(2800L * 4 + 6000L)
        assertEquals(staticPhase, observed.last().phase)
        assertEquals(1, observed.size)
    }

    @Test
    fun settlingPhaseDelaysSolvedCaptionUntilVisualTravelCompletes() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val learningCaption = context.getString(R.string.home_learn_gravity)
        val solvedCaption = context.getString(R.string.home_solved_caption)
        // Hand-derived from the renderer's rotation + travel + impact budget
        // plus a three-frame margin at 60Hz. The caption must not lead it.
        val revealDelay =
            GameMotion.BOARD_ROTATION_MS.toLong() +
                GameMotion.MAX_BALL_TRAVEL_MS +
                GameMotion.IMPACT_MS +
                60L

        render()

        // Two real turns solve the board logically, but the renderer is still
        // rotating the board and animating the ball along its path.
        advance(2800L * 2 - 16L)
        assertEquals(HomeDemoPhase.SETTLING, observed.last().phase)
        assertTrue("SETTLING still holds real solved game state", engine.isSolved(observed.last().game))
        composeRule.onNodeWithTag("home_learn_caption").assertTextEquals(learningCaption)

        // Still inside the visual travel budget: no premature announcement.
        advance(revealDelay - 64L)
        assertEquals(HomeDemoPhase.SETTLING, observed.last().phase)
        composeRule.onNodeWithTag("home_learn_caption").assertTextEquals(learningCaption)

        // Only after the full reveal delay may the caption announce the solve.
        advance(64L)
        assertEquals(HomeDemoPhase.SOLVED, observed.last().phase)
        composeRule.onNodeWithTag("home_learn_caption").assertTextEquals(solvedCaption)

        // The visible SOLVED beat is still a full 1.2s, then RESET (which
        // immediately rolls into the next PLAYING frame).
        advance(1200L + 100L)
        val reset = observed.lastOrNull { it.phase == HomeDemoPhase.RESET }
        assertNotNull("Expected a RESET after the SOLVED hold", reset)
        assertEquals(initial, reset!!.game)
    }

    @Test
    fun dragDuringSettlingDoesNotRevealSolvedCaption() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val learningCaption = context.getString(R.string.home_learn_gravity)
        val solvedCaption = context.getString(R.string.home_solved_caption)
        val pauses = mutableListOf<Boolean>()
        render(onManualPauseChanged = { pauses += it })

        advance(2800L * 2 - 16L)
        assertEquals(HomeDemoPhase.SETTLING, observed.last().phase)
        val framesBeforeDrag = observed.size

        // Dragging while the renderer is still animating must be ignored: no
        // rotation, no phase change, no manual pause and no early caption.
        composeRule.onNodeWithTag("home_board_surface").performTouchInput { swipeRight() }
        advance(16L)
        assertEquals(HomeDemoPhase.SETTLING, observed.last().phase)
        assertEquals(framesBeforeDrag, observed.size)
        assertEquals(false, pauses.lastOrNull())
        composeRule.onNodeWithTag("home_learn_caption").assertTextEquals(learningCaption)

        // The normal reveal still completes after the full travel budget.
        advance(revealDelay + 64L)
        assertEquals(HomeDemoPhase.SOLVED, observed.last().phase)
        composeRule.onNodeWithTag("home_learn_caption").assertTextEquals(solvedCaption)
    }

    @Test
    fun reducedMotionStaticPreview() {
        render(reducedMotion = true)

        val static = observed.last()
        assertEquals(HomeDemoPhase.SOLVED, static.phase)
        assertTrue("Static preview must show a solved board", engine.isSolved(static.game))

        composeRule.onNodeWithTag("home_learn_caption").assertExists()
        composeRule.onNodeWithTag("home_learn_chip").performClick()
        advance(16L)
        assertEquals((static.tipIndex + 1) % HOME_LEARN_TIPS.size, observed.last().tipIndex)

        // Neither time nor a drag may move the reduced-motion board.
        composeRule.onNodeWithTag("home_board_surface").performTouchInput { swipeRight() }
        advance(2800L * 4 + 6000L)
        assertEquals(static.game, observed.last().game)
    }
}
