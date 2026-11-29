package com.littlebridge.turn.data.ads.core

import com.littlebridge.turn.data.ads.analytics.AdAnalytics
import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.consent.AdConsentManager
import com.littlebridge.turn.data.ads.diagnostics.AdDiagnostics
import com.littlebridge.turn.data.ads.eligibility.AdEligibilityChecker
import com.littlebridge.turn.data.ads.entitlement.EntitlementRepository
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.orchestrator.AdOrchestrator
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import com.littlebridge.turn.data.ads.remoteconfig.AdRemoteConfig
import com.littlebridge.turn.data.ads.reward.RewardTransactionManager
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The application-facing facade for all ads operations (PRD §5 / B.4).
 *
 * Screens and ViewModels only talk to this class — never to providers,
 * the orchestrator, or SDK classes directly.
 *
 * Usage from a screen/ViewModel:
 * ```
 * adsManager.showInterstitial(
 *     placement = AdPlacement.LEVEL_COMPLETE,
 *     onShown = { },
 *     onDismissed = { navigateToNext() },
 *     onFailed = { navigateToNext() },  // always continue
 * )
 * ```
 *
 * For rewarded:
 * ```
 * adsManager.showRewarded(
 *     placement = AdPlacement.EXTRA_LIFE,
 *     onReward = { grantExtraLife() },
 *     onDismissed = { },
 *     onFailed = { },  // no reward, continue
 * )
 * ```
 */
class AdsManager(
    private val remoteConfig: AdRemoteConfig,
    private val consentManager: AdConsentManager,
    val entitlementRepository: EntitlementRepository,
    private val sessionTracker: AdSessionTracker,
    private val frequencyTracker: AdFrequencyTracker,
    private val eligibilityChecker: AdEligibilityChecker,
    private val orchestrator: AdOrchestrator,
    private val cache: AdCache,
    private val rewardTransactionManager: RewardTransactionManager,
    private val analytics: AdAnalytics,
    private val diagnostics: AdDiagnostics,
) {
    /** Current ads config (from Remote Config + defaults). */
    val config: StateFlow<AdConfig> get() = remoteConfig.config

    /** Whether ads are globally enabled right now. */
    val adsEnabled: Boolean get() = config.value.adsEnabled

    /** Whether the user is premium. */
    private val isPremium: Boolean get() = entitlementRepository.isPremium.value

    /**
     * Consent gate for every ad decision (P0-2). The UMP-backed ad-request
     * flow starts false and stays false when UMP is unavailable, so ads fail
     * closed. Personalization is a separate concern handled by the provider.
     */
    private val hasConsent: Boolean get() = consentManager.canRequestAdsFlow.value

    /**
     * Single-flight gate for interstitials. A double-tap on a next-level CTA
     * must not open two ads or fire two dismiss callbacks (which used to skip
     * a campaign level). The boolean is atomic because Billing/ad callbacks
     * can arrive on different threads; the flow mirrors it for UI disabling.
     */
    private val interstitialShowing = AtomicBoolean(false)

    private val _interstitialInFlight = MutableStateFlow(false)

    /** True while an interstitial is loading/showing. Observe to disable CTAs. */
    val interstitialInFlight: StateFlow<Boolean> = _interstitialInFlight.asStateFlow()

    /** Current Activity reference for showing full-screen ads. */
    private var currentActivity: WeakReference<android.app.Activity> = WeakReference(null)

    /** Set the current Activity — called from MainActivity.onResume(). */
    fun setCurrentActivity(activity: android.app.Activity?) {
        currentActivity = WeakReference(activity)
    }

    /** Get the current Activity (or null if none/destroyed). */
    fun getCurrentActivity(): android.app.Activity? = currentActivity.get()

    /**
     * Check if an ad can be shown at a placement without actually showing it.
     * Used by UI to show/hide rewarded buttons.
     */
    fun canShow(placement: AdPlacement): Boolean {
        if (interstitialShowing.get() && placement.adType == AdType.INTERSTITIAL) return false
        val config = config.value
        val reason = eligibilityChecker.check(config, placement, isPremium, hasConsent)
        return reason == AdEligibilityReason.ALLOWED
    }

    /**
     * Get the eligibility reason for a placement (for diagnostics/debug panel).
     */
    fun eligibilityReason(placement: AdPlacement): AdEligibilityReason {
        val config = config.value
        return eligibilityChecker.check(config, placement, isPremium, hasConsent)
    }

    /**
     * Show an interstitial ad at a placement (PRD §9).
     *
     * - Checks eligibility (frequency, consent, premium, etc.)
     * - If eligible, loads and shows via the orchestrator (with fallback)
     * - If not eligible or fails, calls [onDismissed] or [onFailed] — never blocks
     * - Records the ad show in session/frequency trackers
     *
     * The caller MUST handle both onDismissed and onFailed by continuing
     * the user flow (e.g. navigating to the next screen).
     */
    suspend fun showInterstitial(
        placement: AdPlacement,
        onShown: () -> Unit = {},
        onDismissed: () -> Unit = {},
        onFailed: () -> Unit = {},
    ): AdResult {
        // Reject a second request without invoking callbacks: callers use
        // onDismissed/onFailed to continue navigation, so firing either here
        // would advance the game twice. Diagnostics still record the attempt.
        if (!interstitialShowing.compareAndSet(false, true)) {
            diagnostics.recordBlock(placement, AdEligibilityReason.INVALID_STATE)
            return AdResult.NotEligible(AdEligibilityReason.INVALID_STATE)
        }
        _interstitialInFlight.value = true
        try {
            val config = config.value
            val reason = eligibilityChecker.check(config, placement, isPremium, hasConsent)

            if (reason != AdEligibilityReason.ALLOWED) {
                if (reason == AdEligibilityReason.NO_CONSENT) analytics.logConsentBlocked(placement)
                analytics.logFrequencyBlocked(placement, reason)
                diagnostics.recordBlock(placement, reason)
                onFailed()
                return AdResult.NotEligible(reason)
            }

            val result =
                orchestrator.showWithFallback(
                    config = config,
                    placement = placement,
                    onShown = {
                        sessionTracker.recordAdShown(placement)
                        frequencyTracker.recordAdShown(placement)
                        onShown()
                    },
                    onDismissed = onDismissed,
                )

            if (result is AdResult.NotAvailable) {
                diagnostics.recordBlock(placement, AdEligibilityReason.NO_AD)
                onFailed()
            }

            return result
        } finally {
            interstitialShowing.set(false)
            _interstitialInFlight.value = false
        }
    }

    /**
     * Show a rewarded ad at a placement (PRD §11).
     *
     * - Checks eligibility
     * - If premium and auto-grant is enabled, calls [onReward] directly (no ad shown)
     * - If eligible, loads and shows via the orchestrator
     * - [onReward] is called ONLY on validated provider callback (user earned reward)
     * - Reward is idempotent — duplicate callbacks are ignored
     * - If ad fails or no fill, [onFailed] is called — no reward granted
     *
     * The caller MUST handle onFailed by continuing without the reward.
     */
    suspend fun showRewarded(
        placement: AdPlacement,
        onReward: () -> Unit = {},
        onDismissed: () -> Unit = {},
        onFailed: () -> Unit = {},
    ): AdResult {
        val config = config.value
        val reason = eligibilityChecker.check(config, placement, isPremium, hasConsent)

        // Premium auto-grant (B.9)
        if (reason == AdEligibilityReason.PREMIUM && config.premiumRewardAutoGrant) {
            onReward()
            return AdResult.Shown // reward granted without watching
        }

        if (reason != AdEligibilityReason.ALLOWED) {
            if (reason == AdEligibilityReason.NO_CONSENT) analytics.logConsentBlocked(placement)
            analytics.logFrequencyBlocked(placement, reason)
            diagnostics.recordBlock(placement, reason)
            onFailed()
            return AdResult.NotEligible(reason)
        }

        val request = AdRequest(placement = placement)
        val rewardId =
            request.rewardId ?: run {
                onFailed()
                return AdResult.NotEligible(AdEligibilityReason.INVALID_STATE)
            }

        val result =
            orchestrator.showWithFallback(
                config = config,
                placement = placement,
                onShown = {
                    sessionTracker.recordAdShown(placement)
                    frequencyTracker.recordAdShown(placement)
                },
                onDismissed = onDismissed,
                onReward = {
                    // Idempotent reward grant — duplicate callbacks ignored
                    if (rewardTransactionManager.tryGrantReward(rewardId)) {
                        analytics.logRewardCompleted(placement, "admob")
                        onReward()
                    } else {
                        analytics.logRewardDuplicate(placement, "admob")
                    }
                },
            )

        if (result is AdResult.NotAvailable) {
            diagnostics.recordBlock(placement, AdEligibilityReason.NO_AD)
            onFailed()
        }

        return result
    }

    /**
     * Preload an ad for a placement (best-effort). Call before the user
     * reaches the point where the ad would show, so it's ready instantly.
     * Loading is gated on the same consent flow as showing — a preload is
     * still an ad request (P0-2).
     */
    suspend fun preload(placement: AdPlacement) {
        if (!hasConsent) return
        val config = config.value
        if (!config.adsEnabled) return
        if (!config.placementConfig(placement).enabled) return
        orchestrator.load(config, placement)
    }

    /**
     * Record a user action (for first-session grace period tracking).
     * Call when the user starts a level, taps a button, etc.
     */
    fun recordAction() {
        sessionTracker.recordAction()
    }

    /** Refresh the remote config (fetch from Firebase). */
    suspend fun refreshConfig() {
        remoteConfig.fetchAndActivate()
    }

    /** Get the consent manager (for Settings "Privacy choices" button). */
    fun consentManager(): AdConsentManager = consentManager

    /** Get diagnostics (for debug panel). */
    fun diagnostics(): AdDiagnostics = diagnostics

    /** Get the ad cache (for UI banner ad views). */
    fun cache(): AdCache = cache
}
