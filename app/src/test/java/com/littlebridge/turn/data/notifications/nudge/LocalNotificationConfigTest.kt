package com.littlebridge.turn.data.notifications.nudge

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for LocalNotificationConfig (PRD §33, §34).
 */
class LocalNotificationConfigTest {
    @Test
    fun `disabled config is not valid`() {
        val config =
            LocalNotificationConfig(
                enabled = false,
                intervalMinutes = 60,
                messages = listOf("Hello"),
            )
        assertFalse(config.isValid)
    }

    @Test
    fun `enabled config with valid interval and messages is valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 60,
                messages = listOf("Hello", "World"),
            )
        assertTrue(config.isValid)
    }

    @Test
    fun `config with no messages is not valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 60,
                messages = emptyList(),
            )
        assertFalse(config.isValid)
    }

    @Test
    fun `config with interval below minimum is not valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 5,
                messages = listOf("Hello"),
            )
        assertFalse(config.isValid)
    }

    @Test
    fun `config with minimum interval is valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = LocalNotificationConfig.MIN_INTERVAL_MINUTES,
                messages = listOf("Hello"),
            )
        assertTrue(config.isValid)
    }

    @Test
    fun `config with interval of zero is not valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 0,
                messages = listOf("Hello"),
            )
        assertFalse(config.isValid)
    }

    @Test
    fun `config with negative interval is not valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = -1,
                messages = listOf("Hello"),
            )
        assertFalse(config.isValid)
    }

    @Test
    fun `config with one message is valid`() {
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 60,
                messages = listOf("Only message"),
            )
        assertTrue(config.isValid)
    }

    @Test
    fun `config with empty messages filtered out`() {
        // The repository filters empty messages, but config itself
        // should be invalid if all messages are empty
        val config =
            LocalNotificationConfig(
                enabled = true,
                intervalMinutes = 60,
                messages = emptyList(),
            )
        assertFalse(config.isValid)
    }
}
