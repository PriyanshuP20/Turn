package com.littlebridge.turn.presentation.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import com.littlebridge.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tap-to-play and drag-to-rotate must stay separate gestures on the preview. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeBoardGestureTest {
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

    private fun render(onClick: () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        // resumed = false isolates gestures from the auto-loop clock.
        composeRule.setContent {
            HomeBoardPreview(
                initialState = initial,
                onClick = onClick,
                reducedMotion = false,
                resumed = false,
                observers = HomePreviewObservers(onDemoState = { observed += it }),
            )
        }
        composeRule.mainClock.advanceTimeBy(16L)
    }

    @Test
    fun tapInvokesOnClick() {
        var taps = 0
        render(onClick = { taps++ })

        composeRule.onNodeWithTag("home_board_surface").performClick()
        composeRule.mainClock.advanceTimeBy(16L)

        assertEquals(1, taps)
        assertEquals(initial.rotation, observed.last().game.rotation)
    }

    @Test
    fun dragRotatesWithoutOnClick() {
        var taps = 0
        render(onClick = { taps++ })

        composeRule.onNodeWithTag("home_board_surface").performTouchInput { swipeRight() }
        composeRule.mainClock.advanceTimeBy(16L)

        assertEquals(0, taps)
        assertTrue(
            "Drag must rotate the real preview board: ${observed.last().game.rotation}",
            observed.last().game.rotation != initial.rotation,
        )
    }
}
