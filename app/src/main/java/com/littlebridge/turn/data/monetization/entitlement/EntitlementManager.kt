package com.littlebridge.turn.data.monetization.entitlement

import android.content.Context
import android.util.Log
import com.android.billingclient.api.Purchase
import com.littlebridge.turn.data.monetization.billing.BillingManager
import com.littlebridge.turn.data.monetization.billing.BillingResultHandler
import com.littlebridge.turn.data.monetization.billing.ProductType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

/**
 * Central entitlement manager (PREMIUM_USER_FLOW_SPEC §5, §6).
 *
 * Exposes a [StateFlow] of [PremiumState] that the UI observes.
 * Re-validates entitlement on app launch and resume by querying
 * Google Play purchases.
 *
 * The source of truth is Google Play — not local storage.
 * The local cache (EntitlementRepository) is only for fast UI render.
 */
class EntitlementManager(
    context: Context,
    private val billingManager: BillingManager,
) {
    companion object {
        private const val TAG = "EntitlementManager"
    }

    private val repository = EntitlementRepository(context)
    private val featureAccess = FeatureAccess(this)

    private val _state = MutableStateFlow(PremiumState.FREE)
    val state: StateFlow<PremiumState> = _state.asStateFlow()

    private val _entitlementType = MutableStateFlow(EntitlementType.NONE)
    val entitlementType: StateFlow<EntitlementType> = _entitlementType.asStateFlow()

    /** Quick synchronous check for UI rendering. */
    fun currentEntitlementType(): EntitlementType = _entitlementType.value

    /** Feature access gates — use throughout the app. */
    fun features(): FeatureAccess = featureAccess

    /**
     * Validate entitlement by querying Google Play purchases.
     * Call on app launch and on resume.
     */
    suspend fun validateEntitlement() {
        Log.d(TAG, "Validating entitlement")

        // Query both subscriptions and one-time purchases.  A null result
        // means the query could not run (billing not ready / Play error) —
        // that is "unknown", not "no entitlement": keep the cached state
        // and let the next validation retry instead of revoking premium.
        val subs =
            billingManager.queryPurchases(ProductType.SUBSCRIPTION)
                ?: run {
                    Log.w(TAG, "SUBS query failed — keeping cached entitlement")
                    return
                }
        val oneTime =
            billingManager.queryPurchases(ProductType.ONE_TIME)
                ?: run {
                    Log.w(TAG, "INAPP query failed — keeping cached entitlement")
                    return
                }
        val allPurchases = subs + oneTime

        // Find the best entitlement: PREMIUM > REMOVE_ADS > NONE
        var bestType = EntitlementType.NONE
        var bestPurchase: Purchase? = null

        for (purchase in allPurchases) {
            if (!BillingResultHandler.isPurchaseValid(purchase)) continue

            for (product in purchase.products) {
                val type = featureAccess.entitlementForProduct(product)
                if (type == EntitlementType.PREMIUM) {
                    bestType = EntitlementType.PREMIUM
                    bestPurchase = purchase
                    break
                } else if (type == EntitlementType.REMOVE_ADS && bestType != EntitlementType.PREMIUM) {
                    bestType = EntitlementType.REMOVE_ADS
                    bestPurchase = purchase
                }
            }
            if (bestType == EntitlementType.PREMIUM) break
        }

        if (bestPurchase != null && bestType != EntitlementType.NONE) {
            _entitlementType.value = bestType
            _state.value = PremiumState.PREMIUM
            repository.saveEntitlement(
                type = bestType,
                purchaseToken = bestPurchase.purchaseToken,
                productId = bestPurchase.products.first(),
            )
            Log.d(TAG, "Entitlement validated: $bestType")
        } else {
            // Check if there are any expired/revoked purchases
            val hasExpired =
                allPurchases.any { p ->
                    p.purchaseState == Purchase.PurchaseState.PENDING
                }
            _entitlementType.value = EntitlementType.NONE
            _state.value = if (hasExpired) PremiumState.PENDING else PremiumState.FREE
            repository.clearEntitlement()
            Log.d(TAG, "No active entitlement — state: ${_state.value}")
        }
    }

    /**
     * Handle a new purchase from the billing flow.
     * Called by PurchaseProcessor after onPurchasesUpdated.
     */
    suspend fun handleNewPurchase(purchase: Purchase) {
        val productId = purchase.products.firstOrNull() ?: return
        val type = featureAccess.entitlementForProduct(productId)

        if (type == EntitlementType.NONE) {
            Log.w(TAG, "Unknown product ID: $productId")
            return
        }

        // Acknowledge the purchase (required within 3 days)
        val acknowledged = billingManager.acknowledgePurchase(purchase)
        if (!acknowledged) {
            Log.w(TAG, "Failed to acknowledge purchase — will retry on next validation")
        }

        _entitlementType.value = type
        _state.value = PremiumState.PREMIUM
        repository.saveEntitlement(type, purchase.purchaseToken, productId)
        Log.d(TAG, "Entitlement granted: $type (product=$productId)")
    }

    /** Set state to pending (during purchase flow). */
    fun setPending() {
        _state.value = PremiumState.PENDING
    }

    /** Debug-only: manually set premium state for testing feature gating. */
    fun setDebugPremium(enabled: Boolean) {
        if (enabled) {
            _entitlementType.value = EntitlementType.PREMIUM
            _state.value = PremiumState.PREMIUM
            Log.d(TAG, "Debug premium enabled")
        } else {
            _entitlementType.value = EntitlementType.NONE
            _state.value = PremiumState.FREE
            Log.d(TAG, "Debug premium disabled")
        }
    }

    /** Revoke entitlement (refund or revocation detected). */
    suspend fun revoke() {
        _entitlementType.value = EntitlementType.NONE
        _state.value = PremiumState.REVOKED
        repository.clearEntitlement()
        Log.d(TAG, "Entitlement revoked")
        // Revert to FREE after a moment
        _state.value = PremiumState.FREE
    }

    /** Load cached entitlement for fast UI render on launch. */
    suspend fun loadCachedEntitlement() {
        // Read first value from DataStore flow then stop
        val type = repository.cachedEntitlementType.first()
        _entitlementType.value = type
        _state.value = if (type == EntitlementType.NONE) PremiumState.FREE else PremiumState.PREMIUM
        Log.d(TAG, "Cached entitlement loaded: $type")
    }
}
