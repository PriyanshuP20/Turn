package com.littlebridge.turn.data.ads.remoteconfig

import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.requiresUserAction

/**
 * In-code safe defaults for all ads config (PRD §37 / B.8).
 * These match the Remote Config template published to Firebase (version 1).
 * If remote fetch fails, these defaults are used — the app is never unusable.
 *
 * All values are overridable via Firebase Remote Config at runtime,
 * without an app release.
 */
object DefaultAdConfig {
    // Global switches
    const val ADS_ENABLED = true
    const val BANNER_ENABLED = true
    const val INTERSTITIAL_ENABLED = true
    const val REWARDED_ENABLED = true
    const val NATIVE_ENABLED = false
    const val APP_OPEN_ENABLED = false

    // Global frequency
    const val INTERSTITIAL_COOLDOWN_SECONDS = 120L
    const val INTERSTITIAL_SESSION_LIMIT = 4
    const val INTERSTITIAL_DAILY_LIMIT = 12
    const val REWARDED_COOLDOWN_SECONDS = 60L

    // First-session protection (PRD §22)
    const val FIRST_SESSION_GRACE_MINUTES = 5L
    const val MIN_ACTIONS_BEFORE_FIRST = 3

    // Premium
    const val PREMIUM_REWARD_AUTO_GRANT = true

    // Privacy flags
    const val TAG_FOR_CHILD_DIRECTED_TREATMENT = false
    const val TAG_FOR_UNDER_AGE_OF_CONSENT = false

    // Provider config
    const val PROVIDER_ADMOB_ENABLED = true
    const val PROVIDER_ADMOB_PRIORITY = 1
    const val PROVIDER_UNITY_ENABLED = false
    const val PROVIDER_UNITY_PRIORITY = 2
    const val PROVIDER_META_ENABLED = false
    const val PROVIDER_META_PRIORITY = 3
    const val PROVIDER_APPLOVIN_ENABLED = false
    const val PROVIDER_APPLOVIN_PRIORITY = 4

    /** Per-placement default configurations (B.6 matrix). */
    val placementConfigs: Map<AdPlacement, AdConfiguration> =
        mapOf(
            AdPlacement.HOME_BOTTOM to bannerConfig(),
            AdPlacement.LEVEL_SELECT_BOTTOM to bannerConfig(),
            AdPlacement.SETTINGS_BOTTOM to bannerConfig(),
            AdPlacement.STATS_BOTTOM to bannerConfig(),
            AdPlacement.GAME_BOTTOM to bannerConfig(),
            AdPlacement.LEVEL_COMPLETE to interstitialConfig(cooldown = 120, maxSession = 4, maxDay = 12),
            AdPlacement.DAILY_COMPLETE to interstitialConfig(cooldown = 180, maxSession = 1, maxDay = 3),
            AdPlacement.ENDLESS_RUN_END to interstitialConfig(cooldown = 120, maxSession = 3, maxDay = 10),
            AdPlacement.EXTRA_LIFE to rewardedConfig(cooldown = 60, maxSession = 2, maxDay = 6),
            AdPlacement.DOUBLE_REWARD to rewardedConfig(cooldown = 0, maxSession = 5, maxDay = 20),
            AdPlacement.HINT_REFRESH to rewardedConfig(enabled = false, cooldown = 0, maxSession = 0, maxDay = 0),
            AdPlacement.CHARACTER_UNLOCK to rewardedConfig(cooldown = 0, maxSession = 3, maxDay = 10),
            AdPlacement.APP_FOREGROUND to appOpenConfig(),
        )

    private fun bannerConfig() =
        AdConfiguration(
            enabled = true,
            cooldownSeconds = 0,
            maxPerSession = Int.MAX_VALUE,
            maxPerDay = Int.MAX_VALUE,
            requiresUserAction = false,
            eligibleForFreeUsers = true,
            eligibleForPremiumUsers = false,
        )

    private fun interstitialConfig(
        cooldown: Long,
        maxSession: Int,
        maxDay: Int,
    ) = AdConfiguration(
        enabled = true,
        cooldownSeconds = cooldown,
        maxPerSession = maxSession,
        maxPerDay = maxDay,
        requiresUserAction = false,
        eligibleForFreeUsers = true,
        eligibleForPremiumUsers = false,
    )

    private fun rewardedConfig(
        enabled: Boolean = true,
        cooldown: Long,
        maxSession: Int,
        maxDay: Int,
    ) = AdConfiguration(
        enabled = enabled,
        cooldownSeconds = cooldown,
        maxPerSession = maxSession,
        maxPerDay = maxDay,
        requiresUserAction = true,
        eligibleForFreeUsers = true,
        // auto-grant, B.9
        eligibleForPremiumUsers = true,
    )

    private fun appOpenConfig() =
        AdConfiguration(
            enabled = false,
            cooldownSeconds = 600,
            maxPerSession = 1,
            maxPerDay = 4,
            requiresUserAction = false,
            eligibleForFreeUsers = true,
            eligibleForPremiumUsers = false,
        )
}

/**
 * Full ads configuration snapshot, merged from Remote Config + defaults.
 * Exposed as a Flow by [AdRemoteConfig].
 */
data class AdConfig(
    val adsEnabled: Boolean = DefaultAdConfig.ADS_ENABLED,
    val bannerEnabled: Boolean = DefaultAdConfig.BANNER_ENABLED,
    val interstitialEnabled: Boolean = DefaultAdConfig.INTERSTITIAL_ENABLED,
    val rewardedEnabled: Boolean = DefaultAdConfig.REWARDED_ENABLED,
    val nativeEnabled: Boolean = DefaultAdConfig.NATIVE_ENABLED,
    val appOpenEnabled: Boolean = DefaultAdConfig.APP_OPEN_ENABLED,
    val interstitialCooldownSeconds: Long = DefaultAdConfig.INTERSTITIAL_COOLDOWN_SECONDS,
    val interstitialSessionLimit: Int = DefaultAdConfig.INTERSTITIAL_SESSION_LIMIT,
    val interstitialDailyLimit: Int = DefaultAdConfig.INTERSTITIAL_DAILY_LIMIT,
    val rewardedCooldownSeconds: Long = DefaultAdConfig.REWARDED_COOLDOWN_SECONDS,
    val firstSessionGraceMinutes: Long = DefaultAdConfig.FIRST_SESSION_GRACE_MINUTES,
    val minActionsBeforeFirst: Int = DefaultAdConfig.MIN_ACTIONS_BEFORE_FIRST,
    val premiumRewardAutoGrant: Boolean = DefaultAdConfig.PREMIUM_REWARD_AUTO_GRANT,
    val tagForChildDirectedTreatment: Boolean = DefaultAdConfig.TAG_FOR_CHILD_DIRECTED_TREATMENT,
    val tagForUnderAgeOfConsent: Boolean = DefaultAdConfig.TAG_FOR_UNDER_AGE_OF_CONSENT,
    val placementConfigs: Map<AdPlacement, AdConfiguration> = DefaultAdConfig.placementConfigs,
    val providerAdmobEnabled: Boolean = DefaultAdConfig.PROVIDER_ADMOB_ENABLED,
    val providerAdmobPriority: Int = DefaultAdConfig.PROVIDER_ADMOB_PRIORITY,
    val providerUnityEnabled: Boolean = DefaultAdConfig.PROVIDER_UNITY_ENABLED,
    val providerUnityPriority: Int = DefaultAdConfig.PROVIDER_UNITY_PRIORITY,
    val providerMetaEnabled: Boolean = DefaultAdConfig.PROVIDER_META_ENABLED,
    val providerMetaPriority: Int = DefaultAdConfig.PROVIDER_META_PRIORITY,
    val providerApplovinEnabled: Boolean = DefaultAdConfig.PROVIDER_APPLOVIN_ENABLED,
    val providerApplovinPriority: Int = DefaultAdConfig.PROVIDER_APPLOVIN_PRIORITY,
) {
    /** Get the config for a specific placement, falling back to defaults. */
    fun placementConfig(placement: AdPlacement): AdConfiguration =
        placementConfigs[placement] ?: DefaultAdConfig.placementConfigs.getValue(placement)

    /** Whether a given ad type is globally enabled. */
    fun isTypeEnabled(adType: AdType): Boolean =
        when (adType) {
            AdType.BANNER -> bannerEnabled
            AdType.INTERSTITIAL -> interstitialEnabled
            AdType.REWARDED -> rewardedEnabled
            AdType.NATIVE -> nativeEnabled
            AdType.APP_OPEN -> appOpenEnabled
            AdType.REWARDED_INTERSTITIAL -> rewardedEnabled
        }
}
