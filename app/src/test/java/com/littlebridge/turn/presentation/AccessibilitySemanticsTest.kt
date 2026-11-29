package com.littlebridge.turn.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.littlebridge.turn.presentation.game.HintButton
import com.littlebridge.turn.presentation.game.components.GameResultOverlayHost
import com.littlebridge.turn.presentation.levels.MapBackButton
import com.littlebridge.turn.presentation.levels.MapNodeState
import com.littlebridge.turn.presentation.levels.MapNodeTouchTarget
import com.littlebridge.turn.presentation.levels.NodeBrushCache
import com.littlebridge.turn.presentation.levels.NodeVisualState
import com.littlebridge.turn.presentation.levels.mapNodeDescription
import com.littlebridge.turn.presentation.profile.ProfileTopBar
import com.littlebridge.turn.presentation.update.UpdateOverlayHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.pow

/**
 * Task 11 — accessibility semantics for the core flows (P1-14 / P2-13).
 *
 * These assertions target the *semantics tree*, not pixels: TalkBack must be
 * able to name every icon-only control, hear the level-map state that is
 * otherwise drawn only on a Canvas, reach the hint action on the same node
 * that carries its label, and never wander behind a blocking update sheet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AccessibilitySemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** 1. Every icon-only back button has a name and a click action. */
    @Test
    fun namedBackButtonsExposeBackDescriptionAndAreClickable() {
        var mapBackClicks = 0
        var profileBackClicks = 0

        composeRule.setContent {
            Column {
                MapBackButton(onBack = { mapBackClicks++ })
                ProfileTopBar(onBackClick = { profileBackClicks++ })
            }
        }

        val backButtons = composeRule.onAllNodesWithContentDescription("Back")
        backButtons.assertCountEquals(2)
        backButtons[0].assertHasClickAction().performClick()
        backButtons[1].assertHasClickAction().performClick()
        composeRule.runOnIdle {
            assertEquals(1, mapBackClicks)
            assertEquals(1, profileBackClicks)
        }
    }

    /** 2. Canvas-only level nodes expose their progression state to TalkBack. */
    @Test
    fun levelNodesExposeStateSpecificContentDescriptions() {
        val brushes =
            NodeBrushCache(
                radius = 18f,
                center = Offset(28f, 28f),
                glowBrush = Brush.radialGradient(listOf(Color.Gray, Color.Transparent)),
                faceBrushUnlocked = Brush.linearGradient(listOf(Color.Gray, Color.Gray)),
                faceBrushLocked = Brush.linearGradient(listOf(Color.DarkGray, Color.DarkGray)),
                crownPath = Path(),
            )

        composeRule.setContent {
            @Composable
            fun target(
                number: Int,
                state: MapNodeState,
                current: Boolean,
                visual: NodeVisualState,
            ) = MapNodeTouchTarget(
                description = mapNodeDescription(number, state, current),
                levelNumber = number,
                visualState = visual,
                nodeBrushes = brushes,
                breath = 0f,
                onTap = {},
                onLongPress = {},
            )

            Column {
                target(1, MapNodeState(), false, NodeVisualState.LOCKED)
                target(2, MapNodeState(isUnlocked = true, stars = 3), false, NodeVisualState.COMPLETED)
                target(3, MapNodeState(isUnlocked = true), true, NodeVisualState.CURRENT)
                target(4, MapNodeState(isUnlocked = true), false, NodeVisualState.AVAILABLE)
            }
        }

        composeRule.onNodeWithContentDescription("Level 1, locked").assertHasClickAction()
        composeRule.onNodeWithContentDescription("Level 2, completed 3 stars").assertHasClickAction()
        composeRule.onNodeWithContentDescription("Level 3, current, play").assertHasClickAction()
        composeRule.onNodeWithContentDescription("Level 4, play").assertHasClickAction()
    }

    /** 3. The hint's label and its click action live on the very same node. */
    @Test
    fun hintButtonIsClickableAndLabelledOnTheSameNode() {
        var hintClicks = 0
        composeRule.setContent {
            HintButton(enabled = true, hintLevel = 0, onClick = { hintClicks++ })
        }

        val hint = composeRule.onNodeWithContentDescription("Show a hint")
        hint.assertHasClickAction()
        hint.performClick()
        composeRule.runOnIdle { assertEquals(1, hintClicks) }
    }

    /** 4. A blocking update sheet hides the app's navigation from TalkBack. */
    @Test
    fun navSemanticsHiddenBehindForceUpdate() {
        var hideBehind by mutableStateOf(true)

        composeRule.setContent {
            UpdateOverlayHost(
                hideContentBehind = hideBehind,
                content = { Text("Nav destination") },
                overlay = { Text("Update required") },
            )
        }

        // The app subtree is marked hidden from accessibility while a
        // mandatory update is up; the overlay stays reachable in both states.
        val hiddenNav = SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility)
        composeRule.onNode(hiddenNav).assertExists()
        composeRule.onNodeWithText("Nav destination").assertIsDisplayed()
        composeRule.onNodeWithText("Update required").assertIsDisplayed()

        composeRule.runOnIdle { hideBehind = false }
        composeRule.onNode(hiddenNav).assertDoesNotExist()
        composeRule.onNodeWithText("Nav destination").assertIsDisplayed()
        composeRule.onNodeWithText("Update required").assertIsDisplayed()
    }

    /** 4b. FX-81 helper: a result overlay is a modal traversal stop. */
    @Test
    fun resultOverlayHostHidesBackgroundAndPrioritisesResultPane() {
        var modal by mutableStateOf(true)
        composeRule.setContent {
            GameResultOverlayHost(
                modal = modal,
                content = { Text("Board behind") },
                overlay = { Text("Solved result") },
            )
        }

        val hidden = SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility)
        composeRule.onNode(hidden).assertExists()
        composeRule.onNodeWithText("Solved result").assertExists()

        composeRule.runOnIdle { modal = false }
        composeRule.onNode(hidden).assertDoesNotExist()
        composeRule.onNodeWithText("Board behind").assertIsDisplayed()
        composeRule.onNodeWithText("Solved result").assertIsDisplayed()
    }

    /** 5. The two muted tokens clear WCAG AA small-text contrast on dark HUDs. */
    @Test
    fun mutedTokensMeetFourPointFiveToOneOnDarkSurfaces() {
        val darkSurfaces =
            listOf(
                com.littlebridge.turn.ui.theme.Night,
                com.littlebridge.turn.ui.theme.NightElevated,
                com.littlebridge.turn.ui.theme.BoardSurface,
                com.littlebridge.turn.ui.theme.BoardCell,
            )
        val tokens =
            listOf(
                "Mist" to com.littlebridge.turn.ui.theme.Mist,
                "OutlineSoft" to com.littlebridge.turn.ui.theme.OutlineSoft,
            )
        tokens.forEach { (name, foreground) ->
            darkSurfaces.forEach { background ->
                val ratio = contrastRatio(foreground, background)
                assertTrue(
                    "$name on $background is $ratio:1, below 4.5:1",
                    ratio >= 4.5f,
                )
            }
        }
    }

    private fun contrastRatio(
        foreground: androidx.compose.ui.graphics.Color,
        background: androidx.compose.ui.graphics.Color,
    ): Float {
        fun luminance(color: androidx.compose.ui.graphics.Color): Float {
            fun channel(value: Float): Float =
                if (value <= 0.04045f) {
                    value / 12.92f
                } else {
                    ((value + 0.055f) / 1.055f).pow(2.4f)
                }
            return 0.2126f * channel(color.red) +
                0.7152f * channel(color.green) +
                0.0722f * channel(color.blue)
        }
        val light = maxOf(luminance(foreground), luminance(background))
        val dark = minOf(luminance(foreground), luminance(background))
        return (light + 0.05f) / (dark + 0.05f)
    }
}
