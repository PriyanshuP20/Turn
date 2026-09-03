# World 6 — CONVERGENCE

> *All you've learned, at once.*

Levels 051–060. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 051 — "Level 051"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_051` |
| Display name | Level 051 |
| World | 6 — CONVERGENCE |
| Position in world | Level 1 of 10 |
| Board size | 6 × 6 |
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
######
##r..#
#.CCC#
#C...#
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
| Red target `r` | (1,2) | Goal | Level is won when the ball rests on this cell |
| Coins | 4 coin(s) at (2,2), (2,3), (2,4), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (4,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 6×6 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_050 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_052, which extends the board/par further.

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
  "id": "level_051",
  "version": 1,
  "name": "Level 051",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "##r..#",
        "#.CCC#",
        "#C...#",
        "#.R#.#",
        "######"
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

## Level 052 — "Level 052"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_052` |
| Display name | Level 052 |
| World | 6 — CONVERGENCE |
| Position in world | Level 2 of 10 |
| Board size | 6 × 6 |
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
######
#.#r.#
#.CCC#
#C...#
#..R##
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
| Red ball `R` | (4,3) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (1,3) | Goal | Level is won when the ball rests on this cell |
| Coins | 4 coin(s) at (2,2), (2,3), (2,4), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (4,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 6×6 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_051 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_053, which extends the board/par further.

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
  "id": "level_052",
  "version": 1,
  "name": "Level 052",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#.#r.#",
        "#.CCC#",
        "#C...#",
        "#..R##",
        "######"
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

## Level 053 — "Level 053"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_053` |
| Display name | Level 053 |
| World | 6 — CONVERGENCE |
| Position in world | Level 3 of 10 |
| Board size | 6 × 6 |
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
######
#..#r#
#.CCC#
#C...#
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
| Red target `r` | (1,4) | Goal | Level is won when the ball rests on this cell |
| Coins | 4 coin(s) at (2,2), (2,3), (2,4), (3,1) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (4,4) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 6×6 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_052 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_054, which extends the board/par further.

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
  "id": "level_053",
  "version": 1,
  "name": "Level 053",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#..#r#",
        "#.CCC#",
        "#C...#",
        "#...R#",
        "######"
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

## Level 054 — "Level 054"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_054` |
| Display name | Level 054 |
| World | 6 — CONVERGENCE |
| Position in world | Level 4 of 10 |
| Board size | 6 × 6 |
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
######
#...r#
#CCCC#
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
| Red target `r` | (1,4) | Goal | Level is won when the ball rests on this cell |
| Coins | 4 coin(s) at (2,1), (2,2), (2,3), (2,4) | Collectible | Pass-through; collected for bonus score (Perfect Run) |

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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (4,4) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 2 |

**Why this level is this difficulty:** A par-2 level on a 6×6 board with 4 coin(s). The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_053 (same par-2 double-rotation pattern)

**New concept:** Double-rotation pattern

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** 4 coin(s) to collect for bonus

**Next level setup:** Prepares the player for level_055, which extends the board/par further.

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
  "id": "level_054",
  "version": 1,
  "name": "Level 054",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#...r#",
        "#CCCC#",
        "#....#",
        "#...R#",
        "######"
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

## Level 055 — "Level 055"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_055` |
| Display name | Level 055 |
| World | 6 — CONVERGENCE |
| Position in world | Level 5 of 10 |
| Board size | 7 × 7 |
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
#######
##r...#
#.....#
#.....#
#.....#
#.R#..#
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
| Red ball `R` | (5,2) | Ball | Slides under gravity; must reach the red target |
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_054 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_056, which extends the board/par further.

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
  "id": "level_055",
  "version": 1,
  "name": "Level 055",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "##r...#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#.R#..#",
        "#######"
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

## Level 056 — "Level 056"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_056` |
| Display name | Level 056 |
| World | 6 — CONVERGENCE |
| Position in world | Level 6 of 10 |
| Board size | 7 × 7 |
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
#######
#.#r..#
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,3) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_055 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_057, which extends the board/par further.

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
  "id": "level_056",
  "version": 1,
  "name": "Level 056",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#.#r..#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#..R#.#",
        "#######"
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

## Level 057 — "Level 057"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_057` |
| Display name | Level 057 |
| World | 6 — CONVERGENCE |
| Position in world | Level 7 of 10 |
| Board size | 7 × 7 |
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
#######
#..#r.#
#.....#
#.....#
#.....#
#...R##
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach the red target |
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,4) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_056 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_058, which extends the board/par further.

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
  "id": "level_057",
  "version": 1,
  "name": "Level 057",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#..#r.#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#...R##",
        "#######"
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

## Level 058 — "Level 058"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_058` |
| Display name | Level 058 |
| World | 6 — CONVERGENCE |
| Position in world | Level 8 of 10 |
| Board size | 7 × 7 |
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
#######
#...#r#
#.....#
#.....#
#.....#
#....R#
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
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach the red target |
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

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,5).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,5) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,5) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_057 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_059, which extends the board/par further.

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
  "id": "level_058",
  "version": 1,
  "name": "Level 058",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#...#r#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#....R#",
        "#######"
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

## Level 059 — "Level 059"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_059` |
| Display name | Level 059 |
| World | 6 — CONVERGENCE |
| Position in world | Level 9 of 10 |
| Board size | 7 × 7 |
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
#######
#....r#
#.....#
#.....#
#.....#
#....R#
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
| Red ball `R` | (5,5) | Ball | Slides under gravity; must reach the red target |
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

**Solution:** CW → CW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,5).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,5) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,5) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_058 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_060, which extends the board/par further.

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
  "id": "level_059",
  "version": 1,
  "name": "Level 059",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#....r#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#....R#",
        "#######"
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

## Level 060 — "Level 060"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_060` |
| Display name | Level 060 |
| World | 6 — CONVERGENCE |
| Position in world | Level 10 of 10 |
| Board size | 7 × 7 |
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
#######
#r.#..#
#.....#
#.....#
#.....#
#...R##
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
| Red ball `R` | (5,4) | Ball | Slides under gravity; must reach the red target |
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

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (5,4) → (5,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (5,1) → (1,1).
   → Ball lands on target (1,1). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 2 |
| Intended | 2 |
| Maximum allowed (par) | 2 |

**Why this solution works:** The ball begins settled at (5,4) and the target sits at (1,1). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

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
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 2 |
| Planning required | 3 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-2 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_059 (same par-2 double-rotation pattern)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_061, which extends the board/par further.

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
  "id": "level_060",
  "version": 1,
  "name": "Level 060",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#r.#..#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#...R##",
        "#######"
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
