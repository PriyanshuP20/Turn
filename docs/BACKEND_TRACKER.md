# TURN — Backend Feature Tracker

Features from the PRD that need a backend. Everything below is **not yet
built**; the app currently works fully offline with local equivalents.
Each section lists what exists today, what to build, a recommended stack,
and the exact integration points in this codebase.

Recommended stack for all of it: **Firebase** (Auth + Firestore + Cloud
Functions + FCM) — fastest path for a solo Android dev. Alternatives noted
where relevant.

---

## 1. Daily Puzzle — Global Leaderboard

| | |
|---|---|
| PRD ref | §16 Leaderboards, §2 Daily Puzzle |
| Status | ❌ Not built (local-only today) |
| Effort | ~2–3 days with Firebase |

**Exists today:** `DailyRepository` stores per-day results locally
(`daily_<epochDay>_done/_moves/_stars`), streak logic, 7-day history strip
on `DailyScreen`. Puzzle is deterministic from the date — same for every
player, no server needed to generate it.

**To build:**
- Firestore collection `daily_scores`:
  `{ epochDay, userId, displayName, moves, stars, createdAt }`
- Write on daily win (in `GameScreen` win handler, `GameMode.DAILY` branch)
- Read: top 20 by `moves` ascending for today's `epochDay`
- Leaderboard UI: new tab/section on `DailyScreen` under the history strip
- Auth: Firebase Anonymous auth → upgrade to Google/Play Games later

**Code touchpoints:**
- New `data/leaderboard/LeaderboardRepository.kt`
- `GameScreen.kt` — `GameMode.DAILY` win branch: post score
- `DailyScreen.kt` — leaderboard list below history strip

---

## 2. Cloud Save / Progress Sync

| | |
|---|---|
| PRD ref | §27 Cloud Save — Later |
| Status | ❌ Not built |
| Effort | ~3–4 days |

**Exists today:** All progress in local DataStores:
`turn_progress` (levels/stars/replays), `turn_stats`, `turn_daily`,
`turn_achievements`, `turn_settings`, `turn_secrets`, `turn_endless`.

**To build:**
- Serialize each DataStore to one Firestore doc per store:
  `users/{uid}/stores/{storeName}` — key/value map is already JSON-safe
- Upload on app background; download+merge on fresh install / login
- Merge policy: per-level keep best (stars max, moves min) — mirrors
  `saveLevelResult` logic; settings: latest-write-wins by timestamp

**Code touchpoints:**
- New `data/sync/CloudSyncRepository.kt`
- `TurnApplication.kt` — trigger sync on `onStop` (use
  `DefaultLifecycleObserver`) and after login
- Conflict resolution helper must reuse the same "keep best" rules as
  `ProgressRepository.saveLevelResult`

---

## 3. Community Levels (server-hosted sharing)

| | |
|---|---|
| PRD ref | §15 Community Levels, §14 Level Creator |
| Status | ⚠️ Partial — local-only today |
| Effort | ~1 week |

**Exists today:** Full level creator (`EditorScreen`), local storage
(`CustomLevelRepository`, files dir JSON), **text export/import** — levels
already travel between players via share codes. Playing custom levels
works end-to-end.

**To build:**
- Firestore collection `community_levels`:
  `{ levelId, authorId, authorName, name, tiles[], rows, columns,
     optimalMoves, difficulty, createdAt, plays, likes }`
- `optimalMoves` computed client-side by `LevelValidator` before upload
  (server re-validates in a Cloud Function to prevent tampering)
- Cloud Functions: `uploadLevel` (validate + dedupe), `incrementPlays`,
  `likeLevel`
- Browse UI: tabs 🔥 Trending / ⭐ Best / 🆕 New / 🎯 Hardest (PRD §15) —
  all are simple Firestore queries (orderBy plays / likes / createdAt /
  optimalMoves desc)
- Feed levels reuse `PendingGame.level` + `GameMode.CUSTOM` path unchanged

**Code touchpoints:**
- `CustomLevelsScreen.kt` — add "BROWSE ONLINE" section
- New `data/community/CommunityRepository.kt`
- `GameScreen.kt` — `GameMode.CUSTOM` win branch: increment plays

---

## 4. Level Ratings + Featured Levels

| | |
|---|---|
| PRD ref | §30 Roadmap Phase 4 |
| Status | ❌ Not built |
| Effort | ~2 days (after #3) |

**To build:**
- `community_levels/{id}/ratings/{userId}: { stars: 1–5 }`
- Cloud Function maintains `avgRating`, `ratingCount` on the level doc
- Featured: `featured_levels` collection managed manually via Firebase
  console (curate weekly — PRD's "featured levels")
- UI: star row on the level card in `CustomLevelsScreen` browse tab

---

## 5. Push Notification — Daily Reminder

| | |
|---|---|
| PRD ref | §28 Notifications — Be Careful |
| Status | ❌ Not built (deliberately) |
| Effort | ~1 day |

**PRD constraint: ONE respectful notification only.** No streak-guilt,
no "come back" spam.

**To build:**
- FCM topic `daily_puzzle`
- Cloud Function scheduled ~local-evening (or client-scheduled
  `WorkManager` fallback): "🧩 Today's TURN puzzle is ready."
- Settings toggle "Daily reminder" (new key in `SettingsRepository`,
  default OFF) — subscribes/unsubscribes the FCM topic
- Deep link: notification opens `Routes.DAILY` directly

**Code touchpoints:**
- `SettingsRepository.kt` — `dailyReminder` flow + setter
- `SettingsScreen.kt` — toggle under FEEDBACK
- New `notification/DailyReminderWorker.kt` (WorkManager, no Firebase
  dependency needed for the local-schedule variant)

---

## 6. Accounts / Play Games Sign-In

| | |
|---|---|
| PRD ref | §27 |
| Status | ❌ Not built |
| Effort | ~1–2 days |

Prerequisite for #1, #2, #3 identity. Recommended: Play Games Services v2
(sign-in + saved games) OR Firebase Anonymous → Google link. Anonymous-first
keeps the zero-friction start; prompt sign-in only when the player finishes
their first daily puzzle (value before ask).

---

## Deliberately NOT planned (PRD §29)

Coins, gems, energy, lives, loot boxes, battle pass, forced ads, login
walls, PvP. Do not add these.

---

## Suggested build order

1. **#5 Notifications** (1 day, zero backend — WorkManager only)
2. **#1 Daily leaderboard** (highest retention value, small scope)
3. **#6 Sign-in** (Anonymous-first)
4. **#2 Cloud save**
5. **#3 Community levels** → **#4 Ratings** (biggest scope, do last)

---

## PRD Tab 2 — Deferred Experimental Mechanics

Implemented already from that tab: What If? mode, Time-Rewind, ghost
solution, Solution Cinema, Puzzle Seeds (+ seed entry), Sandbox/LAB,
Automatic Difficulty Rating, Puzzle DNA, Thinking Style, Mirror / Hidden
Walls / Fog / Memory challenge modifiers, orientation Doors, unlockable
world themes, Puzzle Photography, challenge share.

**Deferred — each is a physics-engine overhaul** (PhysicsEngine.kt +
LevelParser + PuzzleBoard rendering + solver state key). Roughly 1–2 weeks
each to do well:

| Idea | PRD ref | Note |
|---|---|---|
| Reverse Mode | #11 | Needs inverse-physics solver |
| Frozen Objects | #13 | New object type in engine + solver key |
| Magnetic Balls | #14 | Pairwise forces break the uniform-gravity model |
| Portals | #15 | Teleport rules + orientation semantics |
| Magnets | #16 | Same as magnetic balls |
| Wind | #17 | Per-cell directional force |
| Liquid | #18 | Cellular-automation fluid — biggest overhaul |
| Fire | #19 | Spread simulation + time pressure |
| Ice / Friction | #20–21 | Requires friction model (balls currently roll to walls) |
| Time-Dependent Gravity | #22 | Ticks conflict with the deterministic engine |
| Gravity Zones | #23 | Per-region gravity vectors |
| Gravity Well / Orbitals | #24–25 | Point attractors + orbital integration |
| Breakable Walls / Momentum / Bounce | #26–28 | Momentum model |
| Ball Relationships | #29 | Per-ball physics profiles |
| Moving Walls | #32 | Board mutation semantics + solver support |
| Lock & Key / Numbered Rotation | #33–34 | State-carrying tiles |
| Deception Levels | #41 | Conflicts with the fair-play design pillar |
| Daily Global Puzzle | #48 | Backend — see Daily Leaderboard above |
| Personal Best Ghost | #49 | Partially covered by Watch Replay |
| Dynamic App Icon | #44 | Native Android work, no backend |

If adding any of these, keep the PRD's north star: *"I rotate a tiny
physical world and predict what happens"* — every mechanic must stay
deterministic and solver-friendly.
