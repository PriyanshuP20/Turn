package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.domain.solver.LevelSolver
import com.littlebridge.turn.domain.validator.LevelValidator
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.ArrayDeque

/**
 * Data gate for every shipped campaign level.
 *
 * The level assets are authoritative content: this test is the single place
 * that checks structure, par, solvability, replay, validator cleanliness and
 * the completionist (Perfect Run) layer. No level is skipped.
 */
class LevelAssetsTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private val levelsDir = File("src/main/assets/levels")

    private fun levelFiles(): List<File> =
        levelsDir
            .listFiles { f -> f.name.matches(Regex("level_\\d+\\.json")) }
            ?.sortedBy { it.name }
            ?: emptyList()

    private fun decode(file: File): Level = json.decodeFromString(file.readText())

    @Test
    fun `one hundred unique contiguous themed levels are shipped`() {
        val files = levelFiles()
        assertEquals("Expected exactly 100 level files, got ${files.size}", 100, files.size)

        val levels = files.map(::decode)
        val expectedIds = (1..100).map { "level_%03d".format(it) }
        assertEquals(expectedIds, levels.map { it.id })
        assertEquals(100, levels.map { it.id }.toSet().size)
        assertEquals(100, levels.map { it.name }.toSet().size)
        for (level in levels) {
            assertFalse(
                "${level.id}: generic display name '${level.name}'",
                level.name.matches(Regex("Level \\d+")),
            )
        }
    }

    @Test
    fun `every shipped level is settled valid solvable and par-tight`() {
        val solver = LevelSolver()
        val engine = GameEngine()
        val validator = LevelValidator()

        for (file in levelFiles()) {
            val level = decode(file)
            val context = "${level.id} [${level.name}]"

            assertTrue("$context: tiles must fill ${level.rows}x${level.columns}", level.rows > 0 && level.columns > 0)
            assertEquals(
                "$context: declared size must match tile rows",
                level.rows,
                level.tiles.size,
            )
            assertEquals(
                "$context: declared size must match tile columns",
                level.columns,
                level.tiles.maxOf { it.length },
            )

            val state = level.toGameState()
            assertTrue("$context: must have balls", state.objects.isNotEmpty())
            assertEquals("$context: ball/target count mismatch", state.objects.size, state.targets.size)

            val settled = PhysicsEngine().settle(state.copy(status = GameStatus.SIMULATING))
            assertTrue(
                "$context: start position is not settled",
                settled.status != GameStatus.FAILED && settled.objects == state.objects,
            )

            val par = level.rules?.maxMoves
            requireNotNull(par) { "$context: missing maxMoves" }
            assertTrue("$context: maxMoves must be positive", par > 0)

            val validation = validator.validate(state)
            assertTrue("$context: validator reported ${validation.errors}", validation.valid)

            val result = solver.solve(state, maxDepth = par)
            assertTrue("$context: unsolvable within maxMoves=$par", result.solvable)
            assertEquals(
                "$context: optimal solution (${result.optimalMoves}) must equal maxMoves=$par",
                par,
                result.optimalMoves,
            )

            var current = state
            for (move in result.solution) {
                current = engine.rotate(current, move).state
            }
            assertEquals("$context: replaying the solver solution must win", GameStatus.WON, current.status)
        }
    }

    @Test
    fun `doorsGateWinningPath`() {
        val solver = LevelSolver()
        val engine = GameEngine()

        for (file in levelFiles()) {
            val level = decode(file)
            val doors =
                level
                    .toGameState()
                    .board.tiles
                    .filter { it.type == TileType.DOOR }
                    .map { it.position }
            if (doors.isEmpty()) continue

            val context = "${level.id} [${level.name}]"
            val state = level.toGameState()
            val result = solver.solve(state, maxDepth = level.rules?.maxMoves ?: 60)
            assertTrue("$context: unsolvable within maxMoves", result.solvable)

            val traversed = state.objects.map { it.position }.toMutableSet()
            var current = state
            for (move in result.solution) {
                engine.previewFullPaths(current, move).forEach { (_, path) -> traversed.addAll(path) }
                current = engine.rotate(current, move).state
                traversed.addAll(current.objects.map { it.position })
            }
            assertEquals("$context: replaying the solver solution must win", GameStatus.WON, current.status)

            val crossed = doors.intersect(traversed)
            assertTrue(
                "$context: winning path never crosses a door (doors=$doors, par=${level.rules?.maxMoves})",
                crossed.isNotEmpty(),
            )
        }
    }

    @Test
    fun `every coin is collectable on a winning run within the perfect-run budget`() {
        val solver = LevelSolver()

        for (file in levelFiles()) {
            val level = decode(file)
            val state = level.toGameState()
            val coins =
                state.board.tiles
                    .filter { it.type == TileType.COIN }
                    .map { it.position }
            if (coins.isEmpty()) continue

            val context = "${level.id} [${level.name}]"
            val optimal = solver.solve(state, maxDepth = level.rules?.maxMoves ?: 60).optimalMoves
            val wins = winningCoinRoutes(state)

            assertTrue(
                "$context: no winning run exists that collects all coins",
                wins.any { it.collected.containsAll(coins) },
            )
            val bestAllCoins = wins.filter { it.collected.containsAll(coins) }.minOfOrNull { it.countedMoves }
            assertTrue(
                "$context: all-coins route needs $bestAllCoins counted moves but optimal=$optimal",
                bestAllCoins != null && bestAllCoins <= optimal,
            )
        }
    }

    private data class CoinWin(
        val collected: Set<Position>,
        val countedMoves: Int,
    )

    /** (rotation, ball positions, collected coins) — coins are part of the key
     * so alternative collection routes are not pruned together. */
    private fun stateKey(state: GameState): String =
        buildString {
            append(state.rotation.name)
            append('|')
            state.objects.sortedBy { it.id }.forEach { obj ->
                append(obj.id)
                    .append('@')
                    .append(obj.position.row)
                    .append(',')
                    .append(obj.position.column)
                append(';')
            }
            state.collectedCoins.sortedWith(compareBy({ it.row }, { it.column })).forEach {
                append(it.row).append(':').append(it.column).append(',')
            }
        }

    private fun isLive(state: GameState): Boolean = state.status == GameStatus.PLAYING || state.status == GameStatus.WON

    private fun isWinning(
        state: GameState,
        engine: GameEngine,
    ): Boolean = state.status == GameStatus.WON || engine.isSolved(state)

    /** A deque entry whose cost has since been improved is ignored. */
    private fun isStale(
        state: GameState,
        bestCost: Map<String, Int>,
    ): Boolean = (bestCost[stateKey(state)] ?: Int.MAX_VALUE) < state.moveCount

    /**
     * 0–1 BFS: a rotation that moves no ball costs zero counted moves, exactly
     * as in GameEngine.rotate. [expandState] and [recordTransition] keep each
     * step of the search small and jump-free.
     */
    private fun winningCoinRoutes(initial: GameState): List<CoinWin> {
        val engine = GameEngine()
        val queue = ArrayDeque<GameState>()
        val bestCost = HashMap<String, Int>()
        val wins = mutableListOf<CoinWin>()
        bestCost[stateKey(initial)] = 0
        queue.add(initial)

        var explored = 0
        while (queue.isNotEmpty() && explored < MAX_EXPLORED) {
            val state = queue.removeFirst()
            explored++
            if (!isStale(state, bestCost)) {
                expandState(state, engine, bestCost, queue, wins)
            }
        }
        return wins
    }

    private fun expandState(
        state: GameState,
        engine: GameEngine,
        bestCost: MutableMap<String, Int>,
        queue: ArrayDeque<GameState>,
        wins: MutableList<CoinWin>,
    ) {
        for (rotation in Rotation.entries) {
            val next = engine.rotate(state, rotation).state
            if (isLive(next)) {
                recordTransition(next, state, engine, bestCost, queue, wins)
            }
        }
    }

    private fun recordTransition(
        next: GameState,
        from: GameState,
        engine: GameEngine,
        bestCost: MutableMap<String, Int>,
        queue: ArrayDeque<GameState>,
        wins: MutableList<CoinWin>,
    ) {
        val key = stateKey(next)
        val previous = bestCost[key]
        if (previous != null && previous <= next.moveCount) return

        bestCost[key] = next.moveCount
        if (isWinning(next, engine)) {
            wins.add(CoinWin(next.collectedCoins, next.moveCount))
            return
        }
        if (next.moveCount > MAX_COUNTED_MOVES) return

        if (next.moveCount == from.moveCount) {
            queue.addFirst(next)
        } else {
            queue.addLast(next)
        }
    }

    companion object {
        private const val MAX_EXPLORED = 200_000
        private const val MAX_COUNTED_MOVES = 40
    }
}
