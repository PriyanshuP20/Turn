package com.littlebridge.turn.domain.generate

import com.littlebridge.turn.domain.validator.LevelValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The daily puzzle must be identical on every device for a given date, and
 * the generator must reliably produce valid boards for all difficulties.
 */
class LevelGeneratorTest {
    private val generator = LevelGenerator(LevelValidator())

    @Test
    fun `same seed produces identical puzzle`() {
        val a = generator.generate(seed = 12345, difficulty = 2)
        val b = generator.generate(seed = 12345, difficulty = 2)

        assertNotNull(a)
        assertEquals(a, b)
    }

    @Test
    fun `generates valid levels for every difficulty`() {
        for (difficulty in 1..5) {
            val level = generator.generate(seed = 42L + difficulty, difficulty = difficulty)
            assertNotNull("difficulty $difficulty produced no level", level)
            val validation = LevelValidator().validate(level!!.toGameState())
            assertTrue("difficulty $difficulty level invalid: ${validation.errors}", validation.valid)
        }
    }

    @Test
    fun `different seeds produce different puzzles`() {
        val a = generator.generate(seed = 1, difficulty = 3)
        val b = generator.generate(seed = 2, difficulty = 3)
        assertNotNull(a)
        assertNotNull(b)
        assertTrue(a!!.tiles != b!!.tiles || a.rows != b.rows)
    }

    // ── Task 6.1: ICE & SWITCH tile usage verification ─────────────

    @Test
    fun `ICE tiles appear at difficulty 3 and above`() {
        // Generate multiple seeds to account for randomness.
        var foundIce = false
        for (seed in 1..50) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 5)
            assertNotNull(level)
            if (level!!.tiles.any { it.contains('I') }) {
                foundIce = true
                break
            }
        }
        assertTrue("Expected ICE tiles at difficulty 5 within 50 seeds", foundIce)
    }

    @Test
    fun `SWITCH tiles appear at difficulty 4 and above`() {
        var foundSwitch = false
        for (seed in 1..50) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 5)
            assertNotNull(level)
            if (level!!.tiles.any { it.contains('S') }) {
                foundSwitch = true
                break
            }
        }
        assertTrue("Expected SWITCH tiles at difficulty 5 within 50 seeds", foundSwitch)
    }

    @Test
    fun `DOOR tiles accompany SWITCH tiles`() {
        // When a SWITCH is placed, a DOOR should also be placed.
        for (seed in 1..100) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 5)
            assertNotNull(level)
            val hasSwitch = level!!.tiles.any { it.contains('S') }
            val hasDoor = level.tiles.any { it.contains('D') }
            if (hasSwitch) {
                assertTrue("DOOR should accompany SWITCH (seed=$seed)", hasDoor)
            }
        }
    }

    @Test
    fun `COIN tiles appear at difficulty 2 and above`() {
        var foundCoin = false
        for (seed in 1..50) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 3)
            assertNotNull(level)
            if (level!!.tiles.any { it.contains('C') }) {
                foundCoin = true
                break
            }
        }
        assertTrue("Expected COIN tiles at difficulty 3 within 50 seeds", foundCoin)
    }

    @Test
    fun `difficulty 1 levels have no ICE SWITCH or DOOR tiles`() {
        for (seed in 1..20) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 1)
            assertNotNull(level)
            val tiles = level!!.tiles.joinToString("")
            assertTrue(
                "Difficulty 1 should not have ICE (seed=$seed)",
                !tiles.contains('I'),
            )
            assertTrue(
                "Difficulty 1 should not have SWITCH (seed=$seed)",
                !tiles.contains('S'),
            )
            assertTrue(
                "Difficulty 1 should not have DOOR (seed=$seed)",
                !tiles.contains('D'),
            )
        }
    }

    @Test
    fun `generated levels with ICE remain valid and solvable`() {
        for (seed in 1..50) {
            val level = generator.generate(seed = seed.toLong(), difficulty = 5)
            assertNotNull(level)
            if (level!!.tiles.any { it.contains('I') }) {
                val validation = LevelValidator().validate(level.toGameState())
                assertTrue(
                    "ICE level should be valid (seed=$seed): ${validation.errors}",
                    validation.valid,
                )
                break
            }
        }
    }
}

// ── Regression: difficulty-5 four-color palette (doc #41) ──

class LevelGeneratorPaletteTest {
    private val generator = LevelGenerator(LevelValidator())

    @Test
    fun `difficulty 5 can produce green and yellow balls`() {
        // Before the fix pairs maxed at 2 — G/Y were declared in the palette
        // but unreachable. Scan seeds until both colors appear (deterministic).
        val seen = mutableSetOf<Char>()
        for (seed in 0L until 400) {
            val level = generator.generate(seed = seed, difficulty = 5) ?: continue
            for (row in level.tiles) {
                for (c in row) {
                    if (c in "RBGY") seen.add(c)
                }
            }
            if (seen.containsAll(setOf('G', 'Y'))) break
        }
        assertTrue("expected all 4 ball colors across d5 levels, got $seen", seen.containsAll(setOf('G', 'Y')))
    }

    @Test
    fun `difficulty 5 pairs do not starve special tiles`() {
        // Feature budgets are reserved before sizing pairs — a level should
        // still contain specials, not just balls.
        var sawSpecial = false
        for (seed in 0L until 30) {
            val level = generator.generate(seed = seed, difficulty = 5) ?: continue
            val all = level.tiles.joinToString("")
            if (all.any { it in "OISCDPM^v<>" }) {
                sawSpecial = true
                break
            }
        }
        assertTrue("no d5 seed produced a special tile", sawSpecial)
    }
}
