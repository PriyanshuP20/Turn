package com.littlebridge.turn.data.monetization.billing

import android.util.Log
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase

/**
 * Maps Play Billing results to app-level outcomes (PREMIUM_USER_FLOW_SPEC §12).
 */
object BillingResultHandler {
    private const val TAG = "BillingResult"

    /** Classify a billing response code into a user-facing outcome. */
    fun classify(responseCode: Int): BillingOutcome =
        when (responseCode) {
            com.android.billingclient.api.BillingClient.BillingResponseCode.OK -> {
                BillingOutcome.SUCCESS
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.USER_CANCELED -> {
                BillingOutcome.CANCELLED
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                BillingOutcome.ALREADY_OWNED
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                BillingOutcome.BILLING_UNAVAILABLE
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.DEVELOPER_ERROR -> {
                BillingOutcome.DEVELOPER_ERROR
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.ERROR -> {
                BillingOutcome.ERROR
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED -> {
                BillingOutcome.FEATURE_NOT_SUPPORTED
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> {
                BillingOutcome.ITEM_UNAVAILABLE
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> {
                BillingOutcome.SERVICE_DISCONNECTED
            }

            com.android.billingclient.api.BillingClient.BillingResponseCode.SERVICE_TIMEOUT -> {
                BillingOutcome.SERVICE_TIMEOUT
            }

            else -> {
                BillingOutcome.UNKNOWN
            }
        }

    /** Check if a purchase is valid and acknowledged. */
    fun isPurchaseValid(purchase: Purchase): Boolean =
        purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
            purchase.isAcknowledged

    /** Log a billing result for debugging. */
    fun logResult(
        result: BillingResult,
        context: String,
    ) {
        val outcome = classify(result.responseCode)
        Log.d(TAG, "$context: ${outcome.name} (${result.responseCode}) — ${result.debugMessage}")
    }
}

/** User-facing billing outcome. */
enum class BillingOutcome {
    SUCCESS,
    CANCELLED,
    ALREADY_OWNED,
    BILLING_UNAVAILABLE,
    DEVELOPER_ERROR,
    ERROR,
    FEATURE_NOT_SUPPORTED,
    ITEM_UNAVAILABLE,
    SERVICE_DISCONNECTED,
    SERVICE_TIMEOUT,
    UNKNOWN,
}
