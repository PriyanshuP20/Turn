package com.littlebridge.turn.data.monetization.billing

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.Purchase
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.monetization.analytics.MonetizationAnalytics
import com.littlebridge.turn.data.monetization.entitlement.EntitlementBilling
import com.littlebridge.turn.data.monetization.entitlement.EntitlementManager
import com.littlebridge.turn.data.monetization.entitlement.EntitlementRepository
import com.littlebridge.turn.data.monetization.entitlement.PremiumState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * FX-77: a failed Play launch must not leave purchaseState=IN_PROGRESS with
 * entitlement=PENDING (the old wedge showed no dialog and no way forward).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PurchaseProcessorLaunchTest {
    private class NoopBilling : EntitlementBilling {
        override suspend fun queryPurchases(productType: ProductType): List<Purchase>? = emptyList()

        override suspend fun acknowledgePurchase(purchase: Purchase): Boolean = true
    }

    private fun repository(scope: CoroutineScope): EntitlementRepository {
        val context: Context = ApplicationProvider.getApplicationContext()
        val store: DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                scope = CoroutineScope(scope.coroutineContext + SupervisorJob()),
                produceFile = { File(context.filesDir, "datastore/test_purchase_launch.preferences_pb") },
            )
        return EntitlementRepository(store)
    }

    private fun fixture(
        scope: CoroutineScope,
        launchResult: Boolean,
    ): Pair<PurchaseProcessor, StateFlow<PremiumState>> {
        val context: Context = ApplicationProvider.getApplicationContext()
        val billing = BillingManager(context) {}
        val entitlement = EntitlementManager(repository(scope), NoopBilling(), { 0L }, scope)
        val details =
            BillingProductDetails(
                productId = BillingProducts.REMOVE_ADS,
                title = "Remove ads",
                description = "No ads",
                price = "1.00",
                priceAmountMicros = 1_000_000L,
                priceCurrencyCode = "USD",
                productType = ProductType.ONE_TIME,
            )
        val processor =
            PurchaseProcessor(
                billingManager = billing,
                entitlementManager = entitlement,
                analytics = MonetizationAnalytics(Analytics(context)),
                billingFlowLauncher = { _, _, _ -> launchResult },
                initialProductDetails = listOf(details),
            )
        return processor to entitlement.state
    }

    @Test
    fun `failed launch leaves a resolved failure state and no pending entitlement`() =
        runTest {
            val (processor, entitlementState) = fixture(this, launchResult = false)
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertFalse(processor.startPurchase(activity, BillingProducts.REMOVE_ADS))
            assertEquals(PurchaseState.FAILED, processor.purchaseState.value)
            assertEquals(PremiumState.FREE, entitlementState.value)
        }

    @Test
    fun `successful launch marks the purchase in progress and entitlement pending`() =
        runTest {
            val (processor, entitlementState) = fixture(this, launchResult = true)
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertTrue(processor.startPurchase(activity, BillingProducts.REMOVE_ADS))
            assertEquals(PurchaseState.IN_PROGRESS, processor.purchaseState.value)
            assertEquals(PremiumState.PENDING, entitlementState.value)
        }
}
