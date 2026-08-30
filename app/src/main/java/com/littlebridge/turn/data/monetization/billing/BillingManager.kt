package com.littlebridge.turn.data.monetization.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Google Play Billing client wrapper (PREMIUM_USER_FLOW_SPEC §6).
 *
 * Manages the billing connection lifecycle, product detail queries,
 * purchase queries, and purchase flow launching.
 *
 * Uses Play Billing Library 8.0.0 — queryProductDetailsAsync (not old SKU API).
 */
class BillingManager(
    context: Context,
    private val onPurchasesUpdated: (List<Purchase>) -> Unit,
) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "BillingManager"
    }

    private val appContext = context.applicationContext

    val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            com.android.billingclient.api.PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    /** Start a billing connection. Resolves when connected or failed. */
    suspend fun connect(): Boolean {
        if (billingClient.isReady) return true

        return suspendCancellableCoroutine { cont ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _connectionState.value = BillingConnectionState.CONNECTED
                        Log.d(TAG, "Billing client connected")
                        if (cont.isActive) cont.resume(true)
                    } else {
                        _connectionState.value = BillingConnectionState.FAILED
                        Log.w(TAG, "Billing setup failed: ${billingResult.responseCode}")
                        if (cont.isActive) cont.resume(false)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _connectionState.value = BillingConnectionState.DISCONNECTED
                    Log.d(TAG, "Billing client disconnected")
                }
            })
        }
    }

    /** Query product details from Google Play. */
    suspend fun queryProductDetails(productIds: List<String>, productType: ProductType): List<ProductDetails> {
        if (!billingClient.isReady) {
            val connected = connect()
            if (!connected) return emptyList()
        }

        val billingType = when (productType) {
            ProductType.SUBSCRIPTION -> BillingClient.ProductType.SUBS
            ProductType.ONE_TIME -> BillingClient.ProductType.INAPP
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map { productId ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(billingType)
                        .build()
                },
            )
            .build()

        return suspendCancellableCoroutine { cont ->
            billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val details = productDetailsResult.productDetailsList
                    Log.d(TAG, "Queried ${details.size} product details")
                    if (cont.isActive) cont.resume(details)
                } else {
                    Log.w(TAG, "Product details query failed: ${billingResult.responseCode}")
                    if (cont.isActive) cont.resume(emptyList())
                }
            }
        }
    }

    /** Query existing purchases (for restore and entitlement validation). */
    suspend fun queryPurchases(productType: ProductType): List<Purchase> {
        if (!billingClient.isReady) return emptyList()

        val billingType = when (productType) {
            ProductType.SUBSCRIPTION -> BillingClient.ProductType.SUBS
            ProductType.ONE_TIME -> BillingClient.ProductType.INAPP
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(billingType)
            .build()

        return suspendCancellableCoroutine { cont ->
            billingClient.queryPurchasesAsync(params) { billingResult, purchasesList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Queried ${purchasesList.size} purchases (${billingType})")
                    if (cont.isActive) cont.resume(purchasesList)
                } else {
                    Log.w(TAG, "Purchases query failed: ${billingResult.responseCode}")
                    if (cont.isActive) cont.resume(emptyList())
                }
            }
        }
    }

    /** Launch the Google Play purchase flow. */
    fun launchPurchaseFlow(
        activity: Activity,
        productDetails: ProductDetails,
        offerToken: String?,
    ): Boolean {
        if (!billingClient.isReady) {
            Log.w(TAG, "Billing client not ready — cannot launch purchase flow")
            return false
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)

        if (offerToken != null) {
            productDetailsParamsBuilder.setOfferToken(offerToken)
        }

        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.w(TAG, "Launch billing flow failed: ${result.responseCode}")
            return false
        }
        Log.d(TAG, "Launched billing flow for ${productDetails.productId}")
        return true
    }

    /** Acknowledge a purchase (required within 3 days, Google policy). */
    suspend fun acknowledgePurchase(purchase: Purchase): Boolean {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return false
        if (purchase.isAcknowledged) return true

        val params = com.android.billingclient.api.AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        return suspendCancellableCoroutine { cont ->
            billingClient.acknowledgePurchase(params) { billingResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Purchase acknowledged: ${purchase.products}")
                    if (cont.isActive) cont.resume(true)
                } else {
                    Log.w(TAG, "Acknowledge failed: ${billingResult.responseCode}")
                    if (cont.isActive) cont.resume(false)
                }
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                Log.d(TAG, "Purchases updated: ${purchases?.size ?: 0} items")
                onPurchasesUpdated(purchases ?: emptyList())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d(TAG, "User cancelled purchase")
                onPurchasesUpdated(emptyList())
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                Log.d(TAG, "Item already owned — re-querying")
                onPurchasesUpdated(purchases ?: emptyList())
            }
            else -> {
                Log.w(TAG, "Purchase update error: ${billingResult.responseCode} — ${billingResult.debugMessage}")
                onPurchasesUpdated(emptyList())
            }
        }
    }

    /** Disconnect the billing client. */
    fun disconnect() {
        if (billingClient.isReady) {
            billingClient.endConnection()
            _connectionState.value = BillingConnectionState.DISCONNECTED
            Log.d(TAG, "Billing client disconnected")
        }
    }
}

/** Billing client connection state. */
enum class BillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    FAILED,
}
