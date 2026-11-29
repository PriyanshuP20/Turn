package com.littlebridge.turn.data.monetization.entitlement

import android.content.Context
import android.util.Log
import com.android.billingclient.api.Purchase
import com.littlebridge.turn.data.monetization.billing.BillingManager
import com.littlebridge.turn.data.monetization.billing.BillingResultHandler
import com.littlebridge.turn.data.monetization.billing.ProductType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Minimal billing surface used for entitlement verification.
 * Extracted so validation can be exercised without a live Play client.
 */
internal interface EntitlementBilling {
    suspend fun queryPurchases(productType: ProductType): List<Purchase>?

    suspend fun acknowledgePurchase(purchase: Purchase): Boolean
}

private class BillingManagerEntitlementBilling(
    private val billingManager: BillingManager,
) : EntitlementBilling {
    override suspend fun queryPurchases(productType: ProductType): List<Purchase>? = billingManager.queryPurchases(productType)

    override suspend fun acknowledgePurchase(purchase: Purchase): Boolean = billingManager.acknowledgePurchase(purchase)
}

/**
 * Central entitlement manager (PREMIUM_USER_FLOW_SPEC §5, §6).
 *
 * Exposes a [StateFlow] of [PremiumState] that the UI observes.
 * Re-validates entitlement on app launch and resume by querying
 * Google Play purchases.
 *
 * The source of truth is Google Play — not local storage.
 * The local cache (EntitlementRepository) is only for fast UI render,
 * and is trusted offline for at most 24 hours after the last successful
 * verification. A definitive invalid result revokes access immediately.
 */
class EntitlementManager internal constructor(
    private val repository: EntitlementRepository,
    private val billing: EntitlementBilling,
    private val clock: () -> Long,
    private val verificationScope: CoroutineScope,
) {
    constructor(
        context: Context,
        billingManager: BillingManager,
    ) : this(
        repository = EntitlementRepository(context),
        billing = BillingManagerEntitlementBilling(billingManager),
        clock = { System.currentTimeMillis() },
        verificationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    )

    companion object {
        private const val TAG = "EntitlementManager"

        /** Offline grace after the last successful verification (24 hours). */
        internal const val OFFLINE_GRACE_MS = 24L * 60 * 60 * 1000
    }

    private val featureAccess: FeatureAccess by lazy { FeatureAccess(this) }
    private val validationMutex = Mutex()

    private val _state = MutableStateFlow(PremiumState.FREE)
    val state: StateFlow<PremiumState> = _state.asStateFlow()

    private val _entitlementType = MutableStateFlow(EntitlementType.NONE)
    val entitlementType: StateFlow<EntitlementType> = _entitlementType.asStateFlow()

    /** Quick synchronous check for UI rendering. */
    fun currentEntitlementType(): EntitlementType = _entitlementType.value

    /** Feature access gates — use throughout the app. */
    fun features(): FeatureAccess = featureAccess

    /**
     * True only while a cached grant is inside the 24h offline grace window.
     * A rolled-back clock (future verification timestamp) or an untimestamped
     * cache yields a negative/zero delta and must resolve to FREE, never to
     * an unbounded provisional grant.
     */
    private fun withinGrace(verifiedAt: Long): Boolean {
        if (verifiedAt <= 0L) return false
        val delta = clock() - verifiedAt
        return delta in 0L..OFFLINE_GRACE_MS
    }

    /**
     * Validate entitlement by querying Google Play purchases.
     * Call on app launch and on resume.
     */
    suspend fun validateEntitlement() =
        validationMutex.withLock {
            Log.d(TAG, "Validating entitlement")

            // Query both subscriptions and one-time purchases. A null result
            // means the query could not run (billing not ready / Play error) —
            // that is "unknown", not "no entitlement": keep the cached state
            // while it is inside its 24h grace, otherwise clear it.
            val subs =
                billing.queryPurchases(ProductType.SUBSCRIPTION)
                    ?: run {
                        keepCacheOnlyWithinGrace("SUBS")
                        return@withLock
                    }
            val oneTime =
                billing.queryPurchases(ProductType.ONE_TIME)
                    ?: run {
                        keepCacheOnlyWithinGrace("INAPP")
                        return@withLock
                    }
            val allPurchases = subs + oneTime

            val best = bestValidPurchase(allPurchases)

            if (best != null) {
                grant(best.first, best.second)
                Log.d(TAG, "Entitlement validated: ${best.first}")
            } else {
                // Play answered definitively: no valid purchase remains.
                _entitlementType.value = EntitlementType.NONE
                _state.value =
                    if (allPurchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }) {
                        PremiumState.PENDING
                    } else {
                        PremiumState.FREE
                    }
                repository.clearEntitlement()
                Log.d(TAG, "No active entitlement — state: ${_state.value}")
            }
        }

    /** Best valid Play purchase, ranked PREMIUM > REMOVE_ADS > NONE. */
    private suspend fun bestValidPurchase(allPurchases: List<Purchase>): Pair<EntitlementType, Purchase>? {
        var bestType = EntitlementType.NONE
        var bestPurchase: Purchase? = null

        for (purchase in allPurchases) {
            var valid = BillingResultHandler.isPurchaseValid(purchase)
            if (!valid && purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                // Self-heal a purchase bought on another device that was
                // never acknowledged; acknowledgement is required by Play.
                valid = billing.acknowledgePurchase(purchase)
            }
            if (!valid) continue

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

        return bestPurchase?.let { bestType to it }
    }

    /** Unavailable Play queries must not extend or silently keep a stale grant. */
    private suspend fun keepCacheOnlyWithinGrace(source: String) {
        Log.w(TAG, "$source query failed — checking offline grace")
        val type = repository.cachedEntitlementType.first()
        if (type == EntitlementType.NONE || !withinGrace(repository.lastVerifiedAt.first())) {
            repository.clearEntitlement()
            _entitlementType.value = EntitlementType.NONE
            _state.value = PremiumState.FREE
            return
        }
        _entitlementType.value = type
        _state.value = PremiumState.PREMIUM
    }

    private suspend fun grant(
        type: EntitlementType,
        purchase: Purchase,
    ) {
        val productId = purchase.products.first()
        _entitlementType.value = type
        _state.value = PremiumState.PREMIUM
        repository.saveEntitlement(type, purchase.purchaseToken, productId, clock())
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

        // Validate before granting: only a PURCHASED token can confer
        // entitlement. A definitive invalid result revokes immediately.
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            Log.w(TAG, "Invalid purchase state (${purchase.purchaseState}) — revoking")
            revoke()
            return
        }
        if (!BillingResultHandler.isPurchaseValid(purchase)) {
            // Fresh purchases arrive unacknowledged; acknowledge them now so
            // the provisional grant is backed by a Play-confirmed purchase.
            val acknowledged = billing.acknowledgePurchase(purchase)
            if (!acknowledged) {
                Log.w(TAG, "Failed to acknowledge purchase — verification will decide")
            }
        }

        // Provisional access from a Play-provided PURCHASED token. The
        // background query below is authoritative and revokes if the
        // purchase is not actually active.
        grant(type, purchase)
        Log.d(TAG, "Provisional entitlement granted: $type — verifying in background")

        verificationScope.launch {
            runCatching { validateEntitlement() }
                .onFailure { Log.w(TAG, "Background entitlement verification failed", it) }
        }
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

    /**
     * Load cached entitlement for fast UI render on launch. The cache is
     * honoured only inside the 24h window since its last verification.
     */
    suspend fun loadCachedEntitlement() {
        val type = repository.cachedEntitlementType.first()
        if (type == EntitlementType.NONE) {
            _entitlementType.value = EntitlementType.NONE
            _state.value = PremiumState.FREE
            return
        }

        val verifiedAt = repository.lastVerifiedAt.first()
        if (withinGrace(verifiedAt)) {
            _entitlementType.value = type
            _state.value = PremiumState.PREMIUM
            Log.d(TAG, "Cached entitlement loaded within grace: $type")
        } else {
            repository.clearEntitlement()
            _entitlementType.value = EntitlementType.NONE
            _state.value = PremiumState.FREE
            Log.w(TAG, "Cached entitlement older than 24h — cleared")
        }
    }
}
