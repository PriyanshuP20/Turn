package com.littlebridge.turn.data.monetization.billing

import android.app.Activity
import android.util.Log
import com.android.billingclient.api.ProductDetails
import com.littlebridge.turn.data.monetization.analytics.MonetizationAnalytics
import com.littlebridge.turn.data.monetization.entitlement.EntitlementManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Orchestrates the purchase flow (PREMIUM_USER_FLOW_SPEC §7).
 *
 * Flow:
 *   User selects plan → query product details → launch billing flow →
 *   onPurchasesUpdated → verify → acknowledge → grant entitlement → update UI
 */
class PurchaseProcessor(
    private val billingManager: BillingManager,
    private val entitlementManager: EntitlementManager,
    private val analytics: MonetizationAnalytics,
    /**
     * Injectable launch seam. Production delegates to [BillingManager]; tests
     * can force a failed launch without a live Play connection. Receiving the
     * resolved ProductDetails (nullable) keeps the failure path in one place.
     */
    private val billingFlowLauncher: (Activity, ProductDetails?, String?) -> Boolean =
        { activity, details, offerToken ->
            details != null && billingManager.launchPurchaseFlow(activity, details, offerToken)
        },
    /** Pre-cached details, e.g. after a configuration change. */
    initialProductDetails: List<BillingProductDetails> = emptyList(),
) {
    companion object {
        private const val TAG = "PurchaseProcessor"
    }

    private val _purchaseState = MutableStateFlow(PurchaseState.IDLE)
    val purchaseState: StateFlow<PurchaseState> = _purchaseState.asStateFlow()

    /** Cached product details for display. */
    private val _productDetails = MutableStateFlow(initialProductDetails)
    val productDetails: StateFlow<List<BillingProductDetails>> = _productDetails.asStateFlow()

    /**
     * Load product details from Google Play for display on the premium screen.
     * Returns localized prices — never hardcoded.
     * @param flags Remote config flags to control which products to query.
     */
    suspend fun loadProductDetails(
        flags: com.littlebridge.turn.data.monetization.config.MonetizationFlags =
            com.littlebridge.turn.data.monetization.config
                .MonetizationFlags(),
    ): List<BillingProductDetails> {
        // Build product ID lists from remote config, filtered by enable flags
        val subIds = mutableListOf<String>()
        if (flags.subscriptionsEnabled) {
            subIds.add(flags.premiumMonthlyProductId.ifBlank { BillingProducts.PREMIUM_MONTHLY })
            subIds.add(flags.premiumYearlyProductId.ifBlank { BillingProducts.PREMIUM_YEARLY })
        }

        val oneTimeIds = mutableListOf<String>()
        if (flags.lifetimeEnabled) {
            oneTimeIds.add(flags.lifetimeProductId.ifBlank { BillingProducts.PREMIUM_LIFETIME })
        }
        if (flags.removeAdsEnabled) {
            oneTimeIds.add(flags.removeAdsProductId.ifBlank { BillingProducts.REMOVE_ADS })
        }

        Log.d(TAG, "Querying subs=$subIds, oneTime=$oneTimeIds")

        val subs =
            if (subIds.isNotEmpty()) {
                billingManager.queryProductDetails(subIds, ProductType.SUBSCRIPTION)
            } else {
                emptyList()
            }
        val oneTime =
            if (oneTimeIds.isNotEmpty()) {
                billingManager.queryProductDetails(oneTimeIds, ProductType.ONE_TIME)
            } else {
                emptyList()
            }

        val details =
            (subs + oneTime)
                .mapNotNull { pd ->
                    mapToBillingProductDetails(pd)
                }.sortedBy { it.productType.ordinal }

        _productDetails.value = details
        Log.d(TAG, "Loaded ${details.size} product details")
        return details
    }

    /**
     * Launch the purchase flow for a specific product.
     */
    fun startPurchase(
        activity: Activity,
        productId: String,
    ): Boolean {
        val details = _productDetails.value.find { it.productId == productId }
        if (details == null) {
            Log.w(TAG, "No product details cached for $productId — call loadProductDetails first")
            _purchaseState.value = PurchaseState.FAILED
            analytics.logPurchaseFailed(productId, "no_product_details")
            return false
        }

        _purchaseState.value = PurchaseState.IN_PROGRESS
        val rawDetails = findRawProductDetails(productId)
        val offerToken = rawDetails?.let(::extractOfferToken)
        analytics.logPurchaseFlowStarted(productId)

        // Do not mark entitlement PENDING until the Play flow actually opens.
        // A failed launch previously left both purchaseState=IN_PROGRESS and
        // entitlement=PENDING with no dialog to resolve either.
        val launched = billingFlowLauncher(activity, rawDetails, offerToken)
        if (!launched) {
            _purchaseState.value = PurchaseState.FAILED
            analytics.logPurchaseFailed(productId, "launch_failed")
            return false
        }

        entitlementManager.setPending()
        return true
    }

    /**
     * Handle purchase update from BillingManager callback.
     */
    suspend fun handlePurchaseUpdate(purchases: List<com.android.billingclient.api.Purchase>) {
        if (purchases.isEmpty()) {
            _purchaseState.value = PurchaseState.CANCELLED
            analytics.logPurchaseCancelled()
            return
        }

        for (purchase in purchases) {
            when (purchase.purchaseState) {
                com.android.billingclient.api.Purchase.PurchaseState.PURCHASED -> {
                    _purchaseState.value = PurchaseState.VERIFYING
                    entitlementManager.handleNewPurchase(purchase)
                    _purchaseState.value = PurchaseState.SUCCESS
                    analytics.logPurchaseSuccess(purchase.products.first())
                }

                com.android.billingclient.api.Purchase.PurchaseState.PENDING -> {
                    _purchaseState.value = PurchaseState.PENDING
                    analytics.logPurchasePending(purchase.products.first())
                }

                else -> {
                    _purchaseState.value = PurchaseState.FAILED
                    analytics.logPurchaseFailed(purchase.products.first(), "Unknown state")
                }
            }
        }
    }

    /** Reset to idle state. */
    fun resetState() {
        _purchaseState.value = PurchaseState.IDLE
    }

    // ── Helpers ──

    private var rawProductDetails: List<ProductDetails> = emptyList()

    private fun findRawProductDetails(productId: String): ProductDetails? = rawProductDetails.find { it.productId == productId }

    private fun extractOfferToken(productDetails: ProductDetails): String? =
        when (productDetails.productType) {
            com.android.billingclient.api.BillingClient.ProductType.SUBS -> {
                productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken
            }

            else -> {
                null
            }
        }

    private fun mapToBillingProductDetails(pd: ProductDetails): BillingProductDetails? {
        // Cache raw details for purchase flow
        rawProductDetails = rawProductDetails + pd

        val productType =
            when (pd.productType) {
                com.android.billingclient.api.BillingClient.ProductType.SUBS -> ProductType.SUBSCRIPTION
                else -> ProductType.ONE_TIME
            }

        val price: String
        val priceAmountMicros: Long
        val priceCurrencyCode: String
        var subscriptionPeriod: String? = null

        if (productType == ProductType.SUBSCRIPTION) {
            val offer = pd.subscriptionOfferDetails?.firstOrNull() ?: return null
            val firstPhase = offer.pricingPhases.pricingPhaseList.firstOrNull()
            price = firstPhase?.formattedPrice ?: "N/A"
            priceAmountMicros = firstPhase?.priceAmountMicros ?: 0L
            priceCurrencyCode = firstPhase?.priceCurrencyCode ?: ""
            subscriptionPeriod = firstPhase?.billingPeriod
        } else {
            val oneTime = pd.oneTimePurchaseOfferDetails ?: return null
            price = oneTime.formattedPrice
            priceAmountMicros = oneTime.priceAmountMicros
            priceCurrencyCode = oneTime.priceCurrencyCode
        }

        return BillingProductDetails(
            productId = pd.productId,
            title = pd.title,
            description = pd.description,
            price = price,
            priceAmountMicros = priceAmountMicros,
            priceCurrencyCode = priceCurrencyCode,
            productType = productType,
            subscriptionPeriod = subscriptionPeriod,
            isBestValue = pd.productId == BillingProducts.PREMIUM_YEARLY,
        )
    }
}

/** State of the purchase flow. */
enum class PurchaseState {
    IDLE,
    IN_PROGRESS,
    VERIFYING,
    PENDING,
    SUCCESS,
    CANCELLED,
    FAILED,
}
