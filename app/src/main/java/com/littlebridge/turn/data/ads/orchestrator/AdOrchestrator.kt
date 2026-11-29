package com.littlebridge.turn.data.ads.orchestrator

import com.littlebridge.turn.data.ads.analytics.AdAnalytics
import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.core.AdFailureReason
import com.littlebridge.turn.data.ads.core.AdLoadResult
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdProvider
import com.littlebridge.turn.data.ads.core.AdRequest
import com.littlebridge.turn.data.ads.core.AdResult
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.adType
import com.littlebridge.turn.data.ads.preload.AdPreloader
import com.littlebridge.turn.data.ads.registry.AdProviderRegistry
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

/**
 * Ad orchestrator / waterfall (PRD §5 / B.3).
 *
 * Tries providers in priority order for a given placement:
 *  1. Check cache for a pre-loaded ad
 *  2. If not cached, try the highest-priority enabled provider
 *  3. If load fails or no fill, try the next provider (fallback)
 *  4. If all providers fail, return NotAvailable (user flow continues)
 *
 * Key guarantees:
 *  - Never blocks navigation — all operations are suspend or async
 *  - Fallback is automatic — screens don't know which provider served the ad
 *  - Analytics logs every step including fallbacks
 *  - If no provider can serve, the user continues without an ad
 */
class AdOrchestrator(
    private val registry: AdProviderRegistry,
    private val cache: AdCache,
    private val preloader: AdPreloader,
    private val analytics: AdAnalytics,
) {
    /**
     * Per-placement locks make load/show attempts single-flight. Without them
     * two callers racing on the same placement can request two ad objects or
     * show two ads, and the second dismiss can advance the caller's flow.
     * Separate maps avoid self-deadlock when [show] calls [load].
     */
    private val loadLocks = ConcurrentHashMap<AdPlacement, Mutex>()
    private val showLocks = ConcurrentHashMap<AdPlacement, Mutex>()

    /**
     * Load an ad for a placement, trying providers in priority order.
     * Stores the loaded ad in cache. Returns true if an ad is ready to show.
     */
    suspend fun load(
        config: AdConfig,
        placement: AdPlacement,
    ): Boolean =
        loadLocks.getOrPut(placement) { Mutex() }.withLock {
            // Check cache first
            if (cache.hasValid(placement)) return@withLock true

            val providers = registry.getProvidersForType(config, placement.adType)
            if (providers.isEmpty()) return@withLock false

            for (provider in providers) {
                analytics.logRequest(placement, provider.providerId)
                val loaded = preloader.preload(provider, config, placement)
                if (loaded) {
                    analytics.logLoaded(placement, provider.providerId)
                    return@withLock true
                } else {
                    analytics.logNoFill(placement, provider.providerId)
                }
            }
            false
        }

    /**
     * Show an ad for a placement. Must be called after [load] returned true,
     * or will attempt to load on demand.
     *
     * Callbacks fire on the main thread. The ad is consumed from cache on show.
     */
    suspend fun show(
        config: AdConfig,
        placement: AdPlacement,
        onShown: () -> Unit = {},
        onDismissed: () -> Unit = {},
        onReward: () -> Unit = {},
        onFailed: (AdFailureReason) -> Unit = {},
    ): AdResult {
        // Try to load if not cached
        if (!cache.hasValid(placement)) {
            val loaded = load(config, placement)
            if (!loaded) return AdResult.NotAvailable
        }

        val cached = cache.take(placement) ?: return AdResult.NotAvailable

        // A cached ad can only be shown by the provider that loaded it —
        // handing it to a different provider produces a foreign ad object.
        val providers = registry.getProvidersForType(config, placement.adType)
        val provider =
            providers.firstOrNull { it.providerId == cached.providerId }
                ?: return AdResult.NotAvailable

        provider.showAd(
            adObject = cached.adObject,
            onShown = {
                analytics.logShown(placement, provider.providerId)
                onShown()
            },
            onDismissed = {
                analytics.logDismissed(placement, provider.providerId)
                onDismissed()
            },
            onReward = {
                analytics.logRewardCompleted(placement, provider.providerId)
                onReward()
            },
            onFailed = { reason ->
                analytics.logShowFailed(placement, provider.providerId, reason)
                onFailed(reason)
            },
        )

        return AdResult.Shown
    }

    /**
     * Try to show an ad, falling back through providers if the first fails.
     * This is the full waterfall — cached preload first, then load + show
     * per provider.
     *
     * Failure semantics: the [AdResult] return value is the single failure
     * signal — AdsManager already calls its own onFailed on NotAvailable,
     * so this function takes no failure callback at all (a param would
     * invite double-firing).
     */
    suspend fun showWithFallback(
        config: AdConfig,
        placement: AdPlacement,
        onShown: () -> Unit = {},
        onDismissed: () -> Unit = {},
        onReward: () -> Unit = {},
    ): AdResult =
        showLocks.getOrPut(placement) { Mutex() }.withLock {
            showWithFallbackLocked(
                config,
                placement,
                ShowCallbacks(onShown, onDismissed, onReward),
            )
        }

    private suspend fun showWithFallbackLocked(
        config: AdConfig,
        placement: AdPlacement,
        callbacks: ShowCallbacks,
    ): AdResult {
        val providers = registry.getProvidersForType(config, placement.adType)
        if (providers.isEmpty()) return AdResult.NotAvailable

        // 1) Preload cache first — a cached ad was loaded earlier by one of
        //    these providers; without this the whole preload system is dead
        //    code and every show pays a fresh network load.
        tryCachedAd(cache.take(placement), providers, placement, callbacks)?.let { return it }

        // 2) Fresh waterfall: load then show per provider.
        // All providers failed — the caller surfaces failure via the result.
        return tryFreshProviders(providers, placement, callbacks)
    }

    /**
     * A cached ad may only be shown by the provider that loaded it. A stale
     * ad that fails to show is consumed and the fresh waterfall proceeds.
     */
    private suspend fun tryCachedAd(
        cached: AdCache.CachedAd?,
        providers: List<AdProvider>,
        placement: AdPlacement,
        callbacks: ShowCallbacks,
    ): AdResult? {
        if (cached == null) return null
        val provider = providers.firstOrNull { it.providerId == cached.providerId } ?: return null
        return when (
            awaitShow(
                provider,
                cached.adObject,
                placement,
                callbacks.onShown,
                callbacks.onDismissed,
                callbacks.onReward,
            )
        ) {
            ShowOutcome.DISMISSED -> AdResult.Shown
            is ShowOutcome.FAILED -> null
        }
    }

    /** Walk the provider waterfall until one ad is dismissed successfully. */
    private suspend fun tryFreshProviders(
        providers: List<AdProvider>,
        placement: AdPlacement,
        callbacks: ShowCallbacks,
    ): AdResult {
        for ((index, provider) in providers.withIndex()) {
            logProviderFallbackIfNeeded(index, providers, placement)
            analytics.logRequest(placement, provider.providerId)
            val loadResult = loadForProvider(provider, placement) ?: return AdResult.NotAvailable
            val adObject = mapLoadResult(loadResult, placement, provider) ?: continue
            val outcome =
                awaitShow(
                    provider,
                    adObject,
                    placement,
                    callbacks.onShown,
                    callbacks.onDismissed,
                    callbacks.onReward,
                )
            if (outcome == ShowOutcome.DISMISSED) return AdResult.Shown
        }
        return AdResult.NotAvailable
    }

    private fun logProviderFallbackIfNeeded(
        index: Int,
        providers: List<AdProvider>,
        placement: AdPlacement,
    ) {
        if (index > 0) {
            analytics.logProviderFallback(placement, providers[index - 1].providerId, providers[index].providerId)
        }
    }

    /** Null means the placement's ad type is not supported by any provider. */
    private suspend fun loadForProvider(
        provider: AdProvider,
        placement: AdPlacement,
    ): AdLoadResult? {
        val request = AdRequest(placement = placement)
        return when (placement.adType) {
            AdType.BANNER -> provider.loadBanner(request)
            AdType.INTERSTITIAL -> provider.loadInterstitial(request)
            AdType.REWARDED -> provider.loadRewarded(request)
            AdType.NATIVE -> provider.loadNative(request)
            AdType.APP_OPEN -> provider.loadInterstitial(request)
            else -> null
        }
    }

    /** Maps a load result to the ad object, logging and skipping non-fills. */
    private fun mapLoadResult(
        result: AdLoadResult,
        placement: AdPlacement,
        provider: AdProvider,
    ): Any? =
        when (result) {
            is AdLoadResult.Loaded -> {
                analytics.logLoaded(placement, provider.providerId)
                result.adObject
            }

            AdLoadResult.NoFill -> {
                analytics.logNoFill(placement, provider.providerId)
                null
            }

            is AdLoadResult.Error -> {
                analytics.logLoadFailed(placement, provider.providerId, result.reason)
                null
            }
        }

    /**
     * Show [adObject] via [provider], suspending until dismiss/fail — with a
     * hard timeout so a provider that never calls back can't hang the user
     * flow forever.
     */
    private suspend fun awaitShow(
        provider: AdProvider,
        adObject: Any,
        placement: AdPlacement,
        onShown: () -> Unit,
        onDismissed: () -> Unit,
        onReward: () -> Unit,
    ): ShowOutcome {
        // Set when the timeout fires — callbacks arriving afterwards are
        // stale: the waterfall has already moved on, so they may log for
        // diagnostics but must NOT drive user-facing side effects (a late
        // dismiss would navigate atop a different screen; a late reward
        // would double-credit).
        val stale =
            java.util.concurrent.atomic
                .AtomicBoolean(false)
        return kotlinx.coroutines.withTimeoutOrNull(SHOW_TIMEOUT_MS) {
            suspendCancellableCoroutine<ShowOutcome> { cont ->
                var callbackFired = false
                // Atomic with the timeout's cancellation — no window where
                // the coroutine is dead but callbacks still read stale=false.
                cont.invokeOnCancellation { stale.set(true) }
                provider.showAd(
                    adObject = adObject,
                    onShown = {
                        analytics.logShown(placement, provider.providerId)
                        if (!stale.get()) onShown()
                        // Don't resume here — wait for dismiss/fail to know the ad finished
                    },
                    onDismissed = {
                        analytics.logDismissed(placement, provider.providerId)
                        if (!stale.get()) onDismissed()
                        if (cont.isActive && !callbackFired) {
                            callbackFired = true
                            cont.resume(ShowOutcome.DISMISSED)
                        }
                    },
                    onReward = {
                        analytics.logRewardCompleted(placement, provider.providerId)
                        if (!stale.get()) onReward()
                    },
                    onFailed = { reason ->
                        analytics.logShowFailed(placement, provider.providerId, reason)
                        if (cont.isActive && !callbackFired) {
                            callbackFired = true
                            cont.resume(ShowOutcome.FAILED(reason))
                        }
                    },
                )
            }
        } ?: run {
            // Provider never called back — treat as a show failure so the
            // waterfall can continue instead of hanging the caller.
            stale.set(true)
            analytics.logShowFailed(placement, provider.providerId, AdFailureReason.INTERNAL_ERROR)
            ShowOutcome.FAILED(AdFailureReason.INTERNAL_ERROR)
        }
    }

    /** Callback bundle passed through the waterfall helpers. */
    private data class ShowCallbacks(
        val onShown: () -> Unit,
        val onDismissed: () -> Unit,
        val onReward: () -> Unit,
    )

    /** Internal show outcome for suspendCancellableCoroutine. */
    private sealed class ShowOutcome {
        data object DISMISSED : ShowOutcome()

        data class FAILED(
            val reason: AdFailureReason,
        ) : ShowOutcome()
    }

    private companion object {
        /** Max wait for a provider's show callbacks (dismiss/fail). */
        const val SHOW_TIMEOUT_MS = 60_000L
    }
}
