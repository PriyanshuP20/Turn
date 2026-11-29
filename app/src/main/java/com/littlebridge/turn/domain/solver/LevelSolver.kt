package com.littlebridge.turn.domain.solver

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Position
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

    /**
     * Cells touched on at least one winning path, bounded by [maxDepth].
     * Resting ball positions count (a ball parked on a switch holds doors
     * open), as do the real settle trails — ice turns, portal exits and
     * bounce legs. [targets] lets callers stop once every tile of interest
     * has been covered.
     */
    fun coveredCellsOnWinningPaths(
        initialState: GameState,
        maxDepth: Int = 50,
        targets: Set<Position> = emptySet(),
    ): Set<Position> {
        val wanted = targets.toList().take(MAX_COVERAGE_TARGETS)
        val bitOf = wanted.withIndex().associate { (index, position) -> position to (1L shl index) }
        val visited = mutableSetOf<String>()
        val queue = LinkedList<CoverageNode>()
        val covered = mutableSetOf<Position>()

        val startMask = cellsUsed(initialState, bitOf)
        visited.add(nodeKey(initialState, startMask))
        queue.add(CoverageNode(initialState, startMask))

        while (queue.isNotEmpty()) {
            val node = queue.poll() ?: continue
            if (node.state.status != GameStatus.PLAYING && node.state.status != GameStatus.WON) continue
            val used = node.mask or cellsUsed(node.state, bitOf)

            if (gameEngine.isSolved(node.state)) {
                recordCovered(wanted, used, covered)
                if (covered.containsAll(targets)) break
                continue
            }
            // maxMoves counts rotations that actually move balls. A no-op
            // rotation still changes gravity, so it may be needed to reach a
            // special tile without spending a counted move.
            if (node.state.moveCount - initialState.moveCount >= maxDepth) continue

            enqueueCoverageChildren(node, used, bitOf, visited, queue)
        }
        return covered
    }

    private fun cellsUsed(
        state: GameState,
        bitOf: Map<Position, Long>,
    ): Long {
        var mask = 0L
        state.objects.forEach { obj -> mask = mask or (bitOf[obj.position] ?: 0L) }
        state.trajectoryPaths.values.forEach { path ->
            path.forEach { position -> mask = mask or (bitOf[position] ?: 0L) }
        }
        return mask
    }

    // Coins are part of the key: two routes with the same ball positions but
    // different pickups can still cover different cells later.
    private fun nodeKey(
        state: GameState,
        mask: Long,
    ): String {
        val coins =
            state.collectedCoins
                .sortedWith(compareBy<Position> { it.row }.thenBy { it.column })
                .joinToString(",") { "${it.row}:${it.column}" }
        return "${stateToKey(state)}|$coins|$mask"
    }

    private fun recordCovered(
        wanted: List<Position>,
        used: Long,
        covered: MutableSet<Position>,
    ) {
        wanted.forEachIndexed { index, position ->
            if (used and (1L shl index) != 0L) covered.add(position)
        }
    }

    private fun enqueueCoverageChildren(
        node: CoverageNode,
        used: Long,
        bitOf: Map<Position, Long>,
        visited: MutableSet<String>,
        queue: LinkedList<CoverageNode>,
    ) {
        for (rotation in Rotation.entries) {
            val result = gameEngine.rotate(node.state, rotation)
            if (result.state.status != GameStatus.PLAYING && result.state.status != GameStatus.WON) continue
            val childMask = used or cellsUsed(result.state, bitOf)
            val key = nodeKey(result.state, childMask)
            if (key !in visited) {
                visited.add(key)
                queue.add(CoverageNode(result.state, childMask))
            }
        }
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

private const val MAX_COVERAGE_TARGETS = 63

private data class CoverageNode(
    val state: GameState,
    val mask: Long,
)
