package com.littlebridge.turn.data.ads.core

/**
 * Ad format types supported by the ads infrastructure (PRD §8, §13).
 *
 * Not every provider supports every type — providers report availability
 * via [AdProvider.isAvailable]. New formats (e.g. REWARDED_INTERSTITIAL)
 * can be added without changing the application architecture.
 */
enum class AdType {
    BANNER,
    INTERSTITIAL,
    REWARDED,
    NATIVE,
    APP_OPEN,
    REWARDED_INTERSTITIAL,
}
