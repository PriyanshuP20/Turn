package com.littlebridge.turn.domain.model

data class GameSnapshot(
    val objects: List<GameObject>,
    val rotation: BoardRotation,
    val moveCount: Int,
)

/** Physics model for the level (doc #2: "Momentum + bounce"). */
enum class PhysicsMode { SLIDE, BOUNCE }

data class GameState(
    val levelId: String,
    val board: Board,
    val objects: List<GameObject>,
    val targets: List<Target>,
    val rotation: BoardRotation,
    val moveCount: Int,
    val status: GameStatus,
    val history: List<GameSnapshot>,
    val physicsMode: PhysicsMode = PhysicsMode.SLIDE,
    /** Coin positions collected so far (doc #6: collectibles). */
    val collectedCoins: Set<Position> = emptySet(),
)

enum class GameStatus {
    PLAYING,
    SIMULATING,
    WON,
    FAILED,
}
