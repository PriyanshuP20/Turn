package com.littlebridge.turn.presentation.stats

import com.littlebridge.turn.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Gamification rules for "Your Journey" (task 6.8). */
class StatsMathTest {
    // ── Rank ladder ─────────────────────────────────────────────

    @Test
    fun `rank starts at first steps for a fresh player`() {
        val rank = journeyRank(0)
        assertEquals(R.string.journey_stats_rank_first_steps_title, rank.titleRes)
        assertEquals(R.string.journey_stats_rank_first_steps_subtitle, rank.subtitleRes)
    }

    @Test
    fun `rank ascends through every band`() {
        val expected =
            listOf(
                1 to R.string.journey_stats_rank_explorer_title,
                6 to R.string.journey_stats_rank_pathfinder_title,
                13 to R.string.journey_stats_rank_world_bender_title,
                23 to R.string.journey_stats_rank_turn_machine_title,
                35 to R.string.journey_stats_rank_convergence_royal_title,
                50 to R.string.journey_stats_rank_void_touched_title,
            )
        expected.forEach { (levels, titleRes) ->
            assertEquals("at $levels levels", titleRes, journeyRank(levels).titleRes)
        }
    }

    @Test
    fun `rank band edges are stable`() {
        assertEquals(R.string.journey_stats_rank_explorer_title, journeyRank(5).titleRes)
        assertEquals(R.string.journey_stats_rank_pathfinder_title, journeyRank(12).titleRes)
        assertEquals(R.string.journey_stats_rank_world_bender_title, journeyRank(22).titleRes)
        assertEquals(R.string.journey_stats_rank_turn_machine_title, journeyRank(34).titleRes)
        assertEquals(R.string.journey_stats_rank_convergence_royal_title, journeyRank(49).titleRes)
        assertEquals(R.string.journey_stats_rank_void_touched_title, journeyRank(61).titleRes)
    }

    @Test
    fun `rank emojis survive the move to resources`() {
        assertEquals("🌱", journeyRank(0).emoji)
        assertEquals("🧭", journeyRank(1).emoji)
        assertEquals("👑", journeyRank(35).emoji)
        assertEquals("🌌", journeyRank(50).emoji)
    }

    // ── Thinking style ──────────────────────────────────────────

    @Test
    fun `newcomer style before any solve`() {
        assertEquals(R.string.journey_stats_style_newcomer_title, thinkingStyle(0, 0, 0, 0, 0).titleRes)
    }

    @Test
    fun `planner style on a high perfect rate`() {
        assertEquals(R.string.journey_stats_style_planner_title, thinkingStyle(10, 60, 5, 5, 0).titleRes)
    }

    @Test
    fun `rebel style when counterclockwise dominates`() {
        assertEquals(R.string.journey_stats_style_rebel_title, thinkingStyle(10, 0, 2, 10, 0).titleRes)
    }

    @Test
    fun `machine style when clockwise dominates`() {
        assertEquals(R.string.journey_stats_style_machine_title, thinkingStyle(10, 0, 10, 2, 0).titleRes)
    }

    @Test
    fun `devoted style on a seven day streak`() {
        assertEquals(R.string.journey_stats_style_devoted_title, thinkingStyle(10, 40, 5, 5, 7).titleRes)
    }

    @Test
    fun `explorer style early in the perfect journey`() {
        assertEquals(R.string.journey_stats_style_explorer_title, thinkingStyle(10, 20, 5, 5, 0).titleRes)
    }

    @Test
    fun `turner style as the balanced fallback`() {
        assertEquals(R.string.journey_stats_style_turner_title, thinkingStyle(10, 0, 5, 5, 0).titleRes)
    }

    @Test
    fun `thinking style keeps its emoji and subtitle pairing`() {
        val devoted = thinkingStyle(10, 40, 5, 5, 7)
        assertEquals("🔥", devoted.emoji)
        assertEquals(R.string.journey_stats_style_devoted_subtitle, devoted.subtitleRes)
    }

    // ── Derived metrics ─────────────────────────────────────────

    @Test
    fun `rotation balance is null without data`() {
        assertNull(rotationBalancePct(0, 0))
    }

    @Test
    fun `rotation balance is the clockwise share`() {
        assertEquals(75, rotationBalancePct(3, 1))
        assertEquals(0, rotationBalancePct(0, 10))
        assertEquals(100, rotationBalancePct(10, 0))
    }

    @Test
    fun `average turns is null without solves`() {
        assertNull(averageTurns(120, 0))
    }

    @Test
    fun `average turns divides and floors`() {
        assertEquals(4, averageTurns(9, 2))
        assertEquals(0, averageTurns(0, 5))
    }

    // ── Daily insight ───────────────────────────────────────────

    @Test
    fun `insight for a fresh player is the invitation line`() {
        val insight = journeyInsight(InsightFacts(0, 0, 0, 0, 0, 0), 1)
        assertEquals(R.string.journey_stats_insight_begin, insight.textRes)
        assertTrue(insight.args.isEmpty())
    }

    @Test
    fun `insight is deterministic for the same day seed`() {
        val facts = InsightFacts(1500, 70, 9, 6, 25, 12)
        assertEquals(journeyInsight(facts, 100), journeyInsight(facts, 100))
    }

    @Test
    fun `insight only cites facts that are true`() {
        // Only the turn-count line qualifies, so seed 2 selects it.
        val insight = journeyInsight(InsightFacts(1500, 10, 0, 0, 25, 0), 2)
        assertEquals(R.string.journey_stats_insight_total_turns, insight.textRes)
        assertEquals(listOf(1500), insight.args)
    }

    @Test
    fun `insight carries the value for each qualifying fact`() {
        assertEquals(
            JourneyInsight(R.string.journey_stats_insight_streak, listOf(9)),
            journeyInsight(InsightFacts(100, 10, 9, 0, 25, 0), 2),
        )
        assertEquals(
            JourneyInsight(R.string.journey_stats_insight_perfect_rate, listOf(70)),
            journeyInsight(InsightFacts(100, 70, 0, 0, 25, 0), 2),
        )
        assertEquals(
            JourneyInsight(R.string.journey_stats_insight_endless_best, listOf(6)),
            journeyInsight(InsightFacts(100, 10, 0, 6, 25, 0), 2),
        )
        assertEquals(
            JourneyInsight(R.string.journey_stats_insight_achievements, listOf(12)),
            journeyInsight(InsightFacts(100, 10, 0, 0, 25, 12), 2),
        )
    }

    @Test
    fun `insight with no qualifying facts falls back gracefully`() {
        val insight = journeyInsight(InsightFacts(10, 0, 0, 0, 5, 0), 7)
        assertEquals(R.string.journey_stats_insight_default, insight.textRes)
        assertTrue(insight.args.isEmpty())
    }

    @Test
    fun `insight seed wraps around the pool`() {
        val facts = InsightFacts(1500, 70, 9, 6, 25, 12)
        // All five fact lines plus the fallback are available for this player.
        assertEquals(journeyInsight(facts, 5), journeyInsight(facts, -1))
    }
}
