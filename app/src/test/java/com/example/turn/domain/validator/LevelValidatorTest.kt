package com.example.turn.domain.validator

import com.example.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelValidatorTest {

    private val validator = LevelValidator()

    @Test
    fun `valid solvable level passes with optimal moves`() {
        val state = LevelParser.parseToGameState(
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
        val state = LevelParser.parseToGameState(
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
        val state = parsed.copy(
            balls = listOf(
                com.example.turn.domain.model.Ball(
                    id = "wall_ball",
                    position = com.example.turn.domain.model.Position(1, 2),
                    color = com.example.turn.domain.model.BallColor.RED,
                ),
            ),
        ).let {
            com.example.turn.domain.model.GameState(
                levelId = "wall_level",
                board = it.board,
                objects = it.balls,
                targets = it.targets,
                rotation = com.example.turn.domain.model.BoardRotation.DEG_0,
                moveCount = 0,
                status = com.example.turn.domain.model.GameStatus.PLAYING,
                history = emptyList(),
            )
        }

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("inside a wall") })
    }
}
