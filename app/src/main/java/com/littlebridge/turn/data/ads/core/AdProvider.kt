package com.littlebridge.turn.data.ads.core

import android.content.Context

/**
 * Provider abstraction (PRD §5). Every ad network implements this interface.
 * The application layer never imports a specific SDK — it only talks to
 * [AdsManager] which delegates to [com.littlebridge.turn.data.ads.orchestrator.AdOrchestrator],
 * which tries providers in priority order via [com.littlebridge.turn.data.ads.registry.AdProviderRegistry].
 *
 * To add a new provider:
 *  1. Implement this interface in `data/ads/providers/<name>/`
 *  2. Register in `AdProviderRegistry`
 *  3. Add remote config keys: `provider_<name>_enabled`, `provider_<name>_priority`
 *  4. Add test ad unit IDs
 *  5. Add analytics mapping
 *  6. Test fallback
 *
 * No screen changes needed — the orchestrator handles the waterfall automatically.
 */
interface AdProvider {
    /** Stable identifier for this provider (e.g. "admob", "unity", "meta"). */
    val providerId: String

    /** Initialize the provider SDK. Must be safe to call multiple times. */
    fun initialize(context: Context)

    /** Whether the SDK has completed initialization. */
    fun isInitialized(): Boolean

    /** Whether this provider can serve the given ad type. */
    fun isAvailable(adType: AdType): Boolean

    /**
     * Load a banner ad. Returns the loaded ad object (provider-specific)
     * wrapped in [AdLoadResult.Loaded], or a failure.
     */
    suspend fun loadBanner(request: AdRequest): AdLoadResult

    /** Load an interstitial ad. */
    suspend fun loadInterstitial(request: AdRequest): AdLoadResult

    /** Load a rewarded ad. */
    suspend fun loadRewarded(request: AdRequest): AdLoadResult

    /** Load a native ad. */
    suspend fun loadNative(request: AdRequest): AdLoadResult

    /**
     * Show a previously loaded ad. The [adObject] is the provider-specific
     * object returned by the load method. Callbacks fire on the main thread.
     *
     * @param adObject The loaded ad from [AdLoadResult.Loaded].
     * @param onShown Called when the ad is displayed.
     * @param onDismissed Called when the ad is closed (by user or after completion).
     * @param onReward Called only on validated reward completion (rewarded ads only).
     *   Never called for non-rewarded types. Never called on adStarted.
     * @param onFailed Called if the show fails.
     */
    fun showAd(
        adObject: Any,
        onShown: () -> Unit = {},
        onDismissed: () -> Unit = {},
        onReward: () -> Unit = {},
        onFailed: (AdFailureReason) -> Unit = {},
    )

    /** Release all resources held by this provider. */
    fun destroy()
}
