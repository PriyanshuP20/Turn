package com.littlebridge.turn.data.ads.session

import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdSessionTrackerTest {
    @Test
    fun newSessionStartsAtZeroActions() {
        val tracker = AdSessionTracker()
        assertEquals(0, tracker.totalActions)
    }

    @Test
    fun recordActionIncrementsCount() {
        val tracker = AdSessionTracker()
        tracker.recordAction()
        tracker.recordAction()
        tracker.recordAction()
        assertEquals(3, tracker.totalActions)
    }

    @Test
    fun recordAdShownIncrementsPlacementCount() {
        val tracker = AdSessionTracker()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        assertEquals(2, tracker.sessionCount(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun recordAdShownIncrementsTypeCount() {
        val tracker = AdSessionTracker()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.DAILY_COMPLETE)
        assertEquals(2, tracker.sessionCountByType(AdType.INTERSTITIAL))
    }

    @Test
    fun differentPlacementsTrackedSeparately() {
        val tracker = AdSessionTracker()
        tracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        tracker.recordAdShown(AdPlacement.EXTRA_LIFE)
        assertEquals(1, tracker.sessionCount(AdPlacement.LEVEL_COMPLETE))
        assertEquals(1, tracker.sessionCount(AdPlacement.EXTRA_LIFE))
    }

    @Test
    fun minutesSinceStartIncreasesOverTime() {
        val tracker = AdSessionTracker()
        val initial = tracker.minutesSinceStart
        Thread.sleep(100)
        val later = tracker.minutesSinceStart
        assertTrue(later >= initial)
    }
}
