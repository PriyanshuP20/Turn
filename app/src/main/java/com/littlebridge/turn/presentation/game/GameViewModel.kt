package com.littlebridge.turn.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.app.RunRules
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GameAction {
    data object RotateClockwise : GameAction

    data object RotateCounterClockwise : GameAction

    data object Undo : GameAction

    data object Restart : GameAction

    /** Resume from a failed state (rewarded ad extra life) — same as Restart
     *  but semantically distinct for analytics and Endless run tracking. */
    data object Resume : GameAction

    /** FX-66: enter non-recording playback (Show optimal / Watch replay). */
    data object StartPlayback : GameAction

    /** FX-66: leave playback without emitting a result event. */
    data object EndPlayback : GameAction

    /** A rotation driven by playback — never recorded, never scored. */
    data class PlaybackRotation(
        val clockwise: Boolean,
    ) : GameAction
}

class GameViewModel(
    // Widen only the state touched by the internal extension functions in
    // GameViewModelSupport.kt; everything else stays private to the class.
    internal val progressRepository: ProgressRepository? = null,
    internal val analytics: Analytics? = null,
    internal val stringResolver: StringResolver,
    internal val levelSolver: LevelSolver = LevelSolver(),
    /** Dispatcher for solver work — BFS never runs on the main thread.
     *  Tests inject Unconfined so solves complete inline and assertions
     *  stay synchronous. */
    solverDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    internal val solverScope = CoroutineScope(SupervisorJob() + solverDispatcher)
    internal val mutableUiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = mutableUiState.asStateFlow()

    internal val gameEngine = GameEngine()

    /** Shared engine (perf task 1.7) — was previously constructed per state emission. */
    internal val physicsEngine = PhysicsEngine()
    internal var currentState: GameState? = null

    /**
     * FX-73: the pristine start-of-level board. Restart, optimal solution and
     * hints this anchor is derived from always use this — never the mid-run
     * state restored from disk.
     */
    internal var initialState: GameState? = null

    /** All applied rotations — the replay log (free turns included). */
    internal var moveHistory: List<Rotation> = emptyList()

    /** Only rotations that counted as moves — the elegance rating input. */
    internal var countedHistory: List<Rotation> = emptyList()

    /** moveHistory size after each counted move — lets Undo drop trailing free turns. */
    internal var logLengthsAtMove: List<Int> = emptyList()

    /** Pre-experiment logs, restored on endExperiment/failed experiment. */
    internal var experimentLogs: Pair<List<Rotation>, List<Rotation>>? = null
    internal var usedUndo: Boolean = false
    internal var maxTurns: Int = -1
    internal var sandbox: Boolean = false

    // Null means "not configured yet" — loadLevel inherits the level's rules.
    // Once a challenge setter runs, its value is authoritative for every load.
    private var fragile: Boolean? = null
    private var mirror: Boolean? = null
    private var allowUndo: Boolean? = null
    internal var solvedState: GameState? = null

    /** FX-69: a load generation token replaces the old anchor identity guard. */
    private var loadGeneration: Int = 0

    /** FX-66: playback drives the renderer through the engine but records nothing. */
    internal var playback: Boolean = false
    internal var eventSequence: Long = 0L

    override fun onCleared() {
        solverScope.cancel()
        super.onCleared()
    }

    /** Challenge: fail the level once more than [max] turns are used. */
    fun setMaxTurns(max: Int) {
        maxTurns = max
        // Publish immediately so cap-resolution effects see the armed value
        // even before the next action rebuilds the UI state (fix round 2).
        mutableUiState.update { it.copy(maxTurns = max) }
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
        experimentLogs = moveHistory to countedHistory
        // The engine state must also be PLAYING — rotate() is a no-op on
        // WON states, so without this every experiment turn does nothing.
        // History is cleared too: undo inside an experiment must not pop
        // a pre-win snapshot while the UI shows the experiment bar.
        currentState = current.copy(status = GameStatus.PLAYING, history = emptyList())
        mutableUiState.update {
            it.copy(
                status = GameStatus.PLAYING,
                experimental = true,
                isUndoAvailable = false,
            )
        }
    }

    /**
     * FX-67: returning from an experiment restores the *whole* solved state
     * and must not emit a new result event (no repeated bookkeeping).
     */
    fun endExperiment() {
        val solved = solvedState ?: return
        currentState = solved
        experimentLogs?.let { (all, counted) ->
            moveHistory = all
            countedHistory = counted
        }
        experimentLogs = null
        val ui = mutableUiState.value
        mutableUiState.value =
            solved
                .toUiStateForAction(ui, physicsEngine)
                .copy(
                    levelName = ui.levelName,
                    earnedStars = ui.earnedStars,
                    eleganceStars = ui.eleganceStars,
                    isNewBest = ui.isNewBest,
                    isPerfectRun = ui.isPerfectRun,
                    collectedCoins = ui.collectedCoins,
                    totalCoins = ui.totalCoins,
                    coinsDoubled = ui.coinsDoubled,
                    coinsDisplay = ui.coinsDisplay,
                    experimental = false,
                    resultEvent = ui.resultEvent,
                    maxTurns = maxTurns,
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

    /**
     * @param state current (possibly restored) run state.
     * @param startState pristine level-start board; when supplied, restart /
     *   optimal / hints are anchored to it instead of the resume point (FX-73).
     * @param rules the one immutable rule source for this run (FX-68).
     */
    fun loadLevel(
        levelNumber: Int,
        state: GameState,
        rules: RunRules? = null,
        startState: GameState? = null,
    ) {
        // The immutable launch rule source is applied once, at load time.
        if (rules != null) {
            mirror = rules.mirror
            fragile = rules.fragile
            allowUndo = rules.allowUndo
            sandbox = rules.sandbox
            maxTurns = rules.maxTurns
        }
        val isSandbox = rules?.sandbox ?: sandbox
        val pristine = (startState ?: state).withRules(rules).normalizeStart(isSandbox)
        // A restored mid-run state is applied verbatim: its status, history
        // and move count describe the saved run, not a fresh start.
        val applied =
            if (startState == null) {
                state.withRules(rules).normalizeStart(isSandbox)
            } else {
                state.withRules(rules)
            }
        initialState = pristine
        currentState = applied
        moveHistory = emptyList()
        countedHistory = emptyList()
        logLengthsAtMove = emptyList()
        usedUndo = false
        solvedState = null
        playback = false

        // Show the level immediately — the solver runs off the main thread
        // (BFS over settle steps can take tens of ms on complex boards) and
        // patches optimalMoves in when it lands. Until then the visible value
        // is only the declared par, so challenge caps must wait (fix round 1).
        mutableUiState.value =
            applied
                .toUiState(levelId = applied.levelId, levelNumber = levelNumber, physicsEngine = physicsEngine)
                .copy(
                    optimalMoves = applied.declaredMaxMoves,
                    solverCompleted = false,
                    maxTurns = maxTurns,
                    playback = false,
                    resultEvent = null,
                )
        launchSolver(pristine, rules)
    }

    /** Rules live on GameState so engine/solver/preview/undo agree. */
    private fun GameState.withRules(rules: RunRules?): GameState =
        if (rules != null) {
            copy(
                mirrorMode = rules.mirror,
                fragileMode = rules.fragile,
                allowUndo = rules.allowUndo,
            )
        } else {
            copy(
                mirrorMode = mirror ?: mirrorMode,
                fragileMode = fragile ?: fragileMode,
                allowUndo = allowUndo ?: allowUndo,
            )
        }

    /**
     * A board that starts on its targets is already won. Normalize it at
     * load with zero moves — without recording campaign progress (a load
     * is not a win event). FX-75: sandbox/LAB stays PLAYING.
     */
    private fun GameState.normalizeStart(isSandbox: Boolean): GameState =
        if (!isSandbox &&
            status == GameStatus.PLAYING &&
            targets.isNotEmpty() &&
            gameEngine.isSolved(this)
        ) {
            copy(status = GameStatus.WON)
        } else {
            this
        }

    /** Solver metadata (FX-69) is published through a generation token. */
    private fun launchSolver(
        pristine: GameState,
        rules: RunRules?,
    ) {
        val generation = ++loadGeneration
        solverScope.launch {
            val result = levelSolver.solve(pristine)
            // The solver counts rotation *actions*, the engine counts only
            // rotations that move a ball. Replay the solution once to align
            // optimalMoves with the player's move counter (D6 / FX-69).
            val counted = countedMoves(result.solution, pristine, gameEngine).takeIf { it > 0 } ?: result.optimalMoves
            if (loadGeneration != generation) return@launch
            if (rules?.maxTurnsEnabled == true && maxTurns <= 0) {
                maxTurns = counted + 2
            }
            val armedCap = if (maxTurns > 0) maxTurns else -1
            mutableUiState.update { ui ->
                if (loadGeneration != generation) {
                    ui
                } else {
                    ui.copy(optimalMoves = counted, solverCompleted = true, maxTurns = armedCap)
                }
            }
        }
    }

    fun setLoadError(message: String) {
        if (currentState == null) {
            mutableUiState.value = GameUiState(loadError = message)
        }
    }

    fun onAction(action: GameAction) {
        val current = currentState ?: return
        val ui = mutableUiState.value

        if (handlePlaybackAction(action)) return
        if (handleRotationAction(action, current, ui)) return
        handleHistoryAction(action, current, ui)
    }

    /** Playback/challenge setters: never score or emit a result event. */
    private fun handlePlaybackAction(action: GameAction): Boolean {
        when (action) {
            is GameAction.StartPlayback -> {
                playback = true
                mutableUiState.update {
                    it.copy(
                        playback = true,
                        resultEvent = null,
                        hintLevel = 0,
                        hintText = null,
                        hintSolution = emptyList(),
                        highlightedBallId = null,
                    )
                }
            }

            is GameAction.EndPlayback -> {
                playback = false
                mutableUiState.update { it.copy(playback = false) }
            }

            else -> {
                return false
            }
        }
        return true
    }

    /** Player and playback rotations share one engine path. */
    private fun handleRotationAction(
        action: GameAction,
        current: GameState,
        ui: GameUiState,
    ): Boolean {
        val rotation =
            when (action) {
                is GameAction.RotateClockwise -> {
                    Rotation.CLOCKWISE
                }

                is GameAction.RotateCounterClockwise -> {
                    Rotation.COUNTER_CLOCKWISE
                }

                is GameAction.PlaybackRotation -> {
                    if (action.clockwise) Rotation.CLOCKWISE else Rotation.COUNTER_CLOCKWISE
                }

                else -> {
                    return false
                }
            }
        applyRotation(current, rotation, ui)
        return true
    }

    /** Undo, Restart and the extra-life Resume share the history anchors. */
    private fun handleHistoryAction(
        action: GameAction,
        current: GameState,
        ui: GameUiState,
    ) {
        when (action) {
            is GameAction.Undo -> {
                // NO_UNDO is a rule of the run, not just a disabled button:
                // an Undo action from keyboard/accessibility/hold-repeat must
                // leave both state and history untouched.
                if (!current.allowUndo) return
                val restored = gameEngine.undo(current)
                currentState = restored
                if (logLengthsAtMove.isNotEmpty()) {
                    // Undo rewinds a counted move; any free rotations made after
                    // it are gone too, so truncate the replay log to the length
                    // it had immediately after that counted move.
                    val targetLength = (logLengthsAtMove.last() - 1).coerceAtLeast(0)
                    moveHistory = moveHistory.take(targetLength)
                    countedHistory = countedHistory.dropLast(1)
                    logLengthsAtMove = logLengthsAtMove.dropLast(1)
                }
                usedUndo = true
                if (!playback) {
                    analytics?.log(
                        AnalyticsEvents.UNDO_USED,
                        mapOf(
                            "level" to ui.levelId,
                            "move_number" to current.moveCount,
                        ),
                    )
                }
                mutableUiState.value =
                    restored
                        .toUiStateForAction(ui, physicsEngine)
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
                            playback = ui.playback,
                            resultEvent = null,
                        )
            }

            // Resume is the rewarded-ad extra life: same mechanics as Restart
            // without resetting the external Endless run counter.
            is GameAction.Restart, is GameAction.Resume -> {
                val init = initialState ?: return
                currentState = init
                moveHistory = emptyList()
                countedHistory = emptyList()
                logLengthsAtMove = emptyList()
                usedUndo = false
                // Restart also exits "What If?" mode — the stale solved
                // anchor must not linger into the fresh run.
                solvedState = null
                mutableUiState.value =
                    init
                        .toUiStateForAction(ui, physicsEngine)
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
                            playback = ui.playback,
                            resultEvent = null,
                        )
            }

            else -> {
                Unit
            }
        }
    }

    /**
     * Progressive hints (doc: "Hint System"): each press reveals more,
     * computed fresh from the current position so it is always accurate.
     * 1 nudge -> 2 highlight ball -> 3 first move -> 4 full solution.
     * The sequence itself lives in GameViewModelSupport.kt.
     */
    fun onHint() = onHintInternal()

    /**
     * Double the collected coins (rewarded ad reward).
     * Updates the UI state to show doubled coins. The actual coin count
     * is display-only — this doubles the [GameUiState.collectedCoins] size
     * for the win overlay display.
     */
    fun doubleReward() {
        val ui = mutableUiState.value
        if (ui.status != GameStatus.WON) return
        if (ui.coinsDoubled) return // idempotent
        val doubled = ui.collectedCoins.size * 2
        mutableUiState.value =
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
}

internal fun GameState.toUiState(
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
