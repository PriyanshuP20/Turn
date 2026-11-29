package com.littlebridge.turn.domain.validator

import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.LevelRules
import com.littlebridge.turn.domain.model.Position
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
            parsed
                .copy(
                    balls =
                        listOf(
                            com.littlebridge.turn.domain.model.Ball(
                                id = "wall_ball",
                                position =
                                    com.littlebridge.turn.domain.model
                                        .Position(1, 2),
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

    @Test
    fun `target on a hole fails`() {
        val state =
            LevelParser
                .parseToGameState(
                    "target_hole",
                    listOf(
                        "#####",
                        "#..O#",
                        "#R.r#",
                        "#####",
                    ),
                ).copy(
                    targets =
                        listOf(
                            com.littlebridge.turn.domain.model.Target(
                                id = "hole_target",
                                position = Position(1, 3),
                                color = BallColor.RED,
                            ),
                        ),
                )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("inside a hole") })
    }

    @Test
    fun `floating start fails the settled check`() {
        val state =
            LevelParser.parseToGameState(
                "unsettled",
                listOf(
                    "#####",
                    "#R..#",
                    "#...#",
                    "#r..#",
                    "#####",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("not gravity-settled") })
    }

    @Test
    fun `color mismatch with no compatible target fails`() {
        val state =
            LevelParser.parseToGameState(
                "color_mismatch",
                listOf(
                    "#####",
                    "#b..#",
                    "#...#",
                    "#R..#",
                    "#####",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("no compatible target") })
    }

    @Test
    fun `optimal above declared par fails`() {
        val state =
            LevelParser
                .parseToGameState(
                    "tight_par",
                    listOf(
                        "####",
                        "#r #",
                        "# R#",
                        "####",
                    ),
                ).copy(declaredMaxMoves = 1)

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("exceeds maxMoves") })
    }

    @Test
    fun `duplicate ball ids fail`() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "######",
                    "#r..R#",
                    "#r..R#",
                    "######",
                ),
            )
        val balls = parsed.balls.map { it.copy(id = "duplicate") }
        val state =
            com.littlebridge.turn.domain.model.GameState(
                levelId = "duplicate_ids",
                board = parsed.board,
                objects = balls,
                targets = parsed.targets,
                rotation = com.littlebridge.turn.domain.model.BoardRotation.DEG_0,
                moveCount = 0,
                status = com.littlebridge.turn.domain.model.GameStatus.PLAYING,
                history = emptyList(),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("share the same id") })
    }

    @Test
    fun `sealed coin is unreachable`() {
        val state =
            LevelParser.parseToGameState(
                "sealed_coin",
                listOf(
                    "#######",
                    "#r....#",
                    "#.###.#",
                    "#R###.#",
                    "###C#.#",
                    "#######",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(result.errors.any { it.contains("Unreachable COIN") })
    }

    private fun gatedLevel(tiles: List<String>) =
        Level(
            id = "door_fixture",
            name = "Door fixture",
            rows = tiles.size,
            columns = tiles.maxOf { it.length },
            tiles = tiles,
            rules = LevelRules(maxMoves = 9),
        ).toGameState()

    @Test
    fun `decorative door fails validation`() {
        // Pre-fix L071: the door is reachable by flood fill (a switch exists
        // nearby) but no winning path ever crosses it.
        val state =
            gatedLevel(
                listOf(
                    "########",
                    "#r.S...#",
                    "#.S....#",
                    "#...#.D#",
                    "#..#.#.#",
                    "#r.....#",
                    "#.R.R.##",
                    "########",
                ),
            )

        val result = validator.validate(state)

        assertFalse(result.valid)
        assertTrue(
            result.errors.toString(),
            result.errors.any { it.contains("Unreachable DOOR") },
        )
    }

    @Test
    fun `gating door passes validation`() {
        // The door at (1,2) is crossed on the winning path only while a ball
        // sits on the switch at (1,6); blocking it makes the target unreachable.
        val state =
            gatedLevel(
                listOf(
                    "########",
                    "#rDS..S#",
                    "#.S....#",
                    "#...#.D#",
                    "#..#.#.#",
                    "#r.....#",
                    "#.R.R.##",
                    "########",
                ),
            )

        val result = validator.validate(state)

        assertTrue(result.errors.toString(), result.valid)
    }
}
