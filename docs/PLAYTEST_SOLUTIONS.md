# TURN — Playtest Solutions (Device-Verified)

**Device:** Samsung SM-X115
**Date:** 2026-09-02 23:20
**Method:** Each level played on device via ADB, solver solution replayed, UI state recorded after each move.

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

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 3) to (6, 4); ball 2 slid 1 cells right from (6, 4) to (6, 5); ball 3 slid 1 cells right from (6, 5) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (6, 4) to (5, 4); ball 2 slid 5 cells up from (6, 5) to (1, 5); ball 3 slid 1 cells up from (6, 6) to (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (5, 4) to (5, 5); ball 2 stayed at (1, 5); ball 3 stayed at (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (5, 5) to (6, 5); ball 2 slid 4 cells down from (1, 5) to (5, 5); ball 3 slid 1 cells down from (5, 6) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (6, 5) to (6, 1); ball 2 slid 1 cells left from (5, 5) to (5, 4); ball 3 slid 4 cells left from (6, 6) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (6, 1); ball 2 stayed at (5, 4); ball 3 slid 1 cells up from (6, 2) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (6, 1) to (6, 6); ball 2 slid 2 cells right from (5, 4) to (5, 6); ball 3 stayed at (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 stayed at (6, 6); ball 2 stayed at (5, 6); ball 3 slid 1 cells down from (5, 2) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---

## Level 061

**Board:** 8×8 | **Par:** 8 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
########
#......#
#II#...#
##..#..#
##I..#.#
#r...#.#
#..#.R.#
########
```

**Solution:** CW → CW → CW → CW → CW → CCW → CCW → CCW

**Initial state:** 1 ball(s) at [(6, 5)], targets at [(5, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 5) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6, 6) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 5 cells left from (1, 6) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (1, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 4 cells down from (2, 1) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (6, 2) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (6, 1) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---

## Level 062

**Board:** 8×8 | **Par:** 8 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
########
#......#
#.#....#
#....#.#
#...#..#
#...r.##
#R.#..I#
########
```

**Solution:** CCW → CCW → CCW → CCW → CCW → CW → CCW → CCW

**Initial state:** 1 ball(s) at [(6, 1)], targets at [(5, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (1, 1) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 3 cells down from (1, 6) to (4, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (4, 6) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (4, 5) to (6, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (6, 5) to (6, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (6, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---

## Level 063

**Board:** 8×8 | **Par:** 8 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
##.r.I.#
#r....##
#.#.I.I#
#.###.##
#...#..#
#.RR...#
########
```

**Solution:** CW → CW → CW → CCW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(6, 2), (6, 3)], targets at [(1, 3), (2, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (6, 2) to (6, 5); ball 2 slid 3 cells right from (6, 3) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6, 5) to (1, 6); ball 2 slid 1 cells up from (6, 6) to (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (1, 6) to (1, 2); ball 2 slid 1 cells left from (5, 6) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 2); ball 2 slid 4 cells up from (5, 5) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1, 2); ball 2 slid 3 cells left from (1, 6) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (1, 2) to (2, 2); ball 2 slid 2 cells down from (1, 3) to (3, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (2, 2) to (2, 1); ball 2 stayed at (3, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 stayed at (2, 1); ball 2 slid 2 cells up from (3, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 8 moves (par=8)

---

## Level 064

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#..rr#.#
#I..#..#
#...#..#
#.....I#
#.....##
##IO#RR#
########
```

**Solution:** CW → CW → CW → CCW → CCW → CCW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(6, 5), (6, 6)], targets at [(1, 3), (1, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 5); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (6, 5) to (2, 5); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (2, 5); ball 2 slid 1 cells left from (6, 6) to (6, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (2, 5); ball 2 slid 3 cells up from (6, 5) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2, 5) to (2, 6); ball 2 slid 1 cells right from (3, 5) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 4 cells down from (2, 6) to (6, 2); ball 2 slid 5 cells down from (3, 6) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 5 cells up from (6, 2) to (1, 1); ball 2 stayed at (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 4 cells up from (5, 1) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 1) to (1, 3); ball 2 slid 1 cells right from (1, 3) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 065

**Board:** 8×8 | **Par:** 9 | **Balls:** 1 | **Bounce:** False

**Grid:**
```
########
#......#
#.#..I.#
#..I#r.#
#..I..##
##..I..#
#...O#R#
########
```

**Solution:** CW → CW → CW → CCW → CW → CCW → CCW → CCW → CCW

**Initial state:** 1 ball(s) at [(6, 6)], targets at [(3, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 1 cells up from (6, 6) to (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (5, 6) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (5, 2) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3, 2) to (3, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (1, 1) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 2 cells down from (1, 6) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (3, 6) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 066

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#.#..###
#.O....#
#.#O#.I#
#r...#.#
#..#...#
#rR.#.R#
########
```

**Solution:** CCW → CCW → CW → CCW → CW → CW → CW → CW → CW

**Initial state:** 2 ball(s) at [(6, 2), (6, 6)], targets at [(4, 1), (6, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (6, 2) to (6, 1); ball 2 slid 1 cells left from (6, 6) to (6, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6, 1) to (1, 1); ball 2 slid 1 cells up from (6, 5) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (5, 5) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 1 cells up from (5, 4) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 3 cells left from (4, 4) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 4 cells down from (1, 1) to (5, 1); ball 2 slid 2 cells down from (4, 1) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5, 1) to (5, 2); ball 2 slid 2 cells right from (6, 1) to (6, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 1 cells up from (5, 2) to (4, 2); ball 2 stayed at (6, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (4, 2) to (4, 1); ball 2 slid 2 cells left from (6, 3) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 067

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#r.....#
#.#....#
#.#.#..#
#....###
#r....##
#R#R..I#
########
```

**Solution:** CCW → CCW → CW → CW → CCW → CW → CW → CW → CW

**Initial state:** 2 ball(s) at [(6, 1), (6, 3)], targets at [(1, 1), (5, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 1); ball 2 stayed at (6, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6, 1) to (1, 1); ball 2 slid 5 cells up from (6, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (1, 3) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (1, 1) to (6, 1); ball 2 stayed at (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 1); ball 2 slid 1 cells left from (1, 2) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 stayed at (6, 1); ball 2 slid 4 cells down from (1, 1) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 1); ball 2 slid 4 cells right from (5, 1) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6, 1) to (1, 1); ball 2 stayed at (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 4 cells left from (5, 5) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 068

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#..I.rr#
#.#.#..#
#.O###.#
#.....I#
#I....##
#...IRR#
########
```

**Solution:** CW → CW → CW → CW → CCW → CCW → CCW → CW → CCW

**Initial state:** 2 ball(s) at [(6, 5), (6, 6)], targets at [(1, 5), (1, 6)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 5); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (6, 5) to (4, 5); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (4, 5) to (4, 1); ball 2 slid 5 cells left from (6, 6) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (4, 1) to (5, 1); ball 2 stayed at (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 4 cells up from (5, 1) to (1, 1); ball 2 stayed at (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 4 cells up from (6, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (1, 1) to (1, 6); ball 2 stayed at (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 stayed at (1, 6); ball 2 slid 1 cells up from (2, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 stayed at (1, 6); ball 2 slid 4 cells right from (1, 1) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 069

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
##.I...#
#....r##
#.....r#
#....#.#
#.....##
#RR#I.##
########
```

**Solution:** CW → CW → CCW → CW → CW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(6, 1), (6, 2)], targets at [(2, 5), (3, 6)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 1); ball 2 stayed at (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (6, 1) to (2, 1); ball 2 slid 5 cells up from (6, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (2, 1) to (2, 5); ball 2 slid 4 cells right from (1, 2) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (2, 5) to (1, 5); ball 2 stayed at (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (1, 5) to (1, 2); ball 2 slid 3 cells left from (1, 6) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (1, 2) to (6, 2); ball 2 slid 4 cells down from (1, 3) to (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (6, 2) to (6, 1); ball 2 slid 2 cells left from (5, 3) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (6, 1) to (3, 1); ball 2 slid 3 cells up from (5, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (3, 1) to (3, 6); ball 2 slid 4 cells right from (2, 1) to (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 070

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#.#r...#
#....#.#
##I.#..#
#r.....#
#OI#.I##
##.IRR.#
########
```

**Solution:** CW → CW → CW → CCW → CCW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(6, 4), (6, 5)], targets at [(1, 3), (4, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 4) to (6, 5); ball 2 slid 1 cells right from (6, 5) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (6, 5) to (3, 5); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (3, 5); ball 2 slid 4 cells left from (6, 6) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (3, 5); ball 2 slid 4 cells up from (6, 2) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (3, 5) to (3, 6); ball 2 slid 2 cells right from (2, 2) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3, 6) to (1, 6); ball 2 slid 1 cells up from (2, 4) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 stayed at (1, 6); ball 2 slid 1 cells right from (1, 4) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 3 cells down from (1, 6) to (4, 6); ball 2 stayed at (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=LEFT): ball 1 slid 5 cells left from (4, 6) to (4, 1); ball 2 slid 2 cells left from (1, 5) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 071

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#r.S...#
#.S....#
#...#.D#
#..#.#.#
#r.....#
#.R.R.##
########
```

**Solution:** CW → CW → CW → CCW → CCW → CCW → CW → CW → CW

**Initial state:** 2 ball(s) at [(6, 2), (6, 4)], targets at [(1, 1), (5, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (6, 2) to (6, 4); ball 2 slid 1 cells right from (6, 4) to (6, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (6, 4) to (4, 4); ball 2 slid 1 cells up from (6, 5) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (4, 4); ball 2 slid 4 cells left from (5, 5) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (4, 4); ball 2 slid 4 cells up from (5, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 stayed at (4, 4); ball 2 slid 5 cells right from (1, 1) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 2 cells down from (4, 4) to (6, 4); ball 2 slid 1 cells down from (1, 6) to (2, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 4) to (6, 5); ball 2 stayed at (2, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 1 cells up from (6, 5) to (5, 5); ball 2 slid 1 cells up from (2, 6) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (5, 5) to (5, 1); ball 2 slid 5 cells left from (1, 6) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 072

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#.....r#
##.#.###
#....S.#
#..r#..#
##D...##
##DRR..#
########
```

**Solution:** CCW → CCW → CW → CCW → CW → CCW → CW → CW → CW

**Initial state:** 2 ball(s) at [(6, 3), (6, 4)], targets at [(1, 6), (4, 3)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 3); ball 2 stayed at (6, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (6, 3) to (3, 3); ball 2 slid 1 cells up from (6, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (3, 3) to (3, 1); ball 2 slid 1 cells left from (5, 4) to (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (3, 1); ball 2 slid 2 cells up from (5, 3) to (3, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (3, 1); ball 2 slid 1 cells left from (3, 3) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (3, 1); ball 2 slid 2 cells up from (3, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 stayed at (3, 1); ball 2 slid 1 cells left from (1, 2) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (3, 1) to (4, 1); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (4, 1) to (4, 3); ball 2 slid 5 cells right from (1, 1) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 073

**Board:** 8×8 | **Par:** 9 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#......#
#.#D...#
#...S.r#
#...####
##.....#
#DR.r#R#
########
```

**Solution:** CCW → CCW → CW → CCW → CW → CW → CW → CCW → CW

**Initial state:** 2 ball(s) at [(6, 2), (6, 6)], targets at [(3, 6), (6, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 2); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (6, 2) to (3, 2); ball 2 slid 1 cells up from (6, 6) to (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3, 2) to (3, 1); ball 2 slid 4 cells left from (5, 6) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (3, 1) to (1, 1); ball 2 slid 2 cells up from (5, 2) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (3, 2) to (3, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1, 1) to (3, 1); ball 2 slid 1 cells down from (3, 1) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 5 cells right from (3, 1) to (3, 6); ball 2 slid 2 cells right from (4, 1) to (4, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 stayed at (3, 6); ball 2 slid 2 cells down from (4, 3) to (6, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 stayed at (3, 6); ball 2 slid 1 cells right from (6, 3) to (6, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 9 moves (par=9)

---

## Level 074

**Board:** 8×8 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#.##Srr#
#I....D#
##.....#
#......#
#......#
#R...R.#
########
```

**Solution:** CW → CW → CW → CCW → CW → CCW → CCW → CCW → CW → CW

**Initial state:** 2 ball(s) at [(6, 1), (6, 5)], targets at [(1, 5), (1, 6)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 4 cells right from (6, 1) to (6, 5); ball 2 slid 1 cells right from (6, 5) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6, 5) to (1, 5); ball 2 slid 3 cells up from (6, 6) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1, 5) to (1, 4); ball 2 slid 4 cells left from (3, 6) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 4); ball 2 slid 1 cells up from (3, 2) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1, 4); ball 2 slid 1 cells up from (2, 2) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (1, 4); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 4) to (1, 6); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 stayed at (1, 6); ball 2 slid 1 cells down from (1, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 stayed at (1, 6); ball 2 slid 4 cells right from (2, 1) to (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 stayed at (1, 6); ball 2 slid 1 cells up from (2, 5) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 075

**Board:** 8×8 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
########
#...II.#
#S..#.##
#r.##r.#
##...D.#
##....##
#..#RRS#
########
```

**Solution:** CW → CW → CW → CCW → CW → CCW → CCW → CW → CW → CW

**Initial state:** 2 ball(s) at [(6, 4), (6, 5)], targets at [(3, 1), (3, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 4) to (6, 5); ball 2 slid 1 cells right from (6, 5) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 5 cells up from (6, 5) to (1, 6); ball 2 stayed at (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 5 cells left from (1, 6) to (1, 1); ball 2 slid 2 cells left from (6, 6) to (6, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 2 cells up from (6, 4) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 2 cells left from (4, 4) to (4, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 3 cells up from (4, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells down from (1, 1) to (3, 6); ball 2 slid 4 cells right from (1, 2) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 stayed at (3, 6); ball 2 stayed at (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3, 6) to (3, 5); ball 2 slid 5 cells left from (1, 6) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=DOWN): ball 1 stayed at (3, 5); ball 2 slid 2 cells down from (1, 1) to (3, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 076

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#DS.S..D#
#...#.r.#
#.....#.#
#....#.r#
###....##
#.......#
#.R.#R..#
#########
```

**Solution:** CW → CW → CCW → CCW → CCW → CCW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 2), (7, 5)], targets at [(2, 6), (4, 7)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (7, 2) to (7, 3); ball 2 slid 2 cells right from (7, 5) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 6 cells up from (7, 3) to (1, 3); ball 2 slid 1 cells up from (7, 7) to (6, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1, 3) to (1, 6); ball 2 stayed at (6, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (1, 6) to (2, 6); ball 2 slid 1 cells down from (6, 7) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (2, 6) to (2, 5); ball 2 slid 2 cells left from (7, 7) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2, 5) to (1, 5); ball 2 slid 2 cells up from (7, 5) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (1, 5) to (1, 1); ball 2 slid 2 cells left from (5, 5) to (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 4 cells up from (5, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (1, 1) to (1, 6); ball 2 slid 4 cells right from (1, 3) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (1, 6) to (2, 6); ball 2 slid 3 cells down from (1, 7) to (4, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 077

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#...#..S#
#.S...rr#
#.....###
#.##....#
#....#..#
#....O..#
#....RDR#
#########
```

**Solution:** CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 5), (7, 7)], targets at [(2, 6), (2, 7)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (7, 5) to (7, 1); ball 2 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 6 cells up from (7, 1) to (1, 1); ball 2 slid 3 cells up from (7, 7) to (4, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 3 cells left from (4, 7) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 2 cells up from (4, 4) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 1) to (1, 3); ball 2 slid 3 cells right from (2, 4) to (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 2 cells down from (1, 3) to (3, 3); ball 2 stayed at (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (3, 3) to (3, 5); ball 2 stayed at (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3, 5) to (1, 5); ball 2 slid 1 cells up from (2, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1, 5) to (1, 6); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (1, 6) to (2, 6); ball 2 slid 1 cells down from (1, 7) to (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 078

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#rD.....#
##..#S..#
#...r...#
#....I..#
#.I.....#
#.......#
#..R.DR.#
#########
```

**Solution:** CW → CW → CCW → CW → CW → CW → CCW → CW → CW → CW

**Initial state:** 2 ball(s) at [(7, 3), (7, 6)], targets at [(1, 1), (3, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (7, 3) to (7, 4); ball 2 slid 1 cells right from (7, 6) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (7, 4) to (3, 4); ball 2 slid 6 cells up from (7, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (3, 4) to (3, 7); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3, 7) to (2, 7); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (2, 7) to (2, 5); ball 2 slid 6 cells left from (1, 7) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (2, 5) to (7, 5); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (7, 5) to (7, 1); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 stayed at (7, 1); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (7, 1) to (7, 4); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 4 cells up from (7, 4) to (3, 4); ball 2 stayed at (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 079

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#......r#
##.....S#
#...D...#
#.O##...#
#D.Or...#
#S....#.#
#.R#.R..#
#########
```

**Solution:** CCW → CCW → CCW → CW → CCW → CCW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 2), (7, 5)], targets at [(1, 7), (5, 4)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (7, 2) to (7, 1); ball 2 slid 1 cells left from (7, 5) to (7, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (7, 1) to (3, 1); ball 2 slid 2 cells up from (7, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (3, 1) to (3, 3); ball 2 slid 3 cells right from (5, 4) to (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 2 cells up from (3, 3) to (1, 3); ball 2 slid 4 cells up from (5, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1, 3) to (1, 6); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 4 cells down from (1, 6) to (5, 6); ball 2 slid 6 cells down from (1, 7) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (5, 6) to (5, 7); ball 2 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (5, 7) to (6, 7); ball 2 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=LEFT): ball 1 stayed at (6, 7); ball 2 slid 3 cells left from (7, 7) to (7, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6, 7) to (1, 7); ball 2 slid 2 cells up from (7, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 080

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#Dr.SD..#
#..#....#
#....#..#
#....S..#
##..#.#.#
#r.#....#
#R..#.RI#
#########
```

**Solution:** CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CW → CCW

**Initial state:** 2 ball(s) at [(7, 1), (7, 6)], targets at [(1, 2), (6, 1)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 1); ball 2 slid 1 cells left from (7, 6) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (7, 1) to (6, 1); ball 2 slid 3 cells up from (7, 5) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (6, 1); ball 2 slid 4 cells left from (4, 5) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (6, 1); ball 2 slid 2 cells up from (4, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (6, 1) to (6, 2); ball 2 slid 1 cells right from (2, 1) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (6, 2) to (7, 2); ball 2 slid 4 cells down from (2, 2) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (7, 2) to (7, 3); ball 2 stayed at (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 stayed at (7, 3); ball 2 slid 5 cells up from (6, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (7, 3) to (7, 1); ball 2 stayed at (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (7, 1) to (6, 1); ball 2 stayed at (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 081

**Board:** 9×9 | **Par:** 10 | **Balls:** 1 | **Bounce:** True

**Grid:**
```
#########
#..#....#
#..rC##.#
##..#..C#
###..C..#
#.......#
#C......#
#R......#
#########
```

**Solution:** CW → CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW

**Initial state:** 1 ball(s) at [(7, 1)], targets at [(2, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 6 cells right from (7, 1) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 6 cells up from (7, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (1, 7) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (1, 4) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 3 cells left from (2, 4) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1, 1) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 2 cells down from (1, 2) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (3, 2) to (3, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3, 3) to (2, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 082

**Board:** 9×9 | **Par:** 10 | **Balls:** 1 | **Bounce:** True

**Grid:**
```
#########
#..#..#r#
#....#..#
#......##
#..C..#.#
##....#.#
#....C..#
#.R#..#.#
#########
```

**Solution:** CW → CW → CW → CW → CW → CW → CCW → CW → CCW → CW

**Initial state:** 1 ball(s) at [(7, 2)], targets at [(1, 7)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 6 cells up from (7, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (1, 2) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 3 cells down from (1, 1) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 4 cells right from (4, 1) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 1 cells up from (4, 5) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (3, 5) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3, 6) to (2, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2, 6) to (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 1 cells up from (2, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 083

**Board:** 9×9 | **Par:** 10 | **Balls:** 1 | **Bounce:** True

**Grid:**
```
#########
#r#.....#
#.......#
##...C..#
##......#
#...C...#
#.......#
#..##..R#
#########
```

**Solution:** CW → CW → CW → CW → CCW → CW → CW → CW → CW → CCW

**Initial state:** 1 ball(s) at [(7, 7)], targets at [(1, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 6 cells up from (7, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (1, 7) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (1, 3) to (6, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (6, 3) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (6, 1) to (7, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (7, 1) to (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 5 cells up from (7, 2) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2, 2) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 084

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#.r.....#
#.......#
##...#C.#
#..#...##
#..#...r#
#...#...#
#RR...#.#
#########
```

**Solution:** CW → CW → CW → CW → CW → CCW → CCW → CCW → CCW → CW

**Initial state:** 2 ball(s) at [(7, 1), (7, 2)], targets at [(1, 2), (5, 7)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (7, 1) to (7, 4); ball 2 slid 3 cells right from (7, 2) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (7, 4); ball 2 slid 3 cells up from (7, 5) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (7, 4) to (7, 1); ball 2 slid 1 cells left from (4, 5) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 stayed at (7, 1); ball 2 slid 1 cells down from (4, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 4 cells right from (7, 1) to (7, 5); ball 2 slid 3 cells right from (5, 4) to (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (7, 5); ball 2 slid 2 cells down from (5, 7) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (7, 5) to (7, 1); ball 2 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (7, 1) to (4, 1); ball 2 slid 2 cells up from (7, 7) to (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (4, 1) to (4, 2); ball 2 stayed at (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4, 2) to (1, 2); ball 2 stayed at (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 085

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#..##..##
#C..#...#
#....C.##
#.r....##
#.#.....#
#.#.C.#.#
##CrR.R.#
#########
```

**Solution:** CW → CW → CW → CCW → CCW → CW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 4), (7, 6)], targets at [(4, 2), (7, 3)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (7, 4) to (7, 6); ball 2 slid 1 cells right from (7, 6) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (7, 6); ball 2 slid 2 cells up from (7, 7) to (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (7, 6) to (7, 2); ball 2 slid 4 cells left from (5, 7) to (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (7, 2); ball 2 slid 3 cells up from (5, 3) to (2, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 5 cells right from (7, 2) to (7, 7); ball 2 stayed at (2, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 2 cells up from (7, 7) to (5, 7); ball 2 stayed at (2, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 4 cells left from (5, 7) to (5, 3); ball 2 slid 2 cells left from (2, 3) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (5, 3) to (2, 3); ball 2 slid 1 cells up from (2, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 stayed at (2, 3); ball 2 slid 1 cells right from (1, 1) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=DOWN): ball 1 slid 5 cells down from (2, 3) to (7, 3); ball 2 slid 3 cells down from (1, 2) to (4, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 086

**Board:** 9×9 | **Par:** 10 | **Balls:** 1 | **Bounce:** True

**Grid:**
```
#########
#.r.#...#
#.....#O#
#...#C.##
##...#..#
#..#.#..#
#...#..C#
#...C.#R#
#########
```

**Solution:** CW → CW → CW → CW → CCW → CW → CCW → CCW → CCW → CW

**Initial state:** 1 ball(s) at [(7, 7)], targets at [(1, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (7, 7) to (4, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (4, 7) to (4, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (4, 6) to (6, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (6, 6) to (6, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (6, 5) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (7, 5) to (7, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (7, 1) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (5, 1) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 087

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#....##.#
#..#....#
#.......#
#.....#r#
#......##
#...#O..#
#R.R..Cr#
#########
```

**Solution:** CCW → CCW → CCW → CCW → CCW → CW → CW → CW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 1), (7, 3)], targets at [(4, 7), (7, 7)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 1); ball 2 slid 1 cells left from (7, 3) to (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 6 cells up from (7, 1) to (1, 1); ball 2 slid 6 cells up from (7, 2) to (1, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 1) to (1, 3); ball 2 slid 2 cells right from (1, 2) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 stayed at (1, 3); ball 2 slid 4 cells down from (1, 4) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (1, 3) to (1, 1); ball 2 slid 3 cells left from (5, 4) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (1, 1) to (6, 1); ball 2 slid 2 cells down from (5, 1) to (7, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (6, 1) to (6, 3); ball 2 slid 6 cells right from (7, 1) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 3 cells up from (6, 3) to (3, 3); ball 2 slid 1 cells up from (7, 7) to (6, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (3, 3) to (3, 7); ball 2 stayed at (6, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3, 7) to (4, 7); ball 2 slid 1 cells down from (6, 7) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 088

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#...I#..#
#......##
#r#.C#.C#
##.#.#..#
#C....I.#
#.....#C#
#r#.#.RR#
#########
```

**Solution:** CW → CW → CW → CCW → CCW → CW → CW → CCW → CW → CW

**Initial state:** 2 ball(s) at [(7, 6), (7, 7)], targets at [(3, 1), (7, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (7, 6); ball 2 stayed at (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 stayed at (7, 6); ball 2 slid 4 cells up from (7, 7) to (3, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (7, 6) to (7, 5); ball 2 slid 1 cells left from (3, 7) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 slid 2 cells up from (7, 5) to (5, 5); ball 2 slid 2 cells up from (3, 6) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (5, 5) to (5, 7); ball 2 slid 1 cells right from (1, 6) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 2 cells up from (5, 7) to (3, 7); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3, 7) to (3, 6); ball 2 slid 1 cells left from (1, 7) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3, 6) to (2, 6); ball 2 stayed at (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 5 cells left from (2, 6) to (2, 1); ball 2 stayed at (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (2, 1) to (3, 1); ball 2 slid 6 cells down from (1, 6) to (7, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 089

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#.#.#..C#
#.rC#.###
##....r.#
#..#.S..#
#.......#
#..#....#
#RD.#.R##
#########
```

**Solution:** CCW → CCW → CCW → CW → CCW → CCW → CCW → CW → CW → CW

**Initial state:** 2 ball(s) at [(7, 1), (7, 6)], targets at [(2, 2), (3, 6)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 1); ball 2 slid 1 cells left from (7, 6) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (7, 1) to (4, 1); ball 2 slid 6 cells up from (7, 5) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (4, 1) to (4, 2); ball 2 slid 2 cells right from (1, 5) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4, 2) to (2, 2); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (2, 2) to (2, 3); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (2, 3) to (3, 3); ball 2 stayed at (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (3, 3) to (3, 2); ball 2 slid 2 cells left from (1, 7) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 slid 3 cells down from (3, 2) to (6, 2); ball 2 slid 6 cells down from (1, 5) to (7, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 2); ball 2 slid 1 cells right from (7, 5) to (7, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 4 cells up from (6, 2) to (2, 2); ball 2 slid 4 cells up from (7, 6) to (3, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 090

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** True

**Grid:**
```
#########
#r#...Or#
#C##...C#
#..##.C.#
#....##.#
#.......#
#...C...#
##RR.#..#
#########
```

**Solution:** CCW → CCW → CW → CW → CW → CCW → CCW → CCW → CCW → CW

**Initial state:** 2 ball(s) at [(7, 2), (7, 3)], targets at [(1, 1), (1, 7)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 2); ball 2 stayed at (7, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (7, 2) to (3, 2); ball 2 slid 3 cells up from (7, 3) to (4, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (3, 2) to (3, 1); ball 2 slid 2 cells left from (4, 3) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (3, 1) to (5, 1); ball 2 slid 2 cells down from (4, 1) to (6, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 6 cells right from (5, 1) to (5, 7); ball 2 slid 6 cells right from (6, 1) to (6, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (5, 7) to (6, 7); ball 2 slid 1 cells down from (6, 7) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 6 cells left from (6, 7) to (6, 1); ball 2 slid 1 cells left from (7, 7) to (7, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 5 cells up from (6, 1) to (1, 1); ball 2 slid 2 cells up from (7, 6) to (5, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 stayed at (1, 1); ball 2 slid 1 cells right from (5, 6) to (5, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 stayed at (1, 1); ball 2 slid 4 cells up from (5, 7) to (1, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 091

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#y......#
#.......#
#.....#.#
#.......#
#.......#
#.#...#.#
#.g.#YG.#
#########
```

**Solution:** CCW → CCW → CCW → CW → CW → CW → CW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 5), (7, 6)], targets at [(1, 1), (7, 2)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 5); ball 2 stayed at (7, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 6 cells up from (7, 5) to (1, 5); ball 2 stayed at (7, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 5) to (1, 7); ball 2 slid 1 cells right from (7, 6) to (7, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 stayed at (1, 7); ball 2 slid 5 cells up from (7, 7) to (2, 7) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 6 cells left from (1, 7) to (1, 1); ball 2 slid 6 cells left from (2, 7) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 5 cells down from (1, 1) to (6, 1); ball 2 slid 5 cells down from (2, 1) to (7, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 stayed at (6, 1); ball 2 slid 2 cells right from (7, 1) to (7, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (6, 1) to (7, 1); ball 2 stayed at (7, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=LEFT): ball 1 stayed at (7, 1); ball 2 slid 1 cells left from (7, 3) to (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 6 cells up from (7, 1) to (1, 1); ball 2 stayed at (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 092

**Board:** 9×9 | **Par:** 10 | **Balls:** 2 | **Bounce:** False

**Grid:**
```
#########
#..r....#
#.......#
#.#.....#
#.......#
#.#.....#
##b.....#
##..R..B#
#########
```

**Solution:** CCW → CCW → CW → CW → CW → CW → CCW → CCW → CCW → CCW

**Initial state:** 2 ball(s) at [(7, 4), (7, 7)], targets at [(1, 3), (6, 2)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 slid 2 cells left from (7, 4) to (7, 2); ball 2 slid 4 cells left from (7, 7) to (7, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (7, 2) to (6, 2); ball 2 slid 6 cells up from (7, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (6, 2); ball 2 slid 2 cells left from (1, 3) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (6, 2) to (7, 2); ball 2 slid 4 cells down from (1, 1) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 5 cells right from (7, 2) to (7, 7); ball 2 stayed at (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 6 cells up from (7, 7) to (1, 7); ball 2 slid 4 cells up from (5, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=RIGHT): ball 1 stayed at (1, 7); ball 2 slid 5 cells right from (1, 1) to (1, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=DOWN): ball 1 slid 6 cells down from (1, 7) to (7, 7); ball 2 slid 6 cells down from (1, 6) to (7, 6) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (7, 7) to (7, 3); ball 2 slid 4 cells left from (7, 6) to (7, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 6 cells up from (7, 3) to (1, 3); ball 2 slid 1 cells up from (7, 2) to (6, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 093

**Board:** 7×7 | **Par:** 10 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#....g#
#...ry#
#...###
#.....#
#G.RY.#
#######
```

**Solution:** CW → CW → CW → CW → CW → CW → CW → CCW → CCW → CCW

**Initial state:** 3 ball(s) at [(5, 1), (5, 3), (5, 4)], targets at [(1, 5), (2, 4), (2, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (5, 1) to (5, 3); ball 2 slid 1 cells right from (5, 3) to (5, 4); ball 3 slid 1 cells right from (5, 4) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 3) to (1, 3); ball 2 slid 1 cells up from (5, 4) to (4, 4); ball 3 slid 1 cells up from (5, 5) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1, 3) to (1, 1); ball 2 slid 3 cells left from (4, 4) to (4, 1); ball 3 slid 3 cells left from (4, 5) to (4, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 3 cells down from (1, 1) to (4, 1); ball 2 slid 1 cells down from (4, 1) to (5, 1); ball 3 slid 1 cells down from (4, 2) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 4 cells right from (4, 1) to (4, 5); ball 2 slid 3 cells right from (5, 1) to (5, 4); ball 3 slid 3 cells right from (5, 2) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 stayed at (4, 5); ball 2 slid 1 cells up from (5, 4) to (4, 4); ball 3 stayed at (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (4, 5) to (4, 2); ball 2 slid 3 cells left from (4, 4) to (4, 1); ball 3 slid 4 cells left from (5, 5) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (4, 2) to (1, 2); ball 2 slid 3 cells up from (4, 1) to (1, 1); ball 3 slid 3 cells up from (5, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 3 cells right from (1, 2) to (1, 5); ball 2 slid 3 cells right from (1, 1) to (1, 4); ball 3 slid 4 cells right from (2, 1) to (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=DOWN): ball 1 stayed at (1, 5); ball 2 slid 1 cells down from (1, 4) to (2, 4); ball 3 stayed at (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 094

**Board:** 7×7 | **Par:** 10 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#r.g.##
#.#..y#
#.....#
#.....#
#Y#G#R#
#######
```

**Solution:** CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW → CW

**Initial state:** 3 ball(s) at [(5, 1), (5, 3), (5, 5)], targets at [(1, 1), (1, 3), (2, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5, 1); ball 2 stayed at (5, 3); ball 3 stayed at (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 1) to (1, 1); ball 2 slid 4 cells up from (5, 3) to (1, 3); ball 3 slid 3 cells up from (5, 5) to (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (1, 3) to (1, 2); ball 3 slid 2 cells left from (2, 5) to (2, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 stayed at (1, 2); ball 3 slid 1 cells up from (2, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1, 1) to (1, 2); ball 2 slid 1 cells right from (1, 2) to (1, 3); ball 3 slid 1 cells right from (1, 3) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (1, 2); ball 2 slid 4 cells down from (1, 3) to (5, 3); ball 3 slid 3 cells down from (1, 4) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 1 cells left from (1, 2) to (1, 1); ball 2 stayed at (5, 3); ball 3 slid 3 cells left from (4, 4) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 slid 3 cells down from (1, 1) to (4, 1); ball 2 stayed at (5, 3); ball 3 slid 1 cells down from (4, 1) to (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 slid 4 cells right from (4, 1) to (4, 5); ball 2 stayed at (5, 3); ball 3 stayed at (5, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4, 5) to (2, 5); ball 2 slid 4 cells up from (5, 3) to (1, 3); ball 3 slid 4 cells up from (5, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 095

**Board:** 7×7 | **Par:** 10 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#r#.#O#
#.g..##
#...#y#
#.....#
#RYG..#
#######
```

**Solution:** CCW → CCW → CCW → CCW → CCW → CW → CW → CW → CW → CCW

**Initial state:** 3 ball(s) at [(5, 1), (5, 2), (5, 3)], targets at [(1, 1), (2, 2), (3, 5)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (5, 1); ball 2 stayed at (5, 2); ball 3 stayed at (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 slid 4 cells up from (5, 1) to (1, 1); ball 2 slid 3 cells up from (5, 2) to (2, 2); ball 3 slid 4 cells up from (5, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 stayed at (1, 1); ball 2 slid 2 cells right from (2, 2) to (2, 4); ball 3 stayed at (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 slid 4 cells down from (1, 1) to (5, 1); ball 2 stayed at (2, 4); ball 3 slid 4 cells down from (1, 3) to (5, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=LEFT): ball 1 stayed at (5, 1); ball 2 slid 3 cells left from (2, 4) to (2, 1); ball 3 slid 1 cells left from (5, 3) to (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 stayed at (5, 1); ball 2 slid 2 cells down from (2, 1) to (4, 1); ball 3 stayed at (5, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (5, 1) to (5, 4); ball 2 slid 4 cells right from (4, 1) to (4, 5); ball 3 slid 3 cells right from (5, 2) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 slid 1 cells up from (5, 4) to (4, 4); ball 2 slid 1 cells up from (4, 5) to (3, 5); ball 3 slid 1 cells up from (5, 5) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (4, 4) to (4, 1); ball 2 stayed at (3, 5); ball 3 slid 3 cells left from (4, 5) to (4, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 slid 3 cells up from (4, 1) to (1, 1); ball 2 stayed at (3, 5); ball 3 slid 2 cells up from (4, 2) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 096

**Board:** 7×7 | **Par:** 10 | **Balls:** 3 | **Bounce:** False

**Grid:**
```
#######
#r..I.#
#....##
#.#..y#
#....g#
#R#G#Y#
#######
```

**Solution:** CW → CW → CW → CCW → CCW → CCW → CCW → CW → CW → CW

**Initial state:** 3 ball(s) at [(5, 1), (5, 3), (5, 5)], targets at [(1, 1), (3, 5), (4, 5)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (5, 1); ball 2 stayed at (5, 3); ball 3 stayed at (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 1) to (1, 1); ball 2 slid 4 cells up from (5, 3) to (1, 3); ball 3 slid 2 cells up from (5, 5) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (1, 3) to (1, 2); ball 3 slid 2 cells left from (3, 5) to (3, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (1, 1); ball 2 stayed at (1, 2); ball 3 slid 2 cells up from (3, 3) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells down from (1, 1) to (3, 5); ball 2 slid 3 cells down from (1, 2) to (4, 5); ball 3 slid 2 cells right from (1, 3) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 slid 1 cells down from (3, 5) to (4, 5); ball 2 slid 1 cells down from (4, 5) to (5, 5); ball 3 stayed at (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (4, 5) to (4, 1); ball 2 stayed at (5, 5); ball 3 slid 4 cells left from (1, 5) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 slid 1 cells down from (4, 1) to (5, 1); ball 2 stayed at (5, 5); ball 3 slid 3 cells down from (1, 1) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 stayed at (5, 1); ball 2 stayed at (5, 5); ball 3 slid 4 cells right from (4, 1) to (4, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 1) to (1, 1); ball 2 slid 1 cells up from (5, 5) to (4, 5); ball 3 slid 1 cells up from (4, 5) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 097

**Board:** 6×6 | **Par:** 10 | **Balls:** 4 | **Bounce:** False

**Grid:**
```
######
##g###
#y.Cb#
#r.#C#
#YGRB#
######
```

**Solution:** CW → CW → CW → CCW → CCW → CCW → CW → CW → CW → CCW

**Initial state:** 4 ball(s) at [(4, 1), (4, 2), (4, 3), (4, 4)], targets at [(1, 2), (2, 1), (2, 4), (3, 1)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4, 1); ball 2 stayed at (4, 2); ball 3 stayed at (4, 3); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 2 cells up from (4, 1) to (2, 1); ball 2 slid 3 cells up from (4, 2) to (1, 2); ball 3 stayed at (4, 3); ball 4 slid 2 cells up from (4, 4) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (2, 1); ball 2 stayed at (1, 2); ball 3 slid 2 cells left from (4, 3) to (4, 1); ball 4 slid 2 cells left from (2, 4) to (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=UP): ball 1 stayed at (2, 1); ball 2 stayed at (1, 2); ball 3 slid 1 cells up from (4, 1) to (3, 1); ball 4 stayed at (2, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (2, 1) to (2, 3); ball 2 stayed at (1, 2); ball 3 slid 1 cells right from (3, 1) to (3, 2); ball 4 slid 2 cells right from (2, 2) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (2, 3); ball 2 slid 2 cells down from (1, 2) to (3, 2); ball 3 slid 1 cells down from (3, 2) to (4, 2); ball 4 slid 2 cells down from (2, 4) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=RIGHT): ball 1 slid 1 cells right from (2, 3) to (2, 4); ball 2 stayed at (3, 2); ball 3 slid 1 cells right from (4, 2) to (4, 3); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=UP): ball 1 stayed at (2, 4); ball 2 slid 2 cells up from (3, 2) to (1, 2); ball 3 stayed at (4, 3); ball 4 slid 1 cells up from (4, 4) to (3, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=LEFT): ball 1 slid 3 cells left from (2, 4) to (2, 1); ball 2 stayed at (1, 2); ball 3 slid 2 cells left from (4, 3) to (4, 1); ball 4 stayed at (3, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CCW (gravity=UP): ball 1 stayed at (2, 1); ball 2 stayed at (1, 2); ball 3 slid 1 cells up from (4, 1) to (3, 1); ball 4 slid 1 cells up from (3, 4) to (2, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 098

**Board:** 6×6 | **Par:** 10 | **Balls:** 4 | **Bounce:** True

**Grid:**
```
######
#rgyb#
#.#..#
#....#
#BGYR#
######
```

**Solution:** CW → CW → CW → CW → CW → CW → CW → CCW → CCW → CW

**Initial state:** 4 ball(s) at [(4, 1), (4, 2), (4, 3), (4, 4)], targets at [(1, 1), (1, 2), (1, 3), (1, 4)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4, 1); ball 2 stayed at (4, 2); ball 3 stayed at (4, 3); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4, 1) to (1, 1); ball 2 slid 1 cells up from (4, 2) to (3, 2); ball 3 slid 3 cells up from (4, 3) to (1, 3); ball 4 slid 3 cells up from (4, 4) to (1, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CW (gravity=LEFT): ball 1 stayed at (1, 1); ball 2 slid 1 cells left from (3, 2) to (3, 1); ball 3 slid 1 cells left from (1, 3) to (1, 2); ball 4 slid 1 cells left from (1, 4) to (1, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1, 1) to (3, 1); ball 2 slid 1 cells down from (3, 1) to (4, 1); ball 3 stayed at (1, 2); ball 4 slid 3 cells down from (1, 3) to (4, 3) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 slid 3 cells right from (3, 1) to (3, 4); ball 2 slid 2 cells right from (4, 1) to (4, 3); ball 3 slid 2 cells right from (1, 2) to (1, 4); ball 4 slid 1 cells right from (4, 3) to (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=UP): ball 1 slid 1 cells up from (3, 4) to (2, 4); ball 2 slid 3 cells up from (4, 3) to (1, 3); ball 3 stayed at (1, 4); ball 4 slid 1 cells up from (4, 4) to (3, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CW (gravity=LEFT): ball 1 slid 1 cells left from (2, 4) to (2, 3); ball 2 slid 2 cells left from (1, 3) to (1, 1); ball 3 slid 2 cells left from (1, 4) to (1, 2); ball 4 slid 3 cells left from (3, 4) to (3, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (2, 3) to (1, 3); ball 2 stayed at (1, 1); ball 3 stayed at (1, 2); ball 4 slid 1 cells up from (3, 1) to (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 slid 1 cells right from (1, 3) to (1, 4); ball 2 slid 1 cells right from (1, 1) to (1, 2); ball 3 slid 1 cells right from (1, 2) to (1, 3); ball 4 stayed at (2, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 stayed at (1, 4); ball 2 stayed at (1, 2); ball 3 stayed at (1, 3); ball 4 slid 1 cells up from (2, 1) to (1, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 099

**Board:** 7×7 | **Par:** 10 | **Balls:** 4 | **Bounce:** False

**Grid:**
```
#######
#C.g.y#
#...#b#
#O#.#r#
##.CI.#
#GRY.B#
#######
```

**Solution:** CCW → CCW → CCW → CCW → CW → CCW → CCW → CW → CW → CW

**Initial state:** 4 ball(s) at [(5, 1), (5, 2), (5, 3), (5, 5)], targets at [(1, 3), (1, 5), (2, 5), (3, 5)]

**Moves:**

Move 1: rotated CCW (gravity=LEFT): ball 1 stayed at (5, 1); ball 2 stayed at (5, 2); ball 3 stayed at (5, 3); ball 4 slid 1 cells left from (5, 5) to (5, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CCW (gravity=UP): ball 1 stayed at (5, 1); ball 2 slid 1 cells up from (5, 2) to (4, 2); ball 3 slid 4 cells up from (5, 3) to (1, 3); ball 4 slid 4 cells up from (5, 4) to (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 4 cells right from (5, 1) to (5, 5); ball 2 slid 3 cells right from (4, 2) to (4, 5); ball 3 slid 1 cells right from (1, 3) to (1, 4); ball 4 stayed at (1, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CCW (gravity=DOWN): ball 1 stayed at (5, 5); ball 2 stayed at (4, 5); ball 3 stayed at (1, 4); ball 4 slid 2 cells down from (1, 5) to (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=RIGHT): ball 1 stayed at (5, 5); ball 2 stayed at (4, 5); ball 3 slid 1 cells right from (1, 4) to (1, 5); ball 4 stayed at (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CCW (gravity=DOWN): ball 1 stayed at (5, 5); ball 2 stayed at (4, 5); ball 3 slid 1 cells down from (1, 5) to (2, 5); ball 4 stayed at (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 slid 4 cells left from (5, 5) to (5, 1); ball 2 slid 3 cells left from (4, 5) to (4, 2); ball 3 stayed at (2, 5); ball 4 stayed at (3, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CW (gravity=DOWN): ball 1 stayed at (5, 1); ball 2 slid 1 cells down from (4, 2) to (5, 2); ball 3 slid 2 cells down from (2, 5) to (4, 5); ball 4 slid 2 cells down from (3, 5) to (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CW (gravity=RIGHT): ball 1 slid 2 cells right from (5, 1) to (5, 3); ball 2 slid 2 cells right from (5, 2) to (5, 4); ball 3 stayed at (4, 5); ball 4 stayed at (5, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 4 cells up from (5, 3) to (1, 3); ball 2 slid 2 cells up from (5, 4) to (3, 5); ball 3 slid 3 cells up from (4, 5) to (1, 5); ball 4 slid 3 cells up from (5, 5) to (2, 5) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

## Level 100

**Board:** 6×6 | **Par:** 10 | **Balls:** 4 | **Bounce:** False

**Grid:**
```
######
#b.yr#
#.#.O#
#.g.##
#BYRG#
######
```

**Solution:** CW → CW → CCW → CW → CW → CW → CCW → CCW → CCW → CW

**Initial state:** 4 ball(s) at [(4, 1), (4, 2), (4, 3), (4, 4)], targets at [(1, 1), (1, 3), (1, 4), (3, 2)]

**Moves:**

Move 1: rotated CW (gravity=RIGHT): ball 1 stayed at (4, 1); ball 2 stayed at (4, 2); ball 3 stayed at (4, 3); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 2: rotated CW (gravity=UP): ball 1 slid 3 cells up from (4, 1) to (1, 1); ball 2 slid 1 cells up from (4, 2) to (3, 2); ball 3 slid 3 cells up from (4, 3) to (1, 3); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 3: rotated CCW (gravity=RIGHT): ball 1 slid 2 cells right from (1, 1) to (1, 3); ball 2 slid 1 cells right from (3, 2) to (3, 3); ball 3 slid 1 cells right from (1, 3) to (1, 4); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 4: rotated CW (gravity=UP): ball 1 stayed at (1, 3); ball 2 slid 1 cells up from (3, 3) to (2, 3); ball 3 stayed at (1, 4); ball 4 stayed at (4, 4) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 5: rotated CW (gravity=LEFT): ball 1 slid 2 cells left from (1, 3) to (1, 1); ball 2 stayed at (2, 3); ball 3 slid 2 cells left from (1, 4) to (1, 2); ball 4 slid 3 cells left from (4, 4) to (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 6: rotated CW (gravity=DOWN): ball 1 slid 2 cells down from (1, 1) to (3, 1); ball 2 slid 2 cells down from (2, 3) to (4, 3); ball 3 stayed at (1, 2); ball 4 stayed at (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 7: rotated CCW (gravity=LEFT): ball 1 stayed at (3, 1); ball 2 slid 1 cells left from (4, 3) to (4, 2); ball 3 slid 1 cells left from (1, 2) to (1, 1); ball 4 stayed at (4, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 8: rotated CCW (gravity=UP): ball 1 slid 1 cells up from (3, 1) to (2, 1); ball 2 slid 1 cells up from (4, 2) to (3, 2); ball 3 stayed at (1, 1); ball 4 slid 1 cells up from (4, 1) to (3, 1) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 9: rotated CCW (gravity=RIGHT): ball 1 stayed at (2, 1); ball 2 slid 1 cells right from (3, 2) to (3, 3); ball 3 slid 3 cells right from (1, 1) to (1, 4); ball 4 slid 1 cells right from (3, 1) to (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]
Move 10: rotated CW (gravity=UP): ball 1 slid 1 cells up from (2, 1) to (1, 1); ball 2 slid 2 cells up from (3, 3) to (1, 3); ball 3 stayed at (1, 4); ball 4 stayed at (3, 2) [UI: [desc:Undo last turn. Hold to rewind through history]]

**RESULT: LEVEL SOLVED** in 10 moves (par=10)

---

