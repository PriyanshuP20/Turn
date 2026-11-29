# World 1 — FIRST LIGHT

> *The world wakes. Gravity is yours.*

Levels 001–010. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 001 — "First Turn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_001` |
| Display name | First Turn |
| World | 1 — FIRST LIGHT |
| Position in world | Level 1 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Solver optimum | 2 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 1/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **2** rotation action(s); the declared par is **2**. 3★ requires ≤ 2 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
##r.#
#...#
#.R##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coins | None | Collectible | No coins on this level |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

### 7. Solver-Verified Solution

**Sequence:** CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,2) → (1,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 1/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 2 |
| Planning required | 2 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_001.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

No coins. Perfect Run reduces to an optimal, undo-free solve.

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

Tutorial level: solvable in 1 counted move despite solver optimum 2, because the first rotation is free.

---

## Level 002 — "Quarter Turn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_002` |
| Display name | Quarter Turn |
| World | 1 — FIRST LIGHT |
| Position in world | Level 2 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Solver optimum | 2 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 1/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **2** rotation action(s); the declared par is **2**. 3★ requires ≤ 2 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#..r#
#...#
#..R#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coins | None | Collectible | No coins on this level |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

### 7. Solver-Verified Solution

**Sequence:** CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,3) → (1,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 1/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 2 |
| Planning required | 2 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_002.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

No coins. Perfect Run reduces to an optimal, undo-free solve.

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

Tutorial level: solvable in 1 counted move despite solver optimum 2, because the first rotation is free.

---

## Level 003 — "Reverse Turn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_003` |
| Display name | Reverse Turn |
| World | 1 — FIRST LIGHT |
| Position in world | Level 3 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Solver optimum | 2 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 1/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **2** rotation action(s); the declared par is **2**. 3★ requires ≤ 2 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#.r.#
#...#
##R##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Coins | None | Collectible | No coins on this level |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

### 7. Solver-Verified Solution

**Sequence:** CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (3,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,2) → (1,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 1/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 2 |
| Planning required | 2 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_003.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

No coins. Perfect Run reduces to an optimal, undo-free solve.

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

Tutorial level: solvable in 1 counted move despite solver optimum 2, because the first rotation is free.

---

## Level 004 — "Corner Step"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_004` |
| Display name | Corner Step |
| World | 1 — FIRST LIGHT |
| Position in world | Level 4 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 3 |
| Solver optimum | 3 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 2/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **3** rotation action(s); the declared par is **3**. 3★ requires ≤ 3 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#####
#..r#
##..#
#R.##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Coins | None | Collectible | No coins on this level |

### 6. Movement / Rotation Rules

**Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo (if allowed).

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

### 7. Solver-Verified Solution

**Sequence:** CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (3,1) → (3,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,2) → (1,2) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,2) → (1,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 2/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 3 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 3 |
| Planning required | 3 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_004.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

No coins. Perfect Run reduces to an optimal, undo-free solve.

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 005 — "Copper Dawn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_005` |
| Display name | Copper Dawn |
| World | 1 — FIRST LIGHT |
| Position in world | Level 5 of 10 |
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
#.#.#
#rC.#
#RC##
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
| Red target `r` | (2,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,2) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (3,1) → (3,2) | 3,2 | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,2) → (2,2) | 2,2 3,2 | PLAYING |
| 3 | CW | UP | 1 | Red: (2,2) → (2,1) | 2,2 3,2 | WON |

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

- Parses from `app/src/main/assets/levels/level_005.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 006 — "Sunlit Coin"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_006` |
| Display name | Sunlit Coin |
| World | 1 — FIRST LIGHT |
| Position in world | Level 6 of 10 |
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
#r.C#
##..#
#R..#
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
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,3) | Collectible | Pass-through; collected for score and Perfect Run |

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

**Sequence:** CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (3,1) → (3,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,3) → (1,3) | 1,3 | PLAYING |
| 3 | CW | UP | 1 | Red: (1,3) → (1,1) | 1,3 | WON |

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

- Parses from `app/src/main/assets/levels/level_006.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 1 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 007 — "Silver Lining"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_007` |
| Display name | Silver Lining |
| World | 1 — FIRST LIGHT |
| Position in world | Level 7 of 10 |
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
#.#.#
##Cr#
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
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (3,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (3,2) → (2,2) | 2,2 | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,2) → (2,3) | 2,2 | WON |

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

- Parses from `app/src/main/assets/levels/level_007.json`: YES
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

## Level 008 — "Twin Coins"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_008` |
| Display name | Twin Coins |
| World | 1 — FIRST LIGHT |
| Position in world | Level 8 of 10 |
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
#rC.#
#.C##
##.R#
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
| 1 | CCW | DOWN | 1 | Red: (3,3) → (3,2) | — | PLAYING |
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

- Parses from `app/src/main/assets/levels/level_008.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 009 — "Crossing Coin"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_009` |
| Display name | Crossing Coin |
| World | 1 — FIRST LIGHT |
| Position in world | Level 9 of 10 |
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
#rC.#
#...#
##RC#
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

**Sequence:** CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (3,2) → (3,3) | 3,3 | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (3,3) → (1,3) | 3,3 | PLAYING |
| 3 | CW | UP | 1 | Red: (1,3) → (1,1) | 1,2 3,3 | WON |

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

- Parses from `app/src/main/assets/levels/level_009.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 010 — "Morning Haul"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_010` |
| Display name | Morning Haul |
| World | 1 — FIRST LIGHT |
| Position in world | Level 10 of 10 |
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
#.#.#
#rC##
##CR#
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
| Red target `r` | (2,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,2) | Collectible | Pass-through; collected for score and Perfect Run |
| Coin `C` | (3,2) | Collectible | Pass-through; collected for score and Perfect Run |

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
| 1 | CCW | DOWN | 1 | Red: (3,3) → (3,2) | 3,2 | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (3,2) → (2,2) | 2,2 3,2 | PLAYING |
| 3 | CW | UP | 1 | Red: (2,2) → (2,1) | 2,2 3,2 | WON |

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

- Parses from `app/src/main/assets/levels/level_010.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 3 counted move(s) (optimal 3).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---
