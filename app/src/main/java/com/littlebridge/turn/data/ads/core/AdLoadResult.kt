package com.littlebridge.turn.data.ads.core

/**
 * Result of loading an ad from a provider (PRD §26/§27).
 */
sealed class AdLoadResult {
    /** Ad loaded successfully and is cached, ready to show. */
    data class Loaded(
        val adObject: Any,
    ) : AdLoadResult()

    /** Provider had no fill for this request. */
    data object NoFill : AdLoadResult()

    /** Load failed with an error. */
    data class Error(
        val reason: AdFailureReason,
    ) : AdLoadResult()
}
