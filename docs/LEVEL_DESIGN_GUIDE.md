# TURN — Level Design Guide

Everything you need to create and modify levels without reading code.

---

## 1. Level File Format

Each level is a JSON file in:

```
app/src/main/assets/levels/level_XXX.json
```

Where `XXX` is a zero-padded number (`001` through `100`).

### Minimal template

```json
{
  "id": "level_001",
  "version": 1,
  "name": "First Fall",
  "rows": 5,
  "columns": 5,
  "tiles": [
    "#####",
    "#..##",
    "#...#",
    "#.Rr#",
    "#####"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 1, "allowUndo": true }
}
```

### Fields

| Field | Type | Required | Description |
|---|---|---|---|
| `id` | String | Yes | Must match filename: `level_001` for `level_001.json` |
| `version` | Int | Yes | Always `1` |
| `name` | String | Yes | Display name shown in-game |
| `rows` | Int | Yes | Number of grid rows (must match `tiles` array length) |
| `columns` | Int | Yes | Number of grid columns (must match the longest tile string length) |
| `tiles` | List\<String\> | Yes | The grid — each string is one row, each character is one cell |
| `objects` | List | Yes | Always `[]` (empty) — balls are encoded in the tile grid |
| `targets` | List | Yes | Always `[]` (empty) — targets are encoded in the tile grid |
| `rules` | Object | Yes | Game rules (see below) |

### Rules object

| Field | Type | Default | Description |
|---|---|---|---|
| `maxMoves` | Int | — | **Required.** The par — minimum rotations to solve. The solver must find a solution in ≤ this many moves. |
| `allowUndo` | Boolean | `true` | Whether the undo button is available |
| `bounce` | Boolean | `false` | If `true`, balls rebound off walls with ~50% restitution instead of stopping |

---

## 2. The Tile Grid

The `tiles` array is the board. Each string is one **row** (top to bottom). Each character in the string is one **column** (left to right).

**Coordinate system:** Row 0 is the top, Column 0 is the left. Position `(row, col)` = `(0, 0)` is the top-left cell.

### Character legend

| Character | Meaning | Notes |
|---|---|---|
| `#` | **Wall** | Blocks balls. Used to shape the level. |
| `.` | **Empty floor** | Balls can slide across this. |
| ` ` (space) | **Empty floor** | Same as `.`. Rows are padded with spaces to equal length. |
| `R` | **Red ball** | Must reach a red target `r`. |
| `r` | **Red target** | Where the red ball needs to land. |
| `B` | **Blue ball** | Must reach a blue target `b`. |
| `b` | **Blue target** | Where the blue ball needs to land. |
| `G` | **Green ball** | Must reach a green target `g`. |
| `g` | **Green target** | Where the green ball needs to land. |
| `Y` | **Yellow ball** | Must reach a yellow target `y`. |
| `y` | **Yellow target** | Where the yellow ball needs to land. |
| `N` | **Neutral ball** | Can match any target color. |
| `n` | **Neutral target** | Accepts any ball color. |
| `O` | **Hole** | Ball falls in and dies → level FAILED. |
| `I` | **Ice** | Ball cannot stop on ice — slides through with a 90° clockwise turn. |
| `S` | **Switch** | When a ball sits on a switch, all doors open. |
| `D` | **Door** | Blocks balls when no switch is pressed. Opens when any ball is on a switch tile. |
| `C` | **Coin** | Collectible — balls pass through. Collected for bonus score. |
| `P` | **Portal** | Teleports a ball to the other portal tile on the board. |
| `M` | **Magnet** | Pulls each ball one cell toward the nearest magnet before gravity acts. |
| `^` | **Wind (up)** | Pushes a ball one cell UP before gravity acts. |
| `v` | **Wind (down)** | Pushes a ball one cell DOWN before gravity acts. |
| `<` | **Wind (left)** | Pushes a ball one cell LEFT before gravity acts. |
| `>` | **Wind (right)** | Pushes a ball one cell RIGHT before gravity acts. |

### Rules for placing elements

- Every level **must have at least one ball** and **at least one target**.
- The number of balls **must equal** the number of targets.
- Balls and targets **cannot overlap** the same cell.
- Balls **cannot start inside a wall** or **inside a hole**.
- Targets **cannot start inside a wall**.
- Multiple balls **cannot share** the same starting cell.
- Multiple targets **cannot share** the same cell.
- The board **must be at least 3×3**.
- The start position **must be gravity-settled** — no ball should be floating (it would fall immediately before the player's first move). In practice, this means balls must already be resting against a wall or floor in the DOWN direction at the start.
- The level **must be solvable** within `maxMoves` rotations.
- The optimal solution **must be ≥ 2 moves** (levels solvable in 1 move are rejected by the validator as "trivial").

---

## 3. How Gravity and Rotation Work

This is the core mechanic. Understanding it is essential for designing levels.

### The board starts at 0° (gravity = DOWN)

At the start of every level, gravity pulls **DOWN** (toward higher row numbers — the bottom of the grid).

### The player rotates the board

There are only two actions:
- **Clockwise (CW)** — rotates the board 90° clockwise
- **Counter-clockwise (CCW)** — rotates the board 90° counter-clockwise

### Gravity changes with rotation

The board rotates on screen, but gravity always pulls toward the physical bottom of the screen. This means the gravity direction **in board coordinates** changes:

| Board rotation | Gravity direction (in board coords) | Balls fall toward... |
|---|---|---|
| 0° (start) | **DOWN** | Higher row numbers (bottom of grid) |
| 90° (1 CW) | **RIGHT** | Higher column numbers (right side of grid) |
| 180° (2 CW or 2 CCW) | **UP** | Lower row numbers (top of grid) |
| 270° (1 CCW) | **LEFT** | Lower column numbers (left side of grid) |

### What happens after each rotation

1. The board rotation changes by 90°.
2. Gravity now pulls in the new direction.
3. **All balls slide** in the gravity direction until they hit a wall, another ball, or the board edge.
4. If a ball slides onto a **hole**, it falls in and the level is **FAILED**.
5. If a ball slides onto a **coin**, it collects it (ball passes through).
6. If a ball slides onto a **portal**, it teleports to the other portal.
7. After all balls settle, the game checks if all targets are covered → **WON**.

### Sliding rules

- Balls slide in a straight line in the gravity direction.
- A ball stops when the next cell in its path is a wall, the board edge, or another ball.
- **All balls move simultaneously** in each physics step — they don't block each other mid-slide because they all move in the same direction.
- Balls slide as far as possible in one step (not one cell at a time).

### Example: how a 2-rotation solution works

Level 003 "Corner":
```
#####
#..r#
#...#
#.#R#
#####
```
- Start: gravity DOWN. Red ball `R` at (3,3) is already resting on the wall below it. Red target `r` at (1,3).
- **Rotate CW** → gravity = RIGHT. Ball at (3,3) slides right → hits wall at (3,4). Ball stays at (3,3). (No movement because it's already against the right wall.)
- **Rotate CW** → gravity = UP. Ball at (3,3) slides up → passes (2,3), (1,3) — lands on target `r` at (1,3). **SOLVED!**

Solution: CW, CW (2 rotations).

---

## 4. Special Tile Mechanics

### Ice (`I`)

When a ball's slide ends on an ice tile, the ball **cannot stop there**. Instead:
1. The ball turns 90° **clockwise** from the gravity direction.
2. It continues sliding in that new perpendicular direction.
3. Only one ice-turn is allowed per physics step (prevents infinite loops).

Example: If gravity is DOWN and a ball lands on ice, it then slides **LEFT** (DOWN rotated 90° CW = LEFT).

### Holes (`O`)

- If a ball slides onto a hole, it falls in and is **removed** from the board.
- The level immediately **FAILS**.
- Holes are permanent — you must route balls around them.

### Switch (`S`) and Door (`D`)

- **Doors block balls** like walls — but only when no switch is pressed.
- When **any ball is sitting on a switch tile**, **all doors open** (become passable).
- The switch state is evaluated at the start of each physics step.
- If a ball rolls off a switch, doors close again.

Design pattern: Place a switch in a path that a ball will roll over, and a door blocking another ball's path. The first ball must land on the switch so the second ball can pass through the door.

### Coins (`C`)

- Balls **pass through** coin tiles (they don't stop on them).
- When a ball passes through or lands on a coin, it's collected.
- Coins are optional — they don't affect win/lose, only bonus score.
- Collecting all coins without undo and within par = "Perfect Run."

### Portals (`P`)

- Place **exactly two** portal tiles on the board.
- When a ball lands on one portal, it teleports to the **other** portal tile.
- The ball appears at the exit portal and then continues settling under gravity.

### Magnets (`M`)

- Before gravity acts, each ball is **pulled one cell** toward the nearest magnet.
- Only one cell of pull per step (gentle, doesn't override gravity entirely).
- The pull only happens if the destination cell is passable and unoccupied.
- The pull prefers the axis (row or column) with the larger distance to the magnet.

### Wind (`^`, `v`, `<`, `>`)

- Wind tiles are **directional** — each tile encodes its push direction:
  - `^` pushes UP, `v` pushes DOWN, `<` pushes LEFT, `>` pushes RIGHT.
- When a ball is sitting on a wind tile at the start of a physics step, it is pushed one cell in the wind's direction **before gravity acts**.
- The push only happens if the destination cell is passable and unoccupied (same rules as magnet pull).
- Applied after magnet pull, so both pre-gravity effects can stack.

### Bounce physics (`rules.bounce: true`)

When bounce is enabled, balls **rebound off walls** instead of stopping:

1. Ball slides in the gravity direction until it hits a wall (distance `d`).
2. Ball bounces back ~50% of `d` cells in the reverse direction.
3. Ball bounces forward ~50 of that, etc.
4. Bounces decay until the distance is < 1 cell.
5. If a ball hits a **hole** during any bounce segment, it falls in → FAILED.

This makes levels much harder because balls don't just stop at walls — they rebound and can reach holes or targets in unexpected ways.

---

## 5. Multi-Color Levels

You can place multiple ball/target pairs of different colors:

```
######
#r#b##
#.#.##
#.#.##
#R#B##
```

This level has a red ball `R` + red target `r`, and a blue ball `B` + blue target `b`.

### Color matching rules

- A red ball can **only** satisfy a red target.
- A blue ball can **only** satisfy a blue target.
- Same for green and yellow.
- A **neutral ball** `N` can satisfy **any** target color.
- A **neutral target** `n` accepts **any** ball color.

### Win condition

The level is solved when **every target** has a ball on it with a matching color (or either is neutral). All targets must be covered simultaneously.

### Design challenge

Multi-color levels are harder because rotating the board moves **all** balls at once. You must find a rotation sequence where every ball ends up on its matching target at the same time.

---

## 6. Board Sizes

Levels can be any size (minimum 3×3). Common sizes in the current campaign:

| Size | Used for | Difficulty range |
|---|---|---|
| 5×5 | Early worlds (1-6) | Par 1-5 |
| 5×6 | Multi-color levels | Par 3-5 |
| 6×6 | Gate/switch levels | Par 5-7 |
| 7×7 | Advanced worlds | Par 5-12 |
| 9×9 | Master levels | Par 7-15 |

**Always border the entire board with walls (`#`)** so balls can't slide off the edge. Every shipped level follows this pattern.

---

## 7. Star Rating System

When a player solves a level, they earn 1-3 stars based on **efficiency** (how many rotations they used):

| Stars | Condition |
|---|---|
| ⭐⭐⭐ (3) | Solved in ≤ optimal moves |
| ⭐⭐ (2) | Solved in optimal + 1 or optimal + 2 moves |
| ⭐ (1) | Solved in more than optimal + 2 moves |

There is also a separate **elegance** rating (smaller stars) based on how few times the player changes rotation direction:

| Elegance | Condition |
|---|---|
| 3 stars | 0 direction changes (all CW or all CCW) |
| 2 stars | ≤ 1 direction change |
| 1 star | More than 1 direction change |

**Perfect Run** = solved in ≤ optimal moves + no undo used + all coins collected.

---

## 8. World Structure

Levels are grouped into **worlds** (chapters) of **5 levels each**:

| World | Levels | Name | Theme |
|---|---|---|---|
| 1 | 001-005 | FIRST LIGHT | Intro — basic gravity and rotation |
| 2 | 006-010 | STONEWORKS | Narrower paths, more walls |
| 3 | 011-015 | THE CROSSING | Multiple balls, combined mechanics |
| 4 | 016-020 | CROWD | Two balls, one world |
| 5 | 021-025 | THE ABYSS | Holes — don't fall in |
| 6 | 026-030 | CONVERGENCE | Everything learned so far |
| 7 | 031-035 | FROST | Ice mechanics |
| 8 | 036-040 | THE GATE | Switches and doors |
| 9 | 041-045 | SPRING | Bounce physics (`bounce: true`) |
| 10 | 046-050 | SPECTRUM | Multi-color routing |
| 11 | 051-055 | THE DEEP | Frost + gates + springs + color combined |
| 12 | 056-060 | MASTERY | Master-level puzzles |
| 13 | 061-065 | THE VOID | Beyond the pattern |
| 14 | 066-070 | THE LABYRINTH | Wall mazes |
| 15 | 071-075 | SUNSET FIELDS | Long turns |
| 16 | 076-080 | THE ORCHARD | Easy mistakes |
| 17 | 081-085 | EMBER PEAKS | High climbs, long falls |
| 18 | 086-090 | MIRROR LAKE | Still water, moving world |
| 19 | 091-095 | THE SPIRE | One tower, every trick |
| 20 | 096-100 | DAYBREAK | The journey ends where it began |

Level 031 is a **secret level** (hidden unless the secret world is unlocked).

---

## 9. Difficulty Progression

For levels to be in increasing order of difficulty, the `maxMoves` (par) should generally **increase or stay steady** within each world, and **increase across worlds**. The current distribution:

```
World  1 (FIRST LIGHT):     1, 1, 2, 2, 2
World  2 (STONEWORKS):      3, 3, 3, 3, 4
World  3 (THE CROSSING):    4, 2, 4, 3, 4       ← not monotonic (012=2 breaks the trend)
World  4 (CROWD):           5, 5, 5, 5, 5
World  5 (THE ABYSS):       5, 5, 5, 7, 7
World  6 (CONVERGENCE):     6, 6, 8, 8, 8
World  7 (FROST):           5, 5, 6, 6, 6       ← 031 is secret (par 5)
World  8 (THE GATE):        5, 6, 6, 7, 7
World  9 (SPRING):          8, 8, 8, 10, 10
World 10 (SPECTRUM):        3, 5, 5, 7, 10      ← 047=3 breaks the trend
World 11 (THE DEEP):        8, 12, 10, 12, 10   ← not monotonic
World 12 (MASTERY):         2, 3, 5, 6, 7       ← 062=2 breaks the trend (and is actually solvable in 1)
World 13 (THE VOID):        4, 5, 6, 7, 8
World 14 (THE LABYRINTH):   10, 7, 8, 6, 10     ← not monotonic
World 15 (SUNSET FIELDS):   8, 10, 10, 12, 14
World 16 (THE ORCHARD):     15, 16, 3, 4, 5     ← 094=3 breaks the trend
World 17 (EMBER PEAKS):     6, 8, 12, 8, 8      ← not monotonic
World 18 (MIRROR LAKE):     7, 10, 12, 12, 14
World 19 (THE SPIRE):       15, 16, 3, 4, 5     ← 094=3 breaks the trend
World 20 (DAYBREAK):        6, 8, 8, 15, —
```

### Issues to fix for monotonic difficulty

1. **World 3, Level 012** (par 2) — drops below the world's par 3-4 range
2. **World 10, Level 047** (par 3) — drops far below the world's par 5-10 range
3. **World 12, Level 062** (par 2, actually solvable in 1) — breaks both the world trend and the minimum-2-moves validator rule
4. **World 14** — par sequence 10, 7, 8, 6, 10 is not monotonic
5. **World 16, Level 094** (par 3) — drops far below the world's par 10-16 range
6. **World 19, Level 094** (par 3) — same issue

---

## 10. Solving Logic (How the Solver Works)

The game includes a **BFS (Breadth-First Search) solver** that finds the optimal solution for every level. This is used to:

1. **Validate levels** — every shipped level must be solvable within its `maxMoves`.
2. **Calculate stars** — the optimal move count determines the 3-star threshold.
3. **Show hints** — the solver's solution can be revealed as a hint.
4. **Show optimal** — after winning, players can see the optimal solution replay.

### How BFS works

1. Start from the initial board state.
2. Try rotating CW → compute the resulting state (balls settle under new gravity).
3. Try rotating CCW → compute the resulting state.
4. For each new state, try both rotations again.
5. Continue until a state is found where all targets are covered (WON).
6. The first solution found (BFS guarantees shortest) is the **optimal** solution.

### What this means for level design

- The solver explores **all possible rotation sequences** up to `maxMoves` deep.
- There are only 2 choices per step (CW or CCW), so the search space is `2^maxMoves`.
- For par 2: 4 states to check. For par 10: ~1024 states. For par 15: ~32768.
- The solver is fast enough for any reasonable par value.
- **If the solver can't solve your level within `maxMoves`, the level is invalid and tests will fail.**

---

## 11. Level Validation Checklist

Before a level will pass the automated tests, it must satisfy ALL of these:

- [ ] `id` matches the filename (e.g., `level_042` in `level_042.json`)
- [ ] `rows` equals the number of strings in the `tiles` array
- [ ] `columns` equals the length of the longest string in `tiles` (all rows padded to this length)
- [ ] Board is at least 3×3
- [ ] At least one ball on the board
- [ ] At least one target on the board
- [ ] Ball count equals target count
- [ ] No ball starts inside a wall or hole
- [ ] No target starts inside a wall
- [ ] No two balls share the same cell
- [ ] No two targets share the same cell
- [ ] No ball and target overlap the same cell
- [ ] The start position is **gravity-settled** (no ball would fall if gravity were applied before the first move — i.e., every ball is already resting against a wall/floor in the DOWN direction)
- [ ] `maxMoves` is set and > 0
- [ ] The level is **solvable** within `maxMoves` rotations
- [ ] The optimal solution is **≥ 2 moves** (1-move solutions are rejected as trivial)
- [ ] Replaying the solver's solution through the game engine results in a WIN

---

## 12. Worked Examples

### Example 1: Simple 1-rotation level (par 1)

```json
{
  "id": "level_001",
  "version": 1,
  "name": "First Fall",
  "rows": 5,
  "columns": 5,
  "tiles": [
    "#####",
    "#..##",
    "#...#",
    "#.Rr#",
    "#####"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 1, "allowUndo": true }
}
```

Grid:
```
#####
#..##
#...#
#.Rr#
#####
```

- Ball `R` at (3,2). Target `r` at (3,3).
- Start: gravity DOWN. Ball is resting on the bottom wall. Settled. ✓
- **Rotate CW** → gravity = RIGHT. Ball at (3,2) slides right → (3,3) lands on target. **SOLVED!**
- Solution: CW (1 rotation).

### Example 2: 2-rotation level (par 2)

```json
{
  "id": "level_003",
  "version": 1,
  "name": "Corner",
  "rows": 5,
  "columns": 5,
  "tiles": [
    "#####",
    "#..r#",
    "#...#",
    "#.#R#",
    "#####"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 2, "allowUndo": true }
}
```

Grid:
```
#####
#..r#
#...#
#.#R#
#####
```

- Ball `R` at (3,3). Target `r` at (1,3).
- Start: gravity DOWN. Ball at (3,3) is resting on bottom wall. Settled. ✓
- **Rotate CW** → gravity = RIGHT. Ball at (3,3) is already against the right wall. No movement.
- **Rotate CW** → gravity = UP. Ball at (3,3) slides up → (2,3) → (1,3) lands on target. **SOLVED!**
- Solution: CW, CW (2 rotations).

### Example 3: Multi-color level (par 3)

```json
{
  "id": "level_047",
  "version": 1,
  "name": "Two Colors",
  "rows": 5,
  "columns": 6,
  "tiles": [
    "######",
    "#r#b##",
    "#.#.##",
    "#.#.##",
    "#R#B##"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 3, "allowUndo": true }
}
```

Grid:
```
######
#r#b##
#.#.##
#.#.##
#R#B##
```

- Red ball `R` at (4,1), red target `r` at (1,1).
- Blue ball `B` at (4,3), blue target `b` at (1,3).
- Both balls are in vertical shafts separated by a wall at column 2.
- Start: gravity DOWN. Both balls resting on bottom wall. Settled. ✓
- Solution requires 3 rotations to guide both balls up to their targets.

### Example 4: Bounce level (par 6, bounce physics)

```json
{
  "id": "level_042",
  "version": 1,
  "name": "Rebound",
  "rows": 5,
  "columns": 5,
  "tiles": [
    "#####",
    "#r..#",
    "#...#",
    "#R..#",
    "#####"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 6, "allowUndo": true, "bounce": true }
}
```

Grid:
```
#####
#r..#
#...#
#R..#
#####
```

- Ball `R` at (3,1). Target `r` at (1,1).
- With bounce physics, the ball rebounds off walls, making it harder to predict where it lands.
- The ball needs to bounce its way up to the target — direct rotation won't work because the ball rebounds past the target.

### Example 5: Switch + Door level (par 6)

```json
{
  "id": "level_038",
  "version": 1,
  "name": "Hold the Door",
  "rows": 6,
  "columns": 6,
  "tiles": [
    "######",
    "#r...#",
    "#D#..#",
    "#.S..#",
    "#....#",
    "#R...#"
  ],
  "objects": [],
  "targets": [],
  "rules": { "maxMoves": 6, "allowUndo": true }
}
```

Grid:
```
######
#r...#
#D#..#
#.S..#
#....#
#R...#
```

- Ball `R` at (5,1). Target `r` at (1,1).
- Door `D` at (2,1) blocks the direct path from ball to target.
- Switch `S` at (3,2) — the ball must pass over this to open the door.
- The player must rotate so the ball lands on the switch, then rotate again so it can pass through the now-open door to reach the target.

---

## 13. Tips for Designing Good Levels

### Start with the solution

1. Decide how many rotations the solution should take (the par).
2. Decide the rotation sequence (e.g., CW, CW or CW, CCW).
3. Place the ball and target such that this exact sequence solves it.
4. Add walls to prevent shorter solutions.
5. Verify no shorter solution exists (the solver will check this).

### Make sure the start is settled

Every ball must be resting against a wall in the DOWN direction at the start. If a ball is floating (e.g., in the middle of an empty room), it will fall before the player's first move, and the test will fail with "start position is not settled."

**Bad** (ball floats):
```
#####
#...#
#.R.#  ← ball will fall to row 3 before the player moves
#...#
#####
```

**Good** (ball rests on floor):
```
#####
#...#
#...#
#.R.#  ← ball is on the bottom row, resting on the wall below
#####
```

### Use walls to control ball paths

Walls are your primary tool for shaping the puzzle. A well-placed wall can:
- Force a ball to take a specific path
- Prevent a ball from reaching a hole
- Create a "corner" that requires multiple rotations to navigate
- Block a shortcut that would make the level too easy

### Test for shorter solutions

After designing a level, think: "Could this be solved in fewer rotations?" If yes, either:
- Add walls to block the shorter solution, or
- Lower the `maxMoves` to match the actual optimal

The solver will catch this — if the optimal is less than your `maxMoves`, the level still passes (the par just won't be tight). But if the optimal is **more** than `maxMoves`, the test **fails**.

### Difficulty knobs

In order of impact:
1. **Number of rotations** (par) — more rotations = harder to plan
2. **Number of balls** — each additional ball multiplies the constraint complexity
3. **Number of colors** — multi-color requires routing balls to specific targets
4. **Board size** — larger boards give more freedom but more possibilities to evaluate
5. **Special tiles** — holes, ice, switches, doors, portals, magnets, bounce
6. **Mixed mechanics** — combining ice + doors + bounce is much harder than any alone

### Common pitfalls

- **Unsolvable level**: The ball can never reach the target. The solver will report this.
- **Trivial level**: Solvable in 1 rotation. The validator rejects this (minimum 2).
- **Floating start**: Ball not resting on a wall. The settle test will fail.
- **Mismatched ball/target count**: 2 balls but 1 target. The test will fail.
- **Ball inside a wall**: Placing `R` on a `#` cell. The validator catches this.
- **Hole in the path with no alternative**: If the only path to the target goes through a hole, the level is unsolvable.

---

## 14. How to Test Your Levels

After creating or modifying level files, run:

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.LevelAssetsTest"
```

This validates every level file:
- Parses correctly
- Has matching ball/target counts
- Starts in a settled state
- Is solvable within `maxMoves`
- Replaying the solution through the engine results in a WIN

If any level fails, the test output will tell you which level and what went wrong.

### Diagnostic test for 2-rotation levels

There's a diagnostic test that prints the optimal solution for every par-2 level:

```bash
./gradlew :app:testDebugUnitTest --tests "com.littlebridge.turn.domain.assets.TwoRotationDiagnosticTest"
```

Check the test XML output in:
```
app/build/test-results/testDebugUnitTest/TEST-*.xml
```

Look for the `<system-out>` section to see printed solutions.

---

## 15. Quick Reference Card

```
TILE CHARACTERS
  #  wall           .  empty          (space) empty
  R  red ball       r  red target
  B  blue ball      b  blue target
  G  green ball     g  green target
  Y  yellow ball    y  yellow target
  N  neutral ball   n  neutral target
  O  hole           I  ice
  S  switch         D  door
  C  coin           P  portal
  M  magnet         ^  wind up
  v  wind down      <  wind left    >  wind right

GRAVITY BY ROTATION
  0°   → DOWN   (balls fall to higher row numbers)
  90°  → RIGHT  (balls slide to higher column numbers)
  180° → UP     (balls slide to lower row numbers)
  270° → LEFT   (balls slide to lower column numbers)

ROTATIONS
  CW  = clockwise (0→90→180→270→0)
  CCW = counter-clockwise (0→270→180→90→0)

STARS
  3★ = solved in ≤ optimal moves
  2★ = solved in optimal + 1 or + 2
  1★ = solved in > optimal + 2

VALIDATION RULES
  - min board size: 3×3
  - ball count == target count
  - no ball/target overlap
  - start must be gravity-settled
  - must be solvable within maxMoves
  - optimal solution must be ≥ 2 moves
  - all levels bordered by walls
```
