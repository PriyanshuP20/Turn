package com.littlebridge.turn.data.ads.placement

import com.littlebridge.turn.data.ads.core.AdConfiguration
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig

/**
 * Resolves a placement to its full configuration (PRD §17).
 * Merges Remote Config values with defaults.
 */
class AdPlacementResolver {
    /**
     * Get the configuration for a placement from the current config snapshot.
     */
    fun resolve(
        config: AdConfig,
        placement: AdPlacement,
    ): AdConfiguration {
        return config.placementConfig(placement)
    }
}
