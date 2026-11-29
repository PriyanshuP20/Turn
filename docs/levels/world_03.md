# World 3 — THE CROSSING

> *Every turn moves everything.*

Levels 021–030. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 021 — "Twin Crossing"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_021` |
| Display name | Twin Crossing |
| World | 3 — THE CROSSING |
| Position in world | Level 1 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 2/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##..##
#.#.n#
##..r#
#.NR.#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Neutral ball `N` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Neutral target `n` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Neutral: (4,2) → (4,1); Red: (4,3) → (4,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Neutral: stays (4,1); Red: (4,2) → (3,2) | — | PLAYING |
| 3 | CCW | UP | 1 | Neutral: (4,1) → (4,4); Red: (3,2) → (3,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Neutral: (4,4) → (3,4); Red: (3,4) → (2,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 2/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 4 |
| Planning required | 4 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_021.json`: YES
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

## Level 022 — "Parallel Lines"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_022` |
| Display name | Parallel Lines |
| World | 3 — THE CROSSING |
| Position in world | Level 2 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 2/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##r..#
#r#..#
#....#
#R.R##
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,1) → (4,2); Red: stays (4,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,2) → (3,2); Red: (4,3) → (1,3) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,2) → (3,1); Red: (1,3) → (1,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (3,1) → (2,1); Red: stays (1,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 2/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 4 |
| Planning required | 4 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_022.json`: YES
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

## Level 023 — "Meeting Point"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_023` |
| Display name | Meeting Point |
| World | 3 — THE CROSSING |
| Position in world | Level 3 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 4 |
| Solver optimum | 4 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 2/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **4** rotation action(s); the declared par is **4**. 3★ requires ≤ 4 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#r.###
#..#r#
#....#
#..RR#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (3,3); Red: (4,4) → (2,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,3) → (3,1); Red: stays (2,4) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (3,1) → (1,1); Red: stays (2,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 2/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 4 |
| Planning required | 4 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_023.json`: YES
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

## Level 024 — "Cross Traffic"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_024` |
| Display name | Cross Traffic |
| World | 3 — THE CROSSING |
| Position in world | Level 4 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#..#.#
##...#
#r...#
#R#rR#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,3) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,1); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,1) → (3,1); Red: (4,4) → (1,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,1) → (3,4); Red: stays (1,4) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (3,4) → (4,4); Red: (1,4) → (3,4) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (4,4) → (4,3); Red: (3,4) → (3,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_024.json`: YES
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

## Level 025 — "Double Shift"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_025` |
| Display name | Double Shift |
| World | 3 — THE CROSSING |
| Position in world | Level 5 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#...r#
#...r#
#.####
#R..R#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (4,1); Red: (4,4) → (4,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (4,1) → (1,1); Red: stays (4,2) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (4,2) → (4,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (4,1) → (2,1) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (1,4); Red: (2,1) → (2,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_025.json`: YES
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

## Level 026 — "Neutral Pair"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_026` |
| Display name | Neutral Pair |
| World | 3 — THE CROSSING |
| Position in world | Level 6 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##.rn#
#..#.#
#.##.#
#.N.R#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Neutral ball `N` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Neutral target `n` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Neutral: (4,2) → (4,1); Red: (4,4) → (4,2) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Neutral: (4,1) → (2,1); Red: stays (4,2) | — | PLAYING |
| 3 | CCW | UP | 1 | Neutral: (2,1) → (2,2); Red: (4,2) → (4,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Neutral: (2,2) → (1,2); Red: (4,4) → (1,4) | — | PLAYING |
| 5 | CCW | UP | 1 | Neutral: (1,2) → (1,3); Red: stays (1,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_026.json`: YES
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

## Level 027 — "Switchback"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_027` |
| Display name | Switchback |
| World | 3 — THE CROSSING |
| Position in world | Level 7 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##..r#
#..r##
#....#
#R.#R#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,1) → (4,2); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,2) → (1,2); Red: (4,4) → (3,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,2); Red: (3,4) → (3,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,2); Red: (3,1) → (2,1) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,2) → (1,4); Red: (2,1) → (2,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_027.json`: YES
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

## Level 028 — "Two Trails"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_028` |
| Display name | Two Trails |
| World | 3 — THE CROSSING |
| Position in world | Level 8 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#rr..#
#.#.##
#...##
#.#RR#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (1,3); Red: stays (4,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,3) → (1,1); Red: (4,4) → (4,3) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (4,3) → (1,3) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: (1,3) → (1,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_028.json`: YES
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

## Level 029 — "Interchange"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_029` |
| Display name | Interchange |
| World | 3 — THE CROSSING |
| Position in world | Level 9 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#.#r.#
#...##
#....#
#r.RR#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (1,3); Red: (4,4) → (3,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,3) → (1,4); Red: stays (3,4) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: stays (1,4); Red: (3,4) → (4,4) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (1,4) → (1,3); Red: (4,4) → (4,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_029.json`: YES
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

## Level 030 — "Shared Orbit"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_030` |
| Display name | Shared Orbit |
| World | 3 — THE CROSSING |
| Position in world | Level 10 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Solver optimum | 5 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **5** rotation action(s); the declared par is **5**. 3★ requires ≤ 5 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#...n#
###.##
#..r##
#R..N#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Neutral ball `N` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Neutral target `n` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,3) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,1) → (4,3); Neutral: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (1,3); Neutral: stays (4,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,3) → (1,1); Neutral: (4,4) → (4,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Neutral: (4,1) → (3,1) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (1,4); Neutral: (3,1) → (3,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_030.json`: YES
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
