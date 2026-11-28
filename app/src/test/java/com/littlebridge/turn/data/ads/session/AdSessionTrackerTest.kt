package com.littlebridge.turn.data.ads.session

import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import org.junit.Assert.assertEquals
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
    fun minutesSinceStartUsesTheClock() {
        var now = 1_000L
        val tracker = AdSessionTracker(clock = { now })
        assertEquals(0L, tracker.minutesSinceStart)
        now += 60_000L
        assertEquals(1L, tracker.minutesSinceStart)
        now += 120_000L
        assertEquals(3L, tracker.minutesSinceStart)
    }
}
