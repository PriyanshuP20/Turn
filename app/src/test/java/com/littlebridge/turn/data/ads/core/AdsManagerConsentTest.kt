package com.littlebridge.turn.data.ads.core

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.littlebridge.turn.data.ads.analytics.AdAnalytics
import com.littlebridge.turn.data.ads.analytics.AdEventLogger
import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.consent.AdConsentManager
import com.littlebridge.turn.data.ads.diagnostics.AdDiagnostics
import com.littlebridge.turn.data.ads.eligibility.AdEligibilityChecker
import com.littlebridge.turn.data.ads.entitlement.EntitlementRepository
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.orchestrator.AdOrchestrator
import com.littlebridge.turn.data.ads.preload.AdPreloader
import com.littlebridge.turn.data.ads.registry.AdProviderRegistry
import com.littlebridge.turn.data.ads.remoteconfig.AdRemoteConfig
import com.littlebridge.turn.data.ads.reward.RewardTransactionManager
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Verifies consent gating in AdsManager: fail closed, but no regression for consenting users (P0-2). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdsManagerConsentTest {
    /** Counts every load/show attempt so the tests can prove what happened. */
    private class CountingProvider : AdProvider {
        override val providerId: String = "admob"

        var loadCalls = 0
        var showCalls = 0

        override fun initialize(context: Context) {}

        override fun isInitialized(): Boolean = true

        override fun isAvailable(adType: AdType): Boolean = true

        override suspend fun loadBanner(request: AdRequest): AdLoadResult = counted()

        override suspend fun loadInterstitial(request: AdRequest): AdLoadResult = counted()

        override suspend fun loadRewarded(request: AdRequest): AdLoadResult = counted()

        override suspend fun loadNative(request: AdRequest): AdLoadResult = counted()

        private fun counted(): AdLoadResult {
            loadCalls++
            return AdLoadResult.Loaded(Any())
        }

        override fun showAd(
            adObject: Any,
            onShown: () -> Unit,
            onDismissed: () -> Unit,
            onReward: () -> Unit,
            onFailed: (AdFailureReason) -> Unit,
        ) {
            showCalls++
            onShown()
            onDismissed()
        }

        override fun destroy() {}
    }

    /** UMP that grants ads without showing a form (consent not required). */
    private class ConsentingInformation : ConsentInformation {
        override fun getConsentStatus(): Int = ConsentInformation.ConsentStatus.OBTAINED

        override fun getPrivacyOptionsRequirementStatus(): ConsentInformation.PrivacyOptionsRequirementStatus =
            ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED

        override fun requestConsentInfoUpdate(
            activity: Activity,
            params: ConsentRequestParameters,
            successListener: ConsentInformation.OnConsentInfoUpdateSuccessListener,
            failureListener: ConsentInformation.OnConsentInfoUpdateFailureListener,
        ) {
            successListener.onConsentInfoUpdateSuccess()
        }

        override fun reset() {}

        override fun canRequestAds(): Boolean = true

        override fun isConsentFormAvailable(): Boolean = false
    }

    private fun adsManager(
        context: Context,
        consentManager: AdConsentManager,
        provider: CountingProvider,
    ): AdsManager {
        val registry = AdProviderRegistry().apply { register(provider) }
        val cache = AdCache()
        val analytics =
            AdAnalytics(
                object : AdEventLogger {
                    override fun log(
                        eventName: String,
                        params: Map<String, Any>,
                    ) {}
                },
            )
        return AdsManager(
            remoteConfig = AdRemoteConfig(context),
            consentManager = consentManager,
            entitlementRepository = EntitlementRepository(),
            sessionTracker = AdSessionTracker(),
            frequencyTracker = AdFrequencyTracker(),
            eligibilityChecker = AdEligibilityChecker(AdSessionTracker(), AdFrequencyTracker()),
            orchestrator = AdOrchestrator(registry, cache, AdPreloader(cache), analytics),
            cache = cache,
            rewardTransactionManager = RewardTransactionManager(),
            analytics = analytics,
            diagnostics = AdDiagnostics(),
        )
    }

    @Test
    fun umpUnavailableSuppressesAllAds() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            // A null ConsentInformation is exactly what happens when the UMP
            // SDK cannot initialize — the old code failed open in this case.
            val consentManager = AdConsentManager(context, consentInformationProvider = { null })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertFalse(consentManager.requestConsent(activity))
            assertFalse(consentManager.canRequestAds())
            assertFalse(consentManager.canRequestAdsFlow.value)

            val provider = CountingProvider()
            val manager = adsManager(context, consentManager, provider)

            for (placement in AdPlacement.entries) {
                assertFalse("canShow($placement)", manager.canShow(placement))
            }
            assertEquals(
                AdResult.NotEligible(AdEligibilityReason.NO_CONSENT),
                manager.showInterstitial(AdPlacement.LEVEL_COMPLETE),
            )
            assertEquals(
                AdResult.NotEligible(AdEligibilityReason.NO_CONSENT),
                manager.showRewarded(AdPlacement.EXTRA_LIFE),
            )
            manager.preload(AdPlacement.LEVEL_COMPLETE)
            manager.preload(AdPlacement.HOME_BOTTOM)

            assertEquals(0, provider.loadCalls)
            assertEquals(0, provider.showCalls)
        }

    @Test
    fun grantedConsentStillAllowsRewardedAds() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val consentManager = AdConsentManager(context, consentInformationProvider = { ConsentingInformation() })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertTrue(consentManager.requestConsent(activity))
            assertTrue(consentManager.canRequestAds())
            assertTrue(consentManager.canRequestAdsFlow.value)
            // Personalization requires an explicit app-side opt-in.
            assertFalse(consentManager.personalizedAllowed.value)
            consentManager.setPersonalizationAccepted(true)
            assertTrue(consentManager.personalizedAllowed.value)

            val provider = CountingProvider()
            val manager = adsManager(context, consentManager, provider)

            assertEquals(AdResult.Shown, manager.showRewarded(AdPlacement.EXTRA_LIFE))
            assertEquals(1, provider.loadCalls)
            assertEquals(1, provider.showCalls)
        }

    @Test
    fun umpRetryRecoversAfterTransientFailure() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            var umpAvailable = false
            val consentManager =
                AdConsentManager(
                    context,
                    consentInformationProvider = { if (umpAvailable) ConsentingInformation() else null },
                )
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertFalse(consentManager.requestConsent(activity))
            assertFalse(consentManager.canRequestAdsFlow.value)

            // UMP becomes available later in the same process — no restart.
            umpAvailable = true
            assertTrue(consentManager.retryConsentIfNeeded(activity))
            assertTrue(consentManager.canRequestAdsFlow.value)

            val provider = CountingProvider()
            val manager = adsManager(context, consentManager, provider)
            assertEquals(AdResult.Shown, manager.showRewarded(AdPlacement.EXTRA_LIFE))
            assertEquals(1, provider.loadCalls)
        }

    @Test
    fun umpRetryIsBoundedToThreeAttempts() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            var resolutionCalls = 0
            val consentManager =
                AdConsentManager(
                    context,
                    consentInformationProvider = {
                        resolutionCalls++
                        null
                    },
                )
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertFalse(consentManager.requestConsent(activity))
            assertFalse(consentManager.retryConsentIfNeeded(activity))
            assertFalse(consentManager.retryConsentIfNeeded(activity))
            // Fourth foreground retry must not contact UMP again.
            assertFalse(consentManager.retryConsentIfNeeded(activity))
            assertFalse(consentManager.canRequestAdsFlow.value)

            assertEquals(3, resolutionCalls)
        }
}
