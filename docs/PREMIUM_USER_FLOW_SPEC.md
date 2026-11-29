# Premium User Flow — Technical Specification

**Branch:** `feature/premium_user_flow`
**Base:** `development_1.0.2`
**Date:** 2026-08-30
**Implementation status:** Implemented — reconciled with the current tree on 2026-11-29

> **Current status (2026-11-29):** `BillingProducts` defines the four SKUs,
> `BillingManager`/`BillingResultHandler` implement Play Billing 8,
> `EntitlementManager`/`PremiumState` model the entitlement, and the UI gates
> undo (1 free use), hints (level 1 free), characters (ad/premium unlock) and
> ads. The only open work is external: Play Console product configuration,
> server-side purchase verification, and pricing/`remove_ads` decisions. See
> `docs/2026-11-29-todo.md`.

---

## 1. Objective

Implement a payment-based monetization system for LittleBridge using Google Play Billing. The system provides:

1. **Subscriptions** — Monthly and yearly recurring premium plans
2. **One-time purchases** — Lifetime premium and permanent ad removal
3. **Entitlement architecture** — Centralized premium state that gates features and ads
4. **Remote configuration** — Feature flags and product IDs controlled via Firebase Remote Config
5. **Premium UI** — Paywall, plan selector, purchase result, restore purchases
6. **Ads integration** — Premium users see no ads; free users see existing ad system

The system is designed to be extensible — new paid features can be added later without rewriting the billing architecture.

---

## 2. Products

| Product ID | Type | Purpose | Price (India) |
|---|---|---|---|
| `premium_monthly` | Subscription | Main recurring revenue | ₹99/month |
| `premium_yearly` | Subscription | Higher-value annual plan (~41% cheaper) | ₹699/year |
| `remove_ads` | One-time (non-consumable) | Permanent ad removal | TBD |
| `premium_lifetime` | One-time (non-consumable) | Optional lifetime premium | ₹1,999 |

**Notes:**
- Prices are configured in Google Play Console, NOT in the app or Remote Config.
- The app retrieves localized prices from Play Billing API (`ProductDetails`).
- `premium_lifetime` and `remove_ads` may overlap — lifetime includes ad removal.
- Google Play Billing Library **8.0.0** (current as of June 2025).

---

## 3. Free vs Premium Value Proposition

### Free
- Core gameplay functionality (all levels, daily, endless, editor)
- Ads displayed (banners, interstitials, rewarded, app-open)
- Classic + Milo characters free; others ad-locked (3-hour timed unlocks via rewarded ads)
- **Undo**: Limited — disabled after first use per level (1 undo per level, then locked)
- **Hints**: Limited — only level 1 hint (nudge) is free; levels 2-4 require premium

### Premium
- **No ads** — all ad placements suppressed across every screen
- **All characters permanently unlocked** — no ad-locked characters, no timed unlocks
- **Unlimited undo** — undo as many times as needed, no per-level limit
- **All hint levels unlocked** — progressive hints (nudge → highlight ball → first move → full solution)
- **Future premium features** — automatically included

### Feature Gate Summary

| Feature | Free | Premium |
|---|---|---|
| Core gameplay (levels, daily, endless, editor) | ✅ | ✅ |
| Ads | Shown | Removed |
| Characters (Classic + Milo) | ✅ Free | ✅ Free |
| Characters (all others) | Ad-locked (3h timed) | ✅ Permanently unlocked |
| Undo | 1 use per level, then locked | ✅ Unlimited |
| Hint Level 1 (nudge) | ✅ Free | ✅ Free |
| Hint Levels 2-4 (highlight, first move, full solution) | ❌ Locked | ✅ Unlocked |

---

## 4. Remote Configuration

Firebase Remote Config keys:

| Key | Type | Default | Purpose |
|---|---|---|---|
| `payments_enabled` | Boolean | `false` | Master kill switch for all payment features |
| `premium_enabled` | Boolean | `false` | Enable premium subscription products |
| `subscriptions_enabled` | Boolean | `false` | Enable monthly/yearly subscriptions |
| `lifetime_enabled` | Boolean | `false` | Enable lifetime purchase |
| `remove_ads_enabled` | Boolean | `false` | Enable standalone remove-ads purchase |
| `premium_monthly_product_id` | String | `premium_monthly` | Play Console product ID |
| `premium_yearly_product_id` | String | `premium_yearly` | Play Console product ID |
| `lifetime_product_id` | String | `premium_lifetime` | Play Console product ID |
| `remove_ads_product_id` | String | `remove_ads` | Play Console product ID |

**Important:** Prices are NEVER set via Remote Config. Prices come from Play Billing API.

---

## 5. Premium State Machine

```
enum class PremiumState {
    FREE,       // No active entitlement
    PREMIUM,    // Active subscription or lifetime purchase
    EXPIRED,    // Subscription expired (grace period ended)
    PENDING,    // Purchase in progress / awaiting verification
    REVOKED     // Refunded or revoked by Google
}
```

### State Transitions

```
FREE
  ↓  (user purchases)
PENDING
  ↓  (Google confirms payment)
PREMIUM
  ↓  (subscription expires)
EXPIRED → FREE
  ↓  (refund/revocation)
REVOKED → FREE
```

### Key Rules
- Having purchased something once ≠ currently having entitlement
- Subscriptions must be re-validated on app launch and on resume
- Lifetime purchases are permanent (non-consumable)
- `PENDING` state should show "Processing..." in UI
- `EXPIRED` should show a soft prompt to resubscribe

---

## 6. Architecture

### Code Structure

```
data/monetization/
│
├── billing/
│   ├── BillingManager.kt          — Play Billing client wrapper
│   ├── BillingRepository.kt       — Product details queries, purchase queries
│   ├── BillingProduct.kt          — Product ID definitions and details model
│   ├── PurchaseProcessor.kt       — Purchase flow orchestration
│   └── BillingResultHandler.kt    — Error/success result mapping
│
├── entitlement/
│   ├── EntitlementManager.kt      — Central entitlement state (StateFlow)
│   ├── EntitlementRepository.kt   — Persistence + backend verification
│   ├── PremiumState.kt            — Enum (FREE, PREMIUM, EXPIRED, PENDING, REVOKED)
│   └── FeatureAccess.kt           — Feature gate checks (isAdsRemoved, isPremium)
│
├── config/
│   └── MonetizationConfig.kt      — Remote Config reader for payment flags
│
└── analytics/
    └── MonetizationAnalytics.kt   — Revenue funnel and conversion events
```

```
presentation/monetization/
│
├── PremiumScreen.kt               — Main premium upgrade screen
├── Paywall.kt                     — Modal paywall shown when hitting a gate
├── PlanSelector.kt                — Monthly/Yearly/Lifetime plan cards
├── PurchaseResultDialog.kt        — Success/failure/pending result
└── RestorePurchasesButton.kt      — Restore previous purchases
```

### Layer Diagram

```
                   USER
                     │
                     ▼
               Premium Screen
                     │
             ┌───────┴───────┐
             │               │
          One-time       Subscription
          purchase          plan
             │               │
             └───────┬───────┘
                     ▼
            Google Play Billing
                     │
                     ▼
              Purchase Token
                     │
                     ▼
            Purchase Processor
                     │
             ┌───────┴───────┐
             │               │
       Local entitlement   Backend
             │           verification
             │               │
             └───────┬───────┘
                     ▼
             Entitlement State
                     │
        ┌────────────┼────────────┐
        ▼            ▼            ▼
     Premium     Remove Ads    Paid Feature
```

---

## 7. Purchase Flow

```
User taps "Go Premium"
       ↓
Query Google Play (queryProductDetailsAsync)
       ↓
Get ProductDetails (localized price, name, description)
       ↓
Display Premium Screen with plan cards
       ↓
User selects plan (Monthly / Yearly / Lifetime / Remove Ads)
       ↓
Launch Billing Flow (launchBillingFlow)
       ↓
Google Play payment UI
       ↓
Purchase result (onPurchasesUpdated)
       ↓
Verify purchase token
       ↓
Grant entitlement (update PremiumState)
       ↓
Update UI (show success, hide ads)
```

### Purchase Verification

**Do NOT do:**
```kotlin
if (purchaseSuccessful) {
    isPremium = true  // ← Never store a bare boolean
}
```

**Do:**
```
Google Play
     ↓
Purchase token
     ↓
Verification (local signature check + backend if available)
     ↓
Entitlement (PremiumState.PREMIUM)
     ↓
Premium access
```

The backend should ultimately be the trusted source for entitlement. For initial launch without a backend, use Play Billing's local signature verification + `acknowledgePurchase`.

---

## 8. Feature Gating ↔ Premium Integration

### 8.1 Ad Removal

The existing ad system must check entitlement before showing any ad:

```kotlin
// Before showing any ad:
if (entitlementManager.isAdsRemoved()) {
    // Don't show ad — premium user
    return
} else {
    // Ad system decides whether to show (existing logic)
    adOrchestrator.show(...)
}
```

All existing banner, interstitial, rewarded, and app-open placements must check `FeatureAccess.isAdsRemoved()`:
- Characters screen banner
- Create/Custom screen banner
- Editor screen banner
- Stats screen banners (3)
- Daily screen banner
- Endless screen banner
- Settings screen banners (3)
- Rewarded character unlocks (premium users get all characters permanently)
- App-open ads
- Interstitials between levels

### 8.2 Character Unlocks

- Premium users: ALL characters permanently unlocked (no ad-locked characters, no timed unlocks)
- Free users: Classic + Milo free, others ad-locked (3-hour timed unlocks via rewarded ads)
- Implementation: `FeatureAccess.isPremium()` check in `Character.kt` / `CharactersScreen.kt`
- When premium expires: characters revert to ad-locked state (except Classic + Milo)

### 8.3 Undo — Per-Level Limit for Free Users

Currently undo is unlimited for all users. The premium gate adds a per-level limit for free users.

**Free user behavior:**
- First undo per level: allowed (existing behavior)
- After first undo: `usedUndo = true` → undo button disabled for the rest of that level
- Undo button shows a lock icon or "Premium" badge when disabled
- Tapping the locked undo button shows the paywall

**Premium user behavior:**
- Unlimited undo (existing behavior, no change)
- No lock icon, no limit

**Implementation:**
- `GameViewModel` already tracks `usedUndo: Boolean`
- `GameUiState` already has `isUndoAvailable` and `usedUndo`
- Gate: `state.isUndoAvailable && (!state.usedUndo || entitlementManager.isPremium())`
- When free user taps locked undo → show paywall with trigger `undo_limit`

### 8.4 Hints — Progressive Levels Locked for Free Users

Currently the hint system has 4 progressive levels:
1. **Nudge** — tells user which ball to focus on
2. **Highlight ball** — visually highlights the ball to move
3. **First move** — shows the first rotation in the solution
4. **Full solution** — shows the complete solution path

**Free user behavior:**
- Hint Level 1 (nudge): ✅ Free
- Hint Levels 2-4: ❌ Locked — tapping shows paywall
- Hint button shows a lock icon on levels 2-4

**Premium user behavior:**
- All 4 hint levels: ✅ Unlocked
- Progressive hints work as currently implemented

**Implementation:**
- `GameViewModel.onHint()` checks `entitlementManager.isPremium()` before advancing past level 1
- `GameUiState` gains `hintLocked: Boolean` to communicate lock state to UI
- When free user taps hint and is already at level 1 → show paywall with trigger `hint_locked`
- Hint button shows lock icon when `hintLocked && !isPremium`

---

## 9. Premium Screen UI

### Layout

```
╭──────────────────────────────────────╮
│                                      │
│         ✨ Go Premium                │
│                                      │
│   Unlock the full LittleBridge       │
│   experience.                        │
│                                      │
│   ┌──────────────────────────────┐   │
│   │ ✓  No ads                    │   │
│   │ ✓  All characters unlocked   │   │
│   │ ✓  Unlimited undo            │   │
│   │ ✓  All hint levels           │   │
│   │ ✓  Future updates included   │   │
│   └──────────────────────────────┘   │
│                                      │
│   ┌──────────────────────────────┐   │
│   │  Monthly                     │   │
│   │  ₹99/month                   │   │
│   │  Cancel anytime               │   │
│   └──────────────────────────────┘   │
│                                      │
│   ┌──────────────────────────────┐   │
│   │  Yearly          Best Value   │   │
│   │  ₹699/year                  │   │
│   │  ~41% cheaper                │   │
│   └──────────────────────────────┘   │
│                                      │
│   ┌──────────────────────────────┐   │
│   │  Lifetime                    │   │
│   │  ₹1,999 one-time             │   │
│   │  Pay once, forever            │   │
│   └──────────────────────────────┘   │
│                                      │
│   ┌──────────────────────────────┐   │
│   │       Continue →              │   │
│   └──────────────────────────────┘   │
│                                      │
│         Restore Purchases            │
│                                      │
│   Subscriptions auto-renew unless    │
│   cancelled. Manage in Play Store.   │
│                                      │
╰──────────────────────────────────────╯
```

### Plan Card States
- **Unselected:** Default card style
- **Selected:** Highlighted with accent border
- **Best Value badge:** Yearly plan gets a "Best Value" tag
- **Price:** Retrieved from Play Billing API (localized)

### Paywall (Modal)
Shown when a free user hits a premium-only gate:
- Compact version of premium screen
- "Unlock with Premium" CTA
- "Maybe Later" dismiss button
- Does NOT block app usage (just informs)

---

## 10. Lifecycle Events

### App Launch
1. Initialize `BillingManager` (connect to Play Billing)
2. Query existing purchases (`queryPurchasesAsync`)
3. Validate entitlement state
4. Update `PremiumState` StateFlow
5. Ads system reads entitlement → suppresses ads if premium

### App Resume
1. Re-query purchases (subscription may have expired)
2. Re-validate entitlement
3. Update UI if state changed

### Purchase Complete
1. `onPurchasesUpdated` callback
2. Verify purchase signature
3. Acknowledge purchase (required within 3 days)
4. Grant entitlement
5. Update UI
6. Log analytics event

### Subscription Expiry
1. Detected on next `queryPurchasesAsync`
2. `PremiumState` → `EXPIRED` → `FREE`
3. Ads re-enabled
4. Characters re-locked (except Classic + Milo)
5. Optional: Show "Your premium expired" soft prompt

### Restore Purchases
1. User taps "Restore Purchases"
2. `queryPurchasesAsync`
3. If valid purchase found → grant entitlement
4. If no purchase found → show "No purchases found"
5. If purchase found but expired → show "Your subscription has expired"

---

## 11. Analytics Events

| Event | Parameters | When |
|---|---|---|
| `premium_screen_viewed` | `current_state` | User opens premium screen |
| `premium_plan_selected` | `plan_type`, `price` | User selects a plan |
| `purchase_flow_started` | `product_id`, `plan_type` | User taps Continue |
| `purchase_success` | `product_id`, `plan_type`, `price` | Purchase confirmed |
| `purchase_failed` | `product_id`, `error_code`, `error_message` | Purchase failed |
| `purchase_cancelled` | `product_id` | User cancelled in Play UI |
| `purchase_pending` | `product_id` | Payment processing |
| `entitlement_granted` | `entitlement_type`, `source` | Entitlement activated |
| `entitlement_revoked` | `reason` | Refund or revocation |
| `entitlement_expired` | `plan_type` | Subscription expired |
| `restore_purchases_tapped` | — | User taps restore |
| `restore_purchases_success` | `entitlement_type` | Restore found valid purchase |
| `restore_purchases_empty` | — | Restore found nothing |
| `paywall_shown` | `trigger` | Paywall displayed at a gate |
| `paywall_dismissed` | `trigger` | User dismissed paywall |
| `ads_suppressed` | `reason` (premium) | Ad skipped due to entitlement |

---

## 12. Error Handling

| Scenario | Behavior |
|---|---|
| Play Billing unavailable | Show "Store unavailable" message, retry button |
| Network error during purchase | Play handles this; show error from `BillingResult` |
| Purchase verification failed | Do NOT grant entitlement; show "Verification failed" |
| User already owns product | Acknowledge, grant entitlement, show "Already purchased" |
| Pending purchase | Show "Processing..." state, check later |
| Refund/revocation | Revoke entitlement, re-enable ads |
| Grace period (subscription) | Keep premium active, show "Payment failed — update payment method" |

---

## 13. Security

- **Never** store `isPremium = true` as a bare boolean
- Use Play Billing's signature verification for local validation
- Acknowledge all purchases within 3 days (Google requirement)
- If backend available: send purchase token to backend for server-side verification
- Do not expose product prices in Remote Config or app code
- Do not log purchase tokens or sensitive payment data

---

## 14. Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| `com.android.billingclient:billing-ktx` | `8.0.0` | Google Play Billing Library |
| `com.google.firebase:firebase-config-ktx` | (existing BOM) | Remote Config for payment flags |

---

## 15. Testing

### Unit Tests
- `PremiumState` transitions (FREE → PENDING → PREMIUM → EXPIRED → FREE)
- `PremiumState` revocation path (PREMIUM → REVOKED → FREE)
- `FeatureAccess.isAdsRemoved()` returns correct value per state
- `FeatureAccess.isPremium()` returns correct value per state
- Remote Config flag parsing
- Product ID resolution from Remote Config

### Integration Tests (instrumented)
- BillingManager connection lifecycle
- Product details query returns expected products
- Purchase flow with test purchases (Play Console test track)
- Restore purchases flow
- Subscription expiry detection

> **Doc review 2026-11-29:** the code-level Definition of Done items are implemented; the unchecked boxes below are the device/Play Console verification matrix (TODO-72/73), not missing code.

### Manual Test Cases
- [ ] Free user sees ads in all placements
- [ ] Premium user sees NO ads anywhere
- [ ] Premium user has all characters unlocked permanently
- [ ] Free user: first undo per level works, second undo is locked
- [ ] Free user: tapping locked undo shows paywall
- [ ] Premium user: unlimited undo works with no lock
- [ ] Free user: hint level 1 (nudge) works
- [ ] Free user: tapping hint again (level 2) shows paywall
- [ ] Premium user: all 4 hint levels work progressively
- [ ] Purchase monthly → premium active → ads removed, undo unlimited, hints unlocked
- [ ] Purchase yearly → premium active → same as monthly
- [ ] Purchase lifetime → premium active permanently
- [ ] Purchase remove_ads → ads removed, undo still limited, hints still locked (remove_ads only removes ads)
- [ ] Cancel subscription → premium expires → ads return, undo limited, hints locked
- [ ] Restore purchases after reinstall → entitlement restored
- [ ] Restore purchases with no purchases → "No purchases found"
- [ ] Paywall shown when free user hits undo limit
- [ ] Paywall shown when free user taps hint level 2+
- [ ] Paywall shown when free user taps locked character
- [ ] Paywall dismissible without blocking app
- [ ] Premium screen shows localized prices from Play
- [ ] Kill switch (payments_enabled=false) hides all premium UI
- [ ] Network error during purchase → error message shown
- [ ] Purchase cancelled → no entitlement change

---

## 16. Definition of Done

- [ ] Google Play Billing 8.0.0 integrated
- [ ] Products configured in Play Console (monthly, yearly, lifetime, remove_ads)
- [ ] BillingManager connects and queries product details
- [ ] Purchase flow works for all 4 products
- [ ] EntitlementManager tracks PremiumState via StateFlow
- [ ] FeatureAccess gates ads across all placements
- [ ] FeatureAccess gates character unlocks (premium = all unlocked)
- [ ] FeatureAccess gates undo (free = 1 per level, premium = unlimited)
- [ ] FeatureAccess gates hints (free = level 1 only, premium = all 4 levels)
- [ ] Premium screen with plan selector and localized prices
- [ ] Paywall modal at premium gates (characters, undo, hints)
- [ ] Restore purchases flow
- [ ] Subscription expiry detection on resume
- [ ] Remote Config flags control all payment features
- [ ] Analytics events for full revenue funnel
- [ ] Localized strings (en/es/de)
- [ ] Unit tests pass
- [ ] Manual test cases pass
- [ ] Kill switch tested
- [ ] No ads shown to premium users (verified on device)
- [ ] All characters unlocked for premium users (verified on device)
- [ ] Undo unlimited for premium users (verified on device)
- [ ] All hint levels available for premium users (verified on device)
- [ ] Free user undo locked after 1 use per level (verified on device)
- [ ] Free user hints locked after level 1 (verified on device)
- [ ] Build succeeds and committed to `feature/premium_user_flow`
