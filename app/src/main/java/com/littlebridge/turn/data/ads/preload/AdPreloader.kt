package com.littlebridge.turn.data.ads.preload

import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdProvider
import com.littlebridge.turn.data.ads.core.AdRequest
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.adType
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig

/**
 * Preloads ads for likely-next placements (PRD §26).
 *
 * Strategy:
 *  - Banners: loaded on screen entry (via AdsBanner Composable)
 *  - Interstitials: preloaded when a level/game starts, so they're ready at completion
 *  - Rewarded: preloaded when the user enters a screen with a rewarded button
 *  - App-open: loaded on cold start
 *
 * Preloading is best-effort — if it fails, the show path will attempt a load on demand.
 */
class AdPreloader(
    private val cache: AdCache,
) {
    /**
     * Preload an ad using the given provider. If successful, caches the ad object.
     * Returns true if the ad is now cached and ready.
     */
    suspend fun preload(
        provider: AdProvider,
        config: AdConfig,
        placement: AdPlacement,
    ): Boolean {
        if (!config.isTypeEnabled(placement.adType)) return false
        if (!config.placementConfig(placement).enabled) return false
        if (!provider.isAvailable(placement.adType)) return false

        val request = AdRequest(placement = placement)
        val result =
            when (placement.adType) {
                AdType.BANNER -> provider.loadBanner(request)
                AdType.INTERSTITIAL -> provider.loadInterstitial(request)
                AdType.REWARDED -> provider.loadRewarded(request)
                AdType.NATIVE -> provider.loadNative(request)
                AdType.APP_OPEN -> provider.loadInterstitial(request)
                AdType.REWARDED_INTERSTITIAL -> provider.loadRewarded(request)
                else -> return false
            }

        return when (result) {
            is com.littlebridge.turn.data.ads.core.AdLoadResult.Loaded -> {
                cache.put(placement, result.adObject, provider.providerId)
                true
            }

            else -> {
                false
            }
        }
    }
}
