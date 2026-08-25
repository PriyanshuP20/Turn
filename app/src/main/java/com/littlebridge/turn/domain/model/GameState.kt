package com.littlebridge.turn.domain.model

data class GameSnapshot(
    val objects: List<GameObject>,
    val rotation: BoardRotation,
    val moveCount: Int,
)

data class GameState(
    val levelId: String,
    val board: Board,
    val objects: List<GameObject>,
    val targets: List<Target>,
    val rotation: BoardRotation,
    val moveCount: Int,
    val status: GameStatus,
    val history: List<GameSnapshot>,
)

enum class GameStatus {
    PLAYING,
    SIMULATING,
    WON,
    FAILED,
}
