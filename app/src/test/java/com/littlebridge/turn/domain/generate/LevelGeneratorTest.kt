package com.littlebridge.turn.domain.generate

import com.littlebridge.turn.domain.model.Level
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
}
