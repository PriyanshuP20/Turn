package com.littlebridge.turn.data.ads.core

/**
 * Pre-show eligibility decision (PRD §21). Returned by the eligibility
 * checker / frequency controller before any ad is requested from a provider.
 *
 * Every value other than [ALLOWED] blocks the ad from showing and is
 * logged to analytics as a diagnostic (ad_frequency_blocked, ad_consent_blocked, etc.).
 */
enum class AdEligibilityReason {
    ALLOWED,
    DISABLED,
    PREMIUM,
    NO_CONSENT,
    PLACEMENT_DISABLED,
    COOLDOWN,
    SESSION_LIMIT,
    DAILY_LIMIT,
    NO_AD,
    INVALID_STATE,
    FIRST_SESSION_GRACE,
}
