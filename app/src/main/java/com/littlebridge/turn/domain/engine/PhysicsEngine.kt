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
        return current
    }

    /**
     * FRAGILE (audit P1-1): a rotation with no movement can still slam a
     * ball that is already pinned against a wall. `step()` records hits only
     * for balls that actually traversed cells, so settle applies this once
     * when it detects the no-movement case. Counting here (rather than on
     * every later step) avoids treating sustained contact as repeated impacts.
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
            val impacts = path.impactCount
            if (impacts == 0) continue
            val count = (hits[ball.id] ?: 0) + impacts
            hits[ball.id] = count
            if (count >= 2) shattered = true
        }
        return state.copy(
            status = if (shattered) GameStatus.FAILED else state.status,
            wallHits = hits,
        )
    }

    /**
     * True if no ball can move under the current gravity (doc #14: stuck
     * detection). This is NOT a failure — it's a UI hint to rotate.
     * MIRROR uses the same gravity → reflect → re-settle pipeline as rotate;
     * a flip that gravity immediately undoes is not a move.
     */
    fun isStuck(state: GameState): Boolean {
        if (state.status == GameStatus.FAILED || state.status == GameStatus.WON) return false
        val afterGravity = step(state)
        if (afterGravity.changed || afterGravity.state.status == GameStatus.FAILED) return false
        var current = afterGravity.state
        if (state.mirrorMode) {
            current = settle(current.mirroredHorizontally())
            if (current.status == GameStatus.FAILED) return false
        }
        return current.objects == state.objects
    }

    /**
     * Destination for a single ball under the current gravity (doc #20:
     * "make the drag true"). Used to predict where doomed balls — removed
     * during settle — would have landed, typically a hole.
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
     * Full cell-by-cell travel path (task 6.2: "continuous gravity during
     * drag"). Includes start, ice turns, portal exit and bounce segments.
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
        // are open regardless of rotation. Evaluated at step start so the
        // effect is stable within a single step.
        val switchesActive =
            balls.any { ball ->
                state.board.tileAt(ball.position)?.type == TileType.SWITCH
            }

        // One shared occupancy model drives magnet pull, wind push, slide
        // passability and portal exits. Each ball sees cells vacated by
        // earlier pre-gravity effects, not their stale original cells.
        val occupancy = adjustedOccupancy(state, balls, switchesActive)
        val adjustedObjects = effectiveObjects(state.objects, occupancy)

        // Gravity landings with teleport disabled are only the first pass.
        // Resolve each landing's portal exit once, claiming cells in objects
        // order, so a net-zero return's exit cell is not seen as free by a
        // second ball and cannot be claimed twice.
        val landingContext =
            pathContext(state, adjustedObjects, adjustedObjects, bounce, switchesActive, false)
        val landings =
            balls.associate { ball ->
                ball.id to
                    calculatePath(
                        ball.copy(position = occupancy.getValue(ball.id)),
                        gravity,
                        landingContext,
                    ).finalPosition
            }
        // cell → whether its claimant is a stationary (net-zero) ball.
        val claimedExits = mutableMapOf<Position, Boolean>()
        val resolved = mutableMapOf<String, Position>()
        val cancelled = mutableSetOf<String>()
        for (ball in balls) {
            val adjusted = ball.copy(position = occupancy.getValue(ball.id))
            val landing = landings.getValue(ball.id)
            val exit = portalDestination(adjusted, landing, landingContext)
            when {
                exit == landing -> {
                    resolved[ball.id] = landing
                }

                exit !in claimedExits -> {
                    resolved[ball.id] = exit
                    claimedExits[exit] = exit == adjusted.position
                }

                claimedExits.getValue(exit) -> {
                    // The exit is held by a ball that never leaves it, so
                    // only the teleport is refused; the slide still lands
                    // on this ball's own portal entrance.
                    resolved[ball.id] = landing
                    claimedExits[landing] = false
                }

                else -> {
                    // Two moving balls race for one exit: the first claim
                    // wins and the loser's whole movement is cancelled.
                    resolved[ball.id] = adjusted.position
                    cancelled += ball.id
                }
            }
        }
        val postStepObjects = effectiveObjects(state.objects, resolved)
        val pathContext = pathContext(state, adjustedObjects, postStepObjects, bounce, switchesActive, true)
        val paths =
            balls.associate { ball ->
                ball.id to
                    calculatePath(
                        ball.copy(position = occupancy.getValue(ball.id)),
                        gravity,
                        pathContext,
                    )
            }

        // A net-zero pre-move (magnet/wind nudges a ball, gravity returns it)
        // still crosses cells and can hit a wall: record those effects even
        // though the resting cell is unchanged.
        val candidates =
            balls.mapNotNull { ball ->
                if (ball.id in cancelled) return@mapNotNull null
                val path = paths.getValue(ball.id)
                val destination = path.finalPosition
                if (destination == ball.position && occupancy.getValue(ball.id) == ball.position) {
                    null
                } else {
                    Movement(ball, path, destination)
                }
            }
        // Uniform gravity makes destination collisions rare (portals are the
        // main source). Keep the first claimant only; a cancelled ball must
        // not collect coins or leave a rendered trail.
        val seenDestinations = mutableSetOf<Position>()
        val claimed = candidates.filter { seenDestinations.add(it.destination) }
        // Final invariant: no two balls may share a cell, including when one
        // of them never moved (a net-zero portal return, for instance).
        val safeMovements = ensureDistinctFinalCells(balls, claimed)
        if (safeMovements.isEmpty()) return StepResult(state = state, changed = false)

        var fellIntoHole = false
        val newCollected = state.collectedCoins.toMutableSet()
        val newDoomed = state.doomedPositions.toMutableMap()
        // Trajectories accumulate across settle steps so the renderer can
        // animate the complete path (ice turns, portal hops, wind nudges),
        // not just the final step's leg.
        val newTrajectories = state.trajectoryPaths.toMutableMap()
        for (movement in safeMovements) {
            recordCoinsAndTrail(state, movement, newCollected, newTrajectories)
            if (state.board.tileAt(movement.destination)?.type == TileType.HOLE) {
                fellIntoHole = true
                newDoomed[movement.ball.id] = movement.destination
            }
        }
        val safeById = safeMovements.associateBy { it.ball.id }
        val newObjects =
            state.objects.mapNotNull { obj ->
                val movement = if (obj is Ball) safeById[obj.id] else null
                when {
                    movement != null && obj.id in newDoomed -> null
                    movement != null -> (obj as Ball).copy(position = movement.destination)
                    else -> obj
                }
            }
        val newBouncePaths =
            safeMovements
                .mapNotNull { movement ->
                    val waypoints = movement.path.waypoints
                    if (waypoints.isEmpty()) null else movement.ball.id to waypoints
                }.toMap()

        // FRAGILE: each hard impact counts, and one rotation can deliver
        // several (wall then ice leg, or multiple rebound impacts).
        var shattered = false
        val newWallHits =
            if (state.fragileMode) {
                state.wallHits.toMutableMap().apply {
                    for (movement in safeMovements) {
                        val impacts = movement.path.impactCount
                        if (impacts > 0) {
                            val count = (get(movement.ball.id) ?: 0) + impacts
                            put(movement.ball.id, count)
                            if (count >= 2) shattered = true
                        }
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
            changed = safeMovements.any { it.destination != it.ball.position },
        )
    }

    /** Coin collection precedes the hole-death branch in [step]. */
    private fun recordCoinsAndTrail(
        state: GameState,
        movement: Movement,
        collected: MutableSet<Position>,
        trajectories: MutableMap<String, List<Position>>,
    ) {
        val cells = movement.path.cells
        cells.forEach { cell ->
            if (state.board.tileAt(cell)?.type == TileType.COIN && cell !in state.collectedCoins) {
                collected.add(cell)
            }
        }
        if (cells.isEmpty()) return
        val prev = trajectories[movement.ball.id].orEmpty()
        // Drop a duplicated joint cell when a step starts where the
        // previous one ended.
        val joint = if (prev.isNotEmpty() && prev.last() == cells.first()) cells.drop(1) else cells
        if (joint.isNotEmpty()) trajectories[movement.ball.id] = prev + joint
    }

    /**
     * MAGNET then WIND pre-gravity effects on a single occupancy map. Wind
     * sees the cells vacated by magnet pulls, and both use [isPassable]
     * against that same adjusted board occupancy.
     */
    private fun adjustedOccupancy(
        state: GameState,
        balls: List<Ball>,
        switchesActive: Boolean,
    ): Map<String, Position> {
        val occupancy = balls.associate { it.id to it.position }.toMutableMap()

        fun occupiedByOther(
            ballId: String,
            cell: Position,
        ) = occupancy.any { (id, pos) -> id != ballId && pos == cell }

        fun canEnter(
            ballId: String,
            cell: Position,
        ) = isPassable(
            cell,
            state.board,
            effectiveObjects(state.objects, occupancy),
            ballId,
            switchesActive,
        ) == PassableResult.OPEN

        val magnets = findAllTiles(state.board, TileType.MAGNET)
        if (magnets.isNotEmpty()) {
            for (ball in balls) {
                val current = occupancy.getValue(ball.id)
                val pulled = pullToward(current, magnets.minBy { it.distanceTo(current) })
                if (pulled != current && !occupiedByOther(ball.id, pulled) && canEnter(ball.id, pulled)) {
                    occupancy[ball.id] = pulled
                }
            }
        }
        for (ball in balls) {
            val current = occupancy.getValue(ball.id)
            val windDir =
                state.board
                    .tileAt(current)
                    ?.type
                    ?.windDirection() ?: continue
            val pushed = windDir.step(current)
            if (!occupiedByOther(ball.id, pushed) && canEnter(ball.id, pushed)) {
                occupancy[ball.id] = pushed
            }
        }
        return occupancy
    }

    /** Board objects with each ball moved to its pre-effect/post-step cell. */
    private fun effectiveObjects(
        objects: List<GameObject>,
        positions: Map<String, Position>,
    ): List<GameObject> =
        objects.map { obj ->
            if (obj is Ball) obj.copy(position = positions[obj.id] ?: obj.position) else obj
        }

    private fun pathContext(
        state: GameState,
        objects: List<GameObject>,
        portalObjects: List<GameObject>,
        bounce: Boolean,
        switchesActive: Boolean,
        resolvePortals: Boolean,
    ): PathContext = PathContext(state.board, objects, portalObjects, bounce, switchesActive, resolvePortals)

    /**
     * Identity of everything that can change future motion: rotation,
     * status, and each object's position. `collectedCoins`/`bouncePaths`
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
}

private const val MAX_SETTLE_STEPS = 512
private const val MAX_BOUNCES = 8

/** One ball's path through gravity, with its post-step destination. */
private data class Movement(
    val ball: Ball,
    val path: BallPath,
    val destination: Position,
)

private data class StepResult(
    val state: GameState,
    val changed: Boolean,
)

private enum class PassableResult { OPEN, BLOCKED, HOLE }

/** What ended a slide leg — used by the FRAGILE challenge (wall hits). */
private enum class Blocker { WALL, BALL, DOOR, BOUNDARY }

private data class SlideOutcome(
    val pos: Position,
    val blocker: Blocker?,
)

private data class PathContext(
    val board: Board,
    val objects: List<GameObject>,
    val portalObjects: List<GameObject>,
    val bounce: Boolean,
    val switchesActive: Boolean,
    val resolvePortals: Boolean,
)

private data class SlideContext(
    val board: Board,
    val objects: List<GameObject>,
    val ballId: String,
    val switchesActive: Boolean,
    val cells: MutableList<Position>,
)

private data class IceOutcome(
    val pos: Position,
    val impacts: Int,
    val legDir: Direction,
    val legDistance: Int,
    val hardStop: Boolean,
)

private data class BounceOutcome(
    val pos: Position,
    val waypoints: List<Position>,
    val hole: Position?,
    val impacts: Int,
)

private data class LegResult(
    val pos: Position,
    val hole: Boolean,
    val impacts: Int,
)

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
        TileType.WALL -> {
            PassableResult.BLOCKED
        }

        // Doors: blocked unless a switch is pressed (doc #3 / design guide).
        TileType.DOOR -> {
            if (switchesActive && !blockedByObject) {
                PassableResult.OPEN
            } else {
                PassableResult.BLOCKED
            }
        }

        TileType.HOLE -> {
            PassableResult.HOLE
        }

        // Everything else is passable terrain (empty, targets, switches,
        // ice, coins, portals, magnets, wind — doc #6, task 6.7) — but a
        // ball already resting on the cell still blocks it.
        else -> {
            if (blockedByObject) PassableResult.BLOCKED else PassableResult.OPEN
        }
    }
}

/**
 * What physically blocks [pos] when [isPassable] says BLOCKED —
 * a resting ball is a soft stop; walls, closed doors and the board
 * boundary are hard hits (FRAGILE challenge).
 */
private fun blockerAt(
    pos: Position,
    context: SlideContext,
): Blocker =
    if (context.objects.any { it.id != context.ballId && it.position == pos }) {
        Blocker.BALL
    } else {
        when (context.board.tileAt(pos)?.type) {
            null -> Blocker.BOUNDARY
            TileType.DOOR -> Blocker.DOOR
            else -> Blocker.WALL
        }
    }

private fun slideDirection(
    pos: Position,
    direction: Direction,
    context: SlideContext,
): SlideOutcome {
    var current = pos
    while (true) {
        val next = direction.step(current)
        when (isPassable(next, context.board, context.objects, context.ballId, context.switchesActive)) {
            PassableResult.OPEN -> {
                current = next
                context.cells.add(next)
            }

            PassableResult.HOLE -> {
                context.cells.add(next)
                return SlideOutcome(next, null)
            }

            PassableResult.BLOCKED -> {
                return SlideOutcome(current, blockerAt(next, context))
            }
        }
    }
}

/**
 * Computes the full bounce trajectory for a ball (doc #2: "Momentum +
 * bounce"). The public entry point uses pre-step occupancy for portal
 * checks; [PhysicsEngine] passes the post-step one from its step loop.
 */
private fun calculateBouncePath(
    ball: Ball,
    direction: Direction,
    board: Board,
    objects: List<GameObject>,
    bounce: Boolean,
    switchesActive: Boolean,
): BallPath =
    calculatePath(
        ball,
        direction,
        PathContext(board, objects, objects, bounce, switchesActive, true),
    )

/**
 * Multi-bounce algorithm:
 *  1. Slide in the gravity direction until blocked (distance d).
 *  2. Rebound with restitution ~0.5 → floor(d * 0.5) cells reverse.
 *  3. Continue until the bounce distance < 1 cell or [MAX_BOUNCES].
 *
 * Phase 3 runs only for a hard terminal blocker: a ball-to-ball stop is
 * soft and must never rebound. Each hard impact on any leg is counted
 * separately for FRAGILE.
 */
private fun calculatePath(
    ball: Ball,
    direction: Direction,
    context: PathContext,
): BallPath {
    // Every cell the ball occupies this step, in order (start first) —
    // used for pass-through coin collection and renderer trajectories.
    val cells = mutableListOf(ball.position)
    val slide = SlideContext(context.board, context.objects, ball.id, context.switchesActive, cells)
    val phase1 = slideDirection(ball.position, direction, slide)
    var pos = phase1.pos
    var impacts = if (phase1.blocker != null && phase1.blocker != Blocker.BALL) 1 else 0
    var legDir = direction
    var legDistance = axisDistance(ball.position, pos, direction)
    if (context.board.tileAt(pos)?.type == TileType.HOLE) {
        return BallPath(ball.id, listOf(pos), pos, cells, impacts)
    }

    // ICE (doc #3): one 90° clockwise continuation per step. Its own wall
    // impact is a second hard consequence, not a replacement.
    val ice = applyIceTurn(pos, direction, slide, impacts, phase1.blocker, legDistance)
    pos = ice.pos
    impacts = ice.impacts
    legDir = ice.legDir
    legDistance = ice.legDistance
    if (context.board.tileAt(pos)?.type == TileType.HOLE) {
        return BallPath(ball.id, listOf(pos), pos, cells, impacts)
    }

    if (!context.bounce || !ice.hardStop || legDistance == 0) {
        val resolved =
            if (context.resolvePortals) {
                resolvePortal(pos, ball.position, context, slide)
            } else {
                pos
            }
        return BallPath(ball.id, if (resolved != pos) listOf(pos) else emptyList(), resolved, cells, impacts)
    }

    val bounced = runBounces(pos, legDir, legDistance, slide, impacts)
    if (bounced.hole != null) {
        // Ball fell into a hole during bounce — trajectory ends here.
        return BallPath(ball.id, bounced.waypoints, bounced.hole, cells, bounced.impacts)
    }
    val finalPos =
        if (context.resolvePortals) resolvePortal(bounced.pos, ball.position, context, slide) else bounced.pos
    return BallPath(ball.id, bounced.waypoints, finalPos, cells, bounced.impacts)
}

private fun applyIceTurn(
    pos: Position,
    direction: Direction,
    slide: SlideContext,
    impacts: Int,
    phaseBlocker: Blocker?,
    phaseDistance: Int,
): IceOutcome {
    val hardStop = phaseBlocker != null && phaseBlocker != Blocker.BALL
    if (slide.board.tileAt(pos)?.type != TileType.ICE) {
        return IceOutcome(pos, impacts, direction, phaseDistance, hardStop)
    }
    val iceDir = direction.rotateClockwise()
    val iceStart = pos
    val ice = slideDirection(pos, iceDir, slide)
    if (ice.pos == iceStart) return IceOutcome(ice.pos, impacts, direction, phaseDistance, hardStop)
    return IceOutcome(
        pos = ice.pos,
        impacts = impacts + if (ice.blocker != null && ice.blocker != Blocker.BALL) 1 else 0,
        legDir = iceDir,
        legDistance = axisDistance(iceStart, ice.pos, iceDir),
        hardStop = ice.blocker != null && ice.blocker != Blocker.BALL,
    )
}

/** Rebound legs with decaying restitution. Holes on any leg are lethal. */
private fun runBounces(
    start: Position,
    direction: Direction,
    distance: Int,
    slide: SlideContext,
    initialImpacts: Int,
): BounceOutcome {
    val waypoints = mutableListOf(start)
    var currentPos = start
    var currentDir = direction.reverse()
    var currentDistance = distance
    var impacts = initialImpacts
    var bounces = 0
    while (bounces < MAX_BOUNCES) {
        val bounceDistance = currentDistance / 2 // floor(d/2), restitution ~0.5
        if (bounceDistance < 1) break // restitution exhausted — stop dead
        val leg =
            runBounceLeg(currentPos, currentDir, bounceDistance, slide, impacts)
        waypoints.add(leg.pos)
        impacts = leg.impacts
        if (leg.hole) return BounceOutcome(leg.pos, waypoints, leg.pos, impacts)
        currentDistance = axisDistance(currentPos, leg.pos, currentDir)
        currentPos = leg.pos
        currentDir = currentDir.reverse()
        bounces++
    }
    return BounceOutcome(currentPos, waypoints, null, impacts)
}

/** One rebound leg: stops at a hole, a hard wall or its decayed distance. */
private fun runBounceLeg(
    start: Position,
    direction: Direction,
    distance: Int,
    slide: SlideContext,
    initialImpacts: Int,
): LegResult {
    var pos = start
    var impacts = initialImpacts
    var remaining = distance
    while (remaining > 0) {
        remaining--
        val next = direction.step(pos)
        when (isPassable(next, slide.board, slide.objects, slide.ballId, slide.switchesActive)) {
            PassableResult.OPEN -> {
                pos = next
                slide.cells.add(next)
            }

            PassableResult.HOLE -> {
                pos = next
                slide.cells.add(next)
                return LegResult(pos, true, impacts)
            }

            PassableResult.BLOCKED -> {
                // A rebound stopped by a hard blocker is another hit.
                if (blockerAt(next, slide) != Blocker.BALL) impacts++
                return LegResult(pos, false, impacts)
            }
        }
    }
    return LegResult(pos, false, impacts)
}

/**
 * PORTAL (task 6.7): landing on a portal teleports to the paired exit
 * provided it is free in [PathContext.portalObjects] — the post-step
 * occupancy supplied by the engine. A ball that merely starts the step
 * parked on a portal does not re-teleport, keeping ping-pong convergent.
 */
private fun resolvePortal(
    landing: Position,
    start: Position,
    context: PathContext,
    slide: SlideContext,
): Position {
    if (landing == start) return landing
    if (context.board.tileAt(landing)?.type != TileType.PORTAL) return landing
    val exit =
        findAllTiles(context.board, TileType.PORTAL).firstOrNull { it != landing }
            ?: return landing
    val resolved =
        if (
            isPassable(
                exit,
                context.board,
                context.portalObjects,
                slide.ballId,
                context.switchesActive,
            ) == PassableResult.OPEN
        ) {
            exit
        } else {
            landing
        }
    if (resolved != landing) slide.cells.add(resolved)
    return resolved
}

/** Portal exit for a landing, without touching the caller's trail cells. */
private fun portalDestination(
    ball: Ball,
    landing: Position,
    context: PathContext,
): Position {
    val discardedCells = mutableListOf<Position>()
    val slide = SlideContext(context.board, context.objects, ball.id, context.switchesActive, discardedCells)
    return resolvePortal(landing, ball.position, context, slide)
}

/**
 * Final-cell invariant: no two balls may rest on the same cell. A movement
 * whose destination is already another ball's final cell — including a ball
 * that never moved — is rejected. A stationary ball keeps its cell in
 * preference to a moving one; otherwise the first ball in objects order wins,
 * matching the destination dedup above.
 */
private fun ensureDistinctFinalCells(
    balls: List<Ball>,
    movements: List<Movement>,
): List<Movement> {
    var accepted = movements
    var keepGoing = true
    while (keepGoing) {
        val byId = accepted.associateBy { it.ball.id }
        val finalCells =
            balls.associate { ball -> ball.id to (byId[ball.id]?.destination ?: ball.position) }
        val losers =
            finalCells.entries
                .groupBy { it.value }
                .values
                .filter { it.size > 1 }
                .flatMap { group ->
                    val claimants = group.map { it.key }
                    // `claimants` is already in objects order; a stationary
                    // ball wins over a moving one, otherwise the first wins.
                    val keeper = claimants.firstOrNull { it !in byId } ?: claimants.first()
                    claimants.filterNot { it == keeper }
                }.toSet()
        val next = if (losers.isEmpty()) accepted else accepted.filterNot { it.ball.id in losers }
        // No progress means the starting board already had overlapping balls.
        keepGoing = next.size != accepted.size
        accepted = next
    }
    return accepted
}

private fun axisDistance(
    a: Position,
    b: Position,
    dir: Direction,
): Int =
    when (dir) {
        Direction.DOWN, Direction.UP -> kotlin.math.abs(b.row - a.row)
        Direction.LEFT, Direction.RIGHT -> kotlin.math.abs(b.column - a.column)
    }

/**
 * Legacy single-position calculation (used by ballDestination where
 * waypoints aren't needed). Delegates to [calculateBouncePath].
 */
private fun calculateNextPosition(
    ball: Ball,
    direction: Direction,
    board: Board,
    objects: List<GameObject>,
    bounce: Boolean = false,
    switchesActive: Boolean = false,
): Position =
    calculateBouncePath(
        ball,
        direction,
        board,
        objects,
        bounce,
        switchesActive,
    ).finalPosition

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
