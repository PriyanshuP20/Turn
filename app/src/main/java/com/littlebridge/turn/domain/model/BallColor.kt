package com.littlebridge.turn.domain.model

enum class BallColor {
    RED,
    BLUE,
    GREEN,
    YELLOW,

    /** Satisfies any target; a neutral target accepts any ball (doc #4). */
    NEUTRAL,
}
