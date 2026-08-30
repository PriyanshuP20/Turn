package com.littlebridge.turn.domain.model

/**
 * Mirror modifier (doc: "Mirror Mode"): **only balls** reflect
 * horizontally after every rotation. Walls, holes, targets, and all
 * other board elements stay static. Pure function so the modifier
 * stays solver-safe when applied post-settle.
 *
 * After mirroring, a ball may land on a wall tile — the caller must
 * re-settle via [PhysicsEngine] so gravity slides it off.
 */
fun GameState.mirroredHorizontally(): GameState {
    val mirrorColumn = board.columns - 1
    return copy(
        objects = objects.map { it.mirroredTo(mirrorColumn - it.position.column) },
    )
}

private fun GameObject.mirroredTo(column: Int): GameObject =
    when (this) {
        is Ball -> copy(position = position.copy(column = column))
    }
