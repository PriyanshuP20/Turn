package com.littlebridge.turn.data.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.monetization.analytics.MonetizationAnalytics
import com.littlebridge.turn.data.monetization.billing.BillingManager
import com.littlebridge.turn.data.monetization.billing.BillingProducts
import com.littlebridge.turn.data.monetization.billing.PurchaseProcessor
import com.littlebridge.turn.data.monetization.billing.PurchaseState
import com.littlebridge.turn.data.monetization.billing.ProductType
import com.littlebridge.turn.data.monetization.config.MonetizationConfig
import com.littlebridge.turn.data.monetization.config.MonetizationFlags
import com.littlebridge.turn.data.monetization.entitlement.EntitlementManager
import com.littlebridge.turn.data.monetization.entitlement.EntitlementType
import com.littlebridge.turn.data.monetization.entitlement.FeatureAccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.littlebridge.turn.data.monetization.entitlement.PremiumState
import kotlinx.coroutines.flow.StateFlow

/**
 * Top-level monetization manager (PREMIUM_USER_FLOW_SPEC §6).
 *
 * Wires together BillingManager, EntitlementManager, PurchaseProcessor,
 * MonetizationConfig, and MonetizationAnalytics.
 *
 * Inject this into TurnApplication and access throughout the app.
 */
class MonetizationManager(context: Context) {

    companion object {
        private const val TAG = "MonetizationManager"
    }

    private val analytics = Analytics(context)
    val monetizationAnalytics = MonetizationAnalytics(analytics)

    val config = MonetizationConfig(context)

    private val _billingManager: BillingManager =
        BillingManager(context) { purchases: List<com.android.billingclient.api.Purchase> ->
        // Process immediately — deferring to the next onResume could lose
        // purchases entirely (a second callback would overwrite the field)
        // and delays grants until the user backgrounds the app.
        scope.launch { purchaseProcessor.handlePurchaseUpdate(purchases) }
    }

    /** App-lifetime scope for billing callbacks — this manager is a singleton. */
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val entitlementManager: EntitlementManager = EntitlementManager(context, _billingManager)
    val purchaseProcessor: PurchaseProcessor = PurchaseProcessor(_billingManager, entitlementManager, monetizationAnalytics)

    /** Feature access gates — use throughout the app. */
    fun features(): FeatureAccess = entitlementManager.features()

    /** Current premium state. */
    val premiumState: StateFlow<PremiumState> = entitlementManager.state

    /** Current entitlement type. */
    val entitlementType: StateFlow<EntitlementType> = entitlementManager.entitlementType

    /** Current monetization flags. */
    val flags: StateFlow<MonetizationFlags> = config.config

    /** Whether the premium screen is available (master kill switch + at least one product enabled). */
    fun isPremiumScreenAvailable(): Boolean = flags.value.isPremiumScreenAvailable

    /**
     * Initialize on app launch:
     * 1. Connect billing client
     * 2. Load cached entitlement for fast UI
     * 3. Fetch remote config
     * 4. Validate entitlement against Play
     */
    suspend fun initialize() {
        Log.d(TAG, "Initializing monetization system")

        // Load cached entitlement for fast UI render
        entitlementManager.loadCachedEntitlement()

        // Fetch remote config (best-effort)
        runCatching { config.fetchAndActivate() }

        // Connect billing client and validate (with timeout — don't block forever)
        val connected = kotlinx.coroutines.withTimeoutOrNull(5000L) {
            _billingManager.connect()
        } ?: false
        if (connected) {
            entitlementManager.validateEntitlement()
        } else {
            Log.w(TAG, "Billing client not connected — using cached entitlement")
        }
    }

    /**
     * Re-validate entitlement on app resume.
     * Handles subscription expiry and revocation.
     */
    suspend fun onResume() {
        if (_billingManager.connectionState.value == com.littlebridge.turn.data.monetization.billing.BillingConnectionState.CONNECTED) {
            entitlementManager.validateEntitlement()
        }
    }

    /**
     * Load product details for the premium screen.
     */
    suspend fun loadProductDetails() = purchaseProcessor.loadProductDetails(flags.value)

    /**
     * Start a purchase for the given product ID.
     */
    fun startPurchase(activity: Activity, productId: String): Boolean {
        Log.d(TAG, "startPurchase called — productId=$productId")
        val result = purchaseProcessor.startPurchase(activity, productId)
        Log.d(TAG, "startPurchase result=$result")
        return result
    }

    /**
     * Restore purchases — query Play and re-validate.
     */
    suspend fun restorePurchases(): Boolean {
        monetizationAnalytics.logRestorePurchasesTapped()
        val before = entitlementType.value
        entitlementManager.validateEntitlement()
        val after = entitlementType.value

        return if (after != EntitlementType.NONE && after != before) {
            monetizationAnalytics.logRestorePurchasesSuccess(after.name)
            true
        } else if (after == EntitlementType.NONE) {
            monetizationAnalytics.logRestorePurchasesEmpty()
            false
        } else {
            // Already had entitlement
            true
        }
    }

    /** Disconnect billing client on app destroy. */
    fun destroy() {
        _billingManager.disconnect()
    }
}
