package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallPath
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.Direction
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.domain.model.mirroredHorizontally

class PhysicsEngine {
    fun settle(state: GameState): GameState {
        var current = state
        var steps = 0
        // Track hits per ball: one ball sliding into a wall must not suppress
        // a *different* stationary ball's FRAGILE contact in the same settle.
        val recordedHits = mutableSetOf<String>()
        val seen = hashSetOf(stateKey(current))

        while (current.status != GameStatus.FAILED && steps < MAX_SETTLE_STEPS) {
            val hitsBefore = current.wallHits
            val result = step(current)
            current = result.state
            for ((id, count) in current.wallHits) {
                if (hitsBefore[id] != count) recordedHits += id
            }
            if (!result.changed) {
                // A ball pinned against a wall still absorbed the rotation's
                // impact. Each ball is counted once per settle: skip only the
                // ones that already recorded their own hit while moving.
                current = applyStationaryWallHits(current, recordedHits)
                break
            }
            // Cycle guard: step() is deterministic on (rotation, status,
            // object positions), so a repeat means an endless loop (portal
            // ping-pong, wind/ice oscillation). Stop at the repeated state.
            if (!seen.add(stateKey(current))) break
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
     * FRAGILE (audit P1-1): a rotation with no movement can still slam a
     * ball that is already pinned against a wall. `step()` records hits only
     * for moving balls, so settle applies this once when it detects the
     * no-movement case. Counting here (rather than on every later step)
     * avoids treating sustained contact as repeated impacts.
     */
    private fun applyStationaryWallHits(
        state: GameState,
        alreadyRecorded: Set<String> = emptySet(),
    ): GameState {
        if (!state.fragileMode) return state
        val allBalls = state.objects.filterIsInstance<Ball>()
        // Switch state is a property of the whole board, including balls
        // that already recorded a hit this settle.
        val switchesActive =
            allBalls.any { state.board.tileAt(it.position)?.type == TileType.SWITCH }
        val balls = allBalls.filterNot { it.id in alreadyRecorded }
        val gravity = state.rotation.toGravity()
        val bounce = state.physicsMode == PhysicsMode.BOUNCE
        var shattered = false
        val hits = state.wallHits.toMutableMap()
        for (ball in balls) {
            val path =
                calculateBouncePath(
                    ball,
                    gravity,
                    state.board,
                    state.objects,
                    bounce,
                    switchesActive,
                )
            if (!path.hitWall) continue
            val count = (hits[ball.id] ?: 0) + 1
            hits[ball.id] = count
            if (count >= 2) shattered = true
        }
        return state.copy(
            status = if (shattered) GameStatus.FAILED else state.status,
            wallHits = hits,
        )
    }

    /**
     * Returns true if no ball can move under the current gravity, meaning
     * the player must rotate to make progress (doc #14: stuck detection).
     * This is NOT a failure — it's a signal for the UI to hint "rotate."
     */
    fun isStuck(state: GameState): Boolean {
        if (state.status == GameStatus.FAILED || state.status == GameStatus.WON) return false
        // One real step — identical semantics to settle(), so magnet pulls,
        // wind pushes, ice turns and portal teleports all count as movement.
        if (step(state).changed) return false
        // MIRROR: a rotation still reflects the balls even when gravity
        // can't move them — the board is only truly stuck when the world
        // is horizontally symmetric under reflection too.
        if (state.mirrorMode && state.mirroredHorizontally().objects != state.objects) {
            return false
        }
        return true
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
                state.physicsMode == PhysicsMode.BOUNCE,
                switchesActive,
            )
        // Full cell-by-cell trajectory (slide legs, ice turns, portal exit,
        // bounce segments) — strictly better fidelity than waypoints+final.
        return path.cells.ifEmpty { listOf(ball.position) }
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
                    val blockedByBall =
                        claimedPositions.entries.any {
                            it.key != ball.id && it.value == pulled
                        }
                    if (pulled != ball.position &&
                        !blockedByBall &&
                        isPassable(pulled, state.board, state.objects, ball.id, switchesActive) == PassableResult.OPEN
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
                    val blockedByBall =
                        windClaimed.entries.any {
                            it.key != ballId && it.value == pushed
                        }
                    if (!blockedByBall &&
                        isPassable(pushed, state.board, state.objects, ballId, switchesActive) == PassableResult.OPEN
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
        val newPathCells = mutableMapOf<String, List<Position>>()
        val newHitWalls = mutableMapOf<String, Boolean>()
        // Build an adjusted objects list that reflects magnet+wind pre-gravity
        // positions, so gravity slides see the correct ball positions.
        val adjustedObjects =
            state.objects.map { obj ->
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
                    bounce,
                    switchesActive,
                )
            if (path.finalPosition != ball.position) {
                desiredMovements[ball.id] = path.finalPosition
                newPathCells[ball.id] = path.cells
                newHitWalls[ball.id] = path.hitWall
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
        val safeMovements =
            desiredMovements.filter { (_, dest) ->
                if (dest in seenDestinations) {
                    false
                } else {
                    seenDestinations.add(dest)
                    true
                }
            }
        if (safeMovements.isEmpty()) {
            return StepResult(state = state, changed = false)
        }

        var fellIntoHole = false
        val newCollected = state.collectedCoins.toMutableSet()
        val newDoomed = state.doomedPositions.toMutableMap()
        // Trajectories accumulate across settle steps so the renderer can
        // animate the complete path (ice turns, portal hops, wind nudges),
        // not just the final step's leg.
        val newTrajectories = state.trajectoryPaths.toMutableMap()
        for ((id, cells) in newPathCells) {
            if (cells.isEmpty()) continue
            val prev = newTrajectories[id].orEmpty()
            // Drop a duplicated joint cell when a step starts where the
            // previous one ended.
            val joint = if (prev.isNotEmpty() && prev.last() == cells.first()) cells.drop(1) else cells
            newTrajectories[id] = prev + joint
        }
        val newObjects =
            state.objects.mapNotNull { obj ->
                if (obj is Ball && obj.id in safeMovements) {
                    // Portal teleport already resolved inside the path —
                    // newPos is the true resting cell (post-teleport).
                    val newPos = safeMovements.getValue(obj.id)
                    if (state.board.tileAt(newPos)?.type == TileType.HOLE) {
                        fellIntoHole = true
                        // Remember the actual hole cell so the renderer can
                        // shrink the ball there — not at its old resting cell.
                        newDoomed[obj.id] = newPos
                        null
                    } else {
                        // Collect every coin tile the ball passes through
                        // or lands on (doc #6) — the full traversed path,
                        // not just the destination cell.
                        newPathCells[obj.id]?.forEach { cell ->
                            if (state.board.tileAt(cell)?.type == TileType.COIN &&
                                cell !in state.collectedCoins
                            ) {
                                newCollected.add(cell)
                            }
                        }
                        obj.copy(position = newPos)
                    }
                } else {
                    obj
                }
            }

        // FRAGILE challenge: a ball that hits a wall twice shatters the run.
        // Hits accumulate across steps and turns (undo restores the counts).
        var shattered = false
        val newWallHits =
            if (state.fragileMode) {
                state.wallHits.toMutableMap().apply {
                    for ((id, hit) in newHitWalls) {
                        if (!hit) continue
                        val count = (get(id) ?: 0) + 1
                        put(id, count)
                        if (count >= 2) shattered = true
                    }
                }
            } else {
                state.wallHits
            }

        return StepResult(
            state =
                state.copy(
                    objects = newObjects,
                    status = if (fellIntoHole || shattered) GameStatus.FAILED else state.status,
                    collectedCoins = newCollected,
                    wallHits = newWallHits,
                    doomedPositions = newDoomed,
                    trajectoryPaths = newTrajectories,
                    bouncePaths = newBouncePaths,
                ),
            changed = true,
        )
    }

    /** True if [next] can be entered by the ball with id [ballId]. */
    private fun isPassable(
        next: Position,
        board: Board,
        objects: List<GameObject>,
        ballId: String,
        switchesActive: Boolean,
    ): PassableResult {
        if (!board.isInBounds(next)) return PassableResult.BLOCKED
        val tile = board.tileAt(next) ?: return PassableResult.BLOCKED
        val blockedByObject = objects.any { it.position == next && it.id != ballId }
        return when (tile.type) {
            TileType.WALL -> PassableResult.BLOCKED
            // Doors: blocked unless a switch is pressed (doc #3 / design guide).
            TileType.DOOR ->
                if (switchesActive && !blockedByObject) {
                    PassableResult.OPEN
                } else {
                    PassableResult.BLOCKED
                }
            TileType.HOLE -> PassableResult.HOLE
            // Everything else is passable terrain (empty, targets, switches,
            // ice, coins, portals, magnets, wind — doc #6, task 6.7) — but a
            // ball already resting on the cell still blocks it.
            else -> if (blockedByObject) PassableResult.BLOCKED else PassableResult.OPEN
        }
    }

    private enum class PassableResult { OPEN, BLOCKED, HOLE }

    /** What ended a slide leg — used by the FRAGILE challenge (wall hits). */
    private enum class Blocker { WALL, BALL, DOOR, BOUNDARY }

    private data class SlideOutcome(
        val pos: Position,
        val blocker: Blocker?,
    )

    /**
     * What physically blocks [pos] when [isPassable] says BLOCKED —
     * a resting ball is a soft stop; walls, closed doors and the board
     * boundary are hard hits (FRAGILE challenge).
     */
    private fun blockerAt(
        pos: Position,
        board: Board,
        objects: List<GameObject>,
        ballId: String,
    ): Blocker =
        if (objects.any { it.id != ballId && it.position == pos }) {
            Blocker.BALL
        } else {
            when (board.tileAt(pos)?.type) {
                null -> Blocker.BOUNDARY
                TileType.DOOR -> Blocker.DOOR
                else -> Blocker.WALL
            }
        }

    private fun slideDirection(
        pos: Position,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        ballId: String,
        switchesActive: Boolean,
        cells: MutableList<Position>? = null,
    ): SlideOutcome {
        var current = pos
        while (true) {
            val next = direction.step(current)
            when (isPassable(next, board, objects, ballId, switchesActive)) {
                PassableResult.OPEN -> {
                    current = next
                    cells?.add(next)
                }
                PassableResult.HOLE -> {
                    cells?.add(next)
                    return SlideOutcome(next, null)
                }
                PassableResult.BLOCKED -> {
                    return SlideOutcome(current, blockerAt(next, board, objects, ballId))
                }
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
        bounce: Boolean,
        switchesActive: Boolean,
    ): BallPath {
        // Every cell the ball occupies this step, in order (start first) —
        // used for pass-through coin collection and renderer trajectories.
        val cells = mutableListOf(ball.position)

        // Phase 1 — slide in the gravity direction until blocked.
        val phase1 =
            slideDirection(
                ball.position,
                direction,
                board,
                objects,
                ball.id,
                switchesActive,
                cells,
            )
        var pos = phase1.pos
        // FRAGILE challenge: a leg that ends on a wall/door/boundary is a
        // hit — being stopped by another ball is not.
        var hitWall = phase1.blocker != null && phase1.blocker != Blocker.BALL

        fun axisDistance(
            a: Position,
            b: Position,
            dir: Direction,
        ): Int =
            when (dir) {
                Direction.DOWN, Direction.UP -> kotlin.math.abs(b.row - a.row)
                Direction.LEFT, Direction.RIGHT -> kotlin.math.abs(b.column - a.column)
            }
        // The direction + distance of the leg that actually hits the wall —
        // that's what the rebound runs on (ice turns change both).
        var legDir = direction
        var legDistance = axisDistance(ball.position, pos, direction)

        // Hole encountered during phase 1 — ball is gone.
        if (board.tileAt(pos)?.type == TileType.HOLE) {
            return BallPath(ball.id, listOf(pos), pos, cells)
        }

        // Phase 2 — ICE slide (doc #3): a ball that ends its slide on an
        // ice tile cannot stop there.  It turns 90° clockwise and continues
        // sliding in the perpendicular direction.  Only one turn is allowed
        // per step (prevents infinite loops).
        if (board.tileAt(pos)?.type == TileType.ICE) {
            val iceDir = direction.rotateClockwise()
            val iceStart = pos
            val ice =
                slideDirection(
                    pos,
                    iceDir,
                    board,
                    objects,
                    ball.id,
                    switchesActive,
                    cells,
                )
            val icePos = ice.pos
            if (board.tileAt(icePos)?.type == TileType.HOLE) {
                return BallPath(ball.id, listOf(icePos), icePos, cells)
            }
            // If the ice leg actually moved, ITS wall impact is what the
            // ball rebounds from — same axis and distance as that leg.
            // The phase-1 wall hit still counts: slamming a wall then
            // turning on ice is two consequences, not one.
            if (icePos != iceStart) {
                legDir = iceDir
                legDistance = axisDistance(iceStart, icePos, iceDir)
                hitWall = hitWall || (ice.blocker != null && ice.blocker != Blocker.BALL)
            }
            pos = icePos
        }

        // PORTAL (task 6.7): landing on a portal teleports the ball to the
        // paired exit, provided the exit is free.  A ball that merely starts
        // the step parked on a portal does not re-teleport — that keeps
        // two-portal ping-pong converging instead of looping forever.
        fun resolvePortal(landing: Position): Position {
            if (landing == ball.position) return landing
            if (board.tileAt(landing)?.type != TileType.PORTAL) return landing
            val exit =
                findAllTiles(board, TileType.PORTAL).firstOrNull { it != landing }
                    ?: return landing
            return if (isPassable(exit, board, objects, ball.id, switchesActive) ==
                PassableResult.OPEN
            ) {
                exit
            } else {
                landing
            }
        }

        // Slide mode: ball stops where it is.
        if (!bounce || legDistance == 0) {
            val resolved = resolvePortal(pos)
            if (resolved != pos) cells.add(resolved)
            return BallPath(ball.id, if (resolved != pos) listOf(pos) else emptyList(), resolved, cells, hitWall)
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
        var currentDir = legDir.reverse()
        var currentDistance = legDistance
        var bounces = 0

        while (bounces < MAX_BOUNCES) {
            val bounceDistance = currentDistance / 2 // floor(d/2), restitution ~0.5
            if (bounceDistance < 1) break // restitution exhausted — stop dead
            var bouncePos = currentPos
            var hitHole = false
            for (i in 0 until bounceDistance) {
                val next = currentDir.step(bouncePos)
                when (isPassable(next, board, objects, ball.id, switchesActive)) {
                    PassableResult.OPEN -> {
                        bouncePos = next
                        cells.add(next)
                    }
                    PassableResult.HOLE -> {
                        bouncePos = next
                        cells.add(next)
                        hitHole = true
                        break
                    }
                    PassableResult.BLOCKED -> {
                        // A rebound stopped by a hard blocker is a wall hit.
                        if (blockerAt(next, board, objects, ball.id) != Blocker.BALL) hitWall = true
                        break
                    }
                }
            }
            waypoints.add(bouncePos)
            if (hitHole) {
                // Ball fell into a hole during bounce — trajectory ends here.
                return BallPath(ball.id, waypoints, bouncePos, cells)
            }
            val actualBounceDistance = axisDistance(currentPos, bouncePos, currentDir)
            currentPos = bouncePos
            currentDir = currentDir.reverse()
            currentDistance = actualBounceDistance
            bounces++
        }

        val finalPos = resolvePortal(currentPos)
        if (finalPos != currentPos) cells.add(finalPos)
        return BallPath(ball.id, waypoints, finalPos, cells, hitWall)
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
        bounce: Boolean = false,
        switchesActive: Boolean = false,
    ): Position {
        return calculateBouncePath(
            ball,
            direction,
            board,
            objects,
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

    /**
     * Identity of everything that can change future motion: rotation,
     * status, and each object's position.  `collectedCoins`/`bouncePaths`
     * are intentionally excluded — they don't affect where balls move, and
     * excluding them lets the cycle guard still fire while a loop keeps
     * re-collecting nothing new.
     */
    private fun stateKey(state: GameState): String =
        buildString {
            append(state.rotation)
            append('|')
            append(state.status)
            state.objects.sortedBy { it.id }.forEach { obj ->
                append('|')
                append(obj.id)
                append('@')
                append(obj.position.row)
                append(',')
                append(obj.position.column)
            }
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
