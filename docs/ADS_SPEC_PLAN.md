# Turn — Multi-Provider Ads Monetization System: Exhaustive Spec Plan

Source PRD: `Ads PRD` (Google Doc `1Pv9iykAH9k-SHaTX0S6hD79C29m6ekDmt9A6zhug6z0`).
This document is the **Phase 1 (Audit) + Phase 2 (Design)** deliverable mandated by §59 of the PRD. It maps the PRD onto the **actual** `Turn` codebase — no code is modified until the audit + design are approved.

> **Current status (1.0.7, November 2026):** PART A is a historical audit snapshot and PART B is the design that was subsequently implemented. The rows below that say `targetSdk 35`, `versionCode 2 / 1.0.1`, "only Remote Config is missing", "no ad SDK / no Billing", "no version catalog", or "entitlement stub" describe the **pre-implementation** tree, not the shipped app. As of 1.0.7: compile/target SDK 36, versionCode 8 / versionName 1.0.7, Firebase Remote Config + AdMob/UMP + Play Billing 8 wired, all 93 parameters in `remoteconfig.json` covered by `RemoteConfigTemplateTest`, and the ads entitlement flag is fed from `EntitlementManager` (not a stub). Server-side purchase verification is still an external action — see `docs/EXTERNAL_ACTION_RUNBOOK.md`.

> **Doc review 2026-11-29:** Part B/C code is implemented in the current tree
> (`data/ads/*`, `AdsManager`, AdMob/UMP, 93-key Remote Config template, Play
> Billing 8 entitlement mirror). Part C is retained as implementation history;
> the open work is external (Play Console, Cloud Functions/server verification,
> consent/audience policy, device/network verification). See
> `docs/2026-11-29-todo.md`.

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
| targetSdk / compileSdk | 35 (audit-time; now 36) |
| Build variants | `debug`, `release` (release: minify + shrink resources, signed via `keystore.properties`) |
| Versioning | `versionCode` 2, `versionName` 1.0.1 (audit-time; now 8 / 1.0.7) |
| Quality gates | ktlint + detekt (config in `config/detekt/detekt.yml`) |
| Tests | JUnit4 + Robolectric + Compose UI test (`createComposeRule`); unit tests include Android resources |

### A.2 Key dependencies (relevant to ads work)
- Compose BOM `2025.08.01`, Material3, activity-compose, lifecycle-runtime-compose/viewmodel-compose `2.9.2`, navigation-compose `2.9.2`.
- DataStore Preferences `1.1.1` (all local persistence).
- Firebase BOM `33.7.0`: **Auth + Firestore + Analytics + Crashlytics** (all wired as of commit `3645d82`). **Only Firebase Remote Config was missing at audit time** — it is now wired and the 93-key template is asserted by `RemoteConfigTemplateTest` (B.8).
- WorkManager `2.10.0` (daily reminder notifications).
- kotlinx-serialization-json `1.7.3`, kotlinx-coroutines-play-services `1.9.0`.
- **No ad SDK, no Google Play Billing, no mediation SDK present at audit time** — AdMob/UMP and Play Billing 8 are shipped in 1.0.7; mediation still absent.
- **No version catalog** (`libs.versions.toml`) — all dependencies are declared directly in `app/build.gradle.kts` (still true in 1.0.7). New ad dependencies follow the same pattern.

### A.3 Application entry & lifecycle
- `TurnApplication` (`app/TurnApplication.kt`): owns `applicationScope` (SupervisorJob + IO), lazy singletons: `settingsRepository`, `authRepository`, `analytics`, `cloudSyncRepository`, `leaderboardRepository`, `communityRepository` (dead code — see A.4), `SoundManager`, `HapticsManager`. `onCreate` does: device motion calibration → notification channel → anonymous sign-in (best-effort) → registers `ProcessLifecycleOwner` observer for cloud sync on background. Exposes `Context.turnApp`. **`AdsManager` will be added here as `val adsManager: AdsManager by lazy { ... }` — same pattern.**
- `MainActivity` (`MainActivity.kt`): `ComponentActivity`, `installSplashScreen()`, `enableEdgeToEdge()`, `singleTask`, `configChanges` handles orientation itself. `setContent` → `TurnTheme` → `CompositionLocalProvider` (reduced motion, high contrast, background theme) → `rememberNavController()` → `TurnNavGraph`. Has a `LifecycleEventObserver` for sound pause/resume; deep-links the daily notification.

### A.4 Navigation & screens (`app/Navigation.kt`, `Routes`)
Single-activity, Nav-Compose graph. Routes (as of 1.0.1 compliance commit):
`HOME`, `LEVELS`, `GAME/{levelId}`, `SETTINGS`, `STATS`, `ACHIEVEMENTS`, `DAILY`, `ENDLESS`, `CUSTOM`, `EDITOR`, `CHARACTERS`.

> **Note:** `COMMUNITY` route was **removed** in the 1.0.1 compliance commit (no UGC moderation yet) and is still **hidden as of 1.0.7**. `CommunityScreen.kt` exists on disk but is **not wired into navigation** — do not place ads on it. When community ships, ad placements for it should be designed with UGC moderation considerations; the launch decision is TODO-43.

Screens (all Compose, all `presentation/<feature>/`):
- `HomeScreen` — hero board, PLAY CTA, mode cards (Levels/Daily/Endless), secondary actions (Characters/Create/Stats/Settings). Vertical scroll column.
- `LevelSelectScreen` — campaign level grid (100 levels across worlds).
- `GameScreen` — the core play surface; renders `PuzzleBoard`, win/fail overlays, experiment bar. **This is where natural ad transition points live.**
- `DailyScreen`, `EndlessScreen`, `CustomLevelsScreen`, `EditorScreen`, `CharactersScreen`, `SettingsScreen`, `StatsScreen`, `AchievementsScreen`.

### A.5 Game flow & natural ad transition points (critical for placements)
`GameViewModel` emits `GameUiState` with `status: GameStatus { PLAYING, WON, FAILED }`. `GameScreen` reacts:
- **WON** → `WinOverlay` (`OverlayAnimated(visible = state.isWon && !experimental && !awaitingSettle)`): shows stars, coins, perfect-run, "Next Level / Next Puzzle / Done", Replay, Experiment, Watch Replay, Share. `onNextLevel` either pops (Daily/Custom), regenerates (Endless), or navigates to next campaign level.
- **FAILED** → `FailOverlay` (`OverlayAnimated(visible = state.isFailed && !awaitingSettle)`): shows "Try Again" plus, in Endless, a rewarded **EXTRA_LIFE** action when `AdsManager.canShow(EXTRA_LIFE)` is true (implemented in 1.0.7; `GameScreen` wires `showRewarded` → `GameAction.Resume`). Other modes still call `GameAction.Restart`. The audit-time note “no extra-life button exists yet” is historical.
- A settle delay (`SETTLE_DURATION_MS`) elapses between the rotation resolving and the overlay appearing — **the overlay appearance is the cleanest "natural transition" hook for an interstitial.**
- Modes: `CAMPAIGN`, `DAILY`, `ENDLESS`, `CUSTOM`, plus sandbox/LAB. Endless is a roguelike run (one fall ends the run) — strong rewarded-ad candidate (continue/extra-life).

### A.6 Data layer (`data/`)
Feature-scoped repositories, each backed by DataStore or Firebase:
`auth`, `progress` (`ProgressRepository`, `SettingsRepository`, `StatsRepository`, `PendingGameStore`), `level`, `daily`, `endless`, `custom`, `community`, `achievement`, `secret`, `sync`, `notifications`, `analytics`.

- **`Analytics`** (`data/analytics/Analytics.kt`): tri-modal sink — `log(event, params)` → (1) Logcat, (2) bounded DataStore ring buffer (cap 100), (3) **mirrored to Firebase Analytics** (already wired as of commit `3645d82`). Also exposes `recordException(throwable, key)` → Firebase Crashlytics, and `setCrashlyticsUserId(userId)`. `AnalyticsEvents` constants (20+): `LEVEL_START`, `LEVEL_WIN`, `LEVEL_FAIL`, `LEVEL_RESTART`, `HINT_USED`, `DAILY_COMPLETE`, `CLOUD_SYNC_RESTORE`, `CLOUD_SYNC_PUSH`, `GOOGLE_SIGN_IN`, `SIGN_OUT`, `ACHIEVEMENT_UNLOCKED`, `COMMUNITY_UPLOAD`, `COMMUNITY_LIKE`, `COMMUNITY_RATE`, `LEADERBOARD_SCORE`, `CUSTOM_LEVEL_CREATED`, `CUSTOM_LEVEL_DELETED`, `CUSTOM_LEVEL_IMPORTED`, `SETTINGS_CHANGE`, `CHARACTER_SELECTED`, `RESET_PROGRESS`, `ACCOUNT_DELETION_REQUESTED`, `NOTIFICATION_SHOWN`. **Ad-funnel events will be added to this same `AnalyticsEvents` object and routed through the same `Analytics.log()` — no new analytics infrastructure needed.**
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
4. **No entitlement system (at audit time)** — since then `EntitlementManager` + Play Billing 8 are implemented; the ads-side `EntitlementRepository` is a live in-memory mirror, not a stub. Server-side verification remains external.
5. **Compose-only** — banner/native containers must be `AndroidView` + `DisposableEffect` lifecycle-safe (PRD §31). No XML layouts.
6. **Single Activity, configChanges** — simplifies rotation handling; ad orchestration keyed off `ProcessLifecycleOwner` + `Lifecycle.Event.ON_RESUME`/`ON_STOP`.
7. **Analytics is already wired to Firebase** — ad events route through the same `Analytics.log()` (and a new dedicated `AdAnalytics` that delegates to it), which already mirrors to Firebase Analytics + Crashlytics. No analytics infrastructure to add.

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
  entitlement/EntitlementRepository.kt   (in-memory mirror of EntitlementManager; free until copied)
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

#### B.4.1 Provider selection criteria (PRD §55)
| Criterion | AdMob | Unity Ads | Meta AN | AppLovin |
|---|---|---|---|---|
| Official Android SDK | ✅ | ✅ | ✅ | ✅ |
| Google Play compatible | ✅ | ✅ | ✅ | ✅ |
| Mediation/bidding | ✅ (AdMob mediation) | via mediation | via mediation | via mediation |
| Privacy/consent (UMP) | ✅ native | partial | partial | partial |
| Banner/interstitial/rewarded/native/app-open | ✅ all | interstitial/rewarded | banner/interstitial/rewarded/native | all |
| Geographic coverage | global | global | global | global |
| SDK size impact | ~700 KB | ~2 MB | ~1.5 MB | ~1.5 MB |
| Startup impact | low | medium | medium | medium |
| Stability | high | high | high | high |
| Documentation quality | excellent | good | good | good |
| Revenue potential | high | high (games) | medium | medium-high |
| Reporting quality | excellent (AdMob console) | good | good | good |

**Decision: AdMob as initial provider** — best Play/UMP integration, all formats, smallest SDK, established. Other providers added later via `AdProviderRegistry` when fill-rate analysis justifies.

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

### B.5.1 Turn-specific ad exclusion list (PRD §42 mapped to actual screens)
| Screen / context | Why no ads |
|---|---|
| `GameScreen` during active play (PLAYING) | PRD §42: never during gameplay |
| `EditorScreen` | creative tool; ads would interrupt level design |
| `CharactersScreen` | collection browser; low-value ad surface |
| Sign-in prompt dialog | PRD §42: never during authentication |
| Notification disclosure dialog | PRD §42: never during permission requests |
| Account deletion dialog | PRD §42: never during account/destructive actions |
| `WinOverlay` / `FailOverlay` while modal | interstitial fires *after* dismissal, before navigation |
| Onboarding / first launch | PRD §22: first-session grace |
| `CustomLevelsScreen` | user's own content; low-value; avoid UGC-adjacent surfaces |
| `AchievementsScreen` | celebratory; low-value |
| Splash screen | PRD §42: never during app loading |

### B.5.2 Recommended user journey mapped to Turn (PRD §41)
```
APP OPEN
   │
   ├── No immediate ad (first-session grace, B.7)
   │
   ▼
HOME (HomeScreen)
   │
   └── HOME_BOTTOM banner (non-intrusive)
   │
   ▼
LEVEL SELECT (LevelSelectScreen)
   │
   └── LEVEL_SELECT_BOTTOM banner
   │
   ▼
GAMEPLAY (GameScreen)
   │
   └── NO ADS (PRD §42)
   │
   ▼
LEVEL COMPLETE (WinOverlay)
   │
   ├── DOUBLE_REWARD rewarded: "Double your coins" (opt-in)
   │
   └── LEVEL_COMPLETE interstitial: fires AFTER overlay dismissal,
       BEFORE onNextLevel() navigation (subject to frequency rules)
   │
   ▼
NEXT LEVEL

Game Over (Endless):
ENDLESS RUN END (FailOverlay)
   │
   ├── EXTRA_LIFE rewarded: "Watch ad to continue run" (opt-in, new button)
   │
   └── ENDLESS_RUN_END interstitial: fires AFTER overlay dismissal,
       BEFORE run reset (subject to frequency rules)
   │
   ▼
RETRY / EXIT

Daily:
DAILY COMPLETE (WinOverlay)
   │
   ├── DOUBLE_REWARD rewarded: "Double your coins" (opt-in)
   │
   └── DAILY_COMPLETE interstitial: fires AFTER overlay dismissal,
       BEFORE onBackClick() to home (subject to frequency rules)
```

### B.5.3 Concrete Kotlin API for the application layer (PRD §53)
Screens interact with ads through this minimal API — no SDK types leak:
```kotlin
// Interstitial — fire-and-forget, never blocks navigation
adsManager.showInterstitial(
    placement = AdPlacement.LEVEL_COMPLETE,
    onShown = { /* optional analytics hook */ },
    onDismissed = { /* proceed with navigation */ },
    onFailed = { /* proceed with navigation — never block */ },
)

// Rewarded — user-initiated, reward only on validated callback
adsManager.showRewarded(
    placement = AdPlacement.EXTRA_LIFE,
    onReward = { gameViewModel.grantExtraLife() },
    onDismissed = { /* user closed without completing */ },
    onFailed = { /* no ad available — hide the button or show fallback */ },
)

// Banner — Composable, lifecycle-safe
AdsBanner(placement = AdPlacement.HOME_BOTTOM)

// Native — Composable, lifecycle-safe
AdNativeCard(placement = AdPlacement.LEVEL_SELECT_NATIVE)

// Eligibility check (for showing/hiding rewarded buttons)
val canShowRewarded by adsManager.canShow(AdPlacement.EXTRA_LIFE).collectAsState(initial = false)
```
All calls are **non-blocking**. `onFailed` / `onDismissed` always allow the user flow to continue. Rewarded `onReward` fires **only** after the provider's validated reward callback (B.16).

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
`AdAnalytics` delegates to existing `Analytics.log()` (which already mirrors to Firebase Analytics + Crashlytics). New canonical events (added to `AnalyticsEvents`):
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

### B.24 AdMob SDK integration requirements (PRD §56, build-specific)

#### B.24.1 Gradle dependencies (in `app/build.gradle.kts` — no version catalog exists; these are now present)
```kotlin
// Google Mobile Ads SDK
implementation("com.google.android.gms:play-services-ads:23.3.0")

// Firebase Remote Config (for B.8 — not yet in the project)
implementation("com.google.firebase:firebase-config")

// User Messaging Platform (UMP) consent SDK (B.11)
implementation("com.google.android.ump:user-messaging-platform:3.0.0")
```
Pin to versions published ≥7 days before integration. The Firebase BOM (`33.7.0`) already manages Firebase Analytics/Crashlytics/Auth/Firestore versions.

#### B.24.2 AndroidManifest — AdMob App ID (required)
Add inside `<application>`:
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY" />
```
Use a **separate App ID per build variant** (debug/staging use Google's test App ID `ca-app-pub-3940256099942544~3347511713`; release uses the real AdMob App ID). Inject via `manifestPlaceholders` in `build.gradle.kts` per `buildType`:
```kotlin
buildTypes {
    debug {
        manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
    }
    release {
        manifestPlaceholders["admobAppId"] = "ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY"
    }
}
```
Manifest placeholder: `android:value="${admobAppId}"`.

#### B.24.3 ProGuard / R8 rules (release uses `isMinifyEnabled = true`)
The release build shrinks and minifies. AdMob SDK ships its own consumer ProGuard rules, but **add explicit keep rules** for safety:
```proguard
# Google Mobile Ads SDK
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.common.GooglePlayServicesUtil { *; }
-dontwarn com.google.android.gms.ads.**

# UMP consent SDK
-keep class com.google.android.ump.** { *; }
```
Add to `app/proguard-rules.pro`. Verify the release build still serves ads (test with a release build on a device, not just debug).

#### B.24.4 Google test ad unit IDs (debug/staging only — PRD §45)
| Format | Test ad unit ID |
|---|---|
| Banner | `ca-app-pub-3940256099942544/6300978111` |
| Interstitial | `ca-app-pub-3940256099942544/1033173712` |
| Rewarded | `ca-app-pub-3940256099942544/5224354917` |
| Rewarded interstitial | `ca-app-pub-3940256099942544/5354046379` |
| Native advanced | `ca-app-pub-3940256099942544/2247696110` |
| App open | `ca-app-pub-3940256099942544/9257395921` |

**Never use production ad unit IDs in debug builds.** Centralize in `AdUnitProviderConfig` per build variant. Add your device as a test device in AdMob to avoid invalid-traffic flags during development.

### B.25 Play Console & privacy policy compliance (critical — not in PRD but required)

Adding ads introduces new data collection that **must** be reflected in the Play Console Data Safety form and the privacy policy before shipping:

#### B.25.1 Data Safety form updates
AdMob collects/transmits:
| Data type | Collected | Shared | Purpose | Encrypted in transit | Required |
|---|---|---|---|---|---|
| **Device identifiers** (advertising ID, device ID) | Yes | Yes (Google AdMob) | Advertising / analytics | Yes | Optional (no ads if consent denied) |
| **Approximate location** (country-level, via IP) | Yes | Yes (AdMob) | Ad targeting | Yes | Optional |
| **App activity** (ad impressions, clicks) | Yes | Yes (AdMob) | Analytics | Yes | Optional |

Update the Data Safety form:
- "App activity" — collected, shared, encrypted in transit, optional
- "Device or other identifiers" — collected, shared, encrypted in transit, optional
- Confirm: advertising data is shared with Google AdMob
- Answer "Yes" to "Does your app use advertising ID?"

#### B.25.2 Privacy policy updates (`privacy-policy.html`)
Before shipping ads, update the privacy policy to add:
1. **New section: "Advertising"** — disclose AdMob as the ad provider, link to [Google's advertising privacy policy](https://policies.google.com/technologies/ads), explain that ads may use the advertising ID and coarse location for ad targeting (subject to consent).
2. **Update §1.3 (Analytics)** — note that ad events (impressions, clicks, revenue) are logged via Firebase Analytics.
3. **Update §3 (Permissions)** — note `ACCESS_NETWORK_STATE` (if added by AdMob SDK) is used to determine ad availability.
4. **Update consent section** — reference the UMP consent flow and the in-app "Privacy choices" option in Settings.
5. **Update §4 (Data sharing)** — add Google AdMob as a processor for advertising.

The in-app privacy policy URL (`https://priyanshup20.github.io/privacy-policies/policies/turn.html`) must be updated and live **before** the ads-enabled build ships.

#### B.25.3 Content rating (IARC)
Re-run the IARC questionnaire — the app now has advertising. This may affect the rating (still likely "Everyone" but the "does your app contain ads?" question changes).

#### B.25.4 Target audience
If the app is determined to target children, AdMob must use the child-directed treatment flag (`tagForChildDirectedTreatment(true)`) and TFCD-compliant ad units. This is a **blocking product decision** (D.3 #4) — resolve before Phase 3.

---

## PART C — IMPLEMENTATION PLAN (single release, task-based)

> **Implementation history (2026-11-29):** the tasks below are implemented in
> the current tree. They are retained as design history, not as open TODOs.
> Open work is external (Play Console, Remote Config publish, Cloud Functions/
> server verification, consent/audience decisions, device/network checks).

> **Ship strategy:** All ads functionality ships in **one release** (e.g. v1.1.0).
> No phased rollout of ad features — the full system (core + provider + consent +
> all placements + analytics + debug + tests + compliance) goes out together.
> Tasks are ordered by dependency, not by ship priority — earlier tasks unblock
> later ones. Tasks can be parallelized where dependencies allow (noted below).

### Completed
- [x] **Audit** (Part A) — codebase inspected, architecture mapped
- [x] **Design** (Part B) — full architecture designed, validated against existing code
- [x] **Remote Config** — 47 parameters published to Firebase `turn-b4f1c` (version 1)

### Tasks

#### Task 1 — Build setup (deps + manifest + ProGuard)
**Files:** `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/proguard-rules.pro`
- Add 3 Gradle deps: `play-services-ads:23.3.0`, `firebase-config`, `user-messaging-platform:3.0.0`
- Add AdMob App ID `meta-data` to manifest via `manifestPlaceholders` (debug=test ID `ca-app-pub-3940256099942544~3347511713`, release=real ID)
- Add ProGuard/R8 keep rules for AdMob + UMP SDKs
- Verify: `./gradlew assembleDebug` and `./gradlew assembleRelease` both succeed
- **Unblocks:** all tasks (everything depends on the SDK being available)

#### Task 2 — Core types (no SDK dependency, pure Kotlin)
**Files:** `data/ads/core/*.kt`
- `AdType` enum: BANNER, INTERSTITIAL, REWARDED, NATIVE, APP_OPEN, REWARDED_INTERSTITIAL
- `AdPlacement` enum: HOME_BOTTOM, LEVEL_SELECT_BOTTOM, SETTINGS_BOTTOM, STATS_BOTTOM, LEVEL_COMPLETE, DAILY_COMPLETE, ENDLESS_RUN_END, EXTRA_LIFE, DOUBLE_REWARD, HINT_REFRESH, APP_FOREGROUND
- `AdRequest` data class: placement, adType, config, rewardId (for rewarded)
- `AdResult` sealed: Shown, NotAvailable, NotEligible, Failed(reason)
- `AdLoadResult` sealed: Loaded, NoFill, Error(reason)
- `AdConfiguration` data class: cooldown, maxSession, maxDay, requiresUserAction, eligibleFree, eligiblePremium
- `AdFailureReason` enum: NO_FILL, NETWORK_ERROR, INTERNAL_ERROR, AD_NOT_LOADED, INVALID_STATE, PROVIDER_ERROR
- `AdEligibilityReason` enum: ALLOWED, DISABLED, PREMIUM, NO_CONSENT, PLACEMENT_DISABLED, COOLDOWN, SESSION_LIMIT, DAILY_LIMIT, NO_AD, INVALID_STATE, FIRST_SESSION_GRACE
- `AdProvider` interface: providerId, initialize(), loadBanner/Interstitial/Rewarded/Native(), isInitialized(), isAvailable(), destroy()
- **Unblocks:** Tasks 3–14 (all depend on core types)
- **Parallelizable with:** Task 1 (no SDK needed for these types)

#### Task 3 — Remote config + defaults
**Files:** `data/ads/remoteconfig/AdRemoteConfig.kt`, `data/ads/remoteconfig/DefaultAdConfig.kt`
- `DefaultAdConfig`: in-code safe defaults matching the 47 Remote Config keys published
- `AdRemoteConfig`: fetch from Firebase Remote Config (with timeout + cached fallback), merge over defaults, expose as `Flow<AdConfig>`
- If fetch fails → local defaults. App never unusable.
- **Unblocks:** Tasks 4, 5, 6, 9 (eligibility/frequency/placement/orchestrator read config)
- **Parallelizable with:** Tasks 2, 4, 5 (only depends on Task 1 for the firebase-config dep)

#### Task 4 — Consent (UMP)
**Files:** `data/ads/consent/AdConsentManager.kt`
- Use Google UMP SDK — no custom consent UI
- Determine if consent required, present UMP flow, persist to DataStore
- Expose consent state to providers (personalized-ad flags)
- Support re-opening privacy choices from Settings
- **Unblocks:** Task 9 (orchestrator checks consent before showing), Task 16 (Settings entry)
- **Parallelizable with:** Tasks 2, 3, 5, 6, 7 (only depends on Task 1 for UMP dep)

#### Task 5 — Session + frequency + eligibility
**Files:** `data/ads/session/AdSessionManager.kt`, `data/ads/frequency/AdFrequencyController.kt`, `data/ads/eligibility/AdEligibilityChecker.kt`
- `AdSessionManager`: track sessionId, sessionStart, adsShown, interstitialsShown, rewardedShown, timestamps. Persist to DataStore. Reset on new session via ProcessLifecycleOwner.
- `AdFrequencyController`: canShow(placement, adType) → AdEligibilityReason. Implements: global kill switch, premium, consent, placement disabled, first-session grace, cooldown, session limit, daily limit, consecutive-ad protection.
- `AdEligibilityChecker`: full PRD §18 decision tree — chains all checks in order, returns first blocking reason or ALLOWED.
- **Unblocks:** Task 9 (orchestrator), Task 12 (AdsManager)
- **Parallelizable with:** Tasks 3, 4, 6, 7 (depends on Task 2 for types, Task 3 for config)

#### Task 6 — Placement resolver + preload + cache
**Files:** `data/ads/placement/AdPlacementResolver.kt`, `data/ads/preload/AdPreloadManager.kt`, `data/ads/cache/AdCache.kt`
- `AdPlacementResolver`: placement → AdConfiguration (remote config merged with defaults, per-placement overrides)
- `AdCache`: in-memory store of loaded ads. Tracks loadedAt, expiresAt, provider, placement, adType. Expired → destroy + reload.
- `AdPreloadManager`: preload interstitial after init + after each transition. Preload rewarded on entering Endless / win overlay. Banner/native loaded by Composable. Retry: exponential backoff, max 3.
- **Unblocks:** Task 9 (orchestrator loads via preload), Task 12 (AdsManager)
- **Parallelizable with:** Tasks 4, 5, 7 (depends on Tasks 2, 3)

#### Task 7 — Reward transaction manager + entitlement stub
**Files:** `data/ads/reward/RewardTransactionManager.kt`, `data/ads/entitlement/EntitlementRepository.kt`
- `RewardTransactionManager`: idempotent rewards. Each reward has rewardId (placement + sessionId + nonce). Grant exactly once. Prevents duplicate callbacks, lifecycle duplication, replay. Reward only on validated completed-reward callback.
- `EntitlementRepository`: `val isPremium: Flow<Boolean>` — starts `false`; production now copies the authoritative entitlement state into it from `TurnApplication`. The original design stub was replaced.
- **Unblocks:** Task 12 (AdsManager), Task 15 (rewarded placements)
- **Parallelizable with:** Tasks 3, 4, 5, 6 (depends on Task 2)

#### Task 8 — Analytics + revenue + diagnostics
**Files:** `data/ads/analytics/AdAnalytics.kt`, `data/ads/revenue/AdRevenueTracker.kt`, `data/ads/diagnostics/AdDiagnostics.kt`
- Add ad-funnel events to `AnalyticsEvents`: ad_request, ad_load_started, ad_loaded, ad_load_failed, ad_impression, ad_clicked, ad_closed, ad_reward_earned, ad_show_failed, ad_skipped, ad_blocked, ad_frequency_blocked, ad_consent_blocked, ad_provider_fallback, ad_revenue
- `AdAnalytics`: delegates to existing `Analytics.log()` (already mirrors to Firebase Analytics)
- `AdRevenueTracker`: on paid-event callback → ad_revenue event with currency, provider, ad_format, placement, value. Keep request/fill/impression/click/revenue separate.
- `AdDiagnostics`: exposes "why didn't an ad show" reasons for debug panel + revenue debugging.
- **Unblocks:** Task 9 (orchestrator logs), Task 12 (AdsManager), Task 17 (debug panel)
- **Parallelizable with:** Tasks 3–7 (depends on Task 2 + existing Analytics)

#### Task 9 — Provider registry + orchestrator
**Files:** `data/ads/registry/AdProviderRegistry.kt`, `data/ads/orchestrator/AdOrchestrator.kt`
- `AdProviderRegistry`: register/initialize providers, expose available providers by priority, handle health, enable/disable via remote config, report errors.
- `AdOrchestrator`: for a given ad request, try providers in priority order. Provider A → fail → Provider B → fail → No Ad. On no ad: continue user flow immediately. Never blank fullscreen, never frozen, never infinite spinner.
- **Unblocks:** Task 12 (AdsManager delegates to orchestrator)
- **Depends on:** Tasks 2, 3, 5, 6, 8 (types, config, eligibility, preload, analytics)

#### Task 10 — AdMob provider
**Files:** `data/ads/providers/admob/AdMobProvider.kt`, `data/ads/providers/admob/AdMobAdUnitConfig.kt`
- Implement `AdProvider` interface for AdMob: banner, interstitial, rewarded, native, app-open
- All AdMob SDK calls isolated here — no imports leak to `presentation/`
- Ad unit IDs from `AdMobAdUnitConfig` (test IDs for debug, real IDs for release)
- Set personalized-ad flags from consent state
- Set TFCD/TFUA flags from remote config
- Mute ad SDK sounds when `settingsRepository.soundEnabled == false`
- Register in `AdProviderRegistry` with priority from remote config
- **Unblocks:** Task 12 (AdsManager needs at least one provider), Tasks 14–16 (placements need a working provider)
- **Depends on:** Tasks 1, 2, 4, 9 (build setup, types, consent, registry)

#### Task 11 — UI containers
**Files:** `data/ads/ui/AdsBanner.kt`, `data/ads/ui/AdNativeCard.kt`
- `AdsBanner(placement)`: Composable wrapping `AdView` via `AndroidView`, `DisposableEffect` for cleanup, lifecycle-aware pause/resume, adaptive banner size, no clipping.
- `AdNativeCard(placement)`: Compose surface rendering native ad assets with mandatory ad attribution. Never mimics a game level/button/notification.
- Both idempotent across recomposition (rotation safe). Guard against duplicate ads.
- **Unblocks:** Task 16 (banner placements use these)
- **Depends on:** Tasks 2, 10 (types + AdMob provider for the actual ad rendering)

#### Task 12 — AdsManager facade + TurnApplication wiring
**Files:** `data/ads/core/AdsManager.kt`, `app/TurnApplication.kt`
- `AdsManager`: the single facade screens talk to. Delegates to all subsystems.
  - `showInterstitial(placement, onShown, onDismissed, onFailed)` — fire-and-forget, never blocks
  - `showRewarded(placement, onReward, onDismissed, onFailed)` — user-initiated, reward only on validated callback
  - `canShow(placement): Flow<Boolean>` — eligibility check for showing/hiding rewarded buttons
  - `initialize()` — async, called from TurnApplication.onCreate
- Wire onto `TurnApplication` as `val adsManager: AdsManager by lazy { ... }`
- Async init from `onCreate` via `applicationScope` — never blocks startup
- **Unblocks:** Tasks 13–16 (all placement wiring uses AdsManager)
- **Depends on:** Tasks 2–10 (all subsystems must exist)

#### Task 13 — App-open ad lifecycle (architecture ready, disabled by default)
**Files:** `data/ads/core/AppOpenAdHandler.kt`, `app/TurnApplication.kt`
- `APP_FOREGROUND` placement driven by `ProcessLifecycleOwner` ON_START
- Eligibility gates: not first launch, not after onboarding, not after external flow, not premium, cooldown + session limits
- **Disabled by default** (`placement_app_foreground_enabled=false` in Remote Config)
- Architecture ready — enable later via Remote Config flip, no app release
- **Unblocks:** nothing (optional, off by default)
- **Depends on:** Task 12
- **Parallelizable with:** Tasks 14–16

#### Task 14 — Rewarded placements (EXTRA_LIFE + DOUBLE_REWARD)
**Files:** `presentation/game/GameScreen.kt` (WinOverlay + FailOverlay)
- `EXTRA_LIFE`: add "Watch ad to continue run" button to `FailOverlay` for Endless mode only. On reward → continue run (don't reset difficulty). On dismiss/fail → existing retry behavior.
- `DOUBLE_REWARD`: add "Double your coins" button to `WinOverlay` for Campaign + Daily. On reward → double collectedCoins. On dismiss/fail → existing win flow.
- Both use `adsManager.showRewarded(...)` with idempotent `RewardTransactionManager`
- Show/hide buttons based on `adsManager.canShow(placement)` + ad loaded state
- Premium users: auto-grant (button shows "Claim" instead of "Watch ad", grants without ad)
- **Depends on:** Tasks 10, 12 (provider + AdsManager)
- **Parallelizable with:** Task 15 (different screen areas)

#### Task 15 — Interstitial placements (LEVEL_COMPLETE + DAILY_COMPLETE + ENDLESS_RUN_END)
**Files:** `presentation/game/GameScreen.kt` (WinOverlay onNextLevel + FailOverlay onRetry)
- `LEVEL_COMPLETE`: fire after WinOverlay "Next Level" tap, before `onNextLevel()` navigation. Non-blocking — skip if not ready in <1.5s. Navigation proceeds regardless.
- `DAILY_COMPLETE`: fire after WinOverlay "Done" tap, before `onBackClick()`. Same non-blocking pattern.
- `ENDLESS_RUN_END`: fire after FailOverlay "Try Again" tap (when run is resetting), before reset. Same pattern.
- All subject to frequency rules (cooldown, session limit, daily limit, first-session grace, consecutive-ad protection)
- Premium users: skipped entirely
- **Depends on:** Tasks 10, 12 (provider + AdsManager)
- **Parallelizable with:** Task 14 (different callbacks)

#### Task 16 — Banner placements + Settings entry
**Files:** `presentation/home/HomeScreen.kt`, `presentation/levels/LevelSelectScreen.kt`, `presentation/settings/SettingsScreen.kt`, `presentation/stats/StatsScreen.kt`
- Add `AdsBanner(placement)` to footer of: HomeScreen, LevelSelectScreen, SettingsScreen, StatsScreen
- Banners hidden for premium users
- Add "Privacy choices" entry to SettingsScreen → re-launches UMP consent options (Task 4)
- Verify banners don't clip content on small screens; adaptive banner size
- **Depends on:** Tasks 4, 11, 12 (consent for Settings entry, UI containers, AdsManager)
- **Parallelizable with:** Tasks 14, 15 (different screens)

#### Task 17 — Debug panel
**Files:** `data/ads/debug/AdsDebugPanel.kt`, `presentation/settings/SettingsScreen.kt`
- Debug-build only (`BuildConfig.DEBUG` gated)
- Shows: ads enabled, consent state, per-provider readiness, interstitial loaded/cooldown/session count, rewarded loaded, current placement, eligibility reason
- No production secrets/IDs exposed
- Surface from Settings (debug variant only) or hidden long-press
- **Depends on:** Tasks 8, 12 (diagnostics + AdsManager)
- **Parallelizable with:** Tasks 13–16

#### Task 18 — Strings (en + es + de)
**Files:** `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`, `app/src/main/res/values-de/strings.xml`
- Ad UI strings: "Watch ad to continue", "Double your coins", "Claim reward" (premium), "Privacy choices", "Ad", debug panel labels
- All 3 languages (en/es/de) — matches existing localization
- **Depends on:** Tasks 14–16 (know what strings are needed from placement UI)
- **Parallelizable with:** Task 17

#### Task 19 — Privacy policy + Play Console compliance
**Files:** `privacy-policy.html`, Play Console
- Update privacy policy: add Advertising section (AdMob, advertising ID, coarse location, consent), update analytics section (ad events), update permissions (ACCESS_NETWORK_STATE), update data sharing (Google AdMob), add UMP consent reference
- Update Play Console Data Safety form: app activity, device identifiers, advertising ID
- Re-run IARC content rating questionnaire (now has ads)
- Confirm child-directed treatment decision (D.3 #4) — update `tag_for_child_directed_treatment` in Remote Config if needed
- Privacy policy URL must be live before release
- **Depends on:** all placement tasks (need to know exactly what data ads collect)
- **Parallelizable with:** Tasks 17, 18, 20, 21

#### Task 20 — Unit tests
**Files:** `app/src/test/java/com/littlebridge/turn/data/ads/**/*.kt`
- `AdEligibilityCheckerTest`: premium→no ads; cooldown→no interstitial; session limit→no interstitial; first-session grace; consent denied→restricted; placement disabled
- `AdFrequencyControllerTest`: cooldown active; session limit; daily limit; consecutive-ad protection; rewarded cooldown
- `AdPlacementResolverTest`: remote config merged with defaults; per-placement overrides; fallback to defaults on fetch failure
- `AdProviderRegistryTest`: register/enable/disable; priority ordering; health reporting
- `RewardTransactionManagerTest`: reward callback twice→reward once; duplicate rewardId→rejected; lifecycle duplication→rejected
- `AdOrchestratorTest`: provider A fails→B attempted; all fail→user flow continues; no ad→NotAvailable result
- `AdRemoteConfigTest`: fetch fails→local defaults; partial fetch→merged; all keys present
- Run: `./gradlew test`
- **Depends on:** Tasks 2–12 (all core logic must exist)
- **Parallelizable with:** Tasks 17, 18, 19, 21

#### Task 21 — UI tests + build verification
**Files:** `app/src/test/java/com/littlebridge/turn/presentation/ads/**/*.kt`
- Game completion usable when ad fails (navigation proceeds)
- Reward button works only when eligible
- No duplicate ad after rotation
- Ad container disappears after navigation
- Premium users never see ad UI
- No blank container after failed load
- Run: `./gradlew test`, `./gradlew detekt ktlintCheck`, `./gradlew assembleDebug`, `./gradlew assembleRelease`
- Verify release build serves ads (ProGuard rules work)
- **Depends on:** Tasks 14–16 (placements wired), Task 20 (unit tests pass first)
- **Parallelizable with:** Tasks 18, 19

#### Task 22 — Final audit + documentation
**Files:** `docs/ADS_ARCHITECTURE.md`, `docs/BACKEND_TRACKER.md`, `docs/ADS_SPEC_PLAN.md`
- Write `ADS_ARCHITECTURE.md`: how to add a provider, how to add a placement, where frequency config lives
- Update `BACKEND_TRACKER.md` with Remote Config + UMP tasks
- Run through PRD §60 checklist (all 28 boxes)
- Verify all tests pass, release build succeeds, no SDK calls in presentation layer
- **Depends on:** all tasks complete

### Dependency graph
```
Task 1 (build setup) ─────────────────────────────────────┐
Task 2 (core types) ───────────────────────────┐          │
                                               │          │
Task 3 (remote config) ──────────┐             │          │
Task 4 (consent) ────────────────┤             │          │
Task 5 (session/freq/elig) ──────┤             │          │
Task 6 (placement/preload/cache) ┼─────────────┤          │
Task 7 (reward/entitlement) ─────┤             │          │
Task 8 (analytics/revenue/diag) ─┘             │          │
                                               │          │
Task 9 (registry/orchestrator) ◄───────────────┘          │
                                               │          │
Task 10 (AdMob provider) ◄────────────────────────────────┘
                                               │
Task 11 (UI containers) ◄──────────────────────┤
Task 12 (AdsManager + wiring) ◄────────────────┘
                                               │
                    ┌──────────────────────────┼──────────────┐
                    │                          │              │
Task 13 (app-open)  │  Task 14 (rewarded)      │              │
                    │  Task 15 (interstitials) │              │
                    │  Task 16 (banners+settings)             │
                    │  Task 17 (debug panel)   │              │
                    └──────────────────────────┴──────────────┘
                                               │
Task 18 (strings) ◄────────────────────────────┤
Task 19 (privacy policy + Play Console) ◄──────┤
Task 20 (unit tests) ◄─────────────────────────┤
Task 21 (UI tests + build) ◄───────────────────┤
Task 22 (final audit + docs) ◄─────────────────┘
```

### Parallelization opportunities
- **Tasks 2–8** can mostly run in parallel (all depend only on Task 1 + Task 2 for types)
- **Tasks 14, 15, 16** can run in parallel (different screens, all depend on Task 12)
- **Tasks 18, 19, 20, 21** can run in parallel (all depend on placement tasks being done)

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
- Premium/ad-free SKUs are live via Play Billing 8 (`BillingProducts`) and mirrored into the ads `EntitlementRepository` (B.9). Server-side verification is pending external Cloud Functions work.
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
- Update `privacy-policy.html` with advertising section (B.25.2).

### D.5 Implementation rules compliance checklist (PRD §58)
**MUST:**

> Doc review 2026-11-29: the code-level items below are implemented; the only
> missing deliverable is `docs/ADS_ARCHITECTURE.md` (TODO-74), so that line
> stays open.

- [x] Inspect before modifying (Part A audit complete)
- [x] Preserve existing architecture (`turnApp` lazy singletons, Compose-only, DataStore, manual DI)
- [x] Use Kotlin best practices (coroutines, Flow, sealed classes)
- [x] Respect Android lifecycle (ProcessLifecycleOwner, DisposableEffect)
- [x] Avoid memory leaks (no Activity/View/AdView leaks)
- [x] Avoid blocking the UI thread (all SDK calls async)
- [x] Isolate SDK dependencies (AdMob code stays in `providers/admob/`)
- [x] Centralize ad logic (single `AdsManager` facade)
- [x] Provide graceful fallback (never-block, B.14)
- [x] Provide test configurations (B.24.4 test ad unit IDs)
- [x] Add meaningful tests (Phase 9)
- [ ] Document architectural decisions (D.4)

**MUST NOT:**
- [x] Scatter ad SDK calls throughout the app
- [x] Hard-code frequency logic inside screens
- [x] Block navigation waiting for ads
- [x] Show ads during gameplay
- [x] Grant rewards before validated callbacks
- [x] Use production ad IDs in debug builds
- [x] Crash on provider failure
- [x] Assume network availability
- [x] Create fake mediation
- [x] Duplicate provider initialization
- [x] Create unnecessary abstractions
- [x] Rewrite unrelated parts of the application

### D.6 Rewarded interstitial & future formats (PRD §13)
`AdType.REWARDED_INTERSTITIAL` is included in the `AdType` enum (B.3) for architectural forward-compatibility. It is **not placed** in v1 — the PRD says "do not implement every format just because it exists." If a future placement uses it (e.g. an unskippable rewarded ad at a natural break), it flows through the same `AdsManager.showRewarded(...)` API with a different `AdPlacement`. No architecture change needed.

### D.7 Endless mode coin economy — open question (affects D.3 #2)
The audit found that `WinOverlay` displays `coinsCollected`/`totalCoins` for **all** modes including Endless (each Endless puzzle has collectible coins). The doc's claim that "Endless has no coin economy mid-run" (D.3 #2) needs verification:
- If Endless coins accumulate across the run → `DOUBLE_REWARD` may apply to Endless too.
- If Endless coins are per-puzzle-only (reset each puzzle) → `DOUBLE_REWARD` still makes sense per-puzzle.
- **Recommendation:** allow `DOUBLE_REWARD` on Endless wins (per-puzzle coin doubling), since the WinOverlay already shows coins. Confirm with product before Phase 6.
