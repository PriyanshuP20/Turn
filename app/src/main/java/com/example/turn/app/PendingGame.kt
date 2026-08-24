package com.example.turn.app

import com.example.turn.domain.model.Level

/** Challenge modifiers (doc: "Challenge Mode"). */
enum class Challenge(
    val label: String,
    val description: String,
) {
    NO_UNDO("NO UNDO", "🚫 ↶ — no undoing your turns"),
    MAX_TURNS("LIMITED TURNS", "Solve within the optimal turn count + 2"),
    BLIND("BLIND ROTATION", "The board hides itself after every turn"),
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
}
