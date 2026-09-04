package com.littlebridge.turn.data.ads.remoteconfig

import android.content.Context
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.backend.BackendConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Fetches ads config from Firebase Remote Config and merges with [DefaultAdConfig]
 * (PRD §37 / B.8). If fetch fails → local defaults. App never unusable.
 *
 * Additionally merges backend ad config from the Render admin dashboard,
 * which takes priority over Remote Config for per-placement enabled flags
 * and cooldowns. This allows operators to toggle ad placements at runtime
 * without a Firebase Remote Config update.
 *
 * The 47 Remote Config keys were published to Firebase project `turn-b4f1c`
 * (version 1). All values are tunable at runtime without an app release.
 */
class AdRemoteConfig(context: Context) {
    private val applicationContext = context.applicationContext

    /** Optional backend config repository for admin-controlled ad overrides. */
    var backendConfigRepository: BackendConfigRepository? = null

    /** Optional preloader for instant cache reads (zero API calls). */
    var backendPreloader: com.littlebridge.turn.data.backend.BackendPreloader? = null

    private val remoteConfig: FirebaseRemoteConfig? by lazy {
        runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()
    }

    private val _config = MutableStateFlow(AdConfig())
    val config: StateFlow<AdConfig> = _config.asStateFlow()

    init {
        // Configure fetch settings — short timeout for first fetch, minimum interval for refreshes.
        remoteConfig?.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600L) // 1 hour
                .build(),
        )
    }

    /**
     * Fetch and activate the remote config. Merges over defaults.
     * Safe to call from a background coroutine — never blocks the UI.
     * On any failure, the current config (defaults or last successful fetch) remains.
     */
    suspend fun fetchAndActivate() {
        val rc = remoteConfig ?: run {
            // No Firebase available — use defaults, then try backend.
            var cfg = AdConfig()
            cfg = applyBackendOverrides(cfg)
            _config.value = cfg
            return
        }

        var config = AdConfig()
        runCatching {
            rc.fetchAndActivate().await()
        }.onSuccess { activated ->
            if (activated) {
                config = parseRemoteConfig(rc)
            }
        }.onFailure {
            // Fetch failed — keep current config (defaults or last successful).
            // App remains fully usable.
            config = _config.value
        }

        // Merge backend overrides (admin dashboard takes priority).
        config = applyBackendOverrides(config)
        _config.value = config
    }

    /**
     * Merge backend ad config overrides into the given [AdConfig].
     * Backend per-placement enabled flags and cooldowns take priority
     * over Firebase Remote Config values.
     */
    private suspend fun applyBackendOverrides(config: AdConfig): AdConfig {
        // Use preloaded cache if available (zero API calls)
        val preloader = backendPreloader
        if (preloader?.isReady == true && preloader.adConfigs.isNotEmpty()) {
            return mergeAdConfigs(config, preloader.adConfigs)
        }

        val backend = backendConfigRepository ?: return config
        val backendConfigs = runCatching { backend.getAdConfigs() }.getOrDefault(emptyList())
        if (backendConfigs.isEmpty()) return config
        return mergeAdConfigs(config, backendConfigs)
    }

    private fun mergeAdConfigs(config: AdConfig, backendConfigs: List<com.littlebridge.turn.data.backend.BackendAdConfig>): AdConfig {
        val placementMap = backendConfigs.associateBy { it.placement }
        val updatedPlacements = config.placementConfigs.toMutableMap()

        for (placement in AdPlacement.entries) {
            val backendCfg = placementMap[placement.name] ?: continue
            val default = updatedPlacements.getValue(placement)
            updatedPlacements[placement] = default.copy(
                enabled = backendCfg.enabled,
                cooldownSeconds = backendCfg.cooldownSeconds.toLong(),
            )
        }

        return config.copy(placementConfigs = updatedPlacements)
    }

    /** Parse all Remote Config keys into an [AdConfig], falling back to defaults. */
    private fun parseRemoteConfig(rc: FirebaseRemoteConfig): AdConfig {
        fun bool(key: String, default: Boolean): Boolean =
            runCatching { rc.getBoolean(key) }.getOrDefault(default)

        fun long(key: String, default: Long): Long =
            runCatching { rc.getLong(key) }.getOrDefault(default)

        fun int(key: String, default: Int): Int =
            runCatching { rc.getLong(key).toInt() }.getOrDefault(default)

        // Parse per-placement overrides
        val placements = DefaultAdConfig.placementConfigs.toMutableMap()
        for (placement in AdPlacement.entries) {
            val prefix = "placement_${placement.name.lowercase()}_"
            val default = DefaultAdConfig.placementConfigs.getValue(placement)
            placements[placement] = AdConfiguration(
                enabled = bool("${prefix}enabled", default.enabled),
                cooldownSeconds = long("${prefix}cooldown", default.cooldownSeconds),
                maxPerSession = int("${prefix}max_session", default.maxPerSession),
                maxPerDay = int("${prefix}max_day", default.maxPerDay),
                requiresUserAction = default.requiresUserAction,
                eligibleForFreeUsers = default.eligibleForFreeUsers,
                eligibleForPremiumUsers = default.eligibleForPremiumUsers,
            )
        }

        return AdConfig(
            adsEnabled = bool("ads_enabled", DefaultAdConfig.ADS_ENABLED),
            bannerEnabled = bool("banner_enabled", DefaultAdConfig.BANNER_ENABLED),
            interstitialEnabled = bool("interstitial_enabled", DefaultAdConfig.INTERSTITIAL_ENABLED),
            rewardedEnabled = bool("rewarded_enabled", DefaultAdConfig.REWARDED_ENABLED),
            nativeEnabled = bool("native_enabled", DefaultAdConfig.NATIVE_ENABLED),
            appOpenEnabled = bool("app_open_enabled", DefaultAdConfig.APP_OPEN_ENABLED),
            interstitialCooldownSeconds = long("interstitial_cooldown", DefaultAdConfig.INTERSTITIAL_COOLDOWN_SECONDS),
            interstitialSessionLimit = int("interstitial_session_limit", DefaultAdConfig.INTERSTITIAL_SESSION_LIMIT),
            interstitialDailyLimit = int("interstitial_daily_limit", DefaultAdConfig.INTERSTITIAL_DAILY_LIMIT),
            rewardedCooldownSeconds = long("rewarded_cooldown", DefaultAdConfig.REWARDED_COOLDOWN_SECONDS),
            firstSessionGraceMinutes = long("first_session_grace_minutes", DefaultAdConfig.FIRST_SESSION_GRACE_MINUTES),
            minActionsBeforeFirst = int("min_actions_before_first", DefaultAdConfig.MIN_ACTIONS_BEFORE_FIRST),
            premiumRewardAutoGrant = bool("premium_reward_auto_grant", DefaultAdConfig.PREMIUM_REWARD_AUTO_GRANT),
            tagForChildDirectedTreatment = bool("tag_for_child_directed_treatment", DefaultAdConfig.TAG_FOR_CHILD_DIRECTED_TREATMENT),
            tagForUnderAgeOfConsent = bool("tag_for_under_age_of_consent", DefaultAdConfig.TAG_FOR_UNDER_AGE_OF_CONSENT),
            placementConfigs = placements,
            providerAdmobEnabled = bool("provider_admob_enabled", DefaultAdConfig.PROVIDER_ADMOB_ENABLED),
            providerAdmobPriority = int("provider_admob_priority", DefaultAdConfig.PROVIDER_ADMOB_PRIORITY),
            providerUnityEnabled = bool("provider_unity_enabled", DefaultAdConfig.PROVIDER_UNITY_ENABLED),
            providerUnityPriority = int("provider_unity_priority", DefaultAdConfig.PROVIDER_UNITY_PRIORITY),
            providerMetaEnabled = bool("provider_meta_enabled", DefaultAdConfig.PROVIDER_META_ENABLED),
            providerMetaPriority = int("provider_meta_priority", DefaultAdConfig.PROVIDER_META_PRIORITY),
            providerApplovinEnabled = bool("provider_applovin_enabled", DefaultAdConfig.PROVIDER_APPLOVIN_ENABLED),
            providerApplovinPriority = int("provider_applovin_priority", DefaultAdConfig.PROVIDER_APPLOVIN_PRIORITY),
        )
    }
}
