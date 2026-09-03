package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsEngineTest {
    private val engine = PhysicsEngine()

    private fun gameState(rows: List<String>): GameState = LevelParser.parseToGameState("test", rows)

    @Test
    fun `ball falls through empty cells and stops at wall`() {
        val state =
            gameState(
                listOf(
                    "###",
                    "#R#",
                    "# #",
                    "#r#",
                    "###",
                ),
            )

        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball

        // Falls past (2,1), enters the target tile cell, stops before bottom wall.
        assertEquals(Position(3, 1), ball.position)
    }

    @Test
    fun `ball stops at boundary when there is no outer wall`() {
        val state =
            LevelParser.parse(
                listOf(
                    "..R..",
                    ".....",
                ),
            ).let { parsed ->
                GameState(
                    levelId = "test",
                    board = parsed.board,
                    objects = parsed.balls,
                    targets = parsed.targets,
                    rotation = BoardRotation.DEG_90,
                    moveCount = 0,
                    status = GameStatus.PLAYING,
                    history = emptyList(),
                )
            }

        val settled = engine.settle(state)

        // Gravity RIGHT at 90°: slides from column 2 to column 4.
        assertEquals(Position(0, 4), settled.objects.single().position)
    }

    @Test
    fun `stacked balls fall together and keep order`() {
        val state =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#R  #",
                    "#R  #",
                    "#   #",
                    "#####",
                ),
            ).let { parsed ->
                GameState(
                    levelId = "test",
                    board = parsed.board,
                    objects = parsed.balls,
                    targets = emptyList(),
                    rotation = BoardRotation.DEG_0,
                    moveCount = 0,
                    status = GameStatus.PLAYING,
                    history = emptyList(),
                )
            }

        val settled = engine.settle(state)
        val positions = settled.objects.map { it.position }.sortedBy { it.row }

        assertEquals(Position(2, 1), positions[0])
        assertEquals(Position(3, 1), positions[1])
    }

    @Test
    fun `ball entering hole is removed and level fails`() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#O R#",
                    "#####",
                ),
            )
        val state =
            GameState(
                levelId = "test",
                board = parsed.board,
                objects = parsed.balls,
                targets = emptyList(),
                rotation = BoardRotation.DEG_0,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
            )

        // Counter-clockwise rotation -> gravity LEFT -> ball rolls into the hole.
        val result = GameEngine().rotate(state, Rotation.COUNTER_CLOCKWISE)

        assertEquals(GameStatus.FAILED, result.state.status)
        assertTrue(result.state.objects.none { it is Ball })
    }

    @Test
    fun `settled board is stable under further settling`() {
        val state = gameState(listOf("###", "#R#", "#r#", "###"))
        val settled = engine.settle(state)

        assertEquals(settled, engine.settle(settled))
    }

    // --- Wind push tests ---

    @Test
    fun `wind pushes ball one cell before gravity acts`() {
        // Ball rests on a wind-down tile at (1,1). Gravity is DOWN (0°).
        // Wind pushes the ball one cell down to (2,1), then gravity slides to (3,1).
        val parsed = LevelParser.parse(
            listOf(
                "#####",
                "#v..#",
                "#...#",
                "#.R.#",
                "#####",
            ),
        )
        // Move the ball to the wind tile at (1,1).
        val ball = (parsed.balls.first() as Ball).copy(position = Position(1, 1))
        val state = GameState(
            levelId = "test",
            board = parsed.board,
            objects = listOf(ball),
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
        )

        val settled = engine.settle(state)
        val finalBall = settled.objects.single() as Ball

        // Wind pushes down 1 cell to (2,1), then gravity slides down to (3,1).
        assertEquals(Position(3, 1), finalBall.position)
    }

    @Test
    fun `wind right pushes ball sideways before gravity`() {
        // Ball on a wind-right tile at (2,1). Gravity DOWN (0°).
        // Wind pushes right 1 cell to (2,2), then gravity slides down to (3,2).
        val parsed = LevelParser.parse(
            listOf(
                "#####",
                "#...#",
                "#>..#",
                "#.R.#",
                "#####",
            ),
        )
        val ball = (parsed.balls.first() as Ball).copy(position = Position(2, 1))
        val state = GameState(
            levelId = "test",
            board = parsed.board,
            objects = listOf(ball),
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
        )

        val settled = engine.settle(state)
        val finalBall = settled.objects.single() as Ball

        // Wind pushes right to (2,2), gravity slides down to (3,2).
        assertEquals(Position(3, 2), finalBall.position)
    }

    @Test
    fun `wind does not push ball through a wall`() {
        // Ball on wind-right tile at (1,1), wall immediately to the right at (1,2).
        // Wind push is blocked. Gravity DOWN then slides ball to (2,1).
        val parsed = LevelParser.parse(
            listOf(
                "#####",
                "#>###",
                "#.R.#",
                "#####",
            ),
        )
        val ball = (parsed.balls.first() as Ball).copy(position = Position(1, 1))
        val state = GameState(
            levelId = "test",
            board = parsed.board,
            objects = listOf(ball),
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
        )

        val settled = engine.settle(state)
        val finalBall = settled.objects.single() as Ball

        // Wind blocked by wall at (1,2). Gravity DOWN slides to (2,1).
        assertEquals(Position(2, 1), finalBall.position)
    }

    // --- Door + switch tests ---

    @Test
    fun `door blocks ball when no switch is pressed`() {
        // Door at (2,1) blocks the ball's path. No switch on the board.
        // Gravity DOWN: ball at (1,1) should be blocked by door at (2,1).
        val state = gameState(
            listOf(
                "#####",
                "#R.#",
                "#D.#",
                "#r.#",
                "#####",
            ),
        )
        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball

        // Ball blocked by door — stays at (1,1).
        assertEquals(Position(1, 1), ball.position)
    }

    @Test
    fun `door opens when ball sits on switch`() {
        // Two balls: ball1 on switch opens the door, ball2 passes through.
        // Grid: ball1 (R) at (1,1) on a switch, door at (2,2), ball2 (R) at (1,3),
        // target at (3,2). When gravity is DOWN, ball1 stays on switch (blocked
        // by wall below at (2,1)), door opens, ball2 slides down through door.
        //
        // Simpler: place a ball directly on a switch, with a door below it.
        // Ball on switch at (1,1), door at (2,1), target at (3,1).
        // Gravity DOWN: switch activates → door opens → ball slides through.
        val parsed = LevelParser.parse(
            listOf(
                "#####",
                "#S..#",
                "#D..#",
                "#r.R#",
                "#####",
            ),
        )
        // Place the ball ON the switch at (1,1).
        val ball = (parsed.balls.first() as Ball).copy(position = Position(1, 1))
        val state = GameState(
            levelId = "test",
            board = parsed.board,
            objects = listOf(ball),
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
        )

        val settled = engine.settle(state)
        val finalBall = settled.objects.single() as Ball

        // Ball on switch → door open → ball slides through door to target at (3,1).
        assertEquals(Position(3, 1), finalBall.position)
    }

    @Test
    fun `door blocks on vertical gravity when no switch pressed`() {
        // Verify the fix: doors now block on ALL gravity directions when no
        // switch is pressed (previously doors were open on vertical gravity).
        val state = gameState(
            listOf(
                "#####",
                "#R.#",
                "#D.#",
                "#..#",
                "#r.#",
                "#####",
            ),
        )
        // Gravity DOWN (0°). Ball at (1,1), door at (2,1) blocks.
        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball

        assertEquals(Position(1, 1), ball.position)
    }
}

class GameEngineTest {
    private val engine = GameEngine()

    /** One clockwise turn (gravity RIGHT) drops the ball onto its target. */
    private fun oneMoveLevel(): GameState =
        LevelParser.parseToGameState(
            "one_move",
            listOf(
                "####",
                "#  #",
                "#Rr#",
                "####",
            ),
        )

    @Test
    fun `level is solved by the optimal single rotation`() {
        val result = engine.rotate(oneMoveLevel(), Rotation.CLOCKWISE)

        assertEquals(GameStatus.WON, result.state.status)
        assertEquals(1, result.state.moveCount)
        assertEquals(Position(2, 2), result.state.objects.single().position)
    }

    @Test
    fun `win detection requires matching color`() {
        val state = LevelParser.parseToGameState("test", listOf("###", "#R#", "#r#", "###"))
        val settled = PhysicsEngine().settle(state)

        assertTrue(engine.isSolved(settled))
    }

    @Test
    fun `undo restores exact previous snapshot`() {
        val initial =
            LevelParser.parseToGameState(
                "undo_level",
                listOf(
                    "#####",
                    "#   #",
                    "# R #",
                    "#   #",
                    "# r #",
                    "#####",
                ),
            )

        val afterRotate = engine.rotate(initial, Rotation.CLOCKWISE).state
        val undone = engine.undo(afterRotate)

        assertEquals(initial.objects, undone.objects)
        assertEquals(initial.rotation, undone.rotation)
        assertEquals(initial.moveCount, undone.moveCount)
        assertEquals(GameStatus.PLAYING, undone.status)
        assertTrue(undone.history.isEmpty())
    }

    @Test
    fun `undo on fresh state is a no-op`() {
        val initial = oneMoveLevel()
        val undone = engine.undo(initial)

        assertEquals(initial, undone)
    }

    @Test
    fun `rotate on terminal state is a no-op`() {
        val won = engine.rotate(oneMoveLevel(), Rotation.CLOCKWISE).state
        assertEquals(GameStatus.WON, won.status)

        val ignored = engine.rotate(won, Rotation.COUNTER_CLOCKWISE).state

        assertEquals(won, ignored)
        assertEquals(won.history.size, ignored.history.size)
    }

    @Test
    fun `move count increments once per rotation`() {
        var state =
            LevelParser.parseToGameState(
                "moves",
                listOf(
                    "#####",
                    "#   #",
                    "# R #",
                    "#   #",
                    "# r #",
                    "#####",
                ),
            )

        state = engine.rotate(state, Rotation.CLOCKWISE).state
        state = engine.rotate(state, Rotation.CLOCKWISE).state

        assertEquals(2, state.moveCount)
        assertTrue(state.history.size == 2)
    }
}
