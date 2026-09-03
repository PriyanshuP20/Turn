package com.littlebridge.turn.data.ads.entitlement

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User entitlement / premium status (PRD §12, B.9).
 *
 * Stub implementation — always returns free (non-premium).
 * When premium/IAP is implemented, this will query the billing repository.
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
