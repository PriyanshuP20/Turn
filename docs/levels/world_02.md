# World 2 — STONEWORKS

> *Stone rises. Paths narrow.*

Levels 011–020. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 011 — "Level 011"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_011` |
| Display name | Level 011 |
| World | 2 — STONEWORKS |
| Position in world | Level 1 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#rC.#
#...#
#R#.#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | 1 coin(s) at (1,2) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,1) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 2 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 1 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_010 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 1 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_012, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_011",
  "version": 1,
  "name": "Level 011",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#rC.#",
        "#...#",
        "#R#.#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/1 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 012 — "Level 012"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_012` |
| Display name | Level 012 |
| World | 2 — STONEWORKS |
| Position in world | Level 2 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#rC.#
#...#
#R..#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | 1 coin(s) at (1,2) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CCW
2. CCW

**Solution:** CCW → CCW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball already against a wall — stays at (3,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (3,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,1) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 2 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 1 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_011 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 1 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_013, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_012",
  "version": 1,
  "name": "Level 012",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#rC.#",
        "#...#",
        "#R..#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/1 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 013 — "Level 013"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_013` |
| Display name | Level 013 |
| World | 2 — STONEWORKS |
| Position in world | Level 3 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
##r.#
#..C#
#CR##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,3), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_012 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_014, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_013",
  "version": 1,
  "name": "Level 013",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "##r.#",
        "#..C#",
        "#CR##",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 014 — "Level 014"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_014` |
| Display name | Level 014 |
| World | 2 — STONEWORKS |
| Position in world | Level 4 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
##r.#
#.C.#
#CR##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,2), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_013 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_015, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_014",
  "version": 1,
  "name": "Level 014",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "##r.#",
        "#.C.#",
        "#CR##",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (1/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 015 — "Level 015"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_015` |
| Display name | Level 015 |
| World | 2 — STONEWORKS |
| Position in world | Level 5 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
##r.#
#C..#
#CR##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,1), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_014 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_016, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_015",
  "version": 1,
  "name": "Level 015",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "##r.#",
        "#C..#",
        "#CR##",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 016 — "Level 016"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_016` |
| Display name | Level 016 |
| World | 2 — STONEWORKS |
| Position in world | Level 6 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#.#r#
#.C.#
#C.R#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,2), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_015 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_017, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_016",
  "version": 1,
  "name": "Level 016",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#.#r#",
        "#.C.#",
        "#C.R#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 017 — "Level 017"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_017` |
| Display name | Level 017 |
| World | 2 — STONEWORKS |
| Position in world | Level 7 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#.#r#
#C..#
#C.R#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,1), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_016 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_018, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_017",
  "version": 1,
  "name": "Level 017",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#.#r#",
        "#C..#",
        "#C.R#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 018 — "Level 018"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_018` |
| Display name | Level 018 |
| World | 2 — STONEWORKS |
| Position in world | Level 8 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#.Cr#
#..C#
#..R#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (1,2), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_017 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_019, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_018",
  "version": 1,
  "name": "Level 018",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#.Cr#",
        "#..C#",
        "#..R#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (1/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 019 — "Level 019"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_019` |
| Display name | Level 019 |
| World | 2 — STONEWORKS |
| Position in world | Level 9 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#r..#
#C.C#
#.R##
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,1), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CCW
2. CCW

**Solution:** CCW → CCW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (3,2) → (3,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (3,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,2) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_018 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_020, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_019",
  "version": 1,
  "name": "Level 019",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#C.C#",
        "#.R##",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (1/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 020 — "Level 020"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_020` |
| Display name | Level 020 |
| World | 2 — STONEWORKS |
| Position in world | Level 10 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide + coins |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#####
#r..#
#C.C#
#R#.#
#####
```

### 4. Grid Legend

| Symbol | Meaning |
|---|---|
| `#` | Wall / blocked |
| `.` | Empty floor |
| `R` | Red ball (player) |
| `r` | Red target (goal) |
| `C` | Coin (collectible, balls pass through) |

### 5. Objects

| Object | Position | Type | Behavior |
|---|---|---|---|
| Red ball `R` | (3,1) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | 2 coin(s) at (2,1), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

### 6. Movement / Rotation Rules

**Available Actions:** Rotate Clockwise (CW), Rotate Counter-Clockwise (CCW), Undo.

**Gravity by rotation:**

| Rotation | Gravity | Balls fall toward |
|---|---|---|
| 0° (start) | DOWN | Higher row numbers (bottom) |
| 90° (1 CW) | RIGHT | Higher column numbers (right) |
| 180° (2 CW / 2 CCW) | UP | Lower row numbers (top) |
| 270° (1 CCW) | LEFT | Lower column numbers (left) |

**Movement behavior:** After each rotation, gravity reorients and the ball slides in a straight line in the new gravity direction until the next cell is a wall or the board edge. Coins are passable (the ball slides through and collects them). The ball starts gravity-settled (resting against a wall in the DOWN direction).

### 7. Intended Solution

**Solution sequence:**

1. CW
2. CW

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (3,1) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 2 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_019 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_021, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 2 |
| Maximum moves | 2 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 2 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_020",
  "version": 1,
  "name": "Level 020",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#C.C#",
        "#R#.#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 2,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (1/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---
