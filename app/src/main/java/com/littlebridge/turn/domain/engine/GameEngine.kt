package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Rotation

data class SimulationResult(
    val state: GameState,
)

class GameEngine(
    private val physicsEngine: PhysicsEngine = PhysicsEngine(),
) {

    fun rotate(state: GameState, rotation: Rotation): SimulationResult {
        if (state.status != GameStatus.PLAYING) {
            return SimulationResult(state = state)
        }

        val newRotation = when (rotation) {
            Rotation.CLOCKWISE -> state.rotation.rotateClockwise()
            Rotation.COUNTER_CLOCKWISE -> state.rotation.rotateCounterClockwise()
        }

        val snapshot = GameSnapshot(
            objects = state.objects,
            rotation = state.rotation,
            moveCount = state.moveCount,
        )

        val rotatedState = state.copy(
            rotation = newRotation,
            moveCount = state.moveCount + 1,
            history = state.history + snapshot,
            status = GameStatus.SIMULATING,
        )

        val settled = physicsEngine.settle(rotatedState)

        val finalState = when (settled.status) {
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

    fun isSolved(state: GameState): Boolean {
        return state.targets.all { target ->
            state.objects.any { obj ->
                obj is Ball &&
                    obj.position == target.position &&
                    (obj.color == target.color ||
                        obj.color == BallColor.NEUTRAL ||
                        target.color == BallColor.NEUTRAL)
            }
        }
    }
}
