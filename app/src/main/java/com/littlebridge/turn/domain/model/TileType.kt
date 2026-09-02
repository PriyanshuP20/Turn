package com.littlebridge.turn.domain.model

enum class TileType {
    EMPTY,
    WALL,
    TARGET,
    HOLE,
    SWITCH,
    DOOR,
    ICE,

    /** Collectible coin — balls pass through, collected for bonus score (doc #6). */
    COIN,

    /** Portal entry — teleports a ball to the matching portal exit (task 6.7). */
    PORTAL,

    /** Magnet — pulls a ball one cell toward it before gravity acts (task 6.7). */
    MAGNET,

    /** Wind tiles — push a ball one cell in the wind's direction before gravity acts.
     *  Directional variants are encoded with dedicated characters in the level grid:
     *  `^` = up, `v` = down, `<` = left, `>` = right. */
    WIND_UP,
    WIND_DOWN,
    WIND_LEFT,
    WIND_RIGHT,
    ;

    /** The push direction for a wind tile, or null for non-wind tiles. */
    fun windDirection(): Direction? =
        when (this) {
            WIND_UP -> Direction.UP
            WIND_DOWN -> Direction.DOWN
            WIND_LEFT -> Direction.LEFT
            WIND_RIGHT -> Direction.RIGHT
            else -> null
        }

    /** True if this tile type is any of the directional wind variants. */
    fun isWind(): Boolean = windDirection() != null
}
