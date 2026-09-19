package com.littlebridge.turn.domain.validator

import com.littlebridge.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelValidatorTest {
    private val validator = LevelValidator()

    @Test
    fun `valid solvable level passes with optimal moves`() {
        val state =
            LevelParser.parseToGameState(
                "valid",
                listOf(
                    "####",
                    "#r #",
                    "# R#",
                    "####",
                ),
            )

        val result = validator.validate(state)

        assertTrue(result.errors.toString(), result.valid)
        assertEquals(2, result.optimalMoves)
    }

    @Test
    fun `level without balls fails`() {
        val state =
            LevelParser.parseToGameState(
                "no_balls",
                listOf(
                    "###",
                    "#r#",
                    "###",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("No balls") })
    }

    @Test
    fun `ball inside wall fails`() {
        val parsed = LevelParser.parse(listOf("#####", "#r#.#", "#####"))
        val state =
            parsed.copy(
                balls =
                    listOf(
                        com.littlebridge.turn.domain.model.Ball(
                            id = "wall_ball",
                            position = com.littlebridge.turn.domain.model.Position(1, 2),
                            color = com.littlebridge.turn.domain.model.BallColor.RED,
                        ),
                    ),
            ).let {
                com.littlebridge.turn.domain.model.GameState(
                    levelId = "wall_level",
                    board = it.board,
                    objects = it.balls,
                    targets = it.targets,
                    rotation = com.littlebridge.turn.domain.model.BoardRotation.DEG_0,
                    moveCount = 0,
                    status = com.littlebridge.turn.domain.model.GameStatus.PLAYING,
                    history = emptyList(),
                )
            }

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("inside a wall") })
    }

    @Test
    fun `single portal fails pairing check`() {
        val state =
            LevelParser.parseToGameState(
                "one_portal",
                listOf(
                    "####",
                    "#rP#",
                    "# R#",
                    "####",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("Portals") })
    }

    @Test
    fun `three portals fail pairing check`() {
        val state =
            LevelParser.parseToGameState(
                "three_portals",
                listOf(
                    "#####",
                    "#rP.#",
                    "# P #",
                    "#.RP#",
                    "#####",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("Portals") })
    }

    @Test
    fun `portal pair passes the count check`() {
        val state =
            LevelParser.parseToGameState(
                "portal_pair",
                listOf(
                    "#####",
                    "#rP.#",
                    "# R.#",
                    "#P..#",
                    "#####",
                ),
            )

        val result = validator.validate(state)

        assertTrue(result.errors.none { it.contains("Portals") })
    }
}
