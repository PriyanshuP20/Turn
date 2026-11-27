package com.littlebridge.turn.data.ads.eligibility

import com.littlebridge.turn.data.ads.core.AdEligibilityReason
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import com.littlebridge.turn.data.ads.remoteconfig.DefaultAdConfig
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import org.junit.Assert.assertEquals
import org.junit.Test

class AdEligibilityCheckerTest {
    private val sessionTracker = AdSessionTracker()
    private val frequencyTracker = AdFrequencyTracker()
    private val checker = AdEligibilityChecker(sessionTracker, frequencyTracker)

    /** Config with first-session grace disabled (for testing). */
    private val testConfig =
        AdConfig(
            firstSessionGraceMinutes = 0L,
            minActionsBeforeFirst = 0,
        )

    @Test
    fun allowedWhenAllConditionsMet() {
        val result =
            checker.check(
                config = testConfig,
                placement = AdPlacement.LEVEL_COMPLETE,
                isPremium = false,
                hasConsent = true,
            )
        assertEquals(AdEligibilityReason.ALLOWED, result)
    }

    @Test
    fun disabledWhenAdsGloballyOff() {
        val config = AdConfig(adsEnabled = false, firstSessionGraceMinutes = 0L, minActionsBeforeFirst = 0)
        val result = checker.check(config, AdPlacement.LEVEL_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.DISABLED, result)
    }

    @Test
    fun disabledWhenInterstitialTypeOff() {
        val config = AdConfig(interstitialEnabled = false, firstSessionGraceMinutes = 0L, minActionsBeforeFirst = 0)
        val result = checker.check(config, AdPlacement.LEVEL_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.DISABLED, result)
    }

    @Test
    fun placementDisabledWhenPlacementConfigDisabled() {
        val configs = DefaultAdConfig.placementConfigs.toMutableMap()
        val original = configs.getValue(AdPlacement.LEVEL_COMPLETE)
        configs[AdPlacement.LEVEL_COMPLETE] = original.copy(enabled = false)
        val config =
            AdConfig(
                firstSessionGraceMinutes = 0L,
                minActionsBeforeFirst = 0,
                placementConfigs = configs,
            )
        val result = checker.check(config, AdPlacement.LEVEL_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.PLACEMENT_DISABLED, result)
    }

    @Test
    fun premiumBlocksInterstitials() {
        val result = checker.check(testConfig, AdPlacement.LEVEL_COMPLETE, true, true)
        assertEquals(AdEligibilityReason.PREMIUM, result)
    }

    @Test
    fun premiumAutoGrantsRewarded() {
        val result = checker.check(testConfig, AdPlacement.EXTRA_LIFE, true, true)
        assertEquals(AdEligibilityReason.PREMIUM, result)
    }

    @Test
    fun firstSessionGraceBlocksInterstitial() {
        // Fresh session, no actions, default grace
        val result = checker.check(AdConfig(), AdPlacement.LEVEL_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.FIRST_SESSION_GRACE, result)
    }

    @Test
    fun cooldownBlocksAfterRecentShow() {
        frequencyTracker.recordAdShown(AdPlacement.LEVEL_COMPLETE, System.currentTimeMillis())
        val result = checker.check(testConfig, AdPlacement.LEVEL_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.COOLDOWN, result)
    }

    @Test
    fun sessionLimitBlocksAfterMaxShows() {
        // Show 4 interstitials (default session limit) at different placements
        // to avoid per-placement cooldown
        val pastTime = System.currentTimeMillis() - 600_000L // 10 min ago (past cooldown)
        frequencyTracker.recordAdShown(AdPlacement.LEVEL_COMPLETE, pastTime)
        frequencyTracker.recordAdShown(AdPlacement.DAILY_COMPLETE, pastTime)
        frequencyTracker.recordAdShown(AdPlacement.ENDLESS_RUN_END, pastTime)
        sessionTracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        sessionTracker.recordAdShown(AdPlacement.DAILY_COMPLETE)
        sessionTracker.recordAdShown(AdPlacement.ENDLESS_RUN_END)
        sessionTracker.recordAdShown(AdPlacement.LEVEL_COMPLETE)
        // Now global interstitial session count = 4 (default limit)
        // Try DAILY_COMPLETE which has maxPerSession=1
        val result = checker.check(testConfig, AdPlacement.DAILY_COMPLETE, false, true)
        assertEquals(AdEligibilityReason.SESSION_LIMIT, result)
    }

    @Test
    fun bannerAlwaysAllowedForFreeUsers() {
        val result = checker.check(AdConfig(), AdPlacement.HOME_BOTTOM, false, true)
        assertEquals(AdEligibilityReason.ALLOWED, result)
    }

    @Test
    fun bannerBlockedForPremium() {
        val result = checker.check(AdConfig(), AdPlacement.HOME_BOTTOM, true, true)
        assertEquals(AdEligibilityReason.PREMIUM, result)
    }
}
