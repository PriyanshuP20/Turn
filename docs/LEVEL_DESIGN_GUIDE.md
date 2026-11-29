# TURN — Level Design Guide

**Status:** Current as of 2026-11-29. Reconciled with the remediated
`app/src/main/assets/levels/level_001.json` … `level_100.json` assets, the
real `PhysicsEngine`/`GameEngine`, and `LevelSolver`.

> **Historical note:** earlier versions of this guide described a 20-world ×
> 5-level campaign and an older 30-level layout. The shipped game is
> **10 playable worlds × 10 levels = 100 levels**, with worlds 11–20 visible as
> “Coming Soon.” The level data is authoritative; this guide is generated from
> it.

---

## 1. Level File Format

Each level is a JSON file in:

```text
app/src/main/assets/levels/level_XXX.json
```

`XXX` is a zero-padded number from `001` through `100`.

### Minimal shape

```json
{
  "id": "level_001",
  "version": 1,
  "name": "First Turn",
  "rows": 5,
  "columns": 5,
  "tiles": [
    "#####",
    "##r.#",
    "#...#",
    "#.R##",
    "#####"
  ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### Fields

| Field | Type | Required | Description |
|---|---|---|---|
| `id` | String | Yes | Must match the filename: `level_001` for `level_001.json` |
| `version` | Int | Yes | Currently `1` |
| `name` | String | Yes | Display name. All 100 shipped levels now use concise world/mechanic-themed names; `Level NNN` is rejected by `LevelAssetsTest`. |
| `rows` | Int | Yes | Must equal the number of strings in `tiles` |
| `columns` | Int | Yes | Must equal the longest tile string (rows are padded) |
| `tiles` | List\<String\> | Yes | Grid; one string per row, one character per cell |
| `objects` | List | Yes | JSON ball overrides. Shipped assets use `[]`; `Level.toGameState()` honors entries when present |
| `targets` | List | Yes | JSON target overrides. Shipped assets use `[]`; honored when present |
| `rules.maxMoves` | Int | Yes | Declared par. Must be positive. See §10 for the solver/par caveat |
| `rules.allowUndo` | Boolean | No | Default `true` |
| `rules.bounce` | Boolean | No | Default `false`; enables bounce physics |

---

## 2. The Tile Grid

`tiles` is read top to bottom, left to right. `(0,0)` is the top-left cell.
Rows shorter than `columns` are padded with spaces.

### Character legend

| Character | Meaning | Campaign status |
|---|---|---|
| `#` | Wall | Shipped |
| `.` / space | Empty floor | Shipped |
| `R` / `r` | Red ball / red target | Shipped |
| `B` / `b` | Blue ball / blue target | Shipped |
| `G` / `g` | Green ball / green target | Shipped |
| `Y` / `y` | Yellow ball / yellow target | Shipped |
| `N` / `n` | Neutral ball / neutral target | Shipped in multi-color levels |
| `O` | Hole — entering fails the run | Shipped |
| `I` | Ice — one 90° clockwise continuation | Shipped |
| `S` | Switch — opens every door while occupied | Shipped |
| `D` | Door — blocks unless a switch is occupied | Shipped |
| `C` | Coin — pass-through collectible | Shipped |
| `P` | Portal | **Experimental; no campaign asset** |
| `M` | Magnet | **Experimental; no campaign asset** |
| `^` `v` `<` `>` | Wind up/down/left/right | **Experimental; no campaign asset** |

### Placement rules

- Every level must have at least one ball and at least one target.
- Ball count must equal target count.
- Balls and targets cannot overlap.
- No ball or target may start inside a wall; no ball may start inside a hole.
- No two balls or two targets may share a cell.
- The board must be at least 3×3 and every shipped board is wall-bordered.
- The start must be gravity-settled under DOWN gravity.
- The level must be solvable within `maxMoves`.
- One-move solutions are rejected by the design rule, but the solver counts
  rotation *actions*; L001–L003 are solvable in **1 counted move** because the
  first rotation moves nothing. See §10 and FX-29.

---

## 3. Rotation and Gravity

The board has four orientations. Gravity always pulls toward the bottom of the
screen, so gravity in board coordinates is:

| Board rotation | Gravity in board coordinates | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers |
| 90° (1 CW) | RIGHT | Higher column numbers |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers |
| 270° (1 CCW) | LEFT | Lower column numbers |

After each rotation:

1. The orientation changes by 90°.
2. Balls settle in the new gravity direction.
3. A ball stops at a wall, the board edge, another ball, or a closed door.
4. A ball entering a hole is removed and the run fails.
5. Coins on every traversed cell are collected, including a coin crossed just
   before the ball falls into a hole (the run still fails).
6. Targets are checked after settling; all targets must be covered
   simultaneously by matching-color balls (or neutrals).

A rotation that changes no ball's resting cell does **not** increment the
game's move counter and is not saved in undo history. The solver still counts
it as one action. This is the source of the `solverOptimum` vs counted-move
difference on many levels.

---

## 4. Standard Slide Physics

- All balls move simultaneously in the same gravity direction.
- A ball slides as far as possible in one settle step.
- Balls block each other; a ball cannot pass through another ball.
- A ball cannot leave the board; all shipped boards are wall-bordered.
- Closed doors and walls are hard blockers.
- Holes are lethal, not blockers.

### Bounce (`rules.bounce: true`)

- Slide until a hard wall, door, or boundary.
- Rebound in the opposite direction with ~50% of the distance.
- Continue rebounding with decaying distance until the distance is < 1 cell.
- A hole on any rebound segment is lethal.
- Bounce is discrete and deterministic; it is not continuous momentum.

---

## 5. Element Behavior

### Coins (`C`)

- Coins are pass-through terrain; they never block a ball.
- A ball collects every coin cell it traverses during a settle, not just its
  final resting cell.
- Coins crossed immediately before a fatal hole are credited even though the
  run fails; this does not make them collectable on a winning run.
- Coins do not affect win/lose. They affect score and the Perfect Run badge.
- Perfect Run = no undo + ≤ optimum + all coins.

### Holes (`O`)

- Entering a hole removes the ball and fails the run.
- Holes are permanent; there is no respawn.
- A ball may be routed around a hole, but never through it.

### Ice (`I`)

- A ball that would stop on ice does not stop.
- It turns 90° clockwise from the current gravity direction and continues
  sliding.
- Only one ice turn is allowed per physics step to prevent infinite loops.
- Example: gravity DOWN + ice → the ball continues LEFT.

### Switch (`S`) and Door (`D`)

- A ball sitting on a switch opens **every** door.
- Doors block balls while no switch is occupied.
- Switch state is evaluated at the start of each physics step.
- Rolling off a switch closes the doors again.
- A closed door is a hard blocker and counts as a wall impact for FRAGILE.

### Portals (`P`) — experimental

- Exactly two portals per board (validator rule).
- Landing on one teleports the ball to the other, if the exit is free.
- A ball that starts a step parked on a portal does not re-teleport.
- Portals are implemented but **not used in any campaign asset**.

### Magnets (`M`) — experimental

- Before gravity, each ball is pulled one cell toward its nearest magnet.
- One cell per step; the pull prefers the axis with the larger distance.
- The destination must be passable and unoccupied.
- Magnets are implemented but **not used in any campaign asset**.

### Wind (`^` `v` `<` `>`) — experimental

- A ball sitting on a wind tile is pushed one cell in the wind direction before
  gravity.
- Applied after magnet pull, so both can stack.
- Destination must be passable and unoccupied.
- Wind is implemented but **not used in any campaign asset**.

### Multi-color

- A red ball can only satisfy a red target; blue→blue, green→green, yellow→yellow.
- A neutral ball can satisfy any target; a neutral target accepts any ball.
- All targets must be covered simultaneously.
- Shipped multi-color levels use combinations of red, blue, green, yellow and
  neutral.

---

## 6. Actual Board Sizes and Par

| World | Levels | Board sizes | Par | Balls | Mechanics present |
|---|---|---|---|---|---|
| 1 FIRST LIGHT | 001–010 | 5×5 | 2–3 | 1 | coins (005–010) |
| 2 STONEWORKS | 011–020 | 5×5, 6×6 | 3–4 | 1 | coins |
| 3 THE CROSSING | 021–030 | 6×6 | 4–5 | 2 | — |
| 4 CROWD | 031–040 | 6×6, 7×7 | 5–6 | 2–3 | — |
| 5 THE ABYSS | 041–050 | 7×7 | 6–7 | 1–2 | holes + coins |
| 6 CONVERGENCE | 051–060 | 7×7, 8×8 | 7–8 | 2–3 | holes + coins |
| 7 FROST | 061–070 | 8×8 | 8–9 | 1–2 | ice, holes |
| 8 THE GATE | 071–080 | 8×8, 9×9 | 9–10 | 2 | switches + doors, ice, holes |
| 9 SPRING | 081–090 | 9×9 | 10 | 1–2 | bounce + coins, holes, ice, one door |
| 10 SPECTRUM | 091–100 | 6×6, 7×7, 9×9 | 10 | 2–4 | multi-color, coins, holes, ice |

**Par remediation:** L050 is now par 5 and L085 is now par 8, matching their
solver optima. The difficulty dip at both levels is intentional: they are
breathers at the end of their respective worlds, and the shorter par is
declared honestly rather than hidden behind an inflated value.

---

## 7. Campaign Structure

The shipped campaign is:

| World | Levels | Name | Theme |
|---|---|---|---|
| 1 | 001–010 | FIRST LIGHT | Core rotation + gravity |
| 2 | 011–020 | STONEWORKS | Walls and narrow paths |
| 3 | 021–030 | THE CROSSING | Two balls, one world |
| 4 | 031–040 | CROWD | Two-to-three balls and blocking |
| 5 | 041–050 | THE ABYSS | Holes and coins |
| 6 | 051–060 | CONVERGENCE | Combined prior mechanics |
| 7 | 061–070 | FROST | Ice deflection |
| 8 | 071–080 | THE GATE | Switches and doors |
| 9 | 081–090 | SPRING | Bounce physics |
| 10 | 091–100 | SPECTRUM | Multi-color routing |

Worlds **11–20** exist as themed “Coming Soon” cards on the map and stats
screens. They have no level nodes and are not playable.

`LEVELS_PER_WORLD = 10` / `LEVELS_PER_CHAPTER = 10` in the current code.
There is no secret-level filter in the level-select path.

---

## 8. Star, Elegance, and Perfect Run

### Stars

| Result | Condition |
|---|---|
| ⭐⭐⭐ | `moveCount <= optimalMoves` |
| ⭐⭐ | `moveCount <= optimalMoves + 2` |
| ⭐ | Worse |

`optimalMoves` comes from `LevelSolver`. Because the solver counts free
reorientations, 52/100 shipped levels have a solver path whose replay
`moveCount` is lower than `optimalMoves`. See §10.

### Elegance

| Result | Direction changes |
|---|---|
| 3 | 0 |
| 2 | ≤ 1 |
| 1 | More than 1 |

### Perfect Run

```text
no undo used
and moveCount <= optimalMoves
and collectedCoins.size >= totalCoins
```

Important consequences:

- A level with **no coins** satisfies the coin condition trivially. No-coin
  levels can therefore earn Perfect Run on an optimal, undo-free solve.
- The level-select “perfect” ring uses `stars == 3`, not Perfect Run. The two
  concepts can disagree; the underlying levels are now all Perfect-Run-able.
- All **48 coin levels** now support a Perfect Run: every coin is collectable on
  a winning run within the optimal move budget. This is enforced by
  `LevelAssetsTest`, so new assets cannot regress the completionist layer.

---

## 9. Solver and Validation

`LevelSolver` is a breadth-first search over `(rotation, ball positions)`.

- It tries CW and CCW from every state.
- It returns the first win; BFS guarantees the shortest action sequence.
- It **ignores coins** in its state key and goal.
- In the committed 1.0.7 tree it does not reject `FAILED` states before
  `isSolved`; the in-flight mechanics remediation adds that guard (FX-23).
- It counts every rotation action, including no-op reorientations.

### Validation checklist

- [ ] `id` matches the filename.
- [ ] `rows` equals `tiles.size`.
- [ ] `columns` equals the longest tile string.
- [ ] Board is at least 3×3 and wall-bordered.
- [ ] At least one ball and one target; counts match.
- [ ] No ball starts in a wall or hole; no target starts in a wall.
- [ ] No duplicate ball/target cells.
- [ ] Start is gravity-settled under DOWN.
- [ ] `maxMoves` is positive.
- [ ] Solver optimum equals `maxMoves` exactly.
- [ ] Replaying the solver solution through `GameEngine` wins.
- [ ] `LevelValidator` reports no structural/validation errors.
- [ ] Every coin is collectable on a winning run.
- [ ] An all-coins route exists within the optimal move budget.
- [ ] Display name is thematic, not `Level NNN`.

All of the above are asserted by `LevelAssetsTest`; no level is skipped.

`LevelValidator` additionally checks target-on-hole, settled start, color
compatibility, `optimal <= maxMoves`, duplicate ball/target ids and statically
unreachable special tiles.

### Commands

```bash
ANDROID_HOME="$HOME/Library/Android/sdk" \
./gradlew :app:testDebugUnitTest \
  --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest" \
  --no-daemon
```

Per-level, solver-verified documentation is in
`docs/levels/world_01.md` … `world_10.md`.

---

## 10. Worked Examples From the Shipped Assets

### Example 1 — L001 “tutorial flip”

```text
#####
##r.#
#...#
#.R##
#####
```

- Ball `R` at (3,2); target `r` at (1,2).
- Start: DOWN; ball rests on the bottom wall.
- Solution: **CW → CW**.
- First CW: gravity RIGHT, ball stays at (3,2); the rotation is free
  (`moveCount` stays 0).
- Second CW: gravity UP, ball slides to (1,2); WIN at `moveCount = 1`.

This is why the solver reports optimum 2 while the player can finish in 1
counted move. It is the tutorial exception, not a general design pattern.

### Example 2 — L020 three-coin route

```text
######
#.####
###CC#
#.#.r#
##RC##
######
```

- Par 4, solver optimum 4, three coins.
- Solver sequence: **CW → CW → CCW → CCW**.
- All three coins are collectable and the Perfect Run fits the optimum.
- The `CCW` moves after two `CW`s illustrate direction changes and the
  elegance rating.

### Example 3 — L050 “The Abyss capstone” (data caveat)

```text
#######
#Cr##.#
#...Cr#
#.#.O##
#...#.#
##..RR#
#######
```

- Two balls, two targets, two coins, one hole.
- Declared par is now **5**, matching the solver's 5-action optimum.
- The generated level doc records the full 5-step trace.
- The shorter par is an intentional end-of-world breather; the data is now honest.

### Example 4 — L078 “The Gate” (the one door-essential level)

```text
#########
#rD.....#
##..#S..#
#...r...#
#....I..#
#.I.....#
#.......#
#..R.DR.#
#########
```

- Switches, doors, ice, 9×9, par 10.
- This is the only shipped level that becomes unsolvable when every door is
  treated as a wall; it is the reference test for the door mechanic.
- Other World 8 levels currently have decorative or optional doors; see the
  remediation document.

---

## 11. Known Data and Documentation Issues

- Par, coin reachability and Perfect-Run alignment have been remediated and are
  enforced by `LevelAssetsTest`.
- World 8 doors are still underused; only L078 is essential (FX-25–FX-28).
- Level names are thematic; generic `Level NNN` names are rejected by tests.
- `LevelAssetsTest` covers all 100 levels with no skip.
- The old 20×5 world model and old par table are gone; do not reintroduce them.

---

## 12. Quick Reference

```text
TILES
  # wall          . empty         R/r red ball/target
  B/b blue        G/g green       Y/y yellow
  N/n neutral     O hole          I ice
  S switch        D door          C coin
  P portal*       M magnet*       ^ v < > wind*

  * implemented, no campaign asset

GRAVITY
  0° DOWN   90° RIGHT   180° UP   270° LEFT

ACTIONS
  CW / CCW / Undo (if allowed); no-op rotations are free

STARS
  3★ <= optimum; 2★ <= optimum+2; else 1★

PERFECT RUN
  no undo + <= optimum + all coins
```

For the current fix list, see
`docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md`.
For the current pending-work list, see `docs/2026-11-29-todo.md`.
