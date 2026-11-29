package com.littlebridge.turn.presentation.stats

import androidx.annotation.StringRes
import com.littlebridge.turn.R

/*
 * Pure derivation rules behind the "Your Journey" screen (task 6.8). Kept
 * free of Android/Compose so the whole gamification layer is unit-testable:
 * the rank ladder, thinking style and daily insight are deterministic given
 * the same facts.
 *
 * User-visible copy is carried as resource ids (+ format args), never as
 * English literals. Composables resolve them with `stringResource`, so the
 * same pure result renders correctly in every locale.
 */

/** The player's current title on the journey ladder. */
data class JourneyRank(
    val emoji: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
)

/**
 * Rank thresholds are driven by levels solved (the core journey metric),
 * with stars/streak never able to demote a player below their level band.
 */
fun journeyRank(levelsSolved: Int): JourneyRank =
    when {
        levelsSolved <= 0 -> {
            JourneyRank(
                "🌱",
                R.string.journey_stats_rank_first_steps_title,
                R.string.journey_stats_rank_first_steps_subtitle,
            )
        }

        levelsSolved < 6 -> {
            JourneyRank(
                "🧭",
                R.string.journey_stats_rank_explorer_title,
                R.string.journey_stats_rank_explorer_subtitle,
            )
        }

        levelsSolved < 13 -> {
            JourneyRank(
                "🗺️",
                R.string.journey_stats_rank_pathfinder_title,
                R.string.journey_stats_rank_pathfinder_subtitle,
            )
        }

        levelsSolved < 23 -> {
            JourneyRank(
                "🌀",
                R.string.journey_stats_rank_world_bender_title,
                R.string.journey_stats_rank_world_bender_subtitle,
            )
        }

        levelsSolved < 35 -> {
            JourneyRank(
                "⚙️",
                R.string.journey_stats_rank_turn_machine_title,
                R.string.journey_stats_rank_turn_machine_subtitle,
            )
        }

        levelsSolved < 50 -> {
            JourneyRank(
                "👑",
                R.string.journey_stats_rank_convergence_royal_title,
                R.string.journey_stats_rank_convergence_royal_subtitle,
            )
        }

        else -> {
            JourneyRank(
                "🌌",
                R.string.journey_stats_rank_void_touched_title,
                R.string.journey_stats_rank_void_touched_subtitle,
            )
        }
    }

/** Playful thinking-style persona (doc: "Thinking Style"). */
data class ThinkingStyle(
    val emoji: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
)

fun thinkingStyle(
    levelsSolved: Int,
    perfectRate: Int,
    clockwise: Int,
    counterClockwise: Int,
    streak: Int,
): ThinkingStyle =
    when {
        levelsSolved <= 0 -> {
            ThinkingStyle(
                "🌱",
                R.string.journey_stats_style_newcomer_title,
                R.string.journey_stats_style_newcomer_subtitle,
            )
        }

        perfectRate >= 60 -> {
            ThinkingStyle(
                "🧠",
                R.string.journey_stats_style_planner_title,
                R.string.journey_stats_style_planner_subtitle,
            )
        }

        counterClockwise > clockwise * 2 -> {
            ThinkingStyle(
                "🌀",
                R.string.journey_stats_style_rebel_title,
                R.string.journey_stats_style_rebel_subtitle,
            )
        }

        clockwise > counterClockwise * 2 -> {
            ThinkingStyle(
                "⚙️",
                R.string.journey_stats_style_machine_title,
                R.string.journey_stats_style_machine_subtitle,
            )
        }

        streak >= 7 -> {
            ThinkingStyle(
                "🔥",
                R.string.journey_stats_style_devoted_title,
                R.string.journey_stats_style_devoted_subtitle,
            )
        }

        perfectRate in 1..29 -> {
            ThinkingStyle(
                "🧭",
                R.string.journey_stats_style_explorer_title,
                R.string.journey_stats_style_explorer_subtitle,
            )
        }

        else -> {
            ThinkingStyle(
                "🔄",
                R.string.journey_stats_style_turner_title,
                R.string.journey_stats_style_turner_subtitle,
            )
        }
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
 * the line changes daily but never flickers mid-session. `args` are the
 * positional values consumed by the selected resource's `%1$d`-style
 * placeholders; composables format them with `stringResource`.
 */
data class JourneyInsight(
    @StringRes val textRes: Int,
    val args: List<Any> = emptyList(),
)

/**
 * Chooses a resource id + args deterministically for [daySeed]. Localisation
 * happens only at the UI boundary, so this stays pure and unit-testable.
 */
fun journeyInsight(
    facts: InsightFacts,
    daySeed: Int,
): JourneyInsight {
    val pool =
        buildList {
            if (facts.levelsSolved <= 0) {
                add(JourneyInsight(R.string.journey_stats_insight_begin))
            } else {
                if (facts.totalTurns >= 1000) {
                    add(
                        JourneyInsight(
                            R.string.journey_stats_insight_total_turns,
                            listOf(facts.totalTurns),
                        ),
                    )
                }
                if (facts.streak >= 7) {
                    add(
                        JourneyInsight(
                            R.string.journey_stats_insight_streak,
                            listOf(facts.streak),
                        ),
                    )
                }
                if (facts.perfectRate >= 60 && facts.levelsSolved >= 5) {
                    add(
                        JourneyInsight(
                            R.string.journey_stats_insight_perfect_rate,
                            listOf(facts.perfectRate),
                        ),
                    )
                }
                if (facts.endlessBest >= 5) {
                    add(
                        JourneyInsight(
                            R.string.journey_stats_insight_endless_best,
                            listOf(facts.endlessBest),
                        ),
                    )
                }
                if (facts.unlockedAchievements >= 10) {
                    add(
                        JourneyInsight(
                            R.string.journey_stats_insight_achievements,
                            listOf(facts.unlockedAchievements),
                        ),
                    )
                }
                add(JourneyInsight(R.string.journey_stats_insight_default))
            }
        }
    val index = ((daySeed % pool.size) + pool.size) % pool.size
    return pool[index]
}
