package com.littlebridge.turn.data.ads.core

/**
 * Why an ad operation failed at the provider/SDK level (PRD §52).
 * Distinct from [AdEligibilityReason] which covers pre-show gating.
 */
enum class AdFailureReason {
    NO_FILL,
    NETWORK_ERROR,
    INTERNAL_ERROR,
    AD_NOT_LOADED,
    INVALID_STATE,
    PROVIDER_ERROR,
}
