package com.littlebridge.turn.domain.model

data class Tile(
    val position: Position,
    val type: TileType,
)

data class Board(
    val rows: Int,
    val columns: Int,
    val tiles: List<Tile>,
) {
    init {
        require(tiles.size == rows * columns) {
            "Board tiles (${tiles.size}) must fill a ${rows}x$columns grid (${rows * columns})"
        }
    }

    fun tileAt(
        row: Int,
        column: Int,
    ): Tile? = if (isInBounds(row, column)) tiles[row * columns + column] else null

    fun tileAt(position: Position): Tile? = tileAt(position.row, position.column)

    fun isInBounds(
        row: Int,
        column: Int,
    ): Boolean = row in 0 until rows && column in 0 until columns

    fun isInBounds(position: Position): Boolean = isInBounds(position.row, position.column)

    fun isWall(
        row: Int,
        column: Int,
    ): Boolean = tileAt(row, column)?.type == TileType.WALL || !isInBounds(row, column)
}
