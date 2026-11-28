package com.littlebridge.turn.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.R
import com.littlebridge.turn.app.StringResolver
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Position
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.solver.LevelSolver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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

    /** Resume from a failed state (rewarded ad extra life) — same as Restart
     *  but semantically distinct for analytics and Endless run tracking. */
    data object Resume : GameAction
}

class GameViewModel(
    private val progressRepository: ProgressRepository? = null,
    private val analytics: Analytics? = null,
    private val stringResolver: StringResolver,
    private val levelSolver: LevelSolver = LevelSolver(),
    /** Dispatcher for solver work — BFS never runs on the main thread.
     *  Tests inject Unconfined so solves complete inline and assertions
     *  stay synchronous. */
    solverDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val solverScope = CoroutineScope(SupervisorJob() + solverDispatcher)
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val gameEngine = GameEngine()

    /** Shared engine (perf task 1.7) — was previously constructed per state emission. */
    private val physicsEngine = PhysicsEngine()
    private var currentState: GameState? = null
    private var initialState: GameState? = null
    private var moveHistory: List<Rotation> = emptyList()
    private var usedUndo: Boolean = false
    private var maxTurns: Int = -1
    private var sandbox: Boolean = false

    // Null means "not configured yet" — loadLevel inherits the level's rules.
    // Once a challenge setter runs, its value is authoritative for every load.
    private var fragile: Boolean? = null
    private var mirror: Boolean? = null
    private var allowUndo: Boolean? = null
    private var solvedState: GameState? = null

    override fun onCleared() {
        solverScope.cancel()
        super.onCleared()
    }

    /** Challenge: fail the level once more than [max] turns are used. */
    fun setMaxTurns(max: Int) {
        maxTurns = max
        // Publish immediately so cap-resolution effects see the armed value
        // even before the next action rebuilds the UI state (fix round 2).
        _uiState.value = _uiState.value.copy(maxTurns = max)
    }

    /** Challenge: the world reflects horizontally after every rotation. */
    fun setMirror(enabled: Boolean) {
        if (mirror == enabled) return
        mirror = enabled
        applyChallengeFlags()
    }

    /** Sandbox/LAB: physics toy — no win/fail transitions, no recording. */
    fun setSandbox(enabled: Boolean) {
        sandbox = enabled
    }

    /** FRAGILE challenge: a ball that hits a wall twice shatters the run. */
    fun setFragile(enabled: Boolean) {
        if (fragile == enabled) return
        fragile = enabled
        applyChallengeFlags()
    }

    /** NO_UNDO challenge: the Undo action itself refuses to rewind. */
    fun setAllowUndo(enabled: Boolean) {
        if (allowUndo == enabled) return
        allowUndo = enabled
        applyChallengeFlags()
    }

    /**
     * Challenge flags live on the GameState so the engine, solver, preview,
     * isStuck and undo all see the same rules as the player. Setters may run
     * before loadLevel (no anchors yet) or on a later composition, so update
     * every stored anchor when a flag actually changes. Unchanged setters are
     * identity-preserving: solver/preview guards rely on anchor identity.
     */
    private fun applyChallengeFlags() {
        initialState?.let { state ->
            initialState =
                state.copy(
                    mirrorMode = mirror ?: state.mirrorMode,
                    fragileMode = fragile ?: state.fragileMode,
                    allowUndo = allowUndo ?: state.allowUndo,
                )
        }
        currentState?.let { state ->
            currentState =
                state.copy(
                    mirrorMode = mirror ?: state.mirrorMode,
                    fragileMode = fragile ?: state.fragileMode,
                    allowUndo = allowUndo ?: state.allowUndo,
                )
        }
        solvedState?.let { state ->
            solvedState =
                state.copy(
                    mirrorMode = mirror ?: state.mirrorMode,
                    fragileMode = fragile ?: state.fragileMode,
                    allowUndo = allowUndo ?: state.allowUndo,
                )
        }
    }

    /**
     * "What If?" mode (doc: "What If? Mode"): after solving, keep rotating
     * the solved world freely. Falls snap back to the solved state.
     */
    fun beginExperiment() {
        val current = currentState ?: return
        if (current.status != GameStatus.WON) return
        solvedState = current
        // The engine state must also be PLAYING — rotate() is a no-op on
        // WON states, so without this every experiment turn does nothing.
        // History is cleared too: undo inside an experiment must not pop
        // a pre-win snapshot while the UI shows the experiment bar.
        currentState = current.copy(status = GameStatus.PLAYING, history = emptyList())
        _uiState.value =
            _uiState.value.copy(
                status = GameStatus.PLAYING,
                experimental = true,
                isUndoAvailable = false,
            )
    }

    fun endExperiment() {
        val solved = solvedState ?: return
        currentState = solved
        _uiState.value =
            _uiState.value.copy(
                status = GameStatus.WON,
                experimental = false,
                objects = solved.objects,
                rotation = solved.rotation,
            )
    }

    /** Current engine state, used to snapshot an in-progress run for process death. */
    fun currentGameState(): GameState? = currentState

    /** Armed turn cap, persisted with the run and restored on process death. */
    fun currentMaxTurns(): Int = maxTurns

    /** Optimal solution from the untouched start state (doc: "Ghost Solution").
     *  BFS over settles — callers must invoke off the main thread. */
    fun optimalSolution(): List<Rotation> {
        val initial = initialState ?: return emptyList()
        return levelSolver.solve(initial).solution
    }

    /**
     * Live prediction (doc #1/#20: "make the drag true"): compute where balls
     * would settle if the given rotation were applied right now, without
     * actually mutating state.  Returns ball-id → predicted position for
     * ALL balls, including those that would fall into holes (doomed balls
     * get the hole position as their destination so they slide toward it
     * during drag).  Called during drag to render balls at their future
     * homes — making the drag *predictive*, not decorative.
     */
    fun previewRotation(clockwise: Boolean): List<Pair<String, com.littlebridge.turn.domain.model.Position>> {
        val current = currentState ?: return emptyList()
        if (current.status != GameStatus.PLAYING) return emptyList()
        val rotation = if (clockwise) Rotation.CLOCKWISE else Rotation.COUNTER_CLOCKWISE
        return gameEngine.previewAllDestinations(current, rotation)
    }

    /**
     * Live prediction with full travel paths (task 6.2: "continuous gravity
     * during drag").  Returns ball-id → ordered list of positions (start,
     * waypoints, final) so the drag preview can interpolate balls along
     * their actual path instead of a straight line.
     */
    fun previewRotationPaths(clockwise: Boolean): List<Pair<String, List<com.littlebridge.turn.domain.model.Position>>> {
        val current = currentState ?: return emptyList()
        if (current.status != GameStatus.PLAYING) return emptyList()
        val rotation = if (clockwise) Rotation.CLOCKWISE else Rotation.COUNTER_CLOCKWISE
        // Full-settle preview — ghosts/drag paths match what the rotation
        // will actually do (magnets, wind, portal chains, multi-step ice).
        return gameEngine.previewFullPaths(current, rotation)
    }

    fun loadLevel(
        levelNumber: Int,
        state: GameState,
    ) {
        // Challenge flags set before load must survive the swap; a restored
        // run already carries them, but the VM stays authoritative.
        val configured =
            state.copy(
                mirrorMode = mirror ?: state.mirrorMode,
                fragileMode = fragile ?: state.fragileMode,
                allowUndo = allowUndo ?: state.allowUndo,
            )
        // A board that starts on its targets is already won. Normalize it at
        // load with zero moves — without recording campaign progress (a load
        // is not a win event).
        val applied =
            if (configured.status == GameStatus.PLAYING &&
                configured.targets.isNotEmpty() &&
                gameEngine.isSolved(configured)
            ) {
                configured.copy(status = GameStatus.WON)
            } else {
                configured
            }
        initialState = applied
        currentState = applied
        moveHistory = emptyList()
        usedUndo = false
        // An armed MAX_TURNS cap is challenge state, not level state: a
        // reload/restore must keep it. GameScreen clears it when the modifier
        // is not active.
        solvedState = null
        // Show the level immediately — the solver runs off the main thread
        // (BFS over settle steps can take tens of ms on complex boards) and
        // patches optimalMoves in when it lands. Until then the visible value
        // is only the declared par, so challenge caps must wait (fix round 1).
        _uiState.value =
            applied.toUiState(levelId = applied.levelId, levelNumber = levelNumber, physicsEngine = physicsEngine)
                .copy(
                    optimalMoves = applied.declaredMaxMoves,
                    solverCompleted = false,
                    maxTurns = maxTurns,
                )
        solverScope.launch {
            val optimal = levelSolver.solve(applied).optimalMoves
            // Guard: a newer load may have replaced the state while solving.
            if (initialState === applied) {
                _uiState.value =
                    _uiState.value.copy(optimalMoves = optimal, solverCompleted = true)
            }
        }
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
                // NO_UNDO is a rule of the run, not just a disabled button:
                // an Undo action from keyboard/accessibility/hold-repeat must
                // leave both state and history untouched.
                if (!current.allowUndo) return
                val restored = gameEngine.undo(current)
                currentState = restored
                moveHistory = moveHistory.dropLast(1)
                usedUndo = true
                analytics?.log(
                    AnalyticsEvents.UNDO_USED,
                    mapOf(
                        "level" to ui.levelId,
                        "move_number" to current.moveCount,
                    ),
                )
                _uiState.value =
                    restored.toUiStateForAction(ui)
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
                usedUndo = false
                // Restart also exits "What If?" mode — the stale solved
                // anchor must not linger into the fresh run.
                solvedState = null
                _uiState.value =
                    init.toUiStateForAction(ui)
                        .copy(
                            levelName = ui.levelName,
                            optimalMoves = ui.optimalMoves,
                            moveHistory = emptyList(),
                            hintLevel = 0,
                            hintText = null,
                            hintSolution = emptyList(),
                            highlightedBallId = null,
                            experimental = false,
                            maxTurns = maxTurns,
                        )
            }
            is GameAction.Resume -> {
                // Extra life (rewarded ad): restart from initial state without
                // resetting the Endless run counter. Same mechanics as Restart.
                val init = initialState ?: return
                currentState = init
                moveHistory = emptyList()
                usedUndo = false
                solvedState = null
                _uiState.value =
                    init.toUiStateForAction(ui)
                        .copy(
                            levelName = ui.levelName,
                            optimalMoves = ui.optimalMoves,
                            moveHistory = emptyList(),
                            hintLevel = 0,
                            hintText = null,
                            hintSolution = emptyList(),
                            highlightedBallId = null,
                            experimental = false,
                            maxTurns = maxTurns,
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
                    highlight = firstMovedBall(current, result.solution)
                    text = stringResolver.get(R.string.hint_ball_target)
                    solution = emptyList()
                }
                3 -> {
                    text = firstMoveLabel(result.solution.firstOrNull())
                    solution = emptyList()
                }
                else -> {
                    text = stringResolver.get(R.string.hint_full_solution)
                    solution = result.solution
                    highlight = null
                }
            }

            _uiState.value =
                _uiState.value.copy(
                    hintLevel = nextLevel,
                    hintText = text,
                    hintSolution = solution,
                    highlightedBallId = highlight,
                )
        }
    }

    private fun firstMovedBall(
        state: GameState,
        solution: List<Rotation>,
    ): String? {
        if (solution.isEmpty()) return null
        val before = state.objects.associate { it.id to it.position }
        val after =
            gameEngine.rotate(state, solution.first()).state.objects
                .associate { it.id to it.position }
        return after.entries
            .firstOrNull { (id, position) -> before[id] != position }
            ?.key
    }

    private fun firstMoveLabel(rotation: Rotation?): String =
        when (rotation) {
            Rotation.CLOCKWISE -> stringResolver.get(R.string.hint_first_clockwise)
            Rotation.COUNTER_CLOCKWISE -> stringResolver.get(R.string.hint_first_counter_clockwise)
            null -> stringResolver.get(R.string.hint_no_moves)
        }

    private fun applyRotation(
        current: GameState,
        rotation: Rotation,
        ui: GameUiState,
    ) {
        // Experiment/sandbox: the world keeps turning after victory.
        val experimenting = ui.experimental || sandbox
        if (current.status != GameStatus.PLAYING && !experimenting) return
        if (current.status == GameStatus.WON && !experimenting) return

        val result = gameEngine.rotate(current, rotation)
        var state = result.state

        // Track rotation interaction
        analytics?.log(
            AnalyticsEvents.ROTATION,
            mapOf(
                "direction" to if (rotation == Rotation.CLOCKWISE) "cw" else "ccw",
                "level" to ui.levelId,
                "move_number" to (current.moveCount + 1),
            ),
        )
        // Mirror is applied inside GameEngine.rotate via state.mirrorMode —
        // nothing extra needed here; solver/preview/undo share the rule.

        // Experiment/sandbox: falls snap back instead of ending the run.
        if (experimenting && state.status == GameStatus.FAILED) {
            val anchor = solvedState ?: initialState ?: return
            currentState = anchor
            moveHistory = if (sandbox) emptyList() else moveHistory
            _uiState.value =
                anchor.toUiStateForAction(ui)
                    .copy(
                        optimalMoves = ui.optimalMoves,
                        moveHistory = moveHistory,
                        status = GameStatus.PLAYING,
                        experimental = ui.experimental,
                        maxTurns = maxTurns,
                    )
            return
        }

        // Sandbox never transitions to WON — it is a physics toy.
        if (sandbox && state.status == GameStatus.WON) {
            state = state.copy(status = GameStatus.PLAYING)
        }

        currentState = state
        moveHistory = moveHistory + rotation

        // Track newly collected coins
        val newlyCollected = state.collectedCoins - current.collectedCoins
        if (newlyCollected.isNotEmpty()) {
            analytics?.log(
                AnalyticsEvents.COIN_COLLECTED,
                mapOf(
                    "level" to ui.levelId,
                    "total_collected" to state.collectedCoins.size,
                    "remaining" to (ui.totalCoins - state.collectedCoins.size),
                ),
            )
        }

        val newUi =
            state.toUiStateForAction(ui)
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
                )

        when {
            sandbox -> _uiState.value = newUi

            state.status == GameStatus.WON && ui.experimental -> {
                // Experiment win: solvedState stays anchored; no re-recording.
                solvedState = state
                _uiState.value = newUi.copy(earnedStars = ui.earnedStars)
            }

            // Challenge: turn limit is a hard cap — exceeding it fails even
            // when the last move solved the board.  Skipped during free-play
            // experiments.  The failure is written into the engine state so
            // rotations actually stop and undo can still rewind the move.
            maxTurns > 0 && state.moveCount > maxTurns && !ui.experimental -> {
                currentState = state.copy(status = GameStatus.FAILED)
                _uiState.value = newUi.copy(status = GameStatus.FAILED)
            }

            state.status == GameStatus.WON -> {
                val stars = calculateStars(state.moveCount, ui.optimalMoves)
                val elegance = calculateElegance(moveHistory)
                val totalCoins = state.board.tiles.count { it.type == com.littlebridge.turn.domain.model.TileType.COIN }
                val perfectRun =
                    !usedUndo && state.moveCount <= ui.optimalMoves &&
                        state.collectedCoins.size >= totalCoins
                solvedState = state
                _uiState.value =
                    newUi.copy(
                        earnedStars = stars,
                        eleganceStars = elegance,
                        collectedCoins = state.collectedCoins,
                        totalCoins = totalCoins,
                        isPerfectRun = perfectRun,
                    )
                // Only campaign levels record progress/stats — daily,
                // endless and custom wins must not pollute campaign totals.
                if (ui.levelId.matches(CAMPAIGN_LEVEL_ID)) {
                    recordWin(ui.levelId, state.moveCount, stars)
                }
            }

            else -> _uiState.value = newUi
        }

        // Track stuck state after the rotation settles
        if (state.status == GameStatus.PLAYING && physicsEngine.isStuck(state)) {
            analytics?.log(
                AnalyticsEvents.STUCK_DETECTED,
                mapOf(
                    "level" to ui.levelId,
                    "rotation" to state.rotation.name,
                    "move_number" to state.moveCount,
                ),
            )
        }
    }

    private fun recordWin(
        levelId: String,
        moves: Int,
        stars: Int,
    ) {
        val repo = progressRepository ?: return
        viewModelScope.launch {
            val previousBest = repo.getLevelProgress(levelId).first().bestMoves
            val isNewBest = moves < previousBest
            // Credit BEFORE marking the level complete: on first use the
            // ledger seeds previously completed levels as already credited,
            // so replaying them cannot farm lifetime coins (audit P2-7).
            repo.creditCoins(levelId, _uiState.value.collectedCoins)
            repo.saveLevelResult(levelId, moves, stars)
            if (isNewBest) {
                _uiState.value = _uiState.value.copy(isNewBest = true)
            }
        }
    }

    /**
     * Double the collected coins (rewarded ad reward).
     * Updates the UI state to show doubled coins. The actual coin count
     * is display-only — this doubles the [GameUiState.collectedCoins] size
     * for the win overlay display.
     */
    fun doubleReward() {
        val ui = _uiState.value
        if (ui.status != GameStatus.WON) return
        if (ui.coinsDoubled) return // idempotent
        val doubled = ui.collectedCoins.size * 2
        _uiState.value =
            ui.copy(
                coinsDoubled = true,
                coinsDisplay = doubled,
            )
        // Persist the extra coins through the same ledger: one bonus credit
        // per coin position, and only for campaign levels that record wins.
        val repo = progressRepository ?: return
        if (ui.collectedCoins.isNotEmpty() && ui.levelId.matches(CAMPAIGN_LEVEL_ID)) {
            viewModelScope.launch { repo.creditCoins(ui.levelId, ui.collectedCoins, bonus = true) }
        }
    }

    private fun calculateStars(
        moves: Int,
        optimal: Int,
    ): Int {
        if (optimal < 0) return 1
        return when {
            moves <= optimal -> 3
            moves <= optimal + 2 -> 2
            else -> 1
        }
    }

    /**
     * Elegance axis (doc #7): fewer rotation-direction changes = more elegant.
     * 3 stars = 0 changes (all same direction), 2 = ≤1 change, else 1.
     */
    private fun calculateElegance(history: List<Rotation>): Int {
        if (history.size <= 1) return 3
        var changes = 0
        for (i in 1 until history.size) {
            if (history[i] != history[i - 1]) changes++
        }
        return when {
            changes == 0 -> 3
            changes <= 1 -> 2
            else -> 1
        }
    }

    /**
     * Action rebuilds (rotate/undo/restart/resume/sandbox) must not reset the
     * solver-derived metadata: the cap effect is keyed on [GameUiState.solverCompleted].
     */
    private fun GameState.toUiStateForAction(ui: GameUiState): GameUiState =
        toUiState(ui.levelId, ui.levelNumber, physicsEngine)
            .copy(
                solverCompleted = ui.solverCompleted,
                maxTurns = ui.maxTurns,
            )

    private companion object {
        val CAMPAIGN_LEVEL_ID = Regex("level_\\d+")
    }
}

private fun GameState.toUiState(
    levelId: String,
    levelNumber: Int,
    physicsEngine: PhysicsEngine,
): GameUiState =
    GameUiState(
        board = board,
        objects = objects,
        targets = targets,
        rotation = rotation,
        moveCount = moveCount,
        status = status,
        levelId = levelId,
        levelNumber = levelNumber,
        isUndoAvailable = history.isNotEmpty() && allowUndo,
        allowUndo = allowUndo,
        declaredMaxMoves = declaredMaxMoves,
        collectedCoins = collectedCoins,
        totalCoins = board.tiles.count { it.type == com.littlebridge.turn.domain.model.TileType.COIN },
        // Stuck only matters while actively playing; skip the full ball-path
        // simulation on WON/FAILED states (perf task 1.7/1.8).
        isStuck = if (status == GameStatus.PLAYING) physicsEngine.isStuck(this) else false,
        bouncePaths = bouncePaths,
        physicsMode = physicsMode,
        doomedPositions = doomedPositions,
        trajectoryPaths =
            trajectoryPaths.mapValues { (_, cells) -> compressTrajectory(cells, portalCells) },
    )

/**
 * Portal cells are waypoints even when a hop lines up with the incoming
 * slide: two adjacent portals produce the same direction vector as an
 * ordinary step, so corner detection alone would erase the hop.
 */
private val GameState.portalCells: Set<Position>
    get() =
        board.tiles
            .filter { it.type == com.littlebridge.turn.domain.model.TileType.PORTAL }
            .map { it.position }
            .toSet()

/**
 * Reduce a per-cell trajectory to its turn-points: the cells where travel
 * direction changes, plus the final cell. A straight slide compresses to
 * [end]; an ice turn to [corner, end]; portal cells are always kept so a
 * teleport stays visible even when it is aligned with the slide. These
 * become the renderer's waypoint list.
 */
internal fun compressTrajectory(
    cells: List<Position>,
    portalCells: Set<Position> = emptySet(),
): List<Position> {
    if (cells.size <= 1) return cells
    val out = ArrayList<Position>(cells.size / 2 + 1)
    for (i in 1 until cells.size) {
        val isLast = i == cells.size - 1
        val dx = cells[i].column - cells[i - 1].column
        val dy = cells[i].row - cells[i - 1].row
        val ndx = if (isLast) 0 else cells[i + 1].column - cells[i].column
        val ndy = if (isLast) 0 else cells[i + 1].row - cells[i].row
        val isPortalHop = cells[i] in portalCells || cells[i - 1] in portalCells
        if (isLast || isPortalHop || ndx != dx || ndy != dy) out += cells[i]
    }
    return out
}
