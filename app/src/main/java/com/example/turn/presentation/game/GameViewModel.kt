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
    private var moveHistory: List<Rotation> = emptyList()
    private var usedUndo: Boolean = false
    private var maxTurns: Int = -1

    /** Challenge: fail the level once more than [max] turns are used. */
    fun setMaxTurns(max: Int) {
        maxTurns = max
    }

    /** Optimal solution from the untouched start state (doc: "Ghost Solution"). */
    fun optimalSolution(): List<Rotation> {
        val initial = initialState ?: return emptyList()
        return levelSolver.solve(initial).solution
    }

    fun loadLevel(levelNumber: Int, state: GameState) {
        initialState = state
        currentState = state
        moveHistory = emptyList()
        usedUndo = false
        maxTurns = -1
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
                moveHistory = moveHistory.dropLast(1)
                usedUndo = true
                _uiState.value = restored.toUiState(ui.levelId, ui.levelNumber)
                    .copy(
                        levelName = ui.levelName,
                        optimalMoves = ui.optimalMoves,
                        moveHistory = moveHistory,
                        hintLevel = 0,
                        hintText = null,
                        hintSolution = emptyList(),
                        highlightedBallId = null,
                        usedUndo = true,
                        maxTurns = maxTurns,
                    )
            }
            is GameAction.Restart -> {
                val init = initialState ?: return
                currentState = init
                moveHistory = emptyList()
                _uiState.value = init.toUiState(ui.levelId, ui.levelNumber)
                    .copy(
                        levelName = ui.levelName,
                        optimalMoves = ui.optimalMoves,
                        moveHistory = emptyList(),
                        hintLevel = 0,
                        hintText = null,
                        hintSolution = emptyList(),
                        highlightedBallId = null,
                    )
            }
        }
    }

    /**
     * Progressive hints (doc: "Hint System"): each press reveals more,
     * computed fresh from the current position so it is always accurate.
     * 1 nudge -> 2 highlight ball -> 3 first move -> 4 full solution.
     */
    fun onHint() {
        val current = currentState ?: return
        if (current.status != GameStatus.PLAYING) return

        val ui = _uiState.value
        val nextLevel = (ui.hintLevel + 1).coerceAtMost(4)
        val result = levelSolver.solve(current)
        if (!result.solvable) return

        var highlight: String? = ui.highlightedBallId
        var text: String? = ui.hintText
        var solution: List<Rotation> = ui.hintSolution

        when (nextLevel) {
            1 -> {
                text = "Think about where gravity pulls after the next rotation."
                highlight = null
                solution = emptyList()
            }
            2 -> {
                highlight = firstMovedBall(current, result.solution)
                text = "This ball reaches its target first."
                solution = emptyList()
            }
            3 -> {
                text = firstMoveLabel(result.solution.firstOrNull())
                solution = emptyList()
            }
            else -> {
                text = "Full solution:"
                solution = result.solution
                highlight = null
            }
        }

        _uiState.value = ui.copy(
            hintLevel = nextLevel,
            hintText = text,
            hintSolution = solution,
            highlightedBallId = highlight,
        )
    }

    private fun firstMovedBall(state: GameState, solution: List<Rotation>): String? {
        if (solution.isEmpty()) return null
        val before = state.objects.associate { it.id to it.position }
        val after = gameEngine.rotate(state, solution.first()).state.objects
            .associate { it.id to it.position }
        return after.entries
            .firstOrNull { (id, position) -> before[id] != position }
            ?.key
    }

    private fun firstMoveLabel(rotation: Rotation?): String = when (rotation) {
        Rotation.CLOCKWISE -> "Start by rotating the board clockwise (↻)."
        Rotation.COUNTER_CLOCKWISE -> "Start by rotating the board counter-clockwise (↺)."
        null -> "No moves needed."
    }

    private fun applyRotation(current: GameState, rotation: Rotation, ui: GameUiState) {
        if (current.status != GameStatus.PLAYING) return

        val result = gameEngine.rotate(current, rotation)
        currentState = result.state
        moveHistory = moveHistory + rotation
        val newUi = result.state.toUiState(ui.levelId, ui.levelNumber)
            .copy(
                levelName = ui.levelName,
                optimalMoves = ui.optimalMoves,
                moveHistory = moveHistory,
                hintLevel = 0,
                hintText = null,
                hintSolution = emptyList(),
                highlightedBallId = null,
                usedUndo = usedUndo,
                maxTurns = maxTurns,
            )

        when {
            result.state.status == GameStatus.WON -> {
                val stars = calculateStars(result.state.moveCount, ui.optimalMoves)
                _uiState.value = newUi.copy(earnedStars = stars)
                recordWin(ui.levelId, result.state.moveCount, stars)
            }

            // Challenge: turn limit exhausted without solving.
            maxTurns > 0 && result.state.moveCount > maxTurns -> {
                _uiState.value = newUi.copy(status = GameStatus.FAILED)
            }

            else -> _uiState.value = newUi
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
