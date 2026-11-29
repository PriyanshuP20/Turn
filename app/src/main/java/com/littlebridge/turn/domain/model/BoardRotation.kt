package com.littlebridge.turn.domain.model

enum class BoardRotation(
    val degrees: Int,
) {
    DEG_0(0),
    DEG_90(90),
    DEG_180(180),
    DEG_270(270),
    ;

    fun rotateClockwise(): BoardRotation =
        when (this) {
            DEG_0 -> DEG_90
            DEG_90 -> DEG_180
            DEG_180 -> DEG_270
            DEG_270 -> DEG_0
        }

    fun rotateCounterClockwise(): BoardRotation =
        when (this) {
            DEG_0 -> DEG_270
            DEG_90 -> DEG_0
            DEG_180 -> DEG_90
            DEG_270 -> DEG_180
        }

    /**
     * Gravity in board coordinates for the given board orientation.
     *
     * The board is rendered rotating clockwise on screen as [degrees]
     * increases, while gravity keeps pulling toward the bottom of the
     * screen. Un-rotating that screen-down vector back into board
     * coordinates gives: 0° -> DOWN, 90° -> RIGHT, 180° -> UP, 270° -> LEFT.
     */
    fun toGravity(): Direction =
        when (this) {
            DEG_0 -> Direction.DOWN
            DEG_90 -> Direction.RIGHT
            DEG_180 -> Direction.UP
            DEG_270 -> Direction.LEFT
        }
}
