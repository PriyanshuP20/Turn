# World 4 — CROWD

> *Two balls. One world. Choose carefully.*

Levels 031–040. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 031 — "Three's a Crowd"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_031` |
| Display name | Three's a Crowd |
| World | 4 — CROWD |
| Position in world | Level 1 of 10 |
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
#..#r#
##r..#
#..#.#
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
| Red target `r` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,1) → (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (4,3); Red: (4,4) → (1,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (4,3) → (4,4); Red: stays (1,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (4,4) → (2,4); Red: stays (1,4) | — | PLAYING |
| 5 | CW | UP | 1 | Red: (2,4) → (2,2); Red: stays (1,4) | — | WON |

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

- Parses from `app/src/main/assets/levels/level_031.json`: YES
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

## Level 032 — "Packed Hall"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_032` |
| Display name | Packed Hall |
| World | 4 — CROWD |
| Position in world | Level 2 of 10 |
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
#....#
#...##
#...r#
#RR.r#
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (4,1) → (4,3); Red: (4,2) → (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,3) → (1,3); Red: (4,4) → (3,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,3) → (1,1); Red: (3,4) → (3,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (3,1); Red: (3,1) → (4,1) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (3,1) → (3,4); Red: (4,1) → (4,4) | — | WON |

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

- Parses from `app/src/main/assets/levels/level_032.json`: YES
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

## Level 033 — "Triple Block"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_033` |
| Display name | Triple Block |
| World | 4 — CROWD |
| Position in world | Level 3 of 10 |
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
##r#r#
#....#
##RRR#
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,2); Red: stays (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (4,2) → (2,2); Red: (4,3) → (3,3); Red: (4,4) → (1,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: stays (2,2); Red: (3,3) → (3,4); Red: stays (1,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: stays (2,2); Red: (3,4) → (2,4); Red: stays (1,4) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (2,2); Red: stays (2,4); Red: (1,4) → (1,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 5 |
| Planning required | 5 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_033.json`: YES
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

## Level 034 — "Tight Quarters"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_034` |
| Display name | Tight Quarters |
| World | 4 — CROWD |
| Position in world | Level 4 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#..###
#..rr#
###r.#
#RRR##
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (4,1); Red: stays (4,2); Red: stays (4,3) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: stays (4,1); Red: stays (4,2); Red: (4,3) → (2,3) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (4,1) → (4,2); Red: (4,2) → (4,3); Red: (2,3) → (2,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: stays (4,2); Red: (4,3) → (2,3); Red: stays (2,4) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (4,2) → (4,3); Red: stays (2,3); Red: stays (2,4) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (4,3) → (3,3); Red: stays (2,3); Red: stays (2,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_034.json`: YES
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

## Level 035 — "Shoulder Room"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_035` |
| Display name | Shoulder Room |
| World | 4 — CROWD |
| Position in world | Level 5 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##.rr#
##..##
#.#.r#
#.RRR#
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (4,2) → (4,1); Red: (4,3) → (4,2); Red: (4,4) → (4,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (4,1) → (3,1); Red: stays (4,2); Red: (4,3) → (1,3) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: stays (3,1); Red: (4,2) → (4,4); Red: (1,3) → (1,4) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (3,1) → (4,1); Red: stays (4,4); Red: stays (1,4) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (4,1) → (4,3); Red: stays (4,4); Red: stays (1,4) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (4,3) → (1,3); Red: (4,4) → (3,4); Red: stays (1,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_035.json`: YES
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

## Level 036 — "Crowd Control"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_036` |
| Display name | Crowd Control |
| World | 4 — CROWD |
| Position in world | Level 6 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#r....#
#r....#
#.....#
#.#...#
#..#RR#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,4); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,4) → (1,4); Red: (5,5) → (1,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,4) → (1,1); Red: (1,5) → (1,2) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (5,1); Red: (1,2) → (3,2) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: stays (5,1); Red: (3,2) → (3,1) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (5,1) → (2,1); Red: (3,1) → (1,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_036.json`: YES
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

## Level 037 — "Bottleneck"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_037` |
| Display name | Bottleneck |
| World | 4 — CROWD |
| Position in world | Level 7 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#..r.r#
##....#
#r....#
#...#.#
#R#R.R#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: stays (5,1); Red: (5,3) → (5,4); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,1) → (3,1); Red: stays (5,4); Red: (5,5) → (1,5) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,1) → (3,5); Red: (5,4) → (5,5); Red: stays (1,5) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (3,5) → (4,5); Red: stays (5,5); Red: (1,5) → (3,5) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: stays (4,5); Red: (5,5) → (5,3); Red: (3,5) → (3,1) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (4,5) → (1,5); Red: (5,3) → (1,3); Red: stays (3,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_037.json`: YES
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

## Level 038 — "Three Wide"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_038` |
| Display name | Three Wide |
| World | 4 — CROWD |
| Position in world | Level 8 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
##.#.##
#.....#
#r..#.#
#r....#
#rRRR.#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (5,2) → (5,3); Red: (5,3) → (5,4); Red: (5,4) → (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,3) → (2,3); Red: (5,4) → (4,4); Red: (5,5) → (2,5) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,3) → (2,4); Red: (4,4) → (4,5); Red: stays (2,5) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: stays (2,4); Red: (4,5) → (5,5); Red: (2,5) → (4,5) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (2,4) → (2,1); Red: (5,5) → (5,1); Red: (4,5) → (4,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (2,1) → (3,1); Red: stays (5,1); Red: stays (4,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_038.json`: YES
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

## Level 039 — "Jammed Gate"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_039` |
| Display name | Jammed Gate |
| World | 4 — CROWD |
| Position in world | Level 9 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#.r.###
#...#.#
##....#
#r....#
#r.RRR#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,3); Red: stays (5,4); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,3) → (1,3); Red: (5,4) → (3,4); Red: (5,5) → (2,5) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: stays (1,3); Red: (3,4) → (3,5); Red: stays (2,5) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,3) → (5,3); Red: (3,5) → (5,5); Red: (2,5) → (4,5) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (5,3) → (5,1); Red: (5,5) → (5,2); Red: (4,5) → (4,1) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (5,1); Red: (5,2) → (1,2); Red: stays (4,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_039.json`: YES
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

## Level 040 — "Full House"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_040` |
| Display name | Full House |
| World | 4 — CROWD |
| Position in world | Level 10 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 6 |
| Solver optimum | 6 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 3/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **6** rotation action(s); the declared par is **6**. 3★ requires ≤ 6 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
##....#
#....r#
#....r#
#.#..r#
#RR#R##
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,1); Red: stays (5,2); Red: stays (5,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,1) → (2,1); Red: stays (5,2); Red: (5,4) → (1,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (2,1); Red: (5,2) → (5,1); Red: (1,4) → (1,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (2,1); Red: (5,1) → (3,1); Red: stays (1,2) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,1) → (2,5); Red: (3,1) → (3,5); Red: (1,2) → (1,5) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (2,5) → (3,5); Red: (3,5) → (4,5); Red: (1,5) → (2,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction.

### 9. Difficulty Analysis

**Overall (heuristic): 3/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 6 |
| Planning required | 6 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 1 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_040.json`: YES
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
