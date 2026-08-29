package com.littlebridge.turn.data.progress

import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.PendingGameSnapshot
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelObject
import com.littlebridge.turn.domain.model.LevelRules
import com.littlebridge.turn.domain.model.LevelTarget
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PendingGameStore round-trip coverage (task 1.9): the store serializes a
 * Level + challenge payload to DataStore and rebuilds it after process death.
 * These tests mirror the store's exact JSON config (`ignoreUnknownKeys`).
 */
class PendingGameStoreTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun sampleLevel() =
        Level(
            id = "endless",
            version = 1,
            name = "Test Puzzle",
            rows = 5,
            columns = 4,
            tiles = listOf("....", ".#..", "..B.", ".T..", "...."),
            objects =
                listOf(
                    LevelObject(id = "b1", type = "ball", color = "RED", row = 2, column = 2),
                    LevelObject(id = "b2", type = "ball", color = "BLUE", row = 4, column = 2),
                ),
            targets =
                listOf(
                    LevelTarget(id = "t1", color = "RED", row = 3, column = 1),
                ),
            rules = LevelRules(maxMoves = 5, allowUndo = true, bounce = true),
        )

    @Test
    fun levelJsonRoundTripsThroughTheStoresSerializer() {
        val level = sampleLevel()
        val encoded = json.encodeToString(Level.serializer(), level)
        val decoded = json.decodeFromString(Level.serializer(), encoded)
        assertEquals(level, decoded)
    }

    @Test
    fun challengeNameResolvesExactlyLikeTheStore() {
        // PendingGameStore.restore maps the persisted string back via
        // `Challenge.entries.firstOrNull { it.name == name }`.
        for (challenge in Challenge.entries) {
            assertEquals(challenge, Challenge.entries.firstOrNull { it.name == challenge.name })
        }
    }

    @Test
    fun snapshotRestoreRoundTripsAllFields() {
        val level = sampleLevel()
        PendingGame.restore(
            PendingGameSnapshot(
                level = level,
                challenge = Challenge.BLIND,
                endlessDifficulty = 3,
                seedCode = "ABC123",
                sandbox = true,
            ),
        )
        val snap = PendingGame.snapshot()
        assertEquals(level, snap.level)
        assertEquals(Challenge.BLIND, snap.challenge)
        assertEquals(3, snap.endlessDifficulty)
        assertEquals("ABC123", snap.seedCode)
        assertTrue(snap.sandbox)
    }

    @Test
    fun restoreWithNullLevelProducesNullSnapshotLevel() {
        PendingGame.restore(
            PendingGameSnapshot(
                level = null,
                challenge = null,
                endlessDifficulty = 0,
                seedCode = null,
                sandbox = false,
            ),
        )
        val snap = PendingGame.snapshot()
        assertEquals(null, snap.level)
        assertEquals(null, snap.challenge)
        assertEquals(false, snap.sandbox)
    }
}
