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
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.preload.AdPreloader
import com.littlebridge.turn.data.ads.registry.AdProviderRegistry
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** FX-78 defense in depth: per-placement load/show attempts are serialized. */
class AdOrchestratorSingleFlightTest {
    private class GatedProvider(
        private val gate: CompletableDeferred<Unit>,
    ) : AdProvider {
        override val providerId: String = "admob"
        var loadCalls = 0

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
            onShown()
            onDismissed()
        }

        override fun destroy() {}
    }

    @Test
    fun `concurrent loads for one placement issue a single provider request`() =
        runBlocking {
            val gate = CompletableDeferred<Unit>()
            val provider = GatedProvider(gate)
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
            val orchestrator =
                AdOrchestrator(
                    AdProviderRegistry().apply { register(provider) },
                    cache,
                    AdPreloader(cache),
                    analytics,
                )

            val first = launch { orchestrator.load(AdConfig(), AdPlacement.LEVEL_COMPLETE) }
            withTimeout(2_000L) {
                while (provider.loadCalls == 0) yield()
            }
            val second = launch { orchestrator.load(AdConfig(), AdPlacement.LEVEL_COMPLETE) }
            yield()
            yield()
            assertEquals("Second load must wait for the first", 1, provider.loadCalls)

            gate.complete(Unit)
            joinAll(first, second)
            assertTrue(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
            assertEquals("Cache-hit load must not re-request", 1, provider.loadCalls)
        }
}
