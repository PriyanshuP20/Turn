package com.littlebridge.turn.domain.model

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    ;

    /** Opposite direction (for bounce-back). */
    fun reverse(): Direction =
        when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }

    /** One cell in this direction from [pos]. */
    fun step(pos: Position): Position =
        when (this) {
            UP -> Position(pos.row - 1, pos.column)
            DOWN -> Position(pos.row + 1, pos.column)
            LEFT -> Position(pos.row, pos.column - 1)
            RIGHT -> Position(pos.row, pos.column + 1)
        }

    /** 90° clockwise turn (for ice sliding, doc #3). */
    fun rotateClockwise(): Direction =
        when (this) {
            UP -> RIGHT
            RIGHT -> DOWN
            DOWN -> LEFT
            LEFT -> UP
        }
}
