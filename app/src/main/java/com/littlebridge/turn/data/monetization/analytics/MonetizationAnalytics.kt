package com.littlebridge.turn.data.monetization.analytics

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents

/**
 * Monetization analytics events (PREMIUM_USER_FLOW_SPEC §11).
 * Uses the existing Analytics infrastructure.
 */
class MonetizationAnalytics(
    private val analytics: Analytics,
) {
    fun logPremiumScreenViewed(currentState: String) {
        analytics.log(AnalyticsEvents.PREMIUM_SCREEN_VIEWED, mapOf("current_state" to currentState))
    }

    fun logPremiumPlanSelected(
        planType: String,
        price: String,
    ) {
        analytics.log(
            AnalyticsEvents.PREMIUM_PLAN_SELECTED,
            mapOf(
                "plan_type" to planType,
                "price" to price,
            ),
        )
    }

    fun logPurchaseFlowStarted(productId: String) {
        analytics.log(
            AnalyticsEvents.PURCHASE_FLOW_STARTED,
            mapOf(
                "product_id" to productId,
            ),
        )
    }

    fun logPurchaseSuccess(productId: String) {
        analytics.log(
            AnalyticsEvents.PURCHASE_SUCCESS,
            mapOf(
                "product_id" to productId,
            ),
        )
    }

    fun logPurchaseFailed(
        productId: String,
        errorMessage: String,
    ) {
        analytics.log(
            AnalyticsEvents.PURCHASE_FAILED,
            mapOf(
                "product_id" to productId,
                "error_message" to errorMessage,
            ),
        )
    }

    fun logPurchaseCancelled(productId: String = "") {
        analytics.log(
            AnalyticsEvents.PURCHASE_CANCELLED,
            mapOf(
                "product_id" to productId,
            ),
        )
    }

    fun logPurchasePending(productId: String) {
        analytics.log(
            AnalyticsEvents.PURCHASE_PENDING,
            mapOf(
                "product_id" to productId,
            ),
        )
    }

    fun logEntitlementGranted(
        entitlementType: String,
        source: String,
    ) {
        analytics.log(
            AnalyticsEvents.ENTITLEMENT_GRANTED,
            mapOf(
                "entitlement_type" to entitlementType,
                "source" to source,
            ),
        )
    }

    fun logEntitlementRevoked(reason: String) {
        analytics.log(AnalyticsEvents.ENTITLEMENT_REVOKED, mapOf("reason" to reason))
    }

    fun logEntitlementExpired(planType: String) {
        analytics.log(AnalyticsEvents.ENTITLEMENT_EXPIRED, mapOf("plan_type" to planType))
    }

    fun logRestorePurchasesTapped() {
        analytics.log(AnalyticsEvents.RESTORE_PURCHASES_TAPPED)
    }

    fun logRestorePurchasesSuccess(entitlementType: String) {
        analytics.log(
            AnalyticsEvents.RESTORE_PURCHASES_SUCCESS,
            mapOf(
                "entitlement_type" to entitlementType,
            ),
        )
    }

    fun logRestorePurchasesEmpty() {
        analytics.log(AnalyticsEvents.RESTORE_PURCHASES_EMPTY)
    }

    fun logPaywallShown(trigger: String) {
        analytics.log(AnalyticsEvents.PAYWALL_SHOWN, mapOf("trigger" to trigger))
    }

    fun logPaywallDismissed(trigger: String) {
        analytics.log(AnalyticsEvents.PAYWALL_DISMISSED, mapOf("trigger" to trigger))
    }

    fun logAdsSuppressed(reason: String) {
        analytics.log(AnalyticsEvents.ADS_SUPPRESSED, mapOf("reason" to reason))
    }
}
