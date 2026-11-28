package com.littlebridge.turn.data.monetization.billing

import android.app.Application
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.Purchase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Play Billing response/product mapping (audit P1-15). Response classification
 * is pure; Purchase JSON parsing needs Robolectric's real `org.json` because
 * plain JVM unit tests stub Android framework classes with default values.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BillingMappingTest {
    @Test
    fun `every documented response code maps to its user-facing outcome`() {
        val expected =
            listOf(
                BillingClient.BillingResponseCode.OK to BillingOutcome.SUCCESS,
                BillingClient.BillingResponseCode.USER_CANCELED to BillingOutcome.CANCELLED,
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED to BillingOutcome.ALREADY_OWNED,
                BillingClient.BillingResponseCode.BILLING_UNAVAILABLE to BillingOutcome.BILLING_UNAVAILABLE,
                BillingClient.BillingResponseCode.DEVELOPER_ERROR to BillingOutcome.DEVELOPER_ERROR,
                BillingClient.BillingResponseCode.ERROR to BillingOutcome.ERROR,
                BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED to BillingOutcome.FEATURE_NOT_SUPPORTED,
                BillingClient.BillingResponseCode.ITEM_UNAVAILABLE to BillingOutcome.ITEM_UNAVAILABLE,
                BillingClient.BillingResponseCode.SERVICE_DISCONNECTED to BillingOutcome.SERVICE_DISCONNECTED,
                // SERVICE_TIMEOUT's constant is deprecated in the Billing SDK.
                -3 to BillingOutcome.SERVICE_TIMEOUT,
            )
        for ((code, outcome) in expected) {
            assertEquals("responseCode $code", outcome, BillingResultHandler.classify(code))
        }
    }

    @Test
    fun `unmapped response codes fail closed as UNKNOWN`() {
        assertEquals(BillingOutcome.UNKNOWN, BillingResultHandler.classify(Int.MIN_VALUE))
        assertEquals(BillingOutcome.UNKNOWN, BillingResultHandler.classify(-99))
        assertEquals(BillingOutcome.UNKNOWN, BillingResultHandler.classify(99))
    }

    @Test
    fun `product ids stay partitioned between subscriptions and one-time purchases`() {
        assertEquals(
            listOf("premium_monthly", "premium_yearly"),
            BillingProducts.SUBSCRIPTION_IDS,
        )
        assertEquals(
            listOf("premium_lifetime", "remove_ads"),
            BillingProducts.ONE_TIME_IDS,
        )
        assertEquals(BillingProducts.SUBSCRIPTION_IDS + BillingProducts.ONE_TIME_IDS, BillingProducts.ALL_IDS)
        assertEquals(4, BillingProducts.ALL_IDS.toSet().size)
    }

    @Test
    fun `only purchased and acknowledged tokens confer entitlement`() {
        val purchased = purchase(state = 1, acknowledged = true)
        assertTrue(
            "state=${purchased.purchaseState} acknowledged=${purchased.isAcknowledged} products=${purchased.products}",
            BillingResultHandler.isPurchaseValid(purchased),
        )
        assertFalse(BillingResultHandler.isPurchaseValid(purchase(state = 1, acknowledged = false)))
        // Billing Library 8's Purchase.getPurchaseState() maps only JSON
        // value 4 to PENDING; every other value is PURCHASED.
        assertFalse(BillingResultHandler.isPurchaseValid(purchase(state = 4, acknowledged = true)))
    }

    private fun purchase(
        state: Int,
        acknowledged: Boolean,
    ) = Purchase(
        """
        {
          "productIds": ["${BillingProducts.PREMIUM_MONTHLY}"],
          "purchaseToken": "token-$state-$acknowledged",
          "purchaseState": $state,
          "acknowledged": $acknowledged,
          "purchaseTime": 1700000000000,
          "packageName": "com.littlebridge.turn"
        }
        """.trimIndent(),
        "test-signature",
    )
}
