package com.littlebridge.turn.presentation.game

import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.Target

/**
 * One-shot terminal event for a *real* run only (FX-66/FX-67/FX-79).
 *
 * The id is monotonic and never emitted for sandbox / start-solved /
 * experimental / replay wins or for a state merely restored from disk. The
 * screen keys win bookkeeping and terminal SFX on this id, so replaying a
 * solution or restoring a process cannot re-record progress or buzz twice.
 */
data class GameResultEvent(
    val id: Long,
    val won: Boolean,
)

data class GameUiState(
    val board: Board? = null,
    val objects: List<GameObject> = emptyList(),
    val targets: List<Target> = emptyList(),
    val rotation: BoardRotation = BoardRotation.DEG_0,
    val moveCount: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    val levelId: String = "",
    val levelNumber: Int = 0,
    val levelName: String = "",
    val isUndoAvailable: Boolean = false,
    val optimalMoves: Int = -1,
    /**
     * True only after the async solver has patched [optimalMoves]. Until then
     * [optimalMoves] is the declared par (may be stale) and challenge caps
     * must not be armed from it (fix round 1).
     */
    val solverCompleted: Boolean = false,
    val earnedStars: Int = 0,
    /** Elegance axis: fewer rotation-direction changes = more elegant (doc #7). */
    val eleganceStars: Int = 0,
    val isNewBest: Boolean = false,
    val loadError: String? = null,
    val moveHistory: List<Rotation> = emptyList(),
    val hintLevel: Int = 0,
    val hintText: String? = null,
    val hintSolution: List<Rotation> = emptyList(),
    val highlightedBallId: String? = null,
    val usedUndo: Boolean = false,
    val maxTurns: Int = -1,
    /** Level rules: declared par turn limit (-1 = unset). */
    val declaredMaxMoves: Int = -1,
    /** Level rules: undo permitted for this level. */
    val allowUndo: Boolean = true,
    val experimental: Boolean = false,
    /** Coin positions collected this run (doc #6: collectibles). */
    val collectedCoins: Set<Position> = emptySet(),
    /** Total coins on the board (for the win overlay counter). */
    val totalCoins: Int = 0,
    /** Perfect run: no undo + optimal moves + all coins (doc #6). */
    val isPerfectRun: Boolean = false,
    /** Stuck: no ball can move under current gravity (doc #14). */
    val isStuck: Boolean = false,
    /**
     * Bounce waypoints from the most recent physics step (doc #2).
     * Map of ball-id → ordered intermediate positions for multi-bounce
     * animation.  Consumed by the PuzzleBoard renderer.
     */
    val bouncePaths: Map<String, List<Position>> = emptyMap(),
    /** Physics model for this level (SLIDE / BOUNCE) — achievements + debug. */
    val physicsMode: PhysicsMode = PhysicsMode.SLIDE,
    /** Ball id → hole cell it fell into this settle (death-effect anchor). */
    val doomedPositions: Map<String, Position> = emptyMap(),
    /**
     * Ball id → corner-compressed settle trajectory across ALL physics
     * steps (ice turns, portal hops, wind nudges, bounce rebounds).  Fed to
     * the renderer's waypoint animator so multi-step settles follow the
     * real path instead of a straight line that clips walls.
     */
    val trajectoryPaths: Map<String, List<Position>> = emptyMap(),
    /** Whether coins were doubled via rewarded ad (ads feature). */
    val coinsDoubled: Boolean = false,
    /** Coins display count (may differ from collectedCoins.size if doubled). */
    val coinsDisplay: Int = 0,
    /** True while a non-recording replay/playback is driving the board. */
    val playback: Boolean = false,
    /** One-shot win/fail signal; null until a real terminal transition. */
    val resultEvent: GameResultEvent? = null,
) {
    val isWon: Boolean get() = status == GameStatus.WON
    val isFailed: Boolean get() = status == GameStatus.FAILED
}
