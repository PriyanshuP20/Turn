package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import org.junit.Assert.assertEquals
import org.junit.Test

class PhysicsEngineRotationTest {
    private val engine = PhysicsEngine()

    /**
     * A 5x5 pocket with the ball at the centre and a wall, a closed door,
     * and a hole in every surrounding direction.  Because the ball cannot
     * move from the centre under any gravity, the settled state must be
     * identical for every board rotation.
     */
    @Test
    fun passabilityIsRotationInvariant() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#O#D#",
                    "##R##",
                    "#.D.#",
                    "#####",
                ),
            )
        val baseState =
            GameState(
                levelId = "rotation-test",
                board = parsed.board,
                objects = parsed.balls,
                targets = parsed.targets,
                rotation = BoardRotation.DEG_0,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
            )

        val baseline = engine.settle(baseState)
        val baselineBall = baseline.objects.single() as Ball

        for (rotation in BoardRotation.entries.filter { it != BoardRotation.DEG_0 }) {
            val rotated = engine.settle(baseState.copy(rotation = rotation))
            val rotatedBall = rotated.objects.single() as Ball

            assertEquals("position must match for $rotation", baselineBall.position, rotatedBall.position)
            assertEquals("status must match for $rotation", baseline.status, rotated.status)
        }
    }
}
