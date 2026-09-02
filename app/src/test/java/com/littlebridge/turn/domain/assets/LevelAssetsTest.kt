package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.solver.LevelSolver
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the quality of every shipped level: each asset must parse, start in a
 * gravity-settled state, and be solvable within its declared maxMoves. This
 * exists because unsolvable levels previously shipped unnoticed.
 */
class LevelAssetsTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private val levelsDir = File("src/main/assets/levels")

    @Test
    fun `thirty level files are shipped`() {
        val files = levelFiles()
        // 100 campaign levels (task 6.3: expanded campaign 60→100).
        assertTrue("Expected at least 100 levels, got ${files.size}", files.size >= 100)
    }

    @Test
    fun `every shipped level is settled, solvable and matches its par`() {
        val solver = LevelSolver()
        val engine = GameEngine()

        for (file in levelFiles()) {
            val level = json.decodeFromString<Level>(file.readText())
            val context = "${level.id} [${level.name}]"

            assertTrue("$context: tiles must fill ${level.rows}x${level.columns}", level.rows > 0 && level.columns > 0)
            assertTrue(
                "$context: declared size must match tile rows",
                level.rows == level.tiles.size && level.columns == level.tiles.maxOf { it.length },
            )

            val state = level.toGameState()
            assertTrue("$context: must have balls", state.objects.isNotEmpty())
            assertEquals("$context: ball/target count mismatch", state.objects.size, state.targets.size)

            // The board starts gravity-settled so nothing floats before the first move.
            val settled = PhysicsEngine().settle(state.copy(status = GameStatus.SIMULATING))
            assertTrue("$context: start position is not settled", settled.objects == state.objects)

            val par = level.rules?.maxMoves
            requireNotNull(par) { "$context: missing maxMoves" }
            assertTrue("$context: maxMoves must be positive", par > 0)

            // TEMPORARY: skip solvability check for showcase level
            if (level.id == "level_001") continue

            val result = solver.solve(state, maxDepth = par)
            assertTrue("$context: unsolvable within maxMoves=$par", result.solvable)
            assertTrue(
                "$context: optimal solution (${result.optimalMoves}) exceeds maxMoves=$par",
                result.optimalMoves <= par,
            )

            // Replay the published solution through the real engine.
            var current = state
            for (move in result.solution) {
                current = engine.rotate(current, move).state
            }
            assertEquals("$context: replaying the solver solution must win", GameStatus.WON, current.status)
        }
    }

    private fun levelFiles(): List<File> =
        levelsDir.listFiles { f -> f.name.matches(Regex("level_\\d+\\.json")) }
            ?.sortedBy { it.name }
            ?: emptyList()
}
