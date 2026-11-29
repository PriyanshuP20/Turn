package com.littlebridge.turn.domain.solver

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Rotation
import java.util.LinkedList

data class SolverState(
    val objectPositions: List<Pair<String, Int>>,
    val rotation: BoardRotation,
)

data class SolverResult(
    val solvable: Boolean,
    val optimalMoves: Int,
    val solution: List<Rotation>,
)

class LevelSolver(
    private val gameEngine: GameEngine = GameEngine(),
) {
    fun solve(
        initialState: GameState,
        maxDepth: Int = 50,
    ): SolverResult {
        val startKey = stateToKey(initialState)
        val visited = mutableSetOf(startKey)
        val queue = LinkedList<SolverNode>()

        queue.add(SolverNode(state = initialState, moves = emptyList()))

        while (queue.isNotEmpty()) {
            val node = queue.poll() ?: continue

            // A FRAGILE shatter (or any dead/simulating node) can still match
            // the targets geometrically — it is not a solution. Reject it
            // before expanding or reporting it (FX-23).
            if (node.state.status != GameStatus.PLAYING && node.state.status != GameStatus.WON) continue
            if (gameEngine.isSolved(node.state)) {
                return SolverResult(
                    solvable = true,
                    optimalMoves = node.moves.size,
                    solution = node.moves,
                )
            }

            if (node.moves.size >= maxDepth) continue

            for (rotation in Rotation.entries) {
                val result = gameEngine.rotate(node.state, rotation)
                val newKey = stateToKey(result.state)

                if (newKey !in visited) {
                    visited.add(newKey)
                    queue.add(
                        SolverNode(
                            state = result.state,
                            moves = node.moves + rotation,
                        ),
                    )
                }
            }
        }

        return SolverResult(
            solvable = false,
            optimalMoves = -1,
            solution = emptyList(),
        )
    }

    private fun stateToKey(state: GameState): String {
        val positions =
            state.objects.joinToString(",") { obj ->
                "${obj.id}@${obj.position.row}:${obj.position.column}"
            }
        // FRAGILE: same positions with different hit counts are genuinely
        // different states — a ball at 1 hit can shatter where one at 0
        // survives, so pruning them together would give false verdicts.
        val hits =
            if (state.fragileMode) {
                "|" +
                    state.wallHits.entries
                        .sortedBy { it.key }
                        .joinToString(",") { "${it.key}=${it.value}" }
            } else {
                ""
            }
        return "${state.rotation.name}|$positions$hits"
    }
}

private data class SolverNode(
    val state: GameState,
    val moves: List<Rotation>,
)
