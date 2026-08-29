package com.littlebridge.turn.presentation.stats

/*
 * Pure derivation rules behind the "Your Journey" screen (task 6.8). Kept
 * free of Android/Compose so the whole gamification layer is unit-testable:
 * the rank ladder, thinking style and daily insight are deterministic given
 * the same facts.
 */

/** The player's current title on the journey ladder. */
data class JourneyRank(
    val emoji: String,
    val title: String,
    val subtitle: String,
)

/**
 * Rank thresholds are driven by levels solved (the core journey metric),
 * with stars/streak never able to demote a player below their level band.
 */
fun journeyRank(levelsSolved: Int): JourneyRank =
    when {
        levelsSolved <= 0 -> JourneyRank("🌱", "FIRST STEPS", "Every world starts with one turn.")
        levelsSolved < 6 -> JourneyRank("🧭", "EXPLORER", "You wander, you wonder, you win.")
        levelsSolved < 13 -> JourneyRank("🗺️", "PATHFINDER", "The map is starting to trust you.")
        levelsSolved < 23 -> JourneyRank("🌀", "WORLD BENDER", "Gravity asks you for directions.")
        levelsSolved < 35 -> JourneyRank("⚙️", "TURN MACHINE", "Precision is your love language.")
        levelsSolved < 50 -> JourneyRank("👑", "CONVERGENCE ROYAL", "Worlds complete themselves out of respect.")
        else -> JourneyRank("🌌", "VOID TOUCHED", "The abyss watches back. It's impressed.")
    }

/** Playful thinking-style persona (doc: "Thinking Style"). */
data class ThinkingStyle(val emoji: String, val title: String, val subtitle: String)

fun thinkingStyle(
    levelsSolved: Int,
    perfectRate: Int,
    clockwise: Int,
    counterClockwise: Int,
    streak: Int,
): ThinkingStyle =
    when {
        levelsSolved <= 0 -> ThinkingStyle("🌱", "THE NEWCOMER", "Every world starts with one turn.")
        perfectRate >= 60 -> ThinkingStyle("🧠", "THE PLANNER", "You usually think several rotations ahead.")
        counterClockwise > clockwise * 2 -> ThinkingStyle("🌀", "THE REBEL", "You take the road less rotated.")
        clockwise > counterClockwise * 2 -> ThinkingStyle("⚙️", "THE MACHINE", "Clockwise efficiency, always.")
        streak >= 7 -> ThinkingStyle("🔥", "THE DEVOTED", "Seven sunrises, seven solves — and counting.")
        perfectRate in 1..29 -> ThinkingStyle("🧭", "THE EXPLORER", "You wander, you wonder, you win.")
        else -> ThinkingStyle("🔄", "THE TURNER", "Balanced, steady, unstoppable.")
    }

/** Clockwise share of all rotations, or null with no data yet. */
fun rotationBalancePct(
    clockwise: Int,
    counterClockwise: Int,
): Int? {
    val total = clockwise + counterClockwise
    return if (total > 0) clockwise * 100 / total else null
}

/** Mean turns per solved level, or null with no solves yet. */
fun averageTurns(
    totalTurns: Int,
    levelsSolved: Int,
): Int? = if (levelsSolved > 0) totalTurns / levelsSolved else null

/** The facts an insight line may cite. */
data class InsightFacts(
    val totalTurns: Int,
    val perfectRate: Int,
    val streak: Int,
    val endlessBest: Int,
    val levelsSolved: Int,
    val unlockedAchievements: Int,
)

/**
 * One sassy, factual observation chosen deterministically by [daySeed] so
 * the line changes daily but never flickers mid-session.
 */
fun journeyInsight(
    facts: InsightFacts,
    daySeed: Int,
): String {
    val pool =
        buildList {
            if (facts.levelsSolved <= 0) {
                add("One turn is all it takes to begin.")
            } else {
                if (facts.totalTurns >= 1000) {
                    add("You've spun the world ${facts.totalTurns} times. Dizzy yet?")
                }
                if (facts.streak >= 7) {
                    add("A ${facts.streak}-day streak. The sun rises with you.")
                }
                if (facts.perfectRate >= 60 && facts.levelsSolved >= 5) {
                    add("${facts.perfectRate}% flawless — the void is taking notes.")
                }
                if (facts.endlessBest >= 5) {
                    add("Endless marathon record: ${facts.endlessBest} solves in one run.")
                }
                if (facts.unlockedAchievements >= 10) {
                    add("${facts.unlockedAchievements} achievements hum quietly in your trophy case.")
                }
                add("Every rotation teaches the world something new.")
            }
        }
    val index = ((daySeed % pool.size) + pool.size) % pool.size
    return pool[index]
}
