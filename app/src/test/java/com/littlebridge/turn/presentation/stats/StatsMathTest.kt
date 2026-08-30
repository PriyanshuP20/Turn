package com.littlebridge.turn.presentation.stats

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
        assertEquals("FIRST STEPS", rank.title)
    }

    @Test
    fun `rank ascends through every band`() {
        val expected =
            listOf(
                1 to "EXPLORER",
                6 to "PATHFINDER",
                13 to "WORLD BENDER",
                23 to "TURN MACHINE",
                35 to "CONVERGENCE ROYAL",
                50 to "VOID TOUCHED",
            )
        expected.forEach { (levels, title) ->
            assertEquals("at $levels levels", title, journeyRank(levels).title)
        }
    }

    @Test
    fun `rank band edges are stable`() {
        assertEquals("EXPLORER", journeyRank(5).title)
        assertEquals("PATHFINDER", journeyRank(12).title)
        assertEquals("WORLD BENDER", journeyRank(22).title)
        assertEquals("TURN MACHINE", journeyRank(34).title)
        assertEquals("CONVERGENCE ROYAL", journeyRank(49).title)
        assertEquals("VOID TOUCHED", journeyRank(61).title)
    }

    // ── Thinking style ──────────────────────────────────────────

    @Test
    fun `newcomer style before any solve`() {
        assertEquals("THE NEWCOMER", thinkingStyle(0, 0, 0, 0, 0).title)
    }

    @Test
    fun `planner style on a high perfect rate`() {
        assertEquals("THE PLANNER", thinkingStyle(10, 60, 5, 5, 0).title)
    }

    @Test
    fun `rebel style when counterclockwise dominates`() {
        assertEquals("THE REBEL", thinkingStyle(10, 0, 2, 10, 0).title)
    }

    @Test
    fun `machine style when clockwise dominates`() {
        assertEquals("THE MACHINE", thinkingStyle(10, 0, 10, 2, 0).title)
    }

    @Test
    fun `devoted style on a seven day streak`() {
        assertEquals("THE DEVOTED", thinkingStyle(10, 40, 5, 5, 7).title)
    }

    @Test
    fun `explorer style early in the perfect journey`() {
        assertEquals("THE EXPLORER", thinkingStyle(10, 20, 5, 5, 0).title)
    }

    @Test
    fun `turner style as the balanced fallback`() {
        assertEquals("THE TURNER", thinkingStyle(10, 0, 5, 5, 0).title)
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
        val facts = InsightFacts(0, 0, 0, 0, 0, 0)
        assertTrue(journeyInsight(facts, 1).contains("One turn"))
    }

    @Test
    fun `insight is deterministic for the same day seed`() {
        val facts = InsightFacts(1500, 70, 9, 6, 25, 12)
        assertEquals(journeyInsight(facts, 100), journeyInsight(facts, 100))
    }

    @Test
    fun `insight only cites facts that are true`() {
        val facts = InsightFacts(1500, 10, 0, 0, 25, 0)
        val line = journeyInsight(facts, 3)
        assertTrue(
            "line should cite the turn count: $line",
            line.contains("1500") || line.contains("Every rotation"),
        )
    }

    @Test
    fun `insight with no qualifying facts falls back gracefully`() {
        val facts = InsightFacts(10, 0, 0, 0, 5, 0)
        assertEquals("Every rotation teaches the world something new.", journeyInsight(facts, 7))
    }
}
