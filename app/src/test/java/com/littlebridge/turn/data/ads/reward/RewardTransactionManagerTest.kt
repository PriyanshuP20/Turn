package com.littlebridge.turn.data.ads.reward

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardTransactionManagerTest {
    @Test
    fun firstGrantReturnsTrue() {
        val manager = RewardTransactionManager()
        assertTrue(manager.tryGrantReward("reward_001"))
    }

    @Test
    fun duplicateGrantReturnsFalse() {
        val manager = RewardTransactionManager()
        manager.tryGrantReward("reward_001")
        assertFalse(manager.tryGrantReward("reward_001"))
    }

    @Test
    fun differentRewardIdsAreIndependent() {
        val manager = RewardTransactionManager()
        assertTrue(manager.tryGrantReward("reward_001"))
        assertTrue(manager.tryGrantReward("reward_002"))
    }

    @Test
    fun isRewardGrantedReturnsTrueAfterGrant() {
        val manager = RewardTransactionManager()
        manager.tryGrantReward("reward_001")
        assertTrue(manager.isRewardGranted("reward_001"))
    }

    @Test
    fun isRewardGrantedReturnsFalseBeforeGrant() {
        val manager = RewardTransactionManager()
        assertFalse(manager.isRewardGranted("reward_001"))
    }

    @Test
    fun clearResetsAllRewards() {
        val manager = RewardTransactionManager()
        manager.tryGrantReward("reward_001")
        manager.clear()
        assertFalse(manager.isRewardGranted("reward_001"))
        assertTrue(manager.tryGrantReward("reward_001"))
    }

    @Test
    fun multipleDuplicateCallbacksOnlyGrantOnce() {
        val manager = RewardTransactionManager()
        var grantCount = 0
        // Simulate duplicate provider callbacks
        repeat(5) {
            if (manager.tryGrantReward("reward_001")) grantCount++
        }
        assertEquals(1, grantCount)
    }
}
