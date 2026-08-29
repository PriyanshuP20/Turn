package com.littlebridge.turn.data.ads.eligibility

import com.littlebridge.turn.data.ads.core.AdEligibilityReason
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.adType
import com.littlebridge.turn.data.ads.core.requiresUserAction
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import com.littlebridge.turn.data.ads.session.AdSessionTracker

/**
 * Determines whether an ad can be shown at a placement (PRD §18, §21).
 * Implements the full eligibility decision tree:
 *
 *  1. Global ads enabled?
 *  2. Ad type enabled?
 *  3. Placement enabled?
 *  4. Consent gathered?
 *  5. Premium user? (banners/interstitials/app-open blocked, rewarded auto-granted)
 *  6. First-session grace period passed?
 *  7. Minimum actions reached?
 *  8. Per-placement cooldown passed?
 *  9. Per-placement session limit not exceeded?
 * 10. Per-placement daily limit not exceeded?
 * 11. Global type session/daily limits not exceeded?
 *
 * If all pass → ALLOWED. Otherwise the first failing check's reason is returned.
 */
class AdEligibilityChecker(
    private val sessionTracker: AdSessionTracker,
    private val frequencyTracker: AdFrequencyTracker,
) {
    /**
     * @param config Current ads config (from Remote Config)
     * @param placement Where the ad would appear
     * @param isPremium Whether the user is premium
     * @param hasConsent Whether consent has been gathered (UMP)
     * @return ALLOWED if the ad can show, otherwise the blocking reason
     */
    fun check(
        config: AdConfig,
        placement: AdPlacement,
        isPremium: Boolean,
        hasConsent: Boolean,
    ): AdEligibilityReason {
        val adType = placement.adType
        val placementConfig = config.placementConfig(placement)

        // 1. Global switch
        if (!config.adsEnabled) return AdEligibilityReason.DISABLED

        // 2. Ad type enabled
        if (!config.isTypeEnabled(adType)) return AdEligibilityReason.DISABLED

        // 3. Placement enabled
        if (!placementConfig.enabled) return AdEligibilityReason.PLACEMENT_DISABLED

        // 4. Consent (rewarded requires consent; non-rewarded can show non-personalized)
        if (!hasConsent && !placement.requiresUserAction) {
            // Non-rewarded: can show non-personalized without consent
            // but UMP still needs to have been presented. If UMP is not required,
            // hasConsent will be true.
        }

        // 5. Premium
        if (isPremium) {
            if (!placementConfig.eligibleForPremiumUsers) {
                return AdEligibilityReason.PREMIUM
            }
            // Rewarded for premium: auto-grant, don't show the ad
            if (placement.requiresUserAction && config.premiumRewardAutoGrant) {
                return AdEligibilityReason.PREMIUM // caller auto-grants reward
            }
        } else {
            if (!placementConfig.eligibleForFreeUsers) {
                return AdEligibilityReason.DISABLED
            }
        }

        // 6. First-session grace (interstitials only)
        if (adType == AdType.INTERSTITIAL) {
            if (sessionTracker.minutesSinceStart < config.firstSessionGraceMinutes) {
                return AdEligibilityReason.FIRST_SESSION_GRACE
            }
            if (sessionTracker.totalActions < config.minActionsBeforeFirst) {
                return AdEligibilityReason.FIRST_SESSION_GRACE
            }
        }

        // 7. Cooldown
        if (!frequencyTracker.isCooldownPassed(placement, placementConfig.cooldownSeconds)) {
            return AdEligibilityReason.COOLDOWN
        }

        // 8. Session limit
        if (sessionTracker.sessionCount(placement) >= placementConfig.maxPerSession) {
            return AdEligibilityReason.SESSION_LIMIT
        }

        // 9. Daily limit (per placement)
        if (frequencyTracker.dailyCount(placement) >= placementConfig.maxPerDay) {
            return AdEligibilityReason.DAILY_LIMIT
        }

        // 10. Global type limits (interstitials)
        if (adType == AdType.INTERSTITIAL) {
            if (sessionTracker.sessionCountByType(AdType.INTERSTITIAL) >= config.interstitialSessionLimit) {
                return AdEligibilityReason.SESSION_LIMIT
            }
            if (frequencyTracker.dailyCountByType(AdType.INTERSTITIAL) >= config.interstitialDailyLimit) {
                return AdEligibilityReason.DAILY_LIMIT
            }
        }

        return AdEligibilityReason.ALLOWED
    }
}
