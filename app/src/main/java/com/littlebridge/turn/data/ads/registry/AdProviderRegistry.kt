package com.littlebridge.turn.data.ads.registry

import com.littlebridge.turn.data.ads.core.AdProvider
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig

/**
 * Provider registry (PRD §5 / B.3).
 *
 * Stores all compiled-in providers with their enabled state and priority.
 * The orchestrator queries this to get the ordered list of providers to try.
 *
 * Runtime provider switching works by updating Remote Config:
 *   provider_<name>_enabled = true/false
 *   provider_<name>_priority = 1, 2, 3...
 *
 * Only providers whose SDKs are compiled into the app can be activated.
 * Remote Config cannot enable a provider that isn't registered here.
 */
class AdProviderRegistry {
    private val providers = mutableMapOf<String, AdProvider>()

    /** Register a provider. Must be called at app startup (TurnApplication). */
    fun register(provider: AdProvider) {
        providers[provider.providerId] = provider
    }

    /** Get all registered providers. */
    fun all(): List<AdProvider> = providers.values.toList()

    /**
     * Get providers sorted by priority (lowest number = highest priority),
     * filtered by enabled state from the current config.
     *
     * Only providers that are both registered AND enabled in config are returned.
     */
    fun getEnabledProvidersByPriority(config: AdConfig): List<AdProvider> {
        val priorityMap =
            mapOf(
                "admob" to (config.providerAdmobEnabled to config.providerAdmobPriority),
                "unity" to (config.providerUnityEnabled to config.providerUnityPriority),
                "meta" to (config.providerMetaEnabled to config.providerMetaPriority),
                "applovin" to (config.providerApplovinEnabled to config.providerApplovinPriority),
            )

        return providers.values
            .filter { provider ->
                val (enabled, _) = priorityMap[provider.providerId] ?: (false to Int.MAX_VALUE)
                enabled
            }
            .sortedBy { provider ->
                val (_, priority) = priorityMap[provider.providerId] ?: (false to Int.MAX_VALUE)
                priority
            }
    }

    /**
     * Get enabled providers that support a specific ad type, sorted by priority.
     */
    fun getProvidersForType(
        config: AdConfig,
        adType: AdType,
    ): List<AdProvider> =
        getEnabledProvidersByPriority(config)
            .filter { it.isAvailable(adType) }

    /** Get a specific provider by ID. */
    fun get(providerId: String): AdProvider? = providers[providerId]

    /** Whether a provider is registered. */
    fun isRegistered(providerId: String): Boolean = providers.containsKey(providerId)
}
