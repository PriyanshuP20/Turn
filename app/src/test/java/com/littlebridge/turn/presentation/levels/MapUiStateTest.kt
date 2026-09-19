package com.littlebridge.turn.presentation.levels

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression: skip tokens may only open the FIRST locked level — the node
 * whose predecessor is reachable. Deeper locked nodes can't jump the queue.
 */
class MapUiStateTest {

    private fun state(vararg unlockedNums: Int): MapUiState =
        MapUiState(
            nodeStates =
                (1..5).associate { n ->
                    val id = "level_%03d".format(n)
                    id to MapNodeState(isUnlocked = n in unlockedNums)
                },
            totalLevels = 5,
        )

    @Test
    fun `first locked level is the frontier`() {
        val s = state(1)
        assertTrue(s.isFrontier("level_002"))
        assertFalse(s.isFrontier("level_003"))
        assertFalse(s.isFrontier("level_004"))
    }

    @Test
    fun `nothing is frontier when level 1 is locked`() {
        val s = state()
        assertFalse(s.isFrontier("level_001"))
        assertFalse(s.isFrontier("level_002"))
    }

    @Test
    fun `unlocked levels are never the frontier`() {
        val s = state(1, 2)
        assertFalse(s.isFrontier("level_002"))
        assertTrue(s.isFrontier("level_003"))
    }

    @Test
    fun `level 1 can never be skipped`() {
        assertFalse(state(1).isFrontier("level_001"))
    }

    @Test
    fun `non-level ids are never the frontier`() {
        assertFalse(state(1).isFrontier("endless"))
        assertFalse(state(1).isFrontier("custom_123"))
    }
}
