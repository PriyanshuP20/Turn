package com.littlebridge.turn.data.ads.remoteconfig

import android.content.Context
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.remoteconfig.RemoteConfigOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Fetches ads config from Firebase Remote Config and merges with [DefaultAdConfig]
 * (PRD §37 / B.8). If fetch fails → local defaults. App never unusable.
 *
 * The Remote Config parameters are defined in the checked-in `remoteconfig.json`
 * template. Publishing them to Firebase project `turn-b4f1c` requires approval
 * in the Firebase console — nothing is live until that approval is granted.
 * Once published, all values are tunable at runtime without an app release.
 */
class AdRemoteConfig(
    context: Context,
) {
    private val applicationContext = context.applicationContext

    private val remoteConfig: FirebaseRemoteConfig? by lazy {
        runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()
    }

    private val _config = MutableStateFlow(AdConfig())
    val config: StateFlow<AdConfig> = _config.asStateFlow()

    init {
        // Configure fetch settings — short timeout for first fetch, minimum interval for refreshes.
        remoteConfig?.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings
                .Builder()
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
        val rc =
            remoteConfig ?: run {
                // No Firebase available — use defaults.
                _config.value = AdConfig()
                return
            }

        runCatching {
            RemoteConfigOwner.fetchAndActivate()
        }.onSuccess { activated ->
            applyFetchResult(FirebaseAdConfigSource(rc), activated)
        }.onFailure {
            // Fetch failed — keep current config (defaults or last successful).
            // App remains fully usable.
        }
    }

    /**
     * Applies the currently active Remote Config values to [_config].
     *
     * [activated] reports whether this particular fetch activated a newly
     * downloaded template. It must not gate parsing: when it is false,
     * `getValue()` still returns the published template activated by an
     * earlier fetch. Applying values in both cases stops returning users from
     * silently running defaults while a published template is active
     * (audit issue P0-1).
     */
    internal fun applyFetchResult(
        source: AdConfigSource,
        activated: Boolean,
    ) {
        // Both outcomes read the same active source; the distinction is only
        // which fetch made those published values active.
        val activeConfig =
            if (activated) {
                parseAdConfig(source) // activated by this fetch
            } else {
                parseAdConfig(source) // activated by an earlier fetch
            }
        _config.value = activeConfig
    }
}

/** Abstract source of Remote Config values so parsing can be unit-tested. */
internal interface AdConfigSource {
    fun isConfigured(key: String): Boolean

    fun boolean(key: String): Boolean

    fun long(key: String): Long
}

/** [AdConfigSource] backed by Firebase Remote Config. */
internal class FirebaseAdConfigSource(
    private val rc: FirebaseRemoteConfig,
) : AdConfigSource {
    override fun isConfigured(key: String): Boolean = rc.getValue(key).source != FirebaseRemoteConfig.VALUE_SOURCE_STATIC

    override fun boolean(key: String): Boolean = rc.getBoolean(key)

    override fun long(key: String): Long = rc.getLong(key)
}

/** Parse all Remote Config keys into an [AdConfig], falling back to defaults. */
internal fun parseAdConfig(source: AdConfigSource): AdConfig {
    // A key ABSENT from the remote template returns SOURCE_STATIC with the
    // SDK's zero value (false/0) — not our default. Treat STATIC as
    // "not configured" so a missing key can never silently disable ads
    // (root cause of the per-device ads lottery: devices where the fetch
    // succeeded got adsEnabled=false, fetch-failure devices kept true).
    fun bool(
        key: String,
        default: Boolean,
    ): Boolean =
        if (!source.isConfigured(key)) {
            default
        } else {
            runCatching { source.boolean(key) }.getOrDefault(default)
        }

    fun long(
        key: String,
        default: Long,
    ): Long =
        if (!source.isConfigured(key)) {
            default
        } else {
            runCatching { source.long(key) }.getOrDefault(default)
        }

    fun int(
        key: String,
        default: Int,
    ): Int =
        if (!source.isConfigured(key)) {
            default
        } else {
            runCatching { source.long(key).toInt() }.getOrDefault(default)
        }

    // Parse per-placement overrides
    val placements = DefaultAdConfig.placementConfigs.toMutableMap()
    for (placement in AdPlacement.entries) {
        val prefix = "placement_${placement.name.lowercase()}_"
        val default = DefaultAdConfig.placementConfigs.getValue(placement)
        placements[placement] =
            AdConfiguration(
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
