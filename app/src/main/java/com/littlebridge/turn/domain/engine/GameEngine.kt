package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.mirroredHorizontally

data class SimulationResult(
    val state: GameState,
)

class GameEngine(
    private val physicsEngine: PhysicsEngine = PhysicsEngine(),
) {
    fun rotate(
        state: GameState,
        rotation: Rotation,
    ): SimulationResult {
        if (state.status != GameStatus.PLAYING) {
            return SimulationResult(state = state)
        }

        val newRotation =
            when (rotation) {
                Rotation.CLOCKWISE -> state.rotation.rotateClockwise()
                Rotation.COUNTER_CLOCKWISE -> state.rotation.rotateCounterClockwise()
            }

        // Settle under the new gravity BEFORE committing the move — a
        // rotation that moves nothing stays free: the board still turns
        // but no move is counted and no history entry is pushed.
        val rotatedState =
            state.copy(
                rotation = newRotation,
                status = GameStatus.SIMULATING,
                // Death positions / trajectories are transient — they
                // describe this settle only.
                doomedPositions = emptyMap(),
                trajectoryPaths = emptyMap(),
            )

        var settled = physicsEngine.settle(rotatedState)

        // MIRROR challenge: balls reflect horizontally after the gravity
        // settle, then re-settle — a mirrored ball may land on a wall,
        // portal, or hole (doc #12).  Folding the flip into rotate() keeps
        // solver, preview, isStuck and undo consistent with real play.
        // A mirrored ball CAN die on a hole — the modifier is dangerous.
        if (state.mirrorMode && settled.status != GameStatus.FAILED) {
            settled = physicsEngine.settle(settled.mirroredHorizontally())
        }

        if (settled.objects == state.objects) {
            // A rotation that moves nothing is still a turn: FRAGILE wall
            // hits, holes and pass-through coins are recorded by settle even
            // when the final object positions match the starting ones.
            // Dropping them here silently disables FRAGILE against walls and
            // lets a doomed run look alive (audit P1-1).
            return SimulationResult(
                state =
                    state.copy(
                        rotation = newRotation,
                        status = if (settled.status == GameStatus.FAILED) GameStatus.FAILED else state.status,
                        collectedCoins = settled.collectedCoins,
                        wallHits = settled.wallHits,
                        doomedPositions = settled.doomedPositions,
                        trajectoryPaths = settled.trajectoryPaths,
                        bouncePaths = settled.bouncePaths,
                    ),
            )
        }

        val snapshot =
            GameSnapshot(
                objects = state.objects,
                rotation = state.rotation,
                moveCount = state.moveCount,
                collectedCoins = state.collectedCoins,
                wallHits = state.wallHits,
            )

        val movedState =
            settled.copy(
                moveCount = state.moveCount + 1,
                history = state.history + snapshot,
            )

        val finalState =
            when (movedState.status) {
                GameStatus.FAILED -> {
                    movedState
                }

                else -> {
                    // settle() leaves SIMULATING; isSolved only accepts a live
                    // (PLAYING/WON) anchor, so check the board against a live
                    // copy rather than weakening the status guard.
                    if (isSolved(movedState.copy(status = GameStatus.PLAYING))) {
                        movedState.copy(status = GameStatus.WON)
                    } else {
                        movedState.copy(status = GameStatus.PLAYING)
                    }
                }
            }

        return SimulationResult(state = finalState)
    }

    fun undo(state: GameState): GameState {
        val history = state.history
        if (history.isEmpty()) return state

        val snapshot = history.last()
        // Copy instead of rebuilding field by field: future persistent state
        // survives undo automatically. Transient render state is explicitly
        // cleared — it describes the settle that is being rewound.
        return state.copy(
            objects = snapshot.objects,
            rotation = snapshot.rotation,
            moveCount = snapshot.moveCount,
            status = GameStatus.PLAYING,
            history = history.dropLast(1),
            collectedCoins = snapshot.collectedCoins,
            wallHits = snapshot.wallHits,
            doomedPositions = emptyMap(),
            trajectoryPaths = emptyMap(),
            bouncePaths = emptyMap(),
        )
    }

    fun isSolved(state: GameState): Boolean {
        // Dead/simulating boards are never a solution, even if a ball happens
        // to occupy a target cell (FRAGILE shatter, FX-23).
        if (state.status != GameStatus.PLAYING && state.status != GameStatus.WON) return false
        return state.targets.all { target ->
            state.objects.any { obj ->
                obj is Ball &&
                    obj.position == target.position &&
                    (
                        obj.color == target.color ||
                            obj.color == BallColor.NEUTRAL ||
                            target.color == BallColor.NEUTRAL
                    )
            }
        }
    }

    /**
     * Predict where every ball would end up after a rotation, including
     * balls that would fall into holes (doc #20: "make the drag true").
     * Surviving balls get their accurate settled position from [rotate];
     * doomed balls get their hole destination from [PhysicsEngine.ballDestination].
     * Returns ball-id → predicted position for ALL current balls.
     */
    fun previewAllDestinations(
        state: GameState,
        rotation: Rotation,
    ): List<Pair<String, Position>> {
        if (state.status != GameStatus.PLAYING) return emptyList()

        val newRotation =
            when (rotation) {
                Rotation.CLOCKWISE -> state.rotation.rotateClockwise()
                Rotation.COUNTER_CLOCKWISE -> state.rotation.rotateCounterClockwise()
            }
        val rotatedState = state.copy(rotation = newRotation)

        val result = rotate(state, rotation)
        val survivingBalls = result.state.objects.filterIsInstance<Ball>()
        val survivingIds = survivingBalls.map { it.id }.toSet()

        val currentBalls = state.objects.filterIsInstance<Ball>()
        return currentBalls.map { ball ->
            if (ball.id in survivingIds) {
                val settled = survivingBalls.first { it.id == ball.id }
                ball.id to settled.position
            } else {
                // Doomed ball: compute where it would slide under the new
                // gravity — typically a hole position.
                ball.id to physicsEngine.ballDestination(ball, rotatedState)
            }
        }
    }

    /**
     * Predict the true travel path for every ball under a rotation by
     * running the REAL settle — magnets, wind, portal chains, multi-step
     * ice turns — instead of a single-step slide.  Returns ball-id →
     * [start, …traversed cells…, final].  Doomed balls end at their hole
     * (trajectoryPaths records cells through the hole).  Used by the drag
     * preview so ghost destinations match what actually happens.
     */
    fun previewFullPaths(
        state: GameState,
        rotation: Rotation,
    ): List<Pair<String, List<Position>>> {
        if (state.status != GameStatus.PLAYING) return emptyList()
        val settled = rotate(state, rotation).state
        return state.objects.filterIsInstance<Ball>().map { ball ->
            // trajectoryPaths already starts at the ball's position —
            // a no-op has no entry, so fall back to the singleton.
            ball.id to settled.trajectoryPaths[ball.id].orEmpty().ifEmpty { listOf(ball.position) }
        }
    }
}
