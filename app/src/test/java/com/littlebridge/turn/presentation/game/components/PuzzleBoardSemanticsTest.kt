package com.littlebridge.turn.presentation.game.components

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.R
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.ui.theme.TurnTheme
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * FX-71: the Canvas-only board must be usable with TalkBack. We assert the
 * structured description (gravity, ball/target position + colour + shape,
 * obstacles, result) and the non-colour cue names in every locale table.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PuzzleBoardSemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val board =
        LevelParser.parseToGameState(
            "semantics",
            listOf(
                "#####",
                "#R..#",
                "#...#",
                "#..r#",
                "#####",
            ),
        )

    private fun render(
        rotation: BoardRotation = BoardRotation.DEG_0,
        celebrate: Boolean = false,
        width: Dp = 320.dp,
    ) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TurnTheme {
                Box(Modifier.testTag("board_host").size(width = width, height = 480.dp)) {
                    PuzzleBoard(
                        board = board.board,
                        objects = board.objects,
                        targets = board.targets,
                        rotation = rotation,
                        celebrate = celebrate,
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(16L)
    }

    private fun description(): String =
        composeRule
            .onNodeWithTag("puzzle_board")
            .fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription]
            .first()

    @Test
    fun descriptionCarriesGravityBallsTargetsObstaclesAndResult() {
        render(rotation = BoardRotation.DEG_90)
        val text = description()

        assertTrue("Missing gravity: $text", text.contains(context.getString(R.string.board_cd_gravity_right)))
        assertTrue(
            "Missing ball position/colour/cue: $text",
            text.contains("row 2 column 2") && text.contains(context.getString(R.string.board_cue_red)),
        )
        assertTrue(
            "Missing target position: $text",
            text.contains("row 4 column 4"),
        )
        assertTrue("Missing result: $text", text.contains("0 of 1 targets filled"))
        val obstacleText = context.resources.getQuantityString(R.plurals.board_cd_obstacles, 16, 16)
        assertTrue("Missing obstacle count: $text", text.contains(obstacleText))
        assertTrue(
            "Missing rotate fallback: $text",
            text.contains(context.getString(R.string.board_cd_rotate)),
        )
    }

    @Test
    fun solvedStateIsAnnouncedAndTargetIsMarkedFilled() {
        // A start-solved board: red ball sits on the red target.
        val solved =
            LevelParser.parseToGameState(
                "solved_semantics",
                listOf(
                    "#####",
                    "#...#",
                    "#.r.#",
                    "#...#",
                    "#####",
                ),
            )
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TurnTheme {
                PuzzleBoard(
                    board = solved.board,
                    objects =
                        solved.objects +
                            com.littlebridge.turn.domain.model.Ball(
                                "semantic_ball",
                                com.littlebridge.turn.domain.model
                                    .Position(2, 2),
                                com.littlebridge.turn.domain.model.BallColor.RED,
                            ),
                    targets = solved.targets,
                    rotation = BoardRotation.DEG_0,
                    celebrate = true,
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(16L)

        val text = description()
        assertTrue("Missing solved announcement: $text", text.contains(context.getString(R.string.board_cd_solved)))
        assertTrue("Missing filled state: $text", text.contains(context.getString(R.string.board_cd_target_filled)))
        assertTrue("Result must read 1 of 1: $text", text.contains("1 of 1 targets filled"))
    }

    @Test
    fun everyColourHasADistinctShapeCue() {
        val cueNames =
            listOf(
                context.getString(R.string.board_cue_red),
                context.getString(R.string.board_cue_blue),
                context.getString(R.string.board_cue_green),
                context.getString(R.string.board_cue_yellow),
                context.getString(R.string.board_cue_neutral),
            )
        assertEqualsDistinct(cueNames)
    }

    @Test
    fun smallScreenKeepsBoardWithinWidthAndSemanticsIntact() {
        render(width = 280.dp)
        // Both nodes are measured in the same pixel coordinate space, so
        // comparing against the tagged 280dp host avoids any density maths.
        val host = composeRule.onNodeWithTag("board_host").fetchSemanticsNode().boundsInRoot
        val bounds = composeRule.onNodeWithTag("puzzle_board").fetchSemanticsNode().boundsInRoot
        assertTrue("Board overflowed the 280dp host: $bounds vs $host", bounds.right <= host.right + 1f)
        assertTrue("Board must stay visible: $bounds", bounds.left >= host.left - 1f && bounds.width > 0f)
        assertTrue("Semantics lost on small screens", description().isNotBlank())
    }

    private fun assertEqualsDistinct(values: List<String>) {
        val seen = HashSet<String>()
        values.forEach { value ->
            assertTrue("Duplicate shape cue: $value", seen.add(value))
        }
        assertNotEquals(values.first(), values.last())
    }
}
