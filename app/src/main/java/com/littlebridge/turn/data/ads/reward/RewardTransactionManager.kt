package com.littlebridge.turn.data.ads.reward

import com.littlebridge.turn.data.ads.core.AdPlacement
import java.util.concurrent.ConcurrentHashMap

/**
 * Idempotent reward transaction manager (PRD §12).
 *
 * Guarantees:
 *  - A reward is granted at most once per [rewardId]
 *  - Duplicate provider callbacks (onUserEarnedReward firing twice) are deduplicated
 *  - Rewards are NOT granted on ad load failure, dismissal without completion, or errors
 *  - The reward callback only fires after a validated provider callback
 *
 * The rewardId is generated per [AdRequest] and ties a specific ad watch to a
 * specific reward grant. This prevents double-rewarding from duplicate callbacks.
 */
class RewardTransactionManager {
    private val processedRewards = ConcurrentHashMap<String, Boolean>()

    /**
     * Attempt to grant a reward for the given rewardId.
     * Returns true if this is the first time (reward should be granted),
     * false if already processed (duplicate callback — ignore).
     */
    fun tryGrantReward(rewardId: String): Boolean {
        return processedRewards.putIfAbsent(rewardId, true) == null
    }

    /** Whether a reward has already been granted for this rewardId. */
    fun isRewardGranted(rewardId: String): Boolean = processedRewards.containsKey(rewardId)

    /** Clear all processed rewards (e.g. on session end). */
    fun clear() {
        processedRewards.clear()
    }
}

/**
 * Reward types for Turn (PRD §12).
 */
enum class RewardType {
    EXTRA_LIFE,
    DOUBLE_REWARD,
    HINT_REFRESH,
    CHARACTER_UNLOCK,
}

/**
 * Map a ad placement to its reward type.
 */
fun AdPlacement.rewardType(): RewardType? =
    when (this) {
        AdPlacement.EXTRA_LIFE -> RewardType.EXTRA_LIFE
        AdPlacement.DOUBLE_REWARD -> RewardType.DOUBLE_REWARD
        AdPlacement.HINT_REFRESH -> RewardType.HINT_REFRESH
        AdPlacement.CHARACTER_UNLOCK -> RewardType.CHARACTER_UNLOCK
        else -> null
    }
