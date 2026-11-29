package com.littlebridge.turn.data.ads.core

/**
 * Result of an ad show operation (PRD §52). Every ad operation returns one.
 * Ad failure never crashes the app — all SDK calls are wrapped.
 */
sealed class AdResult {
    /** Ad was shown and dismissed by the user. */
    data object Shown : AdResult()

    /** No ad was available to show (no fill, not loaded, provider unavailable). */
    data object NotAvailable : AdResult()

    /** Ad was not eligible to show (frequency, consent, premium, etc.). */
    data class NotEligible(
        val reason: AdEligibilityReason,
    ) : AdResult()

    /** Ad failed to show at the provider/SDK level. */
    data class Failed(
        val reason: AdFailureReason,
    ) : AdResult()
}
