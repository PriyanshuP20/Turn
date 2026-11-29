# TURN — Per-World Element Requirements

**Status:** Implemented and reconciled with the shipped 100 assets on 2026-11-29.
This is the design contract for each world, paired with what is actually in the campaign.

> **Historical note:** the earlier version of this document described a 5-level-per-world
> layout, said “not yet implemented in shipped levels,” and listed a gap table where every
> world was 5×5 / par 2. That is no longer true. The shipped campaign is 10 worlds × 10 levels;
> the actual data is summarized below and per level in `docs/levels/world_*.md`.

---

## How to read this

Each world section states the intended contract, then the shipped reality.
A contract item is marked **Matches**, **Partial**, or **Gap**.
The per-level table is generated from the JSON assets, including current names; if the two disagree, the JSON is authoritative.

---

## World 1 — FIRST LIGHT

*"The world wakes. Gravity is yours."*

| | |
|---|---|
| Design requirement | Single red ball, slide only, 5×5, par 2–3, coins optional (1–2). |
| Shipped reality | 5×5, par 2–3, 1 ball, coins in 005–010. **Matches.** |

## World 2 — STONEWORKS

*"Stone rises. Paths narrow."*

| | |
|---|---|
| Design requirement | Single red ball, wall-heavy mazes, 5×5→6×6, par 3–4, coins 2–3. |
| Shipped reality | 5×5 (011–015) and 6×6 (016–020), par 3–4, 1 ball, coins in all 10. **Matches size/par/coin intent; wall-density target not formally measured.** |

## World 3 — THE CROSSING

*"Every turn moves everything."*

| | |
|---|---|
| Design requirement | Two balls, 6×6, par 4–5, no special tiles. |
| Shipped reality | 6×6, 2 balls, par 4–5, no special tiles. **Matches.** |

## World 4 — CROWD

*"Two balls. One world. Choose carefully."*

| | |
|---|---|
| Design requirement | 2–3 balls, 6×6→7×7, par 5–6, ball-to-ball blocking. |
| Shipped reality | 6×6 (031–035) and 7×7 (036–040), 2–3 balls, par 5–6. **Matches.** |

## World 5 — THE ABYSS

*"The void watches. Do not fall."*

| | |
|---|---|
| Design requirement | Holes every level, 7×7, par 6–7, 1–2 balls, coins encouraged. |
| Shipped reality | 7×7, holes + coins in all 10, par 6–7, 1–2 balls. **Matches.** |

## World 6 — CONVERGENCE

*"All you've learned, at once."*

| | |
|---|---|
| Design requirement | Combine 2+ prior mechanics, 7×7→8×8, par 7–8, 2–3 balls. |
| Shipped reality | 7×7 (051–055) and 8×8 (056–060), holes + coins in all 10, par 7–8, 2–3 balls. **Matches.** |

## World 7 — FROST

*"Ice remembers nothing. You slide or you stop."*

| | |
|---|---|
| Design requirement | Ice every level, 8×8, par 8–9, 1–2 balls; holes allowed. |
| Shipped reality | 8×8, ice in all 10, par 8–9, 1–2 balls; holes in 064–066, 068, 070. **Matches.** |

## World 8 — THE GATE

*"Switches hold the doors. Hold the switches."*

| | |
|---|---|
| Design requirement | Switch + door every level, 8×8→9×9, par 9–10, 2 balls; ice/holes secondary. |
| Shipped reality | 8×8 (071–075) and 9×9 (076–080), switch + door in all 10, par 9–10, 2 balls. **Matches presence; only L078 requires a door** (gap). |

## World 9 — SPRING

*"The world pushes back. Predict the rebound."*

| | |
|---|---|
| Design requirement | Bounce every level, 9×9, par 10, 1–2 balls; coins encouraged; ice/doors secondary. |
| Shipped reality | 9×9, bounce in all 10, par 10, 1–2 balls, coins in all 10; holes in 086/087/090, ice in 088, door in 089. **Matches.** |

## World 10 — SPECTRUM

*"Every color has a home. Find them all."*

| | |
|---|---|
| Design requirement | Every level 2+ colors, 9×9, par 10, 2–4 balls; bounce allowed. |
| Shipped reality | 9×9 only in 091–092; 093–096 are 7×7, 097–098 are 6×6, 099 is 7×7, 100 is 6×6. All 10 have 2–4 colors; par 10. **Color contract matches; board-size claim does not.** |

---

## Summary matrix

| World | Name | Must-have element | Shipped board | Shipped par | Balls | Shipped mechanic |
|---|---|---|---|---|---|---|
| 1 | FIRST LIGHT | Single red ball | 5×5 | 2–3 | 1 | coins |
| 2 | STONEWORKS | Single red ball | 5×5, 6×6 | 3–4 | 1 | coins |
| 3 | THE CROSSING | Two balls | 6×6 | 4–5 | 2 | 2-ball (neutral pair in L021) |
| 4 | CROWD | 2–3 balls | 6×6, 7×7 | 5–6 | 2–3 | — |
| 5 | THE ABYSS | Holes every level | 7×7 | 5–7 | 1–2 | coins, holes |
| 6 | CONVERGENCE | Combine 2+ prior mechanics | 7×7, 8×8 | 7–8 | 2–3 | coins, holes |
| 7 | FROST | Ice every level | 8×8 | 8–9 | 1–2 | holes, ice |
| 8 | THE GATE | Switch + door every level | 8×8, 9×9 | 9–10 | 2 | holes, ice, switch/door |
| 9 | SPRING | Bounce every level | 9×9 | 10 (L085: 8) | 1–2 | bounce, coins, holes, ice, switch/door |
| 10 | SPECTRUM | Every level 2+ colors | 6×6, 7×7, 9×9 | 10 | 2–4 | bounce, coins, holes, ice, multi-color |

---

## Per-level progression table

| Level | World | Board | Par | Balls | Colors | Coins | Mechanics | Level name |
|---|---|---|---|---|---|---|---|---|
| 001 | 1 | 5×5 | 2 | 1 | R | 0 | single-ball gravity slide | First Turn |
| 002 | 1 | 5×5 | 2 | 1 | R | 0 | single-ball gravity slide | Quarter Turn |
| 003 | 1 | 5×5 | 2 | 1 | R | 0 | single-ball gravity slide | Reverse Turn |
| 004 | 1 | 5×5 | 3 | 1 | R | 0 | single-ball gravity slide | Corner Step |
| 005 | 1 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Copper Dawn |
| 006 | 1 | 5×5 | 3 | 1 | R | 1 | single-ball gravity slide, coins | Sunlit Coin |
| 007 | 1 | 5×5 | 3 | 1 | R | 1 | single-ball gravity slide, coins | Silver Lining |
| 008 | 1 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Twin Coins |
| 009 | 1 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Crossing Coin |
| 010 | 1 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Morning Haul |
| 011 | 2 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Stone Passage |
| 012 | 2 | 5×5 | 3 | 1 | R | 1 | single-ball gravity slide, coins | Narrow Seam |
| 013 | 2 | 5×5 | 3 | 1 | R | 2 | single-ball gravity slide, coins | Twin Alcoves |
| 014 | 2 | 5×5 | 4 | 1 | R | 2 | single-ball gravity slide, coins | Stone Corner |
| 015 | 2 | 5×5 | 4 | 1 | R | 2 | single-ball gravity slide, coins | Blocked Path |
| 016 | 2 | 6×6 | 4 | 1 | R | 2 | single-ball gravity slide, coins | Chiseled Route |
| 017 | 2 | 6×6 | 4 | 1 | R | 3 | single-ball gravity slide, coins | Three Gems |
| 018 | 2 | 6×6 | 4 | 1 | R | 2 | single-ball gravity slide, coins | Granite Slide |
| 019 | 2 | 6×6 | 4 | 1 | R | 2 | single-ball gravity slide, coins | Quarry Line |
| 020 | 2 | 6×6 | 4 | 1 | R | 3 | single-ball gravity slide, coins | Stone Treasury |
| 021 | 3 | 6×6 | 4 | 2 | NR | 0 | multi-ball gravity slide, multi-color | Twin Crossing |
| 022 | 3 | 6×6 | 4 | 2 | R | 0 | multi-ball gravity slide | Parallel Lines |
| 023 | 3 | 6×6 | 4 | 2 | R | 0 | multi-ball gravity slide | Meeting Point |
| 024 | 3 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Cross Traffic |
| 025 | 3 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Double Shift |
| 026 | 3 | 6×6 | 5 | 2 | NR | 0 | multi-ball gravity slide, multi-color | Neutral Pair |
| 027 | 3 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Switchback |
| 028 | 3 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Two Trails |
| 029 | 3 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Interchange |
| 030 | 3 | 6×6 | 5 | 2 | NR | 0 | multi-ball gravity slide, multi-color | Shared Orbit |
| 031 | 4 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Three's a Crowd |
| 032 | 4 | 6×6 | 5 | 2 | R | 0 | multi-ball gravity slide | Packed Hall |
| 033 | 4 | 6×6 | 5 | 3 | R | 0 | multi-ball gravity slide | Triple Block |
| 034 | 4 | 6×6 | 6 | 3 | R | 0 | multi-ball gravity slide | Tight Quarters |
| 035 | 4 | 6×6 | 6 | 3 | R | 0 | multi-ball gravity slide | Shoulder Room |
| 036 | 4 | 7×7 | 6 | 2 | R | 0 | multi-ball gravity slide | Crowd Control |
| 037 | 4 | 7×7 | 6 | 3 | R | 0 | multi-ball gravity slide | Bottleneck |
| 038 | 4 | 7×7 | 6 | 3 | R | 0 | multi-ball gravity slide | Three Wide |
| 039 | 4 | 7×7 | 6 | 3 | R | 0 | multi-ball gravity slide | Jammed Gate |
| 040 | 4 | 7×7 | 6 | 3 | R | 0 | multi-ball gravity slide | Full House |
| 041 | 5 | 7×7 | 6 | 1 | R | 3 | single-ball gravity slide, coins, holes | Edge of Dark |
| 042 | 5 | 7×7 | 6 | 1 | R | 1 | single-ball gravity slide, coins, holes | Void Step |
| 043 | 5 | 7×7 | 6 | 2 | R | 3 | multi-ball gravity slide, coins, holes | Hole in One |
| 044 | 5 | 7×7 | 7 | 2 | R | 3 | multi-ball gravity slide, coins, holes | Abyss Crossing |
| 045 | 5 | 7×7 | 7 | 1 | R | 2 | single-ball gravity slide, coins, holes | Narrow Ledge |
| 046 | 5 | 7×7 | 7 | 1 | R | 3 | single-ball gravity slide, coins, holes | Falling Coin |
| 047 | 5 | 7×7 | 7 | 2 | R | 2 | multi-ball gravity slide, coins, holes | Deep Pocket |
| 048 | 5 | 7×7 | 7 | 2 | R | 1 | multi-ball gravity slide, coins, holes | Two Deep |
| 049 | 5 | 7×7 | 7 | 2 | R | 3 | multi-ball gravity slide, coins, holes | Chasm Run |
| 050 | 5 | 7×7 | 5 | 2 | R | 2 | multi-ball gravity slide, coins, holes | Abyss Capstone |
| 051 | 6 | 7×7 | 7 | 2 | R | 3 | multi-ball gravity slide, coins, holes | Converging Lines |
| 052 | 6 | 7×7 | 7 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Merge Point |
| 053 | 6 | 7×7 | 7 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Twin Vortices |
| 054 | 6 | 7×7 | 8 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Hole and Coin |
| 055 | 6 | 7×7 | 8 | 3 | R | 4 | multi-ball gravity slide, coins, holes | Cascade |
| 056 | 6 | 8×8 | 8 | 2 | R | 4 | multi-ball gravity slide, coins, holes | Crossed Currents |
| 057 | 6 | 8×8 | 8 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Fused Path |
| 058 | 6 | 8×8 | 8 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Rising Tide |
| 059 | 6 | 8×8 | 8 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Dual Path |
| 060 | 6 | 8×8 | 8 | 3 | R | 2 | multi-ball gravity slide, coins, holes | Grand Convergence |
| 061 | 7 | 8×8 | 8 | 1 | R | 0 | single-ball gravity slide, ice | First Frost |
| 062 | 7 | 8×8 | 8 | 1 | R | 0 | single-ball gravity slide, ice | Ice Turn |
| 063 | 7 | 8×8 | 8 | 2 | R | 0 | multi-ball gravity slide, ice | Glacier Path |
| 064 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, holes, ice | Frozen Ledge |
| 065 | 7 | 8×8 | 9 | 1 | R | 0 | single-ball gravity slide, holes, ice | Cold Slide |
| 066 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, holes, ice | Ice Bend |
| 067 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, ice | Snowdrift |
| 068 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, holes, ice | Frozen Crossing |
| 069 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, ice | Winter Turn |
| 070 | 7 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, holes, ice | Deep Freeze |
| 071 | 8 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, switch/door | First Gate |
| 072 | 8 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, switch/door | Iron Door |
| 073 | 8 | 8×8 | 9 | 2 | R | 0 | multi-ball gravity slide, switch/door | Switch Room |
| 074 | 8 | 8×8 | 10 | 2 | R | 0 | multi-ball gravity slide, ice, switch/door | Gatekeeper |
| 075 | 8 | 8×8 | 10 | 2 | R | 0 | multi-ball gravity slide, ice, switch/door | Hidden Key |
| 076 | 8 | 9×9 | 10 | 2 | R | 0 | multi-ball gravity slide, switch/door | Double Door |
| 077 | 8 | 9×9 | 10 | 2 | R | 0 | multi-ball gravity slide, holes, switch/door | Locked Passage |
| 078 | 8 | 9×9 | 10 | 2 | R | 0 | multi-ball gravity slide, ice, switch/door | The Gate |
| 079 | 8 | 9×9 | 10 | 2 | R | 0 | multi-ball gravity slide, holes, switch/door | Open Sesame |
| 080 | 8 | 9×9 | 10 | 2 | R | 0 | multi-ball gravity slide, ice, switch/door | Final Gate |
| 081 | 9 | 9×9 | 10 | 1 | R | 4 | single-ball gravity slide, coins, bounce | First Bounce |
| 082 | 9 | 9×9 | 10 | 1 | R | 2 | single-ball gravity slide, coins, bounce | Rebound Run |
| 083 | 9 | 9×9 | 10 | 1 | R | 2 | single-ball gravity slide, coins, bounce | Spring Loaded |
| 084 | 9 | 9×9 | 10 | 2 | R | 1 | multi-ball gravity slide, coins, bounce | Hard Bounce |
| 085 | 9 | 9×9 | 8 | 2 | R | 4 | multi-ball gravity slide, coins, bounce | Spring Capstone |
| 086 | 9 | 9×9 | 10 | 1 | R | 3 | single-ball gravity slide, coins, holes, bounce | Bounce and Hole |
| 087 | 9 | 9×9 | 10 | 2 | R | 1 | multi-ball gravity slide, coins, holes, bounce | Ice Spring |
| 088 | 9 | 9×9 | 10 | 2 | R | 4 | multi-ball gravity slide, coins, ice, bounce | Rebound Coast |
| 089 | 9 | 9×9 | 10 | 2 | R | 2 | multi-ball gravity slide, coins, switch/door, bounce | Gate Spring |
| 090 | 9 | 9×9 | 10 | 2 | R | 4 | multi-ball gravity slide, coins, holes, bounce | Final Rebound |
| 091 | 10 | 9×9 | 10 | 2 | GY | 0 | multi-ball gravity slide, multi-color | Spectrum Start |
| 092 | 10 | 9×9 | 10 | 2 | BR | 0 | multi-ball gravity slide, multi-color | Color Cross |
| 093 | 10 | 7×7 | 10 | 3 | GRY | 0 | multi-ball gravity slide, multi-color | Three Hues |
| 094 | 10 | 7×7 | 10 | 3 | GRY | 0 | multi-ball gravity slide, multi-color | Prism Path |
| 095 | 10 | 7×7 | 10 | 3 | GRY | 0 | multi-ball gravity slide, multi-color | Color Abyss |
| 096 | 10 | 7×7 | 10 | 3 | GRY | 0 | multi-ball gravity slide, ice, multi-color | Frozen Spectrum |
| 097 | 10 | 6×6 | 10 | 4 | BGRY | 2 | multi-ball gravity slide, coins, multi-color | Rainbow Coins |
| 098 | 10 | 6×6 | 10 | 4 | BGRY | 0 | multi-ball gravity slide, bounce, multi-color | Bouncing Colors |
| 099 | 10 | 7×7 | 10 | 4 | BGRY | 2 | multi-ball gravity slide, coins, holes, ice, multi-color | Spectrum Test |
| 100 | 10 | 6×6 | 10 | 4 | BGRY | 0 | multi-ball gravity slide, holes, multi-color | Daybreak |

---

## Remaining gaps (2026-11-29)

1. **World 10 board-size claim.** The contract says 9×9, but only L091–L092 are 9×9; L093–L099 are 7×7/6×6. The color contract is met on all 10 levels. Decide whether to resize the world or correct the contract (recommended: correct the contract; do not resize L093–L100).
2. **World 8 door usage.** Every level contains `S` and `D`, but only **L078** is unsolvable with all doors treated as walls. The other nine have an optimal path that avoids doors; L074’s door/switch interaction is a special case. This is a design gap, not a data-format gap. See FX-25–FX-28.
3. **Coin data — resolved.** All 48 coin levels are now Perfect-Run-able; no coin is unreachable on a winning run, and an all-coins route fits the optimal move budget. `LevelAssetsTest` enforces this.
4. **Par data — resolved.** L050 is par 5 and L085 is par 8, both equal to their solver optima. The difficulty dips are intentional breathers.
5. **Board/par monotonicity.** The curve is generally rising; World 10 sizes step down (9×9 → 7×7 → 6×6), and L050/L085 are intentional breathers now declared at their true par. The old “non-decreasing everywhere” claim is intentionally not asserted.

**Bottom line:** the per-world element contract is largely met: all 10 worlds use their headline mechanic, multi-color is present across World 10, and the campaign has 100 levels across 10 worlds. Coin and par correctness are now enforced by tests; the remaining design work is door gating in World 8 and the World 10 size claim.

---

## Verification

The per-level table is generated from `app/src/main/assets/levels/*.json` and the solver.
Run `LevelAssetsTest` and the level audit after any asset change.
Current generated per-level specs: `docs/levels/world_01.md` … `world_10.md`.
