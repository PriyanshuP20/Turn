# World 6 — CONVERGENCE

> *All you've learned, at once.*

Levels 051–060. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 051 — "Converging Lines"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_051` |
| Display name | Converging Lines |
| World | 6 — CONVERGENCE |
| Position in world | Level 1 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#.C##.#
#....C#
##r...#
#.C.###
#r.RRO#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,2) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,2) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CCW → CCW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (5,3) → (5,1); Red: (5,4) → (5,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,1) → (4,1); Red: (5,2) → (1,2) | 1,2 4,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (4,1) → (4,3); Red: stays (1,2) | 1,2 4,2 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (4,3) → (2,3); Red: stays (1,2) | 1,2 4,2 | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,3) → (2,5); Red: stays (1,2) | 1,2 2,5 4,2 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (2,5) → (3,5); Red: (1,2) → (5,2) | 1,2 2,5 4,2 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (3,5) → (3,2); Red: (5,2) → (5,1) | 1,2 2,5 4,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_051.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 7 counted move(s) (optimal 7).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 052 — "Merge Point"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_052` |
| Display name | Merge Point |
| World | 6 — CONVERGENCE |
| Position in world | Level 2 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#.#..C#
##....#
#.OC#.#
#r....#
#rrRRR#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,3); Red: stays (5,4); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,3) → (1,3); Red: (5,4) → (4,4); Red: (5,5) → (1,5) | 1,5 3,3 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,3); Red: (4,4) → (4,1); Red: (1,5) → (1,4) | 1,5 3,3 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,3) → (5,3); Red: (4,1) → (5,1); Red: (1,4) → (2,4) | 1,5 3,3 | PLAYING |
| 5 | CW | DOWN | 1 | Red: (5,3) → (5,5); Red: (5,1) → (5,4); Red: (2,4) → (2,5) | 1,5 3,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: stays (5,5); Red: stays (5,4); Red: (2,5) → (4,5) | 1,5 3,3 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (5,5) → (5,2); Red: (5,4) → (5,1); Red: (4,5) → (4,1) | 1,5 3,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_052.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 6 counted move(s) (optimal 7).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 053 — "Twin Vortices"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_053` |
| Display name | Twin Vortices |
| World | 6 — CONVERGENCE |
| Position in world | Level 3 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
##O.#.#
#..#r##
#rrC.C#
#.##.##
#RR.R##
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `O` | Hole — entering fails the run |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,5) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CCW → CW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (5,1) → (5,2); Red: (5,2) → (5,3); Red: stays (5,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (5,2); Red: stays (5,3); Red: (5,4) → (2,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (5,2) → (5,3); Red: (5,3) → (5,4); Red: stays (2,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: stays (5,3); Red: (5,4) → (3,4); Red: stays (2,4) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (5,3) → (5,4); Red: (3,4) → (3,5); Red: stays (2,4) | 3,5 | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (5,4) → (3,4); Red: stays (3,5); Red: stays (2,4) | 3,5 | PLAYING |
| 7 | CW | UP | 1 | Red: (3,4) → (3,1); Red: (3,5) → (3,2); Red: stays (2,4) | 3,3 3,5 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_053.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 7 counted move(s) (optimal 7).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 054 — "Hole and Coin"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_054` |
| Display name | Hole and Coin |
| World | 6 — CONVERGENCE |
| Position in world | Level 4 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#r.Or.#
#C..r.#
#.##C.#
#....##
#R.RR##
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `O` | Hole — entering fails the run |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,4) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CCW → CCW → CW → CCW → CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (5,1); Red: (5,3) → (5,2); Red: (5,4) → (5,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Red: (5,2) → (4,2); Red: (5,3) → (4,3) | 2,1 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (4,2) → (4,1); Red: (4,3) → (4,2) | 2,1 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (4,1) → (2,1); Red: stays (4,2) | 2,1 | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: stays (2,1); Red: (4,2) → (4,1) | 2,1 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (3,1); Red: (2,1) → (4,1); Red: (4,1) → (5,1) | 2,1 | PLAYING |
| 7 | CW | DOWN | 1 | Red: stays (3,1); Red: (4,1) → (4,4); Red: (5,1) → (5,4) | 2,1 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (3,1) → (1,1); Red: (4,4) → (1,4); Red: (5,4) → (2,4) | 2,1 3,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_054.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 8 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 055 — "Cascade"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_055` |
| Display name | Cascade |
| World | 6 — CONVERGENCE |
| Position in world | Level 5 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#C..#O#
#C.#rC#
#.#Cr##
#.##.r#
#..RRR#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `C` | Coin — pass-through collectible |
| `.` | Empty floor |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CW → CCW → CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,3); Red: stays (5,4); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (5,3); Red: (5,4) → (2,4); Red: (5,5) → (4,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (5,3) → (5,1); Red: stays (2,4); Red: (4,5) → (4,4) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Red: stays (2,4); Red: (4,4) → (3,4) | 1,1 2,1 | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: stays (2,4); Red: (3,4) → (3,3) | 1,1 2,1 3,3 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (5,1); Red: (2,4) → (5,4); Red: stays (3,3) | 1,1 2,1 3,3 | PLAYING |
| 7 | CW | DOWN | 1 | Red: (5,1) → (5,4); Red: (5,4) → (5,5); Red: (3,3) → (3,4) | 1,1 2,1 3,3 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (5,4) → (3,4); Red: (5,5) → (4,5); Red: (3,4) → (2,4) | 1,1 2,1 3,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 8 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_055.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 4 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 8 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 056 — "Crossed Currents"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_056` |
| Display name | Crossed Currents |
| World | 6 — CONVERGENCE |
| Position in world | Level 6 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#..#..##
#C.....#
#......#
#C.O.r##
#C..C#.#
#.r#RR.#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (6,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,4) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CCW → CCW → CW → CW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (6,4); Red: stays (6,5) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,4) → (1,4); Red: stays (6,5) | 5,4 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,4); Red: (6,5) → (6,4) | 5,4 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,4) → (5,4); Red: stays (6,4) | 5,4 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (5,4) → (5,1); Red: stays (6,4) | 5,1 5,4 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Red: (6,4) → (1,4) | 2,1 4,1 5,1 5,4 | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,1) → (1,2); Red: (1,4) → (1,5) | 2,1 4,1 5,1 5,4 | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (1,2) → (6,2); Red: (1,5) → (4,5) | 2,1 4,1 5,1 5,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_056.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 4 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 7 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 057 — "Fused Path"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_057` |
| Display name | Fused Path |
| World | 6 — CONVERGENCE |
| Position in world | Level 7 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.#..#.#
#.r#..##
#.CC#..#
#...r###
##.#Or##
#RR#R.##
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,2) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CCW → CW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: stays (6,1); Red: stays (6,2); Red: (6,4) → (6,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (6,1); Red: (6,2) → (2,2); Red: (6,5) → (5,5) | 3,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (6,1) → (6,2); Red: stays (2,2); Red: stays (5,5) | 3,2 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (6,2) → (3,2); Red: stays (2,2); Red: stays (5,5) | 3,2 | PLAYING |
| 5 | CCW | UP | 1 | Red: (3,2) → (3,3); Red: stays (2,2); Red: stays (5,5) | 3,2 3,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (3,3) → (4,3); Red: (2,2) → (6,2); Red: (5,5) → (6,5) | 3,2 3,3 | PLAYING |
| 7 | CW | DOWN | 1 | Red: (4,3) → (4,4); Red: stays (6,2); Red: stays (6,5) | 3,2 3,3 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: stays (4,4); Red: (6,2) → (2,2); Red: (6,5) → (5,5) | 3,2 3,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_057.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 8 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 058 — "Rising Tide"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_058` |
| Display name | Rising Tide |
| World | 6 — CONVERGENCE |
| Position in world | Level 8 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.#...r#
#.....r#
#C##.###
#rC....#
##.O...#
####RRR#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,2) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (6,4); Red: stays (6,5); Red: stays (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,4) → (1,4); Red: (6,5) → (4,5); Red: (6,6) → (4,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,4) → (1,3); Red: (4,5) → (4,1); Red: (4,6) → (4,2) | 4,2 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,3); Red: (4,1) → (1,1); Red: stays (4,2) | 3,1 4,2 | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,3); Red: stays (1,1); Red: (4,2) → (4,1) | 3,1 4,2 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (1,3); Red: stays (1,1); Red: (4,1) → (2,1) | 3,1 4,2 | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,3) → (1,6); Red: stays (1,1); Red: (2,1) → (2,6) | 3,1 4,2 | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: stays (1,6); Red: (1,1) → (4,1); Red: stays (2,6) | 3,1 4,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_058.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 7 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 059 — "Dual Path"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_059` |
| Display name | Dual Path |
| World | 6 — CONVERGENCE |
| Position in world | Level 9 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#r.....#
#.#C...#
##..O..#
#r#C..##
#.r..###
#...RRR#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,3) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CCW → CCW → CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (6,4) → (6,1); Red: (6,5) → (6,2); Red: (6,6) → (6,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,1) → (4,1); Red: (6,2) → (5,2); Red: (6,3) → (1,3) | 2,3 4,3 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (4,1); Red: (5,2) → (5,1); Red: (1,3) → (1,1) | 2,3 4,3 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (4,1) → (5,1); Red: (5,1) → (6,1); Red: (1,1) → (2,1) | 2,3 4,3 | PLAYING |
| 5 | CW | DOWN | 1 | Red: (5,1) → (5,4); Red: (6,1) → (6,6); Red: stays (2,1) | 2,3 4,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (5,4) → (6,4); Red: stays (6,6); Red: stays (2,1) | 2,3 4,3 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,4) → (6,1); Red: (6,6) → (6,2); Red: stays (2,1) | 2,3 4,3 | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (6,1) → (4,1); Red: (6,2) → (5,2); Red: (2,1) → (1,1) | 2,3 4,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_059.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 8 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 060 — "Grand Convergence"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_060` |
| Display name | Grand Convergence |
| World | 6 — CONVERGENCE |
| Position in world | Level 10 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
###...##
##O..C.#
#.#O.C##
#.###.##
##.#..r#
#.rRRRr#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `O` | Hole — entering fails the run |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (5,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (6,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (6,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,5) | Collectible | Pass-through; collected for score and Perfect Run |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CCW → CCW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,3) → (6,4); Red: (6,4) → (6,5); Red: (6,5) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,4) → (5,4); Red: (6,5) → (1,5); Red: (6,6) → (5,6) | 2,5 3,5 | PLAYING |
| 3 | CCW | UP | 1 | Red: (5,4) → (5,5); Red: stays (1,5); Red: stays (5,6) | 2,5 3,5 | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (5,5) → (6,5); Red: (1,5) → (5,5); Red: (5,6) → (6,6) | 2,5 3,5 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (6,5) → (6,1); Red: (5,5) → (5,4); Red: (6,6) → (6,2) | 2,5 3,5 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (6,1); Red: stays (5,4); Red: (6,2) → (5,2) | 2,5 3,5 | PLAYING |
| 7 | CCW | UP | 1 | Red: (6,1) → (6,6); Red: (5,4) → (5,6); Red: stays (5,2) | 2,5 3,5 | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: stays (6,6); Red: stays (5,6); Red: (5,2) → (6,2) | 2,5 3,5 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_060.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 8 counted move(s) (optimal 8).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---
