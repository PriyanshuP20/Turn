package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.Tile
import com.littlebridge.turn.domain.model.TileType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetColorMatchTest {
    private val gameEngine = GameEngine()
    private val board =
        Board(
            rows = 3,
            columns = 3,
            tiles =
                List(9) { idx ->
                    Tile(Position(idx / 3, idx % 3), TileType.EMPTY)
                },
        )

    private fun stateWith(
        ballColor: BallColor,
        targetColor: BallColor,
    ) = GameState(
        levelId = "test",
        board = board,
        objects = listOf(Ball("b1", Position(0, 0), ballColor)),
        targets = listOf(Target("t1", Position(0, 0), targetColor)),
        rotation = BoardRotation.DEG_0,
        moveCount = 0,
        status = GameStatus.PLAYING,
        history = emptyList(),
        physicsMode = PhysicsMode.SLIDE,
    )

    @Test
    fun `red target accepts red ball`() {
        assertTrue(gameEngine.isSolved(stateWith(BallColor.RED, BallColor.RED)))
    }

    @Test
    fun `red target rejects blue ball`() {
        assertFalse(gameEngine.isSolved(stateWith(BallColor.BLUE, BallColor.RED)))
    }

    @Test
    fun `red target rejects green ball`() {
        assertFalse(gameEngine.isSolved(stateWith(BallColor.GREEN, BallColor.RED)))
    }

    @Test
    fun `red target rejects yellow ball`() {
        assertFalse(gameEngine.isSolved(stateWith(BallColor.YELLOW, BallColor.RED)))
    }

    @Test
    fun `blue target rejects red ball`() {
        assertFalse(gameEngine.isSolved(stateWith(BallColor.RED, BallColor.BLUE)))
    }

    @Test
    fun `green target rejects yellow ball`() {
        assertFalse(gameEngine.isSolved(stateWith(BallColor.YELLOW, BallColor.GREEN)))
    }

    @Test
    fun `neutral ball on red target solves`() {
        assertTrue(gameEngine.isSolved(stateWith(BallColor.NEUTRAL, BallColor.RED)))
    }

    @Test
    fun `neutral ball on any colored target solves`() {
        for (targetColor in listOf(BallColor.RED, BallColor.BLUE, BallColor.GREEN, BallColor.YELLOW)) {
            assertTrue(gameEngine.isSolved(stateWith(BallColor.NEUTRAL, targetColor)))
        }
    }

    @Test
    fun `neutral target accepts any color ball`() {
        for (ballColor in listOf(BallColor.RED, BallColor.BLUE, BallColor.GREEN, BallColor.YELLOW, BallColor.NEUTRAL)) {
            assertTrue(gameEngine.isSolved(stateWith(ballColor, BallColor.NEUTRAL)))
        }
    }

    @Test
    fun `mixed targets require correct color matches`() {
        val state =
            GameState(
                levelId = "test",
                board = board,
                objects =
                    listOf(
                        Ball("r", Position(0, 0), BallColor.RED),
                        Ball("b", Position(0, 1), BallColor.BLUE),
                    ),
                targets =
                    listOf(
                        Target("t1", Position(0, 0), BallColor.RED),
                        Target("t2", Position(0, 1), BallColor.BLUE),
                    ),
                rotation = BoardRotation.DEG_0,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
                physicsMode = PhysicsMode.SLIDE,
            )
        assertTrue(gameEngine.isSolved(state))
    }

    @Test
    fun `swapped colors do not solve`() {
        val state =
            GameState(
                levelId = "test",
                board = board,
                objects =
                    listOf(
                        Ball("r", Position(0, 0), BallColor.RED),
                        Ball("b", Position(0, 1), BallColor.BLUE),
                    ),
                targets =
                    listOf(
                        Target("t1", Position(0, 0), BallColor.BLUE),
                        Target("t2", Position(0, 1), BallColor.RED),
                    ),
                rotation = BoardRotation.DEG_0,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
                physicsMode = PhysicsMode.SLIDE,
            )
        assertFalse(gameEngine.isSolved(state))
    }
}
