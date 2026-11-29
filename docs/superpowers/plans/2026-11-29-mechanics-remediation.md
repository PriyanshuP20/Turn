# TURN Mechanics & Level Remediation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix every demonstrated mechanics/level defect, harden parsing/validation, make the 100-level audit real, and correct the docs/copy — without adding new campaign content.

**Architecture:** Seven ordered tasks: solver/challenge wiring, engine element correctness, parser/validator strictness, level-data/audit gate, tests, docs/copy, device verification. Each task owns a file area and has a test-first deliverable.

**Tech Stack:** Kotlin 2.4.21, Compose, `PhysicsEngine`/`GameEngine`/`LevelSolver`, Robolectric 4.16.1, JUnit 4, JSON level assets, Python stdlib docs generator.

**Spec:** `docs/superpowers/specs/2026-11-29-mechanics-remediation-design.md` (APPROVED).

> **Status 2026-11-29:** approved; implementation is in progress in the working
> tree (uncommitted). All steps below remain open until verified and committed.
> Level-data fixes from the review are expanded in
> `docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md` and
> `docs/2026-11-29-todo.md`.


## Global Constraints

- Branch `development/1.0.7`; no push/merge/tag/deploy/console action.
- No new dependencies, suppressions, disabled tests, detekt baseline/threshold edits, or versionCode/versionName changes (8 / "1.0.7").
- Locale contract `en`, `es`, `de`; no hardcoded UI literals; reuse existing strings where possible.
- Portals stay end-of-path; magnets pull every ball to its nearest magnet; MIRROR reflects balls only; ice performs one 90° turn — code and copy must agree.
- MAX_TURNS cap = solver-optimal + 2, independent of `maxMoves`; `maxMoves` remains the par/star target.
- Coins on lethal paths count in `collectedCoins` for the run; lifetime credit remains win-only.
- FRAGILE: cumulative hard impacts per run, two shatters the run.
- Strict parsing for shipped/editor/imported levels; malformed persisted custom levels are skipped with a visible note.
- No board resizing of L093–L100; fix the spec instead. Keep duplicate early layouts; record them as accepted.
- Device verification uses a runtime-discovered id with explicit `adb -s`; artifacts under `build/ui-verification/`.

## Review Focus

1. **Solver must never return a FAILED state as solved** — `solverRejectsFailedStates` (Task 1).
2. **MIRROR / MAX_TURNS / undo rules survive load, reload and process death** — `mirrorFlagSurvivesLoad`, `maxTurnsSurvivesReloadAndRestore`, `undoBlockedWhenLevelDisallowsIt` (Task 1).
3. **Bounce, coins and FRAGILE produce correct state on interaction paths** — `bounceStopsAtBallWithoutRebound`, `coinCollectedBeforeHoleDeath`, `cancelledMovementDoesNotCollectOrTrail`, `fragileCountsEachImpact` (Task 2).
4. **Every shipped coin is reachable and every par equals the solver optimum** — `allCampaignCoinsReachable`, `allCampaignParsMatchOptimum` (Task 4).
5. **Malformed custom levels never crash or silently become NEUTRAL** — `parserRejectsUnknownColor`, `levelRepositoryRejectsMalformedAsset` (Task 3).

---

### Task 1: Solver status and challenge wiring

**Files:**
- Modify: `domain/solver/LevelSolver.kt`, `domain/engine/GameEngine.kt`, `presentation/game/GameViewModel.kt`, `presentation/game/GameScreen.kt`, `app/PendingGame.kt`, `domain/model/PersistedGameState.kt`
- Test: `LevelSolverStatusTest.kt`, `ChallengeWiringTest.kt`, `ChallengePersistenceTest.kt`

**Interfaces:**
- Produces: `GameViewModel.loadLevel(levelNumber: Int, state: GameState)` applies stored `mirror`, `fragile`, `allowUndo`; `setMirror` is identity-preserving; `setMaxTurns` survives a subsequent load; `GameEngine.isSolved` requires `status == PLAYING || WON`.
- Produces: `PendingGame`/`PersistedGameState` round-trip mirror, fragile, allowUndo and maxTurns.

- [ ] **Step 1:** Add failing tests: `solverRejectsFailedStates` (FRAGILE solve that ends FAILED must return `solvable=false`), `mirrorFlagSurvivesLoad` (set challenge before load; engine settles mirrored), `maxTurnsSurvivesReloadAndRestore` (set cap, load, snapshot/restore, cap unchanged), `undoBlockedWhenLevelDisallowsIt` (Undo action with `allowUndo=false` leaves state/history unchanged), `startSolvedStateTransitionsToWonAtZeroMoves`.
- [ ] **Step 2:** Run targeted tests; expect FAIL.
- [ ] **Step 3:** Implement: status guard in solver/`isSolved`; store all challenge flags on the ViewModel and apply in `loadLevel`; stop resetting `maxTurns`; make `setMirror`/`setFragile` no-op when unchanged; enforce `allowUndo` in the Undo action; normalize start-solved/no-op-solved states to WON with 0 moves (do not auto-record campaign progress); persist/restore flags and cap.
- [ ] **Step 4:** Run targeted tests plus full `testDebugUnitTest`; expect PASS.
- [ ] **Step 5:** Commit: `fix: preserve challenge rules and reject failed solver states`.

### Task 2: Element physics correctness

**Files:**
- Modify: `domain/engine/PhysicsEngine.kt`, `domain/engine/GameEngine.kt`, `domain/model/GameState.kt`, `domain/model/GameObject.kt` (BallPath), `presentation/game/GameScreen.kt`
- Test: `PhysicsElementRegressionTest.kt`, `MirrorStuckTest.kt`

**Interfaces:**
- Produces: `BallPath(ballId, waypoints, finalPosition, cells, impactCount: Int)` replacing the `hitWall: Boolean`; all call sites updated.
- Produces: one adjusted-occupancy model reused by magnet, wind, portal and claimed destinations.

- [ ] **Step 1:** Add failing tests: `bounceStopsAtBallWithoutRebound`, `coinCollectedBeforeHoleDeath`, `cancelledMovementDoesNotCollectOrTrail`, `fragileCountsEachImpact`, `magnetThenWindStackUsesVacatedCell`, `portalExitUsesPostStepOccupancy`, `netZeroPreMoveRecordsCoinAndHit`, `isStuckMatchesRotateUnderMirror`, `compressTrajectoryKeepsPortalHops`.
- [ ] **Step 2:** Run targeted tests; expect FAIL.
- [ ] **Step 3:** Implement: gate bounce Phase 3 on WALL/DOOR/BOUNDARY blocker; count impacts not boolean; filter coins/trajectories through `safeMovements` and collect before hole removal; build one post-effect occupancy set used by all pre-moves and portals; record effects for net-zero pre-moves without incrementing moveCount; make `isStuck` run the mirror+re-settle pipeline; preserve portal waypoints in compression; guard ControlButton actions.
- [ ] **Step 4:** Run targeted tests plus full `testDebugUnitTest`; expect PASS.
- [ ] **Step 5:** Commit: `fix: correct bounce, coin, fragile, portal and magnet interactions`.

### Task 3: Parser, validator and repository strictness

**Files:**
- Modify: `domain/model/LevelParser.kt`, `domain/model/Level.kt`, `domain/validator/LevelValidator.kt`, `data/level/LevelRepository.kt`
- Test: `LevelParserStrictnessTest.kt`, `LevelValidatorRulesTest.kt`, `LevelRepositoryLoadTest.kt`

**Interfaces:**
- Produces: `class LevelParseException(message: String) : IllegalArgumentException`; unknown colors/types/bounds/duplicate IDs throw it.
- Produces: validator errors for target-on-hole, start-not-settled, color mismatch, `optimalMoves > maxMoves`, dims/grid mismatch, unreachable special tile.

- [ ] **Step 1:** Add failing tests for each rule and for `LevelRepository` surfacing a malformed asset as a load error (not a silent drop), while corrupted persisted custom levels are skipped with a note.
- [ ] **Step 2:** Run targeted tests; expect FAIL.
- [ ] **Step 3:** Implement strict parsing/validation; make the asset audit call the validator; add duplicate-ID checks; keep experimental fixture levels exempt from campaign-only reachability.
- [ ] **Step 4:** Run targeted tests plus full `testDebugUnitTest`; expect PASS.
- [ ] **Step 5:** Commit: `fix: harden level parsing, validation and asset loading`.

### Task 4: Level data and the real campaign audit

**Files:**
- Modify: `app/src/main/assets/levels/level_050.json`, `level_085.json`, `level_071.json`, `level_073.json`, `level_089.json`, the eight coin levels (`012/016/017/057/059/081/085/090`), all 100 `name` fields
- Modify: `LevelAssetsTest.kt`, `LevelAuditTest.kt`, `EndlessAuditTest.kt`
- Create: `scripts/audit_levels.py` (read-only solver/report utility) and `scripts/rename_levels.py` (idempotent data transform)

**Interfaces:** none.
- [ ] **Step 1:** Add failing assertions: `allCampaignCoinsReachable`, `allCampaignParsMatchOptimum`, `doorsUsedInLevels071073089`, `levelNamesAreUniqueAndThematic`, `noDuplicateEntityIds`.
- [ ] **Step 2:** Run the audit; expect FAIL on the known coin/par/door/name/Gate violations.
- [ ] **Step 3:** Relocate each unreachable coin to a cell on a winning path within par (preserve coin count); set L050 par=5 and L085 par=8; rework L071/L073/L089 so a door gates the target on a winning path; rename all levels with unique world/mechanic-themed names; do not resize L093–L100.
- [ ] **Step 4:** Re-run audit and full `testDebugUnitTest`; expect PASS (100/100 solvable, opt==par, coins reachable, doors used).
- [ ] **Step 5:** Commit: `fix: correct campaign level data and make the audit real`.

### Task 5: Complete test coverage and remove no-op tests

**Files:** test sources under `app/src/test`; delete/merge `ShowcaseDebugTest.kt`, `ElementMatchTest.kt`, `SolutionDumpTest.kt`; add `LevelRepositoryLoadTest.kt`, `ElementInteractionTest.kt`

**Interfaces:** none.
- [ ] **Step 1:** Add the remaining tests: magnet pull itself, wind up/left + stacking, bounce→hole/portal, two-ball switch holder, fragile solver dedup, blind/hidden backing flags, multi-ball convergence, validator rules, experimental fixture levels loading through `LevelRepository`.
- [ ] **Step 2:** Run targeted tests; expect FAIL where seams are missing.
- [ ] **Step 3:** Add seams/fixtures and make all assertions real; remove print-only tests; rename “thirty level files” test.
- [ ] **Step 4:** Run full `testDebugUnitTest`; expect PASS.
- [ ] **Step 5:** Commit: `test: cover element interactions and remove no-op audits`.

### Task 6: Docs, world model and player-facing copy

**Files:**
- Create: `scripts/generate_level_docs.py` (emit `docs/levels/world_*.md` from assets)
- Modify: `docs/LEVEL_DESIGN_GUIDE.md`, `docs/WORLD_ELEMENT_REQUIREMENTS.md`, `docs/SPEC_10_LEVELS_PER_WORLD.md`, `app/src/main/res/values*/strings.xml`
- Test: docs parity script + `StringResourceParityTest`

**Interfaces:** none.
- [ ] **Step 1:** Write the generator and a parity check that fails when docs and assets disagree.
- [ ] **Step 2:** Regenerate the 10 `docs/levels/world_*.md` files from shipped assets (size/par/optimum/mechanics/name).
- [ ] **Step 3:** Rewrite the design guide to 10×10 worlds, exact element behavior, asset-derived difficulty table and shipped worked examples; update the world-element spec status/gap matrix (P/M/wind explicitly experimental, neutral-ball world corrected); remove stale secret-level/20×5 references.
- [ ] **Step 4:** Correct strings: MIRROR “balls flip”, ice one turn, magnet every ball to nearest magnet, portal ends at exit. Add only keys needed; all three locales.
- [ ] **Step 5:** Run docs parity, parity test, `ktlintCheck`, `lintRelease`; commit: `docs: regenerate level docs and correct mechanics copy`.

### Task 7: Device verification and final review

**Files:** no product source expected; artifacts under `build/ui-verification/mechanics/<run-id>/`.

- [ ] **Step 1:** Run all five gates; record exit codes/test count.
- [ ] **Step 2:** Discover device id via `adb devices -l`; install fresh debug APK; verify campaign entry, MIRROR challenge, MAX_TURNS challenge, undo gating, coin collection, a bounce level and a door level; capture screenshots/logcat.
- [ ] **Step 3:** Run the level audit independently and record 100/100 solvable/opt==par/coins/doors result.
- [ ] **Step 4:** Dispatch one final whole-branch review; fix or park any Critical/Important finding.
- [ ] **Step 5:** Report PASS/FAIL/UNVERIFIED per gate with artifact paths and native-review note for any new copy.
