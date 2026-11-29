package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelParser
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** FX-23 / challenge wiring: challenge flags and the armed cap survive process death. */
class ChallengePersistenceTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val rows =
        listOf(
            "#####",
            "#R C#",
            "#   #",
            "#  r#",
            "#####",
        )

    @Test
    fun persistedStateRoundTripsChallengeFlagsAndCap() {
        val state =
            LevelParser.parseToGameState("endless", rows).copy(
                fragileMode = true,
                mirrorMode = true,
                allowUndo = false,
            )
        val persisted = PersistedGameState.from(state, maxTurns = 7)

        val encoded = json.encodeToString(PersistedGameState.serializer(), persisted)
        val decoded = json.decodeFromString(PersistedGameState.serializer(), encoded)

        assertEquals(persisted, decoded)
        assertEquals(7, decoded.maxTurns)
        val restored = decoded.applyTo(LevelParser.parseToGameState("endless", rows))
        assertTrue(restored.mirrorMode)
        assertTrue(restored.fragileMode)
        assertFalse(restored.allowUndo)
    }

    @Test
    fun persistedRunFlagsWinOverLaunchDefaultsOnRestore() {
        val level = Level(id = "endless", tiles = rows, objects = emptyList(), targets = emptyList())
        val saved =
            PersistedGameState.from(
                LevelParser.parseToGameState("endless", rows).copy(
                    fragileMode = false,
                    mirrorMode = false,
                    allowUndo = true,
                ),
                maxTurns = 7,
            )
        val snapshot =
            PendingGameSnapshot(
                level = level,
                challenge = Challenge.FRAGILE,
                endlessDifficulty = 1,
                seedCode = "SEED",
                sandbox = false,
                stackedChallenges = listOf(Challenge.FRAGILE),
                // Stale launch defaults from the previous screen.
                mirror = true,
                fragile = true,
                allowUndo = false,
                maxTurns = 9,
                gameState = saved,
            )

        PendingGame.restore(snapshot)

        assertFalse(PendingGame.mirror)
        assertFalse(PendingGame.fragile)
        assertTrue(PendingGame.allowUndo)
        assertEquals(7, PendingGame.maxTurns)
    }

    @Test
    fun pendingSnapshotRoundTripsFlagsWithoutASavedRun() {
        val snapshot =
            PendingGameSnapshot(
                level = null,
                challenge = Challenge.NO_UNDO,
                endlessDifficulty = 2,
                seedCode = null,
                sandbox = false,
                mirror = true,
                fragile = true,
                allowUndo = false,
                maxTurns = 5,
            )

        PendingGame.reset()
        PendingGame.restore(snapshot)

        assertEquals(snapshot, PendingGame.snapshot())
    }
}
