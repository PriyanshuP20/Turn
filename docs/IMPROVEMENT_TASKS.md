# TURN — Premium Experience Improvement Tracker

> **Doc review 2026-11-29:** Phases 1–6 are code-complete as described. Open
> items are verification/external only and are collected in
> `docs/2026-11-29-todo.md`. The 60→100 / 8-world note in 6.3 and the `W` wind
> character note in 6.7 were stale and are corrected below.

Master task list from the full project audit (Aug 2026). Check items off as
they land. Each task lists the files involved, what "done" looks like, and a
rough effort estimate.

**Legend:** 🔴 Critical · 🟠 High · 🟡 Medium · ⚪ Low polish
Effort: `S` = <1 day · `M` = 1–3 days · `L` = 3–7 days · `XL` = 1–2+ weeks

---

## Phase 1 — Frame-Time Hygiene & Stability  🔴
*Goal: zero per-frame allocations in hot paths, no broken states, crash visibility.*

### Rendering / Draw-path performance
- [x] **1.1 — Cache shadow Paints in `PuzzleBoard.drawWorld`** ✅ FIXED 🔴 `S`
  - File: `app/src/main/java/com/littlebridge/turn/presentation/game/components/PuzzleBoard.kt:932-972`
  - Two `Paint` + `BlurMaskFilter` objects are allocated **every frame** during board animation.
  - Done when: paints are `remember`ed and only rebuilt when board size changes; verified with Perfetto (0 allocations in draw loop).

- [x] **1.2 — Cache glow Paint + RadialGradient in `TurnBackground`** ✅ FIXED 🔴 `S`
  - File: `app/src/main/java/com/littlebridge/turn/ui/theme/TurnBackground.kt:83-131`
  - New `Paint` + shader allocated every frame on **every screen**.
  - Done when: paint/shader cached per (size, color) pair.

- [x] **1.3 — Cache Paint in `HomeScreen` illustration glow** ✅ FIXED 🟠 `S`
  - CTA halo glow now remembers its `Paint` + `RadialGradient` shader, rebuilt only on canvas-size change (was: allocated every draw pass).

- [x] **1.4 — Cache drag-preview gradient brush in `GameScreen`** ✅ FIXED 🟡 `S`
  - File: `app/src/main/java/com/littlebridge/turn/presentation/game/GameScreen.kt:852-881`
  - `Brush.radialGradient` recreated per frame during drag.

- [x] **1.5 — Pause ambient animations when app is backgrounded** ✅ FIXED 🟠 `M`
  - `TurnBackground` now drives its glow drift with a lifecycle-aware frame loop (`rememberDrift`) that requested-suspends entirely while the app is not RESUMED — zero animation work/redraws when backgrounded (was: `rememberInfiniteTransition` ticking full-screen on every screen at 60/120Hz forever).
  - Done when: infinite transitions stop when lifecycle < RESUMED; measurable battery drop in Profiler.

- [x] **1.5b — Pause remaining small infinite animations** ✅ FIXED 🟠 `S`
  - New `ui/theme/AmbientMotion.kt`: `rememberAppResumed()` (lifecycle observer) + `rememberAmbientTransition(enabled, label)` — returns null while gated so the call site reads a static rest value during draw (`state?.value ?: rest`); zero frame requests when backgrounded, covered by another nav destination, or under reduced motion.
  - Applied to all remaining `rememberInfiniteTransition` sites: `HomeScreen` CTA glow (also now reduced-motion aware, static 0.30 alpha), `GameScreen` hand hint (neutral pose), `LevelSelectScreen` map section (replaces the manual conditional), `CharactersScreen.CharacterPortrait` (also gated on `animate`/reduced motion — static characters no longer invalidate every frame; rest `cycle=0.5` so a frozen Milo holds an open eye, caught on-device), `PuzzleBoard` target pulse + dust motes (rest phase chosen outside the Milo blink window so frozen frames never hold a closed eye).
  - `TurnBackground` now sources its `resumed` flag from the shared helper (was an inline observer).

- [x] **1.6 — `graphicsLayer`-based glow instead of Canvas redraw** ✅ FIXED ⚪ `M`
  - Glows are now `Image` composables with `graphicsLayer` translation; background Canvas draws gradient once, GPU handles drift.
  - Static bitmap + animated `graphicsLayer` transform so the drift costs no re-draw.

### Engine / ViewModel performance
- [x] **1.7 — Singleton `PhysicsEngine` in `GameViewModel`** ✅ FIXED 🔴 `S`
  - `physicsEngine` is now a ViewModel field shared by every `toUiState` call (was: a new `PhysicsEngine()` per state emission).
- [x] **1.8 — Skip `isStuck` on transient/terminal states** ✅ FIXED 🟠 `S`
  - `isStuck` is now computed only when `status == PLAYING`; skipped for WON/FAILED etc.

### Stability & lifecycle
- [x] **1.9 — Fix `PendingGame` process-death fragility** ✅ FIXED 🔴 `M`
  - New `PendingGameStore` (DataStore `turn_pending`) persists the level JSON + challenge + seed + difficulty + sandbox on game load; restored + re-hydrated on process death; cleared on normal exit via `DisposableEffect` (process death never disposes, so the snapshot survives exactly when needed).
  - `PendingGame` gained `snapshot()`/`restore()` + `PendingGameSnapshot`; `challenge` in `GameScreen` is now state so the whole screen recomposes with the recovered payload.
  - Coverage: `PendingGameStoreTest` (4 tests) — Level JSON round-trip, challenge name resolution, snapshot/restore round-trip.

- [x] **1.10 — Audio focus + background handling for `SoundManager`** ✅ FIXED 🟠 `M`
  - Transient `AudioFocusRequest` acquired on init; focus loss → `autoPause`, gain → `autoResume`; `setBackgrounded()` driven by MainActivity ON_START/ON_STOP; `release()` abandons focus and frees the pool on activity destroy (guarded against lazy-allocation).
- [x] **1.11 — BackHandler on game screen** ✅ FIXED 🟠 `S`
  - `BackHandler(enabled = awaitingSettle)` consumes system back during board settle so the screen can never tear down mid-physics; normal predictive back works once settled.

- [x] **1.12 — Analytics event layer wired (Crashlytics remote backend pending)** 🟠 `M`
  - New `Analytics` (DataStore `turn_analytics`): `level_start/win/fail/restart/hint_used/daily_complete` all fire from `GameScreen`; Logcat-logged + persisted as a 100-event ring buffer; swap-ready for Firebase (`Analytics.log` mirrors 1:1).
  - ⚠️ Crashlytics/Bugsnag crash dashboard still needs a backend project + `google-services.json` / API key (see `docs/BACKEND_TRACKER.md`) — do once connected.

### Startup
- [x] **1.13 — Splash Screen API + dark cold-start theme** ✅ FIXED 🔴 `S`
  - `core-splashscreen:1.0.1`; `Theme.Turn.Splash` (dark `#101426` background + app mark) on MainActivity, `installSplashScreen()` before `super.onCreate`; app theme switched from `Theme.Material.Light.NoActionBar` (white flash) to dark parent.

## Phase 2 — Premium Feel & Polish  🟠
*Goal: the invisible luxury layer — typography, launch, system integration.*

### Visual identity
- [x] **2.1 — Custom display typography** ✅ FIXED 🟠 `M`
  - Space Grotesk (display voice: titles, counters, win screen, labels) + Inter (body), both OFL variable fonts committed to `res/font/` (licenses in `docs/licenses/`); `Type.kt` maps every role incl. previously-default bodySmall/labelSmall — full-app swap with no per-screen edits.

- [x] **2.2 — Themed (monochrome) app icon layer** ✅ FIXED 🟡 `S`
  - `<monochrome>` layer added to the adaptive icon → themed icons on Android 13+ launchers.

- [x] **2.3 — Sweep hardcoded colors into theme** ✅ FIXED 🟡 `S`
  - New `WorldThemeColors` tokens in `Color.kt` (midnight/aurora/sunset single source); `TurnBackground` + Settings theme chips read them (aurora/sunset now fully recolor the background gradient). `BoardImageRenderer` + `PuzzleBoard` exact-match colors (walls, cells, balls, slab) moved onto theme tokens.

### System integration
- [x] **2.4 — Predictive back throughout** ✅ FIXED 🟠 `M`
  - `android:enableOnBackInvokedCallback="true"`; verified back nav (settings→home→level select→game) still works on-device with the flag on.

- [x] **2.5 — Tablet / landscape / foldable support** ✅ FIXED 🟡 `L`
  - Portrait lock → `fullUser` orientation + `configChanges`; board capped at 600dp; `Responsive.kt` helpers; verified playable in both portrait and landscape.
  - Portrait-locked today. Board is square → adapts trivially with `WindowWidthSizeClass`; landscape layout for game screen, two-pane home for tablets.
  - Done when: unlocked orientation (or per-screen lock), verified on tablet emulator + foldable.

- [x] **2.6 — Dark/light audit** ✅ FIXED ⚪ `S`
  - Decision: always dark. Light scheme deleted from `Theme.kt` (was dead code); `TurnTheme` is now parameterless with a comment documenting the choice.

### Sound depth
- [x] **2.7 — Expand SFX vocabulary** ✅ FIXED 🟡 `M`
  - 7 new sounds (coin, door, switch, ice, bounce, star, perfect) → 14 total; synthesized as WAV; wired into SoundManager + GameScreen.
  - Only 7 samples today. Add: ball-roll loop, door open/close, coin pickup, ambient bed, ghost-solution whoosh, share complete.
  - Done when: new samples in `res/raw` + license file updated + hooked in `SoundManager`.

### Motion refinement
- [x] **2.8 — Per-device animation speed calibration** ✅ FIXED ⚪ `S`
  - All GameMotion durations scaled by device speedFactor (120Hz: 0.85x, 90Hz: 0.93x, 60Hz: 1.0x, low-RAM: 1.15x); configured at startup.
  - `GameMotion.kt` timings are global constants; verify on a slow device that 320ms rotation + 70ms pause reads correctly (no perceived input lag).

---

## Phase 3 — Global & Accessible  🟡
*Goal: ship-ready for a worldwide, diverse audience.*

### Localization
- [x] **3.1 — Extract all hardcoded strings to `strings.xml`** ✅ FIXED 🟠 `L`
  - ~180 user-facing strings externalized to `res/values/strings.xml` across all screens, `MiloStory.kt` beats, `Challenge` labels in `PendingGame.kt`, `AchievementRepository`, `StatsMath`, and `CharacterId`. Domain/data models now carry resource IDs resolved at the UI boundary; `pluralStringResource` used for pluralizable quantities.

- [x] **3.2 — Add `localeConfig` + per-app language support** ✅ FIXED 🟡 `S`
  - `android:localeConfig="@xml/locales_config"` in manifest + `res/xml/locales_config.xml` (en, es, de); Android 13+ per-app language picker supported.

- [x] **3.3 — Ship 2–3 launch languages** ✅ FIXED 🟡 `M`
  - Spanish (`values-es/strings.xml`) + German (`values-de/strings.xml`) shipped with full translations of all ~180 strings incl. Milo story beats, achievements, journey ranks, and plurals.

### Accessibility
- [x] **3.4 — TalkBack pass on core loop** ✅ FIXED 🟠 `M`
  - Labeled: rotate/undo `ControlButton`s (named actions, `Role.Button`), hint button, custom-drawn Settings back chevron; board Box carries a live "N balls to guide home" description; turns counter + SOLVED/FELL headlines are polite live regions. (The rotate buttons remain the non-drag alternative.)
  - Remaining for a full blind-run audit: end-to-end TalkBack walkthrough on device (needs TalkBack enabled — deferred, needs a dedicated session).

- [x] **3.5 — Touch-target audit** ✅ FIXED 🟡 `S`
  - Bumped to 48dp: game top-bar circle buttons + hint button (hint's click area is now the full circle), Characters back, Settings back. Rotate controls were already 64dp; home cards/rows ≥48dp.

- [x] **3.6 — Reduce-motion full sweep** ✅ FIXED 🟡 `S`
  - `LocalReducedMotion` now also honors system `ANIMATOR_DURATION_SCALE = 0` (MainActivity provider — covers every consumer app-wide). Win/fail/hint `OverlayAnimated` transitions snap instead of sliding under reduced motion; home auto-rotation already gated (§1.5b covered the ambient pulses).

---

## Phase 4 — Quality Infrastructure  🟠
*Goal: stop regressions before they ship.*

### Testing
- [x] **4.1 — ViewModel tests** ✅ FIXED 🟠 `M`
  - 19 GameViewModel tests: star calc, maxTurns fail, undo gating, mirror mode, sandbox, path preview, elegance, hints, load errors.
  - `GameViewModel`: star/elegance calc, maxTurns fail, undo gating, mirror mode, sandbox, What-If anchoring, recordWin best-move logic (`kotlinx-coroutines-test`).

- [x] **4.2 — Compose UI tests for game screen** ✅ FIXED 🟠 `M`
  - 16 tests via Robolectric + createComposeRule: load, rotate, undo, restart, win/fail, hints, experiment, sandbox, mirror, preview, load error.
  - Rotation gesture → settle → win overlay; back behavior; hint flow.

- [x] **4.3 — Screenshot tests** ✅ FIXED 🟡 `M`
  - 12 render tests via Robolectric + createComposeRule (Paparazzi incompatible with Compose BOM 2025.08); all 4 rotations + walls hidden, fog, celebrating, perfect, ghosts, contents hidden, highlight, bounce paths.
  - Home, level select, game (idle/rotating/won), settings — Roborazzi or Paparazzi; catches theme regressions.

- [x] **4.4 — Process-death restore tests** ✅ FIXED 🟡 `S`
  - 10 Robolectric-backed DataStore tests: save→restore→clear, process death simulation, all challenge types, sandbox flag, null edge cases.
  - Cover 1.9: custom/daily/endless restore after process kill.

### Performance measurement
- [x] **4.5 — Macrobenchmark module + Baseline Profile** ✅ FIXED 🔴 `M`
  - `:benchmark` module: Macrobenchmark cold/warm startup with `StartupTimingMetric` + `FrameTimingMetric`, and `BaselineProfileGenerator`.
  - Run: `./gradlew :benchmark:connectedBenchmarkBenchmarkAndroidTest`; generate/package with `./gradlew :app:generateBaselineProfile` (the latter is UNVERIFIED on SM-X115 — its `pm dump-profiles` output is rejected by `BaselineProfileRule`).
  - Done when: generated `baseline-prof.txt` is packaged. **Startup improvement is currently unmeasured** — no A/B Macrobenchmark run with/without the profile has been recorded, so no percentage is claimed. On the available SM-X115 (API 36) device, profile generation could not complete: `BaselineProfileRule` rejects that device's `pm dump-profiles` output. Generation/packaging is configured but UNVERIFIED on hardware.
  - Measured on SM-X115 (API 36, debug-signed benchmark build): cold `timeToInitialDisplayMs` median ≈ 1333 ms; steady-state home-board `frameDurationCpuMs` P50 ≈ 31 ms / P95 ≈ 59 ms.

- [x] **4.6 — Frame-time regression gate** ✅ FIXED 🟡 `S`
  - `FrameTimeMonitor` (jank/P95/P99 stats) wired into a debug-only QA entry point (`adb logcat -s FrameTimeQA`); regression threshold P95 > 30ms.
  - CI runs the on-device Macrobenchmark frame-timing gate and checks the measured P95 against the existing 30ms threshold. On SM-X115 the measured steady-state P95 (59ms) **fails** that gate. No same-device before/after baseline exists, so this is recorded as known quality debt / a possible device-capability or methodology limit, not proof of a regression; the threshold and gate are unchanged. The CI Pixel 7 x86_64 emulator result is UNVERIFIED locally.

### CI & tooling
- [x] **4.7 — GitHub Actions CI** ✅ FIXED 🟠 `M`
  - `.github/workflows/ci.yml`: the workflow triggers on pushes to `main`, `development/**` and `release/**`, and on pull requests targeting those branches. The `build` job runs `:app:ktlintCheck`, `:app:detekt`, `assembleDebug`, `testDebugUnitTest` and `:app:lintRelease`; the `performance` job runs the Macrobenchmark frame gate on a Pixel 7 emulator and `scripts/check_frame_time.py` (30 ms threshold).
  - ⚠️ As of this document the workflow is **disabled at the GitHub level** (an external setting that cannot be verified from the checkout). YAML filters are correct; exact enablement steps are in `docs/EXTERNAL_ACTION_RUNBOOK.md`. Until enabled, local Gradle runs are the source of truth.

- [x] **4.8 — ktlint/detekt + lint config** ✅ FIXED 🟡 `S`
  - ktlint + detekt integrated into Gradle (`config/detekt/detekt.yml`); ktlint style is pinned to `ktlint_official` in `.editorconfig`.
  - `:app:ktlintCheck` and `:app:lintRelease` are verified green **locally**. `:app:detekt` uses the project's existing baseline mechanism (`app/detekt-baseline.xml`, refreshed in this release-readiness pass) to accept long-standing structural debt in the large Compose files (e.g. `LongMethod` in `GameScreen.kt` / `PuzzleBoard.kt`); the gate still fails on any new finding, with no threshold changes or new suppressions.
  - These gates were not enforced by CI while the workflow is disabled, so a green local run is the current source of truth.

- [x] **4.9 — Dependency updates** ✅ FIXED 🟡 `S`
  - Compose BOM 2024.12.01 → 2025.08.01; activity 1.9.3 → 1.10.1; lifecycle 2.8.7 → 2.9.2; navigation 2.8.5 → 2.9.2; core-ktx 1.15.0 → 1.16.0.
  - Compose BOM 2024.12.01 → latest (perf fixes since); verify no regressions.

### Release
- [x] **4.10 — Versioning scheme** ✅ FIXED ⚪ `S`
  - `versionCode` is a monotonically increasing integer bumped with each `versionName` release (`1.0.6` → 7, `1.0.7` → 8); it is not derived from the version name. `versionName` stays semantic `"major.minor.patch"`.
  - Published version codes cannot be reused. Every upload — including a rollback or hotfix — needs a higher `versionCode` than anything already on Play.

- [x] **4.11 — Play staged rollout workflow** ✅ FIXED ⚪ `M`
  - `docs/STAGED_ROLLOUT.md`: 10% → 50% → 100% with crash-free gates; pre-release checklist, AAB build, rollback plan.
  - Internal → closed → production tracks; crash-free gate before promotion.

## Phase 5 — Retention & Social  🟠
*Goal: bring players back. Details already specced in `docs/BACKEND_TRACKER.md`.*

### No-backend first
- [x] **5.1 — Daily reminder notification (WorkManager)** ✅ FIXED 🔴 `M`
  - `DailyReminderWorker` fires at ~10:00 if today's daily unsolved; deep-links to Daily screen; settings toggle (default OFF).
  - Local notification "Today's TURN puzzle is ready"; settings toggle (default OFF); deep link to `Routes.DAILY`.
  - Highest retention ROI in the project; zero backend.

- [x] **5.2 — Streak-saver nudge** ✅ FIXED ⚪ `S`
  - Evening nudge (~20:00) when a 3+ day streak would break at midnight.
  - Local notification when a 3+ day streak is about to break (evening of inactivity).

- [x] **5.3 — Weekly recap / stats highlight** ✅ FIXED ⚪ `M`
  - `WeeklyRecapWorker` fires every Sunday ~18:00 with dailies completed, streak, total turns, perfect week badge.
  - "You solved 14 levels this week · 6 perfect" card on Stats screen.

### Backend (per BACKEND_TRACKER.md build order)
- [x] **5.4 — Google sign-in via Credential Manager → Firebase Auth (anonymous-first, link to keep guest progress)** ✅ FIXED 🟠 `M`
  - ✅ Code complete + device-verified with placeholder config (`data/auth/AuthRepository.kt`, Settings ACCOUNT section, first-daily-win prompt). ✅ Firebase Phase A complete: project `turn-b4f1c` live, Android app registered with debug+release SHA fingerprints, Auth (Anonymous + Google) enabled. ✅ Device smoke test passed (app launches, Firebase initializes, no crash). ⚠️ Full Phase D verification matrix (Google sign-in flow, guest progress preservation) still needs a network-connected device session.
- [x] **5.5 — Daily puzzle global leaderboard** ✅ FIXED 🟠 `M`
  - Firestore `daily_scores`; post on daily win; top-20 UI below streak strip on `DailyScreen`. ✅ Firestore now live (Phase A complete) — buildable. ✅ Code complete + wired.
- [x] **5.6 — Cloud save / progress sync (Firestore, keep-best merge)** ✅ FIXED 🟠 `L`
  - ✅ Code complete + unit-tested (14 MergeEngine tests) + device-verified with placeholder config (`data/sync/`, 7 repos snapshot/restore, post-win + background triggers). ✅ Firebase Phase A complete: Firestore initialized + rules deployed. ✅ Device smoke test passed. ⚠️ Full Phase D verification matrix (cloud save/restore with network) still needs a network-connected device session.
- [x] **5.7 — Community levels (upload/browse/like)** ✅ FIXED 🟡 `XL`
  - `CommunityRepository` (Firestore): upload, browse (Trending/Newest/Best), like toggle, difficulty rating. `CommunityScreen` with sort tabs, level cards, like buttons. Navigation route + Home screen entry. `AuthRepository.currentDisplayName()` for author identity.
- [x] **5.8 — Level ratings** ✅ FIXED ⚪ `M`
  - `LevelRatingRepository` persists per-level difficulty ratings via DataStore. Win overlay shows rating UI after completing a level. Localized strings (en/es/de).

---

## Phase 6 — Gameplay Depth (per GENERIC_GAPS.md)  🟡
*The strategic items from your own audit — the identity work.*

- [x] **6.1 — Verify ICE & SWITCH tile usage in generator** ✅ FIXED 🟡 `S`
  - Generator now places ICE (diff 3+), SWITCH+DOOR pairs (diff 4+), COIN (diff 2+); 7 new tests verify appearance + solvability.
  - Physics is wired and covered; the old “confirm generator uses them across worlds 2+” follow-up is complete.

- [x] **6.2 — Continuous gravity during drag ("make the drag true")** ✅ FIXED (preview) 🟠 `XL`
  - Balls follow predicted physics paths during drag (including bounces/ice turns); commit on release; fog clears along the same path.
  - Still not shipped: balls creeping in real time while holding. That remaining analog-gravity bet is tracked as TODO-81.

- [x] **6.3 — Campaign content expansion** ✅ FIXED 🟡 `L`
  - 60→100 levels across 10 themed worlds (FIRST LIGHT, STONEWORKS, THE CROSSING, CROWD, THE ABYSS, CONVERGENCE, FROST, THE GATE, SPRING, SPECTRUM). 39 new level assets (level_062–100). LevelRepository loads 1..100. All validated: settled, solvable, par-matched.

- [x] **6.4 — Endless mode depth** ✅ FIXED 🟡 `L`
  - `PendingGame.stackedChallenges` for true modifier stacking (FOG, BLIND, MIRROR, HIDDEN_WALLS, MEMORY accumulate at levels 3/6/9/12/15). PendingGameStore persists stacked list. EndlessScreen shows all active modifiers. GameScreen win-flow wires stacking.

- [x] **6.5 — Daily share image polish** ✅ FIXED 🟡 `S`
  - `BoardImageRenderer` wired into daily win flow with score + seed.

- [x] **6.6 — Diegetic home screen refinement** ✅ FIXED ⚪ `L`
  - Hero board balls drift to gravity-rest positions after each rotation; makes the home screen feel like a living puzzle.
  - Lean into "tiny world on a desk" identity (idle/ambient mode already exists).

- [x] **6.7 — Deferred physics (portals, magnets, wind)** ✅ FIXED ⚪ `XL`
  - `TileType.PORTAL/MAGNET/WIND_*` + `LevelParser` support (`P`, `M`, and `^`/`v`/`<`/`>` characters). PhysicsEngine: portal teleport to matching exit, magnet pull one cell toward nearest magnet before gravity. `Position.distanceTo()` helper. Parser test added.
  - Remaining deferred physics (liquid, fire, reverse mode) not implemented.

- [x] **6.8 — Stats "Your Journey" premium gamified revamp** ✅ FIXED 🟡 `M`
  - New `StatsViewModel` (one-shot fold of all 7 repos) + pure `StatsMath.kt` (rank ladder 🌱→🌌, thinking-style personas, rotation balance, daily sassy insight) with 17 unit tests.
  - Screen: animated journey ring + count-ups (reduced-motion aware), rank badge, 7-day daily streak strip, per-world progress bars with star tallies, signature stat tiles (turns, endless best, perfect rate, avg turns), rotation-balance bar, achievement medal strip → trophy case, seed-of-week card.

- [x] **6.9 — Character roster: 12 new characters with animation + physics** ✅ FIXED 🟡 `M`
  - Full 14-character roster (2 default: Classic Ball + Milo; 12 unlockable via ad/premium: Wisp, Sprout, Bo/Bounce, Magma, Frost, Gloop, Nova, Umbra, Bit, Bumble, Bubbles, Astra) — cosmetics-only.
  - `ui/character/CharacterRenderer.kt`: persona registry (body shape, face style, accessory, trail, identity color) + one parameterized creature renderer consuming shared motion signals — impact squash with personality gain + volume preservation, idle jelly wobble, idle float bob for ghosts/bubbles, per-persona blink clocks, movement trails (embers/sparkle/smoke/glitter/bubbles), target-aware pupil tracking, happy mouth on match.
  - Signatures: Wisp translucent teardrop + smoke tail; Sprout wind-swayed leaf; Bo spring squash ×1.4; Magma pulsing cracks + ember trail; Frost facet lines + crown + glitter; Gloop jelly wobble + drip; Nova crown + sparkle trail + count-up twinkle; Umbra smoke + dark body; Bit rounded-square + pixel face; Bumble fluttering wings; Bubbles soap film + bubble trail; Astra orbiting moon.
  - Characters screen: 2×7 collection grid with live portraits through the same renderer. In-game ball-color coding always wins so target matching stays readable. 8 catalog unit tests (roster size, distinct colors/physics, unlock state, fallback).

---

## Quick-Win Batch (one sitting, ~half a day)
- [x] 1.13 splash screen + dark theme (kills white flash)
- [x] 1.1–1.4 paint caching (biggest jank win)
- [x] 1.7–1.8 ViewModel engine singleton
- [x] 2.2 monochrome icon layer
- [x] 1.11 BackHandler
- (Historical "quick-win" checklist; all listed items landed in earlier passes.)

---

## Verification Checklist (run after each phase)
- [x] `./gradlew :app:ktlintCheck :app:detekt :app:lintRelease assembleDebug testDebugUnitTest --no-daemon` green
- [x] `:app:lintRelease` green
- [ ] Performance gate on a compatible device/emulator (currently FAIL on SM-X115; see 4.6)
- [ ] Perfetto trace: 0 allocations in draw path during a full rotation + settle
- [ ] 60fps rotate on a low-end device (or cold-start emulator profile)
- [ ] Cold start: no white flash; splash → home transition smooth
- [ ] Process-death restore: daily/custom game survives
- [ ] Battery: no animation work when app is backgrounded
- [ ] TalkBack: level 1 playable, no unlabeled controls


