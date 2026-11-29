package com.littlebridge.turn.data.ads.providers.admob

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.littlebridge.turn.data.ads.consent.AdConsentManager
import com.littlebridge.turn.data.ads.consent.buildAdRequest
import com.littlebridge.turn.data.ads.consent.buildRequestConfiguration
import com.littlebridge.turn.data.ads.core.AdFailureReason
import com.littlebridge.turn.data.ads.core.AdLoadResult
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdProvider
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import com.littlebridge.turn.data.ads.core.AdRequest as TurnAdRequest

/**
 * AdMob provider implementation (PRD §5 / B.3).
 *
 * Implements [AdProvider] using the Google Mobile Ads SDK.
 * All SDK-specific code is isolated here — screens never import AdMob classes.
 *
 * Ad unit IDs:
 *  - Debug: Google test ad unit IDs (safe, always fill)
 *  - Release: Production ad unit IDs (replace placeholders)
 *
 * The provider queries [AdConsentManager] for consent state before making
 * ad requests, and applies the Remote Config TFCD/TFUA flags to the global
 * request configuration. The config flow is observed so banner-only sessions
 * get published flags too (P0-2 fix round).
 */
class AdMobProvider(
    private val context: Context,
    private val consentManager: AdConsentManager,
    private val isDebug: Boolean,
    private val activityProvider: () -> android.app.Activity? = { null },
    private val configFlow: StateFlow<AdConfig>? = null,
) : AdProvider {
    override val providerId: String = "admob"

    private var initialized = false
    private val configScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Ad unit IDs — test IDs for debug, production IDs for release
    private val bannerAdUnitId: String
        get() = if (isDebug) TEST_BANNER_ID else PROD_BANNER_ID

    private val interstitialAdUnitId: String
        get() = if (isDebug) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID

    private val rewardedAdUnitId: String
        get() = if (isDebug) TEST_REWARDED_ID else PROD_REWARDED_ID

    // Currently loaded ads (held until shown)
    private var loadedInterstitial: InterstitialAd? = null
    private var loadedRewarded: RewardedAd? = null

    override fun initialize(context: Context) {
        if (initialized) return
        MobileAds.initialize(context) {
            initialized = true
        }
        // Applies RC privacy flags and, in debug builds, registers test
        // devices so test ads always fill (IDs from AdMob logcat).
        applyRequestConfiguration()
        // Published Remote Config values may arrive after init; re-apply them
        // on every change, including for banner-only sessions.
        if (configFlow != null) {
            configScope.launch {
                configFlow.collect { config -> applyRequestConfiguration(config) }
            }
        }
        if (isDebug) {
            android.util.Log.d("AdMobProvider", "Registered ${TEST_DEVICE_IDS.size} test device(s)")
        }
    }

    override fun isInitialized(): Boolean = initialized

    override fun isAvailable(adType: AdType): Boolean =
        when (adType) {
            AdType.BANNER, AdType.INTERSTITIAL, AdType.REWARDED, AdType.APP_OPEN -> true

            AdType.NATIVE -> true

            // supported but disabled by default in config
            AdType.REWARDED_INTERSTITIAL -> false
        }

    override suspend fun loadBanner(request: TurnAdRequest): AdLoadResult {
        // Banner ads are loaded and displayed via AdView in the UI layer.
        // The AdView is created by AdsBanner Composable, not here.
        // This method returns a marker so the cache knows a banner is "ready".
        return AdLoadResult.Loaded(BannerAdToken(request.placement))
    }

    override suspend fun loadInterstitial(request: TurnAdRequest): AdLoadResult =
        suspendCancellableCoroutine { cont ->
            applyRequestConfiguration()
            val adRequest = buildAdRequest(consentManager.personalizedAllowed.value)
            InterstitialAd.load(
                context,
                interstitialAdUnitId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        loadedInterstitial = ad
                        if (cont.isActive) cont.resume(AdLoadResult.Loaded(ad))
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val reason = mapLoadError(error)
                        if (cont.isActive) cont.resume(AdLoadResult.Error(reason))
                    }
                },
            )
        }

    override suspend fun loadRewarded(request: TurnAdRequest): AdLoadResult =
        suspendCancellableCoroutine { cont ->
            applyRequestConfiguration()
            val adRequest = buildAdRequest(consentManager.personalizedAllowed.value)
            RewardedAd.load(
                context,
                rewardedAdUnitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        loadedRewarded = ad
                        if (cont.isActive) cont.resume(AdLoadResult.Loaded(ad))
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val reason = mapLoadError(error)
                        if (cont.isActive) cont.resume(AdLoadResult.Error(reason))
                    }
                },
            )
        }

    override suspend fun loadNative(request: TurnAdRequest): AdLoadResult {
        // Native ads use AdLoader — implementation deferred (native disabled by default)
        return AdLoadResult.NoFill
    }

    override fun showAd(
        adObject: Any,
        onShown: () -> Unit,
        onDismissed: () -> Unit,
        onReward: () -> Unit,
        onFailed: (AdFailureReason) -> Unit,
    ) {
        when (adObject) {
            is InterstitialAd -> {
                showInterstitial(adObject, onShown, onDismissed, onFailed)
            }

            is RewardedAd -> {
                showRewarded(adObject, onShown, onDismissed, onReward, onFailed)
            }

            is BannerAdToken -> { /* Banner is shown via AdView in UI */ }

            else -> {
                onFailed(AdFailureReason.INVALID_STATE)
            }
        }
    }

    private fun showInterstitial(
        ad: InterstitialAd,
        onShown: () -> Unit,
        onDismissed: () -> Unit,
        onFailed: (AdFailureReason) -> Unit,
    ) {
        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    onShown()
                }

                override fun onAdDismissedFullScreenContent() {
                    loadedInterstitial = null
                    onDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    loadedInterstitial = null
                    onFailed(mapShowError(error))
                }

                override fun onAdImpression() {}

                override fun onAdClicked() {}
            }

        val activity = findActivity(context)
        if (activity != null) {
            ad.show(activity)
        } else {
            onFailed(AdFailureReason.INVALID_STATE)
        }
    }

    private fun showRewarded(
        ad: RewardedAd,
        onShown: () -> Unit,
        onDismissed: () -> Unit,
        onReward: () -> Unit,
        onFailed: (AdFailureReason) -> Unit,
    ) {
        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    onShown()
                }

                override fun onAdDismissedFullScreenContent() {
                    loadedRewarded = null
                    onDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    loadedRewarded = null
                    onFailed(mapShowError(error))
                }

                override fun onAdImpression() {}

                override fun onAdClicked() {}
            }

        val activity = findActivity(context)
        if (activity != null) {
            ad.show(
                activity,
                object : OnUserEarnedRewardListener {
                    override fun onUserEarnedReward(rewardItem: RewardItem) {
                        // Only called on validated reward completion
                        onReward()
                    }
                },
            )
        } else {
            onFailed(AdFailureReason.INVALID_STATE)
        }
    }

    override fun destroy() {
        configScope.cancel()
        loadedInterstitial = null
        loadedRewarded = null
    }

    /** Apply the latest RC privacy flags (also re-applied on config changes). */
    private fun applyRequestConfiguration(config: AdConfig = configFlow?.value ?: AdConfig()) {
        MobileAds.setRequestConfiguration(
            buildRequestConfiguration(
                config,
                if (isDebug) TEST_DEVICE_IDS else emptyList(),
            ),
        )
    }

    /** Map AdMob LoadAdError to our AdFailureReason. */
    private fun mapLoadError(error: LoadAdError): AdFailureReason =
        when (error.code) {
            ERROR_CODE_NO_FILL -> AdFailureReason.NO_FILL
            ERROR_CODE_NETWORK_ERROR -> AdFailureReason.NETWORK_ERROR
            ERROR_CODE_INTERNAL_ERROR -> AdFailureReason.INTERNAL_ERROR
            else -> AdFailureReason.PROVIDER_ERROR
        }

    /** Map AdMob AdError (show) to our AdFailureReason. */
    private fun mapShowError(error: AdError): AdFailureReason =
        when (error.code) {
            ERROR_CODE_INTERNAL_ERROR -> AdFailureReason.INTERNAL_ERROR
            ERROR_CODE_NOT_READY -> AdFailureReason.AD_NOT_LOADED
            else -> AdFailureReason.PROVIDER_ERROR
        }

    /** Find the current Activity — uses activityProvider first, then context traversal.
     *  Returns null if the activity is finishing or destroyed (ad.show would fail). */
    private fun findActivity(context: Context): Activity? {
        // Try the activity provider first (set from MainActivity.onResume)
        val activity =
            activityProvider() ?: run {
                // Fallback: traverse ContextWrapper chain
                var ctx = context
                while (ctx is android.content.ContextWrapper) {
                    if (ctx is Activity) return ctx
                    ctx = ctx.baseContext
                }
                return null
            }
        // Don't show ads on a finishing/destroyed activity — SDK would crash or no-op
        if (activity.isFinishing || activity.isDestroyed) return null
        return activity
    }

    /** Marker for banner ads (loaded in UI via AdView). */
    data class BannerAdToken(
        val placement: AdPlacement,
    )

    companion object {
        // Google test ad unit IDs (always fill, safe for testing)
        private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
        private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
        private const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

        // Production ad unit IDs — from AdMob console
        private const val PROD_BANNER_ID = "ca-app-pub-3483434340240364/5563021668"
        private const val PROD_INTERSTITIAL_ID = "ca-app-pub-3483434340240364/8070704850"
        private const val PROD_REWARDED_ID = "ca-app-pub-3483434340240364/6621891811"

        // AdMob error codes (com.google.android.gms.ads.AdError)
        private const val ERROR_CODE_INTERNAL_ERROR = 0
        private const val ERROR_CODE_INVALID_REQUEST = 1
        private const val ERROR_CODE_NETWORK_ERROR = 2
        private const val ERROR_CODE_NO_FILL = 3
        private const val ERROR_CODE_NOT_READY = 8

        // Test device IDs (from logcat: "Use RequestConfiguration.Builder()...")
        // Add more device IDs here as needed for testing on multiple devices.
        private val TEST_DEVICE_IDS =
            listOf(
                // Priyanshu's tablet
                "6F9DA834B144BA7B216E6FFC2A7C549C",
            )
    }
}
