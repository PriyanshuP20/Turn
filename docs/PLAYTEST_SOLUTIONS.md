# TURN — Historical Playtest Solutions (Device Snapshot)

> **HISTORICAL — do not use as current level data.** This is a device-verified
> snapshot from **2026-09-02**. Level layouts, pars and mechanics have changed
> since then; several grids and solutions below no longer match the shipped
> assets. Current solver-verified per-level specs are generated in
> `docs/levels/world_01.md` … `world_10.md`. The current fix list is
> `docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md`.

**Device:** Samsung SM-X115
**Snapshot date:** 2026-09-02 23:20
**Method:** Each level played on device via ADB, solver solution replayed, UI state recorded after each move.
**Current status (2026-11-29):** historical reference only.

---

## Level 001

**Board:** 5×5 | **Par:** 2 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#..r#
#...#
##.R#
#####
```

**Solution:** CW → CW

**Initial state:** 1 ball(s) at [(3, 3)], targets at [(1, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 2 moves (par=2)

---


## Level 002

**Board:** 5×5 | **Par:** 2 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#..r#
#...#
#..R#
#####
```

**Solution:** CW → CW

**Initial state:** 1 ball(s) at [(3, 3)], targets at [(1, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 2 moves (par=2)

---


## Level 003

**Board:** 5×5 | **Par:** 2 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#.r.#
#...#
##R##
#####
```

**Solution:** CW → CW

**Initial state:** 1 ball(s) at [(3, 2)], targets at [(1, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,2) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 2 moves (par=2)

---


## Level 004

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#..r#
##..#
#R.##
#####
```

**Solution:** CW → CW → CCW

**Initial state:** 1 ball(s) at [(3, 1)], targets at [(1, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (3,1) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,2) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,2) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 005

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#.#C#
#r..#
#RC##
#####
```

**Solution:** CW → CW → CW

**Initial state:** 1 ball(s) at [(3, 1)], targets at [(2, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (3,1) to (3,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,2) to (2,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2,2) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 006

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#r.C#
##..#
#R..#
#####
```

**Solution:** CW → CW → CW

**Initial state:** 1 ball(s) at [(3, 1)], targets at [(1, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (3,1) to (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,3) to (1,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1,3) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 007

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#.#C#
##.r#
##R.#
#####
```

**Solution:** CCW → CCW → CCW

**Initial state:** 1 ball(s) at [(3, 2)], targets at [(2, 3)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3,2) to (2,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2,2) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 008

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#r..#
#CC##
##.R#
#####
```

**Solution:** CCW → CCW → CW

**Initial state:** 1 ball(s) at [(3, 3)], targets at [(1, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (3,3) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3,2) to (1,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1,2) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 009

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#r..#
#C..#
##RC#
#####
```

**Solution:** CW → CW → CW

**Initial state:** 1 ball(s) at [(3, 2)], targets at [(1, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (3,2) to (3,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1,3) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 010

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#C#.#
#rC##
##.R#
#####
```

**Solution:** CCW → CCW → CW

**Initial state:** 1 ball(s) at [(3, 3)], targets at [(2, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (3,3) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3,2) to (2,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2,2) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 011

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#rC##
##C##
##RC#
#####
```

**Solution:** CCW → CCW → CW

**Initial state:** 1 ball(s) at [(3, 2)], targets at [(1, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3,2) to (1,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1,2) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 012

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
###C#
#Cr##
#R###
#####
```

**Solution:** CW → CW → CCW

**Initial state:** 1 ball(s) at [(3, 1)], targets at [(2, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,1) to (2,1) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2,1) to (2,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 013

**Board:** 5×5 | **Par:** 3 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
###C#
#CCr#
#R###
#####
```

**Solution:** CW → CW → CCW

**Initial state:** 1 ball(s) at [(3, 1)], targets at [(2, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,1) to (2,1) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (2,1) to (2,3) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 3 moves (par=3)

---


## Level 014

**Board:** 5×5 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#Cr##
##.C#
###R#
#####
```

**Solution:** CW → CW → CW → CCW

**Initial state:** 1 ball(s) at [(3, 3)], targets at [(1, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,3) to (2,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2,3) to (2,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2,2) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 015

**Board:** 5×5 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#####
#C.##
#rC##
##R##
#####
```

**Solution:** CW → CW → CW → CW

**Initial state:** 1 ball(s) at [(3, 2)], targets at [(2, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,2) to (1,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1,2) to (1,1) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (1,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 016

**Board:** 6×6 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
######
#..#C#
##C.##
##r..#
#.#R##
######
```

**Solution:** CW → CW → CW → CW

**Initial state:** 1 ball(s) at [(4, 3)], targets at [(3, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,3) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2,3) to (2,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (2,2) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 017

**Board:** 6×6 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
######
#C.###
###.##
#.CC.#
#r.#R#
######
```

**Solution:** CW → CW → CW → CW

**Initial state:** 1 ball(s) at [(4, 4)], targets at [(4, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (3,4) to (3,1) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (3,1) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 018

**Board:** 6×6 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
######
#.####
#C##r#
#..C.#
##.R##
######
```

**Solution:** CW → CW → CCW → CW

**Initial state:** 1 ball(s) at [(4, 3)], targets at [(2, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,3) to (3,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (3,3) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 019

**Board:** 6×6 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
######
##..##
##C.##
##.rC#
##R###
######
```

**Solution:** CW → CW → CCW → CCW

**Initial state:** 1 ball(s) at [(4, 2)], targets at [(3, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,2) to (1,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,2) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 2 cells down from (1,3) to (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 020

**Board:** 6×6 | **Par:** 4 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
######
#.####
###CC#
#.#.r#
##RC##
######
```

**Solution:** CW → CW → CCW → CCW

**Initial state:** 1 ball(s) at [(4, 2)], targets at [(3, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (4,2) to (4,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,3) to (2,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2,3) to (2,4) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (2,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 021

**Board:** 6×6 | **Par:** 4 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
##..##
#.#.n#
##..r#
#.NR.#
######
```

**Solution:** CCW → CCW → CCW → CW

**Initial state:** 2 ball(s) at [(4, 2), (4, 3)], targets at [(2, 4), (3, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (4,2) to (4,1); ball 2 slid 1 cells left from (4,3) to (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 stayed at (4,1); ball 2 slid 1 cells up from (4,2) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (4,1) to (4,4); ball 2 slid 2 cells right from (3,2) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,4) to (3,4); ball 2 slid 1 cells up from (3,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 022

**Board:** 6×6 | **Par:** 4 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
##r..#
#r#..#
#....#
#R.R##
######
```

**Solution:** CW → CW → CW → CCW

**Initial state:** 2 ball(s) at [(4, 1), (4, 3)], targets at [(1, 2), (2, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (4,1) to (4,2); ball 2 stayed at (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,2) to (3,2); ball 2 slid 3 cells up from (4,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3,2) to (3,1); ball 2 slid 1 cells left from (1,3) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3,1) to (2,1); ball 2 stayed at (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 023

**Board:** 6×6 | **Par:** 4 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#r.###
#..#r#
#....#
#..RR#
######
```

**Solution:** CW → CW → CW → CCW

**Initial state:** 2 ball(s) at [(4, 3), (4, 4)], targets at [(1, 1), (2, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,3) to (3,3); ball 2 slid 2 cells up from (4,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (3,3) to (3,1); ball 2 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3,1) to (1,1); ball 2 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 4 moves (par=4)

---


## Level 024

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#..#.#
##...#
#r...#
#R#rR#
######
```

**Solution:** CW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(4, 1), (4, 4)], targets at [(3, 1), (4, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,1); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,1) to (3,1); ball 2 slid 3 cells up from (4,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (3,1) to (3,4); ball 2 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3,4) to (4,4); ball 2 slid 2 cells down from (1,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (4,4) to (4,3); ball 2 slid 3 cells left from (3,4) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 025

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#...r#
#...r#
#.####
#R..R#
######
```

**Solution:** CCW → CCW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(4, 1), (4, 4)], targets at [(1, 4), (2, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (4,1); ball 2 slid 2 cells left from (4,4) to (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (4,1) to (1,1); ball 2 stayed at (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 slid 1 cells left from (4,2) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 2 cells up from (4,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1,1) to (1,4); ball 2 slid 3 cells right from (2,1) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 026

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
##.rn#
#..#.#
#.##.#
#.N.R#
######
```

**Solution:** CCW → CCW → CCW → CW → CCW

**Initial state:** 2 ball(s) at [(4, 2), (4, 4)], targets at [(1, 3), (1, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (4,2) to (4,1); ball 2 slid 2 cells left from (4,4) to (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (4,1) to (2,1); ball 2 stayed at (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2,1) to (2,2); ball 2 slid 2 cells right from (4,2) to (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (2,2) to (1,2); ball 2 slid 3 cells up from (4,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,2) to (1,3); ball 2 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 027

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
##..r#
#..r##
#....#
#R.#R#
######
```

**Solution:** CW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(4, 1), (4, 4)], targets at [(1, 4), (2, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (4,1) to (4,2); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,2) to (1,2); ball 2 slid 1 cells up from (4,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,2); ball 2 slid 3 cells left from (3,4) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,2); ball 2 slid 1 cells up from (3,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1,2) to (1,4); ball 2 slid 2 cells right from (2,1) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 028

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#rr..#
#.#.##
#...##
#.#RR#
######
```

**Solution:** CW → CW → CW → CCW → CW

**Initial state:** 2 ball(s) at [(4, 3), (4, 4)], targets at [(1, 1), (1, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,3) to (1,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1,3) to (1,1); ball 2 slid 1 cells left from (4,4) to (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 3 cells up from (4,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 slid 1 cells left from (1,3) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 029

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#.#r.#
#...##
#....#
#r.RR#
######
```

**Solution:** CW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(4, 3), (4, 4)], targets at [(1, 3), (4, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,3) to (1,3); ball 2 slid 1 cells up from (4,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,3) to (1,4); ball 2 stayed at (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 stayed at (1,4); ball 2 slid 1 cells down from (3,4) to (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (1,4) to (1,3); ball 2 slid 3 cells left from (4,4) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 030

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#...n#
###.##
#..r##
#R..N#
######
```

**Solution:** CW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(4, 1), (4, 4)], targets at [(1, 4), (3, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,3) to (1,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1,3) to (1,1); ball 2 slid 3 cells left from (4,4) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 1 cells up from (4,1) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1,1) to (1,4); ball 2 slid 2 cells right from (3,1) to (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 031

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#..#r#
##r..#
#..#.#
#R..R#
######
```

**Solution:** CW → CW → CCW → CW → CW

**Initial state:** 2 ball(s) at [(4, 1), (4, 4)], targets at [(1, 4), (2, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3); ball 2 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (4,3); ball 2 slid 3 cells up from (4,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (4,3) to (4,4); ball 2 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,4) to (2,4); ball 2 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (2,4) to (2,2); ball 2 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 032

**Board:** 6×6 | **Par:** 5 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
######
#....#
#...##
#...r#
#RR.r#
######
```

**Solution:** CW → CW → CW → CW → CW

**Initial state:** 2 ball(s) at [(4, 1), (4, 2)], targets at [(3, 4), (4, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3); ball 2 slid 2 cells right from (4,2) to (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,3) to (1,3); ball 2 slid 1 cells up from (4,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1,3) to (1,1); ball 2 slid 3 cells left from (3,4) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1,1) to (3,1); ball 2 slid 1 cells down from (3,1) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (3,1) to (3,4); ball 2 slid 3 cells right from (4,1) to (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 033

**Board:** 6×6 | **Par:** 5 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
######
#.#r.#
##r#r#
#....#
##RRR#
######
```

**Solution:** CW → CW → CCW → CW → CW

**Initial state:** 3 ball(s) at [(4, 2), (4, 3), (4, 4)], targets at [(1, 3), (2, 2), (2, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,2); ball 2 stayed at (4,3); ball 3 stayed at (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,2) to (2,2); ball 2 slid 1 cells up from (4,3) to (3,3); ball 3 slid 3 cells up from (4,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 stayed at (2,2); ball 2 slid 1 cells right from (3,3) to (3,4); ball 3 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 stayed at (2,2); ball 2 slid 1 cells up from (3,4) to (2,4); ball 3 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (2,2); ball 2 stayed at (2,4); ball 3 slid 1 cells left from (1,4) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 5 moves (par=5)

---


## Level 034

**Board:** 6×6 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
######
#..###
#..rr#
###r.#
#RRR##
######
```

**Solution:** CW → CW → CCW → CW → CCW → CW

**Initial state:** 3 ball(s) at [(4, 1), (4, 2), (4, 3)], targets at [(2, 3), (2, 4), (3, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4,1); ball 2 stayed at (4,2); ball 3 stayed at (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (4,1); ball 2 stayed at (4,2); ball 3 slid 2 cells up from (4,3) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (4,1) to (4,2); ball 2 slid 1 cells right from (4,2) to (4,3); ball 3 slid 1 cells right from (2,3) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 stayed at (4,2); ball 2 slid 2 cells up from (4,3) to (2,3); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (4,2) to (4,3); ball 2 stayed at (2,3); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4,3) to (3,3); ball 2 stayed at (2,3); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 035

**Board:** 6×6 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
######
##.rr#
##..##
#.#.r#
#.RRR#
######
```

**Solution:** CCW → CCW → CCW → CCW → CW → CW

**Initial state:** 3 ball(s) at [(4, 2), (4, 3), (4, 4)], targets at [(1, 3), (1, 4), (3, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (4,2) to (4,1); ball 2 slid 1 cells left from (4,3) to (4,2); ball 3 slid 1 cells left from (4,4) to (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (4,1) to (3,1); ball 2 stayed at (4,2); ball 3 slid 3 cells up from (4,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 stayed at (3,1); ball 2 slid 2 cells right from (4,2) to (4,4); ball 3 slid 1 cells right from (1,3) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3,1) to (4,1); ball 2 stayed at (4,4); ball 3 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3); ball 2 stayed at (4,4); ball 3 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4,3) to (1,3); ball 2 slid 1 cells up from (4,4) to (3,4); ball 3 stayed at (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 036

**Board:** 7×7 | **Par:** 6 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#r....#
#r....#
#.....#
#.#...#
#..#RR#
#######
```

**Solution:** CW → CW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(5, 4), (5, 5)], targets at [(1, 1), (2, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,4); ball 2 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5,4) to (1,4); ball 2 slid 4 cells up from (5,5) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (1,4) to (1,1); ball 2 slid 3 cells left from (1,5) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 4 cells down from (1,1) to (5,1); ball 2 slid 2 cells down from (1,2) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 stayed at (5,1); ball 2 slid 1 cells left from (3,2) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (5,1) to (2,1); ball 2 slid 2 cells up from (3,1) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 037

**Board:** 7×7 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#..r.r#
##....#
#r....#
#...#.#
#R#R.R#
#######
```

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(5, 1), (5, 3), (5, 5)], targets at [(1, 3), (1, 5), (3, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,1); ball 2 slid 1 cells right from (5,3) to (5,4); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,1) to (3,1); ball 2 stayed at (5,4); ball 3 slid 4 cells up from (5,5) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (3,1) to (3,5); ball 2 slid 1 cells right from (5,4) to (5,5); ball 3 stayed at (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3,5) to (4,5); ball 2 stayed at (5,5); ball 3 slid 2 cells down from (1,5) to (3,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 stayed at (4,5); ball 2 slid 2 cells left from (5,5) to (5,3); ball 3 slid 4 cells left from (3,5) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (4,5) to (1,5); ball 2 slid 4 cells up from (5,3) to (1,3); ball 3 stayed at (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 038

**Board:** 7×7 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
##.#.##
#.....#
#r..#.#
#r....#
#rRRR.#
#######
```

**Solution:** CW → CW → CCW → CCW → CCW → CW

**Initial state:** 3 ball(s) at [(5, 2), (5, 3), (5, 4)], targets at [(3, 1), (4, 1), (5, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5,2) to (5,3); ball 2 slid 1 cells right from (5,3) to (5,4); ball 3 slid 1 cells right from (5,4) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (5,3) to (2,3); ball 2 slid 1 cells up from (5,4) to (4,4); ball 3 slid 3 cells up from (5,5) to (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2,3) to (2,4); ball 2 slid 1 cells right from (4,4) to (4,5); ball 3 stayed at (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 stayed at (2,4); ball 2 slid 1 cells down from (4,5) to (5,5); ball 3 slid 2 cells down from (2,5) to (4,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (2,4) to (2,1); ball 2 slid 4 cells left from (5,5) to (5,1); ball 3 slid 4 cells left from (4,5) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (2,1) to (3,1); ball 2 stayed at (5,1); ball 3 stayed at (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 039

**Board:** 7×7 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#.r.###
#...#.#
##....#
#r....#
#r.RRR#
#######
```

**Solution:** CW → CW → CCW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(5, 3), (5, 4), (5, 5)], targets at [(1, 2), (4, 1), (5, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,3); ball 2 stayed at (5,4); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5,3) to (1,3); ball 2 slid 2 cells up from (5,4) to (3,4); ball 3 slid 3 cells up from (5,5) to (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 stayed at (1,3); ball 2 slid 1 cells right from (3,4) to (3,5); ball 3 stayed at (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 4 cells down from (1,3) to (5,3); ball 2 slid 2 cells down from (3,5) to (5,5); ball 3 slid 2 cells down from (2,5) to (4,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (5,3) to (5,1); ball 2 slid 3 cells left from (5,5) to (5,2); ball 3 slid 4 cells left from (4,5) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (5,1); ball 2 slid 4 cells up from (5,2) to (1,2); ball 3 stayed at (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 040

**Board:** 7×7 | **Par:** 6 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
##....#
#....r#
#....r#
#.#..r#
#RR#R##
#######
```

**Solution:** CW → CW → CW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(5, 1), (5, 2), (5, 4)], targets at [(2, 5), (3, 5), (4, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,1); ball 2 stayed at (5,2); ball 3 stayed at (5,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (5,1) to (2,1); ball 2 stayed at (5,2); ball 3 slid 4 cells up from (5,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (2,1); ball 2 slid 1 cells left from (5,2) to (5,1); ball 3 slid 2 cells left from (1,4) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (2,1); ball 2 slid 2 cells up from (5,1) to (3,1); ball 3 stayed at (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (2,1) to (2,5); ball 2 slid 4 cells right from (3,1) to (3,5); ball 3 slid 3 cells right from (1,2) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (2,5) to (3,5); ball 2 slid 1 cells down from (3,5) to (4,5); ball 3 slid 1 cells down from (1,5) to (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 041

**Board:** 7×7 | **Par:** 6 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#######
##.r..#
#..C#.#
#C....#
##.C..#
#.O.R##
#######
```

**Solution:** CW → CW → CW → CCW → CCW → CW

**Initial state:** 1 ball(s) at [(5, 4)], targets at [(1, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (3,4) to (3,1) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (2,1) to (2,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 1 cells up from (2,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 042

**Board:** 7×7 | **Par:** 6 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#######
#.....#
#.O#.##
#r.#..#
##..O.#
#.CR..#
#######
```

**Solution:** CW → CW → CW → CCW → CW → CW

**Initial state:** 1 ball(s) at [(5, 3)], targets at [(3, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (5,3) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,5) to (3,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3,5) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (1,4) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1,1) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 043

**Board:** 7×7 | **Par:** 6 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#....r#
#OC.#.#
#...C##
##.C..#
#rR..R#
#######
```

**Solution:** CCW → CCW → CCW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(5, 2), (5, 5)], targets at [(1, 5), (5, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (5,2) to (5,1); ball 2 slid 3 cells left from (5,5) to (5,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 stayed at (5,1); ball 2 slid 4 cells up from (5,2) to (1,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (5,1) to (5,5); ball 2 slid 3 cells right from (1,2) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 stayed at (5,5); ball 2 slid 1 cells down from (1,5) to (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (5,5) to (5,1); ball 2 stayed at (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (5,1); ball 2 slid 1 cells up from (2,5) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 6 moves (par=6)

---


## Level 044

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#...rr#
#.#C..#
#..#.##
#C.O#.#
#RCR.O#
#######
```

**Solution:** CCW → CCW → CW → CCW → CCW → CW → CCW

**Initial state:** 2 ball(s) at [(5, 1), (5, 3)], targets at [(1, 4), (1, 5)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (5,1); ball 2 slid 1 cells left from (5,3) to (5,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5,1) to (1,1) through coin; ball 2 slid 2 cells up from (5,2) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 slid 1 cells left from (3,2) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 1 cells up from (3,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (1,1) to (1,5); ball 2 stayed at (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 stayed at (1,5); ball 2 slid 1 cells up from (2,1) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 stayed at (1,5); ball 2 slid 3 cells right from (1,1) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 045

**Board:** 7×7 | **Par:** 7 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#######
##.O..#
#..O..#
#.....#
#..C.C#
#.r#R##
#######
```

**Solution:** CW → CW → CCW → CCW → CCW → CW → CW

**Initial state:** 1 ball(s) at [(5, 4)], targets at [(5, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,4) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 3 cells down from (1,5) to (4,5) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (4,5) to (4,1) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (4,1) to (5,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5,1) to (5,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 046

**Board:** 7×7 | **Par:** 7 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
#######
#O....#
#.#r.C#
#....##
#....C#
##..RC#
#######
```

**Solution:** CCW → CCW → CCW → CW → CCW → CCW → CCW

**Initial state:** 1 ball(s) at [(5, 4)], targets at [(2, 3)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (5,4) to (5,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (5,2) to (3,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (3,2) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,4) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (1,5) to (2,5) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (2,5) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 047

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#...rr#
#.O.#.#
##.O..#
#...CC#
#R.R..#
#######
```

**Solution:** CW → CW → CCW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(5, 1), (5, 3)], targets at [(1, 4), (1, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (5,1) to (5,4); ball 2 slid 2 cells right from (5,3) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,4) to (3,4) through coin; ball 2 slid 4 cells up from (5,5) to (1,5) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (3,4) to (3,5); ball 2 stayed at (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3,5) to (2,5); ball 2 stayed at (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (2,5); ball 2 slid 4 cells left from (1,5) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2,5) to (1,5); ball 2 stayed at (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 stayed at (1,5); ball 2 slid 3 cells right from (1,1) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 048

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#O#r..#
#...C.#
##....#
#r....#
##R.#R#
#######
```

**Solution:** CW → CW → CCW → CCW → CCW → CCW → CW

**Initial state:** 2 ball(s) at [(5, 2), (5, 5)], targets at [(1, 3), (4, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5,2) to (5,3); ball 2 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5,3) to (1,3); ball 2 slid 4 cells up from (5,5) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,3) to (1,4); ball 2 stayed at (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 3 cells down from (1,4) to (4,4) through coin; ball 2 slid 4 cells down from (1,5) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (4,4) to (4,1); ball 2 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (4,1); ball 2 slid 4 cells up from (5,5) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 stayed at (4,1); ball 2 slid 2 cells left from (1,5) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 049

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#rr...#
#...#.#
#...O##
#.#..C#
#R.CRC#
#######
```

**Solution:** CCW → CCW → CW → CCW → CCW → CW → CW

**Initial state:** 2 ball(s) at [(5, 1), (5, 4)], targets at [(1, 1), (1, 2)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (5,1); ball 2 slid 2 cells left from (5,4) to (5,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5,1) to (1,1); ball 2 stayed at (5,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 slid 1 cells left from (5,2) to (5,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 3 cells up from (5,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (1,1) to (1,5); ball 2 slid 2 cells right from (2,1) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 stayed at (1,5); ball 2 slid 1 cells up from (2,3) to (1,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (1,5) to (1,2); ball 2 slid 2 cells left from (1,3) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 050

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#Cr##.#
#...Cr#
#.#.O##
#...#.#
##..RR#
#######
```

**Solution:** CCW → CCW → CW → CW → CW → CW → CCW

**Initial state:** 2 ball(s) at [(5, 4), (5, 5)], targets at [(1, 2), (2, 5)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (5,4) to (5,2); ball 2 slid 2 cells left from (5,5) to (5,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (5,2) to (4,2); ball 2 slid 3 cells up from (5,3) to (2,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (4,2) to (4,1); ball 2 slid 2 cells left from (2,3) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 stayed at (4,1); ball 2 slid 1 cells down from (2,1) to (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3); ball 2 stayed at (3,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,3) to (2,3); ball 2 slid 2 cells up from (3,1) to (1,1) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (2,3) to (2,5) through coin; ball 2 slid 1 cells right from (1,1) to (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 051

**Board:** 7×7 | **Par:** 7 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#######
#C.##.#
#....C#
##r...#
#.C.###
#r.RRO#
#######
```

**Solution:** CCW → CCW → CCW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(5, 3), (5, 4)], targets at [(3, 2), (5, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (5,3) to (5,1); ball 2 slid 2 cells left from (5,4) to (5,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (5,1) to (4,1); ball 2 slid 4 cells up from (5,2) to (1,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (4,1) to (4,3) through coin; ball 2 stayed at (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4,3) to (2,3); ball 2 stayed at (1,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (2,3) to (2,5) through coin; ball 2 stayed at (1,2); collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (2,5) to (3,5); ball 2 slid 4 cells down from (1,2) to (5,2) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (3,5) to (3,2); ball 2 slid 1 cells left from (5,2) to (5,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 052

**Board:** 7×7 | **Par:** 7 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#O#..C#
##....#
#.OC#.#
#r....#
#rrRRR#
#######
```

**Solution:** CW → CW → CW → CW → CW → CCW → CCW

**Initial state:** 3 ball(s) at [(5, 3), (5, 4), (5, 5)], targets at [(4, 1), (5, 1), (5, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,3); ball 2 stayed at (5,4); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5,3) to (1,3) through coin; ball 2 slid 1 cells up from (5,4) to (4,4); ball 3 slid 4 cells up from (5,5) to (1,5) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,3); ball 2 slid 3 cells left from (4,4) to (4,1); ball 3 slid 1 cells left from (1,5) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 4 cells down from (1,3) to (5,3) through coin; ball 2 slid 1 cells down from (4,1) to (5,1); ball 3 slid 1 cells down from (1,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (5,3) to (5,5); ball 2 slid 3 cells right from (5,1) to (5,4); ball 3 slid 1 cells right from (2,4) to (2,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (5,5); ball 2 stayed at (5,4); ball 3 slid 2 cells down from (2,5) to (4,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (5,5) to (5,2); ball 2 slid 3 cells left from (5,4) to (5,1); ball 3 slid 4 cells left from (4,5) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 053

**Board:** 7×7 | **Par:** 7 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
##O.#.#
#..#r##
#rrC.C#
#.##.##
#RR.R##
#######
```

**Solution:** CW → CW → CCW → CW → CCW → CW → CW

**Initial state:** 3 ball(s) at [(5, 1), (5, 2), (5, 4)], targets at [(2, 4), (3, 1), (3, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5,1) to (5,2); ball 2 slid 1 cells right from (5,2) to (5,3); ball 3 stayed at (5,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (5,2); ball 2 stayed at (5,3); ball 3 slid 3 cells up from (5,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (5,2) to (5,3); ball 2 slid 1 cells right from (5,3) to (5,4); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 stayed at (5,3); ball 2 slid 2 cells up from (5,4) to (3,4); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (5,3) to (5,4); ball 2 slid 1 cells right from (3,4) to (3,5) through coin; ball 3 stayed at (2,4); collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,4) to (3,4); ball 2 stayed at (3,5); ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (3,4) to (3,1) through coin; ball 2 slid 3 cells left from (3,5) to (3,2) through coin; ball 3 stayed at (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 7 moves (par=7)

---


## Level 054

**Board:** 7×7 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#rCOr.#
#...r.#
#.##.C#
#....##
#R.RR##
#######
```

**Solution:** CCW → CCW → CW → CCW → CW → CW → CW → CW

**Initial state:** 3 ball(s) at [(5, 1), (5, 3), (5, 4)], targets at [(1, 1), (1, 4), (2, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (5,1); ball 2 slid 1 cells left from (5,3) to (5,2); ball 3 slid 1 cells left from (5,4) to (5,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5,1) to (1,1); ball 2 slid 1 cells up from (5,2) to (4,2); ball 3 slid 1 cells up from (5,3) to (4,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 slid 1 cells left from (4,2) to (4,1); ball 3 slid 1 cells left from (4,3) to (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,1); ball 2 slid 2 cells up from (4,1) to (2,1); ball 3 stayed at (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 stayed at (2,1); ball 3 slid 1 cells left from (4,2) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1,1) to (3,1); ball 2 slid 2 cells down from (2,1) to (4,1); ball 3 slid 1 cells down from (4,1) to (5,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 stayed at (3,1); ball 2 slid 3 cells right from (4,1) to (4,4); ball 3 slid 3 cells right from (5,1) to (5,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3,1) to (1,1); ball 2 slid 3 cells up from (4,4) to (1,4); ball 3 slid 3 cells up from (5,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 055

**Board:** 7×7 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#.C.#O#
#C.#rC#
#.#Cr##
#.##.r#
#..RRR#
#######
```

**Solution:** CW → CW → CW → CCW → CW → CW → CW → CW

**Initial state:** 3 ball(s) at [(5, 3), (5, 4), (5, 5)], targets at [(2, 4), (3, 4), (4, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5,3); ball 2 stayed at (5,4); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (5,3); ball 2 slid 3 cells up from (5,4) to (2,4); ball 3 slid 1 cells up from (5,5) to (4,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (5,3) to (5,1); ball 2 stayed at (2,4); ball 3 slid 1 cells left from (4,5) to (4,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5,1) to (1,1) through coin; ball 2 stayed at (2,4); ball 3 slid 1 cells up from (4,4) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1,1); ball 2 stayed at (2,4); ball 3 slid 1 cells left from (3,4) to (3,3) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 4 cells down from (1,1) to (5,1) through coin; ball 2 slid 3 cells down from (2,4) to (5,4); ball 3 stayed at (3,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (5,1) to (5,4); ball 2 slid 1 cells right from (5,4) to (5,5); ball 3 slid 1 cells right from (3,3) to (3,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5,4) to (3,4); ball 2 slid 1 cells up from (5,5) to (4,5); ball 3 slid 1 cells up from (3,4) to (2,4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 056

**Board:** 8×8 | **Par:** 8 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#..#..##
#C.....#
#......#
#C.O.r##
#C...#C#
#.r#RR.#
########
```

**Solution:** CCW → CCW → CW → CW → CCW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(6, 4), (6, 5)], targets at [(4, 5), (6, 2)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (6,4); ball 2 stayed at (6,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6,4) to (1,4); ball 2 stayed at (6,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1,4); ball 2 slid 1 cells left from (6,5) to (6,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 4 cells down from (1,4) to (5,4); ball 2 stayed at (6,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (5,4) to (5,1) through coin; ball 2 stayed at (6,4); collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5,1) to (1,1) through coin; ball 2 slid 5 cells up from (6,4) to (1,4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1,1) to (1,2); ball 2 slid 1 cells right from (1,4) to (1,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 5 cells down from (1,2) to (6,2); ball 2 slid 3 cells down from (1,5) to (4,5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 057

**Board:** 8×8 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
########
#.#..#.#
#Cr#C.##
#...#..#
#...r###
##.#Or##
#RR#R.##
########
```

**Solution:** CW → CW → CCW → CW → CCW → CCW → CW → CW

**Initial state:** 3 ball(s) at [(6, 1), (6, 2), (6, 4)], targets at [(2, 2), (4, 4), (5, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6,1); ball 2 stayed at (6,2); ball 3 slid 1 cells right from (6,4) to (6,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (6,1); ball 2 slid 4 cells up from (6,2) to (2,2); ball 3 slid 1 cells up from (6,5) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (6,1) to (6,2); ball 2 stayed at (2,2); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 3 cells up from (6,2) to (3,2); ball 2 stayed at (2,2); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (3,2) to (3,3); ball 2 stayed at (2,2); ball 3 stayed at (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3,3) to (4,3); ball 2 slid 4 cells down from (2,2) to (6,2); ball 3 slid 1 cells down from (5,5) to (6,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (4,3) to (4,4); ball 2 stayed at (6,2); ball 3 stayed at (6,5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 stayed at (4,4); ball 2 slid 4 cells up from (6,2) to (2,2); ball 3 slid 1 cells up from (6,5) to (5,5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 058

**Board:** 8×8 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
########
#.#...r#
#.....r#
#C##.###
#rC....#
##.O...#
####RRR#
########
```

**Solution:** CW → CW → CW → CCW → CW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(6, 4), (6, 5), (6, 6)], targets at [(1, 6), (2, 6), (4, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6,4); ball 2 stayed at (6,5); ball 3 stayed at (6,6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6,4) to (1,4); ball 2 slid 2 cells up from (6,5) to (4,5); ball 3 slid 2 cells up from (6,6) to (4,6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1,4) to (1,3); ball 2 slid 4 cells left from (4,5) to (4,1) through coin; ball 3 slid 4 cells left from (4,6) to (4,2) through coin; collected 1 coin(s) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1,3); ball 2 slid 3 cells up from (4,1) to (1,1) through coin; ball 3 stayed at (4,2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1,3); ball 2 stayed at (1,1); ball 3 slid 1 cells left from (4,2) to (4,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (1,3); ball 2 stayed at (1,1); ball 3 slid 2 cells up from (4,1) to (2,1) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1,3) to (1,6); ball 2 stayed at (1,1); ball 3 slid 5 cells right from (2,1) to (2,6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 stayed at (1,6); ball 2 slid 3 cells down from (1,1) to (4,1) through coin; ball 3 stayed at (2,6) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 059

**Board:** 8×8 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
########
#r.....#
#.#.C..#
##..O..#
#r#C..##
#.r..###
#...RRR#
########
```

**Solution:** CCW → CCW → CW → CW → CW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(6, 4), (6, 5), (6, 6)], targets at [(1, 1), (4, 1), (5, 2)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (6,4) to (6,1); ball 2 slid 3 cells left from (6,5) to (6,2); ball 3 slid 3 cells left from (6,6) to (6,3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (6,1) to (4,1); ball 2 slid 1 cells up from (6,2) to (5,2); ball 3 slid 5 cells up from (6,3) to (1,3) through coin [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (4,1); ball 2 slid 1 cells left from (5,2) to (5,1); ball 3 slid 2 cells left from (1,3) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (4,1) to (5,1); ball 2 slid 1 cells down from (5,1) to (6,1); ball 3 slid 1 cells down from (1,1) to (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (5,1) to (5,4); ball 2 slid 5 cells right from (6,1) to (6,6); ball 3 stayed at (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (5,4) to (6,4); ball 2 stayed at (6,6); ball 3 stayed at (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (6,4) to (6,1); ball 2 slid 4 cells left from (6,6) to (6,2); ball 3 stayed at (2,1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (6,1) to (4,1); ball 2 slid 1 cells up from (6,2) to (5,2); ball 3 slid 1 cells up from (2,1) to (1,1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---


## Level 060

**Board:** 8×8 | **Par:** 8 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
########
###...##
##O....#
#.#OCC##
#.###.##
##.#..r#
#.rRRRr#
########
```

**Solution:** CW → CW → CCW → CCW → CCW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(6, 3), (6, 4), (6, 5)], targets at [(5, 6), (6, 2), (6, 6)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6,3) to (6,4); ball 2 slid 1 cells right from (6,4) to (6,5); ball 3 slid 1 cells right from (6,5) to (6,6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (6,4) to (5,4); ball 2 slid 5 cells up from (6,5) to (1,5) through coin; ball 3 slid 1 cells up from (6,6) to (5,6) [UI: [desc:Undo last turn. Hold to rewind through history]]