# TURN Mechanics & Level Remediation — Design

- **Status:** APPROVED by user on 2026-11-29
- **Date:** 2026-11-29
- **Branch:** `development/1.0.7` (HEAD `ec209b1` at the docs review); implementation work is local until approved
- **Trigger:** deep mechanics/level review found ~40 issues across engine, level data, tests and docs

## Intent and why

The campaign is structurally clean (100/100 solvable), but the engine/solver disagree on failure, the MIRROR and LIMITED TURNS challenges can be lost on level load, several element interactions are wrong, fifteen levels have a coin that no winning run can collect (the earlier draft said eight; expanded by the 2026-11-29 engine audit), two pars are inflated, only one of ten door levels actually requires a door (L078), the audit suite asserts nothing, and the design docs describe a different game. The goal is a correct, trustworthy mechanics layer and a level set whose data, tests and docs agree.

> **Docs-review note (2026-11-29):** `docs/LEVEL_DESIGN_GUIDE.md` and
> `docs/levels/world_*.md` were regenerated, `WORLD_ELEMENT_REQUIREMENTS.md`
> was reconciled, and the level-data scope was expanded to 15 broken-coin
> levels. See `docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md`
> and `docs/2026-11-29-todo.md`. The code-level scope in this design is unchanged.

## What "fix everything" means here

**In scope (approach A):**
- All code defects in the solver, engine, ViewModel wiring, parser, validator, solver and controller actions.
- All shipped-level data defects: unreachable coins, inflated pars, door-unreachable levels, generic level names.
- All test gaps: assert real behavior, unskip level 001, add element/interaction coverage, test LevelRepository and validator rules.
- All docs drift: regenerate `docs/levels/*` from assets, rewrite the design guide's world model/difficulty table/element behavior, update the world-element spec and player-facing strings.
- Quarantine portals, magnets and wind as **experimental, not in campaign**: keep the engine/renderer, fix their latent interaction bugs, add fixture-asset tests, and mark them explicitly unshipped in docs. Do not add them to the generator, editor palette, or campaign.

**Out of scope / explicitly accepted:**
- No new campaign levels or difficulty redesign solely to satisfy a stale board-size spec; the spec is corrected to shipped reality instead.
- No subjective rework of duplicate early layouts (teaching repetition is accepted); only record it.
- No new mechanics, dependencies, art assets, or routes.
- No push/merge/tag/deploy/console action.

## Approaches considered

- **A — Defect remediation + quarantine (chosen):** fix engine/data/tests/docs, leave P/M/wind unshipped but corrected and documented. Smallest player-facing change; closes every demonstrated defect.
- **B — Content expansion:** also add portal/magnet/wind levels, editor tools and generator support. Rejected for this round: new content design/difficulty work, not a defect fix.
- **C — Freeze content:** code/tests/docs only, leave coins/pars/doors untouched. Rejected: leaves known player-facing defects.

## Builder-check decisions (my calls)

- **Portal:** keep the existing **end-of-path at the exit** behavior; fix the guide/strings to match and add a loop-guard test. No physics redesign.
- **Coins on lethal moves:** record traversed coins in `GameState.collectedCoins` (for display/perfect-run) but credit lifetime coins only on a campaign win, as today. No new credit path.
- **MAX_TURNS cap:** decouple from `maxMoves`: cap = solver-optimal + 2, matching the challenge copy; `maxMoves` remains the par/star target. Update tests and copy accordingly.
- **Reachability definition:** a coin or door counts as used if it appears on **at least one winning path within the declared par** (bounded solver search); not necessarily the optimal path. Applied to campaign levels and editor saves; experimental fixtures are exempt.
- **Unreachable coins:** relocate them within the same level to preserve per-level coin totals/perfect-run math; do not delete coins.
- **Net-zero pre-move:** record coin/hit/trajectory effects when the ball moves before gravity returns it, but **do not** increment moveCount or consume a turn (a turn is a rotation). Solver state keys include the resulting effect fields.
- **FRAGILE window:** cumulative across the run, each hard wall/door/boundary impact counts once, shatter at two total; document this and test it. No rebalance.
- **Strict parsing:** shipped/editor/imported levels throw on unknown colors/types, duplicate IDs, bad bounds or dimensions; `LevelRepository` surfaces a visible load error instead of silently dropping. Corrupted already-persisted custom levels are skipped with a user-visible note, not a crash. Audit test fails CI if any shipped asset is invalid.
- **Start-solved:** normalize engine state to WON at 0 moves and show the solved state; do **not** auto-record campaign progress on load. Validator rejects trivial campaign levels, so this is a custom-level edge case.
- **Process-death precedence:** persisted `GameState` challenge flags win for a restored run; screen challenges are re-derived only for a fresh level. `maxTurns` is persisted in the pending-game snapshot and restored with the run.
- **Special-tile reachability:** solver-based check on campaign/editor levels: each door/portal/switch (and wind/magnet when present) must be traversed or gating on at least one winning path; experimental fixture tests bypass this rule.
- **Door rework:** limit to L071/L073/L089; move each door onto a solvable path so it gates the target. Do not relocate the mechanic to other levels.

## Design details

### 1. Solver and challenge wiring (release blockers)

- `LevelSolver.solve` must reject nodes whose `status == FAILED` before `isSolved`; `GameEngine.isSolved` gates on `status == PLAYING || WON`.
- Move challenge flags into ViewModel state: `mirror`, `fragile`, `allowUndo`, active challenge/par; `loadLevel` applies **all** of them (not just fragile) and does not reset a separately-armed turn limit. `setMirror` uses identity-preserving updates when unchanged.
- `MAX_TURNS` arming is independent of unchanged UI keys; `loadLevel` accepts/derives the limit.
- Enforce `allowUndo` inside the `Undo` action, not only the button's `enabled`.
- A start-solved or no-op-solved state transitions to WON with 0 moves.

### 2. Element physics correctness

- **Bounce:** enter rebound Phase 3 only when the active leg's terminal blocker is WALL/DOOR/BOUNDARY; ball-to-ball stops are soft.
- **FRAGILE:** `BallPath` carries an impact count (not a boolean), so two wall/rebound impacts in one rotation count twice; multi-step settle semantics documented and tested.
- **Coins/trajectories:** derive both only from `safeMovements`; collect coin cells before the hole-death branch so passed coins are credited even if the ball dies.
- **Magnet/wind:** use one adjusted occupancy model for magnet resolution, wind pre-moves, `isPassable`, portals and claimed destinations; record a movement when the final cell differs from the pre-effect cell, even if net displacement is zero.
- **Portal:** resolve exits against post-step occupancy; continue the slide from the exit with a loop guard (or explicitly document end-of-path and align copy); preserve portal waypoints in `compressTrajectory`.
- **isStuck (MIRROR):** evaluate the same mirror+re-settle pipeline as `rotate`.
- **Dead preview API:** delete `previewRotation`/`previewAllDestinations`/`ballDestination` and tests, or delegate to the full-path preview; no divergent prediction path.
- **ControlButton:** status/availability guard inside the action as well as the modifier.

### 3. Parser/validator hardening

- Unknown colors/object types throw `LevelParseException` instead of silently becoming NEUTRAL/dropped; validate row/column bounds and declared dimensions; reject duplicate entity IDs.
- Validator adds: target on hole, start gravity-settled, ball/target color match, `optimalMoves <= maxMoves`, board dimensions vs grid, and target reachability for special tiles (door/portal/switch/wind/magnet) where applicable.
- `LevelAssetsTest` calls the validator once and asserts `optimal == par`, every coin reachable, and no duplicate IDs; remove the `level_001` skip.
- Experimental P/M/wind fixture assets are tested through `LevelRepository → toGameState → settle`; they do not count as campaign levels.

### 4. Level data fixes

- Relocate or remove the eight unreachable coins (L012, L016, L017, L057, L059, L081, L085, L090), re-running the level audit.
- Fix L050 par 7→solver optimum (5) and L085 10→8, then assert opt==par across all 100.
- Rework L071, L073 and L089 so a door is on at least one solvable path (or remove the door and move the mechanic to a level where it gates the target).
- Replace generic `Level NNN` names with world/mechanic-themed names, data-only (IDs unchanged).
- Do not resize L093–L100; correct `WORLD_ELEMENT_REQUIREMENTS.md` to shipped sizes and record the accepted deviation.
- Keep duplicate early layouts; note them as accepted teaching repetition.

### 5. Tests

- Convert `LevelAuditTest`/`EndlessAuditTest` counters to assertions; remove/merge print-only `ShowcaseDebugTest`/`ElementMatchTest`/`SolutionDumpTest` or turn them into assertions.
- Add tests for: magnet pull itself, wind up/left + magnet/wind stacking, bounce→hole/portal/ball, coin before hole, cancelled movements, FRAGILE impact count, portal occupancy/post-step, switch-holder two-ball puzzle, two-ball convergence, NO_UNDO action, start-solved win, MIRROR load wiring, MAX_TURNS reload, LevelRepository malformed assets, validator rules, and the experimental fixture levels.
- Keep `LevelAssetsTest` as the data gate: at least 100 assets, unique IDs, no generic names, coins reachable, opt==par, no skip.

### 6. Docs and copy

- Regenerate `docs/levels/world_*.md` from the 100 assets (script + parity test), including size/par/optimum/mechanics.
- Rewrite `LEVEL_DESIGN_GUIDE.md`: 10 worlds × 10 levels; element behavior exactly as engine (ice one turn, magnet per-ball nearest, portal end-of-path, MIRROR balls-only); difficulty table from assets; worked examples from shipped levels.
- Update `WORLD_ELEMENT_REQUIREMENTS.md`: status “partially implemented”, P/M/wind marked experimental/unshipped, gap matrix from assets, neutral-ball world corrected, size claims corrected.
- Update strings: MIRROR “balls flip”, ice one-turn, magnet every ball, portal exit behavior.
- Remove stale secret-level and 20×5 references.

## Verification plan

1. TDD for each engine/wiring fix (failing test first, then implementation).
2. `./gradlew :app:ktlintCheck :app:detekt assembleDebug testDebugUnitTest :app:lintRelease --no-daemon` → exit 0.
3. Level audit gate: 100/100 solvable, `optimal == par`, all coins reachable, doors used where present, validator clean.
4. Device smoke on explicit SM-X115 id: campaign level entry, MIRROR challenge, MAX_TURNS challenge, undo gating, coin collection, a bounce level, and a door level; capture screenshots/logcat.
5. Docs parity script/test; no hardcoded UI literals; locale en/es/de.
6. Final whole-branch review and delivery report with PASS/FAIL/UNVERIFIED.

## Risks

- Level data edits can change solvability/par; every change must go through the audit gate.
- Parser strictness may reject existing custom/community levels; migration note required.
- Challenge wiring changes affect persisted/restored games; process-death tests must cover flags.
- Engine fixes (bounce/FRAGILE/coins) can change replay visuals; screenshot/regression tests required.
- Docs regeneration is large; generate from assets, do not hand-edit 10 files.
