package com.littlebridge.turn.data.monetization.entitlement

import com.littlebridge.turn.data.monetization.billing.BillingProducts

/**
 * Feature access checks (PREMIUM_USER_FLOW_SPEC §8).
 *
 * Centralized gates that the UI and game logic consult before
 * allowing or blocking a feature. All feature gating goes
 * through this single class — no scattered isPremium checks.
 */
class FeatureAccess(private val entitlementManager: EntitlementManager) {
    /** True if the user has any active entitlement that removes ads. */
    fun isAdsRemoved(): Boolean {
        val type = entitlementManager.currentEntitlementType()
        return type == EntitlementType.PREMIUM || type == EntitlementType.REMOVE_ADS
    }

    /** True if the user has full premium (all features unlocked). */
    fun isPremium(): Boolean {
        return entitlementManager.currentEntitlementType() == EntitlementType.PREMIUM
    }

    /** True if all characters should be unlocked (premium only). */
    fun allCharactersUnlocked(): Boolean = isPremium()

    /** True if unlimited undo is available (premium only). */
    fun unlimitedUndo(): Boolean = isPremium()

    /** True if all hint levels are available (premium only). */
    fun allHintsUnlocked(): Boolean = isPremium()

    /** Maximum hint level available to the user. Free = 1, Premium = 4. */
    fun maxHintLevel(): Int = if (isPremium()) 4 else 1

    /** Determine entitlement type from a product ID. */
    fun entitlementForProduct(productId: String): EntitlementType {
        return when (productId) {
            BillingProducts.PREMIUM_MONTHLY,
            BillingProducts.PREMIUM_YEARLY,
            BillingProducts.PREMIUM_LIFETIME,
            -> EntitlementType.PREMIUM
            BillingProducts.REMOVE_ADS -> EntitlementType.REMOVE_ADS
            else -> EntitlementType.NONE
        }
    }
}
