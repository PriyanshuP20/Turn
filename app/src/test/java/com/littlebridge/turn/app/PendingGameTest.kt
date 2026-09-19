package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Regression: PendingGame carries launch payloads between screens — without
 * reset() a previous session's sandbox flag or challenge picks leak into an
 * unrelated level launch (doc #8).
 */
class PendingGameTest {

    @Test
    fun `reset clears every launch payload field`() {
        PendingGame.level = Level(id = "x", name = "", rows = 3, columns = 3, tiles = listOf("###", "#R#", "###"))
        PendingGame.challenge = com.littlebridge.turn.app.Challenge.FOG
        PendingGame.endlessDifficulty = 4
        PendingGame.seedCode = "ABCD1234"
        PendingGame.sandbox = true
        PendingGame.stackedChallenges = listOf(com.littlebridge.turn.app.Challenge.FOG)

        PendingGame.reset()

        assertNull(PendingGame.level)
        assertNull(PendingGame.challenge)
        assertEquals(0, PendingGame.endlessDifficulty)
        assertNull(PendingGame.seedCode)
        assertFalse(PendingGame.sandbox)
        assertEquals(emptyList<Challenge>(), PendingGame.stackedChallenges)
    }
}
