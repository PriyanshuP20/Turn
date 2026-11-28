package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Level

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
        )

    /** Re-apply a persisted payload after process death. */
    fun restore(snapshot: PendingGameSnapshot) {
        level = snapshot.level
        challenge = snapshot.challenge
        endlessDifficulty = snapshot.endlessDifficulty
        seedCode = snapshot.seedCode
        sandbox = snapshot.sandbox
        stackedChallenges = snapshot.stackedChallenges
        gameState = snapshot.gameState
        // A saved run is authoritative: a restored challenge must keep the
        // exact rules it was started with, even if the launch payload changed.
        mirror = snapshot.gameState?.mirrorMode ?: snapshot.mirror
        fragile = snapshot.gameState?.fragileMode ?: snapshot.fragile
        allowUndo = snapshot.gameState?.allowUndo ?: snapshot.allowUndo
        maxTurns = snapshot.gameState?.maxTurns?.takeIf { it > 0 } ?: snapshot.maxTurns
        restoredMaxTurns = snapshot.gameState?.maxTurns?.takeIf { it > 0 } ?: snapshot.restoredMaxTurns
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
    }
}

/** Immutable copy of the [PendingGame] payload, persistable to DataStore. */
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
)
