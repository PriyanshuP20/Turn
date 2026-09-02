package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallPath
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.Direction
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.TileType

class PhysicsEngine {
    fun settle(state: GameState): GameState {
        var current = state
        var steps = 0

        while (current.status != GameStatus.FAILED && steps < MAX_SETTLE_STEPS) {
            val result = step(current)
            current = result.state
            if (!result.changed) break
            steps++
        }

        // Stuck detection (doc #14): if no ball moved and the puzzle isn't
        // solved, the player is in a dead-end.  The GameEngine will check
        // isSolved separately; here we just flag the no-movement case so
        // the UI can offer a restart hint.  We do NOT auto-fail — the
        // player may still rotate to a different gravity direction.
        return current
    }

    /**
     * Returns true if no ball can move under the current gravity, meaning
     * the player must rotate to make progress (doc #14: stuck detection).
     * This is NOT a failure — it's a signal for the UI to hint "rotate."
     */
    fun isStuck(state: GameState): Boolean {
        if (state.status == GameStatus.FAILED || state.status == GameStatus.WON) return false
        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()
        val switchesActive =
            balls.any { ball ->
                state.board.tileAt(ball.position)?.type == TileType.SWITCH
            }
        return balls.none { ball ->
            calculateNextPosition(
                ball, gravity, state.board, state.objects,
                state.rotation, state.physicsMode == PhysicsMode.BOUNCE,
                switchesActive,
            ) != ball.position
        }
    }

    /**
     * Destination for a single ball under the current gravity (doc #20:
     * "make the drag true").  Used to predict where doomed balls (which
     * are removed during settle) would have landed — typically a hole.
     * The returned position may be a HOLE tile.
     */
    fun ballDestination(
        ball: Ball,
        state: GameState,
    ): Position {
        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()
        val switchesActive =
            balls.any { b ->
                state.board.tileAt(b.position)?.type == TileType.SWITCH
            }
        return calculateNextPosition(
            ball,
            gravity,
            state.board,
            state.objects,
            state.rotation,
            state.physicsMode == PhysicsMode.BOUNCE,
            switchesActive,
        )
    }

    /**
     * Full travel path for a ball under the current gravity (task 6.2:
     * "continuous gravity during drag").  Returns the ordered list of
     * positions the ball passes through, including the start position,
     * any bounce/ice waypoints, and the final resting position.
     * Used by the drag preview to interpolate balls along their actual
     * path instead of a straight line.
     */
    fun ballPath(
        ball: Ball,
        state: GameState,
    ): List<Position> {
        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()
        val switchesActive =
            balls.any { b ->
                state.board.tileAt(b.position)?.type == TileType.SWITCH
            }
        val path =
            calculateBouncePath(
                ball,
                gravity,
                state.board,
                state.objects,
                state.rotation,
                state.physicsMode == PhysicsMode.BOUNCE,
                switchesActive,
            )
        return buildList {
            add(ball.position)
            addAll(path.waypoints)
            if (path.waypoints.isEmpty() || path.finalPosition != path.waypoints.last()) {
                add(path.finalPosition)
            }
        }
    }

    private fun step(state: GameState): StepResult {
        if (state.status == GameStatus.FAILED) {
            return StepResult(state = state, changed = false)
        }

        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()
        val bounce = state.physicsMode == PhysicsMode.BOUNCE

        // SWITCH (doc #3): while any ball sits on a switch tile, all doors
        // are open regardless of rotation.  Evaluated at step start so the
        // effect is stable within a single step.
        val switchesActive =
            balls.any { ball ->
                state.board.tileAt(ball.position)?.type == TileType.SWITCH
            }

        // Task 6.7: MAGNET — pull each ball one cell toward the nearest
        // magnet before gravity acts.  Only one cell per step so the pull
        // is gentle and doesn't override gravity entirely.
        // Collision-aware: tracks claimed positions so multiple balls
        // pulled simultaneously never overlap on the same cell.
        val magnetPositions = findAllTiles(state.board, TileType.MAGNET)
        val magnetAdjustedBalls =
            if (magnetPositions.isNotEmpty()) {
                val claimedPositions = mutableMapOf<String, Position>()
                // Initialize with all balls' current positions (minus the one being moved).
                balls.forEach { claimedPositions[it.id] = it.position }
                val result = mutableMapOf<String, Position>()
                for (ball in balls) {
                    val nearest = magnetPositions.minBy { it.distanceTo(ball.position) }
                    val pulled = pullToward(ball.position, nearest)
                    // Check passability against the board AND against other
                    // balls' already-pulled positions (not just originals).
                    val blockedByBall = claimedPositions.entries.any {
                        it.key != ball.id && it.value == pulled
                    }
                    if (pulled != ball.position &&
                        !blockedByBall &&
                        isPassable(pulled, state.board, state.objects, ball.id, state.rotation, switchesActive) == PassableResult.OPEN
                    ) {
                        result[ball.id] = pulled
                        claimedPositions[ball.id] = pulled
                    } else {
                        result[ball.id] = ball.position
                    }
                }
                result
            } else {
                balls.associate { it.id to it.position }
            }

        // WIND — push each ball one cell in the wind's direction before
        // gravity acts (design guide: "Pushes a ball one cell in the wind's
        // direction. Applied before gravity (like magnets).").  A ball
        // sitting on a wind tile is nudged one cell in that tile's direction.
        // Applied after magnet pull so both pre-gravity effects can stack.
        // Collision-aware: uses magnet-adjusted positions and tracks claims.
        val windClaimed = magnetAdjustedBalls.toMutableMap()
        val windAdjustedBalls =
            magnetAdjustedBalls.mapValues { (ballId, pos) ->
                val tile = state.board.tileAt(pos)
                val windDir = tile?.type?.windDirection()
                if (windDir != null) {
                    val pushed = windDir.step(pos)
                    val blockedByBall = windClaimed.entries.any {
                        it.key != ballId && it.value == pushed
                    }
                    if (!blockedByBall &&
                        isPassable(pushed, state.board, state.objects, ballId, state.rotation, switchesActive) == PassableResult.OPEN
                    ) {
                        windClaimed[ballId] = pushed
                        pushed
                    } else {
                        pos
                    }
                } else {
                    pos
                }
            }

        val desiredMovements = mutableMapOf<String, Position>()
        val newBouncePaths = mutableMapOf<String, List<Position>>()
        // Build an adjusted objects list that reflects magnet+wind pre-gravity
        // positions, so gravity slides see the correct ball positions.
        val adjustedObjects = state.objects.map { obj ->
            if (obj is Ball) {
                obj.copy(position = windAdjustedBalls[obj.id] ?: obj.position)
            } else {
                obj
            }
        }
        for (ball in balls) {
            // Use the magnet+wind-adjusted position as the starting point for gravity.
            val adjustedBall = ball.copy(position = windAdjustedBalls[ball.id] ?: ball.position)
            val path =
                calculateBouncePath(
                    adjustedBall,
                    gravity,
                    state.board,
                    adjustedObjects,
                    state.rotation,
                    bounce,
                    switchesActive,
                )
            if (path.finalPosition != ball.position) {
                desiredMovements[ball.id] = path.finalPosition
                if (path.waypoints.isNotEmpty()) {
                    newBouncePaths[ball.id] = path.waypoints
                }
            }
        }

        if (desiredMovements.isEmpty()) {
            return StepResult(state = state, changed = false)
        }

        // Movement is uniform-gravity: every ball slides along the same axis,
        // and each path already stops at any ball's current cell. Desired cells
        // are therefore unique and never belong to a stationary ball, so all
        // desired movements can be applied simultaneously.
        // Safety: if two balls somehow target the same cell (e.g. via portal
        // teleport), keep only the first and cancel the other's movement.
        val seenDestinations = mutableSetOf<Position>()
        val safeMovements = desiredMovements.filter { (_, dest) ->
            if (dest in seenDestinations) false else { seenDestinations.add(dest); true }
        }
        if (safeMovements.isEmpty()) {
            return StepResult(state = state, changed = false)
        }

        var fellIntoHole = false
        val newCollected = state.collectedCoins.toMutableSet()
        val newObjects =
            state.objects.mapNotNull { obj ->
                if (obj is Ball && obj.id in safeMovements) {
                    var newPos = safeMovements.getValue(obj.id)
                    // Task 6.7: PORTAL — if the ball lands on a portal tile,
                    // teleport it to the matching portal exit (the other
                    // portal tile on the board).
                    val tileAtNew = state.board.tileAt(newPos)?.type
                    if (tileAtNew == TileType.PORTAL) {
                        val portals = findAllTiles(state.board, TileType.PORTAL)
                        val exit = portals.firstOrNull { it != newPos }
                        if (exit != null) {
                            newPos = exit
                        }
                    }
                    if (state.board.tileAt(newPos)?.type == TileType.HOLE) {
                        fellIntoHole = true
                        null
                    } else {
                        // Collect any coin tiles the ball passes through or lands on.
                        if (state.board.tileAt(newPos)?.type == TileType.COIN &&
                            newPos !in state.collectedCoins
                        ) {
                            newCollected.add(newPos)
                        }
                        obj.copy(position = newPos)
                    }
                } else {
                    obj
                }
            }

        return StepResult(
            state =
                state.copy(
                    objects = newObjects,
                    status = if (fellIntoHole) GameStatus.FAILED else state.status,
                    collectedCoins = newCollected,
                    bouncePaths = newBouncePaths,
                ),
            changed = true,
        )
    }

    /** True if [next] is passable for a ball moving in [direction]. */
    private fun isPassable(
        next: Position,
        board: Board,
        objects: List<GameObject>,
        ballId: String,
        rotation: BoardRotation,
        switchesActive: Boolean,
    ): PassableResult {
        if (!board.isInBounds(next)) return PassableResult.BLOCKED
        val tile = board.tileAt(next) ?: return PassableResult.BLOCKED
        return when (tile.type) {
            TileType.WALL -> PassableResult.BLOCKED
            // Doors: blocked unless a switch is pressed (doc #3 / design guide).
            TileType.DOOR ->
                if (switchesActive) {
                    PassableResult.OPEN
                } else {
                    PassableResult.BLOCKED
                }
            TileType.HOLE -> PassableResult.HOLE
            // Coins are passable — balls collect them by passing through (doc #6).
            TileType.COIN -> PassableResult.OPEN
            // Task 6.7: portals, magnets, and wind are passable terrain.
            TileType.PORTAL -> PassableResult.OPEN
            TileType.MAGNET -> PassableResult.OPEN
            TileType.WIND_UP, TileType.WIND_DOWN,
            TileType.WIND_LEFT, TileType.WIND_RIGHT -> PassableResult.OPEN
            else -> {
                val blockedByObject = objects.any { it.position == next && it.id != ballId }
                if (blockedByObject) PassableResult.BLOCKED else PassableResult.OPEN
            }
        }
    }

    private enum class PassableResult { OPEN, BLOCKED, HOLE }

    private fun slideDirection(
        pos: Position,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        ballId: String,
        rotation: BoardRotation,
        switchesActive: Boolean,
    ): Position {
        var current = pos
        while (true) {
            val next = direction.step(current)
            when (isPassable(next, board, objects, ballId, rotation, switchesActive)) {
                PassableResult.OPEN -> current = next
                PassableResult.HOLE -> return next
                PassableResult.BLOCKED -> return current
            }
        }
    }

    /**
     * Computes the full bounce trajectory for a ball (doc #2: "Momentum +
     * bounce").  Returns a [BallPath] with intermediate waypoints and the
     * final resting position.
     *
     * Multi-bounce algorithm:
     *  1. Slide in the gravity direction until blocked (distance d).
     *  2. Bounce back with restitution ~0.5 → ceil(d * 0.5) cells reverse.
     *  3. Bounce forward with ceil(d * 0.25) cells.
     *  4. Continue until the bounce distance < 1 cell or [MAX_BOUNCES].
     *
     * Each waypoint is recorded so the renderer can animate the ball
     * through every rebound.  Holes along any bounce segment are lethal.
     */
    private fun calculateBouncePath(
        ball: Ball,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        rotation: BoardRotation,
        bounce: Boolean,
        switchesActive: Boolean,
    ): BallPath {
        // Phase 1 — slide in the gravity direction until blocked.
        var pos =
            slideDirection(
                ball.position,
                direction,
                board,
                objects,
                ball.id,
                rotation,
                switchesActive,
            )
        val initialDistance =
            when (direction) {
                Direction.DOWN, Direction.UP -> kotlin.math.abs(pos.row - ball.position.row)
                Direction.LEFT, Direction.RIGHT -> kotlin.math.abs(pos.column - ball.position.column)
            }

        // Hole encountered during phase 1 — ball is gone.
        if (board.tileAt(pos)?.type == TileType.HOLE) {
            return BallPath(ball.id, listOf(pos), pos)
        }

        // Phase 2 — ICE slide (doc #3): a ball that ends its slide on an
        // ice tile cannot stop there.  It turns 90° clockwise and continues
        // sliding in the perpendicular direction.  Only one turn is allowed
        // per step (prevents infinite loops).
        if (board.tileAt(pos)?.type == TileType.ICE) {
            val iceDir = direction.rotateClockwise()
            val icePos =
                slideDirection(
                    pos,
                    iceDir,
                    board,
                    objects,
                    ball.id,
                    rotation,
                    switchesActive,
                )
            if (board.tileAt(icePos)?.type == TileType.HOLE) {
                return BallPath(ball.id, listOf(icePos), icePos)
            }
            pos = icePos
        }

        // Slide mode: ball stops where it is.
        if (!bounce || initialDistance == 0) {
            return BallPath(ball.id, emptyList(), pos)
        }

        // Phase 3 — multi-bounce with decaying restitution (doc #2).
        // The ball rebounds off the wall it just hit, travelling back with
        // ~half the distance, then forward with ~half of that, etc., until
        // the bounce distance drops below 1 cell.  Holes along any bounce
        // segment are lethal — the ball can fall in on any rebound.
        //
        // The first waypoint is the wall-impact position (end of Phase 1)
        // so the renderer can animate: start → wall → bounce → bounce → settle.
        val waypoints = mutableListOf<Position>(pos)
        var currentPos = pos
        var currentDir = direction.reverse()
        var currentDistance = initialDistance
        var bounces = 0

        while (currentDistance >= 1 && bounces < MAX_BOUNCES) {
            val bounceDistance = (currentDistance + 1) / 2 // ceil(d/2), restitution ~0.5
            var bouncePos = currentPos
            var hitHole = false
            for (i in 0 until bounceDistance) {
                val next = currentDir.step(bouncePos)
                when (isPassable(next, board, objects, ball.id, rotation, switchesActive)) {
                    PassableResult.OPEN -> bouncePos = next
                    PassableResult.HOLE -> {
                        bouncePos = next
                        hitHole = true
                        break
                    }
                    PassableResult.BLOCKED -> break
                }
            }
            waypoints.add(bouncePos)
            if (hitHole) {
                // Ball fell into a hole during bounce — trajectory ends here.
                return BallPath(ball.id, waypoints, bouncePos)
            }
            val actualBounceDistance =
                when (currentDir) {
                    Direction.DOWN, Direction.UP -> kotlin.math.abs(bouncePos.row - currentPos.row)
                    Direction.LEFT, Direction.RIGHT -> kotlin.math.abs(bouncePos.column - currentPos.column)
                }
            currentPos = bouncePos
            currentDir = currentDir.reverse()
            currentDistance = actualBounceDistance
            bounces++
        }

        return BallPath(ball.id, waypoints, currentPos)
    }

    /**
     * Legacy single-position calculation (used by isStuck / ballDestination
     * where waypoints aren't needed).  Delegates to [calculateBouncePath]
     * and returns only the final position.
     */
    private fun calculateNextPosition(
        ball: Ball,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        rotation: BoardRotation,
        bounce: Boolean = false,
        switchesActive: Boolean = false,
    ): Position {
        return calculateBouncePath(
            ball,
            direction,
            board,
            objects,
            rotation,
            bounce,
            switchesActive,
        ).finalPosition
    }

    /** Task 6.7: Find all tiles of a given type on the board. */
    private fun findAllTiles(
        board: Board,
        type: TileType,
    ): List<Position> {
        val result = mutableListOf<Position>()
        for (row in 0 until board.rows) {
            for (col in 0 until board.columns) {
                val tile = board.tileAt(Position(row, col))
                if (tile?.type == type) {
                    result.add(Position(row, col))
                }
            }
        }
        return result
    }

    /** Task 6.7: Pull a position one cell toward a target position. */
    private fun pullToward(
        from: Position,
        to: Position,
    ): Position {
        val dRow = (to.row - from.row).coerceIn(-1, 1)
        val dCol = (to.column - from.column).coerceIn(-1, 1)
        // Prefer the axis with the larger distance.
        return if (kotlin.math.abs(to.row - from.row) >= kotlin.math.abs(to.column - from.column)) {
            Position(from.row + dRow, from.column)
        } else {
            Position(from.row, from.column + dCol)
        }
    }

    companion object {
        private const val MAX_SETTLE_STEPS = 512
        private const val MAX_BOUNCES = 8
    }
}

private data class StepResult(
    val state: GameState,
    val changed: Boolean,
)
