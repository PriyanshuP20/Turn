package com.littlebridge.turn.data.notifications.nudge

/**
 * Configuration for the local notification nudging system (PRD §1, §10).
 *
 * All values come from Firebase Remote Config — nothing is hardcoded.
 *
 * @property enabled Master kill switch (local_notification_enabled).
 * @property intervalMinutes Minutes between notification attempts.
 * @property messages List of valid (non-empty) notification texts.
 * @property maxPerDay Maximum notifications per day (anti-spam, default 5).
 */
data class LocalNotificationConfig(
    val enabled: Boolean,
    val intervalMinutes: Long,
    val messages: List<String>,
    val maxPerDay: Int = 5,
) {
    /** True if the config is valid and notifications should be scheduled. */
    val isValid: Boolean
        get() = enabled && intervalMinutes >= MIN_INTERVAL_MINUTES && messages.isNotEmpty()

    companion object {
        /** Minimum allowed interval — anti-spam protection (PRD §11, §22). */
        const val MIN_INTERVAL_MINUTES = 15L

        /** Safe fallback interval if remote value is invalid (PRD §11). */
        const val FALLBACK_INTERVAL_MINUTES = 1440L
    }
}
