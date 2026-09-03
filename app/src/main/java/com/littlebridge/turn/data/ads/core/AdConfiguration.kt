package com.littlebridge.turn.data.ads.core

/**
 * Configuration for a specific ad placement (PRD §17).
 * Merged from remote config + local defaults by [AdPlacementResolver].
 *
 * @property enabled Whether this placement is active.
 * @property cooldownSeconds Minimum seconds between ads for this placement.
 * @property maxPerSession Maximum ads of this placement per session.
 * @property maxPerDay Maximum ads of this placement per day.
 * @property requiresUserAction Whether the user must explicitly opt in (rewarded).
 * @property eligibleForFreeUsers Whether free users see this placement.
 * @property eligibleForPremiumUsers Whether premium users see this placement
 *   (rewarded gameplay benefits are auto-granted for premium, B.9).
 */
data class AdConfiguration(
    val enabled: Boolean,
    val cooldownSeconds: Long,
    val maxPerSession: Int,
    val maxPerDay: Int,
    val requiresUserAction: Boolean,
    val eligibleForFreeUsers: Boolean,
    val eligibleForPremiumUsers: Boolean,
)
