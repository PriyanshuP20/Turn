# World 8 — THE GATE

> *Switches hold the doors. Hold the switches.*

Levels 071–080. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 071 — "Level 071"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_071` |
| Display name | Level 071 |
| World | 8 — THE GATE |
| Position in world | Level 1 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
########
#r.....#
#......#
#......#
#......#
#......#
#R.....#
########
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
| Red ball `R` | (6,1) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball already against a wall — stays at (6,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (6,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (6,1) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_070 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_072, which extends the board/par further.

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
  "id": "level_071",
  "version": 1,
  "name": "Level 071",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#r.....#",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#R.....#",
        "########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 072 — "Level 072"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_072` |
| Display name | Level 072 |
| World | 8 — THE GATE |
| Position in world | Level 2 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#########
##r.....#
#.......#
#.......#
#.......#
#.......#
#.......#
#.R#....#
#########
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
| Red ball `R` | (7,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (7,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_071 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_073, which extends the board/par further.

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
  "id": "level_072",
  "version": 1,
  "name": "Level 072",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "##r.....#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.R#....#",
        "#########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 073 — "Level 073"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_073` |
| Display name | Level 073 |
| World | 8 — THE GATE |
| Position in world | Level 3 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#########
#.#r....#
#.......#
#.......#
#.......#
#.......#
#.......#
#..R#...#
#########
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
| Red ball `R` | (7,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (7,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_072 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_074, which extends the board/par further.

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
  "id": "level_073",
  "version": 1,
  "name": "Level 073",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#.#r....#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#..R#...#",
        "#########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 074 — "Level 074"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_074` |
| Display name | Level 074 |
| World | 8 — THE GATE |
| Position in world | Level 4 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#########
#..#r...#
#.......#
#.......#
#.......#
#.......#
#.......#
#...R#..#
#########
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
| Red ball `R` | (7,4) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,4) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (7,4) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_073 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_075, which extends the board/par further.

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
  "id": "level_074",
  "version": 1,
  "name": "Level 074",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#..#r...#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#...R#..#",
        "#########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 075 — "Level 075"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_075` |
| Display name | Level 075 |
| World | 8 — THE GATE |
| Position in world | Level 5 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#########
#......r#
#.......#
#.......#
#.......#
#.......#
#.......#
#......R#
#########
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
| Red ball `R` | (7,7) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,7) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,7).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,7) → (1,7).
   → Ball lands on target (1,7). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (7,7) and the target sits at (1,7). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_074 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_076, which extends the board/par further.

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
  "id": "level_075",
  "version": 1,
  "name": "Level 075",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#......r#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#......R#",
        "#########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 076 — "Level 076"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_076` |
| Display name | Level 076 |
| World | 8 — THE GATE |
| Position in world | Level 6 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 2 |
| Optimal moves | 2 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 2 rotations for 3 stars.

### 3. Grid

```
#########
#r......#
#.......#
#.......#
#.......#
#.......#
#.......#
#R......#
#########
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
| Red ball `R` | (7,1) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,1) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball already against a wall — stays at (7,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (7,1) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Teach the player that two rotations in the same direction reorient gravity 180°, sliding a bottom-resting ball up to a target near the top.

**Player insight:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

**Main challenge:** Recognizing which pair of rotations (CW/CW vs CCW/CCW) aligns gravity with the open corridor leading to the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball is already settled against a wall in the start direction; rotating twice flips gravity to the opposite side and carries the ball to the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_075 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_077, which extends the board/par further.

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
  "id": "level_076",
  "version": 1,
  "name": "Level 076",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#r......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#R......#",
        "#########"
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
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 077 — "Level 077"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_077` |
| Display name | Level 077 |
| World | 8 — THE GATE |
| Position in world | Level 7 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 3 |
| Optimal moves | 3 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 3 rotations for 3 stars.

### 3. Grid

```
#####
#..r#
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
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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
3. CCW

**Solution:** CW → CW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (3,1) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 3 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 5×5 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_076 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 3

**Next level setup:** Prepares the player for level_078, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 3 |
| Maximum moves | 3 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 3 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_077",
  "version": 1,
  "name": "Level 077",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#..r#",
        "#...#",
        "#R#.#",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 3,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 078 — "Level 078"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_078` |
| Display name | Level 078 |
| World | 8 — THE GATE |
| Position in world | Level 8 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 3 |
| Optimal moves | 3 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 3 rotations for 3 stars.

### 3. Grid

```
######
##..r#
#....#
#....#
#.R#.#
######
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
| Red ball `R` | (4,2) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,4) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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
3. CCW

**Solution:** CW → CW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,2) → (1,2).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,2) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (4,2) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 4 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 6×6 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_077 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 3

**Next level setup:** Prepares the player for level_079, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 3 |
| Maximum moves | 3 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 3 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_078",
  "version": 1,
  "name": "Level 078",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "##..r#",
        "#....#",
        "#....#",
        "#.R#.#",
        "######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 3,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 079 — "Level 079"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_079` |
| Display name | Level 079 |
| World | 8 — THE GATE |
| Position in world | Level 9 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 3 |
| Optimal moves | 3 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 3 rotations for 3 stars.

### 3. Grid

```
######
#.r#.#
#....#
#....#
#...R#
######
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
| Red ball `R` | (4,4) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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
3. CCW

**Solution:** CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (4,4) → (4,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (4,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (4,4) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 4 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 6×6 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_078 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 3

**Next level setup:** Prepares the player for level_080, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 3 |
| Maximum moves | 3 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 3 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_079",
  "version": 1,
  "name": "Level 079",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#.r#.#",
        "#....#",
        "#....#",
        "#...R#",
        "######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 3,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---

## Level 080 — "Level 080"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_080` |
| Display name | Level 080 |
| World | 8 — THE GATE |
| Position in world | Level 10 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 3 |
| Optimal moves | 3 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 3 rotations for 3 stars.

### 3. Grid

```
#######
#.#..r#
#.....#
#.....#
#.....#
#..R#.#
#######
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
| Red ball `R` | (5,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,5) | Goal | Level is won when the ball rests on this cell |
| Coins | None | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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
3. CCW

**Solution:** CW → CW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,3) → (1,3).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,3) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (5,3) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 5 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_079 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_081, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES (BFS finds this as the shortest; the walled corridor constrains alternatives) |
| Optimal solution known | YES |
| Minimum moves | 3 |
| Maximum moves | 3 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 3 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_080",
  "version": 1,
  "name": "Level 080",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#.#..r#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#..R#.#",
        "#######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 3,
    "allowUndo": true,
    "bounce": false
  }
}
```

### 13. Implementation Notes

- All balls/targets are encoded directly in the `tiles` grid (the `objects` and `targets` arrays are empty in the JSON; `LevelParser` extracts them from the tile characters).
- Coins (n/a) do not affect the win/lose condition; they only contribute to the bonus "Perfect Run" score.
- The board is fully bordered by walls (`#`) so the ball can never slide off the edge.
- Solution verified by `LevelSolver` (BFS) and replayed through `GameEngine` — see `LevelAssetsTest`.


---
