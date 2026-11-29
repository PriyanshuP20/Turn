# TURN Home Revamp Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Revamp the Home screen into an interactive, premium learning puzzle experience with a real-physics board that visibly solves itself on a loop, while preserving every existing route and state.

**Architecture:** Enhance the existing `HomeBoard` state machine (real level 1 + real `PhysicsEngine`) with a self-solving loop, solved beat and Learn chip; then lift `HomeScreen` materials toward the supplied mockup with cached/static drawing. Tests first, then device screenshot comparison in at most five bounded cycles.

**Tech Stack:** Kotlin 2.4.21, Compose BOM 2025.08.01, `PhysicsEngine`, `PuzzleBoard`, Robolectric 4.16.1, JUnit 4, adb screenshots.

**Spec:** `docs/superpowers/specs/2026-11-28-home-revamp-design.md` (APPROVED).

> **Status 2026-11-29:** implemented and device-verified. All step checkboxes
> below are marked complete; artifacts are under
> `build/ui-verification/home/20261128-task3-final/`.
 Reference images: `build/ui-verification/references/home-background-reference.png` and `home-mockup-reference.png`. Baseline: `build/ui-verification/home/20261128-home-revamp-baseline/baseline.png`.

## Global Constraints

- Branch `development/1.0.7`; no push/merge/tag/deploy/console action.
- Locale contract `en`, `es`, `de`; every new string in all three `strings.xml` files with matching format args; no hardcoded `Text("` / `contentDescription = "` literals.
- No new dependencies, suppressions, disabled tests, detekt baseline/threshold edits, or versionCode/versionName changes (8 / "1.0.7").
- Keep real campaign level 1 and real `PhysicsEngine`/`PuzzleBoard` rendering; no mock physics in the shipped path; `DEMO_TILES` fallback remains only for a missing asset.
- Keep no-scroll height budget, portrait lock, reduced-motion behavior and background pause; all new ornament/glow drawing must be cached or static.
- Device id must be discovered at runtime and passed explicitly with `adb -s <id>`; artifacts under `build/ui-verification/<screen>/<run-id>/`; at most five compare/fix cycles.

## Review Focus

1. **Auto-loop reaches a visible SOLVED state and resets** — `HomeBoardLoopTest.selfSolvingLoopReachesSolvedAndResets` (Task 1).
2. **Precedence collisions** — drag during SOLVED, background freeze, reduced motion static — `HomeBoardLoopTest.precedenceRules` (Task 1).
3. **Tap still opens the game; drag rotates without opening** — `HomeBoardGestureTest` (Task 1).
4. **Compact height never hides learning content and never scrolls** — `HomeLayoutTest.compactHeightKeepsCaptionAndNoScroll` (Task 2).
5. **No frame-time regression from new ornaments** — measure P95 before/after on device and report the delta; no threshold change (Task 3).

---

### Task 1: Living board preview, self-solving loop and Learn state

**Files:**
- Modify: `app/src/main/java/com/littlebridge/turn/presentation/home/HomeBoard.kt`
- Create: `app/src/main/java/com/littlebridge/turn/presentation/home/HomeDemoState.kt`, `app/src/test/java/com/littlebridge/turn/presentation/home/HomeBoardLoopTest.kt`, `app/src/test/java/com/littlebridge/turn/presentation/home/HomeBoardGestureTest.kt`
- Modify: `app/src/main/res/values/strings.xml`, `values-de/strings.xml`, `values-es/strings.xml`

**Interfaces:**
- Consumes: existing `PhysicsEngine.settle`, `GameState.rotation.rotateClockwise()`, `PuzzleBoard`, `LocalReducedMotion`, `rememberAppResumed`.
- Produces: `internal enum class HomeDemoPhase { PLAYING, SOLVED, RESET }`; `internal data class HomeDemoState(val game: GameState, val phase: HomeDemoPhase, val tipIndex: Int)`; `internal fun nextDemoState(current: HomeDemoState, physics: PhysicsEngine, initial: GameState): HomeDemoState`; `internal val HOME_LEARN_TIPS: List<Int>` (three string resource ids).

Constants (verbatim): `HOME_IDLE_TURN_MS = 2800L`, `SOLVED_HOLD_MS = 1200L`, `MANUAL_PAUSE_MS = 6000L`.

- [x] **Step 1: Write failing tests**

`HomeBoardLoopTest`: `selfSolvingLoopReachesSolvedAndResets` (advance time with a fake/test dispatcher; assert `phase` becomes SOLVED at least once, then RESET and `game == initial`), `precedenceRules` (drag during SOLVED shortens beat; background freezes timers; reduced motion keeps phase static), `reducedMotionStaticPreview`. `HomeBoardGestureTest`: `tapInvokesOnClick`, `dragRotatesWithoutOnClick`.

- [x] **Step 2: Run targeted tests**

Run: `./gradlew :app:testDebugUnitTest --tests '*HomeBoardLoopTest*' --tests '*HomeBoardGestureTest*' --no-daemon`
Expected: FAIL (types/seams absent).

- [x] **Step 3: Implement state machine and gesture layer**

Add `HomeDemoState.kt` with the exact names above. In `HomeBoard.kt`, replace the current `turns % 4` loop with `nextDemoState`: PLAYING rotates via real `PhysicsEngine` every 2.8s, transitions to SOLVED when the real engine reports the ball on its matching target, holds 1.2s, then RESET to `initial`. Add drag detection that pauses auto-loop for 6s without invoking `onClick`; tap still invokes `onClick`. Keep background pause and reduced-motion static preview. Add `Learn` chip that cycles `tipIndex` through `HOME_LEARN_TIPS` locally; no `GameViewModel` hint system, no `FeatureAccess` gating.

- [x] **Step 4: Verify tests**

Run the Step 2 command. Expected: PASS. Then run `./gradlew :app:testDebugUnitTest :app:ktlintCheck --no-daemon` → exit 0.

- [x] **Step 5: Add localized strings**

Add exactly five keys to all three locale files: `home_learn_chip`, `home_learn_gravity`, `home_learn_rotation`, `home_learn_target`, `home_solved_caption`. Implementer authors de/es text and lists them for native review in the report. No format args unless required identically in all locales.

- [x] **Step 6: Commit**

`git add app/src/main app/src/test && git commit -m "feat: add self-solving Home board preview and Learn tips"`

### Task 2: Premium materials and no-scroll layout

**Files:**
- Modify: `app/src/main/java/com/littlebridge/turn/presentation/home/HomeScreen.kt` (~1,215 lines; work carefully), `HomeBoard.kt` only for pedestal/frame composition around the board
- Create: `app/src/main/java/com/littlebridge/turn/presentation/home/HomePedestal.kt`, `app/src/test/java/com/littlebridge/turn/presentation/home/HomeLayoutTest.kt`
- Modify: existing `ScreenshotTest.kt` (add Home default + reduced-motion renders)

**Interfaces:**
- Consumes: Task 1's `HomeDemoState`/`HOME_LEARN_TIPS`, existing `ic_home_*` vectors, theme tokens (`PlayTop`, `PlayGlow`, `Mist`), `HomeLayout`/`homeLayout(availableHeight)`.
- Produces: `internal fun HomePedestal(size: Dp, reducedMotion: Boolean, modifier: Modifier = Modifier)` — cached/static pedestal + glow ring + ornate corner diamonds.

- [x] **Step 1: Write failing tests**

`HomeLayoutTest.compactHeightKeepsCaptionAndNoScroll`: assert at the smallest supported height the Learn caption/chip and CTA are visible, scroll container is absent, and board size shrinks before cards. Add `ScreenshotTest` Home renders for default and reduced motion (render-only, no pixel assertions).

- [x] **Step 2: Run targeted tests**

Run: `./gradlew :app:testDebugUnitTest --tests '*HomeLayoutTest*' --no-daemon`
Expected: FAIL (pedestal seam absent / layout assertions unmet).

- [x] **Step 3: Implement materials**

Add `HomePedestal.kt` drawing the stone slab, warm glow ring and gold corner diamonds into a cached bitmap keyed by size and reduced-motion state; no new brush/path per frame. In `HomeScreen.kt`: logo orbit ring + diamond divider (static, gated by reduced motion), gradient RESUME with play/chevron, segmented progress bar, illustrated mode cards with chevrons, translucent bottom bar with existing icons and 48dp targets. Compact-height policy: hide orbit/divider first, then shrink board, then cards; never hide caption/Learn chip.

- [x] **Step 4: Verify**

Run `./gradlew :app:testDebugUnitTest :app:ktlintCheck :app:detekt :app:lintRelease assembleDebug --no-daemon`
Expected: exit 0; no baseline/threshold edits; no hardcoded literals.

- [x] **Step 5: Commit**

`git add app/src && git commit -m "feat: revamp Home materials and compact-height layout"`

### Task 3: Device visual verification and final review

**Files:** no product source expected; artifacts under `build/ui-verification/home/<run-id>/`

- [x] **Step 1: Run all five gates**

`./gradlew :app:ktlintCheck :app:detekt assembleDebug testDebugUnitTest :app:lintRelease --no-daemon` → exit 0; record test count and lint errors.

- [x] **Step 2: Capture device screens**

Discover id with `adb devices -l`; `adb -s <id> install -r` fresh debug APK; capture Home idle, SOLVED beat, after drag, reduced-motion state (via Settings toggle if reachable), and de/es variants. Store under `build/ui-verification/home/<run-id>/`.

- [x] **Step 3: Independent visual review**

Dispatch a read-only reviewer with baseline, both reference images and new screenshots. Ask specifically: board/pedestal/frame, CTA, cards, bottom bar, learning caption, spacing/overflow, and whether the auto-loop visibly solves. Correct meaningful differences in at most five bounded cycles; each cycle re-captures and re-reviews.

- [x] **Step 4: Interaction / accessibility / performance checks**

Verify tap opens game, drag rotates without opening, CTA and all six navigation targets work, TalkBack labels present, dark theme only, portrait lock intact. Measure frame P95 before/after on SM-X115 and report the delta; do not change the 30ms gate.

- [x] **Step 5: Independent code review and report**

Whole-branch review over the plan base; fix or park findings. Final report: each gate PASS / FAIL / UNVERIFIED / NOT APPLICABLE with artifact paths, plus native-review note for authored de/es strings.
