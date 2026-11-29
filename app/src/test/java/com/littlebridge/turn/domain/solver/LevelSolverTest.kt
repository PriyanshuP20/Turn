package com.littlebridge.turn.domain.solver

import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Rotation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSolverTest {
    private val solver = LevelSolver()

    @Test
    fun `finds optimal solution for single rotation level`() {
        val state =
            LevelParser.parseToGameState(
                "one_move",
                listOf(
                    "####",
                    "#  #",
                    "#Rr#",
                    "####",
                ),
            )

        val result = solver.solve(state)

        assertTrue(result.solvable)
        assertEquals(1, result.optimalMoves)
        assertEquals(listOf(Rotation.CLOCKWISE), result.solution)
    }

    @Test
    fun `finds multi-rotation solution`() {
        // Ball must fall UP onto target: two counter-clockwise turns (0 -> 270 -> 180).
        val state =
            LevelParser.parseToGameState(
                "two_moves",
                listOf(
                    "####",
                    "#r #",
                    "# R#",
                    "####",
                ),
            )

        val result = solver.solve(state)

        assertTrue(result.solvable)
        assertEquals(2, result.optimalMoves)
    }

    @Test
    fun `unsolvable level reports failure`() {
        // Ball sealed in a pocket it can never leave; target unreachable.
        val state =
            LevelParser.parseToGameState(
                "unsolvable",
                listOf(
                    "#####",
                    "#r#R#",
                    "#####",
                ),
            )

        val result = solver.solve(state)

        assertFalse(result.solvable)
        assertEquals(-1, result.optimalMoves)
        assertTrue(result.solution.isEmpty())
    }

    @Test
    fun `already solved board needs zero moves`() {
        val parsed = LevelParser.parse(listOf("###", "#r#", "#R#", "###"))
        // Place the ball directly on the target cell.
        val settled =
            GameState(
                levelId = "solved",
                board = parsed.board,
                objects =
                    parsed.balls.map {
                        it.copy(
                            position =
                                com.littlebridge.turn.domain.model
                                    .Position(1, 1),
                        )
                    },
                targets = parsed.targets,
                rotation = com.littlebridge.turn.domain.model.BoardRotation.DEG_0,
                moveCount = 0,
                status = com.littlebridge.turn.domain.model.GameStatus.PLAYING,
                history = emptyList(),
            )

        val result = solver.solve(settled)

        assertTrue(result.solvable)
        assertEquals(0, result.optimalMoves)
        assertTrue(result.solution.isEmpty())
    }

    @Test
    fun `solution replays to a win`() {
        val state =
            LevelParser.parseToGameState(
                "replay",
                listOf(
                    "####",
                    "#r #",
                    "# R#",
                    "####",
                ),
            )

        val result = solver.solve(state)
        assertTrue(result.solvable)

        val engine =
            com.littlebridge.turn.domain.engine
                .GameEngine()
        var current = state
        for (move in result.solution) {
            current = engine.rotate(current, move).state
        }

        assertEquals(
            com.littlebridge.turn.domain.model.GameStatus.WON,
            current.status,
        )
    }
}
