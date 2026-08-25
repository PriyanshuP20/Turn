package com.littlebridge.turn.presentation.game

import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.Target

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
    val earnedStars: Int = 0,
    val isNewBest: Boolean = false,
    val loadError: String? = null,
    val moveHistory: List<Rotation> = emptyList(),
    val hintLevel: Int = 0,
    val hintText: String? = null,
    val hintSolution: List<Rotation> = emptyList(),
    val highlightedBallId: String? = null,
    val usedUndo: Boolean = false,
    val maxTurns: Int = -1,
    val experimental: Boolean = false,
) {
    val isWon: Boolean get() = status == GameStatus.WON
    val isFailed: Boolean get() = status == GameStatus.FAILED
}
