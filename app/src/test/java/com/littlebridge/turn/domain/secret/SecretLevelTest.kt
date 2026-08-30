package com.littlebridge.turn.domain.secret

import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.solver.LevelSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * THE VOID is hidden content (doc: "Secrets") — it must stay solvable and
 * non-trivial, otherwise the easter egg becomes a dead end.
 */
class SecretLevelTest {
    @Test
    fun `secret level is solvable within its par`() {
        val level =
            Level(
                id = "level_031",
                rows = 6,
                columns = 6,
                tiles =
                    listOf(
                        "######",
                        "#....#",
                        "#...r#",
                        "#.#.##",
                        "#.RBb#",
                        "######",
                    ),
            )

        val result = LevelSolver().solve(level.toGameState())

        assertTrue(result.solvable)
        assertEquals(4, result.optimalMoves)
    }
}
