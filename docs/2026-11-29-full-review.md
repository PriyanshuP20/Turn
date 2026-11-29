# TURN — Full Repository Review

- **Date:** 2026-11-29
- **Baseline:** `development/1.0.7`, HEAD `0ed959b`, plus the uncommitted
  mechanics-remediation workstream in the working tree.
- **Scope:** Android app, engine/solver, game flow, persistence, UI/Compose,
  accessibility/localization, security/privacy, backend/sync, ads/billing,
  performance, tests, dependencies, CI/release and documentation.
- **Method:** twelve independent read-only specialist reviews, followed by
  code/test/artifact verification by the orchestrator. No production code or
  asset was changed by this review.
- **Important:** the tree changed during the review. The working tree contains
  uncommitted `PhysicsEngine`, `GameState`, `GameScreen`, `GameViewModel` edits
  and two new engine test files from a separate mechanics workstream. Findings
  below are marked where they depend on the moving tree.

---

## 1. Gate status (verified)

| Gate | Result |
|---|---|
| `:app:testDebugUnitTest` | **450 / 450 tests passed** in the completed run. A later `--rerun-tasks` hit an XML write race because another Gradle process was writing the same results; the test log itself shows 450 PASSED, not test failures. |
| `:app:ktlintCheck` | **FAIL** — 7 style violations, all in the in-flight mechanics code/tests: `PhysicsEngine.kt` (4) and `PhysicsElementRegressionTest.kt` (3). |
| `:app:detekt` | **FAIL** — 6 weighted issues, all in the in-flight `PhysicsEngine.kt` refactor: `LongParameterList` ×4, `LargeClass`, `NestedBlockDepth`. |
| `:app:lintRelease` | **PASS** — 0 errors, 243 warnings, 6 hints. Warnings are mostly unused resources (123), dependency updates (22), plurals candidates (20), KTX (13), icons (10), missing Spanish plural categories (6). |
| `:app:assembleDebug` | **PASS** (before the latest uncommitted physics edits; app compile still passes). |
| Firestore rules tests | **PASS** — 14/14 against the emulator. |
| `:app:connectedDebugAndroidTest` | **NOT RUN**; one notification smoke test exists but has no result artifact. |
| Macrobenchmark | **NOT RUN** in this review. Existing artifact: `homeFrameTime` P95 **55.22 ms** vs 30 ms gate, `compilationMode=run-from-apk`. |
| Device / TalkBack / billing sandbox | **NOT RUN**. |

The current tree is **not merge-ready** despite 450 passing unit tests, because
the static gates are red and the in-flight physics changes are uncommitted.

---

## 2. Critical / release-blocking findings

### R-01 — Privacy policy served to users contradicts the shipped app
**Severity: Critical · Confidence: High**

The app opens `https://priyanshup20.github.io/privacy-policies/policies/turn.html`
(`SettingsScreen.kt:93`, `ProfileScreen.kt:667`). That live page is dated
**August 29, 2026**, and states: “we do not show ads”, “Advertising SDKs
(e.g., Google AdMob)” are **not** used, and no data is shared with ad networks.
The shipped app includes AdMob/UMP, Firebase Analytics/Crashlytics, Firebase
Auth, advertising identifiers, and an AdMob App ID.

The repo has corrected text dated Nov 28 (`privacy-policy.html`,
`website/public/privacy-policy.html`) but it is not deployed. This is a Play
Data Safety, GDPR/ePrivacy and store-policy blocker, not a documentation nit.

**Action:** deploy the corrected policy at the exact in-app URL (or repoint the
constant), reconcile the Data Safety form, and verify the live page.

### R-02 — Release signing and CI can produce a debug-signed/unsigned “release”
**Severity: Critical/High · Confidence: High**

`keystore.properties` is absent from the checkout. `app/build.gradle.kts` swaps
the release signing config to **debug** when a task name contains
`Benchmark`/`BaselineProfile`, and otherwise configures an empty release
signing config. The existing `app-release.apk` is signed
`CN=Android Debug`. CI runs only `assembleDebug`; it never runs
`assembleRelease`/`bundleRelease`, R8/shrinking, mapping upload or a signing
assertion.

**Action:** fail closed when the upload keystore is missing, use an explicit
measurement flag instead of task-name substring matching, build/verify a release
AAB in CI, assert `apksigner` certificate identity, and correct the release
docs.

### R-03 — Cloud sync can erase cross-device progress and can crash on network errors
**Severity: Critical/High · Confidence: High**

`CloudSyncRepository.pushAllStores()` pushes a full local snapshot per store.
`pushLocked()` only refuses a **newer cloud epoch**; on equal epochs it
overwrites the cloud document with the local snapshot instead of merging. A
second device that never restored can therefore erase keys added by the first
device.

Separately, `syncOnBackground()` and `syncAfterWin()` call `pushAllStores()`
without `runCatching`; an offline/PERMISSION_DENIED Firestore error or DataStore
failure escapes a root `applicationScope.launch` with no
`CoroutineExceptionHandler` and can crash the process from `onStop`.

`restoreFromCloud()` applies stores one at a time; the progress store (the epoch
carrier) is applied first, so a mid-pass failure can leave the device at a newer
epoch with unmerged data and turn the next push into a destructive overwrite.

**Action:** merge equal-epoch snapshots before push; wrap the whole pass in an
exception boundary with `SyncStatus.Error`; use a transaction or staging pass
for restore and apply the epoch last; add a two-device push test and a throwing
cloud-store test.

### R-04 — Daily leaderboard is client-trusted and not bound to the current day
**Severity: High · Confidence: High**

`firestore.rules` validates `moves` 1..200, `stars` 1..3,
`epochDay == int(day)` and `submittedAt == request.time`, but never checks that
`day` is **today**. Any authenticated client can pre-seed a future day with
`moves: 1` (create has no `improved()` check) or post an arbitrary score for
today. `displayName` is unbounded and not tied to the auth provider; anonymous
auth makes reads effectively public. There is no App Check or server-side
replay validation.

**Action:** bind `day` to the server clock with a small grace window; move score
validation to a Cloud Function that replays the rotation log; validate/limit
`displayName`; add App Check and the negative rules tests (future/past day,
other-user read, non-owner write).

### R-05 — A stale persisted run is applied to a fresh daily/endless/sandbox level
**Severity: High · Confidence: High**

`GameScreen` reads `PendingGameStore.restore()` unconditionally and accepts a
saved run when `saved.levelId == level.id`. Every generated level uses a
constant id (`"generated"`, `"endless"`, `"daily"`, `"sandbox"`), so a snapshot
from a previous session always matches. The saved board, move count, coins,
history and status are overlaid on the newly generated board; the stale
`mirrorMode/fragileMode/allowUndo/maxTurns` also override the new challenge
set. If the old status was WON, the win pipeline can mark today’s daily complete
with yesterday’s stats.

**Action:** persist a per-run identity (seed/session/startedAt) and require it
to match, or apply the snapshot only when `PendingGame.level == null`. Refresh
`PendingGame.gameState` whenever a run is saved; stop using the constant
`levelId` as the run identity.

### R-06 — “Show optimal” and “Watch replay” re-enter WON and record progress
**Severity: High · Confidence: High**

`replayMoves` calls `GameAction.Restart` and then real `GameAction.Rotate*`
actions (`GameScreen.kt:831-843`). The solver/recorded line is indistinguishable
from player input, so it re-triggers `GameViewModel`’s WON branch
(`recordWin`, stars, coins) and `LaunchedEffect(state.isWon)` (achievements,
replay save, World Master, daily result/leaderboard, cloud sync). Repeating
“Show optimal” can improve the stored best to the optimum and inflate
non-idempotent counters; on Daily it can submit the solver’s result.

**Action:** add a replay/playback mode that drives the renderer without
`applyRotation`’s recording path, or gate all win bookkeeping on a per-run
`recorded` flag and `replayMoves == null`.

### R-07 — Experimental/start-solved wins re-run the real win pipeline
**Severity: High/Medium · Confidence: High**

`LaunchedEffect(state.isWon)` does not check `state.experimental`,
`replayMoves`, or whether the win was synthesized at load. Tapping “What If?”
then “Done” sets status back to WON and re-runs `achievementRepository.onWin`
(non-idempotent counters), `saveReplay`, World Master, daily result/leaderboard
and cloud sync. An experimental re-win does the same. A start-solved board
(custom/foreign/stale) can fire the pipeline with zero moves.

**Action:** gate the effect on a real, once-per-run win transition
(`!experimental`, `!autoSolved`, `moveCount > 0`, `replayMoves == null`) and
make achievement counters idempotent per level/run.

### R-08 — Challenge rules leak into the next level and have too many owners
**Severity: High · Confidence: High**

`onNextLevel` navigates to the next campaign level without clearing
`PendingGame.challenge`; the next `GameScreen` initializes `challenge` from it.
MIRROR/FRAGILE/NO_UNDO/MAX_TURNS therefore persist into a level that was never
validated for them; MIRROR can make the next board unwinnable.

The same rule set is stored in `activeChallenges`, `PendingGame`, ViewModel
nullable fields, `GameState`, `GameUiState` and `PersistedGameState`, reconciled
by imperative composable side effects. `PendingGame.allowUndo` is mutated with
a non-idempotent `&&`, and `PendingGameSnapshot`’s new rule fields are not
persisted by `PendingGameStore` (only `gameState` is). `setMaxTurns` writes UI
state while the solver may write a stale snapshot.

**Action:** introduce one immutable `RunRules`/`GameLaunch` value, pass it once
into `loadLevel`, clear/consume challenges on next level, persist the actual
rule source, and remove rule mutation from the composable.

### R-09 — Solver/engine “turn” units differ; solver metadata has a data race
**Severity: High · Confidence: High**

`LevelSolver` charges one move for every rotation, including no-op rotations;
`GameEngine` does not increment `moveCount` or push history for no-op rotations.
`optimalMoves` is then compared with `moveCount` for stars, Perfect Run,
MAX_TURNS and the `optimal == maxMoves` gate. A solver-optimal line can be
executed with fewer counted moves than `optimalMoves`; `moveHistory` and
`GameState.history` also diverge.

In `loadLevel`, the solver writes `_uiState.value = _uiState.value.copy(...)` on
`Dispatchers.Default` after checking `initialState === applied`; the main thread
writes the same StateFlow and replaces `initialState` from challenge setters.
The stale read-modify-write can lose `moveCount`, `maxTurns` or
`solverCompleted`. Tests use `Unconfined`/test dispatchers and do not exercise
this interleaving.

**Action:** make turn cost a domain output (`countedAsMove`) and use one policy
for solver/stars/cap/elegance; replace the identity guard with a load-generation
token; use `_uiState.update {}` and a separate `SolverMetadata` flow.

### R-10 — The campaign data gate does not gate campaign data
**Severity: Critical for content quality · Confidence: High**

`LevelAssetsTest` still has `if (level.id == "level_001") continue`, asserts only
`optimalMoves <= par` (not equality), never checks coins/doors/names, and never
runs `LevelValidator`. `LevelAuditTest`/`EndlessAuditTest` are print-only.
`GameScreenUiTest` never calls `setContent` and tests the ViewModel, not the
screen. `HomeBoardGestureTest` covers only tap and `swipeRight`.
`PhysicsElementRegressionTest`/`MirrorStuckTest` are new but untracked.

The 15 known broken-coin levels and L050/L085 par mismatches therefore ship
green.

**Action:** remove the L001 skip; assert `optimal == maxMoves`, every coin
reachable on a winning run, door usage where required, unique names/ids and
validator success; replace print-only audits with assertions; add real Compose
tests for the main board, gestures and overlays; add instrumentation/benchmark
execution.

### R-11 — The game board is not usable with TalkBack and relies on color alone
**Severity: High · Confidence: High**

`PuzzleBoard` exposes only “N balls remaining” plus “use the rotate buttons”.
There is no gravity direction, ball/target position or color, obstacles, or
result announcement. Ball/target identity is color-only (high contrast adds a
white outline, not a shape/letter/pattern). Win/fail overlays are not modal,
do not hide the background from accessibility, have no pane title/focus, and
render star state as decorative glyphs. Large text can clip the non-scrolling
win overlay and fixed-height Home/Premium layouts.

**Action:** expose a structured board summary updated after each settle; add
non-color symbols for ball/target pairs; make overlays modal with focus/pane
semantics and hide the background; make result layouts scrollable at large font
scales; add the missing light-theme contrast checks.

### R-12 — The measured performance gate is red and the hot draw path is allocation-heavy
**Severity: High · Confidence: High (artifact) / Medium (attribution)**

Existing Macrobenchmark artifact: `homeFrameTime` P50 **31.25 ms**, P95
**55.22 ms**, `frameOverrunMs` P95 67.13 ms, `compilationMode=run-from-apk`
(no AOT), 30 ms gate. The packaged `baseline.prof` has **zero**
`littlebridge` entries; `baselineProfiles` is empty. `PuzzleBoard.drawWorld` is
a 1,000+ line method documented as exceeding the JIT instruction limit and
allocates per-frame `Path`s and 150–300 gradient brushes on a 5×5/9×9 board.
`TurnBackground` allocates a full-screen bitmap per screen; the solver is an
unbounded BFS with no timeout/cancellation; the hint button launches a new
search per press.

**Action:** generate/commit a real baseline profile, split `drawWorld` and cache
per-tile gradients/paths, replace the full-screen bitmap with draw primitives,
bound/cancel solver jobs, and make the frame gate run in a compiled,
representative state with a same-device baseline.

---

## 3. High / medium correctness findings

| ID | Finding | Evidence / impact |
|---|---|---|
| R-13 | **Restored runs use the mid-run state as `initialState`.** Restart rewinds to the restore point; optimal/hints solve only the remainder; stars/Perfect Run compare cumulative moves with a remaining-move optimum. | `GameScreen.kt:749`, `GameViewModel.kt:248-272`, `:539-544`; need separate pristine start and resume state. |
| R-14 | **Endless run counter is `remember`-only.** Process death resets difficulty/stacked modifiers; the next puzzle is difficulty 1 with no FOG/BLIND stack. | `GameScreen.kt:265`, `:525-531`, `:1738-1753`; persist in the snapshot. |
| R-15 | **Start-solved normalization ignores sandbox.** A LAB board can open as WON, show a win card and “Next level” falls through to campaign level 1. | `GameViewModel.kt:236-247`; guard `sandbox`. |
| R-16 | **MAX_TURNS failure is not undoable despite the comment.** Undo is only reachable when status is PLAYING; the fail overlay offers retry, not undo. | `GameScreen.kt:1595-1606`, `GameViewModel.kt:530-537`; allow undo from FAILED or remove the claim. |
| R-17 | **Purchase flow can wedge in IN_PROGRESS/PENDING.** Failed `launchPurchaseFlow` leaves pending state with no dialog; `MonetizationManager.onResume()` has no caller, so expiry/revocation/restore reconciliation only happens on cold start. | `PurchaseProcessor.kt:87-110`, `PremiumScreenContainer.kt:65-69`, `MonetizationManager.kt:103`; reset state and wire `onResume`. |
| R-18 | **Interstitial CTA has no in-flight guard.** Rapid taps can load two interstitials and call `onNextLevel()` twice (skipping a campaign level). | `GameScreen.kt:1713-1775`, `AdsManager.kt:113-148`; single-flight per placement and disable CTA. |
| R-19 | **Daily reminder streak-saver branch is practically unreachable.** Work is scheduled at 10:00 but the branch requires `hour >= 18`; normal execution always takes the generic branch. | `DailyReminderWorker.kt:62`, `:142-158`; schedule the streak check in the evening or remove the branch. |
| R-20 | **Achievement counters are win-count, not distinct-level, based.** `onWin` increments perfect/no-undo counters on replays/experiments; “complete 10 levels” can be unlocked on one level. Secret coin collector also counts wins, not distinct levels. | `AchievementRepository.kt:120-153`, `:180-190`; dedupe by level/run. |
| R-21 | **Win/fail overlays are not modal.** The scrim has no pointer input; swipes reach the board underneath. `canTilt` does not check `status`, so the solved/failed board tilts and fires grab haptics behind the overlay. | `GameScreen.kt:2231-2257`, `:1406-1408`; consume input and gate on PLAYING. |
| R-22 | **Paywall is hardcoded English and can clip.** All `paywallMessage` copy is literal English; the sheet has no `verticalScroll`; it is removed instantly instead of hidden. | `Paywall.kt:54-68`, `:169-175`; localize, add scroll and hide animation. |
| R-23 | **Home preview Learn tip can revert.** The loop effect captures `demo` before the delay and writes it back after; a tip change during the 2.8s beat is overwritten. | `HomeBoard.kt:177-184`, `:231-233`; write against the latest state. |
| R-24 | **Gesture threshold/dead state/settle lock.** Actual commit threshold is 64dp; `GameMotion.COMMIT_THRESHOLD_DP=72` is dead. `committedDuringDrag` is never set true; `wasSettling` only feeds a dead branch. Input lock is a fixed 1110ms timer; no-op rotations do not lock during the 320ms turn. | `GameScreen.kt:145`, `:1240`, `:1406`, `Motion.kt:103`, `:2059-2063`; pick one threshold, remove dead state, tie lock to animation completion. |
| R-25 | **Localization/contrast/touch-target gaps.** Stats rank/style/insight, Milo beats, Paywall, Premium plan copy and Daily “TURNS” are hardcoded English; plural bugs (“1 DÍAS”); light-theme CTAs/muted text are ~1.8–2.6:1; several back/chips are 22–46dp and some unlabeled. | Accessibility report; add strings/plurals, dark ink/scrim, 48dp targets, shared back button. |
| R-26 | **Level parser/validator/repository remain permissive.** Unknown colors become NEUTRAL, unknown object types are dropped, `LevelRepository` logs and skips malformed assets, validator lacks target-on-hole/start-settled/color/par/duplicate checks, and community payloads are not validated on play. | `Level.kt:21-59`, `LevelRepository.kt:28-41`, `LevelValidator.kt`; fail visibly at the single load boundary. |
| R-27 | **Community browse is 1+N, unpaginated and error-blind.** Up to 50 serial like lookups; no cursor; any query failure looks like “no levels”. Reports are write-only (`read: false`), so moderation cannot read them; `levelJson`/`authorName` are unbounded. | `CommunityRepository.kt:117-147`, `firestore.rules:82-95`, `:220-223`; batch likes, paginate, return typed errors, add size caps/moderation read. |
| R-28 | **Backup includes the Firebase Auth session.** `allowBackup=true`, `backup_rules.xml`/`data_extraction_rules.xml` exclude only the entitlement DataStore, not `shared_prefs` (Firebase refresh token). | Manifest/rules; set `allowBackup=false` or exclude sharedprefs/auth prefs. |
| R-29 | **Reset Progress contract is wrong.** Policy says the device reset does not affect cloud save; code increments the reset epoch and pushes a full tombstone, wiping other devices. | `ProgressRepository.kt:264-271`, `CloudSyncRepository.kt:243-245`, policy line 110; make reset local-only or update copy and add confirmation. |
| R-30 | **Account deletion is a mailto.** No Auth user/Firestore subtree deletion, no self-serve endpoint, no ticket/SLA; uid/email exposed to the mail client. | `SettingsDialogs.kt:151-183`, policy; implement a callable deletion endpoint. |
| R-31 | **Sign-out leaves local data for the next Google link.** `signOut()` starts a fresh guest but does not wipe/namespace local stores; `migrateGuestToAccount` can import the previous user’s progress into the next account. | `AuthRepository.kt:364-372`, `CloudSyncRepository.kt:145-168`; offer keep/erase and gate import. |
| R-32 | **Consent withdrawal is missing.** `showPrivacyOptionsForm` has no callers; `setPersonalizationAccepted` is test-only; the policy promises Settings → Privacy choices but no such row exists. Firebase Analytics/Crashlytics also initialize before any consent decision. | `AdConsentManager.kt:190-212`, `SettingsScreen.kt:806-836`, `Analytics.kt`; add the row and gate measurement SDKs. |
| R-33 | **Dependency/toolchain/license drift.** Firebase BOM 33.7.0, GMA 23.3.0, UMP 3.0.0, app-update 2.1.0, Credentials 1.3.0 are 2022–2024-era; Kotlin 2.4.21 with detekt 1.23.7/ktlint 12.1.1; no wrapper checksum/verification metadata; OFL font licenses and Apache notices are not packaged. | Dependency report; upgrade/test in a batch, pin/verify dependencies, add a licenses screen. |
| R-34 | **Print-only/weak tests and unrun device layers.** `LevelAuditTest`/`EndlessAuditTest` print with no assertions; `SolutionDumpTest` writes `/tmp`; `ScreenshotTest` is render-or-crash; instrumentation notification smoke is never run by CI; benchmark has no result in tree. | QA report; convert to assertions, remove debug dumps, run device layers. |
| R-35 | **`GameScreen`/`PuzzleBoard` are very large and duplicate state.** `GameScreen` is 3,219 lines / 223 cyclomatic; `PuzzleBoard` is 3,604 lines / 29 parameters / 67 cyclomatic; `drawWorld` is 1,067 lines. This hides the gesture/overlay/state defects above. | Architecture/performance; extract board controller, draw layers and overlays. |

---

## 4. Verified strengths

- **Engine basics are sound:** walls, holes, ice one-turn, switch/door, normal
  coin pass-through, portals, basic magnets/wind, wall bounce, target colors and
  neutral matching have passing tests.
- **Game state guards:** FAILED-state solver rejection, undo `allowUndo` guard,
  start-settled checks, and target-color matching are implemented.
- **Ads consent:** ad requests fail closed without UMP consent; `npa=1` unless
  personalization is affirmatively allowed; premium entitlement cache has a
  bounded 24h grace and rollback protection.
- **Firestore core rules:** owner isolation, server timestamps, improve-only
  leaderboard updates, atomic like/rating deltas and default-deny are present;
  the 14 rules tests pass.
- **Accessibility foundations:** rotate/undo controls are labelled and 64dp;
  level-map nodes expose state descriptions; reduced motion and high contrast
  are wired; `UpdateOverlayHost` hides background navigation from TalkBack.
- **Release docs/runbook:** external actions are documented in detail; the
  privacy-policy repo copies were updated (but not deployed).
- **Build hygiene:** 16KB page alignment passes; no dynamic versions; no
  cleared-text network; secrets/keystores are untracked; `google-services.json`
  contains only client identifiers.

---

## 5. Recommended order

1. **Stop the release:** fix R-01 (live privacy/Data Safety), R-02 (signing/CI)
   and the red static gates. Do not upload until the gate suite is green.
2. **Protect user data:** R-03 (sync merge/crash), R-05/R-06/R-07/R-08
   (stale restore, replay/experiment recording, challenge leak).
3. **Fix competitive integrity:** R-04 (leaderboard), R-09 (turn units/race),
   R-10 (campaign data gate).
4. **Fix the core interaction:** R-11/R-12 (accessibility, performance), R-21/
   R-23/R-24 (overlays, Home tip, gesture lock).
5. **Privacy/compliance:** R-28…R-32 (backup, reset, deletion, sign-out,
   consent withdrawal).
6. **Quality:** R-13…R-20, R-22, R-25…R-27, R-33…R-35.
7. Re-run the full gate suite on a stable tree (no concurrent Gradle), then
   device/TalkBack/billing/benchmark verification.

---

## 6. Limitations

- No production code, assets, tests or build files were changed by this review.
- The working tree was moving during the review; the current uncommitted
  mechanics refactor is not fully compiled/gated. Findings that depend on it are
  marked “in-flight.”
- `testDebugUnitTest` had a completed 450/450 pass; a later rerun failed on XML
  writes because another Gradle process was writing the same results. Do not
  treat that rerun as a test failure.
- No device, TalkBack, Play Billing sandbox, Macrobenchmark, connected
  instrumentation or Firestore deployment was performed.
- Contrast ratios are source-derived; performance attribution is based on the
  existing artifact, not a new Perfetto trace.
- External actions (Play Console, Firebase publish/deploy, Cloud Functions, App
  Check, baseline profile generation) remain authorized-human work.

For implementation scope, see
`docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md` and
`docs/2026-11-29-todo.md`.
