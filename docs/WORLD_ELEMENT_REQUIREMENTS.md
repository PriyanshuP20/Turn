# TURN — Per-World Element Requirements

**Status:** Design spec (not yet implemented in shipped levels)
**Date:** 2026-09-02

This document defines, for each of the 10 playable worlds, the **mechanical elements that must be present** for the world to deliver on its theme and subtitle. It is the contract a level must meet to belong to that world.

---

## How to read this

Each world entry lists:

- **Theme & subtitle** — the narrative promise made to the player.
- **Required elements** — tile types / rules that MUST appear in at least one level of the world (and ideally most).
- **Forbidden elements** — mechanics that belong to later worlds and should NOT appear here (to protect the progression curve).
- **Board size range** — expected grid dimensions.
- **Par range** — expected `maxMoves` band.
- **Ball count** — number of ball/target pairs.
- **Progression role** — what the world teaches.

### Tile legend reference

| Char | Tile | Introduced in |
|---|---|---|
| `#` | Wall | World 1 |
| `.` | Empty | World 1 |
| `R/r` | Red ball / target | World 1 |
| `O` | Hole | World 5 |
| `I` | Ice | World 7 |
| `S` | Switch | World 8 |
| `D` | Door | World 8 |
| `C` | Coin | World 1 (optional bonus) |
| `B/b` | Blue ball / target | World 10 |
| `G/g` | Green ball / target | World 10 |
| `Y/y` | Yellow ball / target | World 10 |
| `N/n` | Neutral ball / target | World 10 |
| `P` | Portal | (future / optional) |
| `M` | Magnet | (future / optional) |
| `^` `v` `<` `>` | Wind (directional) | (future / optional) |
| `rules.bounce` | Bounce physics | World 9 |

---

## World 1 — FIRST LIGHT
*"The world wakes. Gravity is yours."*

| Requirement | Value |
|---|---|
| Required elements | Single red ball `R` + red target `r`. Slide physics only. Walls `#` for shaping. |
| Forbidden elements | Holes, ice, switches, doors, portals, magnets, wind, bounce, multi-color balls. |
| Board size | 5×5 |
| Par range | 2–3 |
| Ball count | 1 |
| Coin usage | Optional (1–2 coins max, as a bonus teaser). |
| Progression role | Teach the core loop: rotate → gravity changes → ball slides → lands on target. Early levels use 2-rotation same-direction flips; later levels add a third rotation. |

**Acceptance check:** No level in this world may contain any tile other than `#`, `.`, `R`, `r`, `C`.

---

## World 2 — STONEWORKS
*"Stone rises. Paths narrow."*

| Requirement | Value |
|---|---|
| Required elements | Single red ball + target. **Wall-heavy mazes** — at least 40% of interior cells should be walls, forming narrow corridors and corners that require planning. |
| Forbidden elements | Holes, ice, switches, doors, portals, magnets, wind, bounce, multi-color. |
| Board size | 5×5 → 6×6 (steps up at level 016) |
| Par range | 3–4 |
| Ball count | 1 |
| Coin usage | Encouraged (2–3 coins) to reward exploration of the maze. |
| Progression role | Teach that walls shape paths and that the ball can only travel along open corridors. Introduce levels where a single 180° flip is NOT enough — the ball must be staged at an intermediate cell. |

**Acceptance check:** Each level must have at least one interior wall (not just the border) that blocks a direct gravity path, forcing ≥ 3 rotations.

---

## World 3 — THE CROSSING
*"Every turn moves everything."*

| Requirement | Value |
|---|---|
| Required elements | **Two balls** on the board simultaneously (e.g. two red balls `R R` + two red targets `r r`, or one red + one neutral). Rotating moves BOTH balls at once. |
| Forbidden elements | Holes, ice, switches, doors, portals, magnets, wind, bounce, multi-color (both balls same color or one neutral). |
| Board size | 6×6 |
| Par range | 4–5 |
| Ball count | 2 |
| Coin usage | Optional. |
| Progression role | Teach the core multi-ball constraint: a rotation moves every ball, so the player must find a sequence where ALL balls land on their targets simultaneously. |

**Acceptance check:** Every level must have `ball count == target count == 2`. At least one level must require the balls to cross paths (their slide trajectories intersect).

---

## World 4 — CROWD
*"Two balls. One world. Choose carefully."*

| Requirement | Value |
|---|---|
| Required elements | **2–3 balls**. Tighter boards where balls block each other (a ball resting against another ball stops it). Walls used to create shared corridors. |
| Forbidden elements | Holes, ice, switches, doors, portals, magnets, wind, bounce, multi-color. |
| Board size | 6×6 → 7×7 (steps up at level 036) |
| Par range | 5–6 |
| Ball count | 2–3 |
| Coin usage | Optional. |
| Progression role | Teach ball-to-ball collision: one ball can block another, and the order of rotations determines which ball moves first into a shared lane. |

**Acceptance check:** At least one level must have a configuration where two balls share a row or column with no wall between them, so their relative order matters.

---

## World 5 — THE ABYSS
*"The void watches. Do not fall."*

| Requirement | Value |
|---|---|
| Required elements | **Holes `O`** — every level must contain at least one hole. The ball must be routed AROUND holes; sliding onto a hole = instant FAIL. |
| Forbidden elements | Ice, switches, doors, portals, magnets, wind, bounce, multi-color. |
| Board size | 7×7 |
| Par range | 6–7 |
| Ball count | 1–2 |
| Coin usage | Encouraged — place coins near holes as risk/reward. |
| Progression role | Introduce the failure state. The player must now plan not just "reach the target" but "avoid the hole." Walls become protective rails. |

**Acceptance check:** Every level must contain ≥ 1 `O` tile. At least one level must have a hole directly in the line between the ball's start and the target, forcing a detour.

---

## World 6 — CONVERGENCE
*"All you've learned, at once."*

| Requirement | Value |
|---|---|
| Required elements | **Combination level**: multi-ball + holes + wall mazes. Each level must combine at least TWO previously-learned mechanics (e.g. 2 balls + holes, or walls + holes + coins). |
| Forbidden elements | Ice, switches, doors, portals, magnets, wind, bounce, multi-color (those come later). |
| Board size | 7×7 → 8×8 (steps up at level 056) |
| Par range | 7–8 |
| Ball count | 2–3 |
| Coin usage | Encouraged. |
| Progression role | The "mid-game boss" — prove mastery of everything from worlds 1–5 before new mechanics arrive. |

**Acceptance check:** Every level must use at least 2 of {multi-ball, holes, wall-maze (≥40% interior walls), 3+ coins}. No level may introduce a brand-new tile type.

---

## World 7 — FROST
*"Ice remembers nothing. You slide or you stop."*

| Requirement | Value |
|---|---|
| Required elements | **Ice tiles `I`** — every level must contain at least one ice tile. When a ball's slide ends on ice, it turns 90° clockwise from gravity and continues sliding. |
| Forbidden elements | Switches, doors, portals, magnets, wind, bounce, multi-color. Holes allowed (ice + holes = deadly combo). |
| Board size | 8×8 |
| Par range | 8–9 |
| Ball count | 1–2 |
| Coin usage | Optional. |
| Progression role | Introduce the ice deflection rule. The player must predict the perpendicular slide that happens automatically after landing on ice. |

**Acceptance check:** Every level must contain ≥ 1 `I` tile. At least one level must have an ice tile placed so the ball's post-ice deflection is the only way to reach the target.

---

## World 8 — THE GATE
*"Switches hold the doors. Hold the switches."*

| Requirement | Value |
|---|---|
| Required elements | **Switches `S` and doors `D`** — every level must contain at least one switch and at least one door. A ball resting on a switch opens ALL doors; rolling off closes them. |
| Forbidden elements | Portals, magnets, wind, bounce, multi-color. Ice and holes allowed as secondary. |
| Board size | 8×8 → 9×9 (steps up at level 076) |
| Par range | 9–10 |
| Ball count | 2 (one holds the switch, the other passes the door). |
| Coin usage | Optional. |
| Progression role | Introduce conditional passability. The player must land a ball on a switch, then rotate so a second ball passes through the now-open door. |

**Acceptance check:** Every level must contain ≥ 1 `S` and ≥ 1 `D`. At least one level must require a ball to be ON the switch at the moment another ball crosses the door (i.e. the door is in the only path to the target).

---

## World 9 — SPRING
*"The world pushes back. Predict the rebound."*

| Requirement | Value |
|---|---|
| Required elements | **`rules.bounce: true`** on every level. Balls rebound off walls at ~50% distance instead of stopping. |
| Forbidden elements | Portals, magnets, wind, multi-color. Ice/switches/doors allowed as secondary. |
| Board size | 9×9 |
| Par range | 10 |
| Ball count | 1–2 |
| Coin usage | Encouraged — bounce makes coin collection unpredictable. |
| Progression role | Introduce rebound physics. The player can no longer assume the ball stops at the first wall; they must calculate the bounce distance and final resting cell. |

**Acceptance check:** Every level must have `"bounce": true` in `rules`. At least one level must have a target placed such that the ball can ONLY reach it by bouncing (a direct slide overshoots).

---

## World 10 — SPECTRUM
*"Every color has a home. Find them all."*

| Requirement | Value |
|---|---|
| Required elements | **Multi-color balls** — every level must have at least 2 different ball colors (from `R/B/G/Y`, or neutral `N`). A red ball can only satisfy a red target; blue→blue, etc. |
| Forbidden elements | Portals, magnets, wind (unless added as advanced variants). Bounce allowed as a twist on later levels. |
| Board size | 9×9 |
| Par range | 10 |
| Ball count | 2–4 (one per color). |
| Coin usage | Optional. |
| Progression role | The final mechanic: color matching. Rotating moves all balls, but each must end on its OWN colored target. Combines everything. |

**Acceptance check:** Every level must have ≥ 2 distinct ball colors. At least one level must have 3+ colors. No level may have a ball color without a matching target color (or a neutral target `n`).

---

## Summary matrix

| World | Name | Must-have element | Board | Par | Balls | New mechanic |
|---|---|---|---|---|---|---|
| 1 | FIRST LIGHT | `R`/`r` slide only | 5×5 | 2–3 | 1 | Rotation + gravity |
| 2 | STONEWORKS | Wall mazes (`#` heavy) | 5×5 → 6×6 | 3–4 | 1 | Walls shape paths |
| 3 | THE CROSSING | 2 balls | 6×6 | 4–5 | 2 | Multi-ball simultaneity |
| 4 | CROWD | 2–3 balls, ball-ball collision | 6×6 → 7×7 | 5–6 | 2–3 | Ball-to-ball blocking |
| 5 | THE ABYSS | Holes `O` | 7×7 | 6–7 | 1–2 | Failure state |
| 6 | CONVERGENCE | Combine 2+ prior mechanics | 7×7 → 8×8 | 7–8 | 2–3 | Mastery synthesis |
| 7 | FROST | Ice `I` | 8×8 | 8–9 | 1–2 | Ice deflection |
| 8 | THE GATE | Switch `S` + Door `D` | 8×8 → 9×9 | 9–10 | 2 | Conditional passability |
| 9 | SPRING | `bounce: true` | 9×9 | 10 | 1–2 | Rebound physics |
| 10 | SPECTRUM | Multi-color `B/G/Y/N` | 9×9 | 10 | 2–4 | Color matching |

**Progression rules enforced across all 100 levels:**
1. **Board size is non-decreasing** — steps up only at world boundaries (5→6→7→8→9).
2. **Par is non-decreasing** — increases by 1 every ~10 levels, never goes down.
3. **Complexity always increases** — each level is harder than the last via at least one of: larger board, higher par, more balls, or a new mechanic.

---

## Per-level progression table

This table specifies the exact board size, par, ball count, and key element for every level. Both board size and par are **monotonically non-decreasing** from level 001 to 100.

| Level | World | Board | Par | Balls | Key element | Complexity driver |
|---|---|---|---|---|---|---|
| 001 | 1 | 5×5 | 2 | 1 | Slide | Intro — 2-rotation flip |
| 002 | 1 | 5×5 | 2 | 1 | Slide | Same par, different layout |
| 003 | 1 | 5×5 | 2 | 1 | Slide | Same par, different layout |
| 004 | 1 | 5×5 | 3 | 1 | Slide | Par ↑ — 3 rotations needed |
| 005 | 1 | 5×5 | 3 | 1 | Slide + coin | Coin introduced as bonus |
| 006 | 1 | 5×5 | 3 | 1 | Slide + coin | More coins |
| 007 | 1 | 5×5 | 3 | 1 | Slide + coin | More coins |
| 008 | 1 | 5×5 | 3 | 1 | Slide + coin | More coins |
| 009 | 1 | 5×5 | 3 | 1 | Slide + coin | More coins |
| 010 | 1 | 5×5 | 3 | 1 | Slide + coin | World 1 capstone |
| 011 | 2 | 5×5 | 3 | 1 | Wall maze | New mechanic — interior walls |
| 012 | 2 | 5×5 | 3 | 1 | Wall maze | Denser walls |
| 013 | 2 | 5×5 | 3 | 1 | Wall maze | Denser walls |
| 014 | 2 | 5×5 | 4 | 1 | Wall maze | Par ↑ — 4 rotations |
| 015 | 2 | 5×5 | 4 | 1 | Wall maze + coins | Coins in maze |
| 016 | 2 | 6×6 | 4 | 1 | Wall maze | Board ↑ — larger maze |
| 017 | 2 | 6×6 | 4 | 1 | Wall maze | Larger maze |
| 018 | 2 | 6×6 | 4 | 1 | Wall maze + coins | Coins in larger maze |
| 019 | 2 | 6×6 | 4 | 1 | Wall maze + coins | Coins in larger maze |
| 020 | 2 | 6×6 | 4 | 1 | Wall maze + coins | World 2 capstone |
| 021 | 3 | 6×6 | 4 | 2 | Multi-ball | New mechanic — 2 balls |
| 022 | 3 | 6×6 | 4 | 2 | Multi-ball | 2 balls, same par |
| 023 | 3 | 6×6 | 4 | 2 | Multi-ball | 2 balls, crossing paths |
| 024 | 3 | 6×6 | 5 | 2 | Multi-ball | Par ↑ — 5 rotations |
| 025 | 3 | 6×6 | 5 | 2 | Multi-ball | 2 balls, harder routing |
| 026 | 3 | 6×6 | 5 | 2 | Multi-ball | 2 balls, harder routing |
| 027 | 3 | 6×6 | 5 | 2 | Multi-ball | 2 balls, harder routing |
| 028 | 3 | 6×6 | 5 | 2 | Multi-ball | 2 balls, harder routing |
| 029 | 3 | 6×6 | 5 | 2 | Multi-ball | 2 balls, harder routing |
| 030 | 3 | 6×6 | 5 | 2 | Multi-ball | World 3 capstone |
| 031 | 4 | 6×6 | 5 | 2 | Ball-ball collision | New mechanic — balls block |
| 032 | 4 | 6×6 | 5 | 2 | Ball-ball collision | Shared corridors |
| 033 | 4 | 6×6 | 5 | 3 | Ball-ball collision | Balls ↑ — 3 balls |
| 034 | 4 | 6×6 | 6 | 3 | Ball-ball collision | Par ↑ — 6 rotations |
| 035 | 4 | 6×6 | 6 | 3 | Ball-ball collision | 3 balls, tight board |
| 036 | 4 | 7×7 | 6 | 2 | Ball-ball collision | Board ↑ — larger arena |
| 037 | 4 | 7×7 | 6 | 3 | Ball-ball collision | 3 balls on larger board |
| 038 | 4 | 7×7 | 6 | 3 | Ball-ball collision | 3 balls, harder routing |
| 039 | 4 | 7×7 | 6 | 3 | Ball-ball collision | 3 balls, harder routing |
| 040 | 4 | 7×7 | 6 | 3 | Ball-ball collision | World 4 capstone |
| 041 | 5 | 7×7 | 6 | 1 | Holes `O` | New mechanic — avoid holes |
| 042 | 5 | 7×7 | 6 | 1 | Holes + coins | Coins near holes (risk) |
| 043 | 5 | 7×7 | 6 | 2 | Holes + 2 balls | Balls ↑ — 2 balls + holes |
| 044 | 5 | 7×7 | 7 | 2 | Holes + 2 balls | Par ↑ — 7 rotations |
| 045 | 5 | 7×7 | 7 | 1 | Holes | Hole directly in path |
| 046 | 5 | 7×7 | 7 | 1 | Holes | Multiple holes |
| 047 | 5 | 7×7 | 7 | 2 | Holes + 2 balls | 2 balls + multiple holes |
| 048 | 5 | 7×7 | 7 | 2 | Holes + 2 balls | 2 balls + multiple holes |
| 049 | 5 | 7×7 | 7 | 2 | Holes + 2 balls | 2 balls + multiple holes |
| 050 | 5 | 7×7 | 7 | 2 | Holes + 2 balls | World 5 capstone |
| 051 | 6 | 7×7 | 7 | 2 | Holes + wall maze | Combine: walls + holes |
| 052 | 6 | 7×7 | 7 | 3 | Holes + multi-ball | Combine: 3 balls + holes |
| 053 | 6 | 7×7 | 7 | 3 | Holes + wall maze + coins | Combine: walls + holes + coins |
| 054 | 6 | 7×7 | 8 | 3 | Holes + multi-ball | Par ↑ — 8 rotations |
| 055 | 6 | 7×7 | 8 | 3 | Holes + wall maze | Combine: walls + holes + 3 balls |
| 056 | 6 | 8×8 | 8 | 2 | Holes + wall maze | Board ↑ — larger combo |
| 057 | 6 | 8×8 | 8 | 3 | Holes + multi-ball | 3 balls + holes on 8×8 |
| 058 | 6 | 8×8 | 8 | 3 | Holes + wall maze + coins | Full combo on 8×8 |
| 059 | 6 | 8×8 | 8 | 3 | Holes + wall maze | Full combo on 8×8 |
| 060 | 6 | 8×8 | 8 | 3 | Holes + multi-ball + coins | World 6 capstone |
| 061 | 7 | 8×8 | 8 | 1 | Ice `I` | New mechanic — ice deflection |
| 062 | 7 | 8×8 | 8 | 1 | Ice | Ice-only deflection puzzle |
| 063 | 7 | 8×8 | 8 | 2 | Ice + 2 balls | Balls ↑ — 2 balls + ice |
| 064 | 7 | 8×8 | 9 | 2 | Ice + 2 balls | Par ↑ — 9 rotations |
| 065 | 7 | 8×8 | 9 | 1 | Ice + holes | Ice + holes (deadly combo) |
| 066 | 7 | 8×8 | 9 | 2 | Ice + holes | Ice + holes + 2 balls |
| 067 | 7 | 8×8 | 9 | 2 | Ice + wall maze | Ice in a maze |
| 068 | 7 | 8×8 | 9 | 2 | Ice + holes + coins | Ice + holes + coins |
| 069 | 7 | 8×8 | 9 | 2 | Ice + wall maze | Ice in a maze |
| 070 | 7 | 8×8 | 9 | 2 | Ice + holes | World 7 capstone |
| 071 | 8 | 8×8 | 9 | 2 | Switch `S` + Door `D` | New mechanic — conditional path |
| 072 | 8 | 8×8 | 9 | 2 | Switch + Door | One ball holds switch |
| 073 | 8 | 8×8 | 9 | 2 | Switch + Door | Door in only path |
| 074 | 8 | 8×8 | 10 | 2 | Switch + Door | Par ↑ — 10 rotations |
| 075 | 8 | 8×8 | 10 | 2 | Switch + Door + ice | Switch + door + ice |
| 076 | 8 | 9×9 | 10 | 2 | Switch + Door | Board ↑ — larger gate puzzle |
| 077 | 8 | 9×9 | 10 | 2 | Switch + Door + holes | Switch + door + holes |
| 078 | 8 | 9×9 | 10 | 2 | Switch + Door + ice | Switch + door + ice on 9×9 |
| 079 | 8 | 9×9 | 10 | 2 | Switch + Door + holes | Full combo on 9×9 |
| 080 | 8 | 9×9 | 10 | 2 | Switch + Door + ice | World 8 capstone |
| 081 | 9 | 9×9 | 10 | 1 | Bounce `bounce:true` | New mechanic — rebound |
| 082 | 9 | 9×9 | 10 | 1 | Bounce | Bounce-only puzzle |
| 083 | 9 | 9×9 | 10 | 1 | Bounce + coins | Bounce + coin collection |
| 084 | 9 | 9×9 | 10 | 2 | Bounce + 2 balls | Balls ↑ — 2 balls + bounce |
| 085 | 9 | 9×9 | 10 | 2 | Bounce + 2 balls | 2 balls + bounce |
| 086 | 9 | 9×9 | 10 | 1 | Bounce + holes | Bounce + holes (deadly) |
| 087 | 9 | 9×9 | 10 | 2 | Bounce + holes | Bounce + holes + 2 balls |
| 088 | 9 | 9×9 | 10 | 2 | Bounce + ice | Bounce + ice |
| 089 | 9 | 9×9 | 10 | 2 | Bounce + switches | Bounce + switches + doors |
| 090 | 9 | 9×9 | 10 | 2 | Bounce + holes + coins | World 9 capstone |
| 091 | 10 | 9×9 | 10 | 2 | Multi-color (2 colors) | New mechanic — color matching |
| 092 | 10 | 9×9 | 10 | 2 | Multi-color (2 colors) | 2 colors, routing |
| 093 | 10 | 9×9 | 10 | 3 | Multi-color (3 colors) | Colors ↑ — 3 colors |
| 094 | 10 | 9×9 | 10 | 3 | Multi-color (3 colors) | 3 colors, harder routing |
| 095 | 10 | 9×9 | 10 | 3 | Multi-color + holes | 3 colors + holes |
| 096 | 10 | 9×9 | 10 | 3 | Multi-color + ice | 3 colors + ice |
| 097 | 10 | 9×9 | 10 | 4 | Multi-color (4 colors) | Colors ↑ — 4 colors |
| 098 | 10 | 9×9 | 10 | 4 | Multi-color + bounce | 4 colors + bounce |
| 099 | 10 | 9×9 | 10 | 4 | Multi-color + holes + ice | 4 colors, full combo |
| 100 | 10 | 9×9 | 10 | 4 | Multi-color + everything | World 10 capstone — all mechanics |

---

## Monotonicity verification

### Board size (non-decreasing ✓)

```
L001-015: 5×5
L016-035: 6×6
L036-055: 7×7
L056-075: 8×8
L076-100: 9×9
```

Board size only steps UP, never down. Steps occur at L016, L036, L056, L076.

### Par (non-decreasing ✓)

```
L001-003: par 2
L004-013: par 3
L014-023: par 4
L024-033: par 5
L034-043: par 6
L044-053: par 7
L054-063: par 8
L064-073: par 9
L074-100: par 10
```

Par only goes UP, never down. Increases by 1 every ~10 levels.

### Complexity drivers (every level is harder than the last)

| Driver | Levels where it applies |
|---|---|
| Par ↑ | L004, L014, L024, L034, L044, L054, L064, L074 |
| Board ↑ | L016, L036, L056, L076 |
| Balls ↑ | L021 (1→2), L033 (2→3), L043 (1→2), L084 (1→2), L093 (2→3), L097 (3→4) |
| New mechanic | L011 (walls), L021 (multi-ball), L031 (ball-ball), L041 (holes), L061 (ice), L071 (switch/door), L081 (bounce), L091 (multi-color) |
| Mechanic combo | L051+ (combine), L065+ (ice+holes), L075+ (switch+ice), L086+ (bounce+holes), L095+ (color+holes) |

---

## Current shipped-level gap analysis

As of the current 100 level files, **none of the world-specific mechanics are implemented**:

| World | Required | Actually present | Status |
|---|---|---|---|
| 1 | Slide only, 5×5, par 2–3 | Slide only, 5×5, par 2 | ✅ Close — par needs to reach 3 by L004 |
| 2 | Wall mazes, 5×5→6×6, par 3–4 | Sparse walls, 5×5, par 2 | ❌ No wall mazes, wrong par |
| 3 | 2 balls, 6×6, par 4–5 | 1 ball, 5×5, par 2 | ❌ No multi-ball |
| 4 | 2–3 balls, 6×6→7×7, par 5–6 | 1 ball, 5×5, par 2 | ❌ No multi-ball |
| 5 | Holes `O`, 7×7, par 6–7 | No holes, 5×5, par 2 | ❌ Missing |
| 6 | Combine prior, 7×7→8×8, par 7–8 | Single ball, 5×5, par 2 | ❌ Missing |
| 7 | Ice `I`, 8×8, par 8–9 | No ice, 5×5, par 2 | ❌ Missing |
| 8 | Switch `S` + Door `D`, 8×8→9×9, par 9–10 | None, 5×5, par 2 | ❌ Missing |
| 9 | `bounce: true`, 9×9, par 10 | All `bounce: false`, 5×5, par 2 | ❌ Missing |
| 10 | Multi-color, 9×9, par 10 | All red only, 5×5, par 2 | ❌ Missing |

**Bottom line:** Only World 1 is close to its spec (par needs minor adjustment). Worlds 2–10 need their level files completely reworked to include the required elements, board sizes, and pars specified in the per-level progression table above.
