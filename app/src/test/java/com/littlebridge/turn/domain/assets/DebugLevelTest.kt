package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.solver.LevelSolver
import kotlinx.serialization.json.Json
import org.junit.Test

class DebugLevelTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    @Test
    fun `analyze all new levels`() {
        for (i in 32..61) {
            val id = "level_%03d".format(i)
            val file = java.io.File("src/main/assets/levels/$id.json")
            if (!file.exists()) {
                println("$id: MISSING")
                continue
            }
            val level =
                try {
                    json.decodeFromString<Level>(file.readText())
                } catch (e: Exception) {
                    println("$id: PARSE ERROR ${e.message}")
                    continue
                }
            val state = level.toGameState()
            val solver = LevelSolver()
            val result = solver.solve(state, maxDepth = 12)

            // Check settled
            val engine = GameEngine()
            val reSettled = engine.rotate(state, Rotation.CLOCKWISE).state
            val settled =
                state.objects.all { obj ->
                    reSettled.objects.firstOrNull { it.id == obj.id }?.position == obj.position
                }

            println(
                "$id [${level.name}]: " +
                    "balls=${state.objects.size}, " +
                    "targets=${state.targets.size}, " +
                    "settled=$settled, " +
                    "solvable=${result.solvable}, " +
                    "optimal=${result.optimalMoves}, " +
                    "maxMoves=${level.rules?.maxMoves}, " +
                    "solution=${result.solution.map { if (it == Rotation.CLOCKWISE) "CW" else "CCW" }}",
            )
        }
    }
}
