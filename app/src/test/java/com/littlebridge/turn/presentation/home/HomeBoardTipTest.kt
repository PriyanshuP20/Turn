package com.littlebridge.turn.presentation.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.littlebridge.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * FX-83: a Learn tap during the idle beat must not be reverted when the
 * delayed board transition writes its next state. The effect used to capture
 * the old `HomeDemoState` and copy it back over the new tip index.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeBoardTipTest {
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

    private val observed = mutableListOf<HomeDemoState>()

    private fun render() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            HomeBoardPreview(
                initialState = initial,
                onClick = {},
                reducedMotion = false,
                resumed = true,
                observers = HomePreviewObservers(onDemoState = { observed += it }),
            )
        }
        composeRule.mainClock.advanceTimeBy(16L)
    }

    private fun advance(timeMs: Long) {
        composeRule.mainClock.advanceTimeBy(timeMs)
        composeRule.mainClock.advanceTimeBy(16L)
    }

    @Test
    fun learnTapDuringIdleBeatSurvivesTheNextBoardTransition() {
        render()
        assertEquals(0, observed.last().tipIndex)

        // Still inside the 2.8s idle beat when the player taps Learn.
        advance(2_700L)
        assertEquals(HomeDemoPhase.PLAYING, observed.last().phase)
        composeRule.onNodeWithTag("home_learn_chip").performClick()
        composeRule.mainClock.advanceTimeBy(16L)
        assertEquals(1, observed.last().tipIndex)

        // The pending transition used to write the stale tip (0) back here.
        advance(200L)
        assertEquals(HomeDemoPhase.PLAYING, observed.last().phase)
        assertEquals("Tip overwritten by the stale beat state", 1, observed.last().tipIndex)

        // And it keeps surviving subsequent beats.
        advance(2_800L)
        assertTrue("Loop must keep running", observed.size > 3)
        assertEquals(1, observed.last().tipIndex)
    }
}
