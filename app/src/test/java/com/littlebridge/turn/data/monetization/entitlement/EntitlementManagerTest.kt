package com.littlebridge.turn.data.monetization.entitlement

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.Purchase
import com.littlebridge.turn.data.monetization.billing.BillingProducts
import com.littlebridge.turn.data.monetization.billing.ProductType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Entitlement hardening (P0-4): the local cache is only trusted for a bounded
 * 24h after the last successful verification; invalid purchases revoke at once
 * and a fresh purchase gets provisional access only while verification runs.
 * A plain Application avoids booting TurnApplication's own entitlement work.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class EntitlementManagerTest {
    private var now = 1_700_000_000_000L

    private class FakeBilling : EntitlementBilling {
        var subPurchases: List<Purchase>? = emptyList()
        var oneTimePurchases: List<Purchase>? = emptyList()
        var acknowledgeResult = true
        val acknowledgedTokens = mutableListOf<String>()
        var queryCount = 0
        var gateEnabled = false
        val verificationGate = CompletableDeferred<Unit>()

        override suspend fun queryPurchases(productType: ProductType): List<Purchase>? {
            queryCount++
            if (gateEnabled) verificationGate.await()
            return if (productType == ProductType.SUBSCRIPTION) subPurchases else oneTimePurchases
        }

        override suspend fun acknowledgePurchase(purchase: Purchase): Boolean {
            acknowledgedTokens += purchase.purchaseToken
            return acknowledgeResult
        }
    }

    private val billing = FakeBilling()
    private lateinit var repository: EntitlementRepository

    /** DataStore on the test dispatcher so writes flush with advanceUntilIdle. */
    private fun newRepository(scope: CoroutineScope): EntitlementRepository {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store: DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                scope = CoroutineScope(scope.coroutineContext + SupervisorJob()),
                produceFile = { File(context.filesDir, "datastore/test_entitlement.preferences_pb") },
            )
        return EntitlementRepository(store)
    }

    private fun newManager(scope: CoroutineScope) = EntitlementManager(repository, billing, { now }, scope)

    private fun purchase(
        token: String = "token-1",
        state: Int = Purchase.PurchaseState.PURCHASED,
        acknowledged: Boolean = true,
    ) = Purchase(
        """
        {
          "productIds": ["${BillingProducts.PREMIUM_MONTHLY}"],
          "purchaseToken": "$token",
          "purchaseState": $state,
          "acknowledged": $acknowledged,
          "purchaseTime": $now,
          "packageName": "com.littlebridge.turn"
        }
        """.trimIndent(),
        "test-signature",
    )

    private suspend fun seedCache(verifiedAt: Long) {
        repository.saveEntitlement(
            type = EntitlementType.PREMIUM,
            purchaseToken = "cached-token",
            productId = BillingProducts.PREMIUM_MONTHLY,
            verifiedAt = verifiedAt,
        )
    }

    @Test
    fun expiredCacheRevokedAfter24Hours() =
        runTest {
            repository = newRepository(this)
            val graceMs = 24L * 60 * 60 * 1000
            val manager = newManager(this)

            // A cache verified just inside the grace window still grants premium.
            seedCache(verifiedAt = now - graceMs + 1_000L)
            manager.loadCachedEntitlement()
            assertEquals(EntitlementType.PREMIUM, manager.entitlementType.value)
            assertEquals(PremiumState.PREMIUM, manager.state.value)

            // Play is unreachable and the cache is beyond grace: revoke at once.
            billing.subPurchases = null
            billing.oneTimePurchases = null
            seedCache(verifiedAt = now - graceMs - 1L)
            manager.validateEntitlement()
            assertEquals(EntitlementType.NONE, manager.entitlementType.value)
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())

            // Launch-time restore also refuses an expired cache.
            seedCache(verifiedAt = now - graceMs - 1L)
            manager.loadCachedEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())
        }

    @Test
    fun futureTimestampNeverExtendsOfflineGrace() =
        runTest {
            repository = newRepository(this)
            // A rolled-back device clock makes the last verification look
            // like it happened in the future: delta is negative, so the
            // cached grant must not be trusted at launch or after a failed
            // Play query.
            seedCache(verifiedAt = now + 60_000L)
            val manager = newManager(this)
            manager.loadCachedEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())

            seedCache(verifiedAt = now + 60_000L)
            billing.subPurchases = null
            billing.oneTimePurchases = null
            manager.validateEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())
        }

    @Test
    fun untimestampedPremiumCacheResolvesToFree() =
        runTest {
            repository = newRepository(this)
            seedCache(verifiedAt = 0L)
            val manager = newManager(this)

            manager.loadCachedEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, manager.entitlementType.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())

            seedCache(verifiedAt = 0L)
            billing.subPurchases = null
            billing.oneTimePurchases = null
            manager.validateEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())
        }

    @Test
    fun invalidPurchaseRevokesImmediately() =
        runTest {
            repository = newRepository(this)
            seedCache(verifiedAt = now)
            val manager = newManager(this)
            manager.loadCachedEntitlement()
            assertEquals(PremiumState.PREMIUM, manager.state.value)

            // A purchase that Play says is PENDING (billing-8 JSON encodes
            // purchaseState=4) is a definitive invalid result — no
            // provisional grant, cache cleared at once.
            manager.handleNewPurchase(purchase(state = 4))

            assertEquals(EntitlementType.NONE, manager.entitlementType.value)
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())
            assertTrue(billing.acknowledgedTokens.isEmpty())
        }

    @Test
    fun provisionalGrantVerifiedInBackground() =
        runTest {
            repository = newRepository(this)
            val manager = newManager(this)
            // Hold the background query so "provisional" is observable.
            billing.gateEnabled = true

            // Fresh purchase arrives unacknowledged: grant immediately, but
            // acknowledge first and schedule background verification.
            manager.handleNewPurchase(purchase(acknowledged = false))
            assertEquals(PremiumState.PREMIUM, manager.state.value)
            assertEquals(EntitlementType.PREMIUM, manager.entitlementType.value)
            assertEquals(listOf("token-1"), billing.acknowledgedTokens)
            advanceUntilIdle()
            assertEquals(1, billing.queryCount) // verification did start

            // Background verification confirms the purchase: still premium
            // and the grace window is refreshed from this successful check.
            billing.subPurchases = listOf(purchase(acknowledged = true))
            now += 60_000L
            billing.verificationGate.complete(Unit)
            advanceUntilIdle()
            assertEquals(PremiumState.PREMIUM, manager.state.value)
            assertEquals(now, repository.lastVerifiedAt.first())

            // A definitive invalid result (no matching purchase) revokes now.
            billing.subPurchases = emptyList()
            manager.validateEntitlement()
            assertEquals(PremiumState.FREE, manager.state.value)
            assertEquals(EntitlementType.NONE, repository.cachedEntitlementType.first())
        }
}
