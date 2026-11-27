package com.littlebridge.turn.data.ads.remoteconfig

import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.requiresUserAction
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [parseAdConfig] fallback logic.
 *
 * These tests run against a fake [AdConfigSource] so they do not need Firebase
 * and can prove that missing/static Remote Config keys fall back to the in-code
 * defaults, while published values win.
 */
internal class AdRemoteConfigParseTest {
    private class FakeAdConfigSource(
        private val configured: (String) -> Boolean = { true },
        private val booleans: Map<String, Boolean> = emptyMap(),
        private val longs: Map<String, Long> = emptyMap(),
    ) : AdConfigSource {
        override fun isConfigured(key: String): Boolean = configured(key)

        override fun boolean(key: String): Boolean = booleans.getValue(key)

        override fun long(key: String): Long = longs.getValue(key)
    }

    @Test
    fun missingKeysUseInCodeDefaults() {
        val source = FakeAdConfigSource(configured = { false })

        val config = parseAdConfig(source)

        assertEquals(AdConfig(), config)
    }

    @Test
    fun publishedFalseWinsOverDefault() {
        val source =
            FakeAdConfigSource(
                configured = { it == "ads_enabled" },
                booleans = mapOf("ads_enabled" to false),
            )

        val config = parseAdConfig(source)

        assertEquals(false, config.adsEnabled)
    }

    @Test
    fun templateDefaultsAreRespected() {
        val booleans = mutableMapOf<String, Boolean>()
        val longs = mutableMapOf<String, Long>()

        // Global booleans — flip every default so a pass proves the source won.
        booleans["ads_enabled"] = false
        booleans["banner_enabled"] = false
        booleans["interstitial_enabled"] = false
        booleans["rewarded_enabled"] = false
        booleans["native_enabled"] = true
        booleans["app_open_enabled"] = true
        booleans["premium_reward_auto_grant"] = false
        booleans["tag_for_child_directed_treatment"] = true
        booleans["tag_for_under_age_of_consent"] = true
        booleans["provider_admob_enabled"] = false
        booleans["provider_unity_enabled"] = true
        booleans["provider_meta_enabled"] = true
        booleans["provider_applovin_enabled"] = true

        // Global numbers — use recognisably non-default values.
        longs["interstitial_cooldown"] = 999L
        longs["interstitial_session_limit"] = 1L
        longs["interstitial_daily_limit"] = 2L
        longs["rewarded_cooldown"] = 111L
        longs["first_session_grace_minutes"] = 7L
        longs["min_actions_before_first"] = 9L
        longs["provider_admob_priority"] = 11L
        longs["provider_unity_priority"] = 22L
        longs["provider_meta_priority"] = 33L
        longs["provider_applovin_priority"] = 44L

        // Per-placement values — flip enabled and offset numeric defaults.
        for (placement in AdPlacement.entries) {
            val prefix = "placement_${placement.name.lowercase()}_"
            val default = DefaultAdConfig.placementConfigs.getValue(placement)
            booleans["${prefix}enabled"] = !default.enabled
            longs["${prefix}cooldown"] = default.cooldownSeconds + 100L
            longs["${prefix}max_session"] = (default.maxPerSession + 1).toLong()
            longs["${prefix}max_day"] = (default.maxPerDay + 1).toLong()
        }

        val source =
            FakeAdConfigSource(
                configured = { true },
                booleans = booleans,
                longs = longs,
            )

        val config = parseAdConfig(source)

        assertEquals(booleans["ads_enabled"], config.adsEnabled)
        assertEquals(booleans["banner_enabled"], config.bannerEnabled)
        assertEquals(booleans["interstitial_enabled"], config.interstitialEnabled)
        assertEquals(booleans["rewarded_enabled"], config.rewardedEnabled)
        assertEquals(booleans["native_enabled"], config.nativeEnabled)
        assertEquals(booleans["app_open_enabled"], config.appOpenEnabled)
        assertEquals(booleans["premium_reward_auto_grant"], config.premiumRewardAutoGrant)
        assertEquals(booleans["tag_for_child_directed_treatment"], config.tagForChildDirectedTreatment)
        assertEquals(booleans["tag_for_under_age_of_consent"], config.tagForUnderAgeOfConsent)
        assertEquals(booleans["provider_admob_enabled"], config.providerAdmobEnabled)
        assertEquals(booleans["provider_unity_enabled"], config.providerUnityEnabled)
        assertEquals(booleans["provider_meta_enabled"], config.providerMetaEnabled)
        assertEquals(booleans["provider_applovin_enabled"], config.providerApplovinEnabled)

        assertEquals(longs["interstitial_cooldown"], config.interstitialCooldownSeconds)
        assertEquals(longs["interstitial_session_limit"], config.interstitialSessionLimit.toLong())
        assertEquals(longs["interstitial_daily_limit"], config.interstitialDailyLimit.toLong())
        assertEquals(longs["rewarded_cooldown"], config.rewardedCooldownSeconds)
        assertEquals(longs["first_session_grace_minutes"], config.firstSessionGraceMinutes)
        assertEquals(longs["min_actions_before_first"], config.minActionsBeforeFirst.toLong())
        assertEquals(longs["provider_admob_priority"], config.providerAdmobPriority.toLong())
        assertEquals(longs["provider_unity_priority"], config.providerUnityPriority.toLong())
        assertEquals(longs["provider_meta_priority"], config.providerMetaPriority.toLong())
        assertEquals(longs["provider_applovin_priority"], config.providerApplovinPriority.toLong())

        for (placement in AdPlacement.entries) {
            val prefix = "placement_${placement.name.lowercase()}_"
            val default = DefaultAdConfig.placementConfigs.getValue(placement)
            val expected =
                AdConfiguration(
                    enabled = booleans.getValue("${prefix}enabled"),
                    cooldownSeconds = longs.getValue("${prefix}cooldown"),
                    maxPerSession = longs.getValue("${prefix}max_session").toInt(),
                    maxPerDay = longs.getValue("${prefix}max_day").toInt(),
                    requiresUserAction = placement.requiresUserAction,
                    eligibleForFreeUsers = default.eligibleForFreeUsers,
                    eligibleForPremiumUsers = default.eligibleForPremiumUsers,
                )
            assertEquals(expected, config.placementConfigs[placement])
        }
    }
}
