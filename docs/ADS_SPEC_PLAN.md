# Turn — Multi-Provider Ads Monetization System: Exhaustive Spec Plan

Source PRD: `Ads PRD` (Google Doc `1Pv9iykAH9k-SHaTX0S6hD79C29m6ekDmt9A6zhug6z0`).
This document is the **Phase 1 (Audit) + Phase 2 (Design)** deliverable mandated by §59 of the PRD. It maps the PRD onto the **actual** `Turn` codebase — no code is modified until the audit + design are approved.

---

## PART A — AUDIT OF THE EXISTING APPLICATION (PRD §2)

### A.1 Build system & platform
| Item | Value |
|---|---|
| Language | Kotlin (JVM target 17) |
| UI toolkit | Jetpack Compose only (no XML layouts) |
| Architecture | MVVM + unidirectional state (`StateFlow`/`UiState`) + Repository pattern |
| DI | **Manual** — lazy singletons on `TurnApplication` (`turnApp` accessor). No Hilt/Koin. |
| minSdk | 26 |
| targetSdk / compileSdk | 35 |
| Build variants | `debug`, `release` (release: minify + shrink resources, signed via `keystore.properties`) |
| Versioning | `versionCode` 2, `versionName` 1.0.1 |
| Quality gates | ktlint + detekt (config in `config/detekt/detekt.yml`) |
| Tests | JUnit4 + Robolectric + Compose UI test (`createComposeRule`); unit tests include Android resources |

### A.2 Key dependencies (relevant to ads work)
- Compose BOM `2025.08.01`, Material3, activity-compose, lifecycle-runtime-compose/viewmodel-compose `2.9.2`, navigation-compose `2.9.2`.
- DataStore Preferences `1.1.1` (all local persistence).
- Firebase BOM `33.7.0`: **Auth + Firestore only**. **No Firebase Remote Config, no Crashlytics, no Firebase Analytics** yet.
- WorkManager `2.10.0` (daily reminder notifications).
- kotlinx-serialization-json `1.7.3`, kotlinx-coroutines-play-services `1.9.0`.
- **No ad SDK, no Google Play Billing, no mediation SDK present.**

### A.3 Application entry & lifecycle
- `TurnApplication` (`app/TurnApplication.kt`): owns `applicationScope` (SupervisorJob + IO), lazy repositories (`settings`, `auth`, `cloudSync`, `leaderboard`, `community`), `SoundManager`, `HapticsManager`. `onCreate` does: device motion calibration → notification channel → anonymous sign-in (best-effort) → registers `ProcessLifecycleOwner` observer for cloud sync on background. Exposes `Context.turnApp`.
- `MainActivity` (`MainActivity.kt`): `ComponentActivity`, `installSplashScreen()`, `enableEdgeToEdge()`, `singleTask`, `configChanges` handles orientation itself. `setContent` → `TurnTheme` → `CompositionLocalProvider` (reduced motion, high contrast, background theme) → `rememberNavController()` → `TurnNavGraph`. Has a `LifecycleEventObserver` for sound pause/resume; deep-links the daily notification.

### A.4 Navigation & screens (`app/Navigation.kt`, `Routes`)
Single-activity, Nav-Compose graph. Routes:
`HOME`, `LEVELS`, `GAME/{levelId}`, `SETTINGS`, `STATS`, `ACHIEVEMENTS`, `DAILY`, `ENDLESS`, `CUSTOM`, `EDITOR`, `CHARACTERS`, `COMMUNITY`.

Screens (all Compose, all `presentation/<feature>/`):
- `HomeScreen` — hero board, PLAY CTA, mode cards (Levels/Daily/Endless), secondary actions (Characters/Create/Stats/Settings). Vertical scroll column.
- `LevelSelectScreen` — campaign level grid.
- `GameScreen` — the core play surface; renders `PuzzleBoard`, win/fail overlays, experiment bar. **This is where natural ad transition points live.**
- `DailyScreen`, `EndlessScreen`, `CustomLevelsScreen`, `EditorScreen`, `CharactersScreen`, `CommunityScreen`, `SettingsScreen`, `StatsScreen`, `AchievementsScreen`.

### A.5 Game flow & natural ad transition points (critical for placements)
`GameViewModel` emits `GameUiState` with `status: GameStatus { PLAYING, WON, FAILED }`. `GameScreen` reacts:
- **WON** → `WinOverlay` (`OverlayAnimated(visible = state.isWon && !experimental && !awaitingSettle)`): shows stars, coins, perfect-run, "Next Level / Next Puzzle / Done", Replay, Experiment, Watch Replay, Share. `onNextLevel` either pops (Daily/Custom), regenerates (Endless), or navigates to next campaign level.
- **FAILED** → `FailOverlay` (`OverlayAnimated(visible = state.isFailed && !awaitingSettle)`): "Try Again" pill. Endless resets the run on retry; other modes call `GameAction.Restart`.
- A settle delay (`SETTLE_DURATION_MS`) elapses between the rotation resolving and the overlay appearing — **the overlay appearance is the cleanest "natural transition" hook for an interstitial.**
- Modes: `CAMPAIGN`, `DAILY`, `ENDLESS`, `CUSTOM`, plus sandbox/LAB. Endless is a roguelike run (one fall ends the run) — strong rewarded-ad candidate (continue/extra-life).

### A.6 Data layer (`data/`)
Feature-scoped repositories, each backed by DataStore or Firebase:
`auth`, `progress` (`ProgressRepository`, `SettingsRepository`, `StatsRepository`, `PendingGameStore`), `level`, `daily`, `endless`, `custom`, `community`, `achievement`, `secret`, `sync`, `notifications`, `analytics`.

- **`Analytics`** (`data/analytics/Analytics.kt`): minimal sink — `log(event, params)` → Logcat + bounded DataStore ring buffer (cap 100). `AnalyticsEvents` constants: `LEVEL_START/WIN/FAIL/RESTART`, `HINT_USED`, `DAILY_COMPLETE`. Comment explicitly says "swap-ready for Firebase Analytics". **This is the integration point for ad-funnel events.**
- **`SettingsRepository`**: DataStore-backed user prefs (sound, haptics, reduced motion, high contrast, theme, selected character, left-handed, sign-in prompt, daily reminders). **No premium/ad-free/entitlement flag exists.** This is where an `adsRemoved`/`isPremium` entitlement would live once billing is added.
- **`AuthRepository`**: `AuthState { Guest, Google }` — no entitlement surface.

### A.7 Existing monetization
**None.** No ad SDK, no billing, no premium tier, no entitlement, no remote config. The app is currently fully free with no monetization. This is a greenfield ads integration.

### A.8 Persistence & sync
- All local state in DataStore Preferences (per-feature stores).
- `CloudSyncRepository` uploads/downloads DataStore contents to Firestore `users/{uid}/stores/{storeName}` on background/fresh-login. **Any ads-related persisted state (frequency counters, consent) should follow this same pattern if it needs to survive reinstalls / sync across devices.**

### A.9 Lifecycle / config-change handling
- `MainActivity` declares `configChanges="screenSize|smallestScreenSize|screenLayout|orientation"` → Activity is **not** recreated on rotation; Compose handles recomposition. This simplifies ad-lifecycle concerns (PRD §32) — but `ProcessLifecycleOwner` foreground/background must still be the source of truth for app-open ads (PRD §33), and we must guard against `onResume`/`onStart` double-fires.

### A.10 Audit conclusions
1. **Greenfield** — no existing ads/billing to preserve or migrate.
2. **No DI framework** — ads layer must follow the existing `turnApp` lazy-singleton convention; do **not** introduce Hilt just for ads.
3. **No remote config** — must be added (Firebase Remote Config is the natural fit given Firebase is already wired; PRD §37). Local defaults are mandatory.
4. **No entitlement system** — PRD §19 (premium/ad-free) has nothing to hook into yet. Spec must define an `EntitlementRepository` stub that returns "free" today, ready to back a future billing integration. Rewarded-ad gameplay benefits for premium users must be defined.
5. **Compose-only** — banner/native containers must be `AndroidView` + `DisposableEffect` lifecycle-safe (PRD §31). No XML layouts.
6. **Single Activity, configChanges** — simplifies rotation handling; ad orchestration keyed off `ProcessLifecycleOwner` + `Lifecycle.Event.ON_RESUME`/`ON_STOP`.
7. **Analytics is a thin swap-ready sink** — ad events route through the same `Analytics.log()` (and a new dedicated `AdAnalytics` that delegates to it), so call sites never change when Firebase Analytics is later enabled.

---

## PART B — DESIGN (PRD §4–§58)

### B.1 Architectural principle (PRD §3)
The app layer talks only to `AdsManager` + value types (`AdPlacement`, `AdRequest`, `AdResult`, `AdConfiguration`). No screen ever imports an ad SDK. Provider SDKs are isolated behind `AdProvider` implementations in `data/ads/providers/<provider>/`.

### B.2 Target architecture (PRD §4) — adapted to Turn
```
UI (presentation/*)  ── only knows AdsManager + AdPlacement + AdResult
        │
   AdsManager  (entry point; lives on TurnApplication like other repos)
        ├─ AdPlacementResolver   (placement → config; remote-config merged w/ defaults)
        ├─ AdEligibilityChecker  (PRD §18 decision tree)
        ├─ AdFrequencyController (PRD §21 cooldowns/limits)
        ├─ AdSessionManager      (PRD §20 session counters)
        ├─ AdPreloadManager      (PRD §26/§27 load+cache+expiry)
        ├─ AdConsentManager      (PRD §23)
        ├─ AdRemoteConfig        (PRD §37 Firebase Remote Config + local defaults)
        ├─ AdOrchestrator        (provider waterfall/fallback PRD §7/§29)
        ├─ AdProviderRegistry    (PRD §6)
        ├─ AdRevenueTracker      (PRD §35)
        ├─ AdAnalytics           (funnel PRD §34; delegates to existing Analytics)
        ├─ AdCache               (in-memory loaded-ad store)
        ├─ AdDiagnostics         (PRD §44/§54 "why no ad" reasons)
        └─ RewardTransactionManager (PRD §12 idempotent rewards)
```

### B.3 Module / package structure (PRD §56) — fits existing `data/` convention
```
app/src/main/java/com/littlebridge/turn/data/ads/
  core/
    AdsManager.kt
    AdProvider.kt          (interface PRD §5)
    AdPlacement.kt         (enum PRD §16, Turn-specific — see B.5)
    AdType.kt              (BANNER, INTERSTITIAL, REWARDED, NATIVE, APP_OPEN, REWARDED_INTERSTITIAL)
    AdRequest.kt
    AdResult.kt            (sealed PRD §52)
    AdLoadResult.kt        (sealed)
    AdConfiguration.kt
    AdFailureReason.kt
    AdEligibilityReason.kt (ALLOWED/DISABLED/COOLDOWN/... PRD §21)
  registry/AdProviderRegistry.kt
  orchestrator/AdOrchestrator.kt
  placement/AdPlacementResolver.kt
  eligibility/AdEligibilityChecker.kt
  frequency/AdFrequencyController.kt
  session/AdSessionManager.kt
  preload/AdPreloadManager.kt
  cache/AdCache.kt
  consent/AdConsentManager.kt
  remoteconfig/AdRemoteConfig.kt
  analytics/AdAnalytics.kt
  revenue/AdRevenueTracker.kt
  diagnostics/AdDiagnostics.kt
  reward/RewardTransactionManager.kt
  entitlement/EntitlementRepository.kt   (stub: isPremiumFlow = false)
  providers/
    admob/AdMobProvider.kt                (initial provider)
    <future>/...
  debug/AdsDebugPanel.kt                  (debug-build only)
  ui/
    AdsBanner.kt                          (Composable wrapper, AndroidView)
    AdNativeCard.kt                       (Composable native ad surface)
```
`AdsManager` is exposed on `TurnApplication` as `val adsManager: AdsManager by lazy { ... }` — same pattern as `settingsRepository`, `authRepository`, etc.

### B.4 Provider strategy (PRD §7, §55)
- **Initial provider: Google AdMob** (official SDK, Play-compatible, mediation/bidding via AdMob mediation, supports banner/interstitial/rewarded/native/app-open, established). Use AdMob's own mediation/bidding rather than a hand-rolled waterfall (PRD §7). The `AdOrchestrator` still implements provider fallback (PRD §29) for the multi-provider case, but with a single provider initially the "fallback" path is simply no-fill → continue.
- **Future providers** (added later, no app rewrite): e.g. Unity Ads, Meta Audience Network, AppLovin, ironSource — each implements `AdProvider` and registers in `AdProviderRegistry`. The architecture must not assume a single provider.
- **No questionable/unofficial SDKs.**

### B.5 Ad placement enum — Turn-specific (PRD §16)
Derived from the actual screens and transitions audited in Part A. Every placement answers the PRD's "why here / natural interruption / acceptable / continue-on-fail / revenue>UX cost" test (§60).

```kotlin
enum class AdPlacement {
    // Banners — non-critical surfaces only (PRD §8)
    HOME_BOTTOM,              // HomeScreen footer (below secondary actions)
    LEVEL_SELECT_BOTTOM,      // LevelSelectScreen footer
    SETTINGS_BOTTOM,          // SettingsScreen footer
    STATS_BOTTOM,             // StatsScreen footer

    // Interstitials — natural transitions only (PRD §9)
    LEVEL_COMPLETE,           // Campaign win → before navigating to next level
    DAILY_COMPLETE,           // Daily win → before pop to home
    ENDLESS_RUN_END,          // Endless run ended (fail) → before reset

    // Rewarded — user-initiated only (PRD §11)
    EXTRA_LIFE,               // Endless fail overlay: "Watch ad to continue run"
    DOUBLE_REWARD,            // Win overlay: "Double your coins" (campaign/daily)
    HINT_REFRESH,             // (optional, later) refresh hint budget

    // App-open (PRD §14) — gated, see B.10
    APP_FOREGROUND
}
```
**Not placed (PRD §42):** during active gameplay, onboarding, editor, login/sign-in prompt, permission dialogs, error recovery, the win/fail overlay *while it is the active modal* (interstitial fires *after* dismissal / before navigation, never on top of it).

### B.6 Placement configuration matrix (PRD §17) — defaults
| Placement | Type | enabled | cooldown_s | max/session | max/day | requiresUserAction | free | premium |
|---|---|---|---|---|---|---|---|---|
| HOME_BOTTOM | BANNER | true | 0 (refresh) | – | – | false | yes | no |
| LEVEL_SELECT_BOTTOM | BANNER | true | 0 | – | – | false | yes | no |
| SETTINGS_BOTTOM | BANNER | true | 0 | – | – | false | yes | no |
| STATS_BOTTOM | BANNER | true | 0 | – | – | false | yes | no |
| LEVEL_COMPLETE | INTERSTITIAL | true | 120 | 4 | 12 | false | yes | no |
| DAILY_COMPLETE | INTERSTITIAL | true | 180 | 1 | 3 | false | yes | no |
| ENDLESS_RUN_END | INTERSTITIAL | true | 120 | 3 | 10 | false | yes | no |
| EXTRA_LIFE | REWARDED | true | 60 | 2 | 6 | true | yes | **yes (auto-grant, see B.9)** |
| DOUBLE_REWARD | REWARDED | true | 0 | 5 | 20 | true | yes | **yes (auto-grant)** |
| HINT_REFRESH | REWARDED | false | – | – | – | true | yes | yes |
| APP_FOREGROUND | APP_OPEN | false (off initially, PRD §14 caution) | 600 | 1 | 4 | false | yes | no |

All values are **remotely configurable** (B.8) and overridable by local defaults. Interstitial defaults satisfy PRD §10 (cooldown 90–180s, max 3–5/session, never back-to-back, never right after a rewarded ad).

### B.7 Frequency policy (PRD §10, §21, §22)
`AdFrequencyController.canShow(placement, adType) → AdEligibilityReason`:
- Global kill switch (`ads_enabled=false`) → `DISABLED`.
- Premium/ad-free active → `PREMIUM` (except rewarded gameplay benefits, B.9).
- Consent not satisfied → `NO_CONSENT`.
- Placement disabled → `PLACEMENT_DISABLED`.
- First-session grace (PRD §22): no interstitials in first `first_session_grace_minutes` (default 5) **or** before `min_actions_before_first` (default 3 level completions). Remotely configurable.
- Cooldown active (per-placement + global interstitial cooldown) → `COOLDOWN`.
- Session limit reached → `SESSION_LIMIT`; daily limit → `DAILY_LIMIT`.
- Consecutive-ad protection: never two full-screen ads back-to-back; never an interstitial immediately after a rewarded completion (track `lastFullScreenAdTimestamp` + `lastRewardedTimestamp`).
- Provider/ad not loaded → `NO_AD`; invalid lifecycle (app backgrounded mid-show) → `INVALID_STATE`.
- Else → `ALLOWED`.

Session state (PRD §20) lives in `AdSessionManager`, persisted to DataStore (survives config changes; reset on new session via `ProcessLifecycleOwner` ON_CREATE semantics + a session-id rotation). **Not** Activity instance state.

### B.8 Remote configuration (PRD §37)
- Add **Firebase Remote Config** dependency (fits existing Firebase stack). `AdRemoteConfig` fetches (with timeout + cached fallback) and merges over `DefaultAdConfig` (in-code safe defaults).
- Keys (PRD §37 list): `ads_enabled`, `banner_enabled`, `interstitial_enabled`, `rewarded_enabled`, `native_enabled`, `app_open_enabled`, `interstitial_cooldown`, `interstitial_session_limit`, `interstitial_daily_limit`, `rewarded_cooldown`, `first_session_grace_minutes`, `min_actions_before_first`, `placement_<id>_enabled`, `provider_<id>_enabled`, `provider_<id>_priority`, plus per-placement overrides.
- **If fetch fails → local defaults. App never unusable because remote config is unavailable.**
- A/B testing (PRD §39): Remote Config variants drive placement config (e.g. interstitial every 3 vs 5 levels). Metrics: ARPDAU, retention, session length, level completion, churn, impressions, revenue. Not optimized for impressions alone.

### B.9 Premium / ad-free & rewarded gameplay benefits (PRD §19)
- `EntitlementRepository`: `val isPremium: Flow<Boolean>` — returns `false` today (no billing yet). Designed so a future Play Billing integration flips this.
- `AdsManager.setAdsDisabled(true)` derives from entitlement. Premium users get **no banners, no interstitials, no app-open**.
- **Rewarded gameplay benefits (EXTRA_LIFE, DOUBLE_REWARD):** premium users receive the equivalent benefit **without watching an ad** (auto-grant), so they are not disadvantaged in Endless/perfect-run economy. This is an explicit product decision; configurable via remote config `premium_reward_auto_grant` (default true).
- Consent/privacy still applies to premium users for any analytics that use personal data.

### B.10 App-open ads (PRD §14) — default OFF
Not enabled in v1 (caution per PRD). Architecture supports it: `APP_FOREGROUND` placement, driven by `ProcessLifecycleOwner` ON_START. Eligibility gates: not first launch, not immediately after onboarding, not immediately after returning from an external flow, not premium, cooldown + session limits respected. Enabled only via remote config flip after retention analysis.

### B.11 Consent & privacy (PRD §23, §24)
- `AdConsentManager` uses **Google Mobile Ads consent SDK / UMP** (official, Play-required) — do **not** invent custom consent UI (PRD §23).
- Responsibilities: determine if consent required, present UMP flow, persist state (DataStore), expose to providers (set personalized-ad flags), support re-opening privacy choices.
- Child-directed / age-sensitive: Turn is a puzzle game (not explicitly child-directed). Make `tagForChildDirectedTreatment` and `tagForUnderAgeOfConsent` **remotely configurable** (PRD §24) with safe defaults (false). AdMob `RequestConfiguration` accordingly.
- Persist consent in DataStore + cloud-syncable like other settings.

### B.12 Initialization (PRD §25)
- `AdsManager.initialize()` runs **asynchronously** from `TurnApplication.onCreate` via `applicationScope` — never blocks startup. App stays responsive if SDK init fails, network is down, consent unresolved, or no inventory.
- MobileAds init is fire-and-forget; providers report readiness via `isInitialized()`. Ads simply become available when ready.

### B.13 Preloading & expiration (PRD §26, §27)
`AdPreloadManager`:
- Interstitial: preload after init and after each eligible transition (so the next LEVEL_COMPLETE ad is ready).
- Rewarded: preload when user is likely to request (e.g. on entering Endless, on win overlay appearing).
- Banner/native: loaded by the container Composable on composition.
- Cache entries track `loadedAt`, `expiresAt`, `provider`, `placement`, `adType`. Expired → destroy + reload. Use provider-recommended expiry. No aggressive preloading of every placement.
- Retry (PRD §28): exponential backoff, max 3 attempts, respect no-internet/no-fill/rate-limit.

### B.14 Fallback & never-block (PRD §29, §30)
`AdOrchestrator`: Provider A → fail → Provider B → fail → … → No Ad. On no ad: **continue the user flow immediately**. No blank fullscreen, no frozen screen, no infinite spinner. `GameScreen` win/fail navigation proceeds regardless of ad outcome (the ad is fire-and-forget with a short readiness check; if not ready in <~1.5s, skip).

### B.15 UI containers (PRD §31, §32, §33)
- `AdsBanner(placement)` Composable: `AndroidView` wrapping `AdView`, `DisposableEffect` for `onDestroy` cleanup, lifecycle-aware (pause/resume via `LifecycleEventObserver`). Adaptive banner size. No clipping.
- `AdNativeCard`: Compose surface rendering native ad assets with mandatory ad attribution (PRD §15, §43). Never mimics a game level/button/notification.
- Rotation: `MainActivity` handles `configChanges` so no Activity recreation; containers must still be idempotent across recomposition. Guard against duplicate ads from repeated `onResume`/`onStart` (PRD §32) — `AdSessionManager` dedupes via a "last shown" guard.

### B.16 Reward security (PRD §12)
`RewardTransactionManager`:
- Reward granted **only** on provider's validated completed-reward callback, never on `adStarted`.
- Idempotent: each reward request has a `rewardId` (placement + sessionId + nonce); grant exactly once. Prevents duplicate callbacks, lifecycle duplication, replay.
- Flow: request → load → user opts in (WATCH) → display → reward callback → validate → grant once → continue.
- On ad closed/cancelled/error → no reward.

### B.17 Analytics & revenue (PRD §34, §35, §36)
`AdAnalytics` delegates to existing `Analytics.log()` (swap-ready for Firebase Analytics). New canonical events (added to `AnalyticsEvents`):
`ad_request, ad_load_started, ad_loaded, ad_load_failed, ad_impression, ad_clicked, ad_closed, ad_reward_earned, ad_show_failed, ad_skipped, ad_blocked, ad_frequency_blocked, ad_consent_blocked, ad_provider_fallback`.
Metadata: `provider, ad_type, placement, session_id, screen, app_version` (+ country/region only if privacy-compliant). No PII.
`AdRevenueTracker`: on paid-event callback → `ad_revenue` event with `currency, provider, ad_format, placement, value`. Keep request/fill/impression/click/revenue **separate** (PRD §36) — never conflate impression with revenue.

### B.18 Error handling & observability (PRD §52, §54)
- `AdResult` sealed: `Shown, NotAvailable, NotEligible, Failed(reason)`. Every ad operation returns one. Ad failure **never crashes the app** — all SDK calls wrapped, errors routed to `AdDiagnostics` + `AdAnalytics`.
- `AdDiagnostics` exposes "why didn't an ad show" reasons (`PREMIUM_USER, COOLDOWN, SESSION_LIMIT, NO_CONSENT, NO_FILL, PROVIDER_ERROR, PLACEMENT_DISABLED, GLOBAL_ADS_DISABLED, AD_NOT_LOADED, INVALID_LIFECYCLE`) for the debug panel and revenue debugging.

### B.19 Debug mode & test ads (PRD §44, §45)
- `AdsDebugPanel` (debug-build only, gated by `BuildConfig.DEBUG`): shows ads enabled, consent state, per-provider readiness, interstitial loaded/cooldown/session count, rewarded loaded, current placement, eligibility reason. No production secrets/IDs.
- **Environment-specific ad unit IDs**: separate `debug`/`staging`/`release` configs. Use Google's official test ad unit IDs in debug. Production IDs never appear in debug builds. Centralized in `AdUnitProviderConfig` per build variant.

### B.20 Kill switch (PRD §38)
`ads_enabled=false` remote-config key → `AdsManager` immediately refuses all new ad displays (in-flight ads finish). Use cases: SDK outage, policy issue, broken implementation, provider outage.

### B.21 Logging (PRD §51)
Structured debug tags: `ADS_REQUEST, ADS_LOAD_SUCCESS, ADS_LOAD_FAILURE, ADS_SHOW, ADS_SHOW_FAILURE, ADS_REWARD, ADS_BLOCKED, ADS_COOLDOWN, ADS_PROVIDER_FALLBACK`. Production logs minimal + privacy-safe.

### B.22 Security (PRD §50)
Ad unit IDs are not secrets → may live in build config. Backend/provider credentials, service accounts, signing keys **never** in the APK. No new secrets introduced.

### B.23 Performance (PRD §49)
No ANRs, no startup delay (async init), no main-thread network, no memory leaks (`DisposableEffect` cleanup, no Activity/View/AdView leaks), no frame drops. All SDK async behavior respects Android lifecycle. Preloading bounded.

---

## PART C — IMPLEMENTATION PLAN (PRD §59, phased)

### Phase 1 — Audit ✅ (this document, Part A)
No code changes.

### Phase 2 — Design ✅ (this document, Part B)
Validate against existing architecture: confirmed — fits `turnApp` lazy-singleton pattern, Compose-only, DataStore, Firebase stack, manual DI. **No new architecture introduced.**

### Phase 3 — Core implementation
1. Add dependencies: Google Mobile Ads SDK, Firebase Remote Config, UMP consent SDK. Update `app/build.gradle.kts` + version catalog if present.
2. `core/`: `AdType`, `AdPlacement` (B.5), `AdRequest`, `AdResult`, `AdLoadResult`, `AdConfiguration`, `AdFailureReason`, `AdEligibilityReason`, `AdProvider` interface (B.3/PRD §5).
3. `registry/AdProviderRegistry`, `orchestrator/AdOrchestrator`, `placement/AdPlacementResolver`, `eligibility/AdEligibilityChecker`, `frequency/AdFrequencyController`, `session/AdSessionManager`, `preload/AdPreloadManager`, `cache/AdCache`, `reward/RewardTransactionManager`.
4. `remoteconfig/AdRemoteConfig` + `DefaultAdConfig` (B.8).
5. `entitlement/EntitlementRepository` stub (B.9).
6. `AdsManager` facade; wire onto `TurnApplication.adsManager` (lazy).
7. Async init from `TurnApplication.onCreate` via `applicationScope` (B.12).

### Phase 4 — Providers
1. `providers/admob/AdMobProvider` implementing `AdProvider` (banner/interstitial/rewarded/native/app-open).
2. Register in `AdProviderRegistry` with config (enabled, priority).
3. Keep all AdMob-specific code inside this package; no imports leak to `presentation/`.

### Phase 5 — Consent
1. `consent/AdConsentManager` using UMP. Present flow when required, persist to DataStore, expose to `AdMobProvider` (personalized flags). Re-openable from Settings.
2. Settings entry: "Privacy choices" → re-launch UMP options.

### Phase 6 — Placements (highest-value first, PRD §40, §59 Phase 6)
Priority order: **Rewarded → Interstitial at natural breaks → non-intrusive banner**.
1. `EXTRA_LIFE` (Endless fail overlay — "Watch ad to continue run") + `DOUBLE_REWARD` (win overlay — "Double coins"). Wire into `GameScreen` `FailOverlay`/`WinOverlay` via `adsManager.showRewarded(...)`. Idempotent reward via `RewardTransactionManager`.
2. `LEVEL_COMPLETE` interstitial: fire after `WinOverlay` "Next Level" tap, before `onNextLevel()` navigation — non-blocking (skip if not ready). `DAILY_COMPLETE`, `ENDLESS_RUN_END` similarly.
3. Banners: `AdsBanner(placement)` Composable added to `HomeScreen`, `LevelSelectScreen`, `SettingsScreen`, `StatsScreen` footers. Hidden for premium.
4. App-open: **off by default** (B.10); architecture ready.

### Phase 7 — Analytics
1. Add ad-funnel events to `AnalyticsEvents` + route through `AdAnalytics` → existing `Analytics.log()` (B.17).
2. `AdRevenueTracker` on paid callbacks.
3. Keep request/fill/impression/click/revenue distinct.

### Phase 8 — Debugging
1. `debug/AdsDebugPanel` (debug-build only). Surface from Settings (debug variant) or a hidden long-press.

### Phase 9 — Testing (PRD §46, §47, §48)
- **Unit tests:** `AdEligibilityChecker`, `AdFrequencyController`, `AdPlacementResolver`, `AdProviderRegistry`, `RewardTransactionManager`, `AdConfigurationParser`/`AdRemoteConfig` (defaults fallback). Scenarios (PRD §47): premium→no ads; cooldown→no interstitial; session limit→no interstitial; reward callback twice→reward once; provider A fails→B attempted; all fail→flow continues; remote config unavailable→defaults; consent unavailable→restricted behavior.
- **UI tests (Robolectric/Compose):** game completion usable when ad fails; reward button works only when eligible; no duplicate ad after rotation; ad container disappears after navigation; premium users never see ad UI; no blank container after failed load.
- **Test matrix (PRD §46):** network (wifi/mobile/offline/slow/lost-loading/lost-displaying); lifecycle (cold/warm/bg-fg/rotation/Activity recreation/process death); ads (available/no-fill/load-error/show-error/close/click/rewarded-complete/cancelled/duplicate-callback); users (free/premium/consent granted/denied/pending); frequency (cooldown/session-limit/daily-limit/placement-disabled).
- **Test ads:** debug/staging use Google test ad unit IDs; release uses production IDs. Never mix.
- Run: `./gradlew test`, `./gradlew connectedCheck` (where available), `./gradlew detekt ktlintCheck`, `./gradlew assembleDebug`, `./gradlew assembleRelease`.

### Phase 10 — Final audit (PRD §60 checklist)
Verify every box: multi-provider support, provider abstraction, no scattered SDK calls, rewarded opt-in, idempotent rewards, interstitial frequency capped, cooldowns, premium protected, consent handled, graceful failure, offline behavior, lifecycle handled, no leaks, test IDs, analytics, revenue tracking, remote config, kill switch, debug diagnostics, documentation, unit tests pass, UI tests pass, release build succeeds.

---

## PART D — DELIVERABLE & RECOMMENDATIONS (PRD §60)

### D.1 UX-risk register (Turn-specific)
| Risk | Mitigation |
|---|---|
| Interstitial on every level win feels punishing in a calm puzzle game | Default cooldown 120s + max 4/session + first-session grace; remotely tunable down |
| Endless is a roguelike — EXTRA_LIFE must not trivialize the "one fall ends run" identity | Cap EXTRA_LIFE at 2/session, 6/day; cooldown 60s; premium auto-grant capped the same |
| Win overlay is a celebratory moment — ad must not steal it | Interstitial fires *after* overlay dismissal / before navigation, never on top of overlay |
| Banner on Home pushes the hero board up / clips | Adaptive banner; place below secondary actions; verify on small screens |
| Sound/haptics are central to Turn's feel | Mute ad SDK sounds when `settingsRepository.soundEnabled == false` (pass to ad config) |

### D.2 Monetization recommendations (post-launch, PRD §60)
- Start conservative (defaults in B.6), measure ARPDAU × retention × session quality, then tune via Remote Config A/B (PRD §39). Do not optimize for impressions alone.
- Prioritize rewarded (highest UX priority, PRD §40) — EXTRA_LIFE in Endless and DOUBLE_REWARD on wins are the strongest value-exchanges.
- Enable APP_FOREGROUND only after confirming no retention damage (PRD §14).
- Add a premium/ad-free SKU via Play Billing later — `EntitlementRepository` is already stubbed (B.9).
- Track fill rate per placement/provider; if AdMob fill is weak in a region, add a second provider via the registry (no app rewrite).

### D.3 Open product decisions to confirm before Phase 3
1. Confirm AdMob as the sole initial provider (vs. starting with a mediation network like ironSource/AppLovin).
2. Confirm rewarded DOUBLE_REWARD applies to Campaign + Daily (not Endless, which has no coin economy mid-run).
3. Confirm premium auto-grant policy for rewarded gameplay benefits (B.9) — relevant only once billing ships.
4. Confirm whether child-directed treatment defaults should be true (affects ad inventory + consent) — pending app audience determination.
5. Confirm app-open ads stay off in v1 (recommended).

### D.4 Documentation to ship with the code (PRD §57)
- `docs/ADS_ARCHITECTURE.md`: how to add a provider (implement `AdProvider` → register → config → test IDs → analytics mapping → test fallback), how to add a placement, where frequency config lives.
- Update `docs/BACKEND_TRACKER.md` with Firebase Remote Config + UMP tasks.
