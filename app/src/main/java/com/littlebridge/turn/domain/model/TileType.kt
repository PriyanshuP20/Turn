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
}
