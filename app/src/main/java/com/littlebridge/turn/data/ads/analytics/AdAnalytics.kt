package com.littlebridge.turn.data.ads.analytics

import com.littlebridge.turn.data.ads.core.AdEligibilityReason
import com.littlebridge.turn.data.ads.core.AdFailureReason
import com.littlebridge.turn.data.ads.core.AdPlacement

/**
 * Centralized ads analytics adapter (PRD §29 / B.16).
 * Routes all ad events through one place — screens never call Firebase directly.
 *
 * Event taxonomy (15 events):
 *  - ad_request         — ad load requested
 *  - ad_loaded          — ad loaded successfully
 *  - ad_no_fill         — provider had no fill
 *  - ad_load_failed     — load failed
 *  - ad_shown           — ad displayed to user
 *  - ad_impression      — ad impression recorded
 *  - ad_click           — user clicked ad
 *  - ad_dismissed       — ad closed by user
 *  - ad_show_failed     — show failed
 *  - ad_reward_completed — rewarded ad completed, reward granted
 *  - ad_reward_duplicate — duplicate reward callback (ignored)
 *  - ad_frequency_blocked — ad blocked by frequency/eligibility
 *  - ad_consent_blocked  — ad blocked by no consent
 *  - ad_revenue          — revenue recorded (with value)
 *  - ad_provider_fallback — fell back to next provider
 */
class AdAnalytics(
    private val logger: AdEventLogger,
) {
    fun logRequest(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_request",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logLoaded(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_loaded",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logNoFill(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_no_fill",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logLoadFailed(
        placement: AdPlacement,
        provider: String,
        reason: AdFailureReason,
    ) {
        logger.log(
            "ad_load_failed",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
                "failure_reason" to reason.name,
            ),
        )
    }

    fun logShown(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_shown",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logImpression(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_impression",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logClick(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_click",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logDismissed(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_dismissed",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logShowFailed(
        placement: AdPlacement,
        provider: String,
        reason: AdFailureReason,
    ) {
        logger.log(
            "ad_show_failed",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
                "failure_reason" to reason.name,
            ),
        )
    }

    fun logRewardCompleted(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_reward_completed",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logRewardDuplicate(
        placement: AdPlacement,
        provider: String,
    ) {
        logger.log(
            "ad_reward_duplicate",
            mapOf(
                "placement" to placement.name,
                "provider" to provider,
            ),
        )
    }

    fun logFrequencyBlocked(
        placement: AdPlacement,
        reason: AdEligibilityReason,
    ) {
        logger.log(
            "ad_frequency_blocked",
            mapOf(
                "placement" to placement.name,
                "block_reason" to reason.name,
            ),
        )
    }

    fun logConsentBlocked(placement: AdPlacement) {
        logger.log(
            "ad_consent_blocked",
            mapOf(
                "placement" to placement.name,
            ),
        )
    }

    fun logProviderFallback(
        placement: AdPlacement,
        fromProvider: String,
        toProvider: String,
    ) {
        logger.log(
            "ad_provider_fallback",
            mapOf(
                "placement" to placement.name,
                "from_provider" to fromProvider,
                "to_provider" to toProvider,
            ),
        )
    }
}

/** Abstraction over the actual logging implementation (Firebase Analytics). */
interface AdEventLogger {
    fun log(
        eventName: String,
        params: Map<String, Any>,
    )
}

/** Firebase Analytics implementation of [AdEventLogger]. */
class FirebaseAdEventLogger(
    private val context: android.content.Context,
) : AdEventLogger {
    override fun log(
        eventName: String,
        params: Map<String, Any>,
    ) {
        runCatching {
            val firebase =
                com.google.firebase.analytics.FirebaseAnalytics
                    .getInstance(context)
            val bundle = android.os.Bundle()
            params.forEach { (key, value) ->
                when (value) {
                    is String -> bundle.putString(key, value)
                    is Int -> bundle.putInt(key, value)
                    is Long -> bundle.putLong(key, value)
                    is Double -> bundle.putDouble(key, value)
                    is Boolean -> bundle.putBoolean(key, value)
                    else -> bundle.putString(key, value.toString())
                }
            }
            firebase.logEvent(eventName, bundle)
        }
    }
}
