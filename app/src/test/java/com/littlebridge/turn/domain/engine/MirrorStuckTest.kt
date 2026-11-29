package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** MIRROR stuck detection must use the same mirror+re-settle pipeline as rotate. */
class MirrorStuckTest {
    private val engine = PhysicsEngine()

    @Test
    fun isStuckMatchesRotateUnderMirror() {
        // Gravity LEFT: the ball is pinned by the wall at (1,1), so gravity
        // cannot move it. The mirror flips it to (1,3), but re-settling under
        // the SAME gravity slides it straight back to (1,2) — a no-op just
        // like a rotation whose final objects match the start. Reporting
        // "not stuck" here contradicts what the player actually sees.
        val state =
            LevelParser
                .parseToGameState(
                    "mirror-stuck",
                    listOf(
                        "######",
                        "##R..#",
                        "######",
                    ),
                ).copy(rotation = BoardRotation.DEG_270, mirrorMode = true)

        val red = state.objects.filterIsInstance<Ball>().single()
        assertEquals(Position(1, 2), red.position)

        assertTrue(engine.isStuck(state))
    }
}
