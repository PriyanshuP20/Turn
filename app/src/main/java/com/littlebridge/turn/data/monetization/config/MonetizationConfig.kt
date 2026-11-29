package com.littlebridge.turn.data.monetization.config

import android.content.Context
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.data.remoteconfig.RemoteConfigOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
 */
class MonetizationConfig(
    context: Context,
) {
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

    /** Null when Firebase isn't configured — the app must still boot. */
    private val remoteConfig: FirebaseRemoteConfig? =
        runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()

    private val _config = MutableStateFlow(MonetizationFlags())
    val config: StateFlow<MonetizationFlags> = _config.asStateFlow()

    init {
        remoteConfig?.let { rc ->
            val settings =
                FirebaseRemoteConfigSettings
                    .Builder()
                    .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                    .build()
            rc.setConfigSettingsAsync(settings)
            rc.setDefaultsAsync(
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
    }

    /** Fetch remote config and update flags. */
    suspend fun fetchAndActivate(): MonetizationFlags {
        val rc = remoteConfig ?: return _config.value
        return try {
            RemoteConfigOwner.fetchAndActivate()
            val flags =
                MonetizationFlags(
                    paymentsEnabled = rc.getBoolean(KEY_PAYMENTS_ENABLED),
                    premiumEnabled = rc.getBoolean(KEY_PREMIUM_ENABLED),
                    subscriptionsEnabled = rc.getBoolean(KEY_SUBSCRIPTIONS_ENABLED),
                    lifetimeEnabled = rc.getBoolean(KEY_LIFETIME_ENABLED),
                    removeAdsEnabled = rc.getBoolean(KEY_REMOVE_ADS_ENABLED),
                    premiumMonthlyProductId = rc.getString(KEY_PREMIUM_MONTHLY_ID),
                    premiumYearlyProductId = rc.getString(KEY_PREMIUM_YEARLY_ID),
                    lifetimeProductId = rc.getString(KEY_LIFETIME_ID),
                    removeAdsProductId = rc.getString(KEY_REMOVE_ADS_ID),
                )
            _config.value = flags
            Log.d(TAG, "Fetched monetization config: $flags")
            flags
        } catch (e: Exception) {
            Log.w(TAG, "Remote config fetch failed — using defaults: ${e.message}")
            _config.value
        }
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
