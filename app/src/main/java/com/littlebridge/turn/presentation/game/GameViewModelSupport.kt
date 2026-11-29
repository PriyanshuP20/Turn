package com.littlebridge.turn.presentation.game

import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.R
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Rotation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Counted-move cost of a solver line under the real engine rules (FX-69). */
internal fun countedMoves(
    solution: List<Rotation>,
    start: GameState,
    engine: GameEngine,
): Int {
    if (solution.isEmpty()) return 0
    var state = start
    for (rotation in solution) {
        state = engine.rotate(state, rotation).state
    }
    return (state.moveCount - start.moveCount).coerceAtLeast(0)
}

/**
 * Efficiency stars (moves vs optimal) plus elegance stars (doc #7: fewer
 * rotation-direction changes = more elegant). Kept here so the ViewModel
 * stays inside the class-size gate.
 */
internal fun winRating(
    moves: Int,
    optimal: Int,
    history: List<Rotation>,
): Pair<Int, Int> {
    val stars =
        if (optimal < 0) {
            1
        } else {
            when {
                moves <= optimal -> 3
                moves <= optimal + 2 -> 2
                else -> 1
            }
        }
    var changes = 0
    for (i in 1 until history.size) {
        if (history[i] != history[i - 1]) changes++
    }
    val elegance =
        when {
            changes == 0 -> 3
            changes <= 1 -> 2
            else -> 1
        }
    return stars to elegance
}

/**
 * Action rebuilds must not reset solver-derived metadata: the cap effect is
 * keyed on [GameUiState.solverCompleted].
 */
internal fun GameState.toUiStateForAction(
    ui: GameUiState,
    physicsEngine: PhysicsEngine,
): GameUiState =
    toUiState(ui.levelId, ui.levelNumber, physicsEngine)
        .copy(
            solverCompleted = ui.solverCompleted,
            maxTurns = ui.maxTurns,
        )

/** Only campaign levels feed the persistent progress ledger. */
internal val CAMPAIGN_LEVEL_ID = Regex("level_\\d+")

/**
 * Progressive hint sequence (doc "Hint System"). Moved out of the ViewModel
 * body to keep the class under the size gate; the public `onHint()` entry
 * point stays on the class.
 */
internal fun GameViewModel.onHintInternal() {
    val current = currentState ?: return
    if (current.status != GameStatus.PLAYING) return

    val ui = mutableUiState.value
    val nextLevel = (ui.hintLevel + 1).coerceAtMost(4)
    // Solver is BFS over settle steps — never on the main thread.
    solverScope.launch {
        val result = levelSolver.solve(current)
        if (!result.solvable) return@launch
        // The board may have changed while solving — bail rather than
        // show a hint for a stale position.
        if (currentState !== current) return@launch

        var highlight: String? = ui.highlightedBallId
        var text: String? = ui.hintText
        var solution: List<Rotation> = ui.hintSolution

        when (nextLevel) {
            1 -> {
                text = stringResolver.get(R.string.hint_gravity)
                highlight = null
                solution = emptyList()
            }

            2 -> {
                val firstRotation = result.solution.firstOrNull()
                if (firstRotation != null) {
                    val before = current.objects.associate { it.id to it.position }
                    val after =
                        gameEngine
                            .rotate(current, firstRotation)
                            .state.objects
                            .associate { it.id to it.position }
                    highlight =
                        after.entries
                            .firstOrNull { (id, position) -> before[id] != position }
                            ?.key
                }
                text = stringResolver.get(R.string.hint_ball_target)
                solution = emptyList()
            }

            3 -> {
                text =
                    when (result.solution.firstOrNull()) {
                        Rotation.CLOCKWISE -> stringResolver.get(R.string.hint_first_clockwise)
                        Rotation.COUNTER_CLOCKWISE -> stringResolver.get(R.string.hint_first_counter_clockwise)
                        null -> stringResolver.get(R.string.hint_no_moves)
                    }
                solution = emptyList()
            }

            else -> {
                text = stringResolver.get(R.string.hint_full_solution)
                solution = result.solution
                highlight = null
            }
        }

        mutableUiState.update { state ->
            if (currentState !== current) {
                state
            } else {
                state.copy(
                    hintLevel = nextLevel,
                    hintText = text,
                    hintSolution = solution,
                    highlightedBallId = highlight,
                )
            }
        }
    }
}

/** Engine rotation plus scoring/recording boundaries (FX-66/FX-67/FX-69). */
internal fun GameViewModel.applyRotation(
    current: GameState,
    rotation: Rotation,
    ui: GameUiState,
) {
    val experimenting = ui.experimental || sandbox
    if (current.status != GameStatus.PLAYING && !experimenting) return
    if (current.status == GameStatus.WON && !experimenting) return

    var state = gameEngine.rotate(current, rotation).state
    val recording = !playback && !ui.playback && !ui.experimental && !sandbox
    logRotationEvent(rotation, ui, current, recording)

    if (experimenting && state.status == GameStatus.FAILED) {
        restoreFailedExperiment(ui)
        return
    }
    if (sandbox && state.status == GameStatus.WON) {
        state = state.copy(status = GameStatus.PLAYING)
    }

    currentState = state
    // moveHistory is the replay/UI log: every applied rotation must be kept,
    // including free ones, because they change gravity for later moves.
    // Elegance uses only counted turns, derived from state.history below.
    moveHistory = moveHistory + rotation
    if (state.moveCount > current.moveCount) {
        countedHistory = countedHistory + rotation
        logLengthsAtMove = logLengthsAtMove + moveHistory.size
    }
    logCoinEvent(current, state, ui, recording)

    val newUi = buildRotatedUi(state, ui)
    publishRotatedState(state, newUi, ui, recording)
    logStuckState(state, ui, recording)
}

private fun GameViewModel.logRotationEvent(
    rotation: Rotation,
    ui: GameUiState,
    current: GameState,
    recording: Boolean,
) {
    if (!recording) return
    analytics?.log(
        AnalyticsEvents.ROTATION,
        mapOf(
            "direction" to if (rotation == Rotation.CLOCKWISE) "cw" else "ccw",
            "level" to ui.levelId,
            "move_number" to (current.moveCount + 1),
        ),
    )
}

private fun GameViewModel.restoreFailedExperiment(ui: GameUiState) {
    val anchor = solvedState ?: initialState ?: return
    currentState = anchor
    experimentLogs?.let { (all, counted) ->
        moveHistory = all
        countedHistory = counted
    } ?: run {
        moveHistory = if (sandbox) emptyList() else moveHistory
        countedHistory = if (sandbox) emptyList() else countedHistory
    }
    mutableUiState.value =
        anchor
            .toUiStateForAction(ui, physicsEngine)
            .copy(
                optimalMoves = ui.optimalMoves,
                moveHistory = moveHistory,
                status = GameStatus.PLAYING,
                experimental = ui.experimental,
                maxTurns = maxTurns,
                playback = ui.playback,
                resultEvent = ui.resultEvent,
            )
}

private fun GameViewModel.logCoinEvent(
    before: GameState,
    after: GameState,
    ui: GameUiState,
    recording: Boolean,
) {
    val newlyCollected = after.collectedCoins - before.collectedCoins
    if (newlyCollected.isEmpty() || !recording) return
    analytics?.log(
        AnalyticsEvents.COIN_COLLECTED,
        mapOf(
            "level" to ui.levelId,
            "total_collected" to after.collectedCoins.size,
            "remaining" to (ui.totalCoins - after.collectedCoins.size),
        ),
    )
}

private fun GameViewModel.buildRotatedUi(
    state: GameState,
    ui: GameUiState,
): GameUiState =
    state
        .toUiStateForAction(ui, physicsEngine)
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
            experimental = ui.experimental,
            playback = ui.playback,
            resultEvent = ui.resultEvent,
        )

private fun GameViewModel.publishRotatedState(
    state: GameState,
    newUi: GameUiState,
    ui: GameUiState,
    recording: Boolean,
) {
    when {
        sandbox -> {
            mutableUiState.value = newUi
        }

        state.status == GameStatus.WON && ui.experimental -> {
            solvedState = state
            mutableUiState.value = newUi.copy(earnedStars = ui.earnedStars)
        }

        maxTurns > 0 && state.moveCount > maxTurns && !ui.experimental -> {
            currentState = state.copy(status = GameStatus.FAILED)
            mutableUiState.value =
                newUi.copy(
                    status = GameStatus.FAILED,
                    resultEvent = if (recording) GameResultEvent(++eventSequence, won = false) else null,
                )
        }

        state.status == GameStatus.WON -> {
            val (stars, elegance) = winRating(state.moveCount, ui.optimalMoves, countedHistory)
            val totalCoins =
                state.board.tiles.count { it.type == com.littlebridge.turn.domain.model.TileType.COIN }
            val perfectRun =
                !usedUndo && state.moveCount <= ui.optimalMoves &&
                    state.collectedCoins.size >= totalCoins
            solvedState = state
            // Playback/replay is visual only: keep the player's original
            // scoring/coins so the post-replay overlay cannot show a result
            // they never earned (FX-66).
            mutableUiState.value =
                if (recording) {
                    newUi.copy(
                        earnedStars = stars,
                        eleganceStars = elegance,
                        collectedCoins = state.collectedCoins,
                        totalCoins = totalCoins,
                        isPerfectRun = perfectRun,
                        resultEvent = GameResultEvent(++eventSequence, won = true),
                    )
                } else {
                    newUi.copy(
                        earnedStars = ui.earnedStars,
                        eleganceStars = ui.eleganceStars,
                        collectedCoins = ui.collectedCoins,
                        totalCoins = ui.totalCoins,
                        isPerfectRun = ui.isPerfectRun,
                        moveCount = ui.moveCount,
                        resultEvent = null,
                    )
                }
            if (recording && ui.levelId.matches(CAMPAIGN_LEVEL_ID)) {
                recordWin(ui.levelId, state.moveCount, stars)
            }
        }

        else -> {
            mutableUiState.value = newUi
        }
    }
}

private fun GameViewModel.logStuckState(
    state: GameState,
    ui: GameUiState,
    recording: Boolean,
) {
    if (state.status != GameStatus.PLAYING || !recording || !physicsEngine.isStuck(state)) return
    analytics?.log(
        AnalyticsEvents.STUCK_DETECTED,
        mapOf(
            "level" to ui.levelId,
            "rotation" to state.rotation.name,
            "move_number" to state.moveCount,
        ),
    )
}

/** Campaign progress write, kept out of the ViewModel body. */
internal fun GameViewModel.recordWin(
    levelId: String,
    moves: Int,
    stars: Int,
) {
    val repo = progressRepository ?: return
    viewModelScope.launch {
        val previousBest = repo.getLevelProgress(levelId).first().bestMoves
        val isNewBest = moves < previousBest
        // Credit BEFORE marking the level complete: on first use the ledger
        // seeds previously completed levels as already credited, so replaying
        // them cannot farm lifetime coins (audit P2-7).
        repo.creditCoins(levelId, mutableUiState.value.collectedCoins)
        repo.saveLevelResult(levelId, moves, stars)
        if (isNewBest) {
            mutableUiState.update { it.copy(isNewBest = true) }
        }
    }
}
