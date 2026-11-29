package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.Serializable
import java.util.UUID

/** Challenge modifiers (docs: "Challenge Mode" + experimental ideas). */
enum class Challenge(
    val label: String,
    val description: String,
) {
    NO_UNDO("NO UNDO", "🚫 ↶ — no undoing your turns"),
    MAX_TURNS("LIMITED TURNS", "Solve within the optimal turn count + 2"),
    BLIND("BLIND ROTATION", "The board hides itself after every turn"),
    MIRROR("MIRROR", "🪞 The world reflects after every rotation"),
    HIDDEN_WALLS("HIDDEN WALLS", "Walls reveal themselves only sideways"),
    FOG("FOG OF WAR", "👁️ Only the space around your balls is lit"),
    MEMORY("MEMORY", "🧠 The board shows itself only while settling"),
    FRAGILE("FRAGILE", "🔮 A ball that hits a wall twice shatters the run"),
}

/**
 * Identity of one generated run (FX-65). Generated levels reuse constant ids
 * (`daily`, `endless`, `sandbox`), so `levelId` alone cannot distinguish a
 * fresh puzzle from a snapshot saved by an earlier session. The seed, the
 * game-screen session and the wall-clock start time together make every run
 * unique; a saved state is only applied when all three still match.
 */
@Serializable
data class RunIdentity(
    val seed: String? = null,
    val session: String = "",
    val startedAt: Long = 0L,
) {
    /** Stable string form for persistence and equality checks. */
    val key: String get() = "$seed|$session|$startedAt"

    companion object {
        fun new(seed: String? = null): RunIdentity =
            RunIdentity(seed = seed, session = UUID.randomUUID().toString(), startedAt = System.currentTimeMillis())
    }
}

/**
 * The single immutable source of truth for a run's rules (FX-68).
 *
 * The ViewModel receives this once from `loadLevel`; it is never mutated by
 * composition. `maxTurnsEnabled` marks the MAX_TURNS challenge so the cap can
 * be armed from the real solver optimum instead of the declared par.
 */
data class RunRules(
    val mirror: Boolean = false,
    val fragile: Boolean = false,
    val allowUndo: Boolean = true,
    val maxTurns: Int = -1,
    val maxTurnsEnabled: Boolean = false,
    val sandbox: Boolean = false,
    val challenges: List<Challenge> = emptyList(),
)

/** Everything a game screen needs to load one run, captured at launch time. */
data class GameLaunch(
    val level: Level?,
    val runIdentity: RunIdentity,
    val rules: RunRules,
    val seedCode: String?,
    val endlessDifficulty: Int,
    val endlessSolvedThisRun: Int,
)

/**
 * Carries generated levels (daily / endless / custom) and challenge
 * modifiers into the game screen. Navigation arguments cannot pass
 * objects, so the launching screen parks the payload here.
 *
 * The payload is also snapshotted into [PendingGameStore] on game load so
 * a process-death restore can rebuild it (task 1.9). See [snapshot] /
 * [restore].
 *
 * Task 6.4: [stackedChallenges] supports multiple simultaneous modifiers
 * in endless mode. [challenge] remains the primary (first) modifier for
 * backward compatibility with daily/custom levels.
 */
object PendingGame {
    var level: Level? = null
    var challenge: Challenge? = null
    var endlessDifficulty: Int = 0

    /** Seed of the current endless/daily puzzle, shown + shareable. */
    var seedCode: String? = null

    /** Sandbox/LAB free-play: no win/fail transitions, no recording. */
    var sandbox: Boolean = false

    /** Stacked challenge modifiers (task 6.4): all active simultaneously. */
    var stackedChallenges: List<Challenge> = emptyList()

    /** In-progress run (Task 9): restored instead of a fresh level after death. */
    var gameState: PersistedGameState? = null

    /** Resolved challenge rules — captured at launch and after every restore. */
    var mirror: Boolean = false
    var fragile: Boolean = false
    var allowUndo: Boolean = true

    /** Cached cap computed after a fresh solver result (GameScreen-owned). */
    var maxTurns: Int = -1

    /**
     * Cap restored from a saved run. Only this value is authoritative before
     * the solver completes — a cached [maxTurns] from a previous launch is not.
     */
    var restoredMaxTurns: Int = -1

    /** FX-65: unique identity of the run currently in flight. */
    var runIdentity: RunIdentity? = null

    /** FX-74: the endless run counter must survive process death. */
    var endlessSolvedThisRun: Int = 0

    /**
     * Give the current generated puzzle a new identity. Launching screens
     * reset this singleton, so every fresh launch gets a fresh run id and a
     * stale DataStore snapshot can never be overlaid onto it.
     */
    fun startRun(seed: String? = seedCode) {
        runIdentity = RunIdentity.new(seed)
    }

    /**
     * Prepare rules for a newly launched level in one place. Assignments are
     * idempotent — repeated composition/emission cannot erode `allowUndo`.
     */
    fun prepareRules(
        challenges: Collection<Challenge>,
        levelAllowUndo: Boolean,
        sandboxEnabled: Boolean,
    ) {
        mirror = Challenge.MIRROR in challenges
        fragile = Challenge.FRAGILE in challenges
        allowUndo = levelAllowUndo && Challenge.NO_UNDO !in challenges
        sandbox = sandboxEnabled
        maxTurns = -1
        restoredMaxTurns = -1
    }

    /** Rules restored from a saved run remain authoritative for that run. */
    fun applyRestoredRules(
        saved: PersistedGameState,
        levelAllowUndo: Boolean,
    ) {
        mirror = saved.mirrorMode
        fragile = saved.fragileMode
        allowUndo = saved.allowUndo && levelAllowUndo
        maxTurns = saved.maxTurns
        restoredMaxTurns = saved.maxTurns
        sandbox = saved.sandbox
    }

    /** Immutable rule set for the current launch. */
    fun rules(): RunRules {
        val active = activeChallenges()
        return RunRules(
            mirror = mirror,
            fragile = fragile,
            allowUndo = allowUndo,
            maxTurns = maxTurns,
            maxTurnsEnabled = Challenge.MAX_TURNS in active,
            sandbox = sandbox,
            challenges = active,
        )
    }

    /** FX-65: whether a persisted run belongs to the current launch. */
    fun isCurrentRun(
        state: PersistedGameState,
        levelId: String,
    ): Boolean =
        state.levelId == levelId &&
            state.runIdentity != null &&
            state.runIdentity == runIdentity

    /**
     * Consume the challenge when advancing to the next campaign level: a
     * modifier validated for one board must not silently leak into another.
     */
    fun consumeChallenge() {
        challenge = null
        stackedChallenges = emptyList()
        mirror = false
        fragile = false
        allowUndo = true
        maxTurns = -1
        restoredMaxTurns = -1
        sandbox = false
    }

    fun snapshot(): PendingGameSnapshot =
        PendingGameSnapshot(
            level = level,
            challenge = challenge,
            endlessDifficulty = endlessDifficulty,
            seedCode = seedCode,
            sandbox = sandbox,
            stackedChallenges = stackedChallenges,
            gameState = gameState,
            mirror = mirror,
            fragile = fragile,
            allowUndo = allowUndo,
            maxTurns = maxTurns,
            restoredMaxTurns = restoredMaxTurns,
            runIdentity = runIdentity,
            endlessSolvedThisRun = endlessSolvedThisRun,
        )

    /** Re-apply a persisted payload after process death. */
    fun restore(snapshot: PendingGameSnapshot) {
        level = snapshot.level
        challenge = snapshot.challenge
        endlessDifficulty = snapshot.endlessDifficulty
        seedCode = snapshot.seedCode
        sandbox = snapshot.sandbox
        stackedChallenges = snapshot.stackedChallenges
        runIdentity = snapshot.runIdentity
        endlessSolvedThisRun = snapshot.endlessSolvedThisRun
        // A saved run is authoritative only when its identity still matches
        // the payload. A stale snapshot is dropped instead of being applied
        // to a freshly generated board (FX-65).
        val saved =
            snapshot.gameState?.takeIf { state ->
                state.runIdentity == null ||
                    snapshot.runIdentity == null ||
                    state.runIdentity == snapshot.runIdentity
            }
        gameState = saved
        mirror = saved?.mirrorMode ?: snapshot.mirror
        fragile = saved?.fragileMode ?: snapshot.fragile
        allowUndo = saved?.allowUndo ?: snapshot.allowUndo
        maxTurns = saved?.maxTurns?.takeIf { it > 0 } ?: snapshot.maxTurns
        restoredMaxTurns = saved?.maxTurns?.takeIf { it > 0 } ?: snapshot.restoredMaxTurns
    }

    /**
     * Clear every field. Call before parking a new payload so modifiers from
     * a previous session (sandbox flag, challenge picks) cannot leak into an
     * unrelated level launch.
     */
    fun reset() {
        level = null
        challenge = null
        endlessDifficulty = 0
        seedCode = null
        sandbox = false
        stackedChallenges = emptyList()
        gameState = null
        mirror = false
        fragile = false
        allowUndo = true
        maxTurns = -1
        restoredMaxTurns = -1
        runIdentity = null
        endlessSolvedThisRun = 0
    }
}

/** Immutable copy of the [PendingGame] payload, persistable to DataStore. */
@Suppress("LongParameterList")
data class PendingGameSnapshot(
    val level: Level?,
    val challenge: Challenge?,
    val endlessDifficulty: Int,
    val seedCode: String?,
    val sandbox: Boolean,
    val stackedChallenges: List<Challenge> = emptyList(),
    /** In-progress run — rotation, history, coins and counters (Task 9). */
    val gameState: PersistedGameState? = null,
    /** Challenge rules carried alongside the payload (FX-23). */
    val mirror: Boolean = false,
    val fragile: Boolean = false,
    val allowUndo: Boolean = true,
    val maxTurns: Int = -1,
    val restoredMaxTurns: Int = -1,
    /** FX-65: identity of this exact generated run. */
    val runIdentity: RunIdentity? = null,
    /** FX-74: endless difficulty stack position, persisted across death. */
    val endlessSolvedThisRun: Int = 0,
)
