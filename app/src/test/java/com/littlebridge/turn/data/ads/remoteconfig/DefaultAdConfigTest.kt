package com.littlebridge.turn.data.ads.remoteconfig

import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultAdConfigTest {
    @Test
    fun defaultsHaveAdsEnabled() {
        assertTrue(DefaultAdConfig.ADS_ENABLED)
    }

    @Test
    fun admobIsEnabledByDefault() {
        assertTrue(DefaultAdConfig.PROVIDER_ADMOB_ENABLED)
    }

    @Test
    fun unityMetaApplovinAreDisabledByDefault() {
        assertFalse(DefaultAdConfig.PROVIDER_UNITY_ENABLED)
        assertFalse(DefaultAdConfig.PROVIDER_META_ENABLED)
        assertFalse(DefaultAdConfig.PROVIDER_APPLOVIN_ENABLED)
    }

    @Test
    fun admobHasHighestPriority() {
        assertEquals(1, DefaultAdConfig.PROVIDER_ADMOB_PRIORITY)
        assertTrue(DefaultAdConfig.PROVIDER_ADMOB_PRIORITY < DefaultAdConfig.PROVIDER_UNITY_PRIORITY)
    }

    @Test
    fun nativeAdsDisabledByDefault() {
        assertFalse(DefaultAdConfig.NATIVE_ENABLED)
    }

    @Test
    fun appOpenDisabledByDefault() {
        assertFalse(DefaultAdConfig.APP_OPEN_ENABLED)
    }

    @Test
    fun hintRefreshDisabledByDefault() {
        val config = DefaultAdConfig.placementConfigs.getValue(AdPlacement.HINT_REFRESH)
        assertFalse(config.enabled)
    }

    @Test
    fun allPlacementsHaveConfig() {
        for (placement in AdPlacement.entries) {
            assertTrue(
                "Missing config for $placement",
                DefaultAdConfig.placementConfigs.containsKey(placement),
            )
        }
    }

    @Test
    fun rewardedPlacementsAreEligibleForPremium() {
        val extraLife = DefaultAdConfig.placementConfigs.getValue(AdPlacement.EXTRA_LIFE)
        assertTrue(extraLife.eligibleForPremiumUsers)
    }

    @Test
    fun bannersNotEligibleForPremium() {
        val home = DefaultAdConfig.placementConfigs.getValue(AdPlacement.HOME_BOTTOM)
        assertFalse(home.eligibleForPremiumUsers)
    }
}

class AdConfigTest {
    @Test
    fun isTypeEnabledReturnsCorrectValues() {
        val config = AdConfig()
        assertTrue(config.isTypeEnabled(AdType.BANNER))
        assertTrue(config.isTypeEnabled(AdType.INTERSTITIAL))
        assertTrue(config.isTypeEnabled(AdType.REWARDED))
        assertFalse(config.isTypeEnabled(AdType.NATIVE))
        assertFalse(config.isTypeEnabled(AdType.APP_OPEN))
    }

    @Test
    fun placementConfigFallsBackToDefault() {
        val config = AdConfig()
        val placementConfig = config.placementConfig(AdPlacement.HOME_BOTTOM)
        assertTrue(placementConfig.enabled)
    }

    @Test
    fun customConfigOverridesDefaults() {
        val customConfigs = DefaultAdConfig.placementConfigs.toMutableMap()
        customConfigs[AdPlacement.HOME_BOTTOM] = customConfigs.getValue(AdPlacement.HOME_BOTTOM).copy(enabled = false)
        val config = AdConfig(placementConfigs = customConfigs)
        assertFalse(config.placementConfig(AdPlacement.HOME_BOTTOM).enabled)
    }
}
