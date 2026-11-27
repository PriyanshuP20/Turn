package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.solver.LevelSolver
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.File

/**
 * Full campaign audit — prints a per-level solvability table covering the
 * base physics AND the physics-bending modifiers (MIRROR, BOUNCE) so a
 * level that's solvable normally but broken under a modifier is visible.
 */
class LevelAuditTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    private val levelsDir = File("src/main/assets/levels")

    @Test
    fun `audit every shipped level`() {
        val solver = LevelSolver()
        val engine = GameEngine()
        val rows = mutableListOf<String>()
        var unsolved = 0
        var mirrorUnsolved = 0
        var fragileUnsolved = 0
        var parMismatch = 0

        for (file in levelsDir.listFiles()!!.sorted()) {
            val level = json.decodeFromString<Level>(file.readText())
            val state = level.toGameState()
            val par = level.rules?.maxMoves ?: -1

            // Base physics: solve within a generous depth (not just par).
            val base = solver.solve(state, maxDepth = 60)
            val baseOk = base.solvable
            if (!baseOk) unsolved++

            // Replay to confirm the plan wins through the real engine.
            var replayOk = false
            if (baseOk) {
                var s = state
                for (m in base.solution) s = engine.rotate(s, m).state
                replayOk = s.status == GameStatus.WON
            }

            // MIRROR physics: same level under the reflect modifier.
            val mirror = solver.solve(state.copy(mirrorMode = true), maxDepth = 60)
            if (!mirror.solvable) mirrorUnsolved++

            // FRAGILE physics: solvable iff a win exists with no ball
            // hitting a wall twice.
            val fragile = solver.solve(state.copy(fragileMode = true), maxDepth = 60)
            if (!fragile.solvable) fragileUnsolved++

            val parFlag =
                when {
                    par <= 0 -> "NO-PAR"
                    baseOk && base.optimalMoves > par -> "PAR-TOO-TIGHT(${base.optimalMoves}>$par)"
                    else -> "ok"
                }
            if (parFlag != "ok") parMismatch++

            rows +=
                "%-10s par=%-3s base=%s(%s) mirror=%s(%s) fragile=%s %s".format(
                    level.id,
                    par.toString(),
                    if (baseOk) "Y" else "NO!",
                    if (baseOk) base.optimalMoves else "-",
                    if (mirror.solvable) "Y" else "no",
                    if (mirror.solvable) mirror.optimalMoves else "-",
                    if (fragile.solvable) "Y" else "no",
                    parFlag,
                )
        }

        println("\n===== LEVEL AUDIT (${rows.size} levels) =====")
        rows.forEach { println(it) }
        println("============================================")
        println("unsolvable(base)=$unsolved  mirror=$mirrorUnsolved  fragile=$fragileUnsolved  parIssues=$parMismatch")
    }
}

class EndlessAuditTest {
    private fun stackFor(level: Int): List<com.littlebridge.turn.app.Challenge> {
        val mods = mutableListOf<com.littlebridge.turn.app.Challenge>()
        if (level >= 3) mods.add(com.littlebridge.turn.app.Challenge.FOG)
        if (level >= 6) mods.add(com.littlebridge.turn.app.Challenge.BLIND)
        if (level >= 9) mods.add(com.littlebridge.turn.app.Challenge.MIRROR)
        if (level >= 12) mods.add(com.littlebridge.turn.app.Challenge.HIDDEN_WALLS)
        if (level >= 15) mods.add(com.littlebridge.turn.app.Challenge.MEMORY)
        return mods
    }

    @Test
    fun `endless generation audit`() {
        val solver = LevelSolver()
        val gen = com.littlebridge.turn.domain.generate.LevelGenerator()
        println("\n===== ENDLESS AUDIT =====")
        for (difficulty in 1..5) {
            var generated = 0
            var failed = 0
            var mirrorOk = 0
            var mirrorNo = 0
            var fragileOk = 0
            var fragileNo = 0
            for (seed in 1L..40L) {
                val level = gen.generate(seed = seed * 7919 + difficulty, difficulty = difficulty)
                if (level == null) {
                    failed++
                    continue
                }
                generated++
                val state = level.toGameState()
                if (solver.solve(state.copy(mirrorMode = true)).solvable) mirrorOk++ else mirrorNo++
                if (solver.solve(state.copy(fragileMode = true)).solvable) fragileOk++ else fragileNo++
            }
            println(
                "d$difficulty: generated=$generated/${generated + failed}  " +
                    "mirrorOk=$mirrorOk/$generated  fragileOk=$fragileOk/$generated",
            )
        }
        println("=========================")
    }
}
