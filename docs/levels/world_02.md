# World 2 — STONEWORKS

> *Stone rises. Paths narrow.*

Levels 011–020. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 011 — "Stone Passage"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_011` |
| Display name | Stone Passage |
| World | 2 — STONEWORKS |
| Position in world | Level 1 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 3 |
| Solver optimum | 3 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **3** rotation action(s); the declared par is **3**. 3★ requires ≤ 3 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#rC##
##C##
##R.#
#####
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
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,2) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (3,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (3,2) → (1,2) | 1,2 2,2 | PLAYING |
| 3 | CW | UP | 1 | Red: (1,2) → (1,1) | 1,2 2,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 3 |
| Planning required | 4 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_011.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 2 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 012 — "Narrow Seam"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_012` |
| Display name | Narrow Seam |
| World | 2 — STONEWORKS |
| Position in world | Level 2 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 3 |
| Solver optimum | 3 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 1 |
| Difficulty (heuristic) | 2/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **3** rotation action(s); the declared par is **3**. 3★ requires ≤ 3 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
###.#
#Cr##
#R###
#####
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
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,1) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,1) → (2,1) | 2,1 | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,1) → (2,2) | 2,1 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 2/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 3 |
| Planning required | 4 |
| Misleading paths / hazards | 1 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_012.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 2 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 013 — "Twin Alcoves"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_013` |
| Display name | Twin Alcoves |
| World | 2 — STONEWORKS |
| Position in world | Level 3 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 3 |
| Solver optimum | 3 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **3** rotation action(s); the declared par is **3**. 3★ requires ≤ 3 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
###.#
#CCr#
#R###
#####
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
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,1) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,1) → (2,1) | 2,1 | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,1) → (2,3) | 2,1 2,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 3 |
| Planning required | 4 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_013.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 2 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 014 — "Stone Corner"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_014` |
| Display name | Stone Corner |
| World | 2 — STONEWORKS |
| Position in world | Level 4 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#.r##
##CC#
###R#
#####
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
| Red ball `R` | (3,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,3) → (2,3) | 2,3 | PLAYING |
| 3 | CW | UP | 1 | Red: (2,3) → (2,2) | 2,2 2,3 | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (2,2) → (1,2) | 2,2 2,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_014.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 015 — "Blocked Path"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_015` |
| Display name | Blocked Path |
| World | 2 — STONEWORKS |
| Position in world | Level 5 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#C.##
#rC##
##R##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `C` | Coin — pass-through collectible |
| `.` | Empty floor |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,1) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,2) → (1,2) | 2,2 | PLAYING |
| 3 | CW | UP | 1 | Red: (1,2) → (1,1) | 1,1 2,2 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (2,1) | 1,1 2,2 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_015.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 016 — "Chiseled Route"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_016` |
| Display name | Chiseled Route |
| World | 2 — STONEWORKS |
| Position in world | Level 6 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#..#.#
##CC##
##r..#
#.#R##
######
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
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (2,3) | 2,3 | PLAYING |
| 3 | CW | UP | 1 | Red: (2,3) → (2,2) | 2,2 2,3 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (2,2) → (3,2) | 2,2 2,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_016.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 017 — "Three Gems"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_017` |
| Display name | Three Gems |
| World | 2 — STONEWORKS |
| Position in world | Level 7 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#..###
###.##
#CCC.#
#r.#R#
######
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
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,1) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,4) → (3,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,4) → (3,1) | 3,1 3,2 3,3 | PLAYING |
| 4 | CW | LEFT | 1 | Red: (3,1) → (4,1) | 3,1 3,2 3,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_017.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 018 — "Granite Slide"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_018` |
| Display name | Granite Slide |
| World | 2 — STONEWORKS |
| Position in world | Level 8 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#.####
#.##r#
#..CC#
##.R##
######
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
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (3,3) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (3,3) | 3,3 | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,3) → (3,4) | 3,3 3,4 | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (3,4) → (2,4) | 3,3 3,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_018.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 019 — "Quarry Line"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_019` |
| Display name | Quarry Line |
| World | 2 — STONEWORKS |
| Position in world | Level 9 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##..##
##CC##
##.r.#
##R###
######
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,2) → (1,2) | 2,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,2) → (1,3) | 2,2 | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,3) → (3,3) | 2,2 2,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_019.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 020 — "Stone Treasury"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_020` |
| Display name | Stone Treasury |
| World | 2 — STONEWORKS |
| Position in world | Level 10 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, coins |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 3 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#.####
###CC#
#.#.r#
##RC##
######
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (2,4) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,2) → (4,3) | 4,3 | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (2,3) | 2,3 4,3 | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,3) → (2,4) | 2,3 2,4 4,3 | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (2,4) → (3,4) | 2,3 2,4 4,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 4 |
| Planning required | 5 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_020.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 3 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 4 counted move(s) (optimal 4).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---
