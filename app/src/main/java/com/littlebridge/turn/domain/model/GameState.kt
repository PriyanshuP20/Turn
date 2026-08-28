package com.littlebridge.turn.domain.model

data class GameSnapshot(
    val objects: List<GameObject>,
    val rotation: BoardRotation,
    val moveCount: Int,
)

/** Physics model for the level (doc #2: "Momentum + bounce"). */
enum class PhysicsMode { SLIDE, BOUNCE }

/**
 * The full travel path of a single ball during one physics step, including
 * intermediate bounce waypoints (doc #2: "Momentum + bounce").  The
 * [waypoints] list contains every cell the ball passes through AFTER the
 * initial slide — each wall impact and rebound — so the renderer can
 * animate a physically convincing multi-bounce.  [finalPosition] is where
 * the ball ultimately comes to rest.
 */
data class BallPath(
    val ballId: String,
    val waypoints: List<Position>,
    val finalPosition: Position,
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
    val physicsMode: PhysicsMode = PhysicsMode.SLIDE,
    /** Coin positions collected so far (doc #6: collectibles). */
    val collectedCoins: Set<Position> = emptySet(),
    /**
     * Transient bounce waypoints from the most recent physics step
     * (doc #2).  Map of ball-id → ordered list of intermediate positions
     * the ball passes through during its bounce trajectory.  NOT part of
     * history snapshots — cleared on undo, populated only by
     * [PhysicsEngine.settle].
     */
    val bouncePaths: Map<String, List<Position>> = emptyMap(),
)

enum class GameStatus {
    PLAYING,
    SIMULATING,
    WON,
    FAILED,
}
