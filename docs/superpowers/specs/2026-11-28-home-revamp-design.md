# TURN Home Screen Revamp — Design

- **Status:** APPROVED by user on 2026-11-28
- **Date:** 2026-11-28
- **Branch:** `development/1.0.7` (pushed at `5cdfcba`); new work local until approved
- **Reference images:** supplied by the user from `~/Downloads` and copied into the workspace at `build/ui-verification/references/home-background-reference.png` (fantasy night-lake art, image 1) and `build/ui-verification/references/home-mockup-reference.png` (polished Home mockup, image 2). These are git-ignored artifacts available to the implementer and visual reviewer.

## Intent and why

The user wants the Home screen's first five seconds to feel like an **interactive, premium learning puzzle experience**, with an easy puzzle that visibly solves itself on a loop. The current screen already uses the reference art and has a real auto-loop, but reads as a functional menu rather than a living, teachable puzzle. The revamp should make the board the hero, add a gentle learning beat, and lift materials/typography to the mockup without changing any behavior or route.

## What exists today (recon)

- `HomeScreen.kt` (1,215 lines) is a no-scroll responsive layout with `homeLayout(availableHeight)`; it composes logo, `HomeBoard`, primary CTA, progress meter, three mode cards and a four-item bottom bar.
- `HomeBoard.kt` (132 lines) already renders **real campaign level 1** with the real `PhysicsEngine` and `PuzzleBoard`, auto-rotating every 2.8s and resetting every fourth turn; it pauses when backgrounded and respects reduced motion. It has TalkBack button semantics.
- All Home copy is localized in `values`/`values-de`/`values-es`; `StringResourceParityTest` and `noHardcodedUiLiterals` guard that contract.
- Baseline device capture: `build/ui-verification/home/20261128-home-revamp-baseline/baseline.png`.

## Goals

1. Make the board visibly solve itself on a loop: an easy, deterministic demo where the ball reaches its target, holds a short SOLVED beat with a learning caption, then resets.
2. Add an interactive layer: tapping/dragging the board rotates it manually and briefly pauses the auto-loop, then resumes; this teaches the core mechanic.
3. Lift the visual materials toward the mockup: pedestal + warm glow ring, ornate gold corners, neon rim, gradient CTA with play/chevron, segmented progress bar, illustrated cards with chevrons, translucent bottom bar — while keeping the first-image background.
4. Add a learning affordance: a short mechanic caption (e.g. "Gravity — every turn changes where the ball falls") and a progressive first-hint cue, localized in all three locales.
5. Preserve every existing interaction/state and all platform fixes (semantics, 48dp targets, no hardcoded literals, reduced motion, background pause).

## Non-goals

- No new dependencies, routes, gameplay rules, or changes to campaign progress.
- No removal or weakening of the existing frame gate (already RED on SM-X115), detekt baseline, or accessibility behavior.
- No new product features (premium purchases, community access, update flow).
- No push, merge, tag, deploy, or console action.

## Constraints

- Approval policy: local source/test/doc edits and non-destructive Gradle checks allowed; external actions need approval.
- Locale contract `en`, `es`, `de`; every new string in all three files with matching format args; no hardcoded `Text("` / `contentDescription = "` literals.
- Home stays no-scroll with the existing height budget; tablet 800×1340 is the verification device; portrait lock remains.
- All new glow/pedestal/ornament drawing must be cached or static — no new per-frame shader/path allocation in the already-slow frame path.
- Device id discovered at runtime and passed explicitly with `adb -s <id>`.
- Visual verification artifacts under `build/ui-verification/<screen>/<run-id>/`; maximum five bounded compare/fix cycles.

## Approaches considered

- **A — Living board preview (chosen):** enhance the existing real-physics loop with a visible solve beat, learning caption, manual interaction that pauses/resumes the loop, plus premium materials around it. Most directly delivers the requested first-five-seconds feeling; costs UI state and tests.
- **B — Dedicated Learn entry:** keep Home static and add a "Learn" card into a short tutorial flow. Simpler performance, but weaker immediacy and a new route; rejected.
- **C — Visual-only revamp:** match the mockup materials without interaction. Fastest but does not deliver "interactive learning"; rejected.

## Builder-check decisions (my calls unless marked "user")

- **Learn affordance:** self-contained teaching content only — a localized caption plus a small "Learn" chip that cycles through three fixed mechanic tips locally. It must NOT call the existing `GameViewModel` hint system or touch premium `FeatureAccess` gating; "progressive" means the player can advance the tip within a Home visit, with no persistence requirement. Cost: shallower than the real hint system, but no new solver/state plumbing and no entitlement ambiguity.
- **State precedence:** `SOLVED` outranks the manual-drag pause only until its 1.2s beat ends; a drag during `SOLVED` shortens the beat and starts the 6s pause. Background pause freezes all timers (loop resumes from the same phase on return, not from the opening frame). Reduced motion disables the auto-loop and drag rotation entirely and renders a static solved preview with caption. Cost: a slightly more complex transition table, pinned by `HomeBoardLoopTest`.
- **Showcase level:** keep real campaign level 1 as the source (`level_001.json`, 5×5, one ball/one target, maxMoves 2). If testing shows it cannot visibly solve within 1–4 real rotations, the implementer may switch to another real campaign level that can, and must record which level and why in the report. No mock tiles in the shipped path; the `DEMO_TILES` fallback remains only for a missing asset. Cost: possible departure from "exact opening board", justified by the primary goal of a visible self-solving loop.
- **Compact-height priority:** the learning caption and Learn chip are mandatory at every height; hide orbit ring and diamond divider first, then shrink the board, then cards. Caption/chip live inside the board/pedestal footprint rather than adding a new vertical row. Cost: slightly smaller board on compact screens, but learning never disappears.

## Design details

### 1. Living solve loop (`HomeBoard.kt`)

- Keep real level 1 and real `PhysicsEngine`; do not introduce mock physics or mock drawing.
- Replace the "reset every fourth turn" cadence with an explicit small state machine: `PLAYING → SOLVED → RESET`, driven by `delay` (not per-frame work). Choose a level/demo arrangement where **one or two rotations visibly place the ball on the target**; verify by screenshot sequence.
- `SOLVED` holds ~1.2s with a subtle glow pulse and a localized learning caption under/over the board; then resets to the opening frame and repeats.
- Manual tap/drag rotates the board and pauses auto-loop for ~6s, then resumes. Preserve existing tap-to-play action: a tap still opens the game; manual rotation is a secondary gesture only if it can coexist with tap-to-play — otherwise keep tap-to-play and expose rotation through a small in-board control. **Decision: tap remains "play"; drag gesture rotates without opening the game.**
- Background pause and reduced-motion behavior stay intact: reduced motion renders a static solved preview with caption and no loop.
- Keep content description as a button; add the mechanic caption as a separate labelled text node so TalkBack users hear the learning cue.

### 2. Premium materials (`HomeScreen.kt`, `HomeBoard.kt`, new small helper)

- Background art unchanged (`game_bg_fantasy.jpg`).
- Board: lit stone pedestal drawn once into a cached bitmap keyed by size; ornate gold corner diamonds as static `Path`s; neon rim via existing color tokens (`PlayTop`, `PlayGlow`), not new gradient shaders per frame.
- CTA: gradient pill with leading play circle and trailing chevron; reuse `ic_home_play.xml`; no new vector assets unless a chevron is missing (then author one).
- Mode cards: keep the three routes and copy; add chevron affordance and existing scenery/icon art; gradients from theme tokens.
- Bottom bar: translucent dark pill with existing icons and dividers; keep 48dp targets and semantics.
- Logo: keep current gradient text/mascot; add the small diamond divider and subtle static orbit ring from the mockup, gated by reduced motion.

### 3. Learning content and localization

- Add three short strings (caption, hint cue, solved cue) to `values`, `values-de`, `values-es`, authored by the implementer and flagged for native review in the final report. Do not hardcode literals.
- Caption maps to the showcased mechanic (gravity / rotation / target); progressive hint is the existing hint system's first level, surfaced as a small "Learn" affordance near the board.

### 4. Tests (TDD before implementation)

- `HomeBoardLoopTest` (Robolectric + coroutine time): asserts state advances, reaches SOLVED, resets, and that reduced motion disables the loop.
- Gesture test: drag rotates without invoking `onClick`; tap still invokes `onClick`.
- Extend `StringResourceParityTest` expectations and run `noHardcodedUiLiterals`.
- Compose semantics test: board keeps button role/label; caption is exposed.
- `ScreenshotTest` render smoke for Home in default and reduced-motion states.

### 5. Device verification and visual comparison

1. Baseline already captured (path above).
2. After implementation: build debug APK, discover device id, install, capture Home in idle/solved/manual-rotated states under `build/ui-verification/home/<run-id>/`.
3. Compare against both reference images; dispatch an independent visual reviewer with baseline, reference and new screenshots.
4. Correct meaningful differences in at most five bounded cycles; verify interactions (board drag/tap, CTA, three cards, four bottom tabs), TalkBack labels, dark theme, and frame-time delta vs baseline (record if worse).
5. Independent code review; report each gate as PASS / FAIL / UNVERIFIED / NOT APPLICABLE with artifact paths.

## Risks

- Frame gate is already RED (~55ms vs 30ms); added ornaments must be cached or the delta must be measured and reported, not guessed.
- Multiple states (solved flash, manual pause, background pause, reduced motion) can interact; state machine tests are required.
- Large `HomeScreen.kt` changes can reintroduce detekt findings; fix code, do not edit the baseline.
- Tablet layout is phone-shaped in places; keep the no-scroll budget and centered content.

## Success criteria

All five local gates green; new loop/gesture/semantics/parity tests pass; device screenshots show visible self-solving loop and closer match to the mockup; no behavior/route regression; independent visual and code review clean; artifacts and UNVERIFIED items reported.

## Ownership

- `HomeBoard.kt` + loop tests: one implementer.
- `HomeScreen.kt` materials + strings + screenshot/semantics tests: another implementer, sequenced after the board work to avoid edit overlap. Device verification by the controller after both land.
