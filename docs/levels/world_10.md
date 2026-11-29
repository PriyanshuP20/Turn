# World 10 — SPECTRUM

> *Every color has a home. Find them all.*

Levels 091–100. Regenerated from `app/src/main/assets/levels` and the real `LevelSolver`/`GameEngine` on 2026-11-29 after the coin, par, validation and naming remediation.

> **Generated documentation.** Do not hand-edit level data here; update the JSON asset and regenerate this file from the audited asset data.

---
## Level 091 — "Spectrum Start"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_091` |
| Display name | Spectrum Start |
| World | 10 — SPECTRUM |
| Position in world | Level 1 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#y......#
#.......#
#.....#.#
#.......#
#.......#
#.#...#.#
#.g.#YG.#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Yellow ball `Y` | (7,5) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (7,6) | Ball | Slides under gravity; must reach a matching target |
| Yellow target `y` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (7,2) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CW → CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Yellow: stays (7,5); Green: stays (7,6) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Yellow: (7,5) → (1,5); Green: stays (7,6) | — | PLAYING |
| 3 | CCW | UP | 1 | Yellow: (1,5) → (1,7); Green: (7,6) → (7,7) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Yellow: stays (1,7); Green: (7,7) → (2,7) | — | PLAYING |
| 5 | CW | UP | 1 | Yellow: (1,7) → (1,1); Green: (2,7) → (2,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Yellow: (1,1) → (6,1); Green: (2,1) → (7,1) | — | PLAYING |
| 7 | CW | DOWN | 1 | Yellow: stays (6,1); Green: (7,1) → (7,3) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Yellow: (6,1) → (7,1); Green: stays (7,3) | — | PLAYING |
| 9 | CCW | DOWN | 1 | Yellow: stays (7,1); Green: (7,3) → (7,2) | — | PLAYING |
| 10 | CCW | LEFT | 1 | Yellow: (7,1) → (1,1); Green: stays (7,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_091.json`: YES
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

## Level 092 — "Color Cross"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_092` |
| Display name | Color Cross |
| World | 10 — SPECTRUM |
| Position in world | Level 2 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#########
#..r....#
#.......#
#.#.....#
#.......#
#.#.....#
##b.....#
##..R..B#
#########
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (7,4) | Ball | Slides under gravity; must reach a matching target |
| Blue ball `B` | (7,7) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Blue target `b` | (6,2) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CW → CW → CW → CW → CCW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Red: (7,4) → (7,2); Blue: (7,7) → (7,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (7,2) → (6,2); Blue: (7,3) → (1,3) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (6,2); Blue: (1,3) → (1,1) | — | PLAYING |
| 4 | CW | LEFT | 1 | Red: (6,2) → (7,2); Blue: (1,1) → (5,1) | — | PLAYING |
| 5 | CW | DOWN | 1 | Red: (7,2) → (7,7); Blue: stays (5,1) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Red: (7,7) → (1,7); Blue: (5,1) → (1,1) | — | PLAYING |
| 7 | CCW | UP | 1 | Red: stays (1,7); Blue: (1,1) → (1,6) | — | PLAYING |
| 8 | CCW | RIGHT | 1 | Red: (1,7) → (7,7); Blue: (1,6) → (7,6) | — | PLAYING |
| 9 | CCW | DOWN | 1 | Red: (7,7) → (7,3); Blue: (7,6) → (7,2) | — | PLAYING |
| 10 | CCW | LEFT | 1 | Red: (7,3) → (1,3); Blue: (7,2) → (6,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 2-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 7 |
| Objects (balls + coins) | 3 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_092.json`: YES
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

## Level 093 — "Three Hues"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_093` |
| Display name | Three Hues |
| World | 10 — SPECTRUM |
| Position in world | Level 3 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#....g#
#...ry#
#...###
#.....#
#G.RY.#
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
| Green ball `G` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Yellow ball `Y` | (5,4) | Ball | Slides under gravity; must reach a matching target |
| Green target `g` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CW → CW → CW → CW → CCW → CCW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 1 | Green: (5,1) → (5,3); Red: (5,3) → (5,4); Yellow: (5,4) → (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Green: (5,3) → (1,3); Red: (5,4) → (4,4); Yellow: (5,5) → (4,5) | — | PLAYING |
| 3 | CW | UP | 1 | Green: (1,3) → (1,1); Red: (4,4) → (4,1); Yellow: (4,5) → (4,2) | — | PLAYING |
| 4 | CW | LEFT | 1 | Green: (1,1) → (4,1); Red: (4,1) → (5,1); Yellow: (4,2) → (5,2) | — | PLAYING |
| 5 | CW | DOWN | 1 | Green: (4,1) → (4,5); Red: (5,1) → (5,4); Yellow: (5,2) → (5,5) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Green: stays (4,5); Red: (5,4) → (4,4); Yellow: stays (5,5) | — | PLAYING |
| 7 | CW | UP | 1 | Green: (4,5) → (4,2); Red: (4,4) → (4,1); Yellow: (5,5) → (5,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Green: (4,2) → (1,2); Red: (4,1) → (1,1); Yellow: (5,1) → (2,1) | — | PLAYING |
| 9 | CCW | UP | 1 | Green: (1,2) → (1,5); Red: (1,1) → (1,4); Yellow: (2,1) → (2,5) | — | PLAYING |
| 10 | CCW | RIGHT | 1 | Green: stays (1,5); Red: (1,4) → (2,4); Yellow: stays (2,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_093.json`: YES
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

## Level 094 — "Prism Path"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_094` |
| Display name | Prism Path |
| World | 10 — SPECTRUM |
| Position in world | Level 4 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#r.g.##
#.#..y#
#.....#
#.....#
#Y#G#R#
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
| Yellow ball `Y` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Yellow: stays (5,1); Green: stays (5,3); Red: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Yellow: (5,1) → (1,1); Green: (5,3) → (1,3); Red: (5,5) → (2,5) | — | PLAYING |
| 3 | CW | UP | 1 | Yellow: stays (1,1); Green: (1,3) → (1,2); Red: (2,5) → (2,3) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Yellow: stays (1,1); Green: stays (1,2); Red: (2,3) → (1,3) | — | PLAYING |
| 5 | CCW | UP | 1 | Yellow: (1,1) → (1,2); Green: (1,2) → (1,3); Red: (1,3) → (1,4) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Yellow: stays (1,2); Green: (1,3) → (5,3); Red: (1,4) → (4,4) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Yellow: (1,2) → (1,1); Green: stays (5,3); Red: (4,4) → (4,1) | — | PLAYING |
| 8 | CW | LEFT | 1 | Yellow: (1,1) → (4,1); Green: stays (5,3); Red: (4,1) → (5,1) | — | PLAYING |
| 9 | CW | DOWN | 1 | Yellow: (4,1) → (4,5); Green: stays (5,3); Red: stays (5,1) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Yellow: (4,5) → (2,5); Green: (5,3) → (1,3); Red: (5,1) → (1,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_094.json`: YES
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

## Level 095 — "Color Abyss"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_095` |
| Display name | Color Abyss |
| World | 10 — SPECTRUM |
| Position in world | Level 5 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#r#.#.#
#.g..##
#...#y#
#.....#
#RYG..#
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
| Yellow ball `Y` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (2,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (3,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CCW → CCW → CCW → CCW → CCW → CW → CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 0 | Red: stays (5,1); Yellow: stays (5,2); Green: stays (5,3) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Red: (5,1) → (1,1); Yellow: (5,2) → (2,2); Green: (5,3) → (1,3) | — | PLAYING |
| 3 | CCW | UP | 1 | Red: stays (1,1); Yellow: (2,2) → (2,4); Green: stays (1,3) | — | PLAYING |
| 4 | CCW | RIGHT | 1 | Red: (1,1) → (5,1); Yellow: stays (2,4); Green: (1,3) → (5,3) | — | PLAYING |
| 5 | CCW | DOWN | 1 | Red: stays (5,1); Yellow: (2,4) → (2,1); Green: (5,3) → (5,2) | — | PLAYING |
| 6 | CW | LEFT | 1 | Red: stays (5,1); Yellow: (2,1) → (4,1); Green: stays (5,2) | — | PLAYING |
| 7 | CW | DOWN | 1 | Red: (5,1) → (5,4); Yellow: (4,1) → (4,5); Green: (5,2) → (5,5) | — | PLAYING |
| 8 | CW | RIGHT | 1 | Red: (5,4) → (4,4); Yellow: (4,5) → (3,5); Green: (5,5) → (4,5) | — | PLAYING |
| 9 | CW | UP | 1 | Red: (4,4) → (4,1); Yellow: stays (3,5); Green: (4,5) → (4,2) | — | PLAYING |
| 10 | CCW | LEFT | 1 | Red: (4,1) → (1,1); Yellow: stays (3,5); Green: (4,2) → (2,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 2 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_095.json`: YES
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

## Level 096 — "Frozen Spectrum"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_096` |
| Display name | Frozen Spectrum |
| World | 10 — SPECTRUM |
| Position in world | Level 6 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, ice, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#r..I.#
#....##
#.#..y#
#....g#
#R#G#Y#
#######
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
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Yellow ball `Y` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (3,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (4,5) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Red: stays (5,1); Green: stays (5,3); Yellow: stays (5,5) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Red: (5,1) → (1,1); Green: (5,3) → (1,3); Yellow: (5,5) → (3,5) | — | PLAYING |
| 3 | CW | UP | 1 | Red: stays (1,1); Green: (1,3) → (1,2); Yellow: (3,5) → (3,3) | — | PLAYING |
| 4 | CCW | LEFT | 1 | Red: stays (1,1); Green: stays (1,2); Yellow: (3,3) → (1,3) | — | PLAYING |
| 5 | CCW | UP | 1 | Red: (1,1) → (3,5); Green: (1,2) → (4,5); Yellow: (1,3) → (1,5) | — | PLAYING |
| 6 | CCW | RIGHT | 1 | Red: (3,5) → (4,5); Green: (4,5) → (5,5); Yellow: stays (1,5) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Red: (4,5) → (4,1); Green: stays (5,5); Yellow: (1,5) → (1,1) | — | PLAYING |
| 8 | CW | LEFT | 1 | Red: (4,1) → (5,1); Green: stays (5,5); Yellow: (1,1) → (4,1) | — | PLAYING |
| 9 | CW | DOWN | 1 | Red: stays (5,1); Green: stays (5,5); Yellow: (4,1) → (4,5) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Red: (5,1) → (1,1); Green: (5,5) → (4,5); Yellow: (4,5) → (3,5) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 3-ball slide under a changing gravity direction. Ice deflects a ball 90° clockwise at its landing point. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 4 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_096.json`: YES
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

## Level 097 — "Rainbow Coins"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_097` |
| Display name | Rainbow Coins |
| World | 10 — SPECTRUM |
| Position in world | Level 7 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
##g###
#y.Cb#
#r.#C#
#YGRB#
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
| Yellow ball `Y` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Blue ball `B` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Green target `g` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (2,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Blue target `b` | (2,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (2,3) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CW → CW → CW → CCW → CCW → CCW → CW → CW → CW → CCW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Yellow: stays (4,1); Green: stays (4,2); Red: stays (4,3); Blue: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Yellow: (4,1) → (2,1); Green: (4,2) → (1,2); Red: stays (4,3); Blue: (4,4) → (2,4) | 3,4 | PLAYING |
| 3 | CW | UP | 1 | Yellow: stays (2,1); Green: stays (1,2); Red: (4,3) → (4,1); Blue: (2,4) → (2,2) | 2,3 3,4 | PLAYING |
| 4 | CCW | LEFT | 1 | Yellow: stays (2,1); Green: stays (1,2); Red: (4,1) → (3,1); Blue: stays (2,2) | 2,3 3,4 | PLAYING |
| 5 | CCW | UP | 1 | Yellow: (2,1) → (2,3); Green: stays (1,2); Red: (3,1) → (3,2); Blue: (2,2) → (2,4) | 2,3 3,4 | PLAYING |
| 6 | CCW | RIGHT | 1 | Yellow: stays (2,3); Green: (1,2) → (3,2); Red: (3,2) → (4,2); Blue: (2,4) → (4,4) | 2,3 3,4 | PLAYING |
| 7 | CW | DOWN | 1 | Yellow: (2,3) → (2,4); Green: stays (3,2); Red: (4,2) → (4,3); Blue: stays (4,4) | 2,3 3,4 | PLAYING |
| 8 | CW | RIGHT | 1 | Yellow: stays (2,4); Green: (3,2) → (1,2); Red: stays (4,3); Blue: (4,4) → (3,4) | 2,3 3,4 | PLAYING |
| 9 | CW | UP | 1 | Yellow: (2,4) → (2,1); Green: stays (1,2); Red: (4,3) → (4,1); Blue: stays (3,4) | 2,3 3,4 | PLAYING |
| 10 | CCW | LEFT | 1 | Yellow: stays (2,1); Green: stays (1,2); Red: (4,1) → (3,1); Blue: (3,4) → (2,4) | 2,3 3,4 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 4-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_097.json`: YES
- Solver finds a win within 60 actions: YES
- Replaying the solver solution through `GameEngine` wins: YES
- Declared par equals solver optimum: YES
- Start state is gravity-settled: YES (covered by `LevelAssetsTest`)
- LevelValidator reports no errors: YES

### 11. Coins and Perfect Run

All 2 coin(s) are collectable on a winning run within the optimal move count. Perfect Run possible at 9 counted move(s) (optimal 10).

### 12. Test Command

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

### 13. Known Issues / Notes

None found in the 2026-11-29 audit.

---

## Level 098 — "Bouncing Colors"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_098` |
| Display name | Bouncing Colors |
| World | 10 — SPECTRUM |
| Position in world | Level 8 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, bounce, multi-color |
| Bounce physics | True |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#rgyb#
#.#..#
#....#
#BGYR#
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
| Blue ball `B` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Yellow ball `Y` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Red target `r` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (1,2) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Blue target `b` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CW → CW → CW → CW → CW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Blue: stays (4,1); Green: stays (4,2); Yellow: stays (4,3); Red: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Blue: (4,1) → (1,1); Green: (4,2) → (3,2); Yellow: (4,3) → (1,3); Red: (4,4) → (1,4) | — | PLAYING |
| 3 | CW | UP | 1 | Blue: stays (1,1); Green: (3,2) → (3,1); Yellow: (1,3) → (1,2); Red: (1,4) → (1,3) | — | PLAYING |
| 4 | CW | LEFT | 1 | Blue: (1,1) → (3,1); Green: (3,1) → (4,1); Yellow: stays (1,2); Red: (1,3) → (4,3) | — | PLAYING |
| 5 | CW | DOWN | 1 | Blue: (3,1) → (3,4); Green: (4,1) → (4,3); Yellow: (1,2) → (1,4); Red: (4,3) → (4,4) | — | PLAYING |
| 6 | CW | RIGHT | 1 | Blue: (3,4) → (2,4); Green: (4,3) → (1,3); Yellow: stays (1,4); Red: (4,4) → (3,4) | — | PLAYING |
| 7 | CW | UP | 1 | Blue: (2,4) → (2,3); Green: (1,3) → (1,1); Yellow: (1,4) → (1,2); Red: (3,4) → (3,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Blue: (2,3) → (1,3); Green: stays (1,1); Yellow: stays (1,2); Red: (3,1) → (2,1) | — | PLAYING |
| 9 | CCW | UP | 1 | Blue: (1,3) → (1,4); Green: (1,1) → (1,2); Yellow: (1,2) → (1,3); Red: stays (2,1) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Blue: stays (1,4); Green: stays (1,2); Yellow: stays (1,3); Red: (2,1) → (1,1) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 4-ball slide under a changing gravity direction. Bounce rebounds the ball off hard blockers with decaying distance. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 0 |
| New mechanic complexity | 4 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_098.json`: YES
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

## Level 099 — "Spectrum Test"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_099` |
| Display name | Spectrum Test |
| World | 10 — SPECTRUM |
| Position in world | Level 9 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, coins, holes, ice, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 2 |
| Difficulty (heuristic) | 6/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
#######
#..gCy#
#...#b#
#O#.#r#
##.CI.#
#GRY.B#
#######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `C` | Coin — pass-through collectible |
| `O` | Hole — entering fails the run |
| `I` | Ice — one 90° clockwise continuation |

Coins are pass-through: a ball collects every coin cell it traverses, not just its final resting cell.

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Green ball `G` | (5,1) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach a matching target |
| Yellow ball `Y` | (5,3) | Ball | Slides under gravity; must reach a matching target |
| Blue ball `B` | (5,5) | Ball | Slides under gravity; must reach a matching target |
| Green target `g` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (1,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Blue target `b` | (2,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (3,5) | Goal | Must be covered by a matching ball (or a neutral) |
| Coin `C` | (1,4) | Collectible | Pass-through; collected for score and Perfect Run |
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

**Sequence:** CCW → CCW → CCW → CCW → CW → CCW → CCW → CW → CW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CCW | DOWN | 1 | Green: stays (5,1); Red: stays (5,2); Yellow: stays (5,3); Blue: (5,5) → (5,4) | — | PLAYING |
| 2 | CCW | LEFT | 1 | Green: stays (5,1); Red: (5,2) → (4,2); Yellow: (5,3) → (1,3); Blue: (5,4) → (1,5) | 4,3 | PLAYING |
| 3 | CCW | UP | 1 | Green: (5,1) → (5,5); Red: (4,2) → (4,5); Yellow: (1,3) → (1,4); Blue: stays (1,5) | 1,4 4,3 | PLAYING |
| 4 | CCW | RIGHT | 1 | Green: stays (5,5); Red: stays (4,5); Yellow: stays (1,4); Blue: (1,5) → (3,5) | 1,4 4,3 | PLAYING |
| 5 | CW | DOWN | 1 | Green: stays (5,5); Red: stays (4,5); Yellow: (1,4) → (1,5); Blue: stays (3,5) | 1,4 4,3 | PLAYING |
| 6 | CCW | RIGHT | 1 | Green: stays (5,5); Red: stays (4,5); Yellow: (1,5) → (2,5); Blue: stays (3,5) | 1,4 4,3 | PLAYING |
| 7 | CCW | DOWN | 1 | Green: (5,5) → (5,1); Red: (4,5) → (4,2); Yellow: stays (2,5); Blue: stays (3,5) | 1,4 4,3 | PLAYING |
| 8 | CW | LEFT | 1 | Green: stays (5,1); Red: (4,2) → (5,2); Yellow: (2,5) → (4,5); Blue: (3,5) → (5,5) | 1,4 4,3 | PLAYING |
| 9 | CW | DOWN | 1 | Green: (5,1) → (5,3); Red: (5,2) → (5,4); Yellow: stays (4,5); Blue: stays (5,5) | 1,4 4,3 | PLAYING |
| 10 | CW | RIGHT | 1 | Green: (5,3) → (1,3); Red: (5,4) → (3,5); Yellow: (4,5) → (1,5); Blue: (5,5) → (2,5) | 1,4 4,3 | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 4-ball slide under a changing gravity direction. Coins add an optional score route; the player may need to choose between the fastest win and full collection. Holes make some routes fatal; plan landings carefully. Ice deflects a ball 90° clockwise at its landing point. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 6/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 5 |
| Objects (balls + coins) | 7 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 4 |
| New mechanic complexity | 5 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_099.json`: YES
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

## Level 100 — "Daybreak"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_100` |
| Display name | Daybreak |
| World | 10 — SPECTRUM |
| Position in world | Level 10 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 10 |
| Solver optimum | 10 |
| Solvable | YES (BFS-verified) |
| Replay result | WON |
| Mechanic | multi-ball gravity slide, holes, multi-color |
| Bounce physics | False |
| Undo allowed | True |
| Coins | 0 |
| Difficulty (heuristic) | 5/10 |

### 2. Objective

Guide every ball to its matching target by rotating the board. The solver-verified optimum is **10** rotation action(s); the declared par is **10**. 3★ requires ≤ 10 counted moves. Coins are optional score pickups; see §11 for Perfect Run status.

### 3. Grid

```
######
#b.yr#
#.#.O#
#.g.##
#BYRG#
######
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall — blocks every ball |
| `.` | Empty floor |
| `O` | Hole — entering fails the run |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Blue ball `B` | (4,1) | Ball | Slides under gravity; must reach a matching target |
| Yellow ball `Y` | (4,2) | Ball | Slides under gravity; must reach a matching target |
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach a matching target |
| Green ball `G` | (4,4) | Ball | Slides under gravity; must reach a matching target |
| Blue target `b` | (1,1) | Goal | Must be covered by a matching ball (or a neutral) |
| Yellow target `y` | (1,3) | Goal | Must be covered by a matching ball (or a neutral) |
| Red target `r` | (1,4) | Goal | Must be covered by a matching ball (or a neutral) |
| Green target `g` | (3,2) | Goal | Must be covered by a matching ball (or a neutral) |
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

**Sequence:** CW → CW → CCW → CW → CW → CW → CCW → CCW → CCW → CW

| Step | Action | Gravity | Counted move | Ball movement | Coins after move | Status |
|---|---|---|---|---|---|---|
| 1 | CW | DOWN | 0 | Blue: stays (4,1); Yellow: stays (4,2); Red: stays (4,3); Green: stays (4,4) | — | PLAYING |
| 2 | CW | RIGHT | 1 | Blue: (4,1) → (1,1); Yellow: (4,2) → (3,2); Red: (4,3) → (1,3); Green: stays (4,4) | — | PLAYING |
| 3 | CCW | UP | 1 | Blue: (1,1) → (1,3); Yellow: (3,2) → (3,3); Red: (1,3) → (1,4); Green: stays (4,4) | — | PLAYING |
| 4 | CW | RIGHT | 1 | Blue: stays (1,3); Yellow: (3,3) → (2,3); Red: stays (1,4); Green: stays (4,4) | — | PLAYING |
| 5 | CW | UP | 1 | Blue: (1,3) → (1,1); Yellow: stays (2,3); Red: (1,4) → (1,2); Green: (4,4) → (4,1) | — | PLAYING |
| 6 | CW | LEFT | 1 | Blue: (1,1) → (3,1); Yellow: (2,3) → (4,3); Red: stays (1,2); Green: stays (4,1) | — | PLAYING |
| 7 | CCW | DOWN | 1 | Blue: stays (3,1); Yellow: (4,3) → (4,2); Red: (1,2) → (1,1); Green: stays (4,1) | — | PLAYING |
| 8 | CCW | LEFT | 1 | Blue: (3,1) → (2,1); Yellow: (4,2) → (3,2); Red: stays (1,1); Green: (4,1) → (3,1) | — | PLAYING |
| 9 | CCW | UP | 1 | Blue: stays (2,1); Yellow: (3,2) → (3,3); Red: (1,1) → (1,4); Green: (3,1) → (3,2) | — | PLAYING |
| 10 | CW | RIGHT | 1 | Blue: (2,1) → (1,1); Yellow: (3,3) → (1,3); Red: stays (1,4); Green: stays (3,2) | — | WON |

> A counted move of `0` means the rotation changed orientation but no ball changed its resting cell; the game does not increment the move counter for that action.

### 8. Puzzle Design Intent

Teach the player to predict a 4-ball slide under a changing gravity direction. Holes make some routes fatal; plan landings carefully. Colors must be matched; neutral balls and targets accept any color.

### 9. Difficulty Analysis

**Overall (heuristic): 5/10.** Derived from board size, ball count, solver optimum and special mechanics; this is a documentation aid, not a player telemetry score.

| Factor | Rating (1–10) |
|---|---|
| Spatial complexity | 4 |
| Objects (balls + coins) | 5 |
| Rotations (solver optimum) | 10 |
| Planning required | 10 |
| Misleading paths / hazards | 2 |
| New mechanic complexity | 3 |

### 10. Validation

- Parses from `app/src/main/assets/levels/level_100.json`: YES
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
