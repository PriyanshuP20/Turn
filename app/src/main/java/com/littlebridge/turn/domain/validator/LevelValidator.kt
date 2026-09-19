package com.littlebridge.turn.domain.validator

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.domain.solver.LevelSolver

data class ValidationResult(
    val valid: Boolean,
    val errors: List<String>,
    val optimalMoves: Int = -1,
)

class LevelValidator(
    private val solver: LevelSolver = LevelSolver(),
) {
    fun validate(state: GameState): ValidationResult {
        val errors = mutableListOf<String>()

        if (state.board.rows < 3 || state.board.columns < 3) {
            errors.add("Board too small (minimum 3x3)")
        }

        val balls = state.objects.filterIsInstance<Ball>()
        if (balls.isEmpty()) {
            errors.add("No balls on the board")
        }

        if (state.targets.isEmpty()) {
            errors.add("No targets on the board")
        }

        if (balls.size != state.targets.size) {
            errors.add("Ball count (${balls.size}) doesn't match target count (${state.targets.size})")
        }

        for (ball in balls) {
            val tile = state.board.tileAt(ball.position)
            if (tile?.type == TileType.WALL) {
                errors.add("Ball ${ball.id} is inside a wall at (${ball.position.row},${ball.position.column})")
            }
            if (tile?.type == TileType.HOLE) {
                errors.add("Ball ${ball.id} is inside a hole at (${ball.position.row},${ball.position.column})")
            }
        }

        for (target in state.targets) {
            val tile = state.board.tileAt(target.position)
            if (tile?.type == TileType.WALL) {
                errors.add("Target ${target.id} is inside a wall at (${target.position.row},${target.position.column})")
            }
        }

        val ballPositions = balls.map { it.position }.toSet()
        if (ballPositions.size < balls.size) {
            errors.add("Multiple balls share the same position")
        }

        val targetPositions = state.targets.map { it.position }.toSet()
        if (targetPositions.size < state.targets.size) {
            errors.add("Multiple targets share the same position")
        }

        val overlapping = ballPositions.intersect(targetPositions)
        if (overlapping.isNotEmpty()) {
            errors.add("Ball and target overlap at: $overlapping")
        }

        // Portals teleport to "the other portal" — only well-defined as a
        // single pair.  One portal has no exit (dead tile), 3+ have an
        // ambiguous, scan-order-dependent pairing.
        val portalCount = state.board.tiles.count { it.type == TileType.PORTAL }
        if (portalCount != 0 && portalCount != 2) {
            errors.add("Portals must appear exactly twice on a board (found $portalCount)")
        }

        if (errors.isEmpty()) {
            val solverResult = solver.solve(state)
            if (!solverResult.solvable) {
                errors.add("Level is not solvable")
            } else if (solverResult.optimalMoves < MIN_OPTIMAL_MOVES) {
                errors.add("Solution is trivial (${solverResult.optimalMoves} moves, minimum $MIN_OPTIMAL_MOVES)")
            }
            return ValidationResult(
                valid = errors.isEmpty(),
                errors = errors,
                optimalMoves = if (errors.isEmpty()) solverResult.optimalMoves else -1,
            )
        }

        return ValidationResult(
            valid = false,
            errors = errors,
            optimalMoves = -1,
        )
    }

    companion object {
        private const val MIN_OPTIMAL_MOVES = 2
    }
}
