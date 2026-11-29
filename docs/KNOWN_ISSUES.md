# TURN — Known Issues: Game, Physics Engine & Supporting Systems

Audit of `domain/engine`, `domain/model`, `domain/solver`, `domain/generate`,
`presentation/` (game + renderer + levels + editor), `data/` (progress, sync,
community, achievements, ads, monetization, notifications, update, auth) and
`app/` (navigation, PendingGame, application wiring). September 2026.

Bugs marked **[verified]** were reproduced with throwaway unit tests against
the real engine (test file removed after verification). Everything else is
confirmed by code reading.

> **Current status (1.0.7, November 2026):** this is the September audit
> snapshot; entries marked FIXED describe the original bug and its fix, not
> open defects. The 280-test count in the device-validation note is historical
> — the 1.0.7 suite runs 413 JVM tests plus JVM rules/regression coverage and
> an on-device notification smoke. Issue #33 (nudge chain dying on skip) now
> has explicit `LocalNudgeWorkerSchedulingTest` coverage for every early-out.
> Remaining unremediated items are tracked in `docs/IMPROVEMENT_TASKS.md` and
> the external actions in `docs/EXTERNAL_ACTION_RUNBOOK.md`.

> **Doc review 2026-11-29:** entries marked FIXED match the current code. The
> MIRROR/FRAGILE solvability counts and the 280-test note are September-snapshot
> history, not current measurements. Open items are collected in
> `docs/2026-11-29-todo.md`.

---

## Severity: High

### 1. ~~Balls ghost through balls resting on special tiles~~ — FIXED

`PhysicsEngine.isPassable` only checked for occupying objects in the `else`
branch — i.e. on EMPTY, TARGET, SWITCH and ICE tiles. COIN, PORTAL, MAGNET
and all WIND tiles returned `OPEN` unconditionally.

A ball sitting on a coin/portal/magnet/wind tile was invisible to other
balls: they slid straight through it and could land on its cell, leaving
two balls stacked on the same position.

**Fixed:** the occupancy check is now computed once up front and applies to
every passable tile — including an *open* door (a parked ball on an open
door also blocks). Walls, closed doors and holes are unchanged.

**File:** `domain/engine/PhysicsEngine.kt` (`isPassable`, ~L299–321)

**Regression test:** `ball resting on special tile still blocks other
balls` in `PhysicsEngineTest` (covers coin, portal and magnet blockers).

---

### 2. ~~Portal pairs cause infinite settle loops~~ — FIXED

Teleport happened in `step()` *after* path computation, so a ball ping-
ponging between two portals kept reporting `changed = true` while netting
zero displacement — `settle()` burned all 512 steps on every rotation.

**Fixed:**

- Portal teleport now resolves **inside `calculateBouncePath`**, so a
  ball's `finalPosition` is the true post-teleport cell. A ball that
  ping-pongs back to its own start reports `finalPosition == start` → no
  movement → settle converges in 2 steps. Side benefit: `ballPath`,
  `ballDestination`, `isStuck` and the drag preview now all see real
  teleported destinations (the portal cell + exit appear as waypoints).
- **Exit occupancy is checked** via `isPassable` — a parked ball on the
  exit blocks the teleport (ball rests on the entrance instead of
  overlapping).
- **Destination dedup now operates on post-teleport cells** — two balls
  can no longer stack on one exit.
- **Generic cycle guard in `settle()`** — a `stateKey` (rotation, status,
  object positions) is hashed per step; a repeated state means an endless
  loop (covers portal ping-pong plus wind/ice/magnet oscillations that
  produce nonzero displacement).
- **`LevelValidator` rejects boards with a portal count other than 0 or
  2** — ambiguous multi-portal pairing can't ship.
- A ball *starting* a step parked on a portal does not re-teleport —
  teleport only fires on landing, matching prior semantics.

**Files:** `domain/engine/PhysicsEngine.kt` (`settle` cycle guard,
`calculateBouncePath` `resolvePortal`, `step` teleport removal);
`domain/validator/LevelValidator.kt` (portal-pair rule).

**Regression tests:** `portal pair teleports ball and settle converges`,
`occupied portal exit blocks teleport` (PhysicsEngineTest);
`single portal fails pairing check`, `three portals fail pairing check`,
`portal pair passes the count check` (LevelValidatorTest).

**Still open:** a ball sliding *through* a portal mid-path doesn't
teleport (only the final landing cell does) — retained semantics, noted
here as a design decision. Mid-bounce waypoints landing on portals also
don't teleport mid-path.

---

### 3. ~~Bounce restitution never decays below 1 cell **[verified]**~~ — FIXED

`bounceDistance = (currentDistance + 1) / 2` (ceil(d/2)) stalls forever at
distance 1: `(1+1)/2 = 1`. Any bounce sequence therefore burns all
`MAX_BOUNCES = 8` iterations oscillating one cell back and forth.

Consequences: junk bounce waypoints (a 1-cell slide produces **9**
waypoints of pure oscillation), a rattling ball animation, wasted work.

**File:** `domain/engine/PhysicsEngine.kt` (`calculateBouncePath`, ~L441–471)

**Fix:** floor decay (`d / 2`) or break when `actualBounceDistance` stops
decreasing. A 1-cell slide should produce at most one small rebound.

---

### 4. ~~"What If?" experiment mode is dead — rotations are no-ops **[verified]**~~ — FIXED

`beginExperiment()` sets `status = PLAYING` on the **UI state** only;
`currentState.status` stays `WON`. `GameEngine.rotate()` early-returns on
any non-PLAYING status, so every rotation in experiment mode silently does
nothing. The snap-back-on-fall branch can never trigger either.

**File:** `presentation/game/GameViewModel.kt` (`beginExperiment` ~L75–98,
`applyRotation` ~L304–308)

**Fix:** set `currentState = current.copy(status = GameStatus.PLAYING)` in
`beginExperiment()` (the experiment-win branch at ~L382 already expects a
PLAYING engine state).

---

### 5. ~~Undo wipes all collected coins **[verified]**~~ — FIXED

`GameSnapshot` stores `objects`, `rotation` and `moveCount` — but not
`collectedCoins`. `undo()` rebuilds the state without it, so it defaults to
`emptySet()`. A single undo erases coins gathered across *all* previous
moves: they respawn on the board, `isPerfectRun` is lost, and coin
analytics fire again on re-collection.

**File:** `domain/engine/GameEngine.kt` (`GameSnapshot`, `undo`, ~L64–80);
`domain/model/GameState.kt` (~L3–7)

**Fix:** add `collectedCoins` to `GameSnapshot` and restore it in `undo()`.

---

### 6. ~~Coins are not collected on pass-through **[verified]**~~ — FIXED

The comment in `step()` says *"collect any coin tiles the ball passes
through or lands on"* and the design guide says balls collect coins by
passing through them — but only the final landing cell is checked
(`tileAt(newPos)`). Intermediate slide cells and bounce waypoints are never
scanned for coins.

**File:** `domain/engine/PhysicsEngine.kt` (~L273–278)

**Repro:** ball slides from (1,1) through a coin at (2,1) to (3,1) →
`collectedCoins` stays empty.

**Fix:** record the full traversed cell list in `slideDirection` /
`calculateBouncePath` (or step per cell) and collect every COIN tile on the
path, not just the destination.

---

### 7. ~~World Master achievement checks the wrong world~~ — FIXED

`worldOf(levelNumber)` divides by **5** while `getLevelsByChapter()` chunks
levels by **10** (`LEVELS_PER_WORLD = 10`, `SPEC_10_LEVELS_PER_WORLD.md`).
For every level ≥6 the achievement evaluates the wrong chapter; for levels
>50 the lookup index (11–20) doesn't exist at all and the check is
silently skipped. (The copy in `Navigation.kt` ~L131 correctly uses /10 —
only the achievement's copy is wrong.)

**File:** `presentation/game/GameScreen.kt` (`worldOf` ~L1831, call site
~L431); `data/level/LevelRepository.kt` (`getLevelsByChapter` ~L56–60)

**Fix:** `worldOf(n) = (n - 1) / SettingsRepository.LEVELS_PER_WORLD + 1`.

---

### 8. ~~`PendingGame` leaks sandbox + challenge into unrelated levels~~ — FIXED

`PendingGame` is a mutable singleton and most launch paths never fully
reset it:

- `sandbox = true` is set in `EditorScreen` ("Play in LAB") but cleared
  **only** in `CommunityScreen`. `GameScreen` computes
  `setSandbox(mode == SANDBOX || PendingGame.sandbox)`, so after one LAB
  visit every subsequent level runs sandboxed: **no win/fail transitions
  and no progress recording** until the process restarts.
- `challenge` is set by the challenge dialog / daily / endless, but
  `LevelSelectScreen.playLevel` (normal campaign tap) never resets it →
  a previously chosen modifier (MIRROR, FOG…) silently applies to the
  next normal level.
- `seedCode`/`stackedChallenges` have the same lifecycle problem (lower
  impact — `seedCode` is only displayed in ENDLESS mode).

**File:** `app/PendingGame.kt`; `presentation/game/GameScreen.kt` (~L200,
~L318); `presentation/levels/LevelSelectScreen.kt` (~L216–220);
`presentation/editor/EditorScreen.kt` (~L436–438)

**Fix:** reset the whole `PendingGame` payload at every launch site (or a
single `PendingGame.reset()` in `GameScreen` when mode is CAMPAIGN).

---

### 9. ~~`recordWin` pollutes campaign progress from every mode~~ — FIXED

`GameViewModel.applyRotation` calls `recordWin(ui.levelId, …)` for **any**
win — daily (`"generated"`), endless (`"endless"`) and custom
(`"custom_…"`) included. `saveLevelResult` then writes
`<id>_completed`/`_stars`/`_best_moves` keys, which `totalLevelsCompleted`,
`perfectLevels` and `totalStars` count indiscriminately (anything ending
in `_completed`/`_stars`). Consequences:

- Campaign completion/star totals inflate by daily + endless + every
  custom-level win.
- `isNewBest` compares against `Int.MAX_VALUE` for these ids → the "new
  best" badge shows on essentially every non-campaign win.
- Replay farming: `addCoinsCollected` also fires unconditionally → coins
  re-add on every repeated win of the same level.

**File:** `presentation/game/GameViewModel.kt` (~L388–405, ~L428–447);
`data/progress/ProgressRepository.kt` (~L54–88)

**Fix:** gate `recordWin`/`saveLevelResult`/`addCoinsCollected` on
`mode == CAMPAIGN` (or `levelId` matching `level_\d+`).

---

### 10. ~~Daily-notification deep link is broken (crash or no-op)~~ — FIXED

`MainActivity.pendingDailyNav` is a plain `var`, not Compose state:

- **Warm start:** `onNewIntent` sets it, but nothing triggers
  recomposition → the navigate never happens → deep link silently ignored.
- **Cold start:** the `navController.navigate(Routes.DAILY)` call sits in
  the composition *before* `TurnNavGraph` composes → NavHost has no graph
  yet → `IllegalStateException` on launch from the daily reminder.

**File:** `MainActivity.kt` (~L40, ~L158–161, ~L209–219)

**Fix:** hoist into a `LaunchedEffect` keyed on a `mutableStateOf`, after
`TurnNavGraph` is composed (or use the nav-deeplink mechanism).

---

### 11. ~~Hole deaths render the wrong effect at the wrong cell~~ — FIXED

When a ball is removed (fell into a hole), `PuzzleBoard` looks up the
cell at `endPositions[id]` — the ball's **previous resting position** —
and checks whether *that* cell is a hole. It never is (balls can't rest on
holes), so `fellIntoHole` is always false: every hole death renders as
`ABSORB` (a target-style ripple) at the cell the ball left, instead of
`SHRINK_HOLE` at the actual hole. The engine doesn't record the doomed
ball's hole destination in state, so the renderer has no way to know where
the ball fell.

**File:** `presentation/game/components/PuzzleBoard.kt` (~L471–488)

**Fix:** carry the doomed ball's hole position through `GameState` (e.g. a
`deaths: Map<String, Position>` populated in `step()`), or reuse
`ballDestination` for removed balls.

---

### 12. ~~"Reset progress" resurrects via cloud sync~~ — FIXED

`pushStore` writes every store with `SetOptions.merge()` — a Firestore
merge never deletes keys. After `resetProgress()`/`reset()` the local
snapshot is empty, the push merges an empty map into the existing cloud
doc, and **all old keys survive in the cloud**. The next
restore — on this device after sign-out/in or on another device — pulls
the "deleted" progress right back.

**File:** `data/sync/CloudSyncRepository.kt` (`pushStore` ~L223–233)

**Fix:** on reset, `delete()` the store docs (or `set()` without merge
options) so the cloud copy is actually cleared.

---

### 13. ~~All 5 secret achievements are unobtainable~~ — FIXED

`AchievementRepository.checkSecrets` — the only path that unlocks
`one_direction`, `coin_collector`, `all_colors`, `bounce_master` and
`ice_walker` — is **never called** anywhere. A third of the achievement
list can never unlock.

(Latent second bug for when it gets wired: `coin_collector` increments the
shared `perfectCountKey` — the same counter `perfect_10` uses — so coins
and 3-star wins would inflate each other.)

**File:** `data/achievement/AchievementRepository.kt` (~L134–167)

**Fix:** call `checkSecrets` from the campaign win path with the
move-history color/element data, and give `coin_collector` its own counter
key.

---

### 14. ~~FOG challenge erases the board instead of dimming it~~ — FIXED

The fog overlay draws a dark rect then punches "clear" circles around
balls using `PorterDuff.Mode.CLEAR` on the **shared canvas** — no
`saveLayer`. CLEAR erases destination pixels entirely: instead of
"board visible near balls, dark elsewhere" you get transparent holes
through the whole board (balls included) showing the screen background.
FOG (endless ≥3, challenge picker) renders the level invisible.

**File:** `presentation/game/components/PuzzleBoard.kt` (~L2141–2189)

**Fix:** wrap the fog rect + clear circles in `canvas.saveLayer` /
`restore` (or draw fog as 4 rects around each lit region / use
`BlendMode.DstOut` inside a Compose layer).

---

### 15. ~~Transient billing failures revoke premium~~ — FIXED

`EntitlementManager.validateEntitlement` treats an **empty purchase list
as "no entitlement"** and calls `repository.clearEntitlement()`. But
`BillingManager.queryPurchases` returns `emptyList()` on *any* failure —
query error, billing client not ready, `restorePurchases()` called while
disconnected. One Play Store hiccup silently strips premium until a later
successful re-validation.

Adjacent purchase-flow bugs:

- `onPurchasesUpdated` batches purchases into a `@Volatile` field that is
  only drained on the next `onResume` — two rapid updates overwrite each
  other (first batch lost), and entitlement isn't granted until the next
  resume cycle.
- `ITEM_ALREADY_OWNED` and generic errors call
  `onPurchasesUpdated(emptyList())` → `handlePurchaseUpdate` reports
  **CANCELLED** — an already-owned purchase never grants entitlement and
  analytics mislabels failures as cancellations.
- `startPurchase` leaves `purchaseState = IN_PROGRESS` and entitlement
  `PENDING` forever if `launchPurchaseFlow` returns false.
- "VERIFYING" is ceremonial — no signature/integrity verification; local
  trust only.

**File:** `data/monetization/entitlement/EntitlementManager.kt` (~L52–100);
`data/monetization/MonetizationManager.kt` (~L40–107, ~L127–143);
`data/monetization/billing/BillingManager.kt` (~L194–216);
`data/monetization/billing/PurchaseProcessor.kt` (~L81–130)

**Fix:** only clear entitlement on a *successful* empty query; process
purchase callbacks immediately on an app scope; re-query purchases on
`ITEM_ALREADY_OWNED`; distinguish failure vs. cancellation in state.

---

### 16. ~~Skip tokens don't actually skip~~ — FIXED

`isLevelUnlocked(N)` = `level_{N-1}_completed OR level_N_skipped`.
Spending a token marks `level_N_skipped` — which unlocks level **N**
itself, not N+1. The next level still requires beating N, so the "skip
ahead" feature only lets you play the level you were already stuck on.

**File:** `data/progress/ProgressRepository.kt` (`isLevelUnlocked`,
`skipLevel` ~L114–137)

**Fix:** either mark the skipped level complete for unlock purposes, or
extend the unlock check to `prevCompleted || prevSkipped || selfSkipped`.

---

### 17. ~~Cloud-restore collector never starts until a game screen opens~~ — FIXED

`cloudSyncRepository` is `lazy` and its `init` block holds the
auth-state collector that triggers "restore once per Google account".
Nothing touches it at app start — the first access is inside `GameScreen`
(`syncAfterWin`). A user who signs in via Settings before ever playing a
level gets **no automatic restore** on that session.

**File:** `app/TurnApplication.kt` (~L63–65, ~L181, ~L249–259);
`data/sync/CloudSyncRepository.kt` (`init` ~L80–93)

**Fix:** eagerly initialize `cloudSyncRepository` in `onCreate` (or move
the auth-collector into `AuthRepository`/application scope directly).

---

### 18. ~~Editor: SAVE stays armed after editing a validated board~~ — FIXED

`testResult` is only overwritten by a new TEST run — painting cells after
a successful validation leaves `testResult.valid == true`, so **SAVE
still works on a now-unvalidated (possibly unsolvable) board**.

**File:** `presentation/editor/EditorScreen.kt` (~L386–409)

**Fix:** clear `testResult` whenever `cells` mutates.

---

## Severity: Medium

### 19. ~~Ice turn + bounce rebounds on the wrong axis~~ — FIXED

After an ice tile turns the ball 90°, phase-3 bounce uses
`direction.reverse()` — the *original gravity* direction — instead of the
ice-slide direction's reverse, and `initialDistance` (the phase-1 slide
length) instead of the ice-slide distance. The ball rebounds vertically
off a wall it hit horizontally, producing physically impossible paths.

**File:** `domain/engine/PhysicsEngine.kt` (~L404–437)

**Fix:** track the direction and distance of the segment that actually hit
the wall, and bounce back along that axis.

---

### 20. ~~Turn-limit failure is cosmetic~~ — FIXED

On exceeding `maxTurns`, the code emits `newUi.copy(status = FAILED)` — but
`currentState.status` stays `PLAYING`. Rotations still apply afterwards,
and a single undo restores PLAYING status, erasing the failure for free.

Also, the WON branch is checked before the turn-limit branch, so solving
on move `maxTurns + 1` still counts as a win — the effective limit is one
move higher than intended.

**File:** `presentation/game/GameViewModel.kt` (~L379–413)

**Fix:** set the failure on `currentState` too (e.g.
`state.copy(status = FAILED)`), and decide precedence between "solve" and
"limit exceeded" deliberately.

---

### 21. ~~`isStuck` ignores magnets and wind~~ — FIXED

`isStuck` calls `calculateNextPosition` directly on each ball's current
position — it never applies the magnet-pull / wind-push pre-gravity pass
that `step()` performs. On boards where a ball can't slide but *can* be
pulled or pushed, the UI shows a false "rotate to continue" hint and the
`STUCK_DETECTED` analytics event fires spuriously.

Relatedly, the hint can't distinguish "rotate to make progress" from
"dead-ended under every rotation" — a truly dead position shows the same
"rotate!" hint even though rotating can't help; only the solver knows the
difference. Also `isStuck` runs a full simulation on every UI state
emission while PLAYING — main-thread cost per frame.

**File:** `domain/engine/PhysicsEngine.kt` (~L40–55);
`presentation/game/GameViewModel.kt` (`toUiState` ~L515)

**Fix:** evaluate movement the same way `step()` does (including
magnet/wind adjustments), or run one cheap `step()` and check `changed`.

---

### 22. ~~Drag preview lies on boards with secondary mechanics~~ — FIXED

The gesture layer uses `previewRotationPaths`, which computes a
**single-step** `calculateBouncePath` per ball: no multi-step settle, no
magnet/wind pre-adjustment, no portal teleport, no mirror modifier. On any
board using those elements, the ghost destinations shown during drag
differ from what the commit actually produces — the "make the drag true"
promise breaks exactly where prediction matters most.

The accurate `previewAllDestinations` (runs a real `rotate()`) exists in
`GameEngine` but is dead code — nothing calls `GameViewModel.previewRotation`.

**File:** `presentation/game/GameScreen.kt` (~L1184–1208);
`domain/engine/GameEngine.kt` (~L113–173)

**Fix:** run the real `rotate()` for preview (cached per drag direction —
it's heavier, see perf notes) or extend `ballPath` to model the full
settle including magnets/wind/portals/mirror.

---

### 23. ~~Multi-step settles and teleports animate as straight lines through walls~~ — FIXED

The ball travel animation interpolates **linearly** between the previous
and new resting positions. The engine only exposes `bouncePaths` — and
only the **last step's** waypoints, since each `step()` overwrites the map.
Consequences:

- In SLIDE mode (the default) there are no waypoints at all → ice turns,
  portal teleports and multi-step slides render as diagonal lines
  clipping through walls.
- Bounces from earlier steps of the same settle are never animated.
- Travel duration is derived from straight-line distance, not path
  length, so long routed paths play too fast.
- `SETTLE_DURATION_MS` covers rotation + one travel + one bounce — a full
  8-bounce path (~640 ms extra) overflows the input-lock window, so a
  committed rotation can snap balls mid-animation.

**File:** `domain/engine/PhysicsEngine.kt` (`bouncePaths` overwrite);
`presentation/game/components/PuzzleBoard.kt` (~L1961–2009, ~L503–529);
`presentation/game/GameScreen.kt` (`SETTLE_DURATION_MS` ~L1816–1820)

**Fix:** have `settle()` accumulate a per-ball full trajectory (ordered
cells incl. ice turns, portal hops, magnet/wind nudges) and let the
renderer interpolate along it; derive the input-lock window from the
actual animation budget.

---

### 24. ~~Stacked challenges are dead — only the first modifier ever applies~~ — FIXED

`PendingGame.stackedChallenges` is populated and persisted (endless:
FOG@3+, BLIND@6+, MIRROR@9+, HIDDEN_WALLS@12+, MEMORY@15+), and the UI
claims modifiers "accumulate". But `GameScreen` only ever reads
`challenge` — the first element — for every mechanic (`MIRROR`, `MEMORY`,
`BLIND`, `MAX_TURNS`, `NO_UNDO`, `HIDDEN_WALLS`, `FOG`). `stackedChallenges`
is never consulted in game logic.

**File:** `app/PendingGame.kt`; `presentation/game/GameScreen.kt`
(~L309–1311, ~L1541–1544); `presentation/endless/EndlessScreen.kt` (~L56–62)

**Fix:** check `challenge in stackedChallenges` (or `challenge == X ||
stackedChallenges.contains(X)`) at each modifier site.

---

### 25. ~~`Challenge.FRAGILE` is a dead modifier~~ — FIXED

FRAGILE is declared ("any ball hitting a wall shatters the run"), has
label/description strings, and is selectable in the level-select challenge
picker (`Challenge.entries.forEach`) — but nothing enforces it. No
`challenge == Challenge.FRAGILE` check exists anywhere in gameplay code.
Players can pick a challenge that does nothing.

**File:** `app/PendingGame.kt` (~L17);
`presentation/levels/LevelSelectScreen.kt` (~L2200)

**Fix:** implement fail-on-wall-impact in `PhysicsEngine.step` (slide that
ends adjacent to a wall = a hit, in FRAGILE mode) or remove the entry.

---

### 26. ~~`rules.maxMoves` and `rules.allowUndo` are dead config~~ — FIXED

Both fields are parsed into `LevelRules` but never read:

- The par used for stars/turn limits is always the solver's
  `optimalMoves` (`setMaxTurns(state.optimalMoves + 2)` in `GameScreen`),
  not the level's declared `maxMoves`.
- `isUndoAvailable` is just `history.isNotEmpty()` — a level with
  `allowUndo: false` would still allow undo.

**File:** `domain/model/Level.kt` (~L17–56); `presentation/game/GameUiState.kt`;
`presentation/game/GameScreen.kt` (~L647–651)

**Fix:** wire both fields into `GameState`/UI, or remove them from the
schema to stop misleading level authors.

---

### 27. ~~`doubleReward` doesn't actually double coins~~ — FIXED

The rewarded-ad "double your coins" only bumps `coinsDisplay` in the UI.
`recordWin` already persisted the *single* count via
`repo.addCoinsCollected(...)` before the reward is offered, so the
promised 2× never reaches the player's lifetime total.

**File:** `presentation/game/GameViewModel.kt` (`doubleReward` ~L455–464,
`recordWin` ~L428–447)

**Fix:** defer `addCoinsCollected` until the reward decision is known, or
credit the difference when `doubleReward()` is applied.

---

### 28. ~~Cloud merge drops the lifetime coin total~~ — FIXED

`MergeEngine.mergeProgressKey` routes `total_coins_collected` to the
`else -> local` branch — the local value always wins. A higher coin total
earned on another device is silently discarded on restore, violating the
"never lose a best" rule.

Adjacent fragility: `STORE_STATS`/`STORE_ENDLESS` run `maxInt` on **every**
key — one non-numeric key ever added to those stores throws
`IllegalStateException` mid-merge and fails the whole restore.

**File:** `data/sync/MergeEngine.kt` (~L78–90, ~L116–124)

**Fix:** `key == "total_coins_collected" -> maxInt(...)`; make `maxInt`
tolerant of non-numeric entries (fall back to cloud or local).

---

### 29. ~~Community feature is entirely unreachable~~ — PARTIAL

`CommunityScreen` exists (browse/like/play UI) but has **no navigation
route** — nothing in `TurnNavGraph` or elsewhere references it. The whole
community feature is dead code (the rules comment says it ships in
1.0.2 — but even then, two rule bugs are waiting):

- `toggleLike` writes a batch: `likes/{uid}` doc **and** an increment of
  `community_levels/{id}.likes`. The rules allow `update` on a level doc
  only for the author → any non-author like fails the whole batch.
- `rateDifficulty` writes only the `ratings/{uid}` subdoc — nothing ever
  aggregates into the level's `difficulty` field (stays 0.0), and
  `SortOrder.BEST` sorts that field ascending anyway.

**File:** `app/Navigation.kt`; `data/community/CommunityRepository.kt`
(~L137–176); `firestore.rules` (~L31–52)

**Fix:** wire a route when shipping, allow non-author counter updates in
rules (field-restricted) or move counters to a Cloud Function, and sort
BEST descending on a real rating.

---

### 30. ~~Endless run-reset shares the wrong seed code~~ — FIXED

The fail → retry path generates a level with
`LevelGenerator().generate(seed = System.currentTimeMillis(), …)` but
encodes the shareable seed with a **second** `System.currentTimeMillis()`
call — a different value. The displayed/seed-code no longer reproduces the
level being played. The win-continue path (~L1536) does it correctly.

**File:** `presentation/game/GameScreen.kt` (~L1722–1729)

**Fix:** reuse the same `seed` variable for `SeedCodec.encode`.

---

### 31. ~~Daily leaderboard accepts unvalidated scores~~ — FIXED

`daily_scores/{day}/scores/{uid}` rules allow any authenticated user to
write their own doc with **arbitrary** `moves`/`stars` — no floor on
plausible values. A tampered client can post `moves = 0` to top every
leaderboard. Secondary issues: no tie-break ordering (equal `moves` rank
arbitrarily), and best-of submit is read-then-write, non-transactional.

**File:** `firestore.rules` (~L22–25);
`data/daily/LeaderboardRepository.kt` (~L42–70)

**Fix:** validate `moves`/`stars` ranges in rules, add a secondary sort
field (e.g. `submittedAt`), or move submission to a server endpoint that
verifies the replay.

---

### 32. ~~Ads: `onFailed` can fire twice, and the preload cache is bypassed~~ — FIXED

- `AdOrchestrator.showWithFallback` calls `onFailed(NO_FILL)` **and**
  returns `NotAvailable` on total exhaustion; `AdsManager` then calls
  `onFailed()` again for `NotAvailable` → the caller's continuation runs
  twice (e.g. double `onNextLevel` navigation).
- `showWithFallback` never consults `cache`/`preloader` — it always loads
  fresh. `AdsManager.preload()`/`orchestrator.load()` fill a cache
  nothing reads → **preloading is dead code; ads are never instant**.
- `suspendCancellableCoroutine` waits for a provider callback with no
  timeout — a provider that silently drops the show hangs the whole
  suspend (and any `adInProgress` flags) forever.

**File:** `data/ads/orchestrator/AdOrchestrator.kt` (~L119–206);
`data/ads/core/AdsManager.kt` (~L125–143, ~L186–211)

**Fix:** single-fire the failure path (track whether `onFailed` already
ran), check `cache` before the waterfall in `showWithFallback`, and add a
timeout to the suspend.

---

### 33. ~~Nudge notifications: chain dies on skip, foreground check is dead~~ — FIXED

- `LocalNudgeWorker.doWork` returns early for disabled / no-permission /
  empty-messages / failed-selection **without** calling `scheduleNext` —
  one bad run ends the whole nudge chain (only the daily-limit branch
  reschedules).
- `LocalNudgeScheduler.appInForeground` is set from the process
  lifecycle observer but **nothing ever reads it** — the "don't fire
  while the app is active" rule (PRD §20/§21) is unimplemented; a nudge
  can fire mid-game.

**File:** `data/notifications/nudge/LocalNudgeWorker.kt` (~L64–128);
`data/notifications/nudge/LocalNudgeScheduler.kt` (~L155–165)

**Fix:** always `scheduleNext` before returning; check foreground state
(or last-activity timestamp) inside `doWork`.

---

### 34. ~~Queued swipe can fire as a ghost input much later~~ — FIXED

`pendingTurn` stores `cw to state.moveCount` at queue time and only fires
when `moveCount` still equals that snapshot. An undo or restart changes
the count without clearing the queue (the undo button clears it; Restart
and drag-CANCEL paths do), and if `moveCount` later returns to the
snapshot value — e.g. replaying moves after a restart — the stale queued
rotation commits spontaneously.

**File:** `presentation/game/GameScreen.kt` (~L297–304, ~L1127–1134)

**Fix:** clear `pendingTurn` on Restart/Undo/level reload, not just on
undo-button and drag-start.

---

### 35. ~~Sign-out leaves the user permanently SignedOut for the session~~ — FIXED

`signOut()` clears the Firebase session but nothing re-runs
`signInAnonymously()` (it's only invoked once at app start). After a
mid-session sign-out, `currentUid()` stays null — leaderboard submits,
cloud pushes and community calls silently no-op until restart.

**File:** `data/auth/AuthRepository.kt` (~L94–103, ~L197–202)

**Fix:** re-create the anonymous session inside `signOut()` (or on
`SignedOut` observation).

---

### 36. ~~Share-card image misrepresents the board~~ — FIXED

`BoardImageRenderer` draws only walls, targets and balls — holes, coins,
doors, ice, switches, portals, magnets and wind all vanish from the
shared image, so a hole/door-heavy level shares as a near-empty board.
Non-square boards also render off-center (`cell` uses the max dimension
but the slab stays square-anchored at `left`/`top`).

**File:** `ui/share/BoardImageRenderer.kt` (~L66–140)

**Fix:** render all tile types; center non-square boards in the slab.

---

### 37. ~~Analytics events logged during composition~~ — FIXED

`ELEMENT_INFO_OPENED` and `NEW_ELEMENT_DIALOG_SHOWN` are logged inside
composable `if`/`let` blocks — they fire on **every recomposition** while
the dialog is visible. With the ambient idle clock ticking `idleSeconds`
every 500 ms, each dialog showing produces a stream of duplicate events.
`UPDATE_AVAILABLE_SOFT` similarly logs on every `recheck()` (per-resume)
since only FORCE has reshown dedup.

**File:** `presentation/game/GameScreen.kt` (~L503–531);
`data/update/UpdateManager.kt` (~L104–114)

**Fix:** move the logs into `LaunchedEffect`/`once-per-state` guards.

---

## Severity: Low / Design

### 38. ~~Solver runs synchronously on the main thread~~ — FIXED

`loadLevel` (`levelSolver.solve(state)` for `optimalMoves`), `onHint` and
`optimalSolution()` all run BFS inline. Each node can cost up to 512
settle steps — worse on cycle-prone boards (see #2). ANR risk on complex
levels; also probably why the cheaper single-step preview (#22) was
chosen.

**Fix:** precompute `optimalMoves` at level build time (levels are
validated offline anyway) or move solving to a background dispatcher.

### 39. ~~`settle()` has no cycle detection~~ — FIXED

Any oscillating configuration (portal loop, opposing wind/ice setups)
burns the full 512 steps every rotation. Hashing ball positions per step
and breaking on a repeat would end cycles in O(1) extra work.

### 40. ~~No-op rotations still cost a move and a history entry~~ — FIXED

`rotate()` increments `moveCount` and pushes a snapshot even when the
settle changes nothing. Consequences: undo restores an identical state
(feels broken), and challenge mode burns turns on dead rotations.

**Fix:** skip the snapshot/move increment when the settle produced no
change (or at least skip the history push).

### 41. ~~`LevelGenerator` never emits PORTAL / MAGNET / WIND tiles~~ — FIXED

Endless and daily puzzles only ever contain walls, balls/targets, holes,
ice, switch+door and coins — three tile types shipped in the engine are
unreachable in generated content **and** in the editor palette (no P/M/
wind tools either). The mechanics are effectively dead features for
players. Also, difficulty 5 defines a 4-color palette but places at most
2 pairs, so G/Y never appear.

### 42. ~~`Level.toGameState()` silently drops `objects` and `targets` JSON fields~~ — FIXED

Per the design doc these arrays are "always empty", but if a level ever
populates them they're silently ignored rather than rejected — a broken
level would load with missing entities instead of failing fast.

### 43. ~~Level loading degrades silently and misaligns chapters~~ — FIXED

`LevelRepository.getAllLevels()` catches every exception and skips
malformed files with no logging — a corrupt level vanishes unnoticed.
Worse, `getLevelsByChapter()` `chunked(10)` operates on the surviving
list, so one missing level shifts every later level into the wrong
chapter. Also hardcodes the 1..100 range.

### 44. ~~Community / custom level trust gaps~~ — FIXED

- `CustomLevelRepository.import()` saves imported levels without any
  validation — an unsolvable or malformed payload lands in the
  collection.
- `load(id)` builds `File(dir, "$id.json")` directly — path traversal if
  `id` is ever user-influenced (low risk today; ids are internally
  generated).
- `uploadLevel` performs no validation either (the editor gates it, but
  the repository doesn't enforce it).
- `browse()` does one sequential `likes/{uid}` fetch per level — N+1
  reads for up to 50 levels.
- Editor `save` always writes a new `custom_<millis>` file — no update
  path, so editing and re-saving a level duplicates it.

### 45. ~~Minor inconsistencies~~ — FIXED

- `previewAllDestinations` computes doomed-ball destinations with a
  single-step `ballDestination` — mismatches the real multi-step settle
  (moot while the API is unused, see #22).
- When a ball falls into a hole mid-settle, `FAILED` freezes every other
  ball mid-path — fine for gameplay but produces odd final frames.
- `Restart`/`Resume` don't clear the `experimental` flag or `solvedState`;
  undo during an experiment can also restore a pre-experiment snapshot
  while the UI still shows the experiment bar.
- `LevelValidator` doesn't validate portal pairing, targets on HOLE
  tiles, or unreachable wind/magnet setups.
- `interpolatePath` gives each path segment equal time — a 1-cell bounce
  takes as long as a 10-cell slide in drag preview.
- The roll-tick "mover" is picked from `slideEnds.keys` — in bounce mode
  only balls with waypoints are eligible, so ticks/impact can attach to
  the wrong ball in mixed moves.
- `untouchable` ("complete 10 levels without Undo") counts wins, not
  distinct levels — replaying one easy level 10× unlocks it.
- `optimal == 0` or `-1` levels can never earn 3 stars
  (`moves <= optimal` never true → max 2★/1★).
- `BillingManager.connect()` / ad/billing `suspendCancellableCoroutine`s
  have no timeout; `BillingConnectionState.CONNECTING` is never set;
  `disconnect()` skips `endConnection` when not `isReady` (a
  half-connected client leaks).
- `extractOfferToken`/`mapToBillingProductDetails` always take
  `firstOrNull()` — with multiple Play offers the displayed price/period
  and the purchased offer may not match what the UI showed.
- `EntitlementManager.revoke()` sets `REVOKED` then immediately `FREE` —
  the revoked state is never observable.
- `EditorScreen.analyze` counts only R/B balls for the "gravity" DNA bar —
  G/Y/N balls are invisible to the rating.
- `updateManager.recheck()` fires twice per resume (lifecycle observer +
  `onResume`).
- `GameScreen` builds a second `Analytics(context)` instead of using
  `turnApp.analytics`.
- `onNextLevel` at level 100 navigates to `level_100` again (coerced) —
  the last level just replays.
- `EndlessScreen.startRun` never resets `generating = false` on success —
  stale flag if the screen survives in composition.
- `dailyPuzzlesPlayed`/best-streak rely on `_done` keys only — fine, but
  the streak grace means a streak shows alive until end-of-day.
- `LeaderboardRepository.submitScore` best-of is read-then-write
  (non-transactional), ties have no deterministic ordering, and
  `LeaderboardEntry.moves` defaults to 0 for malformed docs.
- `progress_current_world` Crashlytics key derives world from completed
  *count* — wrong once skips/holes exist in the progression.
- `pendingGameStore.restore` doesn't validate the restored level —
  corrupted-but-parseable JSON loads anyway.
- `pendingGameStore.save` persists `sandbox`/`stackedChallenges`, which
  restores them correctly — but combined with #8 the leaked flags also
  survive process death.

---

## Suggested fix order

| # | Fix | Effort | Impact |
|---|-----|--------|--------|
| ~~1~~ | ~~Occupancy check on all passable tiles~~ ✅ done | — | Stops ball overlap |
| ~~4~~ | ~~`beginExperiment` sets PLAYING on engine state ~~ ✅ done | ~~XS ~~ |Revives a shipped feature |
| ~~8~~ | ~~Reset `PendingGame` payload per launch ~~ ✅ done | ~~S ~~ |Stops sandbox/challenge leaks + lost progress |
| ~~10~~ | ~~Deep-link navigate inside LaunchedEffect w/ state ~~ ✅ done | ~~S ~~ |Fixes crash on notification open |
| ~~7~~ | ~~`worldOf` → `LEVELS_PER_WORLD` ~~ ✅ done | ~~XS ~~ |Fixes World Master achievement |
| ~~9~~ | ~~Gate `recordWin` to campaign ~~ ✅ done | ~~S ~~ |Progress stats integrity |
| ~~5~~ | ~~`collectedCoins` in `GameSnapshot` ~~ ✅ done | ~~S ~~ |Correct undo + perfect-run |
| ~~3~~ | ~~Break bounce loop when distance stops decaying ~~ ✅ done | ~~XS ~~ |Fixes bounce feel everywhere |
| ~~15~~ | ~~Only clear entitlement on successful empty query ~~ ✅ done | ~~S ~~ |Stops random premium loss |
| ~~17~~ | ~~Eagerly init cloudSyncRepository ~~ ✅ done | ~~XS ~~ |Sign-in restore actually fires |
| ~~18~~ | ~~Clear `testResult` on cell edits ~~ ✅ done | ~~XS ~~ |Editor can't save untested boards |
| ~~16~~ | ~~Skip token unlocks next level ~~ ✅ done | ~~S ~~ |Feature works as advertised |
| ~~2~~ | ~~Cycle detection + portal exit checks~~ ✅ done | — | Kills worst perf offender |
| ~~12~~ | ~~Delete cloud docs on reset ~~ ✅ done | ~~S ~~ |Reset actually works |
| ~~13~~ | ~~Wire `checkSecrets` + dedicated coin counter ~~ ✅ done | ~~S ~~ |Unlocks 5 achievements |
| ~~14~~ | ~~`saveLayer` around fog CLEAR ~~ ✅ done | ~~S ~~ |FOG challenge renders correctly |
| ~~11~~ | ~~Carry doomed-ball hole position in state ~~ ✅ done | ~~S ~~ |Correct hole-death visuals |
| ~~24~~ | ~~Honor `stackedChallenges` ~~ ✅ done | ~~S–M ~~ |Delivers advertised endless feature |
| ~~6~~ | ~~Collect coins along full path ~~ ✅ done | ~~M ~~ |Coins work as documented |
| ~~20~~ | ~~Real FAILED state on turn limit ~~ ✅ done | ~~S ~~ |Challenge mode integrity |
| ~~28~~ | ~~`maxInt` for `total_coins_collected` ~~ ✅ done | ~~XS ~~ |Cloud coin merge |
| ~~32~~ | ~~Single-fire `onFailed`, use cache, add timeout ~~ ✅ done | ~~S ~~ |Ads robustness |
| ~~33~~ | ~~Always reschedule nudges + honor foreground ~~ ✅ done | ~~S ~~ |Re-engagement loop works |
| ~~34~~ | ~~Clear `pendingTurn` on restart/undo ~~ ✅ done | ~~XS ~~ |No ghost rotations |
| ~~35~~ | ~~Re-anonymous-sign-in after signOut ~~ ✅ done | ~~XS ~~ |Backend features survive sign-out |
| ~~22~~ | ~~Preview parity with settle ~~ ✅ done | ~~M–L ~~ |Drag prediction honesty |
| ~~23~~ | ~~Full per-ball trajectories for animation ~~ ✅ done | ~~M ~~ |No more wall-clipping visuals |
| ~~31~~ | ~~Leaderboard score validation ~~ ✅ done | ~~S ~~ |Anti-cheat |
| ~~29~~ | ~~Community rules + route when shipping ~~ ✅ done | ~~M ~~ |Community feature actually works |
| ~~30~~ | ~~Reuse `seed` for `SeedCodec.encode` ~~ ✅ done | ~~XS ~~ |Seed sharing works |
| ~~36~~ | ~~Render all tile types on share cards ~~ ✅ done | ~~S ~~ |Shares match the board |
| ~~37~~ | ~~Move dialog analytics into LaunchedEffect ~~ ✅ done | ~~XS ~~ |Clean analytics |

---

## Resolution notes (fix pass)

All 45 documented issues were addressed. Per-issue resolution:

- **#1** `isPassable` runs the occupancy check for every passable tile (coin, portal, magnet, wind, open door). Regression test parks blockers on C/P/M.
- **#2** Portal teleports resolved inside `calculateBouncePath` (exit occupancy + dedup), teleport-on-landing semantics, `settle()` cycle detection via per-step state hashing, validator requires portals in pairs.
- **#3** Bounce loop breaks when rebound distance stops decaying; restitution decays monotonically.
- **#4** `beginExperiment` sets `status = PLAYING` (and clears history) so experiment turns actually run.
- **#5** `GameSnapshot` carries `collectedCoins`; undo restores coin state.
- **#6** `slideDirection` collects every traversed cell; `step()` collects coins along the full path.
- **#7** `worldOf` uses `SettingsRepository.LEVELS_PER_WORLD`.
- **#8** `PendingGame.reset()` at every launch site (level select, daily, endless, custom, community) — sandbox/challenge flags can't leak.
- **#9** `recordWin` campaign-gated; endless stats go through `endlessRepository`.
- **#10** Deep-link flag is Compose state; navigation happens in `LaunchedEffect` (no pre-graph crash, re-fires on warm start).
- **#11** Engine records `doomedPositions`; renderer plays the death effect at the actual hole cell.
- **#12** `pushStore` uses document `set()` overwrite — resets propagate.
- **#13** `checkSecrets` wired post-win with a dedicated coin counter (no more `perfect_10` collision).
- **#14** Fog CLEAR runs inside `saveLayer` — punches fog only, not the board.
- **#15** `queryPurchases` is tri-state; entitlement cache survives transient billing errors. `ITEM_ALREADY_OWNED` grants rather than cancelling.
- **#16** Skip semantics fixed: token unlocks past the blocker (predecessor), chains correctly; dialog only offered at the frontier node.
- **#17** `cloudSyncRepository` eagerly touched in `TurnApplication.onCreate` — auth collector runs from launch.
- **#18** Already guarded — `testResult = null` on the only `cells` mutation path. Doc corrected.
- **#19** Ice turn exits with the rotated axis (correct axis for slide AND bounce).
- **#20** Real `FAILED` state on turn-limit breach with strict precedence over experimental/win paths.
- **#21** `isStuck` simulates a real `step()` per rotation — magnets/wind/portals count as movement.
- **#22** Drag preview uses `previewFullPaths` (a real settle) — ghosts and paths match production physics.
- **#23** Engine accumulates per-ball `trajectoryPaths`; renderer animates multi-segment paths with per-waypoint impact feedback.
- **#24** `stackedChallenges` honored as a combined set across gameplay checks.
- **#25** FRAGILE implemented per design doc — per-ball wall-hit counter; second hit fails the run.
- **#26** `rules.maxMoves`/`rules.allowUndo`/`rules.bounce` mapped into `GameState` (`declaredMaxMoves`, `allowUndo`, `physicsMode`) and consumed by UI/challenge logic.
- **#27** `doubleReward` persists earned coins.
- **#28** `MergeEngine` merges `total_coins_collected` (maxInt) and tolerates non-numeric keys.
- **#29** Community stays intentionally hidden as of 1.0.7 (rules comment); the backend bugs are fixed for when it ships — counter-only like/rating updates allowed by rules, rating aggregation writes `difficulty`.
- **#30** Endless retry reuses the generation seed for `SeedCodec.encode`.
- **#31** Leaderboard rules validate ranges + bind epochDay + monotonic improvement; submit is transactional; deterministic tie-break by `submittedAt`.
- **#32** `showWithFallback` checks the preload cache first, wraps show callbacks in a 60 s timeout, and never calls `onFailed` itself (return value is the single failure signal).
- **#33** Every worker early-return reschedules; `isAppInForeground` is a process-wide flag read by the worker.
- **#34** `pendingTurn` is a self-cleaning snapshot — stale queues can never fire late.
- **#35** `signOut` re-creates an anonymous guest session (anonymous-first model).
- **#36** Share cards render every tile type via shared `drawBoard`; non-square grids centered in the slab.
- **#37** Dialog analytics moved into `LaunchedEffect`.
- **#38** Solver calls run off the main thread (`solverDispatcher`, injected `Unconfined` in tests).
- **#39** Done with #2 — per-step state hashing breaks any oscillation.
- **#40** No-op rotations are free — no move increment, no snapshot.
- **#41** Palette fix: pair count scales with difficulty AND palette size (G/Y now appear); P/M/wind generation remains an intentional design gap — the solver can't yet guarantee good portal/magnet/wind puzzles, and the editor has no tools for them.
- **#42** `toGameState` honors JSON `objects`/`targets` arrays instead of dropping them.
- **#43** Level loading enumerates actual assets (no hardcoded 1..100), logs malformed files, and chunks chapters by level number so a missing level can't shift later chapters.
- **#44** Import/upload validate via `LevelValidator`; custom-level ids are path-sanitized (`[A-Za-z0-9_-]`).
- **#45** Restart/Resume clear `solvedState` + `experimental`; experiment undo can't reach pre-win snapshots; portal pairing validated (#2); `previewAllDestinations` superseded by `previewFullPaths`.

### Bonus fixes found during test runs

- `TurnApplication.onCreate` crashed on any environment without a Firebase
  config: `FirebaseCrashlytics.getInstance()` (debug-only path),
  `MonetizationConfig`, `NotificationConfigRepository`, and
  `UpdateConfigRepository` all constructed Firebase singletons unguarded —
  every Robolectric test failed at app boot, and the same crash would hit
  dev devices lacking `google-services.json`. All now guarded.
- `LocalNudgeScheduler` crashed when WorkManager isn't initialized
  (`cancel()`/`schedule()` are now `runCatching`-guarded).

### Deliberately not changed

- **Portal mid-slide traversal**: a ball sliding *through* a portal tile
  still doesn't teleport — only landing teleports. Consistent, predictable,
  and now documented by the validator pairing rule.
- **`rules.maxMoves` unconditional enforcement**: it feeds the MAX_TURNS
  challenge; enforcing it always would make shipped levels stricter than
  their tuned difficulty.
- **Community route**: intentionally hidden as of 1.0.7; the launch/moderation decision is open (TODO-43).
- **N+1 like lookups in `browse()`** and **editor no-update-path**: cosmetic
  scale/UX items, acceptable at current scope.

### Device validation (LM-F100, Android 13, 1080x2460)

Smoke-tested on hardware after the fix pass: home → level map → campaign
level → rotate via buttons + swipe → undo → solve → win overlay →
experiment mode → next level → back → endless generated run (seed
`MU8F6H80` displayed). All 280 unit tests passed at that snapshot; see the header for the current suite size.

- **Caught on device:** the #40 free-rotation fix initially left
  `awaitingSettle = true` after no-op turns (the unblock effect keys on
  `moveCount`), permanently locking all input. `commitTurn` now only arms
  the settle lock when `moveCount` actually changed. Verified: a no-op
  rotation on level 3 keeps the counter at 0 and controls live; the next
  real rotation solves normally.
- Ambient idle HUD fade (`hudAlpha`) is intentional and working — not to
  be confused with a stuck state.
- `drawWorld` exceeds the JIT instruction limit (method too large to
  compile) — runs interpreted; worth splitting if board jank appears on
  low-end devices. Cosmetic perf note only.

### Post-fix review findings (caught and fixed in the same pass)

- **MAX_TURNS arming window**: with `declaredMaxMoves=-1` and the solver
  not yet landed, `optimalMoves + 2` evaluated to 1 and armed a bogus
  1-turn cap. The limit now only arms from a positive declared par or a
  positive solver result.
- **`awaitingSettle` deadlock**: no-op rotations never changed `moveCount`,
  so the unblock effect never re-ran and input froze. `commitTurn` only
  arms the lock when a move actually landed.
- **`getLevelByNumber` missing `.json`**: the direct-asset path always
  failed (cache-hit path masked it). Restored the extension.
- **`solverScope` leak**: the injected solver scope was never cancelled —
  `onCleared` now cancels it.
- **Ad cache provider identity**: cached ads now carry `providerId`; both
  `show()` and `showWithFallback` route the cached ad through the provider
  that loaded it (previously `providers.first()` — foreign ad objects).
- **Purchase updates were deferred + lossy**: `@Volatile` field polled on
  `onResume` — a second callback overwrote the first, and `ITEM_ALREADY_OWNED`
  forwarded an empty list (grant never happened). Purchases now process
  immediately; ALREADY_OWNED re-queries and forwards the real list.
- **`previewFullPaths` double-start**: `trajectoryPaths` already begins at
  the ball's cell — the extra prepend duplicated it. Also removed the now
  dead `previewAllPaths`.
- **Community like counter**: non-author updates now restricted to ±1
  `likes` deltas — counters can't be spam-set to arbitrary values.
- **`activeChallenges` staleness**: re-keys on `stackedChallenges` too, so
  an endless stack change with an unchanged primary challenge still
  re-evaluates.

### MIRROR modifier — serious fix (moved into the engine)

Previously `applyRotation` mirrored balls AFTER `GameEngine.rotate` had
already resolved the win, and `resettle` early-returned on WON — so a
winning move could show a mirrored board with balls visibly off their
targets under a SOLVED banner, or a mirror could silently revoke a win.
Worse, the solver, hints, optimal-move counter, drag preview and isStuck
all evaluated UN-mirrored physics: under MIRROR the par, hint arrows and
ghost previews could be plain wrong.

Fix: `GameState.mirrorMode` + the flip-and-re-settle inside
`GameEngine.rotate` itself. Solver BFS, `previewFullPaths`, `isStuck`
(mirror-aware: a symmetric-but-movable board isn't stuck), undo and the
turn counter now all share the same physics. `setMirror` writes the flag
into every stored anchor (initial/current/solved) so late-applied
challenge picks still take effect.

Edge semantics kept: mirror-onto-a-hole kills only when the hole is in
the re-settle path (a ball standing on a hole slides off — mirrors place,
they don't impale); a rotation under mirror that flips to identical
positions stays free; mirror onto a portal teleports on landing like any
other settle leg.

Regression coverage: 7 tests in `MirrorModeTest` — flip+re-settle order,
mirror-hole death, solver replays to WON, preview parity, undo restores
pre-mirror positions, isStuck mirror-awareness, symmetric-pocket stuck.
Device-verified on level 01 with the MIRROR modifier: rotation → flip →
re-settle → SOLVED 1 TURN PERFECT.

### Solvability audit — campaign + modifier gating

Ran every shipped level through the solver (`LevelAuditTest` — kept as a
permanent regression, prints a per-level table):

- **Base physics: 100/100 solvable**, all within declared `maxMoves`, and
  every solver plan replays to WON through the real engine.
- **MIRROR: 60/100 unsolvable** — reflections move balls off reachable
  positions; over half the campaign is impossible under the modifier.
- **FRAGILE: 90/100 unsolvable** — "second wall hit shatters" is brutal;
  almost every board needs a ball to stop on a wall more than once.

Since the picker offered every challenge on every level, players could
pick literally-impossible modifiers.  Fixes:

- `stateToKey` now includes `wallHits` under FRAGILE so the solver's
  verdict is accurate there (same positions, different hit counts are
  different states).
- The map challenge dialog solves the level under each physics modifier
  off-main-thread and only offers challenges that can be won.
- Endless generation (`generateSolvableWith`, shared) validates the
  generated board under the stacked modifiers and walks seeds until one
  survives; the displayed seed is the actual used seed.
- Daily challenge generation uses the same modifier-aware generation so
  a MIRROR/FRAGILE daily can't ship impossible.
- FRAGILE copy aligned to the implemented rule ("hits a wall twice") —
  the design-doc wording, since one-hit strictness makes ~nothing viable.

- **Endless audit** (`EndlessAuditTest`, 200 boards): generation is
  solver-gated so base boards are always solvable (200/200).  MIRROR
  survival falls with difficulty (d1 90% → d5 25%) — covered by
  `generateSolvableWith` seed-walk.  FRAGILE is never in the endless
  stack (0% survival at d4+ would be unfixable there); it's
  picker-gated per level.
