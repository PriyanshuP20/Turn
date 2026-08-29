package com.littlebridge.turn.domain.model

data class Position(
    val row: Int,
    val column: Int,
) {
    /** Manhattan distance to another position (task 6.7). */
    fun distanceTo(other: Position): Int =
        kotlin.math.abs(row - other.row) + kotlin.math.abs(column - other.column)
}
