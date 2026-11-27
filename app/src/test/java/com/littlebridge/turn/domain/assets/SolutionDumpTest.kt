package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.solver.LevelSolver
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.File

/** Dumps solver solutions for every shipped level — used to drive device playthroughs. */
class SolutionDumpTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    @Test
    fun `dump solutions`() {
        val solver = LevelSolver()
        val out = File("/tmp/turn_solutions.txt")
        val lines = mutableListOf<String>()
        File("src/main/assets/levels").listFiles()!!.sorted().forEach { file ->
            val level = json.decodeFromString<Level>(file.readText())
            val result = solver.solve(level.toGameState(), maxDepth = 60)
            val moves =
                result.solution.joinToString(",") {
                    if (it == Rotation.CLOCKWISE) "R" else "L"
                }
            lines += "${level.id}|$moves"
        }
        out.writeText(lines.joinToString("\n"))
        println("wrote ${lines.size} solutions")
    }
}
