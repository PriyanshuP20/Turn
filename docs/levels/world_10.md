# World 10 — SPECTRUM

> *Every color has a home. Find them all.*

Levels 091–100. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 091 — "Level 091"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_091` |
| Display name | Level 091 |
| World | 10 — SPECTRUM |
| Position in world | Level 1 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
########
##..r..#
#......#
#......#
#......#
#......#
#.R#...#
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
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach the red target |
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (6,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (6,2) → (1,2).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,2) → (1,6).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,6) → (6,6).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,6) → (6,4).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (6,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (6,2) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 8×8 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_090 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_092, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_091",
  "version": 1,
  "name": "Level 091",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "##..r..#",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#.R#...#",
        "########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 6,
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

## Level 092 — "Level 092"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_092` |
| Display name | Level 092 |
| World | 10 — SPECTRUM |
| Position in world | Level 2 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
########
#.#..r.#
#......#
#......#
#......#
#......#
#..R#..#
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
| Red ball `R` | (6,3) | Ball | Slides under gravity; must reach the red target |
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (6,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (6,3) → (1,3).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,3) → (1,6).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,6) → (6,6).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,6) → (6,5).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (6,5) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (6,3) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 8×8 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_091 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_093, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_092",
  "version": 1,
  "name": "Level 092",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#.#..r.#",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#..R#..#",
        "########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 6,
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

## Level 093 — "Level 093"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_093` |
| Display name | Level 093 |
| World | 10 — SPECTRUM |
| Position in world | Level 3 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
########
#..r...#
#......#
#......#
#......#
#......#
#R#....#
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (6,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (6,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,6).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,6) → (6,6).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,6) → (6,3).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (6,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (6,1) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 8×8 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_092 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_094, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_093",
  "version": 1,
  "name": "Level 093",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#..r...#",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#R#....#",
        "########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 6,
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

## Level 094 — "Level 094"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_094` |
| Display name | Level 094 |
| World | 10 — SPECTRUM |
| Position in world | Level 4 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
#########
##..r...#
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,2) → (1,2).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,2) → (1,7).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,7) → (7,7).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (7,7) → (7,4).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (7,2) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 9×9 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_093 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_095, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_094",
  "version": 1,
  "name": "Level 094",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "##..r...#",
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
    "maxMoves": 6,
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

## Level 095 — "Level 095"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_095` |
| Display name | Level 095 |
| World | 10 — SPECTRUM |
| Position in world | Level 5 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
#########
#.#..r..#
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,3) → (1,3).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,3) → (1,7).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,7) → (7,7).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (7,7) → (7,5).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,5) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (7,3) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 9×9 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_094 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_096, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_095",
  "version": 1,
  "name": "Level 095",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#.#..r..#",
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
    "maxMoves": 6,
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

## Level 096 — "Level 096"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_096` |
| Display name | Level 096 |
| World | 10 — SPECTRUM |
| Position in world | Level 6 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
#########
#..#..r.#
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
| Red target `r` | (1,6) | Goal | Level is won when the ball rests on this cell |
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,4) → (1,4).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,4) → (1,7).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,7) → (7,7).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (7,7) → (7,6).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,6) → (1,6).
   → Ball lands on target (1,6). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (7,4) and the target sits at (1,6). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 9×9 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_095 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_097, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_096",
  "version": 1,
  "name": "Level 096",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#..#..r.#",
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
    "maxMoves": 6,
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

## Level 097 — "Level 097"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_097` |
| Display name | Level 097 |
| World | 10 — SPECTRUM |
| Position in world | Level 7 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 6 |
| Optimal moves | 6 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 6 rotations for 3 stars.

### 3. Grid

```
#########
#..r....#
#.......#
#.......#
#.......#
#.......#
#.......#
#R#.....#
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
4. CCW
5. CCW
6. CCW

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,7).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,7) → (7,7).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (7,7) → (7,3).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (7,1) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 9×9 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_096 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_098, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 6 |
| Maximum moves | 6 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 6 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_097",
  "version": 1,
  "name": "Level 097",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#..r....#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#R#.....#",
        "#########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 6,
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

## Level 098 — "Level 098"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_098` |
| Display name | Level 098 |
| World | 10 — SPECTRUM |
| Position in world | Level 8 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 8 |
| Optimal moves | 8 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 8 rotations for 3 stars.

### 3. Grid

```
#######
#.r...#
##....#
#....##
#.....#
#.R...#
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

1. CCW
2. CCW
3. CCW
4. CW
5. CCW
6. CCW
7. CCW
8. CCW

**Solution:** CCW → CCW → CCW → CW → CCW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (5,2) → (5,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (5,1) → (3,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (3,1) → (3,4).
4. **Rotate Clockwise** → gravity = UP. Ball slides (3,4) → (1,4).
5. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,4) → (1,5).
6. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,5) → (2,5).
7. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (2,5) → (2,2).
8. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (2,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 8 |
| Intended | 8 |
| Maximum allowed (par) | 8 |

**Why this solution works:** The ball begins settled at (5,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Navigate a large, wall-broken board using a long rotation sequence with several direction changes.

**Player insight:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

**Main challenge:** Sustaining a 8-move plan across a 7×7 board with multiple direction reversals.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 8 |
| Planning required | 9 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-8 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_097 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_099, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 8 |
| Maximum moves | 8 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 8 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_098",
  "version": 1,
  "name": "Level 098",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#.r...#",
        "##....#",
        "#....##",
        "#.....#",
        "#.R...#",
        "#######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 8,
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

## Level 099 — "Level 099"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_099` |
| Display name | Level 099 |
| World | 10 — SPECTRUM |
| Position in world | Level 9 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 10 |
| Optimal moves | 10 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 10 rotations for 3 stars.

### 3. Grid

```
########
#.r.#..#
#......#
##.....#
#....#.#
#..#..##
#.R....#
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
| Red ball `R` | (6,2) | Ball | Slides under gravity; must reach the red target |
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
4. CW
5. CCW
6. CW
7. CW
8. CW
9. CCW
10. CCW

**Solution:** CCW → CCW → CCW → CW → CCW → CW → CW → CW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,2) → (6,1).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (6,1) → (4,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (4,1) → (4,4).
4. **Rotate Clockwise** → gravity = UP. Ball slides (4,4) → (2,4).
5. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (2,4) → (2,6).
6. **Rotate Clockwise** → gravity = UP. Ball slides (2,6) → (1,6).
7. **Rotate Clockwise** → gravity = LEFT. Ball slides (1,6) → (1,5).
8. **Rotate Clockwise** → gravity = DOWN. Ball slides (1,5) → (3,5).
9. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (3,5) → (3,2).
10. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (3,2) → (1,2).
   → Ball lands on target (1,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 10 |
| Intended | 10 |
| Maximum allowed (par) | 10 |

**Why this solution works:** The ball begins settled at (6,2) and the target sits at (1,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Navigate a large, wall-broken board using a long rotation sequence with several direction changes.

**Player insight:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

**Main challenge:** Sustaining a 10-move plan across a 8×8 board with multiple direction reversals.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 10 |
| Planning required | 10 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-10 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_098 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_100, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 10 |
| Maximum moves | 10 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 10 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_099",
  "version": 1,
  "name": "Level 099",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#.r.#..#",
        "#......#",
        "##.....#",
        "#....#.#",
        "#..#..##",
        "#.R....#",
        "########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 10,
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

## Level 100 — "Level 100"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_100` |
| Display name | Level 100 |
| World | 10 — SPECTRUM |
| Position in world | Level 10 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 10 |
| Optimal moves | 10 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 10 rotations for 3 stars.

### 3. Grid

```
#########
#....r.##
#.......#
##..#...#
#.#.....#
#.....#.#
#.......#
#..#.R..#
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
| Red ball `R` | (7,5) | Ball | Slides under gravity; must reach the red target |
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

1. CCW
2. CCW
3. CW
4. CW
5. CCW
6. CW
7. CW
8. CW
9. CCW
10. CW

**Solution:** CCW → CCW → CW → CW → CCW → CW → CW → CW → CCW → CW

**Step-by-step trace:**

1. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (7,5) → (7,4).
2. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (7,4) → (4,4).
3. **Rotate Clockwise** → gravity = LEFT. Ball slides (4,4) → (4,3).
4. **Rotate Clockwise** → gravity = DOWN. Ball slides (4,3) → (6,3).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,3) → (6,1).
6. **Rotate Clockwise** → gravity = DOWN. Ball slides (6,1) → (7,1).
7. **Rotate Clockwise** → gravity = RIGHT. Ball slides (7,1) → (7,2).
8. **Rotate Clockwise** → gravity = UP. Ball slides (7,2) → (5,2).
9. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (5,2) → (5,5).
10. **Rotate Clockwise** → gravity = UP. Ball slides (5,5) → (1,5).
   → Ball lands on target (1,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 10 |
| Intended | 10 |
| Maximum allowed (par) | 10 |

**Why this solution works:** The ball begins settled at (7,5) and the target sits at (1,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Navigate a large, wall-broken board using a long rotation sequence with several direction changes.

**Player insight:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

**Main challenge:** Sustaining a 10-move plan across a 9×9 board with multiple direction reversals.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be walked through a sequence of resting cells, each set up by the previous rotation, to thread between walls.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 10 |
| Planning required | 10 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-10 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_099 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Final level — culmination of all rotation-planning skills.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 10 |
| Maximum moves | 10 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 10 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_100",
  "version": 1,
  "name": "Level 100",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#....r.##",
        "#.......#",
        "##..#...#",
        "#.#.....#",
        "#.....#.#",
        "#.......#",
        "#..#.R..#",
        "#########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 10,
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
