package com.littlebridge.turn.data.ads.frequency

import com.littlebridge.turn.data.ads.core.AdPlacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdFrequencyTrackerTest {
    @Test
    fun cooldownPassedWhenNeverShown() {
        val tracker = AdFrequencyTracker()
        assertTrue(tracker.isCooldownPassed(AdPlacement.LEVEL_COMPLETE, 60L))
    }

    @Test
    fun cooldownNotPassedWhenRecentlyShown() {
        val tracker = AdFrequencyTracker()
        val now = System.currentTimeMillis()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE, now)
        assertFalse(tracker.isCooldownPassed(AdPlacement.LEVEL_COMPLETE, 60L))
    }

    @Test
    fun cooldownPassedAfterTimeout() {
        val tracker = AdFrequencyTracker()
        val pastTime = System.currentTimeMillis() - 120_000L // 2 minutes ago
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE, pastTime)
        assertTrue(tracker.isCooldownPassed(AdPlacement.LEVEL_COMPLETE, 60L))
    }

    @Test
    fun zeroCooldownAlwaysPasses() {
        val tracker = AdFrequencyTracker()
        val now = System.currentTimeMillis()
        tracker.recordAdShown(AdPlacement.DOUBLE_REWARD, now)
        assertTrue(tracker.isCooldownPassed(AdPlacement.DOUBLE_REWARD, 0L))
    }

    @Test
    fun dailyCountIncrementsOnShow() {
        val tracker = AdFrequencyTracker()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        assertEquals(3, tracker.dailyCount(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun dailyCountByTypeAggregatesPlacements() {
        val tracker = AdFrequencyTracker()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.DAILY_COMPLETE)
        tracker.recordAdShown(AdPlacement.ENDLESS_RUN_END)
        assertEquals(3, tracker.dailyCountByType(com.littlebridge.turn.data.ads.core.AdType.INTERSTITIAL))
    }

    @Test
    fun secondsSinceLastAdReturnsMaxValueWhenNeverShown() {
        val tracker = AdFrequencyTracker()
        assertEquals(Long.MAX_VALUE, tracker.secondsSinceLastAd(AdPlacement.LEVEL_COMPLETE))
    }
}
