# World 9 — SPRING

> *The world pushes back. Predict the rebound.*

Levels 081–090. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 081 — "First Bounce"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_081` |
| Display name | First Bounce |
| World | 9 — SPRING |
| Position in world | Level 1 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#..#....#
#..rC##.#
##..#..C#
###....C#
#.......#
#.......#
#RC.....#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,4) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (7,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (7,1) → (7,7) | 7,2 | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,7) → (1,7) | 3,7 4,7 7,2 | PLAYING |
| 3 | CW | UP | 1 | Red: (1,7) → (1,4) | 3,7 4,7 7,2 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,4) → (2,4) | 2,4 3,7 4,7 7,2 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (2,4) → (2,1) | 2,4 3,7 4,7 7,2 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (2,1) → (1,1) | 2,4 3,7 4,7 7,2 | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,1) → (1,2) | 2,4 3,7 4,7 7,2 | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (1,2) → (3,2) | 2,4 3,7 4,7 7,2 | PLAYING |
| 9 | CW | DOWN | 1 | Red: (3,2) → (3,3) | 2,4 3,7 4,7 7,2 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (3,3) → (2,3) | 2,4 3,7 4,7 7,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_081.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 4 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 082 — "Rebound Run"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_082` |
| Display name | Rebound Run |
| World | 9 — SPRING |
| Position in world | Level 2 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#..#..#r#
#....#..#
#......##
#..C..#.#
##....#.#
#....C..#
#.R#..#.#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (6,5) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW → CW → CW → CCW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (7,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,2) → (1,2) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,2) → (1,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (4,1) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (4,1) → (4,5) | 4,3 | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (4,5) → (3,5) | 4,3 | PLAYING |
| 7 | CCW | UP | 1 | Red: (3,5) → (3,6) | 4,3 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (3,6) → (2,6) | 4,3 | PLAYING |
| 9 | CCW | UP | 1 | Red: (2,6) → (2,7) | 4,3 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (2,7) → (1,7) | 4,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_082.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 083 — "Spring Loaded"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_083` |
| Display name | Spring Loaded |
| World | 9 — SPRING |
| Position in world | Level 3 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#r#.....#
#.......#
##...C..#
##......#
#..C....#
#.......#
#..##..R#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,7) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,3) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW → CCW → CW → CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (7,7) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,7) → (1,7) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,7) → (1,3) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,3) → (6,3) | 5,3 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (6,3) → (6,1) | 5,3 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (6,1) → (7,1) | 5,3 | PLAYING |
| 7 | CW | DOWN | 1 | Red: (7,1) → (7,2) | 5,3 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (7,2) → (2,2) | 5,3 | PLAYING |
| 9 | CW | UP | 1 | Red: (2,2) → (2,1) | 5,3 | PLAYING |
| 10 | CCW | LEFT | 1 | Red: (2,1) → (1,1) | 5,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_083.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 084 — "Hard Bounce"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_084` |
| Display name | Hard Bounce |
| World | 9 — SPRING |
| Position in world | Level 4 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 1 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#.r.....#
#.......#
##...#..#
#..#.C.##
#..#...r#
#...#...#
#RR...#.#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,5) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW → CW → CCW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (7,1) → (7,4); Red: (7,2) → (7,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (7,4); Red: (7,5) → (4,5) | 4,5 | PLAYING |
| 3 | CW | UP | 1 | Red: (7,4) → (7,1); Red: (4,5) → (4,4) | 4,5 | PLAYING |
| 4 | CW | LEFT | 1 | Red: stays (7,1); Red: (4,4) → (5,4) | 4,5 | PLAYING |
| 5 | CW | DOWN | 1 | Red: (7,1) → (7,5); Red: (5,4) → (5,7) | 4,5 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: stays (7,5); Red: (5,7) → (7,7) | 4,5 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (7,5) → (7,1); Red: stays (7,7) | 4,5 | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (7,1) → (4,1); Red: (7,7) → (5,7) | 4,5 | PLAYING |
| 9 | CCW | UP | 1 | Red: (4,1) → (4,2); Red: stays (5,7) | 4,5 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (4,2) → (1,2); Red: stays (5,7) | 4,5 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 1 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_084.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 085 — "Spring Capstone"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_085` |
| Display name | Spring Capstone |
| World | 9 — SPRING |
| Position in world | Level 5 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#..##..##
#C..#...#
#..C...##
#.r....##
#.#.C...#
#.#...#.#
##CrR.R.#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (7,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,4) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (7,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CCW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (7,4) → (7,2); Red: (7,6) → (7,3) | 7,2 | PLAYING |
| 2 | CCW | LEFT | 1 | Red: stays (7,2); Red: (7,3) → (2,3) | 3,3 7,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (7,2) → (7,7); Red: stays (2,3) | 3,3 7,2 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (7,7) → (5,7); Red: stays (2,3) | 3,3 7,2 | PLAYING |
| 5 | CW | UP | 1 | Red: (5,7) → (5,3); Red: (2,3) → (2,1) | 2,1 3,3 5,4 7,2 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (5,3) → (2,3); Red: (2,1) → (1,1) | 2,1 3,3 5,4 7,2 | PLAYING |
| 7 | CCW | UP | 1 | Red: stays (2,3); Red: (1,1) → (1,2) | 2,1 3,3 5,4 7,2 | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (2,3) → (7,3); Red: (1,2) → (4,2) | 2,1 3,3 5,4 7,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 8 |
| Planning required | 9 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_085.json`: YES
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

## Level 086 — "Bounce and Hole"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_086` |
| Display name | Bounce and Hole |
| World | 9 — SPRING |
| Position in world | Level 6 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, holes, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 7/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#.r.#...#
#.....#O#
#...#..##
##...#C.#
#..#.#..#
#...#..C#
#...C.#R#
#########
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
| Red ball `R` | (7,7) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,6) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (6,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (7,4) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW → CCW → CW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (7,7) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,7) → (4,7) | 6,7 | PLAYING |
| 3 | CW | UP | 1 | Red: (4,7) → (4,6) | 4,6 6,7 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (4,6) → (6,6) | 4,6 6,7 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (6,6) → (6,5) | 4,6 6,7 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (6,5) → (7,5) | 4,6 6,7 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (7,5) → (7,1) | 4,6 6,7 7,4 | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (7,1) → (5,1) | 4,6 6,7 7,4 | PLAYING |
| 9 | CCW | UP | 1 | Red: (5,1) → (5,2) | 4,6 6,7 7,4 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (5,2) → (1,2) | 4,6 6,7 7,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 7/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 5 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_086.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 9 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 087 — "Ice Spring"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_087` |
| Display name | Ice Spring |
| World | 9 — SPRING |
| Position in world | Level 7 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 1 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#....##.#
#..#....#
#.......#
#.....#r#
#......##
#...#O..#
#R.R..Cr#
#########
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
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (7,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (7,6) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CCW → CCW → CCW → CW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (7,1); Red: (7,3) → (7,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,1) → (1,1); Red: (7,2) → (1,2) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,1) → (1,3); Red: (1,2) → (1,4) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: stays (1,3); Red: (1,4) → (5,4) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (1,3) → (1,1); Red: (5,4) → (5,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (6,1); Red: (5,1) → (7,1) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (6,1) → (6,3); Red: (7,1) → (7,7) | 7,6 | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (6,3) → (3,3); Red: (7,7) → (6,7) | 7,6 | PLAYING |
| 9 | CCW | UP | 1 | Red: (3,3) → (3,7); Red: stays (6,7) | 7,6 | PLAYING |
| 10 | CCW | RIGHT | 1 | Red: (3,7) → (4,7); Red: (6,7) → (7,7) | 7,6 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 5 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_087.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 088 — "Rebound Coast"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_088` |
| Display name | Rebound Coast |
| World | 9 — SPRING |
| Position in world | Level 8 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, ice, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 7/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#...I#..#
#...C..##
#r#..#.C#
##.#.#..#
#C....I.#
#.....#C#
#r#.#.RR#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `C` | Coin — pass-through collectible |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,7) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (7,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,4) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (6,7) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CCW → CW → CW → CCW → CW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (7,6); Red: stays (7,7) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (7,6); Red: (7,7) → (3,7) | 3,7 6,7 | PLAYING |
| 3 | CCW | UP | 1 | Red: (7,6) → (7,7); Red: stays (3,7) | 3,7 6,7 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (7,7) → (4,7); Red: stays (3,7) | 3,7 6,7 | PLAYING |
| 5 | CW | UP | 1 | Red: (4,7) → (4,6); Red: (3,7) → (3,6) | 3,7 6,7 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (4,6) → (2,6); Red: (3,6) → (1,6) | 3,7 6,7 | PLAYING |
| 7 | CW | UP | 1 | Red: (2,6) → (2,1); Red: stays (1,6) | 2,4 3,7 6,7 | PLAYING |
| 8 | CW | LEFT | 1 | Red: (2,1) → (3,1); Red: (1,6) → (6,2) | 2,4 3,7 5,1 6,7 | PLAYING |
| 9 | CCW | DOWN | 1 | Red: stays (3,1); Red: (6,2) → (6,1) | 2,4 3,7 5,1 6,7 | PLAYING |
| 10 | CW | LEFT | 1 | Red: stays (3,1); Red: (6,1) → (7,1) | 2,4 3,7 5,1 6,7 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Ice deflects a ball 90° clockwise at its landing point. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 7/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 5 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_088.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 4 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 9 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 089 — "Gate Spring"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_089` |
| Display name | Gate Spring |
| World | 9 — SPRING |
| Position in world | Level 9 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, switch/door, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#.#.#..C#
#.rC#.###
##....r.#
#..#.S..#
#.......#
#..#....#
#RD.#.R##
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `S` | Switch — opens every door while occupied |
| `D` | Door — blocks unless a switch is occupied |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (7,1); Red: (7,6) → (7,5) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,1) → (4,1); Red: (7,5) → (1,5) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (4,1) → (4,2); Red: (1,5) → (1,7) | 1,7 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (4,2) → (2,2); Red: stays (1,7) | 1,7 | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,2) → (2,3); Red: stays (1,7) | 1,7 2,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (2,3) → (3,3); Red: stays (1,7) | 1,7 2,3 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (3,3) → (3,2); Red: (1,7) → (1,5) | 1,7 2,3 | PLAYING |
| 8 | CW | LEFT | 1 | Red: (3,2) → (6,2); Red: (1,5) → (7,5) | 1,7 2,3 | PLAYING |
| 9 | CW | DOWN | 1 | Red: stays (6,2); Red: (7,5) → (7,6) | 1,7 2,3 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (6,2) → (2,2); Red: (7,6) → (3,6) | 1,7 2,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. A ball on a switch opens every door; use it to unlock the route. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 6 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_089.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 10 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 090 — "Final Rebound"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_090` |
| Display name | Final Rebound |
| World | 9 — SPRING |
| Position in world | Level 10 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes, bounce |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 4 |
| Difficulty (heuristic) | 7/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#r#...Or#
#C##...C#
#..##..C#
#....##.#
#.......#
#...C...#
##RR.#..#
#########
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
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,7) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (6,4) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CW → CW → CW → CCW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (7,2); Red: stays (7,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,2) → (3,2); Red: (7,3) → (4,3) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,2) → (3,1); Red: (4,3) → (4,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (3,1) → (5,1); Red: (4,1) → (6,1) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (5,1) → (5,7); Red: (6,1) → (6,7) | 6,4 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (5,7) → (6,7); Red: (6,7) → (7,7) | 6,4 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,7) → (6,1); Red: (7,7) → (7,6) | 6,4 | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (6,1) → (1,1); Red: (7,6) → (5,6) | 2,1 6,4 | PLAYING |
| 9 | CCW | UP | 1 | Red: stays (1,1); Red: (5,6) → (5,7) | 2,1 6,4 | PLAYING |
| 10 | CW | RIGHT | 1 | Red: stays (1,1); Red: (5,7) → (1,7) | 2,1 2,7 3,7 6,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully. Bounce rebounds the ball off hard blockers with decaying distance.

### 9. Difficulty Analysis

**Overall (heuristic): 7/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 5 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_090.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 4 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 9 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---
