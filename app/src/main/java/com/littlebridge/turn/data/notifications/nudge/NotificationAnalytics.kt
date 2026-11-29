package com.littlebridge.turn.data.notifications.nudge

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents

/**
 * Analytics events for the local notification nudging system (PRD §30).
 */
class NotificationAnalytics(
    private val analytics: Analytics,
) {
    fun logConfigLoaded(
        enabled: Boolean,
        intervalMinutes: Long,
        messageCount: Int,
    ) {
        analytics.log(
            AnalyticsEvents.NUDGE_CONFIG_LOADED,
            mapOf(
                "enabled" to enabled,
                "interval_minutes" to intervalMinutes,
                "message_count" to messageCount,
            ),
        )
    }

    fun logConfigInvalid(reason: String) {
        analytics.log(AnalyticsEvents.NUDGE_CONFIG_INVALID, mapOf("reason" to reason))
    }

    fun logConfigChanged(
        oldHash: String,
        newHash: String,
    ) {
        analytics.log(
            AnalyticsEvents.NUDGE_CONFIG_CHANGED,
            mapOf(
                "old_hash" to oldHash,
                "new_hash" to newHash,
            ),
        )
    }

    fun logScheduled(
        messageKey: Int,
        intervalMinutes: Long,
    ) {
        analytics.log(
            AnalyticsEvents.NUDGE_SCHEDULED,
            mapOf(
                "message_key" to messageKey,
                "interval_minutes" to intervalMinutes,
            ),
        )
    }

    fun logScheduleFailed(reason: String) {
        analytics.log(AnalyticsEvents.NUDGE_SCHEDULE_FAILED, mapOf("reason" to reason))
    }

    fun logCancelled(reason: String) {
        analytics.log(AnalyticsEvents.NUDGE_CANCELLED, mapOf("reason" to reason))
    }

    fun logFired(
        messageKey: Int,
        notificationId: String,
    ) {
        analytics.log(
            AnalyticsEvents.NUDGE_FIRED,
            mapOf(
                "message_key" to messageKey,
                "notification_id" to notificationId,
            ),
        )
    }

    fun logOpened(
        messageKey: Int,
        notificationId: String,
    ) {
        analytics.log(
            AnalyticsEvents.NUDGE_OPENED,
            mapOf(
                "message_key" to messageKey,
                "notification_id" to notificationId,
            ),
        )
    }
}
