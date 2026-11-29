# World 8 — THE GATE

> *Switches hold the doors. Hold the switches.*

Levels 071–080. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 071 — "First Gate"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_071` |
| Display name | First Gate |
| World | 8 — THE GATE |
| Position in world | Level 1 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#r.S...#
#.S....#
#...#.D#
#..#.#.#
#r.....#
#.R.R.##
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `D` | Door — blocks unless a switch is occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,2) → (6,4); Red: (6,4) → (6,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,4) → (4,4); Red: (6,5) → (5,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (4,4); Red: (5,5) → (5,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (4,4); Red: (5,1) → (1,1) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: stays (4,4); Red: (1,1) → (1,6) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (4,4) → (6,4); Red: (1,6) → (2,6) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (6,4) → (6,5); Red: stays (2,6) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (6,5) → (5,5); Red: (2,6) → (1,6) | — | PLAYING |
| 9 | CW | UP | 1 | Red: (5,5) → (5,1); Red: (1,6) → (1,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 9 |
| Misleading paths / hazards | 1 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_071.json`: YES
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

## Level 072 — "Iron Door"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_072` |
| Display name | Iron Door |
| World | 8 — THE GATE |
| Position in world | Level 2 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.....r#
##.#.###
#....S.#
#..r#..#
##D...##
##DRR..#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `D` | Door — blocks unless a switch is occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,6) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (6,3); Red: stays (6,4) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,3) → (3,3); Red: (6,4) → (5,4) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,3) → (3,1); Red: (5,4) → (5,3) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (3,1); Red: (5,3) → (3,3) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (3,1); Red: (3,3) → (3,2) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (3,1); Red: (3,2) → (1,2) | — | PLAYING |
| 7 | CW | UP | 1 | Red: stays (3,1); Red: (1,2) → (1,1) | — | PLAYING |
| 8 | CW | LEFT | 1 | Red: (3,1) → (4,1); Red: stays (1,1) | — | PLAYING |
| 9 | CW | DOWN | 1 | Red: (4,1) → (4,3); Red: (1,1) → (1,6) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 9 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_072.json`: YES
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

## Level 073 — "Switch Room"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_073` |
| Display name | Switch Room |
| World | 8 — THE GATE |
| Position in world | Level 3 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#......#
#.#D...#
#...S.r#
#...####
##.....#
#DR.r#R#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `D` | Door — blocks unless a switch is occupied |
| `S` | Switch — opens every door while occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (6,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CW → CW → CW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (6,2); Red: stays (6,6) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,2) → (3,2); Red: (6,6) → (5,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (3,2) → (3,1); Red: (5,6) → (5,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (3,1) → (1,1); Red: (5,2) → (3,2) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: (3,2) → (3,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (3,1); Red: (3,1) → (4,1) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (3,1) → (3,6); Red: (4,1) → (4,3) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: stays (3,6); Red: (4,3) → (6,3) | — | PLAYING |
| 9 | CW | DOWN | 1 | Red: stays (3,6); Red: (6,3) → (6,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 9 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_073.json`: YES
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

## Level 074 — "Gatekeeper"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_074` |
| Display name | Gatekeeper |
| World | 8 — THE GATE |
| Position in world | Level 4 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.##Srr#
#I....D#
##.....#
#......#
#......#
#R...R.#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `I` | Ice — one 90° clockwise continuation |
| `D` | Door — blocks unless a switch is occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,6) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CW → CCW → CCW → CCW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,1) → (6,5); Red: (6,5) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (1,5); Red: (6,6) → (3,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,5) → (1,4); Red: (3,6) → (3,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,4); Red: (3,2) → (2,2) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,4); Red: (2,2) → (1,1) | — | PLAYING |
| 6 | CCW | LEFT | 0 | Red: stays (1,4); Red: stays (1,1) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,4) → (1,6); Red: stays (1,1) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: stays (1,6); Red: (1,1) → (2,1) | — | PLAYING |
| 9 | CW | DOWN | 1 | Red: stays (1,6); Red: (2,1) → (2,5) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Red: stays (1,6); Red: (2,5) → (1,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 1 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_074.json`: YES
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

## Level 075 — "Hidden Key"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_075` |
| Display name | Hidden Key |
| World | 8 — THE GATE |
| Position in world | Level 5 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#...II.#
#S..#.##
#r.##r.#
##...D.#
##....##
#..#RRS#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `S` | Switch — opens every door while occupied |
| `D` | Door — blocks unless a switch is occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,4) → (6,5); Red: (6,5) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (1,6); Red: stays (6,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,6) → (1,1); Red: (6,6) → (6,4) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (6,4) → (4,4) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: (4,4) → (4,2) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (1,1); Red: (4,2) → (1,2) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,1) → (3,6); Red: (1,2) → (1,6) | — | PLAYING |
| 8 | CW | RIGHT | 0 | Red: stays (3,6); Red: stays (1,6) | — | PLAYING |
| 9 | CW | UP | 1 | Red: (3,6) → (3,5); Red: (1,6) → (1,1) | — | PLAYING |
| 10 | CW | LEFT | 1 | Red: stays (3,5); Red: (1,1) → (3,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 1 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_075.json`: YES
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

## Level 076 — "Double Door"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_076` |
| Display name | Double Door |
| World | 8 — THE GATE |
| Position in world | Level 6 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#DS.S..D#
#...#.r.#
#.....#.#
#....#.r#
###....##
#.......#
#.R.#R..#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `D` | Door — blocks unless a switch is occupied |
| `S` | Switch — opens every door while occupied |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (4,7) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CCW → CCW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (7,2) → (7,3); Red: (7,5) → (7,7) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,3) → (1,3); Red: (7,7) → (6,7) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,3) → (1,6); Red: stays (6,7) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,6) → (2,6); Red: (6,7) → (7,7) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (2,6) → (2,5); Red: (7,7) → (7,5) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (2,5) → (1,5); Red: (7,5) → (5,5) | — | PLAYING |
| 7 | CW | UP | 1 | Red: (1,5) → (1,1); Red: (5,5) → (5,3) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: stays (1,1); Red: (5,3) → (1,3) | — | PLAYING |
| 9 | CCW | UP | 1 | Red: (1,1) → (1,6); Red: (1,3) → (1,7) | — | PLAYING |
| 10 | CCW | RIGHT | 1 | Red: (1,6) → (2,6); Red: (1,7) → (4,7) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_076.json`: YES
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

## Level 077 — "Locked Passage"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_077` |
| Display name | Locked Passage |
| World | 8 — THE GATE |
| Position in world | Level 7 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#...#..S#
#.S...rr#
#.....###
#.##....#
#....#..#
#....O..#
#....RDR#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `O` | Hole — entering fails the run |
| `D` | Door — blocks unless a switch is occupied |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,5) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,7) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,6) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,7) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (7,5) → (7,1); Red: stays (7,7) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,1) → (1,1); Red: (7,7) → (4,7) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (4,7) → (4,4) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (4,4) → (2,4) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (1,3); Red: (2,4) → (2,7) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (1,3) → (3,3); Red: stays (2,7) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (3,3) → (3,5); Red: stays (2,7) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (3,5) → (1,5); Red: (2,7) → (1,7) | — | PLAYING |
| 9 | CCW | UP | 1 | Red: (1,5) → (1,6); Red: stays (1,7) | — | PLAYING |
| 10 | CCW | RIGHT | 1 | Red: (1,6) → (2,6); Red: (1,7) → (2,7) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 3 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_077.json`: YES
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

## Level 078 — "The Gate"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_078` |
| Display name | The Gate |
| World | 8 — THE GATE |
| Position in world | Level 8 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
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

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `D` | Door — blocks unless a switch is occupied |
| `S` | Switch — opens every door while occupied |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CW → CW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (7,3) → (7,4); Red: (7,6) → (7,7) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (7,4) → (3,4); Red: (7,7) → (1,7) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,4) → (3,7); Red: stays (1,7) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (3,7) → (2,7); Red: stays (1,7) | — | PLAYING |
| 5 | CW | UP | 1 | Red: (2,7) → (2,5); Red: (1,7) → (1,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (2,5) → (7,5); Red: stays (1,1) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (7,5) → (7,1); Red: stays (1,1) | — | PLAYING |
| 8 | CW | LEFT | 0 | Red: stays (7,1); Red: stays (1,1) | — | PLAYING |
| 9 | CW | DOWN | 1 | Red: (7,1) → (7,4); Red: stays (1,1) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (7,4) → (3,4); Red: stays (1,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_078.json`: YES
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

## Level 079 — "Open Sesame"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_079` |
| Display name | Open Sesame |
| World | 8 — THE GATE |
| Position in world | Level 9 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#......r#
##.....S#
#...D...#
#.O##...#
#D.Or...#
#S....#.#
#.R#.R..#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `D` | Door — blocks unless a switch is occupied |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,7) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (5,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CW → CCW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (7,2) → (7,1); Red: (7,5) → (7,4) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,1) → (3,1); Red: (7,4) → (5,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (3,1) → (3,3); Red: (5,4) → (5,7) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (3,3) → (1,3); Red: (5,7) → (1,7) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,3) → (1,6); Red: stays (1,7) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (1,6) → (5,6); Red: (1,7) → (7,7) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (5,6) → (5,7); Red: stays (7,7) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (5,7) → (6,7); Red: stays (7,7) | — | PLAYING |
| 9 | CCW | DOWN | 1 | Red: stays (6,7); Red: (7,7) → (7,4) | — | PLAYING |
| 10 | CCW | LEFT | 1 | Red: (6,7) → (1,7); Red: (7,4) → (5,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 6 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_079.json`: YES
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

## Level 080 — "Final Gate"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_080` |
| Display name | Final Gate |
| World | 8 — THE GATE |
| Position in world | Level 10 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice, switch/door |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#Dr.SD..#
#..#....#
#....#..#
#....S..#
##..#.#.#
#r.#....#
#R..#.RI#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `D` | Door — blocks unless a switch is occupied |
| `.` | Empty floor |
| `S` | Switch — opens every door while occupied |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (6,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: stays (7,1); Red: (7,6) → (7,5) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,1) → (6,1); Red: (7,5) → (4,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (6,1); Red: (4,5) → (4,1) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (6,1); Red: (4,1) → (2,1) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (6,1) → (6,2); Red: (2,1) → (2,2) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (6,2) → (7,2); Red: (2,2) → (6,2) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (7,2) → (7,3); Red: stays (6,2) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: stays (7,3); Red: (6,2) → (1,2) | — | PLAYING |
| 9 | CW | UP | 1 | Red: (7,3) → (7,1); Red: stays (1,2) | — | PLAYING |
| 10 | CCW | LEFT | 1 | Red: (7,1) → (6,1); Red: stays (1,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point. A ball on a switch opens every door; use it to unlock the route.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_080.json`: YES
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
