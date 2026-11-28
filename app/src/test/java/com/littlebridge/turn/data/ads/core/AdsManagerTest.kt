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
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** AdsManager behaviour beyond consent (audit P1-15). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdsManagerTest {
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

    /** Only explicitly overridden keys report as configured; all else uses defaults. */
    private class OverrideSource(
        private val booleans: Map<String, Boolean> = emptyMap(),
        private val longs: Map<String, Long> = emptyMap(),
    ) : AdConfigSource {
        override fun isConfigured(key: String): Boolean = key in booleans || key in longs

        override fun boolean(key: String): Boolean = booleans[key] ?: false

        override fun long(key: String): Long = longs[key] ?: 0L
    }

    private class Fixture {
        val context: Context = ApplicationProvider.getApplicationContext()
        val provider = CountingProvider()
        val remoteConfig = AdRemoteConfig(context)
        val entitlement = EntitlementRepository()
        val sessionTracker = AdSessionTracker()
        val frequencyTracker = AdFrequencyTracker()
        val manager: AdsManager

        init {
            val consent = AdConsentManager(context, consentInformationProvider = { ConsentingInformation() })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
            check(runBlocking { consent.requestConsent(activity) })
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
            manager =
                AdsManager(
                    remoteConfig = remoteConfig,
                    consentManager = consent,
                    entitlementRepository = entitlement,
                    sessionTracker = sessionTracker,
                    frequencyTracker = frequencyTracker,
                    eligibilityChecker = AdEligibilityChecker(sessionTracker, frequencyTracker),
                    orchestrator = AdOrchestrator(registry, cache, AdPreloader(cache), analytics),
                    cache = cache,
                    rewardTransactionManager = RewardTransactionManager(),
                    analytics = analytics,
                    diagnostics = AdDiagnostics(),
                )
        }
    }

    @Test
    fun preloadRespectsThePlacementKillSwitch() =
        runBlocking {
            val f = Fixture()
            f.remoteConfig.applyFetchResult(
                OverrideSource(booleans = mapOf("placement_level_complete_enabled" to false)),
                activated = true,
            )

            f.manager.preload(AdPlacement.LEVEL_COMPLETE)
            assertEquals(0, f.provider.loadCalls)

            f.remoteConfig.applyFetchResult(OverrideSource(), activated = true)
            f.manager.preload(AdPlacement.LEVEL_COMPLETE)
            assertEquals(1, f.provider.loadCalls)
        }

    @Test
    fun recordActionUnlocksInterstitialAfterConfiguredMinimum() =
        runBlocking {
            val f = Fixture()
            f.remoteConfig.applyFetchResult(
                OverrideSource(
                    longs =
                        mapOf(
                            "first_session_grace_minutes" to 0L,
                            "min_actions_before_first" to 3L,
                        ),
                ),
                activated = true,
            )
            assertFalse(f.manager.canShow(AdPlacement.LEVEL_COMPLETE))
            repeat(3) { f.manager.recordAction() }
            assertTrue(f.manager.canShow(AdPlacement.LEVEL_COMPLETE))
        }

    @Test
    fun premiumAutoGrantSkipsTheRewardedAd() =
        runBlocking {
            val f = Fixture()
            f.entitlement.setPremium(true)
            var rewarded = false

            val result =
                f.manager.showRewarded(AdPlacement.EXTRA_LIFE, onReward = { rewarded = true })

            assertEquals(AdResult.Shown, result)
            assertTrue(rewarded)
            assertEquals(0, f.provider.loadCalls)
            assertEquals(0, f.provider.showCalls)
        }

    @Test
    fun currentActivityReferenceCanBeSetAndCleared() {
        val f = Fixture()
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        assertNull(f.manager.getCurrentActivity())
        f.manager.setCurrentActivity(activity)
        assertSame(activity, f.manager.getCurrentActivity())
        f.manager.setCurrentActivity(null)
        assertNull(f.manager.getCurrentActivity())
    }
}
