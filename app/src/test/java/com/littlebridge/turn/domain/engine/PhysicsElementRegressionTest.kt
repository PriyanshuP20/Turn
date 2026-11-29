package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.presentation.game.compressTrajectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Element-interaction regressions: bounce/coin/FRAGILE/portal/magnet physics. */
class PhysicsElementRegressionTest {
    private val physics = PhysicsEngine()
    private val engine = GameEngine()

    private fun p(
        row: Int,
        column: Int,
    ) = Position(row, column)

    private fun ballAt(
        state: GameState,
        color: BallColor,
    ): Ball = state.objects.filterIsInstance<Ball>().first { it.color == color }

    @Test
    fun bounceStopsAtBallWithoutRebound() {
        // B is pinned against the right wall, so only the red ball moves.
        // Under bounce gravity the red ball must stop dead on B (1,5): a
        // ball-to-ball contact is soft and must not start rebound legs.
        val state =
            LevelParser
                .parseToGameState(
                    "bounce-ball",
                    listOf(
                        "########",
                        "#R....B#",
                        "########",
                    ),
                ).copy(rotation = BoardRotation.DEG_90, physicsMode = PhysicsMode.BOUNCE)

        val settled = physics.settle(state)
        val red = ballAt(settled, BallColor.RED)

        assertEquals(p(1, 5), red.position)
        assertEquals(
            listOf(p(1, 1), p(1, 2), p(1, 3), p(1, 4), p(1, 5)),
            settled.trajectoryPaths[red.id],
        )
    }

    @Test
    fun coinCollectedBeforeHoleDeath() {
        // The ball crosses the coin at (2,1) immediately before falling into
        // the hole at (3,1). Dying must not erase a coin it actually crossed.
        val state =
            LevelParser.parseToGameState(
                "coin-hole",
                listOf(
                    "#####",
                    "#R..#",
                    "#C..#",
                    "#O..#",
                    "#####",
                ),
            )

        val settled = physics.settle(state)

        assertEquals(setOf(p(2, 1)), settled.collectedCoins)
        assertEquals(GameStatus.FAILED, settled.status)
        assertTrue(settled.objects.filterIsInstance<Ball>().isEmpty())
    }

    @Test
    fun cancelledMovementDoesNotCollectOrTrail() {
        // Three portals in row-major order: both entrances resolve to the
        // first one, so the blue ball's teleport is cancelled by the red
        // ball's claimed destination. Its coin and trajectory must not be
        // credited — a cancelled ball never physically gets there. Red's
        // wall+ice double impact ends the settle immediately via FRAGILE.
        val initial =
            LevelParser
                .parseToGameState(
                    "cancelled",
                    listOf(
                        "#######",
                        "#PR..B#",
                        "#....C#",
                        "#PI..P#",
                        "#.#..##",
                        "#######",
                    ),
                ).copy(fragileMode = true)

        val settled = physics.settle(initial)
        val red = ballAt(initial, BallColor.RED)
        val blue = ballAt(initial, BallColor.BLUE)

        assertEquals(GameStatus.FAILED, settled.status)
        assertTrue("collected=${settled.collectedCoins}", settled.collectedCoins.isEmpty())
        assertFalse(settled.trajectoryPaths.containsKey(blue.id))
        assertTrue(settled.trajectoryPaths.containsKey(red.id))
    }

    @Test
    fun fragileCountsEachImpact() {
        // Phase 1 slams the right wall; the ice leg then slams the bottom
        // wall in the SAME rotation. Two hard impacts must shatter at once.
        val initial =
            LevelParser
                .parseToGameState(
                    "fragile-double",
                    listOf(
                        "#####",
                        "#R.I#",
                        "#...#",
                        "#...#",
                        "#####",
                    ),
                ).copy(fragileMode = true)

        val after = engine.rotate(initial, Rotation.CLOCKWISE).state
        val red = ballAt(initial, BallColor.RED)

        assertEquals(GameStatus.FAILED, after.status)
        assertEquals(2, after.wallHits[red.id])
    }

    @Test
    fun magnetThenWindStackUsesVacatedCell() {
        // Magnet pulls B off (2,2) and R onto the wind-right tile (2,1).
        // The wind must then push R into the cell B just vacated — instead
        // of being blocked by B's stale pre-step position.
        val state =
            LevelParser.parseToGameState(
                "magnet-wind",
                listOf(
                    "######",
                    "#M...#",
                    "#>B..#",
                    "#R...#",
                    "######",
                ),
            )

        val settled = physics.settle(state)

        assertEquals(p(3, 2), ballAt(settled, BallColor.RED).position)
        assertEquals(p(3, 1), ballAt(settled, BallColor.BLUE).position)
    }

    @Test
    fun portalExitUsesPostStepOccupancy() {
        // B starts on the portal exit (1,1) but slides away to (1,5) in this
        // step. R lands on the other portal and must teleport into the cell
        // B has vacated, not be refused by its stale occupancy.
        val parsed =
            LevelParser.parse(
                listOf(
                    "#######",
                    "#P.B..#",
                    "#R..P##",
                    "#######",
                ),
            )
        val red = parsed.balls.filterIsInstance<Ball>().first { it.color == BallColor.RED }
        val blue = parsed.balls.filterIsInstance<Ball>().first { it.color == BallColor.BLUE }
        val state =
            GameState(
                levelId = "portal-post-step",
                board = parsed.board,
                objects = listOf(red, blue.copy(position = p(1, 1))),
                targets = emptyList(),
                rotation = BoardRotation.DEG_90,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
            )

        val settled = physics.settle(state)
        val settledRed = ballAt(settled, BallColor.RED)

        assertEquals(p(1, 4), settledRed.position)
        assertTrue(
            "trail=${settled.trajectoryPaths[red.id]}",
            settled.trajectoryPaths[red.id]?.contains(p(1, 1)) == true,
        )
    }

    @Test
    fun netZeroPreMoveRecordsCoinAndHit() {
        // Wind-up first moves the ball onto the coin at (2,2); gravity then
        // returns it to (3,2), where the wall below absorbs the impact. The
        // board is unchanged, so this must be a free turn — but the coin and
        // the hard hit still happened and must be recorded.
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#R..#",
                    "#.C.#",
                    "#.^.#",
                    "#####",
                ),
            )
        val red = parsed.balls.filterIsInstance<Ball>().first { it.color == BallColor.RED }
        val initial =
            GameState(
                levelId = "net-zero",
                board = parsed.board,
                objects = listOf(red.copy(position = p(3, 2))),
                targets = emptyList(),
                rotation = BoardRotation.DEG_90,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
                fragileMode = true,
            )

        val after = engine.rotate(initial, Rotation.COUNTER_CLOCKWISE).state

        assertEquals(setOf(p(2, 2)), after.collectedCoins)
        assertEquals(1, after.wallHits[red.id])
        assertEquals(0, after.moveCount)
        assertTrue(after.history.isEmpty())
        assertEquals(GameStatus.PLAYING, after.status)
    }

    @Test
    fun portalNetZeroExitCannotBeClaimedBySecondBall() {
        // Red is parked on portal EXIT (1,1) and slides down onto entrance
        // (3,1) under gravity, teleporting back to where it started — a
        // net-zero return. Blue lands on the third portal (3,3) whose paired
        // exit is that same (1,1) cell. The exit is claimed by red's resolved
        // teleport, so blue must be refused and stay on its own entrance.
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#PR.#",
                    "#..B#",
                    "#P.P#",
                    "#####",
                ),
            )
        val red = parsed.balls.filterIsInstance<Ball>().first { it.color == BallColor.RED }
        val blue = parsed.balls.filterIsInstance<Ball>().first { it.color == BallColor.BLUE }
        val state =
            GameState(
                levelId = "portal-net-zero-overlap",
                board = parsed.board,
                objects = listOf(red.copy(position = p(1, 1)), blue),
                targets = emptyList(),
                rotation = BoardRotation.DEG_0,
                moveCount = 0,
                status = GameStatus.PLAYING,
                history = emptyList(),
            )

        val settled = physics.settle(state)
        val redAfter = ballAt(settled, BallColor.RED)
        val blueAfter = ballAt(settled, BallColor.BLUE)

        assertEquals(p(1, 1), redAfter.position)
        assertEquals(p(3, 3), blueAfter.position)
        assertEquals(
            2,
            settled.objects
                .map { it.position }
                .distinct()
                .size,
        )
    }

    @Test
    fun compressTrajectoryKeepsPortalHops() {
        // Two adjacent portals aligned with the incoming slide produce the
        // same direction vector as an ordinary step. Corner compression must
        // still keep both portal cells so the renderer animates the hop.
        val cells =
            listOf(
                p(3, 1),
                p(2, 1),
                p(1, 1),
            )

        // The start cell is implicit in the renderer, so the compressed
        // waypoints are the two portal cells themselves.
        assertEquals(
            listOf(p(2, 1), p(1, 1)),
            compressTrajectory(cells, portalCells = setOf(p(2, 1), p(1, 1))),
        )
    }
}
