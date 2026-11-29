package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Task 9 regressions: FRAGILE counters must survive a rotation whose final
 * object positions are unchanged, and undo must restore every persistent
 * field while explicitly clearing transient render state.
 */
class GameEngineAuditFixTest {
    private val engine = GameEngine()

    @Test
    fun fragileWallHitsSurviveUnchangedObjects() {
        // A ball boxed in by walls cannot move under any gravity, but every
        // rotation still slams it into a wall. The objects-equality shortcut
        // must not throw away the hit (or the FRAGILE failure it triggers).
        val start =
            LevelParser
                .parseToGameState(
                    "level_001",
                    listOf("###", "#R#", "###"),
                ).copy(fragileMode = true)
        val ballId = start.objects.single().id

        val first = engine.rotate(start, Rotation.CLOCKWISE).state
        assertEquals(start.objects, first.objects)
        assertEquals(1, first.wallHits[ballId])
        assertEquals(GameStatus.PLAYING, first.status)

        val second = engine.rotate(first, Rotation.COUNTER_CLOCKWISE).state
        assertEquals(2, second.wallHits[ballId])
        assertEquals(GameStatus.FAILED, second.status)
    }

    @Test
    fun undoRestoresAllPersistentFields() {
        val snapshot =
            GameSnapshot(
                objects = listOf(Ball("b1", Position(2, 2), BallColor.BLUE)),
                rotation = BoardRotation.DEG_270,
                moveCount = 4,
                collectedCoins = setOf(Position(1, 2)),
                wallHits = mapOf("b1" to 2),
            )
        val current =
            LevelParser
                .parseToGameState(
                    "level_007",
                    listOf("#####", "#R C#", "#   #", "#  r#", "#####"),
                ).copy(
                    physicsMode = PhysicsMode.BOUNCE,
                    allowUndo = false,
                    declaredMaxMoves = 9,
                    fragileMode = true,
                    mirrorMode = true,
                    status = GameStatus.FAILED,
                    objects = listOf(Ball("b1", Position(3, 3), BallColor.BLUE)),
                    rotation = BoardRotation.DEG_90,
                    moveCount = 5,
                    collectedCoins = setOf(Position(1, 2), Position(3, 2)),
                    wallHits = mapOf("b1" to 3),
                    history = listOf(snapshot),
                    // Transient render state must be cleared by undo.
                    doomedPositions = mapOf("b1" to Position(0, 0)),
                    trajectoryPaths = mapOf("b1" to listOf(Position(1, 1), Position(2, 1))),
                    bouncePaths = mapOf("b1" to listOf(Position(2, 2))),
                )

        val restored = engine.undo(current)

        // Equality against a copy of the whole state pins every field: any
        // persistent field dropped by a hand-written reconstruction fails.
        assertEquals(
            current.copy(
                objects = snapshot.objects,
                rotation = snapshot.rotation,
                moveCount = snapshot.moveCount,
                status = GameStatus.PLAYING,
                history = emptyList(),
                collectedCoins = snapshot.collectedCoins,
                wallHits = snapshot.wallHits,
                doomedPositions = emptyMap(),
                trajectoryPaths = emptyMap(),
                bouncePaths = emptyMap(),
            ),
            restored,
        )
    }
}
