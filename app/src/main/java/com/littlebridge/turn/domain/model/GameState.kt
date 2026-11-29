package com.littlebridge.turn.domain.model

data class GameSnapshot(
    val objects: List<GameObject>,
    val rotation: BoardRotation,
    val moveCount: Int,
    /** Coins collected so far — restored on undo (doc #6 collectibles). */
    val collectedCoins: Set<Position> = emptySet(),
    /** Per-ball wall-hit counts — restored on undo (FRAGILE challenge). */
    val wallHits: Map<String, Int> = emptyMap(),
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
    /**
     * Every cell the ball occupies during this step, in order, including
     * the start position — used to collect coins along the full path
     * (doc #6: collect by passing through) and by the renderer to animate
     * multi-hop moves.
     */
    val cells: List<Position> = emptyList(),
    /**
     * How many legs of this path ended on a hard blocker (wall, closed door,
     * board boundary). Stops against other balls don't count. A single
     * rotation can produce several impacts (wall then ice leg, or repeated
     * bounce rebounds), so this is a count rather than a boolean — the
     * FRAGILE challenge shatters on the 2nd cumulative impact.
     */
    val impactCount: Int = 0,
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
    /** Level rules: whether undo is permitted for this level. */
    val allowUndo: Boolean = true,
    /** Level rules: declared par turn limit (-1 = unset). */
    val declaredMaxMoves: Int = -1,
    /** FRAGILE challenge: the run fails when a ball hits a wall twice. */
    val fragileMode: Boolean = false,
    /**
     * MIRROR challenge: after every rotation's settle, balls reflect
     * horizontally and re-settle (doc: "Mirror Mode").  Lives on the
     * state — not the ViewModel — so the solver, drag preview, isStuck
     * and undo all evaluate the same physics the player experiences.
     */
    val mirrorMode: Boolean = false,
    /** Per-ball wall-hit counts for FRAGILE (ball id → hits this run). */
    val wallHits: Map<String, Int> = emptyMap(),
    /**
     * Transient render info: ball id → the hole cell it fell into during the
     * last settle.  Cleared at the start of each rotation; the renderer uses
     * it to play the shrink effect at the actual hole, not the ball's last
     * resting cell.
     */
    val doomedPositions: Map<String, Position> = emptyMap(),
    /**
     * Transient render info: ball id → every cell it traversed during the
     * last settle, accumulated across ALL steps (slide legs, ice turns,
     * portal hops, bounce rebounds).  Cleared at the start of each rotation.
     * The renderer compresses this to turn-points so multi-step settles
     * animate along the real path instead of a straight line.
     */
    val trajectoryPaths: Map<String, List<Position>> = emptyMap(),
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
