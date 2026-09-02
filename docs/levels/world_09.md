# World 9 — SPRING

> *The world pushes back. Predict the rebound.*

Levels 081–090. This file documents each of the 10 levels in this world using the full 13-section level spec.

## Level 081 — "Level 081"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_081` |
| Display name | Level 081 |
| World | 9 — SPRING |
| Position in world | Level 1 of 10 |
| Board size | 8 × 8 |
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
########
#..#..r#
#......#
#......#
#......#
#......#
#...R#.#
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
| Red ball `R` | (6,4) | Ball | Slides under gravity; must reach the red target |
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

**Solution:** CW → CW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (6,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (6,4) → (1,4).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,4) → (1,6).
   → Ball lands on target (1,6). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (6,4) and the target sits at (1,6). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 6 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_080 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_082, which extends the board/par further.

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
  "id": "level_081",
  "version": 1,
  "name": "Level 081",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#..#..r#",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#...R#.#",
        "########"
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

## Level 082 — "Level 082"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_082` |
| Display name | Level 082 |
| World | 9 — SPRING |
| Position in world | Level 2 of 10 |
| Board size | 9 × 9 |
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
#########
#...#..r#
#.......#
#.......#
#.......#
#.......#
#.......#
#....R#.#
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
3. CCW

**Solution:** CW → CW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,5).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,5) → (1,5).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,5) → (1,7).
   → Ball lands on target (1,7). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 3 |
| Intended | 3 |
| Maximum allowed (par) | 3 |

**Why this solution works:** The ball begins settled at (7,5) and the target sits at (1,7). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Introduce a three-rotation solution where the ball must be shuttled through a corridor that is not aligned with a single 180° flip.

**Player insight:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

**Main challenge:** Planning the intermediate stop correctly so the third rotation routes the ball to the target rather than past it.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** Two rotations position the ball, and a third rotation in the opposite direction slides it the final leg into the target.

### 9. Difficulty Analysis

**Difficulty rating:** 7 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 3 |
| Planning required | 4 |
| Misleading paths | 3 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-3 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_081 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_083, which extends the board/par further.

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
  "id": "level_082",
  "version": 1,
  "name": "Level 082",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#...#..r#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#....R#.#",
        "#########"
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

## Level 083 — "Level 083"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_083` |
| Display name | Level 083 |
| World | 9 — SPRING |
| Position in world | Level 3 of 10 |
| Board size | 5 × 5 |
| Par (maxMoves) | 5 |
| Optimal moves | 5 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 5 rotations for 3 stars.

### 3. Grid

```
#####
#...#
##r.#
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
| Red target `r` | (2,2) | Goal | Level is won when the ball rests on this cell |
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

**Solution:** CW → CW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (3,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (3,2) → (1,2).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,2) → (1,3).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,3) → (2,3).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (2,3) → (2,2).
   → Ball lands on target (2,2). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 5 |
| Intended | 5 |
| Maximum allowed (par) | 5 |

**Why this solution works:** The ball begins settled at (3,2) and the target sits at (2,2). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 5-move sequence with direction changes on a 5×5 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 6 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 2 |
| Number of objects | 1 |
| Number of rotations | 5 |
| Planning required | 6 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-5 level on a 5×5 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_082 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 5

**Next level setup:** Prepares the player for level_084, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 5 |
| Maximum moves | 5 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 5 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_083",
  "version": 1,
  "name": "Level 083",
  "rows": 5,
  "columns": 5,
  "tiles": [
        "#####",
        "#...#",
        "##r.#",
        "#.R##",
        "#####"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 5,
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

## Level 084 — "Level 084"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_084` |
| Display name | Level 084 |
| World | 9 — SPRING |
| Position in world | Level 4 of 10 |
| Board size | 6 × 6 |
| Par (maxMoves) | 5 |
| Optimal moves | 5 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 5 rotations for 3 stars.

### 3. Grid

```
######
#....#
#....#
#.#r.#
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
| Red target `r` | (3,3) | Goal | Level is won when the ball rests on this cell |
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

**Solution:** CW → CW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,3).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,3) → (1,3).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,3) → (1,4).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,4) → (3,4).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (3,4) → (3,3).
   → Ball lands on target (3,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 5 |
| Intended | 5 |
| Maximum allowed (par) | 5 |

**Why this solution works:** The ball begins settled at (4,3) and the target sits at (3,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 5-move sequence with direction changes on a 6×6 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 7 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 5 |
| Planning required | 6 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-5 level on a 6×6 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_083 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 5

**Next level setup:** Prepares the player for level_085, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 5 |
| Maximum moves | 5 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 5 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_084",
  "version": 1,
  "name": "Level 084",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#....#",
        "#....#",
        "#.#r.#",
        "#..R##",
        "######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 5,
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

## Level 085 — "Level 085"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_085` |
| Display name | Level 085 |
| World | 9 — SPRING |
| Position in world | Level 5 of 10 |
| Board size | 7 × 7 |
| Par (maxMoves) | 5 |
| Optimal moves | 5 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 5 rotations for 3 stars.

### 3. Grid

```
#######
#.....#
#.....#
#.....#
#..#r.#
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
| Red target `r` | (4,4) | Goal | Level is won when the ball rests on this cell |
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

**Solution:** CW → CW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,4).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,4) → (1,4).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,4) → (1,5).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,5) → (4,5).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (4,5) → (4,4).
   → Ball lands on target (4,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 5 |
| Intended | 5 |
| Maximum allowed (par) | 5 |

**Why this solution works:** The ball begins settled at (5,4) and the target sits at (4,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 5-move sequence with direction changes on a 7×7 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 8 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 5 |
| Planning required | 6 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-5 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_084 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_086, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 5 |
| Maximum moves | 5 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 5 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_085",
  "version": 1,
  "name": "Level 085",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#.....#",
        "#.....#",
        "#.....#",
        "#..#r.#",
        "#...R##",
        "#######"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 5,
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

## Level 086 — "Level 086"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_086` |
| Display name | Level 086 |
| World | 9 — SPRING |
| Position in world | Level 6 of 10 |
| Board size | 8 × 8 |
| Par (maxMoves) | 5 |
| Optimal moves | 5 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 5 rotations for 3 stars.

### 3. Grid

```
########
#......#
#......#
#......#
#......#
#...#r.#
#....R##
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
| Red ball `R` | (6,5) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (5,5) | Goal | Level is won when the ball rests on this cell |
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

**Solution:** CW → CW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (6,5).
2. **Rotate Clockwise** → gravity = UP. Ball slides (6,5) → (1,5).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,5) → (1,6).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,6) → (5,6).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (5,6) → (5,5).
   → Ball lands on target (5,5). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 5 |
| Intended | 5 |
| Maximum allowed (par) | 5 |

**Why this solution works:** The ball begins settled at (6,5) and the target sits at (5,5). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 5-move sequence with direction changes on a 8×8 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 9 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 8 |
| Number of objects | 1 |
| Number of rotations | 5 |
| Planning required | 6 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-5 level on a 8×8 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_085 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 8×8

**Next level setup:** Prepares the player for level_087, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 5 |
| Maximum moves | 5 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 5 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_086",
  "version": 1,
  "name": "Level 086",
  "rows": 8,
  "columns": 8,
  "tiles": [
        "########",
        "#......#",
        "#......#",
        "#......#",
        "#......#",
        "#...#r.#",
        "#....R##",
        "########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 5,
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

## Level 087 — "Level 087"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_087` |
| Display name | Level 087 |
| World | 9 — SPRING |
| Position in world | Level 7 of 10 |
| Board size | 9 × 9 |
| Par (maxMoves) | 5 |
| Optimal moves | 5 |
| Solvable | YES (BFS-verified) |
| Mechanic | Single-ball gravity slide |
| Bounce physics | False |
| Undo allowed | True |

### 2. Objective

Guide the red ball `R` to the red target `r` by rotating the board. Gravity pulls every ball in the current gravity direction after each rotation; the ball slides until it hits a wall or the board edge. Solve in ≤ 5 rotations for 3 stars.

### 3. Grid

```
#########
#.......#
#.......#
#.......#
#.......#
#.......#
#....#r.#
#.....R##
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
| Red ball `R` | (7,6) | Ball | Slides under gravity; must reach the red target |
| Red target `r` | (6,6) | Goal | Level is won when the ball rests on this cell |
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

**Solution:** CW → CW → CCW → CCW → CCW

**Step-by-step trace:**

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (7,6).
2. **Rotate Clockwise** → gravity = UP. Ball slides (7,6) → (1,6).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,6) → (1,7).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,7) → (6,7).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (6,7) → (6,6).
   → Ball lands on target (6,6). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 5 |
| Intended | 5 |
| Maximum allowed (par) | 5 |

**Why this solution works:** The ball begins settled at (7,6) and the target sits at (6,6). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 5-move sequence with direction changes on a 9×9 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 10 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 10 |
| Number of objects | 1 |
| Number of rotations | 5 |
| Planning required | 6 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-5 level on a 9×9 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_086 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 9×9

**Next level setup:** Prepares the player for level_088, which extends the board/par further.

### 11. Solvability Validation

| Check | Value |
|---|---|
| Solvable | YES |
| Unique solution | Likely YES on a constrained board; larger boards may admit alternative equal-length paths |
| Optimal solution known | YES |
| Minimum moves | 5 |
| Maximum moves | 5 (par; undo allows retry) |
| Deadlock states | None — the board is walled and the ball can always be re-rotated |
| Unreachable states | None |
| Accidental solutions | Unlikely; the walled corridor constrains the ball to the intended path |

**Validation notes:** The in-game BFS solver (`LevelSolver`) finds this solution in 5 moves and replaying it through `GameEngine` results in a WIN. The start position is gravity-settled (verified by `LevelAssetsTest`).

### 12. Level Data

```json
{
  "id": "level_087",
  "version": 1,
  "name": "Level 087",
  "rows": 9,
  "columns": 9,
  "tiles": [
        "#########",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#.......#",
        "#....#r.#",
        "#.....R##",
        "#########"
    ],
  "objects": [],
  "targets": [],
  "rules": {
    "maxMoves": 5,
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

## Level 088 — "Level 088"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_088` |
| Display name | Level 088 |
| World | 9 — SPRING |
| Position in world | Level 8 of 10 |
| Board size | 6 × 6 |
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
######
#..r.#
#....#
#....#
#R#..#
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
| Red ball `R` | (4,1) | Ball | Slides under gravity; must reach the red target |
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (4,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (4,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,4).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,4) → (4,4).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (4,4) → (4,3).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (4,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (4,1) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 6×6 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 8 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 4 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 6×6 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_087 (longer planning)

**New concept:** Longer solution

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Par increases to 6

**Next level setup:** Prepares the player for level_089, which extends the board/par further.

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
  "id": "level_088",
  "version": 1,
  "name": "Level 088",
  "rows": 6,
  "columns": 6,
  "tiles": [
        "######",
        "#..r.#",
        "#....#",
        "#....#",
        "#R#..#",
        "######"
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

## Level 089 — "Level 089"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_089` |
| Display name | Level 089 |
| World | 9 — SPRING |
| Position in world | Level 9 of 10 |
| Board size | 7 × 7 |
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
#######
##..r.#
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,2).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,2) → (1,2).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,2) → (1,5).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,5) → (5,5).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (5,5) → (5,4).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (5,4) → (1,4).
   → Ball lands on target (1,4). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (5,2) and the target sits at (1,4). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 7×7 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 9 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_088 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_090, which extends the board/par further.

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
  "id": "level_089",
  "version": 1,
  "name": "Level 089",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "##..r.#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#.R#..#",
        "#######"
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

## Level 090 — "Level 090"

### 1. Overview

| Field | Value |
|---|---|
| Level ID | `level_090` |
| Display name | Level 090 |
| World | 9 — SPRING |
| Position in world | Level 10 of 10 |
| Board size | 7 × 7 |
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
#######
#..r..#
#.....#
#.....#
#.....#
#R#...#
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
| Red ball `R` | (5,1) | Ball | Slides under gravity; must reach the red target |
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

1. **Rotate Clockwise** → gravity = RIGHT. Ball already against a wall — stays at (5,1).
2. **Rotate Clockwise** → gravity = UP. Ball slides (5,1) → (1,1).
3. **Rotate Counter-Clockwise** → gravity = RIGHT. Ball slides (1,1) → (1,5).
4. **Rotate Counter-Clockwise** → gravity = DOWN. Ball slides (1,5) → (5,5).
5. **Rotate Counter-Clockwise** → gravity = LEFT. Ball slides (5,5) → (5,3).
6. **Rotate Counter-Clockwise** → gravity = UP. Ball slides (5,3) → (1,3).
   → Ball lands on target (1,3). **SOLVED.**

| Metric | Value |
|---|---|
| Optimal | 6 |
| Intended | 6 |
| Maximum allowed (par) | 6 |

**Why this solution works:** The ball begins settled at (5,1) and the target sits at (1,3). The rotation sequence reorients gravity so the ball slides along the open corridors and comes to rest exactly on the target cell. The solver (BFS) confirms this is the shortest possible sequence.

### 8. Puzzle Design Intent

**Core idea:** Combine multiple rotation direction changes to navigate a larger board where no single 180° flip reaches the target.

**Player insight:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

**Main challenge:** Planning a 6-move sequence with direction changes on a 7×7 board without overshooting the target.

**Expected player behavior:** Players typically try a single rotation first, discover the ball either does not move or stops short of the target, then realize a second (or further) rotation is needed to reorient gravity toward the target.

**Intended "Aha!" moment:** The ball must be staged at an intermediate cell before the final gravity direction carries it onto the target.

### 9. Difficulty Analysis

**Difficulty rating:** 9 / 10

| Factor | Rating (1-10) |
|---|---|
| Spatial complexity | 6 |
| Number of objects | 1 |
| Number of rotations | 6 |
| Planning required | 7 |
| Misleading paths | 5 |
| Timing / execution | 1 (no real-time element) |
| New mechanic complexity | 1 |

**Why this level is this difficulty:** A par-6 level on a 7×7 board. The difficulty comes mainly from the number of rotations to plan and the board size giving more candidate paths to evaluate.

### 10. Progression Role

**Previous level connection:** Builds on level_089 (longer planning)

**New concept:** Larger board

**Familiar concept:** Single ball + single target, slide physics, walled border.

**Twist:** Board grows to 7×7

**Next level setup:** Prepares the player for level_091, which extends the board/par further.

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
  "id": "level_090",
  "version": 1,
  "name": "Level 090",
  "rows": 7,
  "columns": 7,
  "tiles": [
        "#######",
        "#..r..#",
        "#.....#",
        "#.....#",
        "#.....#",
        "#R#...#",
        "#######"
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
