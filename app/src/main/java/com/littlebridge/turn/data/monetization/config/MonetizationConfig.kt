package com.littlebridge.turn.data.monetization.config

import android.content.Context
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.data.backend.BackendConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Remote Config reader for payment feature flags (PREMIUM_USER_FLOW_SPEC §4).
 *
 * Keys:
 *   payments_enabled        (Boolean) — master kill switch
 *   premium_enabled         (Boolean) — enable premium products
 *   subscriptions_enabled   (Boolean) — enable monthly/yearly
 *   lifetime_enabled        (Boolean) — enable lifetime purchase
 *   remove_ads_enabled      (Boolean) — enable standalone remove-ads
 *   premium_monthly_product_id  (String) — Play Console product ID
 *   premium_yearly_product_id   (String) — Play Console product ID
 *   lifetime_product_id         (String) — Play Console product ID
 *   remove_ads_product_id       (String) — Play Console product ID
 *
 * Prices are NEVER set here — they come from Play Billing API.
 *
 * Additionally merges backend premium config from the Render admin
 * dashboard, which takes priority over Firebase Remote Config. This
 * allows operators to toggle premium features at runtime without a
 * Firebase Remote Config update.
 */
class MonetizationConfig(context: Context) {

    companion object {
        private const val TAG = "MonetizationConfig"
        private const val KEY_PAYMENTS_ENABLED = "payments_enabled"
        private const val KEY_PREMIUM_ENABLED = "premium_enabled"
        private const val KEY_SUBSCRIPTIONS_ENABLED = "subscriptions_enabled"
        private const val KEY_LIFETIME_ENABLED = "lifetime_enabled"
        private const val KEY_REMOVE_ADS_ENABLED = "remove_ads_enabled"
        private const val KEY_PREMIUM_MONTHLY_ID = "premium_monthly_product_id"
        private const val KEY_PREMIUM_YEARLY_ID = "premium_yearly_product_id"
        private const val KEY_LIFETIME_ID = "lifetime_product_id"
        private const val KEY_REMOVE_ADS_ID = "remove_ads_product_id"
    }

    /** Optional backend config repository for admin-controlled premium overrides. */
    var backendConfigRepository: BackendConfigRepository? = null

    /** Optional preloader for instant cache reads (zero API calls). */
    var backendPreloader: com.littlebridge.turn.data.backend.BackendPreloader? = null

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    private val _config = MutableStateFlow(MonetizationFlags())
    val config: StateFlow<MonetizationFlags> = _config.asStateFlow()

    init {
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(
            mapOf(
                KEY_PAYMENTS_ENABLED to false,
                KEY_PREMIUM_ENABLED to false,
                KEY_SUBSCRIPTIONS_ENABLED to false,
                KEY_LIFETIME_ENABLED to false,
                KEY_REMOVE_ADS_ENABLED to false,
                KEY_PREMIUM_MONTHLY_ID to "premium_monthly",
                KEY_PREMIUM_YEARLY_ID to "premium_yearly",
                KEY_LIFETIME_ID to "premium_lifetime",
                KEY_REMOVE_ADS_ID to "remove_ads",
            ),
        )
    }

    /** Fetch remote config and update flags. Backend overrides take priority. */
    suspend fun fetchAndActivate(): MonetizationFlags {
        var flags = try {
            remoteConfig.fetchAndActivate().await()
            MonetizationFlags(
                paymentsEnabled = remoteConfig.getBoolean(KEY_PAYMENTS_ENABLED),
                premiumEnabled = remoteConfig.getBoolean(KEY_PREMIUM_ENABLED),
                subscriptionsEnabled = remoteConfig.getBoolean(KEY_SUBSCRIPTIONS_ENABLED),
                lifetimeEnabled = remoteConfig.getBoolean(KEY_LIFETIME_ENABLED),
                removeAdsEnabled = remoteConfig.getBoolean(KEY_REMOVE_ADS_ENABLED),
                premiumMonthlyProductId = remoteConfig.getString(KEY_PREMIUM_MONTHLY_ID),
                premiumYearlyProductId = remoteConfig.getString(KEY_PREMIUM_YEARLY_ID),
                lifetimeProductId = remoteConfig.getString(KEY_LIFETIME_ID),
                removeAdsProductId = remoteConfig.getString(KEY_REMOVE_ADS_ID),
            )
        } catch (e: Exception) {
            Log.w(TAG, "Remote config fetch failed — using defaults: ${e.message}")
            _config.value
        }

        // Merge backend overrides (admin dashboard takes priority).
        flags = applyBackendOverrides(flags)
        _config.value = flags
        Log.d(TAG, "Fetched monetization config: $flags")
        return flags
    }

    /**
     * Merge backend premium config overrides into the given [MonetizationFlags].
     * Backend boolean flags and product IDs take priority over Firebase
     * Remote Config values.
     */
    private suspend fun applyBackendOverrides(flags: MonetizationFlags): MonetizationFlags {
        // Use preloaded cache if available (zero API calls)
        val preloader = backendPreloader
        if (preloader?.isReady == true && preloader.premiumConfigs.isNotEmpty()) {
            return mergePremiumConfigs(flags, preloader.premiumConfigs)
        }

        val backend = backendConfigRepository ?: return flags
        val backendConfigs = runCatching { backend.getPremiumConfigs() }.getOrDefault(emptyMap())
        if (backendConfigs.isEmpty()) return flags
        return mergePremiumConfigs(flags, backendConfigs)
    }

    private fun mergePremiumConfigs(flags: MonetizationFlags, backendConfigs: Map<String, String>): MonetizationFlags {
        return flags.copy(
            paymentsEnabled = backendConfigs["payments_enabled"]?.toBooleanStrictOrNull() ?: flags.paymentsEnabled,
            premiumEnabled = backendConfigs["premium_enabled"]?.toBooleanStrictOrNull() ?: flags.premiumEnabled,
            subscriptionsEnabled = backendConfigs["subscriptions_enabled"]?.toBooleanStrictOrNull() ?: flags.subscriptionsEnabled,
            lifetimeEnabled = backendConfigs["lifetime_enabled"]?.toBooleanStrictOrNull() ?: flags.lifetimeEnabled,
            removeAdsEnabled = backendConfigs["remove_ads_enabled"]?.toBooleanStrictOrNull() ?: flags.removeAdsEnabled,
            premiumMonthlyProductId = backendConfigs["premium_monthly_id"] ?: flags.premiumMonthlyProductId,
            premiumYearlyProductId = backendConfigs["premium_yearly_id"] ?: flags.premiumYearlyProductId,
            lifetimeProductId = backendConfigs["premium_lifetime_id"] ?: flags.lifetimeProductId,
            removeAdsProductId = backendConfigs["remove_ads_id"] ?: flags.removeAdsProductId,
        )
    }
}

/**
 * Remote-controlled payment feature flags.
 * All default to false — payments must be explicitly enabled remotely.
 */
data class MonetizationFlags(
    val paymentsEnabled: Boolean = false,
    val premiumEnabled: Boolean = false,
    val subscriptionsEnabled: Boolean = false,
    val lifetimeEnabled: Boolean = false,
    val removeAdsEnabled: Boolean = false,
    val premiumMonthlyProductId: String = "premium_monthly",
    val premiumYearlyProductId: String = "premium_yearly",
    val lifetimeProductId: String = "premium_lifetime",
    val removeAdsProductId: String = "remove_ads",
) {
    /** True if the premium screen should be accessible at all. */
    val isPremiumScreenAvailable: Boolean
        get() = paymentsEnabled && (premiumEnabled || lifetimeEnabled || removeAdsEnabled)
}
