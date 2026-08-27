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
    FRAGILE("FRAGILE", "🔮 Any ball hitting a wall shatters the run"),
}

/**
 * Carries generated levels (daily / endless / custom) and challenge
 * modifiers into the game screen. Navigation arguments cannot pass
 * objects, so the launching screen parks the payload here.
 */
object PendingGame {
    var level: Level? = null
    var challenge: Challenge? = null
    var endlessDifficulty: Int = 0

    /** Seed of the current endless/daily puzzle, shown + shareable. */
    var seedCode: String? = null

    /** Sandbox/LAB free-play: no win/fail transitions, no recording. */
    var sandbox: Boolean = false
}
