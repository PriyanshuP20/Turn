package com.littlebridge.turn.data.ads.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPlacementTest {
    @Test
    fun bannerPlacementsMapToBannerType() {
        assertEquals(AdType.BANNER, AdPlacement.HOME_BOTTOM.adType)
        assertEquals(AdType.BANNER, AdPlacement.LEVEL_SELECT_BOTTOM.adType)
        assertEquals(AdType.BANNER, AdPlacement.SETTINGS_BOTTOM.adType)
        assertEquals(AdType.BANNER, AdPlacement.STATS_BOTTOM.adType)
    }

    @Test
    fun interstitialPlacementsMapToInterstitialType() {
        assertEquals(AdType.INTERSTITIAL, AdPlacement.LEVEL_COMPLETE.adType)
        assertEquals(AdType.INTERSTITIAL, AdPlacement.DAILY_COMPLETE.adType)
        assertEquals(AdType.INTERSTITIAL, AdPlacement.ENDLESS_RUN_END.adType)
    }

    @Test
    fun rewardedPlacementsMapToRewardedType() {
        assertEquals(AdType.REWARDED, AdPlacement.EXTRA_LIFE.adType)
        assertEquals(AdType.REWARDED, AdPlacement.DOUBLE_REWARD.adType)
        assertEquals(AdType.REWARDED, AdPlacement.HINT_REFRESH.adType)
    }

    @Test
    fun appForegroundMapsToAppOpenType() {
        assertEquals(AdType.APP_OPEN, AdPlacement.APP_FOREGROUND.adType)
    }

    @Test
    fun rewardedPlacementsRequireUserAction() {
        assertTrue(AdPlacement.EXTRA_LIFE.requiresUserAction)
        assertTrue(AdPlacement.DOUBLE_REWARD.requiresUserAction)
        assertTrue(AdPlacement.HINT_REFRESH.requiresUserAction)
    }

    @Test
    fun nonRewardedPlacementsDoNotRequireUserAction() {
        assertFalse(AdPlacement.HOME_BOTTOM.requiresUserAction)
        assertFalse(AdPlacement.LEVEL_COMPLETE.requiresUserAction)
        assertFalse(AdPlacement.APP_FOREGROUND.requiresUserAction)
    }
}
