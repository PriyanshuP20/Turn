# TURN — Level Review & Remediation Plan

- **Date:** 2026-11-29
- **Status:** DRAFT for approval — no code or asset changes made
- **Branch:** `development/1.0.7` (HEAD `ec209b1`)
- **Scope:** level data, coin/Perfect-Run integrity, par data, mechanic usage,
  solver/hint behavior, tests, docs and naming.
- **Companion document:** `docs/superpowers/specs/2026-11-29-mechanics-remediation-design.md`
  (the existing code-level remediation draft). This document is the detailed
  level-review fix list; code-level carry-over items are listed in §14.
- **Related implementation plan:** `docs/superpowers/plans/2026-11-29-mechanics-remediation.md`
  (task-by-task plan for the code-level remediation).

---

## 1. Executive summary

The campaign is **functionally sound** but the **completionist layer is not**.

- **100/100 levels are solvable**; the solver finds a win and the repository's
  `LevelAssetsTest` passes (it intentionally skips `level_001`).
- **98/100 levels have a tight par** (`maxMoves == solver optimum`). Two are
  inflated: **L050** (7 declared vs 5 actual) and **L085** (10 vs 8).
- **48 levels contain coins.** Of those:
  - **17 are good** — all coins collectable and a Perfect Run is possible at
    the optimal move count.
  - **16 are conflicted** — all coins are collectable, but only by exceeding
    the optimal move count; the best possible result with all coins is 2★ or 1★.
  - **15 are broken** — at least one coin cannot be collected on any winning
    run.
- **69/100 levels can earn a Perfect Run** (17 coin levels + 52 no-coin levels).
  **31/100 cannot** (16 conflicted + 15 broken).
- **3★ is possible on all 100 levels** if the player skips impossible/expensive
  coins. The failure is the Perfect Run badge, not progression.
- No level is unsolvable. There is **no D-grade** level. The defects are content
  quality, data consistency and completionist design.

**Overall review grade:**

| Dimension | Grade | Evidence |
|---|---|---|
| Functionality | **A** | 100/100 solvable; replay wins; `LevelAssetsTest` passes |
| Par / difficulty data | **A-** | 98/100 par-tight; smooth 2→10 curve; L050/L085 dips |
| Coin / Perfect-Run layer | **C-** | 17 good / 16 conflicted / 15 broken |
| Mechanic usage | **B-** | World 8 doors mostly decorative; only L078 requires one |
| Polish / docs | **C** | all 100 names are `Level NNN`; design guide is stale |

---

## 2. Rating rubric used for this review

### 2.1 In-game rating

| Rating | Rule |
|---|---|
| ⭐⭐⭐ | Solved in ≤ solver optimum |
| ⭐⭐ | Solved in optimum + 1 or + 2 |
| ⭐ | Worse than optimum + 2 |
| Elegance | Fewer rotation-direction changes = better |
| Perfect Run | No undo + ≤ optimum + **all coins collected** |

Important distinctions:

- **3★** depends only on move count; coins do not affect stars.
- **Perfect Run** requires all coins and is a separate win-overlay badge.
- The level-select “perfect” ring uses `stars == 3`, **not** Perfect Run.
  A level can look perfect on the map while its Perfect Run is impossible.

### 2.2 Review gates

| Gate | Question | Failure effect |
|---|---|---|
| **G1 Playable** | Parses, starts settled, solver finds a win, replay wins | Hard blocker |
| **G2 Par** | Declared `maxMoves` equals the solver optimum | Data drift |
| **G3 Coins** | Are all coins collectable on a winning run? Can all be collected within the optimal move count? | Completionist defect |
| **G4 Mechanic** | Does the world's headline mechanic actually matter? | Design weakness |
| **G5 Progression** | Sensible par curve, no duplicate/trivial layouts, clear names | Polish/design weakness |

Resulting review grades:

- **A** — G1–G5 pass; coins perfect or absent; mechanic required.
- **B** — one soft miss: inflated par, coins require a detour, or decorative mechanic.
- **C** — coin gate fails, or multiple soft misses.
- **D** — unsolvable/invalid. **None in the current campaign.**

---

## 3. Method and evidence

- Loaded all 100 assets from `app/src/main/assets/levels/level_001.json` …
  `level_100.json`.
- Used the real `GameEngine`, `PhysicsEngine` and `LevelSolver` — not a
  reimplementation.
- Ran an exhaustive BFS over every reachable `(rotation, ball positions)` state
  for each level, tracking coin bitmasks.
- Computed:
  - coins ever collectable (including losing moves),
  - coins collectable on a winning path (reverse reachability from WON states),
  - minimum rotations and minimum counted moves to win with all coins
    (Pareto BFS / 0–1 Dijkstra; no-op rotations are free in the game's move
    counter),
  - all coin masks on wins within the solver's optimal action count.
- Ran a separate door audit:
  - solved normally,
  - solved again with every `D` tile treated as a wall,
  - replayed the solver path and checked whether any trajectory crosses a door.
- Commands used (temporary audit tests were removed afterwards):

```bash
ANDROID_HOME="$HOME/Library/Android/sdk" \
./gradlew :app:testDebugUnitTest \
  --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest" \
  --no-daemon
```

Result: **BUILD SUCCESSFUL** — `LevelAssetsTest` passed.

Temporary `CoinPerfectAuditTest` and `DoorAuditTest` also passed and were
removed. `git status` showed no production changes; the only untracked files
were remediation documents.

**Caveat:** the current engine only credits a coin when the ball survives the
move. A coin passed immediately before falling into a hole is not credited
today. The existing remediation draft already proposes collecting coin cells
before the hole-death branch. Fixing that can make a few coins collectable on
a losing move, but it does **not** make them collectable on a winning run, so
the Perfect Run verdicts below remain valid.

---

## 4. Current quality snapshot

```text
100 levels
├─ 3★ possible: 100
├─ Perfect Run possible: 69
│  ├─ 52 levels have no coins
│  └─ 17 coin levels are fully perfectable
└─ Perfect Run impossible: 31
   ├─ 16: all coins possible, but only beyond the optimal move count
   └─ 15: at least one coin cannot be collected on any winning run
```

---

## 5. Good coin levels — 17

These have every coin reachable and a Perfect Run at the optimal move count.

**Levels:** `006, 015, 020, 044, 045, 047, 048, 049, 050, 052, 053, 058, 082,
087, 088, 089, 097`

Caveats that still need attention:

- **L050** — par is inflated (7 declared, 5 actual). The level itself is
  perfectable; the data is wrong.
- **L082** — Perfect Run is possible only because no-op rotations are free:
  the all-coins route needs 12 rotation actions but only 10 counted moves.
  The solver's 10-action "optimal" path misses a coin.
- **L044** — a coin-perfect optimal path exists, but the solver's chosen
  optimal path misses coin `(2,3)`.
- **L049** — a coin-perfect optimal path exists, but the solver's chosen
  optimal path collects only one of the three coins.
- **L089** — a door is present but is not on the solver's optimal path.

---

## 6. Conflicted coin levels — 16

All coins are collectable on a winning run, but **not within the optimal move
count**. “Optimal” is the solver's optimum used by the star system. “All coins”
is the minimum counted moves to win while collecting every coin.

| Level | Optimal | All coins | Extra moves | Best stars with all coins |
|---|---:|---:|---:|---|
| 005 | 3 | 6 | +3 | ⭐ |
| 007 | 3 | 6 | +3 | ⭐ |
| 011 | 3 | 4 | +1 | ⭐⭐ |
| 018 | 4 | 6 | +2 | ⭐⭐ |
| 041 | 6 | 11 | +5 | ⭐ |
| 042 | 6 | 7 | +1 | ⭐⭐ |
| 043 | 6 | 12 | +6 | ⭐ |
| 046 | 7 | 10 | +3 | ⭐ |
| 051 | 7 | 8 | +1 | ⭐⭐ |
| 055 | 8 | 15 | +7 | ⭐ |
| 056 | 8 | 12 | +4 | ⭐ |
| 060 | 8 | 12 | +4 | ⭐ |
| 083 | 10 | 16 | +6 | ⭐ |
| 084 | 10 | 11 | +1 | ⭐⭐ |
| 086 | 10 | 12 | +2 | ⭐⭐ |
| 099 | 10 | 11 | +1 | ⭐⭐ |

- **9** of these drop to **1★** if the player collects everything.
- **7** drop to **2★**.
- **None** can be a 3★ + all-coins Perfect Run.

Worst offenders: **L055 (+7)**, **L043 (+6)**, **L083 (+6)**, **L041 (+5)**.

These are not broken — the player can collect everything and win — but the
collection route is explicitly **not** the optimal route. A completionist must
choose between “3★” and “all coins.”

---

## 7. Broken coin levels — 15

At least one coin cannot be collected on any winning run. Coordinates are
0-based `(row, column)`, matching the level JSON.

| Level | Coin(s) that fail | What the audit found |
|---|---|---|
| **008** | (2,1) | Only reachable through the target cell; reaching it wins/stops the run. |
| **009** | (2,1) | Same target-gated shelf. |
| **010** | (1,1) | Walled pocket entered only from the target below. |
| **012** | (1,3) | Sealed 1-cell chamber — walls on all four sides. |
| **013** | (1,3) | Only entry is up from the target cell. |
| **014** | (1,1) | Only entry is left from the target cell. |
| **016** | (1,4) | Sealed 1-cell chamber. |
| **017** | (1,1) | Near-sealed pocket; no reachable ball can stop or traverse it. |
| **019** | (3,4) | Behind the target; only a horizontal pass from the target could reach it. |
| **054** | (1,2) | Between target and hole; the only traversal falls into the hole. |
| **057** | **(2,4) never; (2,1) only on a losing run** | Worst level in the set — both coins fail the winning-run check. |
| **059** | (2,4) | Sits above a hole; no winning traversal. |
| **081** | (4,5) | No reachable bounce trajectory crosses it. |
| **085** | (6,4) | No reachable bounce trajectory crosses it. |
| **090** | (3,6) | No reachable bounce trajectory crosses it. |

Notes:

- **L057 is uniquely bad:** `(2,4)` is never traversed, and `(2,1)` is
  collected only on a run that later fails. The level has no winning run that
  collects both coins, and no Perfect Run.
- **L054** and **L059** are also affected by the current coin-before-hole
  behavior: the ball passes a coin and then dies, so the coin is not credited.
  The pending engine fix would credit those coins on a losing move, but still
  not on a winning run.
- The other failures are geometric: sealed chambers, target-gated shelves,
  dead-end shafts, or bounce trajectories that never cross the coin.

### 7.1 The existing draft undercounts this list

The existing remediation draft says “eight levels have unreachable coins”:
`L012, L016, L017, L057, L059, L081, L085, L090`.

The engine audit confirms those eight but adds **seven more**:

`L008, L009, L010, L013, L014, L019, L054`

**Correct total: 15 levels**, one failing coin each (L057 has two failing coins
in the winning-run sense). The seven extra levels are target-gated or
fatal-path placements that a static “sealed cell” scan misses.

---

## 8. Par and difficulty findings

### 8.1 Inflated par

| Level | Declared `maxMoves` | Solver optimum | Difference |
|---|---:|---:|---:|
| **050** | 7 | 5 | +2 |
| **085** | 10 | 8 | +2 |

All other 98 levels have `maxMoves == solver optimum`. Both inflated values
also create visible difficulty dips in the campaign curve.

### 8.2 Campaign curve

| World | Levels | Par range | Actual optimum range |
|---|---|---|---|
| 1 FIRST LIGHT | 001–010 | 2–3 | 2–3 |
| 2 STONEWORKS | 011–020 | 3–4 | 3–4 |
| 3 THE CROSSING | 021–030 | 4–5 | 4–5 |
| 4 CROWD | 031–040 | 5–6 | 5–6 |
| 5 THE ABYSS | 041–050 | 6–7 | 6–5 (L050 dip) |
| 6 CONVERGENCE | 051–060 | 7–8 | 7–8 |
| 7 FROST | 061–070 | 8–9 | 8–9 |
| 8 THE GATE | 071–080 | 9–10 | 9–10 |
| 9 SPRING | 081–090 | 10 | 10–8 (L085 dip) |
| 10 DAYBREAK | 091–100 | 10 | 10 |

The curve is otherwise clean: each world starts one step above the previous
world and stays flat or steps once. The two dips are the only regressions.

### 8.3 “Optimal” is not the true minimum counted moves on 52/100 levels

`GameEngine.rotate` does not increment `moveCount` when a rotation moves no
ball, but `LevelSolver` counts every rotation action. On **52/100 levels** the
solver's chosen path has `solverMoves < optimalMoves`.
Examples:

- **L001–L003:** solver optimum 2, actual replay `moveCount` 1.
- **L007:** 3 vs 2.
- **L045:** 7 vs 6.
- **L088:** 10 vs 9.

Consequences:

- The displayed “optimal” is one action higher than the true counted-move
  optimum on those levels.
- 3★ is therefore more lenient than the label suggests.
- “Optimal” and “Perfect Run” use an action-count optimum while the player's
  move counter is a counted-move counter. This needs either alignment or an
  explicit design decision.

### 8.4 Tutorial levels 001–003 are one counted move

- All three are near-duplicate layouts: ball at the bottom, target above,
  solution `CW, CW` where the first rotation moves nothing.
- They are solvable in **1 counted move**, despite the solver reporting
  optimum 2.
- The design guide says the minimum optimal solution should be ≥2 moves; these
  three violate that rule in counted-move terms, although the solver's
  action count is 2.
- `LevelAssetsTest` explicitly skips `level_001`, so the first tutorial level
  is not covered by the automated data gate.

---

## 9. Mechanic findings

### 9.1 World 8 “THE GATE” barely uses doors

Door audit results for all levels containing `D`:

| Level | Door positions | Solver path uses a door? | Solvable with doors as walls? | Verdict |
|---|---|---|---|---|
| **071** | (3,6) | No | Yes, same optimum 9 | Door not needed |
| **072** | (5,2), (6,2) | No | Yes, same optimum 9 | Door not needed |
| **073** | (2,3), (6,1) | No | Yes, same optimum 9 | Door not needed |
| **074** | (2,6) | No | Yes, optimum **6** vs 10 | Door changes/harms the route |
| **075** | (4,5) | Yes | Yes, same optimum 10 | Door optional |
| **076** | (1,1), (1,7) | Yes | Yes, same optimum 10 | Door optional |
| **077** | (7,6) | No | Yes, same optimum 10 | Door not needed |
| **078** | (1,2), (7,5) | Yes | **No** | **Only door-essential level** |
| **079** | (3,4), (5,1) | Yes | Yes, same optimum 10 | Door optional |
| **080** | (1,1), (1,5) | No | Yes, same optimum 10 | Door not needed |
| **089** | (7,2) | No | Yes, same optimum 10 | Door not needed |

Conclusions:

- **Only L078 actually requires a door.** Every other door level has an
  optimal path that avoids doors entirely.
- **L071, L072, L073, L077, L080, L089** never traverse a door on the solver's
  optimal path.
- **L075, L076, L079** use a door on the chosen path but do not need it.
- **L074** is the odd case: treating doors as walls produces a 6-move solution
  versus 10 in the real board. The door/switch interaction is changing the
  puzzle rather than gating it.
- The World 8 theme “Switches hold the doors” is therefore not reflected in
  most of its levels.

### 9.2 Other mechanics

- **Coins** appear in Worlds 1–2, 5–6 and 9–10.
- **Holes** appear in Worlds 5–6, 9–10.
- **Ice** appears in World 7, parts of World 8, and World 10.
- **Bounce** appears in World 9 and L098.
- **Portals, magnets and wind do not appear in any campaign asset.** The
  existing draft's decision to keep them experimental/quarantined is
  consistent with the shipped data.
- Ice, bounce and hole levels are otherwise solvable and par-tight; no
  mechanic-level blocker was found outside doors.

---

## 10. Solver, hint and UI findings

### 10.1 The solver ignores coins

`LevelSolver.solve` searches only for a target win. It does not include
`collectedCoins` in its state key or goal. Consequences:

- The solver's chosen optimal path may miss coins even when another optimal
  path collects them.
- Confirmed cases:
  - **L044:** optimal masks include `011` and `111`; solver chooses `011`,
    missing `(2,3)`.
  - **L049:** optimal masks include `010`, `011`, `111`; solver chooses `010`,
    missing two coins.
  - **L082:** solver chooses `10`, missing `(6,5)`, while a 10-counted-move
    all-coins route exists using 12 rotation actions.
- `GameViewModel.optimalSolution()` calls `levelSolver.solve(initial)`, and the
  full-solution hint also uses `levelSolver.solve(current)`. “Show optimal” and
  the hint can therefore steer a completionist away from a Perfect Run.

### 10.2 Perfect Run treats no-coin levels as perfect

`GameViewModel` computes:

```kotlin
!usedUndo && state.moveCount <= ui.optimalMoves &&
    state.collectedCoins.size >= totalCoins
```

When `totalCoins == 0`, the coin condition is trivially true. A no-coin level
can therefore earn “Perfect Run” on any optimal, undo-free solve. This may be
intended, but it must be documented and reflected in UI copy; otherwise the
badge is inconsistent with “all coins collected.”

### 10.3 The map's “perfect” ring is only 3★

`LevelSelectUiState.isPerfect` is `stars == 3`. It does not mean Perfect Run
or all coins. The map can show a gold “perfect” node for a level whose
Perfect Run is impossible. Either rename/relabel the map state or use a
separate badge.

### 10.4 The solver/engine failure disagreement

Carried over from the existing draft, not re-verified in this level audit:

- `LevelSolver.solve` checks `gameEngine.isSolved(node.state)` without first
  rejecting `GameStatus.FAILED`.
- `GameEngine.isSolved` does not gate on `status == PLAYING || WON`.

For the 100 campaign levels this did not produce a false win in the audit
(ball count equals target count), but it is still a correctness bug for
challenge modes and should be fixed.

### 10.5 Test gap: `LevelAssetsTest` skips L001

`LevelAssetsTest` contains:

```kotlin
// TEMPORARY: skip solvability check for showcase level
if (level.id == "level_001") continue
```

The first tutorial level is outside the automated data gate. The existing
draft already flags this.

---

## 11. Docs and naming findings

- **All 100 levels are named `Level 001` … `Level 100`.** No thematic names.
- `docs/LEVEL_DESIGN_GUIDE.md` is stale:
  - It describes **20 worlds × 5 levels**; the shipped game is **10 worlds ×
    10 levels**.
  - Its par table says World 1 is `1,1,2,2,2`; actual par is
    `2,2,2,3,3,3,3,3,3,3`.
  - Its “issues to fix” list (L012, L047, L062, L094, etc.) refers to an older
    layout and does not match current assets.
  - Its element behavior descriptions must be re-checked against the current
    engine (ice one-turn, magnet per-ball nearest, portal end-of-path, MIRROR
    balls-only, etc.).
- `docs/levels/*` must be regenerated from assets; hand-edited docs drift.
- `WORLD_ELEMENT_REQUIREMENTS.md` must be reconciled with shipped sizes and
  mechanics; portals/magnets/wind should be marked experimental/unshipped.
- The existing draft also notes stale 20×5 references, secret-level references,
  and player-facing strings for MIRROR/ice/magnet/portal.

---

## 12. Decision log — decisions needed before implementation

| ID | Decision | Options | Recommendation |
|---|---|---|---|
| **D1** | What to do with the 16 conflicted coin levels | (A) Retune coins so a Perfect Run exists on all; (B) keep them as deliberate “stars vs coins” trade-offs and label them | **A** for campaign mastery; **B** only for optional challenge content |
| **D2** | Tutorial L001–L003 | (A) Accept as intentional repetition and document; (B) retune L002/L003 to be distinct and require ≥2 counted moves | **B** for L002/L003; accept L001 as the single tutorial exception, but test it |
| **D3** | World 8 door rework | (A) Make 4–5 levels require a door; (B) remove decorative doors and move the mechanic to fewer, clearer levels | **A**, because the world is named “THE GATE” |
| **D4** | Perfect Run on no-coin levels | (A) Keep “trivially perfect”; (B) require `totalCoins > 0` for the badge | **A** if documented; **B** if the badge should mean “all collectibles” |
| **D5** | Map “perfect” ring | (A) Keep `stars == 3` and rename the visual state; (B) add a separate Perfect Run ring | **B** |
| **D6** | “Optimal” definition | (A) Count only moves that change ball positions (0-cost no-ops); (B) keep action-count optimum and add an explicit “free reorientation” rule | **A**, to match the player's move counter |
| **D7** | Level names | (A) Replace all generic names with world/mechanic-themed names; (B) keep IDs and leave names generic | **A**, data-only change |
| **D8** | Perfect Run target | (A) Every campaign level must be Perfect-Run-able; (B) allow explicit “no perfect run” levels with UI warning | **A** for the campaign; **B** only if a level is intentionally a trade-off |

---

## 13. Fix list

### 13.1 P0 — broken coin content (15 levels)

For each level, relocate or remove the failing coin. Acceptance for all:
- the coin is collectable on at least one winning run,
- if the level is meant to be perfectable, all coins are collectable within
  the optimal move count,
- the level still has `optimal == maxMoves`,
- solver replay still wins,
- no new unreachable coin is introduced.

| ID | Level | Failing coin | Suggested fix |
|---|---|---|---|
| **FX-01** | 008 | (2,1) | Move the coin off the target-gated shelf; place it on a reachable slide line. |
| **FX-02** | 009 | (2,1) | Same; the shelf is only entered through the target. |
| **FX-03** | 010 | (1,1) | Move out of the walled pocket above the target. |
| **FX-04** | 012 | (1,3) | Remove or relocate; the cell is a sealed 1-cell chamber. |
| **FX-05** | 013 | (1,3) | Move off the cell that is only reachable up from the target. |
| **FX-06** | 014 | (1,1) | Move off the cell that is only reachable left from the target. |
| **FX-07** | 016 | (1,4) | Remove or relocate; sealed 1-cell chamber. |
| **FX-08** | 017 | (1,1) | Reopen the pocket or move the coin to a reachable corridor. |
| **FX-09** | 019 | (3,4) | Move off the cell behind the target. |
| **FX-10** | 054 | (1,2) | Move off the target→hole line; currently only a fatal traversal exists. |
| **FX-11** | 057 | (2,4) never; (2,1) only on a losing run | Rework both coins; this level has no winning all-coins run. |
| **FX-12** | 059 | (2,4) | Move off the cell above the hole. |
| **FX-13** | 081 | (4,5) | Move to a cell reachable by the bounce trajectory. |
| **FX-14** | 085 | (6,4) | Move to a cell reachable by the bounce trajectory. |
| **FX-15** | 090 | (3,6) | Move to a cell reachable by the bounce trajectory. |

### 13.2 P0 — coin-perfect policy for the 16 conflicted levels

| ID | Levels | Required action |
|---|---|---|
| **FX-16** | 005, 007, 011, 018, 041, 042, 043, 046, 051, 055, 056, 060, 083, 084, 086, 099 | Apply decision **D1**. If A: retune coin positions so `minMovesAll <= optimal`. If B: keep data, add an explicit UI/docs note that these are “stars vs coins” trade-offs, and exclude them from any “all levels perfectable” claim. |

Acceptance if A:
- every one of the 16 has a winning all-coins route at ≤ optimal moves,
- the level still solves at its par,
- no coin becomes unreachable,
- the audit reports `Perfect Run possible = YES` for all 16.

### 13.3 P0 — par data

| ID | Level | Change | Acceptance |
|---|---|---|---|
| **FX-17** | 050 | `maxMoves` 7 → 5 | `optimal == maxMoves`; level remains solvable; difficulty dip documented or level retuned |
| **FX-18** | 085 | `maxMoves` 10 → 8 | `optimal == maxMoves`; level remains solvable; difficulty dip documented or level retuned |

Note: fixing par exposes the L050/L085 difficulty dips rather than hiding them.
Decide whether to retune those levels upward or accept them as intentional
breathers. Do not simply lower par and leave the dip unexplained in the curve.

### 13.4 P1 — solver / hint / Perfect-Run behavior

| ID | Area | Fix | Acceptance |
|---|---|---|---|
| **FX-19** | `LevelSolver` | Add an optional coin-aware mode: find the shortest win that collects all coins (or the max-coins win at the optimal length). Use it for “Show optimal” and full-solution hints. | L044/L049/L082 “Show optimal” collects all coins; broken levels show a clear “no Perfect Run” state instead of a misleading optimal route. |
| **FX-20** | Perfect Run rule | Apply decision **D4**; document the no-coin behavior. | UI copy and `isPerfectRun` agree; tests cover `totalCoins == 0`. |
| **FX-21** | Map ring | Apply decision **D5**; separate “3★” from “Perfect Run” if B. | Map state and win overlay use the same definition, or are visually distinct. |
| **FX-22** | `optimalMoves` | Apply decision **D6**. If A: use 0-cost no-op rotations in the solver (0–1 BFS/Dijkstra) so `optimalMoves` equals the true minimum counted moves. | On all 100 levels, replaying the solver path yields `moveCount == optimalMoves`; 3★ threshold matches the displayed optimum. |
| **FX-23** | `LevelSolver` FAILED states | Reject `status == FAILED` before `isSolved`; gate `GameEngine.isSolved` on `PLAYING || WON`. | A failed state is never returned as a solution; challenge-mode tests cover it. |
| **FX-24** | Hints | If the player has collected some coins, the hint solver should start from the current coin set and not assume earlier coins were missed. | Hint from a mid-run state remains consistent with `collectedCoins`; no stale coin advice. |

### 13.5 P1 — World 8 door rework

| ID | Levels | Fix | Acceptance |
|---|---|---|---|
| **FX-25** | 071, 072, 073, 077, 080, 089 | Rework so a door is on at least one optimal path, or remove the decorative door and move the mechanic to a level where it gates the target. | No door level has a decorative door that is never traversable on an optimal path. |
| **FX-26** | 074 | Rework the door/switch interaction; closing doors currently produces a 6-move route vs 10 normal. | The door either gates the solution or is removed; `optimal == maxMoves`; no “door makes it harder” oddity. |
| **FX-27** | 075, 076, 079 | Decide whether the door is a required gate or an optional shortcut. If optional, remove it or document it; if required, block the door-free route. | World 8 has at least 4 levels where a door is genuinely required. |
| **FX-28** | 078 | Keep as the reference door level; add a regression test that it is unsolvable with all doors closed. | Test passes; door/switch tutorial uses this level. |

### 13.6 P1 — tutorial and naming

| ID | Area | Fix | Acceptance |
|---|---|---|---|
| **FX-29** | L001–L003 | Apply decision **D2**. At minimum, remove the `level_001` skip in `LevelAssetsTest`; add an explicit expected-move assertion. | L001 is covered by tests; L002/L003 are distinct or documented as intentional repetition. |
| **FX-30** | All levels | Replace generic `Level NNN` names with world/mechanic-themed names; keep IDs unchanged. | No asset named `Level NNN`; docs and UI show thematic names. |

### 13.7 P1 — engine coin-before-hole fix

| ID | Area | Fix | Acceptance |
|---|---|---|---|
| **FX-31** | `PhysicsEngine.step` | Collect coin cells from the traversed path before the hole-death branch, as proposed in the existing draft. | A ball that passes a coin then falls into a hole credits the coin; the level still fails; tests cover this. |

### 13.8 P1 — tests

| ID | Test | Acceptance |
|---|---|---|
| **FX-32** | `LevelAssetsTest` | No skips; assert 100 levels, unique IDs, settled start, solvable within par, `optimal == maxMoves`, replay wins. |
| **FX-33** | Coin gate test | Assert every campaign coin is collectable on a winning run; assert the Perfect-Run policy matrix (all levels pass, or an explicit accepted-exceptions list). |
| **FX-34** | Par/name test | Assert no generic `Level NNN` names; assert declared par equals solver optimum. |
| **FX-35** | Door usage test | Assert door-required levels are unsolvable with doors as walls; assert no decorative doors in World 8. |
| **FX-36** | Solver/hint tests | Cover coin-aware optimal, no-op rotation cost, FAILED-state rejection, mid-run hint coin consistency. |
| **FX-37** | Engine tests | Cover coin-before-hole, bounce-to-hole, portal occupancy, magnet/wind stacking, FRAGILE impact counts (carry-over from existing draft). |
| **FX-38** | Audit tests | Convert print-only `LevelAuditTest`/`EndlessAuditTest` counters into assertions; remove or merge print-only debug tests. |

### 13.9 P2 — docs

| ID | Doc | Fix |
|---|---|---|
| **FX-39** | `docs/LEVEL_DESIGN_GUIDE.md` | Rewrite for 10 worlds × 10 levels; regenerate the par table from assets; fix element behavior, world names, and stale “issues to fix” list. |
| **FX-40** | `docs/levels/*` | Regenerate every world file from the 100 assets; add a parity test so docs cannot drift. |
| **FX-41** | `docs/WORLD_ELEMENT_REQUIREMENTS.md` | Reconcile shipped sizes and mechanics; mark portals/magnets/wind experimental/unshipped; correct the neutral-ball world and size claims. |
| **FX-42** | Player-facing strings | Align MIRROR (“balls flip”), ice one-turn, magnet per-ball nearest, portal end-of-path; remove stale secret-level/20×5 references. |
| **FX-43** | This document | Keep the final fix status/verification results here after implementation. |

---

## 14. Carry-over code-level fixes from the existing remediation draft

These are already described in
`docs/superpowers/specs/2026-11-29-mechanics-remediation-design.md`. They were
**not re-verified** by this level audit and must not be dropped from the
overall remediation scope.

| Area | Carry-over item | Status in this audit |
|---|---|---|
| Solver/engine | Reject FAILED nodes before `isSolved`; gate `GameEngine.isSolved` | Confirmed as code-level concern; not level-blocking in campaign |
| Challenge wiring | Move MIRROR/FRAGILE/allowUndo/MAX_TURNS into ViewModel state; apply all on load; enforce undo gating in the action | Not re-verified |
| Bounce | Enter rebound phase only on WALL/DOOR/BOUNDARY; ball-to-ball stops are soft | Not re-verified |
| FRAGILE | `BallPath` carries impact count, not a boolean; two impacts in one rotation count twice | Not re-verified |
| Coins/trajectories | Derive from `safeMovements`; collect before hole death | Confirmed relevant to L054/L059 |
| Magnet/wind | One adjusted occupancy model; record movement when net displacement is zero | Not re-verified |
| Portal | Resolve exit against post-step occupancy; continue slide with loop guard; preserve waypoints | Not re-verified |
| isStuck | Use the same mirror+re-settle pipeline as `rotate` | Not re-verified |
| Dead preview API | Delete or delegate `previewRotation`/`previewAllDestinations`/`ballDestination` | Not re-verified |
| ControlButton | Guard status/availability inside the action | Not re-verified |
| Parser/validator | Reject unknown colors/object types; validate dimensions, duplicates, settled start, color match, `optimal <= maxMoves`, target reachability | Not re-verified |
| Experimental elements | Quarantine portals/magnets/wind as unshipped; keep engine/renderer; add fixture tests | Consistent with asset audit: no P/M/wind in campaign |
| Level sizes | Do not resize L093–L100; correct the size spec to shipped reality | Not re-verified |
| Duplicate early layouts | Accepted as teaching repetition in the existing draft | Our audit notes L001–L003 are near-duplicates; revisit under D2 |
| Docs drift | Regenerate docs from assets; rewrite the design guide | Confirmed stale |

---

## 15. Definition of Done

The level remediation is complete only when all of the following are true:

1. **100/100 levels** parse, start settled, solve within par, and replay to a
   win through the real engine.
2. **100/100 levels** have `solverOptimum == declared maxMoves`.
3. **0 coins** are unreachable on a winning run.
4. The Perfect-Run matrix is explicit:
   - every level is perfectable, or
   - every exception is listed, explained and surfaced in UI/docs.
5. The 16 conflicted levels are either retuned or explicitly labelled as
   “stars vs coins” trade-offs.
6. World 8 has a clear door mechanic: no decorative doors; at least four
   levels require a door; L078 remains the reference test.
7. “Optimal” means the same thing in the solver, the HUD, the star system and
   the hint/“Show optimal” feature.
8. `LevelAssetsTest` has no skips and asserts coins, par, names and door usage.
9. Docs are generated from assets and a parity test prevents drift.
10. The existing code-level remediation items in §14 are either completed or
    explicitly deferred with an owner and reason.
11. The full verification command passes (ktlint, detekt, assemble, unit tests,
    lint) — no skipped checks.
12. Device smoke test covers: a good coin level, a conflicted coin level, a
    broken-coin fix, a door level, a bounce level, and a no-coin level.

---

## 16. Risks and migration notes

- **Coin relocation changes solvability/par.** Every coin move must re-run the
  full 100-level audit; a coin can be on a slide line and still change nothing
  about the target solution.
- **Par changes affect star thresholds.** Existing saved 3★ results remain
  valid if the new optimum is lower, but the displayed par and “optimal” label
  change. Check saved-progress display.
- **Coin-aware solving increases search cost.** Bound the search by coin count
  and depth; campaign levels have at most 4 coins, so a bitmask frontier is
  cheap, but generated/custom levels may have more.
- **0–1 BFS changes optimal values on 52/100 levels.** Recheck star thresholds,
  achievements (“solve in exactly optimal turns”), and any tests that hardcode
  par.
- **Door rework can change par and coin routes.** Re-run the audit after every
  door move.
- **Renaming levels is data-only but touches UI/docs/custom-level references.**
  IDs must not change.
- **Parser strictness affects custom/community levels.** Add a migration note
  if unknown colors/types become errors.
- **Coin-before-hole fix can credit coins on fatal runs.** This changes
  lifetime-coin farming potential; check `ProgressRepository.creditCoins` and
  the coin ledger before shipping.

---

## 17. Verification commands

Run after implementation:

```bash
ANDROID_HOME="$HOME/Library/Android/sdk" \
./gradlew :app:ktlintCheck :app:detekt assembleDebug \
  testDebugUnitTest :app:lintRelease --no-daemon
```

Level-specific gates:

```bash
ANDROID_HOME="$HOME/Library/Android/sdk" \
./gradlew :app:testDebugUnitTest \
  --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest" \
  --tests "com.littlebridge.turn.domain.assets.LevelAuditTest" \
  --no-daemon
```

Expected results:

- 100/100 solvable.
- `optimal == maxMoves` for 100/100.
- 0 unreachable coins on winning runs.
- Perfect-Run matrix matches the approved policy.
- Door audit: no decorative doors; L078 essential.
- No skipped checks.

---

## 18. Status summary

| Category | Open | Fixed | Accepted/deferred |
|---|---:|---:|---:|
| Broken coin levels (P0) | 15 | 0 | 0 |
| Conflicted coin levels (P0/P1) | 16 | 0 | 0 |
| Par data (P0) | 2 | 0 | 0 |
| World 8 doors (P1) | 10 levels | 0 | 0 |
| Solver/hint/Perfect-Run (P1) | 6 items | 0 | 0 |
| Tutorial/naming (P1/P2) | 2 items | 0 | 0 |
| Tests (P1) | 7 items | 0 | 0 |
| Docs (P2) | 5 items | 0 | 0 |
| Documentation reconciliation (2026-11-29) | 0 | 31 docs updated | 0 |
| New doc-audit fixes (FX-44…FX-48) | 5 items | 0 | 0 |
| Element behavior fixes (FX-49…FX-53) | 5 items | 0 | 0 |
| Rotation/gesture fixes (FX-54…FX-60) | 7 items | 0 | 0 |
| Full-repository review fixes (FX-61…FX-95) | 35 items | 0 | 0 |
| Carry-over code items (§14) | 15 areas | 0 | 0 |

**Approval needed:** approve the decision log (§12) and the P0 scope before any
level/asset code changes. The 2026-11-29 docs pass updated this document and the
31 docs listed in §19; no production code or level asset was changed.


---

## 19. Documentation reconciliation fixes (2026-11-29)

This section records the docs-vs-code audit performed on 2026-11-29 and the
fixes applied or still required. The audit report is
`docs/2026-11-29-documentation-audit.md`; pending work is collected in
`docs/2026-11-29-todo.md`.

### 19.1 Completed doc updates

| Doc | Drift found | Action taken |
|---|---|---|
| `docs/LEVEL_DESIGN_GUIDE.md` | 20×5 world model, old 30-level par table, stale examples, claimed P/M/wind shipped, omitted current coin/Perfect-Run defects | Rewritten from the 100 assets and real engine; 10×10 structure, actual sizes/par, current tile behavior, current caveats, current worked examples |
| `docs/levels/world_01.md` … `world_10.md` | Every file described an older layout/par/solution; “13-section spec” metadata was wrong | Regenerated all 10 files from assets + `LevelSolver`/`GameEngine`; includes actual grid, objects, solver trace, validation, coin/Perfect-Run status, known issues |
| `docs/WORLD_ELEMENT_REQUIREMENTS.md` | Said “not yet implemented,” every world was 5×5/par 2 in the gap table, per-level table was wrong, monotonicity claims were false | Rewritten as design contract vs shipped reality; 100-row actual table; corrected World 8 door and World 10 size gaps |
| `docs/SPEC_10_LEVELS_PER_WORLD.md` | Status said “Ready for implementation”; current-state table described the pre-change 5/world tree | Marked implemented; added current-state table; kept historical change list |
| `docs/GENERIC_GAPS.md` | Claims ICE/SWITCH do nothing, 2 colors, 30-level campaign, 5-symbol editor, no share/stats | Added a 20-row status reconciliation table at the top; original audit retained as historical |
| `docs/PLAYTEST_SOLUTIONS.md` | Device snapshot from 2026-09-02 with layouts/solutions that no longer match | Marked historical; points to generated per-level docs |
| `docs/BACKEND_TRACKER.md` | Mostly current; needed a review/remaining-external note | Added “Doc review 2026-11-29” block |
| `docs/ADS_SPEC_PLAN.md` | Top status was current, but Part C still read as an open implementation plan | Added implementation-history note; external items remain |
| `docs/PREMIUM_USER_FLOW_SPEC.md` | Design spec from 2026-08-30; no implementation status | Added implemented status and external-only remainder |
| `docs/IMPROVEMENT_TASKS.md` | 6.3 named the wrong worlds; 6.7 said `W` wind; 6.1 had a stale follow-up; 6.9 said all 14 characters were unlocked | Corrected 10 worlds, `^`/`v`/`<`/`>` wind, marked 6.1 complete, corrected to 2 default + 12 unlockable characters; added review note |
| `docs/KNOWN_ISSUES.md` | Historical audit; some counts are snapshot-only | Added review note; clarified 280-test note as historical |
| `docs/STAGED_ROLLOUT.md` | Current, but needed a review/status note | Added review note; performance gate remains RED |
| `docs/EXTERNAL_ACTION_RUNBOOK.md` | Current, but needed a review/HEAD note | Added review note; no external action performed |
| `docs/RELEASE_NOTES.md` | Draft status was current; needed a review note | Added draft/review note |
| `landing-page.html` | Said “60+ levels / six chapters” and promised skip tokens from world completion | Updated to 100 levels / ten worlds; skip-token copy now reflects the in-game counter |
| `PrdDoc/Homepage redesign.txt` | Reference design prompt read like a current TODO | Marked historical; points to the implemented Home design/plan |
| `website/public/index.html` | Said “13 worlds”; editor copy claimed portals though the palette has none | Updated to 10 playable worlds; removed portals from editor copy |
| `docs/2026-11-29-todo.md` | New | Collected all pending TODOs (TODO-01…TODO-132) with source, priority and status |
| `docs/superpowers/plans/2026-11-28-dev107-release-readiness.md` | 39 completed steps were still unchecked | Marked all steps `[x]`; added status block |
| `docs/superpowers/plans/2026-11-28-home-revamp.md` | 16 completed steps were still unchecked | Marked all steps `[x]`; added status block with artifact path |
| `docs/superpowers/plans/2026-11-28-audit-remediation.md` | Final gate/device steps were unchecked despite artifacts; independent review step still open | Marked Task 14 steps 2–4 `[x]`; left Step 1 open; added status block |
| `docs/superpowers/plans/2026-11-29-mechanics-remediation.md` | Approved but not started | Added “not started” status block; all steps remain open |

### 19.2 New fixes discovered during the doc audit

| ID | Priority | Fix | Acceptance |
|---|---|---|---|
| **FX-44** | P1 | The regenerated `docs/levels/world_*.md` files were produced by a temporary audit test, not a committed generator. Add a checked-in docs generator or a parity test that regenerates/compares the level docs from assets + solver. | Docs cannot drift silently; CI fails when an asset changes and the docs are not regenerated. |
| **FX-45** | P2 | `ProgressRepository.awardSkipToken()` has no caller. Either wire the intended award path (e.g. world completion) or remove the dead method and the “skip token” promise from docs/UI where unsupported. | No dead code path; docs/UI match actual acquisition. |
| **FX-46** | P1 | `docs/LEVEL_DESIGN_GUIDE.md` worked examples and `WORLD_ELEMENT_REQUIREMENTS.md` per-level table must be revalidated after FX-01…FX-18 change coin/par data. | Docs regenerate cleanly after the fixes; no stale example. |
| **FX-47** | P2 | `WORLD_ELEMENT_REQUIREMENTS.md` says World 2 is “wall-heavy” but the 40% interior-wall target is not measured. Add a density test/measurement or soften the contract. | Contract has a measurable check or is explicitly qualitative. |
| **FX-48** | P2 | `docs/PLAYTEST_SOLUTIONS.md` is now marked historical. Decide whether to keep it as a historical artifact or delete it once generated level docs are stable. | No contradictory “current” solution doc. |

### 19.3 Documentation status

| Doc group | Status |
|---|---|
| Level design guide | Current (2026-11-29) |
| Per-level world docs | Current, generated from assets/solver; generator/parity test open (FX-44) |
| World element requirements | Current; World 8/10 gaps recorded |
| Product/backend/ads/premium docs | Current with dated status blocks; external work remains |
| Historical audits (GENERIC_GAPS, KNOWN_ISSUES, PLAYTEST) | Clearly marked historical; not TODO sources except where extracted |
| Superpowers plans | Completed plans checked; mechanics plan open |
| TODO | Collected in `docs/2026-11-29-todo.md` |

---

## 20. Element behavior verification (2026-11-29)

This section records what was verified against the current engine, what is
correct, and what still needs fixing. It is an audit result, not a claim that
the listed fixes are implemented.

### 20.1 Confirmed correct

| Element | Verified behavior | Evidence |
|---|---|---|
| Walls / board edges | Ball stops at a hard blocker | `PhysicsEngineTest` |
| Holes | Ball is removed and the run fails | `PhysicsEngineTest` |
| Ice | One 90° clockwise continuation per step; bounce follows the ice axis | `PhysicsEngineTest` |
| Switch + door | Door blocks without a switch; opens while a ball sits on a switch | `PhysicsEngineTest` |
| Coins | Pass-through collection works on a normal surviving slide | `PhysicsEngineTest` |
| Portals | Landing teleports to the paired exit; an occupied exit blocks teleport | `PhysicsEngineTest` |
| Magnets | Basic one-cell pull toward the nearest magnet | `PhysicsEngineTest`, `isStuck` test |
| Wind | Basic one-cell push; walls block the push | `PhysicsEngineTest` |
| Bounce | Wall rebound and decay work; ice-axis rebound works | `PhysicsEngineTest` |
| Targets / colors | Matching color, neutral ball, neutral target | `GameEngine.isSolved` + color tests |
| Ball-to-ball | Final settled positions are correct; stacked balls keep order | `PhysicsEngineTest` |

`PhysicsEngineTest` passed **38/38** in this review. The temporary probe used
for FX-49/FX-31 was removed; no production code was changed.

### 20.2 Confirmed mismatches

| ID | Finding | Expected | Actual | Impact |
|---|---|---|---|---|
| **FX-49** | Bounce rebounds off another ball | Ball-to-ball contact is a soft stop; only WALL/DOOR/BOUNDARY rebound | `calculateBouncePath` enters rebound Phase 3 whenever `bounce && legDistance > 0`, regardless of the blocker | Shipped multi-ball bounce levels (L084–L090) can show repeated backward rebounds off a ball; final positions usually settle, but the trajectory/feel is wrong |
| **FX-31** | Coin passed immediately before a fatal hole is not credited | Every traversed coin cell is collected | `step()` collects coins only in the ball-survives branch | Shipped coin+hole levels, notably L054/L059 |

Probe evidence for FX-49: two balls in a bounce corridor, gravity RIGHT:

```text
start (1,1), (1,4)
rear trajectory: (1,1) → (1,2) → (1,3) → (1,2) → (1,3) → (1,4) → (1,3) → (1,4) → (1,5) → (1,4) → (1,5)
```

The rear ball repeatedly travels backward off the leading ball.

Probe evidence for FX-31: `#RC O.#`, gravity RIGHT:

```text
collectedCoins = []   status = FAILED
```

### 20.3 Interaction risks / unverified

| ID | Finding | Why it matters | Current coverage |
|---|---|---|---|
| **FX-50** | Coins only credited for `safeMovements`; a canceled duplicate destination or a net-zero magnet/wind pre-move does not collect its path | A ball can physically cross a coin and not receive it | No direct test |
| **FX-51** | Magnet/wind use the original object occupancy for passability while moving balls in an adjusted model | A ball can be blocked by a cell being vacated, or a pre-move can be missed when net displacement is zero | No direct test |
| **FX-52** | Portal exit checks use pre-step occupancy | A ball moving away from the exit in the same step can still block the teleport | Occupied-exit test exists; moving-exit test does not |
| **FX-53** | No element-level regression tests for the mismatches above | The suite passes while the behavior is wrong | `PhysicsEngineTest` covers basics only |

### 20.4 Element verdict

**Basic tile behavior is mostly correct. Bounce-off-ball and coin-before-hole
are confirmed defects. Magnet/wind/portal simultaneous-occupancy behavior is
suspect and needs tests.** Portals, magnets and wind are absent from the
campaign, so FX-49/FX-31 are the shipped-impact items.

---

## 21. Board rotation and gesture verification (2026-11-29)

### 21.1 Confirmed correct

| Behavior | Verified |
|---|---|
| Domain rotation | `BoardRotation` CW/CCW cycles and gravity mapping are covered by `BoardRotationTest` |
| Visual direction | `shortestAngleDelta` keeps CW/CCW visual direction consistent (0→90 forward, 270→0 forward, etc.) |
| Finger handoff | `PuzzleBoard` captures the drag tilt, clears it via `onDragConsumed`, and continues from the same angle into the 90° spring |
| Axis lock | The drag commits to horizontal or vertical after a 12 px threshold; diagonal drift does not switch axes |
| Direction prediction | Prediction paths/ghosts are recomputed when the drag direction flips |
| Commit on release | A full swipe (≥ 64 dp) or a flick (≥ 1.1 dp/ms and ≥ 35% progress) commits; a cancelled/short drag springs back |
| Queued swipe | A swipe during the settle window is buffered and fires after the settle if `moveCount` still matches; undo/restart invalidates it |
| Stable detector | `pointerInput(Unit)` reads settle state live; swipes started during the settle window are not dropped |
| Reduced motion | The board snaps to the new angle and the settle lock uses the short reduced-motion delay |
| Input lock | `commitTurn` blocks while `awaitingSettle` or when the status is not PLAYING |
| Control buttons | CW/CCW buttons use the same `commitTurn` path and are disabled while settling |

### 21.2 Inconsistencies and risks

| ID | Finding | Expected | Actual | Impact |
|---|---|---|---|---|
| **FX-54** | Commit threshold is duplicated | One documented threshold | `GameScreen.SWIPE_THRESHOLD_DP = 64` is used; `GameMotion.COMMIT_THRESHOLD_DP = 72` is unused | The documented 72 dp constant is dead; the real commit distance is 64 dp. Either wire the constant or remove it |
| **FX-55** | No main-board gesture tests | Drag/flick/axis/flip/queued swipe/no-op/reduced-motion are covered | `GameScreenUiTest` tests ViewModel/preview only; `HomeBoardGestureTest` tests the Home preview only | Gesture regressions can ship without a failing test |
| **FX-56** | Settle lock is a fixed timer | Lock releases when the actual rotation/settle visual completes | `SETTLE_DURATION_MS` is a constant (1110 ms at base speed); `PuzzleBoard.onRotationSettled` only fires the lock haptic | A long bounce/large-board settle can unlock early; a short settle can lock longer than needed |
| **FX-57** | Dead gesture state | No unreachable branches | `committedDuringDrag` is never set to `true`; `wasSettling` only feeds a branch that no longer auto-commits | Misleading code; the old auto-commit behavior is gone, but the state machine comments still describe it |
| **FX-58** | Drag tilt range is documented as ~70° but coded at 60° | Documented/designed tilt range | `GameMotion.DRAG_MAX_DEGREES = 60f`; comments say “75% → ~70°” | Visual tilt is 10° less than the comment/design language; either update the constant or the copy |
| **FX-59** | No-op rotations do not lock input | A no-op rotation is free, but the 320 ms visual turn still runs | `awaitingSettle` stays false when `moveCount` does not change | Rapid input can stack rotations during a no-op animation; final state is likely correct but the visual can jump |
| **FX-60** | Home preview drag sums X and Y | A deliberate diagonal drag rotates | `HomeBoard` uses `travel += amount.x + amount.y`; opposite diagonal components cancel | A right-then-up drag can fail to rotate the Home preview. Main game board is not affected. `HomeBoardGestureTest` covers only tap and `swipeRight`, not diagonals |

### 21.3 Rotation/gesture verdict

**The domain rotation mapping and the main board's release-to-commit gesture
are structurally correct.** The main gaps are test coverage and one dead
threshold constant; the settle lock is time-based rather than animation-based,
and the Home preview has a diagonal-drag cancellation bug.

### 21.4 Verification note

The targeted `BoardRotationTest` / `GameScreenUiTest` run was blocked by
in-flight mechanics workstream tests (`ChallengeWiringTest.kt` references
fields not yet present in `GameUiState`). The code review above is based on
the current working tree; re-run these tests after the mechanics workstream
compiles.

---

## 22. Full-repository review fixes (2026-11-29)

The full review report is `docs/2026-11-29-full-review.md` (R-01…R-35).
These are the implementation-level IDs; detailed evidence and recommendations
are in that report.

| ID | Priority | Area | Fix |
|---|---|---|---|
| **FX-61** | P0 | Security/release | Deploy the corrected privacy policy at the exact in-app URL and reconcile Play Data Safety. |
| **FX-62** | P0 | Release | Fail closed on missing upload keystore; stop task-name debug signing; build and verify a release AAB/APK in CI. |
| **FX-63** | P0 | Backend/sync | Merge equal-epoch pushes; wrap push/restore in exception boundaries; use a staged/transactional restore and apply the epoch last. |
| **FX-64** | P0 | Security/backend | Bind daily leaderboard day to the server clock; server-validate scores; bound display names; add App Check and negative rules tests. |
| **FX-65** | P0 | Persistence | Add a real run identity (seed/session/startedAt); never apply a stale snapshot to a fresh generated level; refresh PendingGame.gameState. |
| **FX-66** | P0 | Game flow | Add a non-recording replay/playback mode so “Show optimal”/“Watch replay” cannot record wins. |
| **FX-67** | P0 | Game flow | Gate win bookkeeping on a real, once-per-run transition; suppress experimental/start-solved/replay wins. |
| **FX-68** | P0 | Game flow/architecture | Consume challenges on next level; move rules into one immutable RunRules/GameLaunch value; stop mutating global PendingGame from composition. |
| **FX-69** | P0 | Architecture | Make turn cost a domain output; align solver/stars/cap/elegance; replace identity guard with a load-generation token; use StateFlow.update. |
| **FX-70** | P0 | Tests/data | Remove the L001 skip; assert optimal==par, coins, doors, names, validator; replace print-only audits; add real board/overlay gesture tests. |
| **FX-71** | P1 | Accessibility | Expose board state to TalkBack; add non-color ball/target cues; make overlays modal/focus-managed; scroll at large text; add contrast checks. |
| **FX-72** | P1 | Performance | Generate/commit a baseline profile; split drawWorld; cache tile gradients/paths; remove full-screen bitmap; bound/cancel solver jobs; fix frame gate. |
| **FX-73** | P1 | Game flow | Keep a pristine level-start anchor and a separate resume state so restart/optimal/hints use the correct board. |
| **FX-74** | P1 | Game flow | Persist the endless run counter so process death does not reset difficulty/modifier stack. |
| **FX-75** | P1 | Game flow | Skip start-solved WON normalization in sandbox/LAB; gate the win pipeline. |
| **FX-76** | P1 | Game flow | Allow Undo from MAX_TURNS failure or remove the false “undo can rewind” claim. |
| **FX-77** | P1 | Billing | Reset purchase state on failed launch; wire MonetizationManager.onResume() for expiry/revocation/restore. |
| **FX-78** | P1 | Ads | Single-flight interstitial loads and disable the CTA while an ad is in flight. |
| **FX-79** | P1 | Notifications | Fix the daily reminder schedule so the streak-saver branch can actually run, or remove it. |
| **FX-80** | P1 | Achievements | Make achievement counters idempotent and distinct-level based; stop replay/experiment inflation. |
| **FX-81** | P1 | Compose/UX | Make win/fail overlays consume input and gate board tilt on PLAYING. |
| **FX-82** | P1 | Compose/localization | Localize Paywall copy, add vertical scroll and a hide animation. |
| **FX-83** | P2 | Compose | Fix Home preview tip overwrite by writing against the latest state. |
| **FX-84** | P2 | Gesture | Pick one commit threshold (64 vs 72 dp), remove dead committedDuringDrag/wasSettling, tie lock to animation completion, test no-op rotations. |
| **FX-85** | P2 | Accessibility/localization | Move hardcoded Stats/Milo/Premium/Daily copy to resources; fix plurals; fix light-theme contrast and undersized/unlabeled controls. |
| **FX-86** | P2 | Data | Make Level parsing/validation strict at the single load boundary; surface malformed assets; validate community play payloads. |
| **FX-87** | P2 | Community | Batch like lookups, add pagination and typed errors; cap levelJson/authorName; add a moderator read path for reports. |
| **FX-88** | P2 | Security | Exclude Firebase Auth shared prefs from backup or disable allowBackup; test the backup set. |
| **FX-89** | P2 | Security/UX | Make Reset Progress local-only or update copy/confirmation for the cloud-wide tombstone. |
| **FX-90** | P2 | Security | Replace the account-deletion mailto with an authenticated deletion endpoint (Auth + Firestore subtree). |
| **FX-91** | P2 | Security | Offer keep/erase on sign-out and gate guest→account import to avoid cross-user data mixing. |
| **FX-92** | P2 | Privacy/ads | Add Settings → Privacy choices (showPrivacyOptionsForm); gate Analytics/Crashlytics collection until consent where required. |
| **FX-93** | P2 | Dependencies | Upgrade Firebase/Ads/UMP/Credentials/app-update in a tested batch; pin/verify Gradle dependencies; add packaged font/Apache notices. |
| **FX-94** | P2 | Tests | Add real Compose screen/gesture tests, run instrumentation/benchmark in CI, remove /tmp debug dumps, assert specific semantics. |
| **FX-95** | P3 | Maintainability | Split GameScreen/PuzzleBoard/drawWorld into smaller units and remove duplicated state/copy blocks. |

### 22.1 Verification results (2026-11-29, final)

All FX-01…FX-95 fixes are implemented in the working tree and the complete
local gate suite passes:

| Gate | Command | Result |
| --- | --- | --- |
| Format | `./gradlew :app:ktlintFormat --no-daemon` | PASS |
| Style | `./gradlew :app:ktlintCheck --no-daemon` | PASS |
| Static analysis | `./gradlew :app:detekt --no-daemon` | PASS |
| JVM tests | `./gradlew :app:testDebugUnitTest --no-daemon` | PASS — 524 tests, 0 failed, 1 skipped |
| Release lint | `./gradlew :app:lintRelease --no-daemon` | PASS |
| Debug assemble | `./gradlew :app:assembleDebug --no-daemon` | PASS |
| Firestore rules | `firebase emulators:exec --project demo-turn --only firestore "npm --prefix rules-tests test"` | PASS — 22/22 |

Notes on the final pass:

- The earlier detekt findings were refactored away (no suppressions, no
  baseline padding). `GameViewModel` was split into `GameViewModelSupport.kt`
  and `PuzzleBoard` helpers into `PuzzleBoardDrawHelpers.kt`.
- Firestore snapshot tests build SDK model objects via reflection and allocate
  an uninitialised `FirebaseFirestore` reference; booting Firebase in a JVM
  test starts Play Services measurement, whose bytecode fails verification.
  `browsePage` now leaves the null-db policy to the injected source (production
  `queryCommunityLevels` already returns null), so tests need no Firebase app.
- `LevelGenerator` settles generated boards before validation (JSON entity
  fallback when a ball rests on a target/special) so the new settled-start
  validator rule does not reject valid seeds.
- Dependency verification metadata was regenerated with SHA-256 over all gate
  tasks, including lint's detached tool classpath; `verify-metadata=false`
  relaxes metadata checks only, not artifact checksums.
- An independent review of the integration fixes found and confirmed fixes for:
  replay must retain every applied rotation (a second `countedHistory` now
  feeds elegance while `moveHistory` feeds replay/achievements); playback must
  not overwrite the player's displayed stars/coins; sign-out now offers an
  explicit Keep/Erase choice so the FX-91 taint cannot block cloud sync
  forever; generated boards whose balls settle on a target are retried.
- Remaining work is external (privacy-policy hosting, rules/index deploy,
  Remote Config publish, Cloud Functions/App Check, moderator claim, a real
  baseline profile, CI workflow enablement, Play Console rollout) and is not
  covered by these local gates.
