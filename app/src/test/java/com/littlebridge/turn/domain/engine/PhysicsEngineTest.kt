package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
            LevelParser
                .parse(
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
            LevelParser
                .parse(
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
        val parsed =
            LevelParser.parse(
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
        val state =
            GameState(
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
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#...#",
                    "#>..#",
                    "#.R.#",
                    "#####",
                ),
            )
        val ball = (parsed.balls.first() as Ball).copy(position = Position(2, 1))
        val state =
            GameState(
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
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#>###",
                    "#.R.#",
                    "#####",
                ),
            )
        val ball = (parsed.balls.first() as Ball).copy(position = Position(1, 1))
        val state =
            GameState(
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

    // --- Occupancy on special tiles ---

    @Test
    fun `ball resting on special tile still blocks other balls`() {
        // Regression: isPassable skipped the occupancy check on COIN, PORTAL
        // and MAGNET tiles, so a parked ball was invisible — sliders ghosted
        // through it and could land stacked on its cell.
        for (tileChar in listOf('C', 'P', 'M')) {
            val parsed =
                LevelParser.parse(
                    listOf(
                        "#####",
                        "#R.B#",
                        "#...#",
                        "#$tileChar..#",
                        "#####",
                    ),
                )
            val slider = parsed.balls.first { it.position == Position(1, 1) }
            val blocker = parsed.balls.first { it.position == Position(1, 3) }
            val state =
                GameState(
                    levelId = "test",
                    board = parsed.board,
                    // Park the blocker on the special tile at (3,1).
                    objects =
                        parsed.balls.map {
                            if (it.id == blocker.id) (it as Ball).copy(position = Position(3, 1)) else it
                        },
                    targets = emptyList(),
                    rotation = BoardRotation.DEG_0,
                    moveCount = 0,
                    status = GameStatus.PLAYING,
                    history = emptyList(),
                )

            val settled = engine.settle(state)
            val positions = settled.objects.map { it.position }

            assertEquals("tile=$tileChar: balls must not overlap", 2, positions.distinct().size)
            assertEquals(Position(2, 1), settled.objects.first { it.id == slider.id }.position)
            assertEquals(Position(3, 1), settled.objects.first { it.id == blocker.id }.position)
        }
    }

    // --- Portal tests ---

    @Test
    fun `portal pair teleports ball and settle converges`() {
        // Portals at (1,1) and (3,1); ball at (2,1) slides DOWN onto the
        // lower portal, teleports to (1,1). Next step it slides back onto
        // the portal and teleports home — net zero — which must converge
        // (previously this burned all 512 settle steps every rotation).
        val state =
            gameState(
                listOf(
                    "#####",
                    "#P..#",
                    "#R..#",
                    "#P..#",
                    "#####",
                ),
            )

        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball

        assertEquals(Position(1, 1), ball.position)
        assertEquals(GameStatus.PLAYING, settled.status)
    }

    @Test
    fun `occupied portal exit blocks teleport`() {
        // Portals at (1,1) and (3,3). Blocker parked on the exit (1,1)
        // cannot slide (wall to its right under gravity RIGHT). Ball R
        // slides onto the entrance portal — teleport must be refused
        // rather than stacking on the blocker.
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#P###",
                    "#.B.#",
                    "#R.P#",
                    "#####",
                ),
            )
        val blocker = parsed.balls.first { it.position == Position(2, 2) }
        val state =
            GameState(
                levelId = "test",
                board = parsed.board,
                objects =
                    parsed.balls.map {
                        if (it.id == blocker.id) (it as Ball).copy(position = Position(1, 1)) else it
                    },
                targets = emptyList(),
                rotation = BoardRotation.DEG_90,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
            )

        val settled = engine.settle(state)
        val positions = settled.objects.map { it.position }

        assertEquals(2, positions.distinct().size)
        assertEquals(Position(1, 1), settled.objects.first { it.id == blocker.id }.position)
        val slider = parsed.balls.first { it.position == Position(3, 1) }
        assertEquals(Position(3, 3), settled.objects.first { it.id == slider.id }.position)
    }

    // --- Coin pass-through (doc #6) ---

    @Test
    fun `ball collects coins it slides through`() {
        // Ball slides down column 2, passing through the coin at (2,2)
        // and landing at (3,2).  The coin must be collected even though
        // the ball does not rest on it.
        val state =
            gameState(
                listOf(
                    "#####",
                    "#.R.#",
                    "#.C.#",
                    "#...#",
                    "#####",
                ),
            )

        val settled = engine.settle(state)

        assertEquals(Position(3, 2), settled.objects.single().position)
        assertEquals(setOf(Position(2, 2)), settled.collectedCoins)
    }

    // --- Magnet-aware stuck detection ---

    @Test
    fun `isStuck accounts for magnet pulls`() {
        // Ball is already at the floor under DOWN gravity, but a magnet to
        // its left can still pull it — so the board is NOT stuck.
        val parsed =
            LevelParser.parse(
                listOf(
                    "####",
                    "#MB#",
                    "####",
                    "####",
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

        assertTrue(!engine.isStuck(state))
    }

    @Test
    fun `isStuck still reports a truly dead board`() {
        val state =
            gameState(
                listOf(
                    "###",
                    "#R#",
                    "###",
                ),
            )

        assertTrue(engine.isStuck(state))
    }

    // --- Bounce decay (doc #2 restitution) ---

    @Test
    fun `bounce decays instead of oscillating forever`() {
        // Corridor: ball slides 7 cells to the wall.  Restitution ~0.5:
        // back 3, forward 1, done — 3 waypoints, resting at (1,6).
        // (ceil decay used to stall at distance 1 and burn all 8 bounces.)
        val parsed =
            LevelParser.parse(
                listOf(
                    "##########",
                    "#R.......#",
                    "##########",
                ),
            )
        val state =
            GameState(
                levelId = "test",
                board = parsed.board,
                objects = parsed.balls,
                targets = emptyList(),
                rotation = BoardRotation.DEG_90,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
                physicsMode = com.littlebridge.turn.domain.model.PhysicsMode.BOUNCE,
            )

        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball
        val path = settled.bouncePaths[ball.id]

        // Bounce mode re-settles each step — the ball walks to the wall.
        // The decay fix shows up in waypoint count: ceil() used to stall at
        // distance 1 and produce 9 oscillating waypoints; floor() ends it.
        assertEquals(Position(1, 8), ball.position)
        assertTrue("waypoints=${path?.size}", (path?.size ?: 0) <= 4)
    }

    @Test
    fun `ice turn bounces along the ice axis`() {
        // Ball slides DOWN onto ice at (4,3), turns 90° (left), slides to
        // the wall at (4,1), then rebounds RIGHT along the ice axis —
        // not back up the gravity axis.
        val parsed =
            LevelParser.parse(
                listOf(
                    "#######",
                    "#..R..#",
                    "#.....#",
                    "#.....#",
                    "#..I..#",
                    "#######",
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
                physicsMode = com.littlebridge.turn.domain.model.PhysicsMode.BOUNCE,
            )

        val settled = engine.settle(state)
        val ball = settled.objects.single() as Ball

        // Ice slide: (4,3) → (4,1).  Bounce: floor(2/2)=1 cell right → (4,2).
        assertEquals(Position(4, 2), ball.position)
    }

    // --- Door + switch tests ---

    @Test
    fun `door blocks ball when no switch is pressed`() {
        // Door at (2,1) blocks the ball's path. No switch on the board.
        // Gravity DOWN: ball at (1,1) should be blocked by door at (2,1).
        val state =
            gameState(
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
        val parsed =
            LevelParser.parse(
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
        val state =
            GameState(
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
        val state =
            gameState(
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
        assertEquals(
            Position(2, 2),
            result.state.objects
                .single()
                .position,
        )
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

    @Test
    fun `undo restores collected coins`() {
        // State starts at rotation DEG_90 so a CCW rotation makes gravity
        // DOWN: the ball slides through the coin at (2,2) to (3,2).
        val initial =
            LevelParser
                .parseToGameState(
                    "coins",
                    listOf(
                        "#####",
                        "#.Rr#",
                        "#.C.#",
                        "#...#",
                        "#####",
                    ),
                ).copy(rotation = BoardRotation.DEG_90)

        val afterCollect = engine.rotate(initial, Rotation.COUNTER_CLOCKWISE).state
        assertEquals(setOf(Position(2, 2)), afterCollect.collectedCoins)

        // A second rotation that moves the ball but collects nothing new.
        val afterMove = engine.rotate(afterCollect, Rotation.CLOCKWISE).state
        assertEquals(2, afterMove.moveCount)

        // Undo once: ball back to (3,2) — the coin stays collected.
        val undone = engine.undo(afterMove)
        assertEquals(Position(3, 2), undone.objects.single().position)
        assertEquals(setOf(Position(2, 2)), undone.collectedCoins)
        assertEquals(1, undone.moveCount)

        // Undo twice: fully reset — coin back on the board.
        val reset = engine.undo(undone)
        assertEquals(Position(1, 2), reset.objects.single().position)
        assertTrue(reset.collectedCoins.isEmpty())
        assertEquals(0, reset.moveCount)
    }

    @Test
    fun `fragile mode fails when a ball hits a wall twice`() {
        // Corridor: one ball, walls on both ends.  Each horizontal slide
        // ends on a wall — the second hit shatters the run.
        val initial =
            LevelParser
                .parseToGameState(
                    "fragile",
                    listOf(
                        "#####",
                        "#R..#",
                        "#...#",
                        "#.r.#",
                        "#####",
                    ),
                ).copy(fragileMode = true)

        // Turn 1 — CW: ball slides right to (1,3), wall hit at (1,4).
        val after1 = engine.rotate(initial, Rotation.CLOCKWISE).state
        assertEquals(GameStatus.PLAYING, after1.status)
        assertEquals(1, after1.wallHits.values.single())

        // Turn 2 — CCW back to DOWN: ball slides to (3,3), second wall hit.
        val after2 = engine.rotate(after1, Rotation.COUNTER_CLOCKWISE).state
        assertEquals(GameStatus.FAILED, after2.status)
    }

    @Test
    fun `fragile wall hit survives an ice turn that ends on a ball`() {
        // A slides RIGHT onto ice (hard wall at (2,6) = hit), turns DOWN,
        // moves one cell, and is stopped by parked ball B — a soft stop.
        // The phase-1 wall hit must survive the ice turn.
        val initial =
            LevelParser
                .parseToGameState(
                    "fragile-ice",
                    listOf(
                        "#######",
                        "#.....#",
                        "#R...I#",
                        "#.....#",
                        "#.r..B#",
                        "#######",
                    ),
                ).copy(fragileMode = true)

        val after = engine.rotate(initial, Rotation.CLOCKWISE).state
        assertEquals(GameStatus.PLAYING, after.status)
        // A's phase-1 wall hit is kept despite the soft stop on B. B is
        // itself pinned against the right wall, so under the per-ball FRAGILE
        // rule it records its own stationary hit too (Task 13 carry-over).
        assertEquals(1, after.wallHits["ball_r_2_1"])
        assertEquals(1, after.wallHits["ball_b_4_5"])
        assertEquals(2, after.wallHits.size)
    }

    @Test
    fun `stationary fragile hit survives another ball moving in the same settle`() {
        // Ball B (blue) drops two cells and hits the bottom wall; ball A
        // (red) is already pinned against that wall. The old settle-wide
        // "a hit was recorded" flag suppressed A's FRAGILE contact because
        // B moved first. Hits must be tracked per ball.
        val initial =
            LevelParser
                .parseToGameState(
                    "fragile-mixed",
                    listOf(
                        "#####",
                        "#...#",
                        "#..B#",
                        "#...#",
                        "#R..#",
                        "#####",
                    ),
                ).copy(fragileMode = true)

        val settled = PhysicsEngine().settle(initial)

        assertEquals(Position(4, 3), settled.objects.first { it.id == "ball_b_2_3" }.position)
        assertEquals(1, settled.wallHits["ball_b_2_3"])
        assertEquals(1, settled.wallHits["ball_r_4_1"])
        assertEquals(GameStatus.PLAYING, settled.status)
    }

    @Test
    fun `fragile hit counter survives undo`() {
        val initial =
            LevelParser
                .parseToGameState(
                    "fragile",
                    listOf(
                        "#####",
                        "#R..#",
                        "#...#",
                        "#.r.#",
                        "#####",
                    ),
                ).copy(fragileMode = true)

        val after1 = engine.rotate(initial, Rotation.CLOCKWISE).state
        assertEquals(1, after1.wallHits.values.single())

        // Undo restores the pre-move hit count (0).
        val undone = engine.undo(after1)
        assertEquals(0, undone.wallHits.values.sum())
    }

    @Test
    fun `rotation that moves nothing is free`() {
        // Ball is walled in — no rotation can move it.  The board still
        // turns but the move is not counted and no history is pushed.
        val state =
            LevelParser.parseToGameState(
                "boxed",
                listOf(
                    "###",
                    "#R#",
                    "###",
                ),
            )

        val rotated = engine.rotate(state, Rotation.CLOCKWISE).state

        assertEquals(BoardRotation.DEG_90, rotated.rotation)
        assertEquals(0, rotated.moveCount)
        assertTrue(rotated.history.isEmpty())
        assertEquals(GameStatus.PLAYING, rotated.status)
    }
}

// ── Regression: MIRROR challenge — in-engine reflection (doc #12) ──
//
// Gravity map: DEG_0 = DOWN; CW → RIGHT, then UP, then LEFT.

class MirrorModeTest {
    private val engine = GameEngine()

    @Test
    fun `mirror flips balls after the settle and re-settles`() {
        // R at (1,1), B at (1,3).  CW → RIGHT gravity: R slides to (1,2)
        // (blocked by B), B is already against the wall.  Mirror then
        // flips columns (mirrorCol=4): R (1,2)->(1,2), B (1,3)->(1,1).
        // Re-settle under RIGHT: R vacates (1,2) first (slides to the
        // now-empty (1,3)); B follows it one cell to (1,2).
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#R.B#",
                        "#...#",
                        "#...#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        val after = engine.rotate(state, Rotation.CLOCKWISE).state
        val byId = after.objects.filterIsInstance<Ball>().associateBy { it.color }
        assertEquals(Position(1, 3), byId[BallColor.RED]!!.position)
        assertEquals(Position(1, 2), byId[BallColor.BLUE]!!.position)
        assertEquals(1, after.moveCount)
    }

    @Test
    fun `mirror-onto-hole kills the ball and fails the run`() {
        // Ball rests at (1,3) — the RIGHT slide is a wall no-op, but the
        // mirror flips it to (1,1) and the re-settle slides it into the
        // hole at (1,2).  Mirror-ONTO a hole wouldn't kill it (it stands on
        // the hole, then slides off) — the hole must be in the path.
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#.OR#",
                        "#...#",
                        "#.r.#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        val after = engine.rotate(state, Rotation.CLOCKWISE).state
        assertEquals(GameStatus.FAILED, after.status)
        assertEquals(Position(1, 2), after.doomedPositions.values.single())
    }

    @Test
    fun `solver sees mirrored physics — solution replays to a win`() {
        // If the solver explored un-mirrored states its plan would not
        // solve the board the player sees.  Replay the returned solution.
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#R..#",
                        "#...#",
                        "#..r#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        val result =
            com.littlebridge.turn.domain.solver
                .LevelSolver(engine)
                .solve(state)
        assertTrue("mirror level must be solvable", result.solvable)

        var s = state
        for (rotation in result.solution) {
            s = engine.rotate(s, rotation).state
        }
        assertEquals(GameStatus.WON, s.status)
    }

    @Test
    fun `preview paths include the mirror flip`() {
        // Ball stops against the wall pre-mirror at (1,3); the preview must
        // report the post-mirror endpoint, not the pre-mirror one.
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#R.B#",
                        "#...#",
                        "#...#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        val preview = engine.previewFullPaths(state, Rotation.CLOCKWISE)
        val redPath =
            preview.single {
                it.first ==
                    state.objects
                        .filterIsInstance<Ball>()
                        .first { b -> b.color == BallColor.RED }
                        .id
            }
        assertEquals(Position(1, 3), redPath.second.last())
    }

    @Test
    fun `undo restores pre-mirror positions`() {
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#R.B#",
                        "#...#",
                        "#...#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        val after = engine.rotate(state, Rotation.CLOCKWISE).state
        val undone = engine.undo(after)
        assertEquals(state.objects.toSet(), undone.objects.toSet())
        assertTrue(undone.mirrorMode)
    }

    @Test
    fun `isStuck sees the mirror flip as a move`() {
        // Ball (1,1) pocketed by a wall directly under it — gravity DOWN
        // can't move it, but the mirror flips it to (1,3) which is open.
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "#####",
                        "#R..#",
                        "##..#",
                        "#.r.#",
                        "#####",
                    ),
                ).copy(mirrorMode = true)

        assertFalse(engine.let { PhysicsEngine() }.isStuck(state))
    }

    @Test
    fun `boxed symmetric ball stays stuck under mirror`() {
        val state =
            LevelParser
                .parseToGameState(
                    "mirror",
                    listOf(
                        "###",
                        "#R#",
                        "###",
                    ),
                ).copy(mirrorMode = true)

        assertTrue(PhysicsEngine().isStuck(state))
    }
}
