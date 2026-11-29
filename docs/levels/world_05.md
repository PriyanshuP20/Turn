# World 5 — THE ABYSS

> *The void watches. Do not fall.*

Levels 041–050. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 041 — "Edge of Dark"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_041` |
| Display name | Edge of Dark |
| World | 5 — THE ABYSS |
| Position in world | Level 1 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
##.r..#
#..C#.#
#C.C..#
##....#
#.O.R##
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,1) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,4) → (3,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,4) → (3,1) | 3,1 3,3 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (3,1) → (2,1) | 3,1 3,3 | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,1) → (2,3) | 2,3 3,1 3,3 | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (2,3) → (1,3) | 2,3 3,1 3,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 6 |
| Planning required | 7 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_041.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 5 counted move(s) (optimal 6).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 042 — "Void Step"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_042` |
| Display name | Void Step |
| World | 5 — THE ABYSS |
| Position in world | Level 2 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 1 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#.....#
#.O#.##
#r.#..#
##..O.#
#..RC.#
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
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (5,3) → (5,5) | 5,4 | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,5) → (3,5) | 5,4 | PLAYING |
| 3 | CW | UP | 1 | Red: (3,5) → (3,4) | 5,4 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (3,4) → (1,4) | 5,4 | PLAYING |
| 5 | CW | UP | 1 | Red: (1,4) → (1,1) | 5,4 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (3,1) | 5,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 6 |
| Planning required | 7 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_042.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 6 counted move(s) (optimal 6).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 043 — "Hole in One"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_043` |
| Display name | Hole in One |
| World | 5 — THE ABYSS |
| Position in world | Level 3 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#...Cr#
#OC.#.#
#....##
##C...#
#rR..R#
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
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,4) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CCW → CCW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (5,2) → (5,1); Red: (5,5) → (5,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: stays (5,1); Red: (5,2) → (1,2) | 2,2 4,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (5,1) → (5,5); Red: (1,2) → (1,5) | 1,4 2,2 4,2 | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: stays (5,5); Red: (1,5) → (2,5) | 1,4 2,2 4,2 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (5,5) → (5,1); Red: stays (2,5) | 1,4 2,2 4,2 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (5,1); Red: (2,5) → (1,5) | 1,4 2,2 4,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 6 |
| Planning required | 7 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_043.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 6 counted move(s) (optimal 6).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 044 — "Abyss Crossing"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_044` |
| Display name | Abyss Crossing |
| World | 5 — THE ABYSS |
| Position in world | Level 4 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#...rr#
#.#C..#
#..#.##
#C.O#.#
#RCR.O#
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
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (4,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CW → CCW → CCW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (5,1); Red: (5,3) → (5,2) | 5,2 | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Red: (5,2) → (3,2) | 4,1 5,2 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (3,2) → (3,1) | 4,1 5,2 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (3,1) → (2,1) | 4,1 5,2 | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (1,5); Red: stays (2,1) | 4,1 5,2 | PLAYING |
| 6 | CW | RIGHT | 1 | Red: stays (1,5); Red: (2,1) → (1,1) | 4,1 5,2 | PLAYING |
| 7 | CCW | UP | 1 | Red: stays (1,5); Red: (1,1) → (1,4) | 4,1 5,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 6 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 7 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_044.json`: YES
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

## Level 045 — "Narrow Ledge"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_045` |
| Display name | Narrow Ledge |
| World | 5 — THE ABYSS |
| Position in world | Level 5 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
##.O..#
#..O..#
#.....#
#..C.C#
#.r#R##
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (5,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,3) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CCW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,4) → (1,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,4) → (1,5) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,5) → (4,5) | 4,5 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (4,5) → (4,1) | 4,3 4,5 | PLAYING |
| 6 | CW | LEFT | 1 | Red: (4,1) → (5,1) | 4,3 4,5 | PLAYING |
| 7 | CW | DOWN | 1 | Red: (5,1) → (5,2) | 4,3 4,5 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_045.json`: YES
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

## Level 046 — "Falling Coin"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_046` |
| Display name | Falling Coin |
| World | 5 — THE ABYSS |
| Position in world | Level 6 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#O....#
#.#r.C#
#...C##
#.....#
##.CR.#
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,4) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CCW → CCW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (5,4) → (5,2) | 5,3 | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,2) → (3,2) | 5,3 | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,2) → (3,4) | 3,4 5,3 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (3,4) → (1,4) | 3,4 5,3 | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,4) → (1,5) | 3,4 5,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (1,5) → (2,5) | 2,5 3,4 5,3 | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (2,5) → (2,3) | 2,5 3,4 5,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 5 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_046.json`: YES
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

## Level 047 — "Deep Pocket"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_047` |
| Display name | Deep Pocket |
| World | 5 — THE ABYSS |
| Position in world | Level 7 of 10 |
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
#...rr#
#.O.#.#
##.O..#
#...CC#
#R.R..#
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
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,4) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CCW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (5,1) → (5,4); Red: (5,3) → (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,4) → (3,4); Red: (5,5) → (1,5) | 4,4 4,5 | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,4) → (3,5); Red: stays (1,5) | 4,4 4,5 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (3,5) → (2,5); Red: stays (1,5) | 4,4 4,5 | PLAYING |
| 5 | CW | UP | 1 | Red: stays (2,5); Red: (1,5) → (1,1) | 4,4 4,5 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (2,5) → (1,5); Red: stays (1,1) | 4,4 4,5 | PLAYING |
| 7 | CCW | UP | 1 | Red: stays (1,5); Red: (1,1) → (1,4) | 4,4 4,5 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_047.json`: YES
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

## Level 048 — "Two Deep"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_048` |
| Display name | Two Deep |
| World | 5 — THE ABYSS |
| Position in world | Level 8 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 7 |
| Solver optimum | 7 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 1 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **7** rotation action(s); the declared par is **7**. 3★ requires ≤ 7 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#O#r..#
#...C.#
##....#
#r....#
##R.#R#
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
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,4) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CCW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (5,2) → (5,3); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,3) → (1,3); Red: (5,5) → (1,5) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,3) → (1,4); Red: stays (1,5) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,4) → (4,4); Red: (1,5) → (5,5) | 2,4 | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (4,4) → (4,1); Red: stays (5,5) | 2,4 | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (4,1); Red: (5,5) → (1,5) | 2,4 | PLAYING |
| 7 | CW | UP | 1 | Red: stays (4,1); Red: (1,5) → (1,3) | 2,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 7 |
| Planning required | 8 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_048.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 6 counted move(s) (optimal 7).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 049 — "Chasm Run"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_049` |
| Display name | Chasm Run |
| World | 5 — THE ABYSS |
| Position in world | Level 9 of 10 |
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
#rr...#
#...#.#
#...O##
#.#..C#
#R.CRC#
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (4,5) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (5,5) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (5,1); Red: (5,4) → (5,2) | 5,3 | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Red: stays (5,2) | 5,3 | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (5,2) → (5,1) | 5,3 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (5,1) → (2,1) | 5,3 | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (1,5); Red: (2,1) → (2,3) | 5,3 | PLAYING |
| 6 | CW | RIGHT | 1 | Red: stays (1,5); Red: (2,3) → (1,3) | 5,3 | PLAYING |
| 7 | CW | UP | 1 | Red: (1,5) → (1,2); Red: (1,3) → (1,1) | 5,3 | WON |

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

- Parses from `app/src/main/assets/levels/level_049.json`: YES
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

## Level 050 — "Abyss Capstone"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_050` |
| Display name | Abyss Capstone |
| World | 5 — THE ABYSS |
| Position in world | Level 10 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#Cr##.#
#...Cr#
#.#.O##
#...#.#
##..RR#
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,4) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (5,4) → (5,2); Red: (5,5) → (5,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,2) → (4,2); Red: (5,3) → (2,3) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (4,2) → (4,1); Red: (2,3) → (2,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (4,1) → (2,1); Red: (2,1) → (1,1) | 1,1 | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,1) → (2,5); Red: (1,1) → (1,2) | 1,1 2,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 5 |
| Planning required | 6 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_050.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 5 counted move(s) (optimal 5).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---
