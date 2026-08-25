package com.littlebridge.turn.domain.engine

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.Direction
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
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

        return current
    }

    private fun step(state: GameState): StepResult {
        if (state.status == GameStatus.FAILED) {
            return StepResult(state = state, changed = false)
        }

        val gravity = state.rotation.toGravity()
        val balls = state.objects.filterIsInstance<Ball>()

        val desiredMovements = mutableMapOf<String, Position>()
        for (ball in balls) {
            val nextPos = calculateNextPosition(ball, gravity, state.board, state.objects, state.rotation)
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
        val newObjects = state.objects.mapNotNull { obj ->
            if (obj is Ball && obj.id in desiredMovements) {
                val newPos = desiredMovements.getValue(obj.id)
                if (state.board.tileAt(newPos)?.type == TileType.HOLE) {
                    fellIntoHole = true
                    null
                } else {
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
            ),
            changed = true,
        )
    }

    private fun calculateNextPosition(
        ball: Ball,
        direction: Direction,
        board: Board,
        objects: List<GameObject>,
        rotation: BoardRotation,
    ): Position {
        var pos = ball.position
        while (true) {
            val next = when (direction) {
                Direction.DOWN -> Position(pos.row + 1, pos.column)
                Direction.UP -> Position(pos.row - 1, pos.column)
                Direction.LEFT -> Position(pos.row, pos.column - 1)
                Direction.RIGHT -> Position(pos.row, pos.column + 1)
            }

            if (!board.isInBounds(next)) return pos

            val tile = board.tileAt(next) ?: return pos
            when (tile.type) {
                TileType.WALL -> return pos
                // Orientation-conditional doors (doc: "Conditional Objects"):
                // closed on horizontal gravities, open on vertical.
                TileType.DOOR -> if (rotation == BoardRotation.DEG_90 ||
                    rotation == BoardRotation.DEG_270
                ) {
                    return pos
                }
                TileType.HOLE -> return next
                else -> Unit
            }

            val blockedByObject = objects.any { it.position == next && it.id != ball.id }
            if (blockedByObject) return pos

            pos = next
        }
    }

    companion object {
        private const val MAX_SETTLE_STEPS = 512
    }
}

private data class StepResult(
    val state: GameState,
    val changed: Boolean,
)
