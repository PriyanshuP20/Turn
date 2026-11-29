package com.littlebridge.turn.domain.validator

import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.domain.solver.LevelSolver
import com.littlebridge.turn.domain.solver.SolverResult

data class ValidationResult(
    val valid: Boolean,
    val errors: List<String>,
    val optimalMoves: Int = -1,
)

/**
 * Structural and content checks for one board. Each rule lives in a small
 * helper so a new rule can be added without growing [validate]. The solver is
 * only consulted when every cheaper check passes.
 */
class LevelValidator(
    private val solver: LevelSolver = LevelSolver(),
) {
    fun validate(state: GameState): ValidationResult {
        val errors = mutableListOf<String>()
        errors += shapeErrors(state)
        errors += entityErrors(state)
        errors += startErrors(state)
        errors += colorErrors(state)
        errors += idErrors(state)
        errors += portalErrors(state)

        if (errors.isNotEmpty()) {
            return ValidationResult(valid = false, errors = errors)
        }

        val solution = solver.solve(state)
        errors += solutionErrors(state, solution)
        if (solution.solvable) errors += specialTileUsageErrors(state)
        return ValidationResult(
            valid = errors.isEmpty(),
            errors = errors,
            optimalMoves = if (errors.isEmpty()) solution.optimalMoves else -1,
        )
    }

    private fun shapeErrors(state: GameState): List<String> =
        if (state.board.rows < 3 || state.board.columns < 3) {
            listOf("Board too small (minimum 3x3)")
        } else {
            emptyList()
        }

    private fun entityErrors(state: GameState): List<String> {
        val errors = mutableListOf<String>()
        val balls = state.objects.filterIsInstance<Ball>()
        if (balls.isEmpty()) errors.add("No balls on the board")
        if (state.targets.isEmpty()) errors.add("No targets on the board")
        if (balls.size != state.targets.size) {
            errors.add("Ball count (${balls.size}) doesn't match target count (${state.targets.size})")
        }
        errors += tilePlacementErrors(balls, state)
        errors += duplicatePositionErrors(balls, state)
        return errors
    }

    private fun tilePlacementErrors(
        balls: List<Ball>,
        state: GameState,
    ): List<String> {
        val errors = mutableListOf<String>()
        for (ball in balls) {
            errors += blockedTileErrors("Ball", ball.id, ball.position, state)
        }
        for (target in state.targets) {
            errors += blockedTileErrors("Target", target.id, target.position, state)
        }
        return errors
    }

    private fun blockedTileErrors(
        kind: String,
        id: String,
        position: Position,
        state: GameState,
    ): List<String> =
        when (state.board.tileAt(position)?.type) {
            TileType.WALL -> listOf("$kind $id is inside a wall at (${position.row},${position.column})")
            TileType.HOLE -> listOf("$kind $id is inside a hole at (${position.row},${position.column})")
            else -> emptyList()
        }

    private fun duplicatePositionErrors(
        balls: List<Ball>,
        state: GameState,
    ): List<String> {
        val errors = mutableListOf<String>()
        val ballPositions = balls.map { it.position }.toSet()
        if (ballPositions.size < balls.size) errors.add("Multiple balls share the same position")
        val targetPositions = state.targets.map { it.position }.toSet()
        if (targetPositions.size < state.targets.size) {
            errors.add("Multiple targets share the same position")
        }
        val overlapping = ballPositions.intersect(targetPositions)
        if (overlapping.isNotEmpty()) errors.add("Ball and target overlap at: $overlapping")
        return errors
    }

    private fun startErrors(state: GameState): List<String> {
        // A run must start at rest under the initial (DOWN) gravity; otherwise
        // the first visible frame already disagrees with the stored state.
        val settled = PhysicsEngine().settle(state.copy(status = GameStatus.SIMULATING))
        return if (settled.status == GameStatus.FAILED || settled.objects != state.objects) {
            listOf("Start position is not gravity-settled")
        } else {
            emptyList()
        }
    }

    private fun colorErrors(state: GameState): List<String> {
        // Every ball needs a compatible target and vice versa (neutral matches
        // either side). A color with no counterpart can never be solved.
        val balls = state.objects.filterIsInstance<Ball>()
        val errors = mutableListOf<String>()
        for (ball in balls) {
            if (state.targets.none { compatible(it.color, ball.color) }) {
                errors.add("Ball ${ball.id} color ${ball.color} has no compatible target")
            }
        }
        for (target in state.targets) {
            if (balls.none { compatible(target.color, it.color) }) {
                errors.add("Target ${target.id} color ${target.color} has no compatible ball")
            }
        }
        return errors
    }

    private fun compatible(
        first: BallColor,
        second: BallColor,
    ): Boolean = first == second || first == BallColor.NEUTRAL || second == BallColor.NEUTRAL

    private fun idErrors(state: GameState): List<String> {
        val balls = state.objects.filterIsInstance<Ball>()
        val ballIds = balls.map { it.id }.toSet()
        val targetIds = state.targets.map { it.id }.toSet()
        val errors = mutableListOf<String>()
        if (ballIds.size < balls.size) errors.add("Multiple balls share the same id")
        if (targetIds.size < state.targets.size) errors.add("Multiple targets share the same id")
        if (ballIds.intersect(targetIds).isNotEmpty()) errors.add("Ball and target ids overlap")
        return errors
    }

    private fun portalErrors(state: GameState): List<String> {
        // Portals teleport to "the other portal" — only well-defined as a
        // single pair. One has no exit; 3+ have ambiguous scan-order pairing.
        val count = state.board.tiles.count { it.type == TileType.PORTAL }
        return if (count != 0 && count != 2) {
            listOf("Portals must appear exactly twice on a board (found $count)")
        } else {
            emptyList()
        }
    }

    /**
     * A special tile is content only if some winning path actually uses it —
     * being adjacent to a ball start is not enough. Doors in particular are
     * decorative unless a ball crosses them (with a switch held at the step
     * start). PORTAL/MAGNET/WIND are experimental: they are checked only for
     * campaign-style states that declare a move budget.
     */
    private fun specialTileUsageErrors(state: GameState): List<String> {
        val campaignRules = state.declaredMaxMoves > 0
        val required =
            state.board.tiles.filter { tile ->
                tile.type in CAMPAIGN_SPECIAL_TYPES ||
                    (campaignRules && tile.type in EXPERIMENTAL_SPECIAL_TYPES)
            }
        if (required.isEmpty()) return emptyList()

        val used =
            solver.coveredCellsOnWinningPaths(
                state,
                maxDepth = if (campaignRules) state.declaredMaxMoves else DEFAULT_SEARCH_DEPTH,
                targets = required.map { it.position }.toSet(),
            )
        return required
            .filterNot { it.position in used }
            .map { "Unreachable ${it.type} at (${it.position.row},${it.position.column}): no winning path traverses it" }
    }

    private fun solutionErrors(
        state: GameState,
        solution: SolverResult,
    ): List<String> {
        if (!solution.solvable) return listOf("Level is not solvable")
        val errors = mutableListOf<String>()
        if (solution.optimalMoves < MIN_OPTIMAL_MOVES) {
            errors.add("Solution is trivial (${solution.optimalMoves} moves, minimum $MIN_OPTIMAL_MOVES)")
        }
        if (state.declaredMaxMoves > 0 && solution.optimalMoves > state.declaredMaxMoves) {
            errors.add(
                "Optimal solution (${solution.optimalMoves}) exceeds maxMoves=${state.declaredMaxMoves}",
            )
        }
        return errors
    }

    companion object {
        private const val MIN_OPTIMAL_MOVES = 2
        private const val DEFAULT_SEARCH_DEPTH = 50

        // Holes are fatal and cannot lie on a winning path; ice is a movement
        // modifier, not content that must be consumed (LevelAssetsTest already
        // gates coin collection separately).
        private val CAMPAIGN_SPECIAL_TYPES =
            setOf(
                TileType.COIN,
                TileType.SWITCH,
                TileType.DOOR,
            )

        private val EXPERIMENTAL_SPECIAL_TYPES =
            setOf(
                TileType.PORTAL,
                TileType.MAGNET,
                TileType.WIND_UP,
                TileType.WIND_DOWN,
                TileType.WIND_LEFT,
                TileType.WIND_RIGHT,
            )
    }
}
