package com.littlebridge.turn.data.ads.orchestrator

import android.content.Context
import com.littlebridge.turn.data.ads.analytics.AdAnalytics
import com.littlebridge.turn.data.ads.analytics.AdEventLogger
import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.core.AdFailureReason
import com.littlebridge.turn.data.ads.core.AdLoadResult
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdProvider
import com.littlebridge.turn.data.ads.core.AdRequest
import com.littlebridge.turn.data.ads.core.AdResult
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.preload.AdPreloader
import com.littlebridge.turn.data.ads.registry.AdProviderRegistry
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Scripted provider — load/show behavior driven by test flags. */
private class FakeProvider(
    override val providerId: String,
    private val loadResult: AdLoadResult = AdLoadResult.Loaded(Any()),
    private val showFails: Boolean = false,
) : AdProvider {
    var loadCalls = 0
    var showCalls = 0
    var shownObject: Any? = null

    override fun initialize(context: Context) {}

    override fun isInitialized() = true

    override fun isAvailable(adType: AdType) = true

    override suspend fun loadBanner(request: AdRequest): AdLoadResult = alsoLoad()

    override suspend fun loadInterstitial(request: AdRequest): AdLoadResult = alsoLoad()

    override suspend fun loadRewarded(request: AdRequest): AdLoadResult = alsoLoad()

    override suspend fun loadNative(request: AdRequest): AdLoadResult = alsoLoad()

    private fun alsoLoad(): AdLoadResult {
        loadCalls++
        return loadResult
    }

    override fun showAd(
        adObject: Any,
        onShown: () -> Unit,
        onDismissed: () -> Unit,
        onReward: () -> Unit,
        onFailed: (AdFailureReason) -> Unit,
    ) {
        showCalls++
        shownObject = adObject
        if (showFails) {
            onFailed(AdFailureReason.INTERNAL_ERROR)
        } else {
            onShown()
            onDismissed()
        }
    }

    override fun destroy() {}
}

private fun orchestrator(
    registry: AdProviderRegistry,
    cache: AdCache,
): AdOrchestrator {
    val analytics =
        AdAnalytics(
            object : AdEventLogger {
                override fun log(
                    eventName: String,
                    params: Map<String, Any>,
                ) {}
            },
        )
    return AdOrchestrator(registry, cache, AdPreloader(cache), analytics)
}

/** admob priority 1, unity priority 2 — both enabled for the waterfall. */
private val config = AdConfig(providerUnityEnabled = true)

class AdOrchestratorTest {
    @Test
    fun `cached ad shows through the provider that loaded it`() =
        runBlocking {
            val admob = FakeProvider("admob")
            val unity = FakeProvider("unity")
            val registry = AdProviderRegistry()
            registry.register(admob)
            registry.register(unity)
            val cache = AdCache()
            // The UNITY-preloaded ad must show via unity — admob is higher
            // priority but can't show a foreign ad object.
            val unityAd = Any()
            cache.put(AdPlacement.LEVEL_COMPLETE, unityAd, "unity")

            val result =
                orchestrator(registry, cache).showWithFallback(config, AdPlacement.LEVEL_COMPLETE)

            assertEquals(AdResult.Shown, result)
            assertEquals(1, unity.showCalls)
            assertEquals(unityAd, unity.shownObject)
            assertEquals(0, admob.showCalls)
        }

    @Test
    fun `load failure falls back to the next provider`() =
        runBlocking {
            val admob = FakeProvider("admob", loadResult = AdLoadResult.NoFill)
            val unity = FakeProvider("unity")
            val registry = AdProviderRegistry()
            registry.register(admob)
            registry.register(unity)

            val result =
                orchestrator(registry, AdCache()).showWithFallback(config, AdPlacement.LEVEL_COMPLETE)

            assertEquals(AdResult.Shown, result)
            assertEquals(1, admob.loadCalls)
            assertEquals(0, admob.showCalls)
            assertEquals(1, unity.showCalls)
        }

    @Test
    fun `show failure falls back to the next provider`() =
        runBlocking {
            val admob = FakeProvider("admob", showFails = true)
            val unity = FakeProvider("unity")
            val registry = AdProviderRegistry()
            registry.register(admob)
            registry.register(unity)

            val result =
                orchestrator(registry, AdCache()).showWithFallback(config, AdPlacement.LEVEL_COMPLETE)

            assertEquals(AdResult.Shown, result)
            assertEquals(1, admob.showCalls)
            assertEquals(1, unity.showCalls)
        }

    @Test
    fun `all providers failing yields NotAvailable without throwing`() =
        runBlocking {
            val admob = FakeProvider("admob", loadResult = AdLoadResult.NoFill)
            val unity = FakeProvider("unity", loadResult = AdLoadResult.NoFill)
            val registry = AdProviderRegistry()
            registry.register(admob)
            registry.register(unity)

            val result =
                orchestrator(registry, AdCache()).showWithFallback(config, AdPlacement.LEVEL_COMPLETE)

            assertEquals(AdResult.NotAvailable, result)
        }

    @Test
    fun `stale cached ad falls through to fresh load`() =
        runBlocking {
            val admob = FakeProvider("admob")
            val registry = AdProviderRegistry()
            registry.register(admob)
            val cache = AdCache()
            // Cached ad claims provider "ghost" — not in the registry — so the
            // show path must fall through to a fresh load+show.
            cache.put(AdPlacement.LEVEL_COMPLETE, Any(), "ghost")

            val result =
                orchestrator(registry, cache).showWithFallback(config, AdPlacement.LEVEL_COMPLETE)

            assertEquals(AdResult.Shown, result)
            assertEquals(1, admob.loadCalls)
            assertEquals(1, admob.showCalls)
            assertTrue(cache.take(AdPlacement.LEVEL_COMPLETE) == null)
        }
}
