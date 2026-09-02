# World 3 — THE CROSSING

> *Every turn moves everything.*

Levels 021–030. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 021 — "Level 021"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_021` |
| Display name | Level 021 |
| World | 3 — THE CROSSING |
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
#r.C#
#..C#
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
| Coins | 2 coin(s) at (1,3), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Previous level connection:** Builds on level_020 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_022, which extends the board/par further.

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
  "id": "level_021",
  "version": 1,
  "name": "Level 021",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r.C#",
        "#..C#",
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
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 022 — "Level 022"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_022` |
| Display name | Level 022 |
| World | 3 — THE CROSSING |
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
#r.C#
#..C#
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
| Coins | 2 coin(s) at (1,3), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Previous level connection:** Builds on level_021 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_023, which extends the board/par further.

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
  "id": "level_022",
  "version": 1,
  "name": "Level 022",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r.C#",
        "#..C#",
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
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 023 — "Level 023"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_023` |
| Display name | Level 023 |
| World | 3 — THE CROSSING |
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
#r.C#
#..C#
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
| Coins | 2 coin(s) at (1,3), (2,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Previous level connection:** Builds on level_022 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 2 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_024, which extends the board/par further.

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
  "id": "level_023",
  "version": 1,
  "name": "Level 023",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r.C#",
        "#..C#",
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
- Coins (0/2 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 024 — "Level 024"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_024` |
| Display name | Level 024 |
| World | 3 — THE CROSSING |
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
#.#r#
#..C#
#CCR#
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
| Coins | 3 coin(s) at (2,3), (3,1), (3,2) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 3 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_023 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 3 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_025, which extends the board/par further.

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
  "id": "level_024",
  "version": 1,
  "name": "Level 024",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#.#r#",
        "#..C#",
        "#CCR#",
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
- Coins (1/3 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 025 — "Level 025"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_025` |
| Display name | Level 025 |
| World | 3 — THE CROSSING |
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
#..r#
#C.C#
#.CR#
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
| Coins | 3 coin(s) at (2,1), (2,3), (3,2) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 3 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_024 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 3 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_026, which extends the board/par further.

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
  "id": "level_025",
  "version": 1,
  "name": "Level 025",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#..r#",
        "#C.C#",
        "#.CR#",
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
- Coins (1/3 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 026 — "Level 026"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_026` |
| Display name | Level 026 |
| World | 3 — THE CROSSING |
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
#r..#
#.CC#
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
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | 3 coin(s) at (2,2), (2,3), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 3 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_025 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 3 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_027, which extends the board/par further.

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
  "id": "level_026",
  "version": 1,
  "name": "Level 026",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#.CC#",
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
- Coins (1/3 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 027 — "Level 027"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_027` |
| Display name | Level 027 |
| World | 3 — THE CROSSING |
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
#r..#
#.CC#
#R#C#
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
| Coins | 3 coin(s) at (2,2), (2,3), (3,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 3 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_026 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 3 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_028, which extends the board/par further.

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
  "id": "level_027",
  "version": 1,
  "name": "Level 027",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#.CC#",
        "#R#C#",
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
- Coins (0/3 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 028 — "Level 028"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_028` |
| Display name | Level 028 |
| World | 3 — THE CROSSING |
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
#r..#
#C.C#
#R.C#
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
| Coins | 3 coin(s) at (2,1), (2,3), (3,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 3 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_027 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 3 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_029, which extends the board/par further.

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
  "id": "level_028",
  "version": 1,
  "name": "Level 028",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#C.C#",
        "#R.C#",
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
- Coins (1/3 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 029 — "Level 029"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_029` |
| Display name | Level 029 |
| World | 3 — THE CROSSING |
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
#..r#
#.CC#
#CCR#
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
| Coins | 4 coin(s) at (2,2), (2,3), (3,1), (3,2) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Difficulty rating:** 4 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_028 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_030, which extends the board/par further.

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
  "id": "level_029",
  "version": 1,
  "name": "Level 029",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#..r#",
        "#.CC#",
        "#CCR#",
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
- Coins (1/4 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 030 — "Level 030"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_030` |
| Display name | Level 030 |
| World | 3 — THE CROSSING |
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
#.CC#
#RCC#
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
| Coins | 4 coin(s) at (2,2), (2,3), (3,2), (3,3) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

**Difficulty rating:** 4 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 5×5 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_029 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_031, which extends the board/par further.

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
  "id": "level_030",
  "version": 1,
  "name": "Level 030",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#r..#",
        "#.CC#",
        "#RCC#",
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
- Coins (0/4 collected along the optimal path) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---
