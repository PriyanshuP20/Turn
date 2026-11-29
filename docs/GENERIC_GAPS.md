# TURN — Where It Still Feels Like A Regular Puzzle Game

A frank audit of the systems, content, and loops that keep **Turn** reading
as "another mobile rotation puzzle" despite the polish layered on top.
Each item names the symptom, points at the exact code, explains *why* it
feels generic, rates severity, and lists concrete moves that would break
it out of the mold — ranked by leverage.

Severity scale: **🔴 high** (core to identity), **🟠 medium** (visible to
every player), **🟡 low** (polish/edge).

The north star from the PRD: *"I rotate a tiny physical world and predict
what happens."* The gap below is the distance between that sentence and
what the engine actually lets you predict.

---

## Status update (2026-11-29) — read this before the original audit

The original text below is a **September 2026 snapshot**. Several claims are
now false because the engine, campaign, editor and meta systems changed. Keep
the analysis as historical input, but use this table for the current state.

| # | Original finding | Current status | Evidence |
|---|---|---|---|
| 1 | Core mechanic is binary 90° rotation | **Still true** | `BoardRotation` is still DEG_0/90/180/270 |
| 2 | Uniform slide, no momentum | **Partially fixed** | Bounce, ice, magnets, wind and portals are implemented; still discrete slide, no continuous momentum/friction/per-ball mass |
| 3 | 5-symbol vocabulary; ICE/SWITCH do nothing | **Outdated** | Holes, ice, switches, doors, coins, portals, magnets and wind are implemented; campaign uses the first six. P/M/wind are experimental |
| 4 | Only two ball colors | **Outdated** | Red, blue, green, yellow and neutral balls/targets are shipped |
| 5 | Demo-sized 30-level campaign | **Outdated** | 100 levels across 10 worlds; worlds 11–20 are “Coming Soon.” Still trope-structured |
| 6 | Binary all-match win condition | **Still true** | Targets must all be covered; challenges add turn-limit/FRAGILE failure states |
| 7 | Universal moves-vs-optimal star formula | **Still true** | Stars remain 3/2/1; elegance is an extra axis |
| 8 | Canonical mobile-puzzle meta shell | **Partially fixed** | Home, map, Journey stats, characters, premium, daily/endless; still conventional |
| 9 | Linear sequential unlock | **Still true** | Unlock remains by level number; skip tokens exist but `awardSkipToken()` has no caller (dead code) |
| 10 | Boilerplate achievements | **Partially fixed** | 15 achievements incl. 5 secret ones; still conventional |
| 11 | Endless is “more of the same” | **Partially fixed** | Stacking modifiers (FOG/BLIND/MIRROR/HIDDEN_WALLS/MEMORY) implemented; same core |
| 12 | Daily is “endless with a fixed seed” | **Still true** | Deterministic daily; share image implemented |
| 13 | Tab 2 mechanics are UI wrappers | **Outdated** | Ice/switch/door/bounce/magnet/wind/portal physics implemented; P/M/wind unshipped |
| 14 | No failure state beyond hole/over-limit | **Partially fixed** | Holes, turn-limit failure and FRAGILE are implemented |
| 15 | No narrative/world identity | **Partially fixed** | 10 themed worlds, 14 characters, Milo story beats; still light |
| 16 | Editor capped at 5 symbols | **Outdated** | Editor palette now includes all campaign tiles (R/B/G/Y/N, targets, O, D, I, S, C) plus wall/erase |
| 17 | No social/competitive loop | **Partially fixed** | Daily leaderboard + share image shipped; community screen exists but is not routed |
| 18 | Stats are generic counts | **Outdated** | “Your Journey” rank/persona/streak/rotation stats implemented |
| 19 | Settings are table-stakes | **Partially fixed** | Sound/haptics/reduced motion/high contrast/theme/language/account/premium; still mostly table-stakes |
| 20 | Physicality is decorative | **Partially fixed** | Drag preview follows real physics paths; commit is still a binary CW/CCW action |

The rest of this document is the original audit, preserved for context. Where
it conflicts with the table above, the table and the current code win.

---

## TL;DR — the one-sentence diagnosis

The board **looks** like a physical world you turn, but the model underneath
is a **4-state discrete grid puzzle** (DEG_0/90/180/270) with **uniform
slide-to-wall gravity**, a **5-symbol gameplay vocabulary** (wall, hole,
door, ball, target), **2 ball colors**, and a **30-level, ≤5-move
campaign**. Every "Tab 2" feature is a UI/UX wrapper over that same
engine. The differentiation is entirely in *feel*, not *systems* — and
feel stops differentiating after the first 10 minutes.

---

## 1. The core mechanic is binary 90° rotation 🔴

**Code:** `BoardRotation` has exactly `DEG_0 / DEG_90 / DEG_180 / DEG_270`.
`GameAction` exposes only `RotateClockwise` / `RotateCounterClockwise`.
`GameEngine.rotate()` maps a CW/CCW press to the next of four states.
`PhysicsEngine.step()` reads `state.rotation.toGravity()` — one of four
directions.

**Why it feels generic:** the player has **two buttons**. That is the
entire input surface. The gorgeous finger-following drag in `PuzzleBoard`
(`dragProgressProvider`, spring handoff, tilt, trail) is mapped at commit
time to a **single bit** (CW or CCW). Close your eyes and the game is
identical. A "physical world" implies continuous orientation; this is a
state machine with four nodes.

**Break-out moves (in order of ambition):**
- **Free-angle rotation with snap zones.** Let the world sit at any angle;
  gravity is the nearest cardinal. Tilt between 30°–60° becomes a real
  judgment call, not a non-choice. Requires `BoardRotation` → `FloatAngle`
  and a gravity resolver that picks the nearest 90°.
- **Diagonal gravity / 8-way.** 45° rotations double the state space and
  make "predict what happens" genuinely harder — the PRD's verb.
- **Hold-to-tilt-and-release with momentum.** The drag already exists in
  the UI; wire `fingerProgress` through to a *continuous* gravity vector
  during the hold so balls creep while you tilt, then commit on release.
  This is the single highest-leverage change: it makes the existing
  physicality *true* instead of decorative.

---

## 2. Physics is uniform slide-to-wall, no momentum 🔴

**Code:** `PhysicsEngine.calculateNextPosition()` walks one cell at a time
in the gravity direction until it hits `WALL`, an `out-of-bounds`, another
object, or `HOLE`. There is no momentum, no bounce, no friction, no
inertia, no per-ball mass. All balls move **simultaneously along one axis**
and each path "already stops at any ball's current cell" (the comment at
line ~50 says so explicitly).

**Why it feels generic:** this is the Sokoban/roll-the-ball model. The
"physics" in the name is a lie — it's a deterministic grid-slide. There is
nothing to *predict* beyond "ball goes to the wall in the new down
direction." The PRD's deferred list (momentum, bounce, ice/friction,
magnets, wind, liquid, fire, portals) exists *because* the current engine
can't express any of them.

**Break-out moves:**
- **Momentum + bounce** (PRD #26–28): balls keep a velocity, bounce off
  walls with restitution. One coefficient changes the entire feel and
  makes "predict" non-trivial.
- **Friction / ice** (PRD #20–21): per-tile friction. `TileType.ICE` is
  *already in the enum and parser* but **has no physics** — it falls
  through to `else -> Unit` and is treated as empty floor. Wiring it is
  maybe 20 lines and instantly adds a real mechanic.
- **Per-ball profiles** (PRD #29): different balls with different
  friction/mass. Cheap, huge design space.

---

## 3. The gameplay vocabulary is 5 symbols 🔴

**Code:** `TileType` declares 7 types: `EMPTY, WALL, TARGET, HOLE, SWITCH,
DOOR, ICE`. But `PhysicsEngine.calculateNextPosition()` only branches on
`WALL`, `DOOR` (orientation-conditional), `HOLE`, and `else -> Unit`.
`SWITCH` and `ICE` are **parsed but do nothing** — they behave as empty
floor. `TARGET` is a render concept, not a physics one.

So the *actual* gameplay alphabet is: **wall, hole, door, ball, target**.
That is the entire expressive surface of the game. It is the same alphabet
as a hundred roll-the-ball flash games.

**Why it feels generic:** variety in a puzzle game comes from the
interaction of its primitives. With five primitives you exhaust
combinations fast — which is exactly why the campaign tops out at 7×7 /
5 moves and endless feels samey after 10 runs.

**Break-out moves:**
- **Wire ICE** (already parsed, zero physics). Balls slide until they hit
  something *even on horizontal gravity* — i.e. ice has no friction.
  Trivial, immediately adds a new feel.
- **Wire SWITCH** (already parsed, zero physics). Step on a switch →
  toggles a door elsewhere. State-carrying tiles (PRD #33) open up
  sequence puzzles.
- **Add 2–3 new tile types that are *cheap to simulate* but high-variety:**
  one-way arrows, breakable walls, portals (PRD #15). Each is a branch in
  one `when` block.

---

## 4. Only two ball colors, no ball identity 🔴

**Code:** `BallColor { RED, BLUE }`. `GameEngine.isSolved()` requires an
exact color+position match per target. `LevelGenerator` only ever spawns
'R'/'B' pairs.

**Why it feels generic:** color-matching is the most copied puzzle verb in
existence (match-3, flow, roll-the-ball). Two colors means multi-ball
levels are at most "route red to red, blue to blue." There is no ball that
behaves differently, no neutral ball, no ball that changes color, no ball
that must *avoid* a target.

**Break-out moves:**
- **A neutral/grey ball** that satisfies any target but only once — adds
  routing puzzles without new physics.
- **A ball that paints** targets it passes (PRD-adjacent): turns the
  color-match into a path-painting problem.
- **3–4 colors** with a generator that uses them. The renderer already
  keys off `BallColor`; it's an enum extension + palette, not a rewrite.

---

## 5. The campaign is demo-sized and trope-structured 🟠

**Code:** `LevelRepository.getAllLevels()` reads `level_001…level_030`
from `assets/levels/` (plus a hidden `level_031`). Inspecting the actual
files:
- `level_001` "First Fall" — 5×5, `maxMoves: 1` (a literal one-tap
  tutorial).
- `level_010` "Maze" — 5×5, `maxMoves: 4`.
- `level_030` "Finale" — 7×7, `maxMoves: 5`.

**Chapter names** in `LevelSelectScreen.kt`: `GRAVITY / WALLS / ROUTING /
MULTIPLE BALLS / HOLES / COMBINATIONS` — 5 levels each. These are the
chapter titles of every puzzle-game tutorial ever written. The "finale"
is a 5-move 7×7.

**Why it feels generic:** 30 levels at ≤5 moves is a **jam-sized
campaign**. A first-time player finishes it in one sitting and concludes
"that was a nice demo." The chapter names telegraph "this is a puzzle
game teaching you its mechanics" rather than "this is a world." There is
no difficulty spike, no gating wall, no level that makes you put the phone
down and think.

**Break-out moves:**
- **Ship 60–100 levels**, with a real difficulty curve and at least a few
  8+ move puzzles. The generator can bootstrap filler; hand-author the
  peaks.
- **Kill the trope chapter names.** Name chapters after *places* in the
  world (the PRD has world themes — use them as the chapter identity, not
  "WALLS").
- **Add 3–5 "boss" levels** per world that combine every mechanic
  introduced so far and gate the next world. The current `COMBINATIONS`
  chapter is 5 generic levels, not a culmination.

---

## 6. Win condition is binary all-match 🟠

**Code:** `GameEngine.isSolved()` — `state.targets.all { target -> exists
ball at same position+color }`. `GameStatus` is `PLAYING / SIMULATING /
WON / FAILED`. There is no partial credit, no secondary goal, no score,
no sequence, no collectible, no time.

**Why it feels generic:** binary win/lose with a move-count star rating
is the default. There is never a reason to *keep playing* a solved level,
never a reason to choose between two good moves, never a "nice" vs
"perfect" distinction beyond the star formula.

**Break-out moves:**
- **Optional collectibles** on the board (a coin tile the ball can pass
  through) that don't affect win but affect score → replay incentive
  without binary pressure.
- **Sequence targets** (PRD-adjacent): targets must be filled in order.
  Turns "route the balls" into "choreograph the balls."
- **A "perfect run" bonus** distinct from stars: no undo + optimal +
  no wall-touch, tracked separately. Gives the optimizer a second axis.

---

## 7. Star rating is the universal moves-vs-optimal formula 🟡

**Code:** `GameViewModel.calculateStars()` — `3 if moves≤optimal, 2 if
≤optimal+2, else 1`. This is the exact formula used by Angry Birds,
Cut the Rope, Roll the Ball, and ~every mobile puzzle game since 2010.

**Why it feels generic:** players recognize it instantly and it carries
no identity. It also collapses the entire evaluation of a solve onto one
axis (move count), which the binary rotation mechanic already minimizes.

**Break-out moves:**
- **Two-axis scoring:** efficiency (moves) **and** elegance (fewest
  direction changes, or fewest walls touched). Display as a 2-star
  row (⚙ / ✦) instead of ★★★.
- **Tiered medals** tied to the world's identity (e.g. "Milo's Path:
  Clean / Swift / Perfect") instead of generic stars.

---

## 8. The meta shell is the canonical mobile-puzzle skeleton 🟠

**Code:** `Navigation.kt` routes: `HOME → LEVELS → GAME → (next level)`,
with `SETTINGS / STATS / ACHIEVEMENTS / DAILY / ENDLESS / CUSTOM /
EDITOR / CHARACTERS` as siblings. `HomeScreen.kt` renders a centered
title, a decorative mini-board, a big **PLAY** pill, and a vertical list
of secondary text links (`DAILY TURN / LEVELS / ENDLESS / CREATE /
CHARACTERS / SETTINGS / STATS`). `LevelSelectScreen.kt` renders a
`LazyColumn` of chapters, each a `Row` of 5 square tiles with a lock icon
or star row.

**Why it feels generic:** this is the **exact skeleton** of every mobile
puzzle game since 2012: title screen → play → grid of level tiles with
locks and stars → next level. A screenshot of the level select is
indistinguishable from a screenshot of a dozen other games. The home
screen's "PLAY" pill + link list is the default Android-template layout.

**Break-out moves:**
- **A world map** instead of a level grid: nodes on a path through the
  world, with the world's theme rendered as the map's backdrop. Levels
  are *places*, not tiles. Branching paths let players skip a stuck
  level.
- **Diegetic home screen:** the title screen *is* a tiny idle world the
  player can rotate (the `RotatingMiniBoard` already exists — make it
  interactive and the entry point). Kill the "PLAY" pill; tapping the
  world enters it.
- **Mode entry through the world**, not a link list. Daily/endless
  shouldn't be menu items; they should be *doors* in the world.

---

## 9. Progression is linear sequential unlock 🟡

**Code:** `ProgressRepository.isLevelUnlocked()` gates level N+1 behind
level N (default true only for `level_001`). `Navigation.onNextLevel`
caps at `level_030`.

**Why it feels generic:** the single-file unlock chain is the laziest
progression model. No choice, no branching, no skip, no "come back
later." A stuck player has nothing else to do.

**Break-out moves:**
- **Branching world map** (see #8): 2–3 paths, gate the boss, let players
  choose order.
- **Skip tokens:** earn one per world, spend to bypass a stuck level.
- **Daily/endless as always-available alternatives** so a stuck campaign
  player still has something to play *now* — they're already built, just
  not surfaced as a pressure-release.

---

## 10. Achievements are the boilerplate set 🟡

**Code:** `Achievements.ALL` in `AchievementRepository.kt`:
`first_turn, untouchable, perfect_10, think_ahead, no_panic, world_master,
daily_devotee, streak_7, endless_5, creator`.

**Why it feels generic:** this is the **template achievement list**:
"do X first," "do X without Y," "do X 10 times," "do X in a streak," "make
a thing." Every one is a count or a flag. None are *secret*, *quirky*,
*narrative*, or *specific to Turn's verb*. The only secret in the whole
game is the long-press-the-title world unlock on the home screen — and
it's the one bit of personality here.

**Break-out moves:**
- **Secret achievements with no description** until earned ("???").
  Discoverable through weird play (solve a level without rotating; solve
  by rotating only one direction; let a ball fall in every hole then
  still win).
- **Narrative achievements** tied to the world identity, not the
  mechanics ("Woke the Sleeper," "Found the Quiet Door").
- **Achievements that change play**, not just label it: unlocking one
  adds a modifier to daily (e.g. "you can now play daily in mirror").

---

## 11. Endless is "more of the same core puzzle" 🟠

**Code:** `LevelGenerator.randomLevel()` varies only: board size (5 or 6),
interior wall density (`0.12 + 0.05*difficulty`), 1–2 ball/target pairs,
and 0–2 holes. It **never** emits `DOOR`, `SWITCH`, `ICE`, or any Tab-2
modifier. `EndlessRepository` stores only `best_run` (a streak count).

**Why it feels generic:** endless is literally "the campaign generator
on loop, count goes up." There is no escalation, no mutation, no
rogue-like twist, no modifier accumulation. After ~10 runs the player has
seen every shape the generator can produce. The "endless" promise is
infinite variety; the delivery is infinite repetition of a small space.

**Break-out moves:**
- **Teach the generator the full tile alphabet** (doors, switches, ice —
  once #3 wires their physics). Variety scales with the alphabet.
- **Run modifiers** that stack every N solves: first mirror, then fog,
  then memory, then max-turns, then combined. The challenge modifiers
  already exist as `Challenge` — chain them in endless.
- **Biome progression** in endless: every 5 solves, change the world
  theme (and the tile palette / available mechanics). Gives the run a
  *shape*.

---

## 12. Daily is "endless with a fixed seed" 🟡

**Code:** `GameScreen` `GameMode.DAILY` loads `PendingGame.level` (a
generated level seeded by date). `DailyRepository` stores per-day
`done/moves/stars` + streak. There is no daily-specific structure, no
global comparison (leaderboard is deferred in `BACKEND_TRACKER.md`), no
daily variant rule.

**Why it feels generic:** every daily-puzzle game ships "one puzzle a
day, keep your streak." Without the leaderboard it's a solo streak
counter — the thinnest possible daily hook. Wordle's genius was the
shared answer + share; Turn has the shared answer (deterministic seed)
but no share artifact beyond a text code.

**Break-out moves:**
- **A daily *modifier* rotation:** Monday is mirror, Tuesday is fog,
  Wednesday is max-turns, etc. Same seed space, completely different
  week.
- **A daily share image** (the `BoardImageRenderer` already exists) with
  the move count + stars + a "today's seed" badge. This is the
  no-backend path to the Wordle loop and the renderer is already there.
- **A weekly meta-puzzle** linking 7 dailies into a hidden message /
  shape.

---

## 13. "PRD Tab 2" mechanics are mostly UI wrappers, not new physics 🟠

**Code audit of the implemented Tab-2 features:**
| Feature | Where | Actually changes the engine? |
|---|---|---|
| What-If? mode | `GameViewModel.beginExperiment` | No — keeps rotating the solved state |
| Time-Rewind | `GameEngine.undo` (snapshot stack) | No — already existed as undo |
| Ghost Solution | `LevelSolver.solve` + replay | No — replay of the same engine |
| Solution Cinema | `replayMoves` UI flag | No — hides HUD during replay |
| Sandbox/LAB | `setSandbox` (no WON/FAILED) | No — suppresses win, same engine |
| Puzzle DNA / Difficulty | `LevelValidator` metrics | No — labels, not mechanics |
| Thinking Style | settings label | No |
| Mirror | `state.mirroredHorizontally()` | **Yes** — reflects the board |
| Hidden Walls | `wallsHidden` render flag | No — visibility only |
| Fog | `fog` render flag | No — visibility only |
| Memory | `memoryRevealed` 2s preview | No — visibility only |
| Orientation Doors | `TileType.DOOR` in physics | **Yes** — orientation-conditional |
| World themes | cosmetic | No |
| Puzzle Photography | `BoardImageRenderer` | No — export only |

**2 of ~14 features actually change the simulation.** The rest are
presentation, replay, or visibility toggles over the identical 4-state
engine.

**Why it feels generic:** the feature list *looks* deep, but a player who
engages with any of them discovers within one use that the underlying
puzzle is unchanged. Mirror and doors are the only ones that ask you to
*predict* differently. The "differentiation" is a UI layer.

**Break-out moves:**
- **Promote the visibility toggles into physics:** fog could be *real*
  (balls emerge from fog with momentum you couldn't see start); memory
  could require you to *commit* to a rotation while the board is hidden.
- **Make What-If? matter:** let the player save an alternate solution
  and the game scores it against the "expected" one (PRD's "Thinking
  Style" actually used).
- **Each Tab-2 feature should add a verb**, not a view. If it doesn't
  change `PhysicsEngine` or `GameEngine`, it's a skin.

---

## 14. No failure state beyond "ball in hole" / over-limit 🟡

**Code:** `GameStatus.FAILED` is set in exactly two places: a ball enters
a `HOLE` (`PhysicsEngine.step`), or `moveCount > maxTurns` in challenge
mode (`GameViewModel.applyRotation`). There is no stuck/unsolvable
detection, no timeout, no other loss condition.

**Why it feels generic:** the only way to lose is to drop a ball or run
over a turn limit you opted into. The base game has **no loss condition
at all** — you can rotate forever. That's fine for a toy, but it removes
tension and the "predict what happens" verb has no stakes.

**Break-out moves:**
- **Stuck detection:** if the solver proves the current state is
  unsolvable, surface a soft "this won't work — undo?" instead of
  letting the player flail. The solver already exists; this is a UI
  call.
- **A "fragile" modifier** (some balls shatter on a second wall hit) —
  a loss condition that emerges from the physics, not a turn counter.

---

## 15. No narrative, no world identity, no character agency 🟠

**Code:** the character commit message literally says *"cosmetics-only,
engine untouched."* `CharacterId.from(selectedCharacterRaw)` only changes
the rendered sprite. `chapters` are named after mechanics, not places.
World themes are a separate unlockable system but the campaign levels all
share one visual look. There is no story, no progression fantasy, no
reason to care about the world beyond "solve puzzle, get stars."

**Why it feels generic:** a puzzle game with no identity is a puzzle game
players forget. The PRD's "tiny physical world" framing implies *a world*;
the code delivers *a grid*. Milo exists but does nothing.

**Break-out moves:**
- **Give Milo agency in one cheap way:** Milo reacts to your rotations
  (looks worried on a risky turn, celebrates a clean solve). Pure
  animation, no engine change, but it makes the world feel inhabited.
- **World themes that actually apply to campaign chapters** — render
  chapter 3 in the "ice" theme, chapter 5 in the "void" theme. The
  theme system exists; it's just not wired to chapters.
- **A one-line story beat per world** (a sentence on the world map).
  Not a novel — just enough that "COMBINATIONS" becomes "The Crossing."

---

## 16. Level creator is capped at the same 5-symbol vocabulary 🟡

**Code:** `EditorScreen` builds levels with the same `LevelParser`
alphabet. Mirror/fog/memory are runtime `Challenge` modifiers, not level
properties, so they can't be authored into a custom level. `SWITCH`/`ICE`
are placeable in theory but do nothing (see #3).

**Why it feels generic:** UGC that can only build what the campaign
already built is UGC with no leverage. The community-levels backend
(`BACKEND_TRACKER.md` §3) will be a feed of levels indistinguishable from
the campaign.

**Break-out moves:**
- **Let creators set a challenge modifier on their level** (mirror/fog/
  memory/max-turns). One enum field on `Level`, applied on load.
- **Expose new tile types in the editor as they ship** (#3). Each new
  primitive multiplies UGC variety.
- **A "remix" entry point** from any campaign level → editor with that
  level loaded. Lowers the barrier to creation and produces content
  for the future community feed.

---

## 17. No social/competitive loop (and it shows) 🟠

**Code:** no leaderboards, no async, no sharing beyond text export codes
in `CustomLevelRepository`. `BACKEND_TRACKER.md` defers all of it.

**Why it feels generic:** a solo player finishes the 30-level campaign
in one sitting and has nothing to come back to except daily (thin, #12)
and endless (samey, #11). The retention engine is three thin loops. This
is the structural reason the game reads as "a nice demo."

**Break-out moves (no-backend first):**
- **Daily share image** (#12) — the Wordle loop, today, with the
  `BoardImageRenderer` that already exists.
- **Local "ghost" of your best run** rendered faintly on replay — async
  competition with yourself, zero backend.
- **Seed-of-the-week** with a text code players share manually — the
  share infrastructure already exists for custom levels; reuse it for
  challenge seeds.

---

## 18. Stats are generic counts 🟡

**Code:** `StatsRepository` records rotations, wins, etc. `StatsScreen`
shows counts.

**Why it feels generic:** "numbers go up" with no insight, no comparison,
no visualization. Every mobile game has this screen and nobody looks at
it twice.

**Break-out moves:**
- **A "puzzle fingerprint"** per level: your move graph vs optimal, the
  rotation sequence as a tiny glyph. The `moveHistory` is already
  captured; render it as a shape.
- **Self-comparison only:** "you're 2 moves off your best on 4 levels
  this week." Useful, not braggy.

---

## 19. Settings are table-stakes 🟡

**Code:** `SettingsRepository` toggles haptics, sound, reduced motion,
high contrast, rotate-hint-seen, selected character.

**Why it's not a differentiator (and shouldn't be):** good accessibility
is table-stakes, not identity. It's listed here only so it isn't mistaken
for a feature. Keep it, don't count it.

---

## 20. The "physicality" is a presentation layer over a discrete engine 🔴

This is the meta-finding and the most important one.

**Code:** `PuzzleBoard.kt` (~470 lines) implements: finger-following
drag, spring handoff, grab/lift/rotate/impact/settle phases, tilt,
rotation trail ghosts, dust motes, camera zoom on rotate and on long
falls, ball anticipation squash, per-cell roll ticks, impact
micro-shift, end-of-travel bounce, hole shrink, absorb ripples, gravity
wake, target pulse. It is genuinely beautiful work.

**But:** `GameEngine.rotate()` is `rotate(state, CW/CCW) → settle()`.
The drag is collapsed to a bit at commit. None of the animation changes
the outcome. A player who plays by ear gets the identical game. The
"physical world" is a skin on a 4-state state machine.

**Why it's the core gap:** the PRD's promise is *"I rotate a tiny
physical world and predict what happens."* Today the player rotates a
4-state machine and predicts a slide-to-wall. The gap between the
promise and the model is the gap between "feels like a regular puzzle
game" and "feels like Turn." **Every other item on this list is a
symptom; this is the disease.**

**The one move that matters most:** make the drag *true*. Wire
`fingerProgress` to a continuous gravity vector during the hold (item
#1's third bullet). Balls creep while you tilt; you commit when you
release. The entire `PuzzleBoard` physicality becomes the *input*, not
the *decoration*. This single change converts the game from "puzzle
with nice animation" to "physical world you turn," which is the PRD's
literal sentence. It is also the change that makes every other
break-out move on this list land harder, because the engine can finally
express the things the PRD defers (momentum, friction, ice, wind).

---

## Suggested order of attack (leverage, not effort)

1. **#20 / #1 — make the drag true** (continuous gravity on hold). This
   is the identity change. Everything else is amplified by it.
2. **#3 — wire ICE and SWITCH** (already parsed, zero physics). Two new
   mechanics for ~40 lines.
3. **#2 — momentum + bounce** (PRD #26–28). The engine overhaul that
   unlocks the rest of the deferred list.
4. **#5 — ship a real campaign** (60–100 levels, real peaks, themed
   chapters). Content is the visible gap.
5. **#11 — endless with stacking modifiers + biome progression.** Turns
   the thinnest loop into the deepest.
6. **#12 — daily share image + daily modifier rotation.** The no-backend
   Wordle loop; the renderer exists.
7. **#8 — diegetic home + world map.** Kills the "regular mobile puzzle"
   screenshot.
8. **#15 — give Milo cheap agency + theme the chapters.** Identity, not
   mechanics, but cheap and high-visible.

Items #4, #6, #7, #9, #10, #13, #14, #16, #17, #18 are worth doing but
follow naturally once the engine (#1–#3) and content (#5) are real.

---

## What is *not* generic (keep and build on this)

- The `PuzzleBoard` physicality itself — the *craft* is best-in-class;
  the problem is only that it's decorative. Make it true and it becomes
  the moat.
- Deterministic seeded generation + solver + validator — the
  infrastructure for *real* variety is already here; the generator just
  isn't using the full alphabet.
- The share-code / `BoardImageRenderer` pipeline — the no-backend social
  loop is one screen away.
- The accessibility settings (reduced motion, high contrast) — table
  stakes done well.
- The challenge modifier system (`Challenge`, mirror/fog/memory/max-
  turns) — the *machinery* for variety exists; it's just not applied to
  endless/daily/custom.
- The "tiny world on a desk" idle/ambient mode — genuinely lovely and
  unusual; lean into it in the diegetic home (#8).
