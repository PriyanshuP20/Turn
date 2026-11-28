package com.littlebridge.turn.data.ads.eligibility

import com.littlebridge.turn.data.ads.core.AdEligibilityReason
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import com.littlebridge.turn.data.ads.remoteconfig.DefaultAdConfig
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Consent is a prerequisite for every placement, for free and premium users
 * alike (P0-2). No ad request may be made before UMP allows it.
 */
class AdEligibilityCheckerConsentTest {
    private val checker = AdEligibilityChecker(AdSessionTracker(), AdFrequencyTracker())

    /** Every placement enabled and grace period bypassed — only consent can block. */
    private val allPlacementsEnabled =
        AdConfig(
            firstSessionGraceMinutes = 0L,
            minActionsBeforeFirst = 0,
            placementConfigs =
                AdPlacement.entries.associateWith { placement ->
                    DefaultAdConfig.placementConfigs.getValue(placement).copy(enabled = true)
                },
        )

    @Test
    fun noConsentBlocksAllPlacements() {
        for (placement in AdPlacement.entries) {
            assertEquals(
                "free user / $placement",
                AdEligibilityReason.NO_CONSENT,
                checker.check(allPlacementsEnabled, placement, isPremium = false, hasConsent = false),
            )
            assertEquals(
                "premium user / $placement",
                AdEligibilityReason.NO_CONSENT,
                checker.check(allPlacementsEnabled, placement, isPremium = true, hasConsent = false),
            )
        }
    }
}
