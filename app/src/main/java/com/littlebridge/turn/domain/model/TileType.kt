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

    /** Wind — pushes a ball one cell in the wind's direction (task 6.7). */
    WIND,
}
