package com.littlebridge.turn.data.ads.core

import java.util.UUID

/**
 * Request for an ad at a specific placement (PRD §53).
 *
 * @property placement Where the ad will appear.
 * @property adType The format requested.
 * @property rewardId Unique id for rewarded ad transactions (placement + sessionId + nonce).
 *   Used by [RewardTransactionManager] for idempotent reward grants (PRD §12).
 *   Null for non-rewarded placements.
 * @property screen The current screen name for analytics context.
 */
data class AdRequest(
    val placement: AdPlacement,
    val adType: AdType = placement.adType,
    val rewardId: String? = if (placement.requiresUserAction) generateRewardId() else null,
    val screen: String? = null,
) {
    companion object {
        private fun generateRewardId(): String =
            UUID.randomUUID().toString()
    }
}
