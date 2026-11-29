package com.littlebridge.turn.data.ads.entitlement

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory mirror of premium status for ad decisions (PRD §12, B.9).
 *
 * This is not a billing stub: [TurnApplication] copies the authoritative
 * [com.littlebridge.turn.data.monetization.entitlement.EntitlementManager]
 * state into this repository, so ad eligibility sees the same entitlement
 * the rest of the app uses. Starting state is free until that copy runs.
 *
 * Premium users:
 *  - No banners, interstitials, or app-open ads
 *  - Rewarded benefits auto-granted (if [AdConfig.premiumRewardAutoGrant] is true)
 */
class EntitlementRepository {
    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    /** Check if the user currently has premium status. */
    fun checkPremium(): Boolean = _isPremium.value

    /** Set premium status (for future IAP integration). */
    fun setPremium(value: Boolean) {
        _isPremium.value = value
    }
}
