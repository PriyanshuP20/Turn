package com.littlebridge.turn.domain.model

sealed interface GameObject {
    val id: String
    val position: Position
}

data class Ball(
    override val id: String,
    override val position: Position,
    val color: BallColor,
) : GameObject

data class Target(
    val id: String,
    val position: Position,
    val color: BallColor,
)
