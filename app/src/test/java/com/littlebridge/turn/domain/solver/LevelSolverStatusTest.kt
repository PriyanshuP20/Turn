package com.littlebridge.turn.domain.solver

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FX-23: a FAILED node is never a solution, even when its ball happens to sit
 * on the target. FRAGILE makes that node reachable in real play.
 */
class LevelSolverStatusTest {
    @Test
    fun solverRejectsFailedStates() {
        // One hit from shattering. The only gravity that reaches the target
        // also records the fatal second wall hit, so the target-matching node
        // is FAILED — it must not be reported as solvable.
        val start =
            LevelParser.parseToGameState(
                "fragile_failed",
                listOf(
                    "#####",
                    "#   #",
                    "#R r#",
                    "#####",
                ),
            )
        val ballId =
            start.objects
                .filterIsInstance<Ball>()
                .single()
                .id
        val state =
            start.copy(
                fragileMode = true,
                wallHits = mapOf(ballId to 1),
            )

        val result = LevelSolver().solve(state)

        assertFalse("A FRAGILE shatter must not count as a solution", result.solvable)
        assertEquals(-1, result.optimalMoves)
        assertTrue(result.solution.isEmpty())
    }
}
