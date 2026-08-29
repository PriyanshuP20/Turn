package com.littlebridge.turn.domain.model

/**
 * Mirror modifier (doc: "Mirror Mode"): the board reflects horizontally
 * after every rotation. Pure function so the modifier stays solver-safe
 * when applied post-settle.
 */
fun GameState.mirroredHorizontally(): GameState {
    val mirrorColumn = board.columns - 1
    return copy(
        objects = objects.map { it.mirroredTo(mirrorColumn - it.position.column) },
        targets =
            targets.map { target ->
                target.copy(position = target.position.copy(column = mirrorColumn - target.position.column))
            },
    )
}

private fun GameObject.mirroredTo(column: Int): GameObject =
    when (this) {
        is Ball -> copy(position = position.copy(column = column))
    }
