package com.littlebridge.turn.data.monetization.entitlement

/**
 * Premium entitlement state (PREMIUM_USER_FLOW_SPEC §5).
 *
 * Having purchased something once is NOT the same as currently having entitlement.
 * Subscriptions must be re-validated on app launch and resume.
 */
enum class PremiumState {
    /** No active entitlement — free user with ads and feature limits. */
    FREE,

    /** Active subscription or lifetime purchase — all premium features unlocked. */
    PREMIUM,

    /** Subscription expired (grace period ended) — reverts to FREE. */
    EXPIRED,

    /** Purchase in progress / awaiting verification — show "Processing..." in UI. */
    PENDING,

    /** Refunded or revoked by Google — reverts to FREE. */
    REVOKED,
}

/**
 * The type of entitlement a user has (PREMIUM_USER_FLOW_SPEC §2).
 * Used to distinguish between full premium and ad-removal-only.
 */
enum class EntitlementType {
    /** Full premium — ads removed, all characters, unlimited undo, all hints. */
    PREMIUM,

    /** Ad removal only — ads removed but undo/hints still limited. */
    REMOVE_ADS,

    /** No entitlement. */
    NONE,
}
