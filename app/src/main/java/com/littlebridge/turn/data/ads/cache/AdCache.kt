package com.littlebridge.turn.data.ads.cache

import com.littlebridge.turn.data.ads.core.AdPlacement
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory ad cache (PRD §26). Stores loaded ad objects per placement.
 *
 * Cache entries expire after [CACHE_TTL_MS] to avoid showing stale ads.
 * The cache is process-scoped — cleared on app death.
 */
class AdCache(
    private val ttlMillis: Long = CACHE_TTL_MS,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** A cached ad + the provider that loaded it — only that provider can show it. */
    data class CachedAd(
        val adObject: Any,
        val providerId: String,
    )

    private data class CacheEntry(
        val adObject: Any,
        val providerId: String,
        val loadedAt: Long,
    )

    private val cache = ConcurrentHashMap<AdPlacement, CacheEntry>()

    /** Store a loaded ad for a placement. */
    fun put(
        placement: AdPlacement,
        adObject: Any,
        providerId: String,
    ) {
        cache[placement] = CacheEntry(adObject, providerId, clock())
    }

    /** Get a cached ad if present and not expired. Returns null otherwise. */
    fun get(placement: AdPlacement): CachedAd? {
        val entry = cache[placement] ?: return null
        if (clock() - entry.loadedAt > ttlMillis) {
            cache.remove(placement)
            return null
        }
        return CachedAd(entry.adObject, entry.providerId)
    }

    /** Whether a valid (non-expired) ad is cached for this placement. */
    fun hasValid(placement: AdPlacement): Boolean = get(placement) != null

    /** Remove and return a cached ad (consumes it for showing). */
    fun take(placement: AdPlacement): CachedAd? {
        val entry = cache.remove(placement) ?: return null
        if (clock() - entry.loadedAt > ttlMillis) return null
        return CachedAd(entry.adObject, entry.providerId)
    }

    /** Remove a specific placement from cache. */
    fun invalidate(placement: AdPlacement) {
        cache.remove(placement)
    }

    /** Clear all cached ads. */
    fun clear() {
        cache.clear()
    }

    companion object {
        private const val CACHE_TTL_MS = 5 * 60 * 1000L // 5 minutes
    }
}
