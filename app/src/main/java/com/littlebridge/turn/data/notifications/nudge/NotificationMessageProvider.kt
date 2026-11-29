package com.littlebridge.turn.data.notifications.nudge

import android.util.Log

/**
 * Randomly selects a notification message from the configured pool (PRD §3, §15, §16).
 *
 * Anti-repeat rule: does not select the same message twice consecutively
 * when at least two valid messages are available.
 */
class NotificationMessageProvider {
    companion object {
        private const val TAG = "NudgeMsgProvider"
    }

    /**
     * Select a random message from the list, avoiding consecutive duplicates.
     *
     * @param messages List of valid (non-empty) messages.
     * @param lastMessageKey The index of the previously selected message, or null.
     * @return Pair of (selected message index, message text), or null if no valid messages.
     */
    fun getRandomMessage(
        messages: List<String>,
        lastMessageKey: Int? = null,
    ): Pair<Int, String>? {
        if (messages.isEmpty()) {
            Log.w(TAG, "No valid messages available")
            return null
        }

        if (messages.size == 1) {
            return Pair(0, messages[0])
        }

        // Anti-repeat: exclude the last used message from the pool
        val pool =
            if (lastMessageKey != null && lastMessageKey in messages.indices) {
                messages.indices.filter { it != lastMessageKey }
            } else {
                messages.indices.toList()
            }

        val selectedIndex = pool.random()
        val selectedMessage = messages[selectedIndex]
        Log.d(TAG, "Selected message index=$selectedIndex (last=$lastMessageKey)")
        return Pair(selectedIndex, selectedMessage)
    }
}
