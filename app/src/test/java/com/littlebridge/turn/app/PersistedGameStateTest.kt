package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/** Task 9: the persisted in-progress state round-trips through the stores JSON config. */
class PersistedGameStateTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun persistedStateRoundTripsAndRebuildsTheExactGameState() {
        val level =
            Level(
                id = "endless",
                tiles = listOf("#####", "#R C#", "#   #", "#  r#", "#####"),
                objects = emptyList(),
                targets = emptyList(),
            )
        val history =
            GameSnapshot(
                objects = listOf(Ball("b1", Position(1, 2), BallColor.RED)),
                rotation = BoardRotation.DEG_0,
                moveCount = 1,
                collectedCoins = setOf(Position(1, 3)),
                wallHits = mapOf("b1" to 1),
            )
        val state =
            LevelParser.parseToGameState(level.id, level.tiles).copy(
                objects = listOf(Ball("b1", Position(3, 2), BallColor.RED)),
                rotation = BoardRotation.DEG_90,
                moveCount = 3,
                status = GameStatus.FAILED,
                history = listOf(history),
                physicsMode = PhysicsMode.BOUNCE,
                fragileMode = true,
                mirrorMode = true,
                wallHits = mapOf("b1" to 2),
                collectedCoins = setOf(Position(1, 3), Position(3, 2)),
            )

        val persisted = PersistedGameState.from(state)
        val encoded = json.encodeToString(PersistedGameState.serializer(), persisted)
        val decoded = json.decodeFromString(PersistedGameState.serializer(), encoded)

        assertEquals(persisted, decoded)
        assertEquals(state, decoded.applyTo(level.toGameState()))
    }
}
