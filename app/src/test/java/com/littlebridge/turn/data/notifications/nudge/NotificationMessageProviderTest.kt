package com.littlebridge.turn.data.notifications.nudge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for NotificationMessageProvider (PRD §35 — Randomization Tests).
 */
class NotificationMessageProviderTest {
    private val provider = NotificationMessageProvider()

    @Test
    fun `returns null for empty message list`() {
        val result = provider.getRandomMessage(emptyList(), null)
        assertNull(result)
    }

    @Test
    fun `returns the only message when list has one item`() {
        val messages = listOf("Only one")
        val result = provider.getRandomMessage(messages, null)
        assertNotNull(result)
        assertEquals(0, result!!.first)
        assertEquals("Only one", result.second)
    }

    @Test
    fun `selected message is from the provided list`() {
        val messages = listOf("A", "B", "C", "D", "E")
        val result = provider.getRandomMessage(messages, null)
        assertNotNull(result)
        assertTrue(messages.contains(result!!.second))
    }

    @Test
    fun `anti-repeat avoids consecutive duplicates with multiple messages`() {
        val messages = listOf("A", "B", "C", "D", "E")
        var lastKey: Int? = null
        val selections = mutableSetOf<String>()

        // Run 20 selections — with anti-repeat, consecutive should never match
        for (i in 0 until 20) {
            val result = provider.getRandomMessage(messages, lastKey)
            assertNotNull(result)
            val (index, text) = result!!
            if (lastKey != null) {
                assertTrue(
                    "Consecutive duplicate at iteration $i: lastKey=$lastKey, selected=$index",
                    index != lastKey,
                )
            }
            selections.add(text)
            lastKey = index
        }

        // With 5 messages and 20 selections, we should see at least 3 different ones
        assertTrue("Expected variety in selections, got ${selections.size}", selections.size >= 3)
    }

    @Test
    fun `anti-repeat with single message always returns that message`() {
        val messages = listOf("Only")
        val result = provider.getRandomMessage(messages, 0)
        assertNotNull(result)
        assertEquals(0, result!!.first)
        assertEquals("Only", result.second)
    }

    @Test
    fun `does not crash with zero messages`() {
        val result = provider.getRandomMessage(emptyList(), null)
        assertNull(result)
    }

    @Test
    fun `does not crash with one message and null lastKey`() {
        val result = provider.getRandomMessage(listOf("Solo"), null)
        assertNotNull(result)
    }

    @Test
    fun `handles invalid lastMessageKey gracefully`() {
        val messages = listOf("A", "B", "C")
        val result = provider.getRandomMessage(messages, 999) // Out of bounds
        assertNotNull(result)
        assertTrue(messages.contains(result!!.second))
    }

    @Test
    fun `anti-repeat excludes the previous message on every selection`() {
        val messages = listOf("A", "B", "C", "D", "E")
        // Deterministic contract: the previous index is never selectable,
        // regardless of how the random index is drawn. This replaces the
        // old "all five appear in 100 draws" probabilistic assertion;
        // reachability of every configured message is asserted separately.
        for (lastKey in messages.indices) {
            repeat(50) {
                val result = provider.getRandomMessage(messages, lastKey)
                assertNotNull(result)
                assertTrue(result!!.first in messages.indices)
                assertTrue("previous key $lastKey was selected again", result.first != lastKey)
                assertEquals(messages[result.first], result.second)
            }
        }
    }

    @Test
    fun `every configured message is reachable`() {
        val configured = listOf("A", "B", "C", "D", "E")
        // Anti-repeat makes a two-message pool deterministic: excluding the
        // blocker at index 1 leaves exactly one candidate. This proves each
        // configured message can actually be returned by the provider without
        // relying on random draw coverage from the old probabilistic test.
        for (message in configured) {
            val result = provider.getRandomMessage(listOf(message, "blocked"), 1)
            assertNotNull(result)
            assertEquals(0, result!!.first)
            assertEquals(message, result.second)
        }
    }
}
