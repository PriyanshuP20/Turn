package com.littlebridge.turn.data.ads.remoteconfig

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.requiresUserAction
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
        val booleans = flippedBooleanMap()
        val longs = offsetLongMap()

        for (placement in AdPlacement.entries) {
            addPlacementOverrides(placement, booleans, longs)
        }

        val config =
            parseAdConfig(
                FakeAdConfigSource(
                    configured = { true },
                    booleans = booleans,
                    longs = longs,
                ),
            )

        assertGlobalBooleans(config, booleans)
        assertGlobalLongs(config, longs)
        assertPlacementConfigs(config, booleans, longs)
    }

    private fun flippedBooleanMap(): MutableMap<String, Boolean> =
        mutableMapOf(
            "ads_enabled" to false,
            "banner_enabled" to false,
            "interstitial_enabled" to false,
            "rewarded_enabled" to false,
            "native_enabled" to true,
            "app_open_enabled" to true,
            "premium_reward_auto_grant" to false,
            "tag_for_child_directed_treatment" to true,
            "tag_for_under_age_of_consent" to true,
            "provider_admob_enabled" to false,
            "provider_unity_enabled" to true,
            "provider_meta_enabled" to true,
            "provider_applovin_enabled" to true,
        )

    private fun offsetLongMap(): MutableMap<String, Long> =
        mutableMapOf(
            "interstitial_cooldown" to 999L,
            "interstitial_session_limit" to 1L,
            "interstitial_daily_limit" to 2L,
            "rewarded_cooldown" to 111L,
            "first_session_grace_minutes" to 7L,
            "min_actions_before_first" to 9L,
            "provider_admob_priority" to 11L,
            "provider_unity_priority" to 22L,
            "provider_meta_priority" to 33L,
            "provider_applovin_priority" to 44L,
        )

    private fun addPlacementOverrides(
        placement: AdPlacement,
        booleans: MutableMap<String, Boolean>,
        longs: MutableMap<String, Long>,
    ) {
        val prefix = "placement_${placement.name.lowercase()}_"
        val default = DefaultAdConfig.placementConfigs.getValue(placement)
        booleans["${prefix}enabled"] = !default.enabled
        longs["${prefix}cooldown"] = default.cooldownSeconds + 100L
        longs["${prefix}max_session"] = (default.maxPerSession + 1).toLong()
        longs["${prefix}max_day"] = (default.maxPerDay + 1).toLong()
    }

    private fun assertGlobalBooleans(
        config: AdConfig,
        booleans: Map<String, Boolean>,
    ) {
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
    }

    private fun assertGlobalLongs(
        config: AdConfig,
        longs: Map<String, Long>,
    ) {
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
    }

    private fun assertPlacementConfigs(
        config: AdConfig,
        booleans: Map<String, Boolean>,
        longs: Map<String, Long>,
    ) {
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

/**
 * Verifies that a successful fetch applies the active Remote Config values even
 * when the template was already activated by an earlier fetch (P0-1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
internal class AdRemoteConfigFetchTest {
    private class FakeAdConfigSource(
        private val configured: (String) -> Boolean = { true },
        private val booleans: Map<String, Boolean> = emptyMap(),
    ) : AdConfigSource {
        override fun isConfigured(key: String): Boolean = configured(key)

        override fun boolean(key: String): Boolean = booleans.getValue(key)

        override fun long(key: String): Long = throw UnsupportedOperationException()
    }

    @Test
    fun activatedFalseStillAppliesPublishedValues() {
        val source =
            FakeAdConfigSource(
                configured = { it == "ads_enabled" },
                booleans = mapOf("ads_enabled" to false),
            )
        val adRemoteConfig = AdRemoteConfig(ApplicationProvider.getApplicationContext<Context>())

        adRemoteConfig.applyFetchResult(source, activated = false)

        // `config` is the public read-only view of the private `_config` flow.
        assertEquals(parseAdConfig(source), adRemoteConfig.config.value)
    }
}
