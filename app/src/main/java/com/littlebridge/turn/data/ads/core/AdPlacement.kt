package com.littlebridge.turn.data.ads.core

/**
 * Turn-specific ad placements (PRD §16). Derived from the actual screens
 * and transitions audited in ADS_SPEC_PLAN Part A.
 *
 * Every placement answers the PRD §60 test:
 * 1. Why is the user seeing this ad here?
 * 2. Is this a natural interruption point?
 * 3. Is the user likely to accept it?
 * 4. Can the user continue immediately if the ad fails?
 * 5. Does the expected revenue justify the UX cost?
 *
 * @see <a href="ADS_SPEC_PLAN.md">B.5 for placement rationale, B.5.1 for exclusion list</a>
 */
enum class AdPlacement {
    // Banners — non-critical surfaces only (PRD §8)
    HOME_BOTTOM,
    LEVEL_SELECT_BOTTOM,
    SETTINGS_BOTTOM,
    STATS_BOTTOM,
    GAME_BOTTOM,

    // Interstitials — natural transitions only (PRD §9)
    LEVEL_COMPLETE,
    DAILY_COMPLETE,
    ENDLESS_RUN_END,

    // Rewarded — user-initiated only (PRD §11)
    EXTRA_LIFE,
    DOUBLE_REWARD,
    HINT_REFRESH,
    CHARACTER_UNLOCK,

    // App-open (PRD §14) — disabled by default, see B.10
    APP_FOREGROUND,
}

/** The ad format for a given placement. */
val AdPlacement.adType: AdType
    get() =
        when (this) {
            AdPlacement.HOME_BOTTOM,
            AdPlacement.LEVEL_SELECT_BOTTOM,
            AdPlacement.SETTINGS_BOTTOM,
            AdPlacement.STATS_BOTTOM,
            AdPlacement.GAME_BOTTOM,
            -> AdType.BANNER

            AdPlacement.LEVEL_COMPLETE,
            AdPlacement.DAILY_COMPLETE,
            AdPlacement.ENDLESS_RUN_END,
            -> AdType.INTERSTITIAL

            AdPlacement.EXTRA_LIFE,
            AdPlacement.DOUBLE_REWARD,
            AdPlacement.HINT_REFRESH,
            AdPlacement.CHARACTER_UNLOCK,
            -> AdType.REWARDED

            AdPlacement.APP_FOREGROUND -> AdType.APP_OPEN
        }

/** Whether this placement requires explicit user action (e.g. tapping "Watch ad"). */
val AdPlacement.requiresUserAction: Boolean
    get() =
        when (this) {
            AdPlacement.EXTRA_LIFE,
            AdPlacement.DOUBLE_REWARD,
            AdPlacement.HINT_REFRESH,
            AdPlacement.CHARACTER_UNLOCK,
            -> true

            else -> false
        }
