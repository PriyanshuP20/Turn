package com.littlebridge.turn.presentation.game

import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.PersistedGameState
import com.littlebridge.turn.app.RunIdentity
import com.littlebridge.turn.app.activeChallenges
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.PhysicsMode
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FX-65/FX-68/FX-74: run identity, challenge consumption and persisted
 * endless counter. These are pure JVM tests of the immutable launch model.
 */
class ChallengePersistenceTest {
    private val json = Json { ignoreUnknownKeys = true }

    private val level =
        Level(
            id = "endless",
            tiles = listOf("#####", "#R  #", "#   #", "#  r#", "#####"),
            objects = emptyList(),
            targets = emptyList(),
        )

    @Before
    fun resetSingleton() {
        PendingGame.reset()
    }

    @Test
    fun freshRunGetsUniqueIdentity() {
        PendingGame.level = level
        PendingGame.seedCode = "SEED1"
        PendingGame.startRun()

        val first = PendingGame.runIdentity!!
        assertEquals("SEED1", first.seed)
        assertTrue(first.session.isNotEmpty())
        assertTrue(first.startedAt > 0)

        PendingGame.startRun()
        assertNotEquals(first, PendingGame.runIdentity)
    }

    @Test
    fun staleSnapshotIsNotCurrentRun() {
        val identity = RunIdentity.new("OLD")
        PendingGame.level = level
        PendingGame.runIdentity = identity
        val saved =
            PersistedGameState.from(
                LevelParser.parseToGameState("endless", level.tiles),
                runIdentity = identity,
            )
        assertTrue(PendingGame.isCurrentRun(saved, "endless"))

        // A new generated puzzle has a new identity: the old snapshot no
        // longer matches even though the level id is identical.
        PendingGame.startRun("NEW")
        assertFalse(PendingGame.isCurrentRun(saved, "endless"))
    }

    @Test
    fun identityAndEndlessCounterRoundTripThroughSnapshot() {
        PendingGame.level = level
        PendingGame.seedCode = "SEED2"
        PendingGame.endlessDifficulty = 4
        PendingGame.endlessSolvedThisRun = 7
        PendingGame.startRun()
        val original = PendingGame.snapshot()

        PendingGame.reset()
        PendingGame.restore(original)

        assertEquals(original.runIdentity, PendingGame.runIdentity)
        assertEquals(7, PendingGame.endlessSolvedThisRun)
        assertEquals(4, PendingGame.endlessDifficulty)
    }

    @Test
    fun persistedGameStateKeepsIdentityAcrossJsonRoundTrip() {
        val identity = RunIdentity.new("JSON")
        val state =
            LevelParser.parseToGameState("endless", level.tiles).copy(
                moveCount = 3,
                physicsMode = PhysicsMode.BOUNCE,
            )
        val persisted = PersistedGameState.from(state, maxTurns = 9, runIdentity = identity, sandbox = true)
        val encoded = json.encodeToString(PersistedGameState.serializer(), persisted)
        val decoded = json.decodeFromString(PersistedGameState.serializer(), encoded)

        assertEquals(identity, decoded.runIdentity)
        assertEquals(9, decoded.maxTurns)
        assertEquals(true, decoded.sandbox)
        assertEquals(state, decoded.applyTo(level.toGameState()))
    }

    @Test
    fun consumeChallengeClearsEveryRuleField() {
        PendingGame.challenge = Challenge.MIRROR
        PendingGame.stackedChallenges = listOf(Challenge.FRAGILE, Challenge.NO_UNDO)
        PendingGame.prepareRules(
            PendingGame.activeChallenges(),
            levelAllowUndo = true,
            sandboxEnabled = false,
        )
        PendingGame.maxTurns = 6
        PendingGame.restoredMaxTurns = 6

        assertFalse(PendingGame.rules().allowUndo)
        assertTrue(PendingGame.rules().mirror)
        assertTrue(PendingGame.rules().fragile)

        PendingGame.consumeChallenge()

        assertNull(PendingGame.challenge)
        assertTrue(PendingGame.stackedChallenges.isEmpty())
        val rules = PendingGame.rules()
        assertFalse(rules.mirror)
        assertFalse(rules.fragile)
        assertTrue(rules.allowUndo)
        assertEquals(-1, rules.maxTurns)
    }

    @Test
    fun prepareRulesIsIdempotentForAllowUndo() {
        PendingGame.prepareRules(listOf(Challenge.NO_UNDO), levelAllowUndo = true, sandboxEnabled = false)
        assertFalse(PendingGame.allowUndo)
        // Re-applying the same launch twice must not drop undo again in a way
        // that changes the rule source (the old `&&` mutation was ambiguous).
        PendingGame.prepareRules(listOf(Challenge.NO_UNDO), levelAllowUndo = true, sandboxEnabled = false)
        assertFalse(PendingGame.allowUndo)

        PendingGame.prepareRules(emptyList(), levelAllowUndo = true, sandboxEnabled = false)
        assertTrue(PendingGame.allowUndo)
    }
}
