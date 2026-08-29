package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation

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

        val snapshot =
            GameSnapshot(
                objects = state.objects,
                rotation = state.rotation,
                moveCount = state.moveCount,
            )

        val rotatedState =
            state.copy(
                rotation = newRotation,
                moveCount = state.moveCount + 1,
                history = state.history + snapshot,
                status = GameStatus.SIMULATING,
            )

        val settled = physicsEngine.settle(rotatedState)

        val finalState =
            when (settled.status) {
                GameStatus.FAILED -> settled
                else -> {
                    if (isSolved(settled)) {
                        settled.copy(status = GameStatus.WON)
                    } else {
                        settled.copy(status = GameStatus.PLAYING)
                    }
                }
            }

        return SimulationResult(state = finalState)
    }

    fun undo(state: GameState): GameState {
        val history = state.history
        if (history.isEmpty()) return state

        val snapshot = history.last()
        return GameState(
            levelId = state.levelId,
            board = state.board,
            objects = snapshot.objects,
            targets = state.targets,
            rotation = snapshot.rotation,
            moveCount = snapshot.moveCount,
            status = GameStatus.PLAYING,
            history = history.dropLast(1),
            physicsMode = state.physicsMode,
        )
    }

    /**
     * Re-runs physics settle without incrementing the move count or
     * adding history. Used by the mirror modifier (doc #12): after
     * balls are flipped horizontally, some may land on wall tiles —
     * this lets gravity slide them off to valid positions.
     */
    fun resettle(state: GameState): GameState {
        if (state.status == GameStatus.FAILED || state.status == GameStatus.WON) {
            return state
        }
        val settled = physicsEngine.settle(state.copy(status = GameStatus.SIMULATING))
        return when (settled.status) {
            GameStatus.FAILED -> settled
            else -> if (isSolved(settled)) settled.copy(status = GameStatus.WON) else settled.copy(status = GameStatus.PLAYING)
        }
    }

    fun isSolved(state: GameState): Boolean {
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
     * Predict the full travel path for every ball after a rotation (task 6.2:
     * "continuous gravity during drag").  Returns ball-id → ordered list of
     * positions (start, waypoints, final).  Used by the drag preview to
     * interpolate balls along their actual path instead of a straight line.
     */
    fun previewAllPaths(
        state: GameState,
        rotation: Rotation,
    ): List<Pair<String, List<Position>>> {
        if (state.status != GameStatus.PLAYING) return emptyList()

        val newRotation =
            when (rotation) {
                Rotation.CLOCKWISE -> state.rotation.rotateClockwise()
                Rotation.COUNTER_CLOCKWISE -> state.rotation.rotateCounterClockwise()
            }
        val rotatedState = state.copy(rotation = newRotation)

        val currentBalls = state.objects.filterIsInstance<Ball>()
        return currentBalls.map { ball ->
            ball.id to physicsEngine.ballPath(ball, rotatedState)
        }
    }
}
