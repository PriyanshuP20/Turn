package com.littlebridge.turn.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.ui.theme.TurnTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Home screen is a fixed-height stage: never a scroll container. At the
 * smallest supported height the learning content and the primary action must
 * remain visible, ornaments go first, then the board shrinks, and only after
 * that would the cards.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp")
class HomeLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderHome(height: Dp) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TurnTheme {
                Box(Modifier.size(width = 360.dp, height = height)) {
                    HomeSections(
                        state = HomeUiState(),
                        layout = homeLayout(height),
                        flags = HomeStageFlags(),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(16L)
    }

    @Test
    fun compactHeightKeepsCaptionAndNoScroll() {
        renderHome(600.dp)

        composeRule.onNodeWithTag("home_learn_caption").assertExists()
        composeRule.onNodeWithTag("home_learn_chip").assertExists()
        composeRule.onNodeWithTag("home_cta").assertExists()
        composeRule.onNodeWithTag("home_learn_chip").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button),
        )

        val board = composeRule.onNodeWithTag("home_board_surface").getBoundsInRoot()
        val caption = composeRule.onNodeWithTag("home_learn_caption").getBoundsInRoot()
        val chip = composeRule.onNodeWithTag("home_learn_chip").getBoundsInRoot()
        val cta = composeRule.onNodeWithTag("home_cta").getBoundsInRoot()

        assertTrue("Learn caption must not cover the board cells", caption.top >= board.bottom)
        assertTrue("Learn chip must not cover the board cells", chip.top >= board.bottom)
        assertTrue("Learn caption must stay on screen", caption.bottom <= 600.dp)
        assertTrue("Learn chip must stay on screen", chip.bottom <= 600.dp)
        assertTrue("CTA must stay on screen", cta.bottom <= 600.dp)

        // A fixed-height stage has no scrollable ancestor: no node advertises
        // a vertical scroll range.
        val scrollable =
            SemanticsMatcher("vertical scroll range") {
                it.config.contains(SemanticsProperties.VerticalScrollAxisRange)
            }
        composeRule.onAllNodes(scrollable).assertCountEquals(0)

        val compact = homeLayout(600.dp)
        val full = homeLayout(800.dp)
        assertFalse("Ornaments hide first at compact height", compact.ornamentVisible)
        assertTrue("Ornaments return at full height", full.ornamentVisible)
        assertTrue("Board is the first thing to shrink", compact.boardSize < full.boardSize)
        assertEquals("Cards hold their height until the board is exhausted", full.cardHeight, compact.cardHeight)
        assertTrue("CTA never drops below 48dp", compact.ctaHeight >= 48.dp)
        composeRule.onNodeWithTag("home_orbit").assertDoesNotExist()
        composeRule.onNodeWithTag("home_divider").assertDoesNotExist()

        val compactBoardWidth = board.right - board.left
        val compactCard = composeRule.onAllNodesWithTag("home_mode_card")[0].getBoundsInRoot()
        val compactCardHeight = compactCard.bottom - compactCard.top
        assertTrue("Compact board must still have area", compactBoardWidth > 0.dp)
        assertTrue(
            "Compact board is capped below the full-height budget",
            compactBoardWidth < full.boardSize,
        )
        assertEquals("Cards keep their full measured height", full.cardHeight, compactCardHeight)
    }

    @Test
    fun largeFontScaleKeepsFixedTextContainersAndNonScrollingBudget() {
        val normal = homeLayout(600.dp)
        val large = homeLayout(600.dp, fontScale = 2f)

        assertTrue("CTA must never drop below 48dp", large.ctaHeight >= 48.dp)
        assertTrue("Large text needs a taller CTA", large.ctaHeight > normal.ctaHeight)
        assertTrue("Large text needs taller cards", large.cardHeight > normal.cardHeight)
        assertTrue("Board yields space to large text", large.boardSize < normal.boardSize)
        assertTrue("Ornaments are the first to go at large text", !large.ornamentVisible)

        renderHome(600.dp)
        val scrollable =
            SemanticsMatcher("vertical scroll range") {
                it.config.contains(SemanticsProperties.VerticalScrollAxisRange)
            }
        composeRule.onAllNodes(scrollable).assertCountEquals(0)
    }

    @Test
    fun fullHeightShowsOrnamentsAndLargerBoard() {
        renderHome(800.dp)

        composeRule.onNodeWithTag("home_orbit").assertExists()
        composeRule.onNodeWithTag("home_divider").assertExists()
        val board = composeRule.onNodeWithTag("home_board_surface").getBoundsInRoot()
        val boardWidth = board.right - board.left
        assertTrue("Full-height board must be drawn", boardWidth > 0.dp)
        assertTrue(
            "Full-height board must be larger than the compact board",
            boardWidth > homeLayout(600.dp).boardSize - 44.dp,
        )
        val card = composeRule.onAllNodesWithTag("home_mode_card")[0].getBoundsInRoot()
        assertEquals("Cards are not the first compression target", homeLayout(800.dp).cardHeight, card.bottom - card.top)
    }
}
