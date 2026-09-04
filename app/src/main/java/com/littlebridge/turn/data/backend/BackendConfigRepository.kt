package com.littlebridge.turn.data.backend

/**
 * Backend-backed configuration repository.
 *
 * Fetches ad placement flags and premium feature flags from the
 * Render backend. These can be toggled at runtime from the admin
 * dashboard without an app update.
 *
 * Falls back to defaults (all enabled / all disabled) when the
 * backend is unreachable.
 */
class BackendConfigRepository(
    private val client: BackendClient,
) {
    /** Set after construction to enable preloaded cache lookups (avoids circular DI). */
    var preloader: BackendPreloader? = null

    /** Cache TTL in milliseconds (5 minutes). */
    private val cacheTtlMs = 5 * 60 * 1000L

    private var adConfigCache: List<BackendAdConfig>? = null
    private var adConfigCacheTime: Long = 0L

    private var premiumConfigCache: Map<String, String>? = null
    private var premiumConfigCacheTime: Long = 0L

    /** Get all ad placement configs. Uses preloaded cache, then backend, then defaults. */
    suspend fun getAdConfigs(): List<BackendAdConfig> {
        // Use preloaded data if available
        preloader?.let { if (it.isReady && it.adConfigs.isNotEmpty()) return it.adConfigs }

        val now = System.currentTimeMillis()
        val cached = adConfigCache
        if (cached != null && now - adConfigCacheTime < cacheTtlMs) {
            return cached
        }

        val response = client.get("/config/ads")
        val configs = client.decode<List<BackendAdConfig>>(response)
        if (configs != null) {
            adConfigCache = configs
            adConfigCacheTime = now
            return configs
        }
        // Return cached even if stale, or empty if never fetched
        return cached ?: emptyList()
    }

    /** Check if a specific ad placement is enabled. */
    suspend fun isAdEnabled(placement: String): Boolean {
        val configs = getAdConfigs()
        return configs.find { it.placement == placement }?.enabled ?: true
    }

    /** Get cooldown seconds for a placement. */
    suspend fun getAdCooldown(placement: String): Int {
        val configs = getAdConfigs()
        return configs.find { it.placement == placement }?.cooldownSeconds ?: 60
    }

    /** Get all premium config key-values. Uses preloaded cache, then backend. */
    suspend fun getPremiumConfigs(): Map<String, String> {
        // Use preloaded data if available
        preloader?.let { if (it.isReady && it.premiumConfigs.isNotEmpty()) return it.premiumConfigs }

        val now = System.currentTimeMillis()
        val cached = premiumConfigCache
        if (cached != null && now - premiumConfigCacheTime < cacheTtlMs) {
            return cached
        }

        val response = client.get("/config/premium")
        val configs = client.decode<List<BackendPremiumConfig>>(response)
        if (configs != null) {
            val map = configs.associate { it.key to it.value }
            premiumConfigCache = map
            premiumConfigCacheTime = now
            return map
        }
        return cached ?: emptyMap()
    }

    /** Check if a specific premium feature is enabled. */
    suspend fun isPremiumFeatureEnabled(key: String): Boolean {
        val configs = getPremiumConfigs()
        return configs[key]?.toBooleanStrictOrNull() ?: false
    }

    /** Get a specific premium config value. */
    suspend fun getPremiumValue(key: String): String? {
        val configs = getPremiumConfigs()
        return configs[key]
    }

    /** Force refresh caches on next access. */
    fun invalidateCache() {
        adConfigCache = null
        adConfigCacheTime = 0L
        premiumConfigCache = null
        premiumConfigCacheTime = 0L
    }
}
