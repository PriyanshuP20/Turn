# World 7 — FROST

> *Ice remembers nothing. You slide or you stop.*

Levels 061–070. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 061 — "First Frost"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_061` |
| Display name | First Frost |
| World | 7 — FROST |
| Position in world | Level 1 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#......#
#II#...#
##..#..#
##I..#.#
#r...#.#
#..#.R.#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CW → CW → CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,5) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,6) → (1,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,6) → (1,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (2,1) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (2,1) → (6,2) | — | PLAYING |
| 6 | CCW | RIGHT | 0 | Red: stays (6,2) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,2) → (6,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (6,1) → (5,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 8 |
| Planning required | 8 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_061.json`: YES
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

## Level 062 — "Ice Turn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_062` |
| Display name | Ice Turn |
| World | 7 — FROST |
| Position in world | Level 2 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#......#
#.#....#
#....#.#
#...#..#
#...r.##
#R.#..I#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CCW → CCW → CCW → CCW → CCW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (6,1) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,1) → (1,1) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (1,1) → (1,6) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,6) → (4,6) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (4,6) → (4,5) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (4,5) → (6,5) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,5) → (6,4) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (6,4) → (5,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 8 |
| Planning required | 8 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_062.json`: YES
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

## Level 063 — "Glacier Path"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_063` |
| Display name | Glacier Path |
| World | 7 — FROST |
| Position in world | Level 3 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 8 |
| Solver optimum | 8 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **8** rotation action(s); the declared par is **8**. 3★ requires ≤ 8 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
##.r.I.#
#r....##
#.#.I.I#
#.###.##
#...#..#
#.RR...#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CW → CW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,2) → (6,5); Red: (6,3) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (1,6); Red: (6,6) → (5,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (1,6) → (1,2); Red: (5,6) → (5,5) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,2); Red: (5,5) → (1,6) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,2); Red: (1,6) → (1,3) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,2) → (2,2); Red: (1,3) → (3,3) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (2,2) → (2,1); Red: stays (3,3) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: stays (2,1); Red: (3,3) → (1,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 8 |
| Planning required | 8 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_063.json`: YES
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

## Level 064 — "Frozen Ledge"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_064` |
| Display name | Frozen Ledge |
| World | 7 — FROST |
| Position in world | Level 4 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#..rr#.#
#I..#..#
#...#..#
#.....I#
#.....##
##IO#RR#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (6,5); Red: stays (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (2,5); Red: stays (6,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (2,5); Red: (6,6) → (6,5) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (2,5); Red: (6,5) → (3,5) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (2,5) → (2,6); Red: (3,5) → (3,6) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (2,6) → (6,2); Red: (3,6) → (5,1) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,2) → (1,1); Red: stays (5,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: stays (1,1); Red: (5,1) → (1,3) | — | PLAYING |
| 9 | CCW | UP | 1 | Red: (1,1) → (1,3); Red: (1,3) → (1,4) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_064.json`: YES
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

## Level 065 — "Cold Slide"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_065` |
| Display name | Cold Slide |
| World | 7 — FROST |
| Position in world | Level 5 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | single-ball gravity slide, holes, ice |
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
#.#..I.#
#..I#r.#
#..I..##
##..I..#
#...O#R#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CW → CW → CW → CCW → CW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,6) → (5,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (5,6) → (5,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: (5,2) → (3,2) | — | PLAYING |
| 5 | CW | UP | 1 | Red: (3,2) → (3,1) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: (3,1) → (1,1) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,1) → (1,6) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (1,6) → (3,6) | — | PLAYING |
| 9 | CCW | DOWN | 1 | Red: (3,6) → (3,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 1-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 2 |
| Rotations (solver optimum) | 9 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_065.json`: YES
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

## Level 066 — "Ice Bend"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_066` |
| Display name | Ice Bend |
| World | 7 — FROST |
| Position in world | Level 6 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.#..###
#.O....#
#.#O#.I#
#r...#.#
#..#...#
#rR.#.R#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `O` | Hole — entering fails the run |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (4,1) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CCW → CW → CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (6,2) → (6,1); Red: (6,6) → (6,5) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,1) → (1,1); Red: (6,5) → (5,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (5,5) → (5,4) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Red: (5,4) → (4,4) | — | PLAYING |
| 5 | CW | UP | 1 | Red: stays (1,1); Red: (4,4) → (4,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,1) → (5,1); Red: (4,1) → (6,1) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (5,1) → (5,2); Red: (6,1) → (6,3) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (5,2) → (4,2); Red: stays (6,3) | — | PLAYING |
| 9 | CW | UP | 1 | Red: (4,2) → (4,1); Red: (6,3) → (6,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 10 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_066.json`: YES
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

## Level 067 — "Snowdrift"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_067` |
| Display name | Snowdrift |
| World | 7 — FROST |
| Position in world | Level 7 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#r.....#
#.#....#
#.#.#..#
#....###
#r....##
#R#R..I#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,3) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CCW → CCW → CW → CW → CCW → CW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (6,1); Red: stays (6,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (6,1) → (1,1); Red: (6,3) → (1,3) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Red: (1,3) → (1,2) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (1,1) → (6,1); Red: stays (1,2) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: stays (6,1); Red: (1,2) → (1,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: stays (6,1); Red: (1,1) → (5,1) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: stays (6,1); Red: (5,1) → (5,5) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (6,1) → (1,1); Red: stays (5,5) | — | PLAYING |
| 9 | CW | UP | 1 | Red: stays (1,1); Red: (5,5) → (5,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 9 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_067.json`: YES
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

## Level 068 — "Frozen Crossing"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_068` |
| Display name | Frozen Crossing |
| World | 7 — FROST |
| Position in world | Level 8 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#..I.rr#
#.#.#..#
#.O###.#
#.....I#
#I....##
#...IRR#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,6) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CW → CW → CW → CW → CCW → CCW → CCW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (6,5); Red: stays (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (4,5); Red: stays (6,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: (4,5) → (4,1); Red: (6,6) → (6,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (4,1) → (5,1); Red: stays (6,1) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: (5,1) → (1,1); Red: stays (6,1) | — | PLAYING |
| 6 | CCW | LEFT | 1 | Red: stays (1,1); Red: (6,1) → (2,1) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: (1,1) → (1,6); Red: stays (2,1) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: stays (1,6); Red: (2,1) → (1,1) | — | PLAYING |
| 9 | CCW | UP | 1 | Red: stays (1,6); Red: (1,1) → (1,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_068.json`: YES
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

## Level 069 — "Winter Turn"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_069` |
| Display name | Winter Turn |
| World | 7 — FROST |
| Position in world | Level 9 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 4/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
##.I...#
#....r##
#.....r#
#....#.#
#.....##
#RR#I.##
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,6) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (6,1); Red: stays (6,2) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,1) → (2,1); Red: (6,2) → (1,2) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: (2,1) → (2,5); Red: (1,2) → (1,6) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Red: (2,5) → (1,5); Red: stays (1,6) | — | PLAYING |
| 5 | CW | UP | 1 | Red: (1,5) → (1,2); Red: (1,6) → (1,3) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: (1,2) → (6,2); Red: (1,3) → (5,3) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (6,2) → (6,1); Red: (5,3) → (5,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Red: (6,1) → (3,1); Red: (5,1) → (2,1) | — | PLAYING |
| 9 | CCW | UP | 1 | Red: (3,1) → (3,6); Red: (2,1) → (2,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 4/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 9 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_069.json`: YES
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

## Level 070 — "Deep Freeze"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_070` |
| Display name | Deep Freeze |
| World | 7 — FROST |
| Position in world | Level 10 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 9 |
| Solver optimum | 9 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, ice |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **9** rotation action(s); the declared par is **9**. 3★ requires ≤ 9 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
########
#.#r...#
#....#.#
##I.#..#
#r.....#
#OI#.I##
##.IRR.#
########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `I` | Ice — one 90° clockwise continuation |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach a matching target |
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

**Sequence:** CW → CW → CW → CCW → CCW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Red: (6,4) → (6,5); Red: (6,5) → (6,6) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (6,5) → (3,5); Red: stays (6,6) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (3,5); Red: (6,6) → (6,2) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (3,5); Red: (6,2) → (2,2) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (3,5) → (3,6); Red: (2,2) → (2,4) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (3,6) → (1,6); Red: (2,4) → (1,4) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: stays (1,6); Red: (1,4) → (1,5) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (1,6) → (4,6); Red: stays (1,5) | — | PLAYING |
| 9 | CCW | DOWN | 1 | Red: (4,6) → (4,1); Red: (1,5) → (1,3) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 6 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 9 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_070.json`: YES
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
