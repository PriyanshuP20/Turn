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
import com.littlebridge.turn.data.ads.remoteconfig.AdConfigSource
import com.littlebridge.turn.data.ads.remoteconfig.AdRemoteConfig
import com.littlebridge.turn.data.ads.reward.RewardTransactionManager
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * FX-78: a rapid double tap on the interstitial CTA must not open two ads or
 * fire two callbacks (GameScreen advances the level from the dismiss callback).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdsManagerSingleFlightTest {
    /** Load blocks on a gate so the second request overlaps the first. */
    private class GatedProvider(
        private val gate: CompletableDeferred<Unit>,
    ) : AdProvider {
        override val providerId: String = "admob"
        var loadCalls = 0
        var showCalls = 0

        override fun initialize(context: Context) {}

        override fun isInitialized(): Boolean = true

        override fun isAvailable(adType: AdType): Boolean = true

        override suspend fun loadInterstitial(request: AdRequest): AdLoadResult {
            loadCalls++
            gate.await()
            return AdLoadResult.Loaded(Any())
        }

        override suspend fun loadBanner(request: AdRequest): AdLoadResult = AdLoadResult.NoFill

        override suspend fun loadRewarded(request: AdRequest): AdLoadResult = AdLoadResult.NoFill

        override suspend fun loadNative(request: AdRequest): AdLoadResult = AdLoadResult.NoFill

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

    @Test
    fun `overlapping interstitial requests reject the second without callbacks`() =
        runBlocking {
            val gate = CompletableDeferred<Unit>()
            val context: Context = ApplicationProvider.getApplicationContext()
            val provider = GatedProvider(gate)
            val consent = AdConsentManager(context, consentInformationProvider = { ConsentingInformation() })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
            check(consent.requestConsent(activity))

            val session = AdSessionTracker()
            val frequency = AdFrequencyTracker()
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
            val remoteConfig = AdRemoteConfig(context)
            // Other ad tests neutralise the first-session grace; do the same
            // here so 3 recorded actions unlock the interstitial.
            remoteConfig.applyFetchResult(
                object : AdConfigSource {
                    private val keys = setOf("first_session_grace_minutes", "min_actions_before_first")

                    override fun isConfigured(key: String): Boolean = key in keys

                    override fun boolean(key: String): Boolean = false

                    override fun long(key: String): Long =
                        when (key) {
                            "first_session_grace_minutes" -> 0L
                            "min_actions_before_first" -> 3L
                            else -> 0L
                        }
                },
                activated = true,
            )
            val manager =
                AdsManager(
                    remoteConfig = remoteConfig,
                    consentManager = consent,
                    entitlementRepository = EntitlementRepository(),
                    sessionTracker = session,
                    frequencyTracker = frequency,
                    eligibilityChecker = AdEligibilityChecker(session, frequency),
                    orchestrator =
                        AdOrchestrator(
                            AdProviderRegistry().apply { register(provider) },
                            cache,
                            AdPreloader(cache),
                            analytics,
                        ),
                    cache = cache,
                    rewardTransactionManager = RewardTransactionManager(),
                    analytics = analytics,
                    diagnostics = AdDiagnostics(),
                )
            repeat(3) { manager.recordAction() }
            assertTrue(manager.canShow(AdPlacement.LEVEL_COMPLETE))

            var firstDismissals = 0
            var rejectedDismissals = 0
            val first =
                launch {
                    manager.showInterstitial(
                        AdPlacement.LEVEL_COMPLETE,
                        onDismissed = { firstDismissals++ },
                    )
                }
            withTimeout(2_000L) {
                while (!manager.interstitialInFlight.value) yield()
            }
            assertTrue(manager.interstitialInFlight.value)
            assertFalse(manager.canShow(AdPlacement.LEVEL_COMPLETE))

            val secondResult =
                manager.showInterstitial(
                    AdPlacement.LEVEL_COMPLETE,
                    onDismissed = { rejectedDismissals++ },
                )

            assertEquals(AdResult.NotEligible(AdEligibilityReason.INVALID_STATE), secondResult)
            assertEquals(0, rejectedDismissals)
            assertEquals(1, provider.loadCalls)

            gate.complete(Unit)
            first.join()
            assertFalse(manager.interstitialInFlight.value)
            assertEquals(1, provider.showCalls)
            assertEquals(1, firstDismissals)
        }
}
