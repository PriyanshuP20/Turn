package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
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
        val switchesActive = balls.any { ball ->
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
    fun ballDestination(ball: Ball, state: GameState): Position {
        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()
        val switchesActive = balls.any { b ->
            state.board.tileAt(b.position)?.type == TileType.SWITCH
        }
        return calculateNextPosition(
            ball, gravity, state.board, state.objects,
            state.rotation, state.physicsMode == PhysicsMode.BOUNCE,
            switchesActive,
        )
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
        val switchesActive = balls.any { ball ->
            state.board.tileAt(ball.position)?.type == TileType.SWITCH
        }

        val desiredMovements = mutableMapOf<String, Position>()
        for (ball in balls) {
            val nextPos = calculateNextPosition(
                ball, gravity, state.board, state.objects,
                state.rotation, bounce, switchesActive,
            )
            if (nextPos != ball.position) {
                desiredMovements[ball.id] = nextPos
            }
        }

        if (desiredMovements.isEmpty()) {
            return StepResult(state = state, changed = false)
        }

        // Movement is uniform-gravity: every ball slides along the same axis,
        // and each path already stops at any ball's current cell. Desired cells
        // are therefore unique and never belong to a stationary ball, so all
        // desired movements can be applied simultaneously.

        var fellIntoHole = false
        val newCollected = state.collectedCoins.toMutableSet()
        val newObjects = state.objects.mapNotNull { obj ->
            if (obj is Ball && obj.id in desiredMovements) {
                val newPos = desiredMovements.getValue(obj.id)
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
            state = state.copy(
                objects = newObjects,
                status = if (fellIntoHole) GameStatus.FAILED else state.status,
                collectedCoins = newCollected,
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
            // Doors: open on vertical gravity, closed on horizontal —
            // UNLESS a switch is pressed (doc #3), which opens all doors.
            TileType.DOOR -> if (switchesActive ||
                (rotation != BoardRotation.DEG_90 && rotation != BoardRotation.DEG_270)
            ) {
                PassableResult.OPEN
            } else {
                PassableResult.BLOCKED
            }
            TileType.HOLE -> PassableResult.HOLE
            // Coins are passable — balls collect them by passing through (doc #6).
            TileType.COIN -> PassableResult.OPEN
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

    private fun calculateNextPosition(
        ball: Ball,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        rotation: BoardRotation,
        bounce: Boolean = false,
        switchesActive: Boolean = false,
    ): Position {
        // Phase 1 — slide in the gravity direction until blocked.
        var pos = slideDirection(
            ball.position, direction, board, objects,
            ball.id, rotation, switchesActive,
        )
        val distance = when (direction) {
            Direction.DOWN, Direction.UP -> kotlin.math.abs(pos.row - ball.position.row)
            Direction.LEFT, Direction.RIGHT -> kotlin.math.abs(pos.column - ball.position.column)
        }

        // Hole encountered during phase 1 — ball is gone.
        if (board.tileAt(pos)?.type == TileType.HOLE) return pos

        // Phase 2 — ICE slide (doc #3): a ball that ends its slide on an
        // ice tile cannot stop there.  It turns 90° clockwise and continues
        // sliding in the perpendicular direction.  Only one turn is allowed
        // per step (prevents infinite loops).
        if (board.tileAt(pos)?.type == TileType.ICE) {
            val iceDir = direction.rotateClockwise()
            val icePos = slideDirection(
                pos, iceDir, board, objects,
                ball.id, rotation, switchesActive,
            )
            if (board.tileAt(icePos)?.type == TileType.HOLE) return icePos
            pos = icePos
        }

        // Slide mode: ball stops where it is.
        if (!bounce || distance == 0) return pos

        // Phase 3 — bounce back with half the distance (restitution ~0.5).
        // The ball rebounds off the wall it just hit, travelling ceil(d/2)
        // cells in the reverse direction.  Holes along the bounce path are
        // lethal — the ball can fall in on the rebound (doc #2: "predict
        // what happens").
        val bounceDistance = (distance + 1) / 2
        val reverseDir = direction.reverse()
        var bouncePos = pos
        for (i in 0 until bounceDistance) {
            val next = reverseDir.step(bouncePos)
            when (isPassable(next, board, objects, ball.id, rotation, switchesActive)) {
                PassableResult.OPEN -> bouncePos = next
                PassableResult.HOLE -> return next
                PassableResult.BLOCKED -> break
            }
        }
        return bouncePos
    }

    companion object {
        private const val MAX_SETTLE_STEPS = 512
    }
}

private data class StepResult(
    val state: GameState,
    val changed: Boolean,
)
