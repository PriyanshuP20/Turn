package com.example.turn.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turn.data.progress.ProgressRepository
import com.example.turn.domain.engine.GameEngine
import com.example.turn.domain.model.GameState
import com.example.turn.domain.model.GameStatus
import com.example.turn.domain.model.Rotation
import com.example.turn.domain.solver.LevelSolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface GameAction {
    data object RotateClockwise : GameAction
    data object RotateCounterClockwise : GameAction
    data object Undo : GameAction
    data object Restart : GameAction
}

class GameViewModel(
    private val progressRepository: ProgressRepository? = null,
    private val levelSolver: LevelSolver = LevelSolver(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val gameEngine = GameEngine()
    private var currentState: GameState? = null
    private var initialState: GameState? = null

    fun loadLevel(levelNumber: Int, state: GameState) {
        initialState = state
        currentState = state
        _uiState.value = state.toUiState(levelId = state.levelId, levelNumber = levelNumber)
            .copy(optimalMoves = levelSolver.solve(state).optimalMoves)
    }

    fun setLoadError(message: String) {
        if (currentState == null) {
            _uiState.value = GameUiState(loadError = message)
        }
    }

    fun onAction(action: GameAction) {
        val current = currentState ?: return
        val ui = _uiState.value

        when (action) {
            is GameAction.RotateClockwise -> applyRotation(current, Rotation.CLOCKWISE, ui)
            is GameAction.RotateCounterClockwise -> applyRotation(current, Rotation.COUNTER_CLOCKWISE, ui)
            is GameAction.Undo -> {
                val restored = gameEngine.undo(current)
                currentState = restored
                _uiState.value = restored.toUiState(ui.levelId, ui.levelNumber)
                    .copy(levelName = ui.levelName, optimalMoves = ui.optimalMoves)
            }
            is GameAction.Restart -> {
                val init = initialState ?: return
                currentState = init
                _uiState.value = init.toUiState(ui.levelId, ui.levelNumber)
                    .copy(levelName = ui.levelName, optimalMoves = ui.optimalMoves)
            }
        }
    }

    private fun applyRotation(current: GameState, rotation: Rotation, ui: GameUiState) {
        if (current.status != GameStatus.PLAYING) return

        val result = gameEngine.rotate(current, rotation)
        currentState = result.state
        val newUi = result.state.toUiState(ui.levelId, ui.levelNumber)
            .copy(levelName = ui.levelName, optimalMoves = ui.optimalMoves)

        if (result.state.status == GameStatus.WON) {
            val stars = calculateStars(result.state.moveCount, ui.optimalMoves)
            _uiState.value = newUi.copy(earnedStars = stars)
            recordWin(ui.levelId, result.state.moveCount, stars)
        } else {
            _uiState.value = newUi
        }
    }

    private fun recordWin(levelId: String, moves: Int, stars: Int) {
        val repo = progressRepository ?: return
        viewModelScope.launch {
            val previousBest = repo.getLevelProgress(levelId).first().bestMoves
            val isNewBest = moves < previousBest
            repo.saveLevelResult(levelId, moves, stars)
            if (isNewBest) {
                _uiState.value = _uiState.value.copy(isNewBest = true)
            }
        }
    }

    private fun calculateStars(moves: Int, optimal: Int): Int {
        if (optimal < 0) return 1
        return when {
            moves <= optimal -> 3
            moves <= optimal + 2 -> 2
            else -> 1
        }
    }
}

private fun GameState.toUiState(
    levelId: String,
    levelNumber: Int,
): GameUiState = GameUiState(
    board = board,
    objects = objects,
    targets = targets,
    rotation = rotation,
    moveCount = moveCount,
    status = status,
    levelId = levelId,
    levelNumber = levelNumber,
    isUndoAvailable = history.isNotEmpty(),
)
