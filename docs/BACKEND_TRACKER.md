# TURN — Backend Feature Tracker

Features from the PRD that need a backend. This document is the original
planning snapshot: the "Exists today" / "To build" text below describes the
pre-integration state and some status rows are stale.

> **Current status (1.0.7, November 2026):** Anonymous + Google Auth,
> Firestore cloud sync, leaderboard and community repositories, and the
> Firestore rules/indexes are implemented in the app (see §7 and the checked-in
> `firestore.rules` / `firestore.indexes.json`). The app remains fully usable
> offline. Portals, magnets, wind and ice are already implemented physics
> tiles. What is **not** done is external: publishing the rules/indexes and
> Remote Config template, App Check, Cloud Functions for server-side purchase
> verification, and Play Console listing/Data safety. See
> `docs/EXTERNAL_ACTION_RUNBOOK.md` for the exact steps.

> **Doc review 2026-11-29:** this status block is still accurate. The app-side
> repositories/rules are present; the remaining work is external (rules/index
> publish, App Check, Cloud Functions, Play Console/Data safety, network
> verification). See `docs/2026-11-29-todo.md` for the collected open items.

Recommended stack for all of it: **Firebase** (Auth + Firestore + Cloud
Functions + FCM) — fastest path for a solo Android dev. Alternatives noted
where relevant.

---

## 1. Daily Puzzle — Global Leaderboard

| | |
|---|---|
| PRD ref | §16 Leaderboards, §2 Daily Puzzle |
| Status | 🟡 Code complete (leaderboard repository + rules) — rules/index deployment external |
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
| Status | 🟡 Code complete (§7 C–D) — external rule/index publish + network verification pending |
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
| Status | 🟡 Code complete (CommunityRepository + rules) — external publish + moderation pending |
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
| Status | 🟡 Code complete (ratings flow + rules) — external publish pending |
| Effort | ~2 days (after #3) |

**Implemented:** `community_levels/{id}/ratings/{userId}: { stars: 1–5 }` with server-side aggregate rules.
- Cloud Function maintains `avgRating`, `ratingCount` on the level doc
- Featured: `featured_levels` collection managed manually via Firebase
  console (curate weekly — PRD's "featured levels")
- UI: star row on the level card in `CustomLevelsScreen` browse tab

---

## 5. Push Notification — Daily Reminder

| | |
|---|---|
| PRD ref | §28 Notifications — Be Careful |
| Status | ✅ Local WorkManager nudges implemented; FCM push deliberately not built |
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
| Status | 🟡 Code complete (§7 B) — external App Check / sign-in verification pending |
| Effort | ~1–2 days |

Prerequisite for #1, #2, #3 identity. Recommended: Play Games Services v2
(sign-in + saved games) OR Firebase Anonymous → Google link. Anonymous-first
keeps the zero-friction start; prompt sign-in only when the player finishes
their first daily puzzle (value before ask).

---

## 7. Implementation Plan — Google Sign-In + Cloud Save (ACTIVE)

Concrete phased checklist for #6 + #2, tracking the actual integration.
**Decision:** Credential Manager Google Sign-In → Firebase Auth, linked to
an anonymous account, with Firestore as the sync store. (Play Games
Services saved-games was the alternative, but #1 leaderboard already needs
Firestore — one backend, one identity system.) Anonymous-first: the game
is fully playable signed-out; sign-in is offered only after the player has
something worth keeping (PRD §29: no login walls).

> **Status (Aug 29):** Phases B–D are **implemented, unit-tested and
> device-verified** with a placeholder `app/google-services.json` — the app
> builds and runs fully offline-first, all Firebase calls degrade cleanly.
> **Backlog / remaining:** Phase A console setup (create the Firebase
> project, register `com.littlebridge.turn` + the two fingerprint pairs,
> enable Anonymous + Google providers, create Firestore, replace the
> placeholder JSON) — then re-run the Phase D device matrix against the
> live backend. ~15 min of console work; no further code changes needed.

### Phase A — Firebase project (console + gradle, no app code) `S`

- [ ] **A.1 — Create Firebase project + Android app** `S`
  - applicationId `com.littlebridge.turn`; download `google-services.json`
    → `app/`. Commit it (not a secret; safe for this repo).
- [ ] **A.2 — Register signing keys** `S`
  - Add debug (`~/.android/debug.keystore`, SHA-1 + SHA-256) and release
    (`keystore.properties`) fingerprints in Firebase → enables the Google
    OAuth client. Re-add after any keystore rotation.
  - ✅ Fingerprints already extracted (debug `BF:67:FB:C0:…:08`, release
    `C5:28:2A:61:…:FA`) — paste both pairs into Project Settings → Your
    apps → Add fingerprint.
- [ ] **A.3 — Enable console services** `S`
  - Auth: Google provider + Anonymous provider.
  - Firestore: create DB (production mode), region `europe-west` or us-central.
  - Deploy security rules (Phase C task C.5 before shipping).
- [ ] **A.4 — Gradle wiring** `S`
  - Root: `com.google.gms.google-services` plugin (pin version).
  - App module: apply plugin + deps —
    `firebase-auth`, `firebase-firestore`, `androidx.credentials:credentials`,
    `credentials-play-services-auth`,
    `com.google.android.libraries.identity.googleid:googleid`.
  - ⚠️ The plugin fails the build when `google-services.json` is missing —
    CI (task 4.7) needs the file present or a guard (`if (file(...).exists())`).

### Phase B — Sign-in (anonymous-first, upgrade to Google) `M`

- [ ] **B.1 — `data/auth/AuthRepository.kt`** `M`
  - Exposes `StateFlow<AuthState>`: `SignedOut` / `Anonymous(uid)` /
    `Google(uid, displayName)`; all consumers read this, never FirebaseAuth.
  - `signInAnonymously()` — best-effort on app start (offline-safe, silent
    failure is fine; local play never depends on it).
  - `signInWithGoogle(activityContext)` — Credential Manager
    `GetCredentialRequest(GoogleIdOption...)`; on success
    `linkWithCredential` to the current anonymous user → **all progress
    made before signing in survives** (the critical bit). If the Google
    account already has cloud data and local is empty → restore path (C.3).
  - `signOut()` — clears Firebase session; local data is kept on device.
- [ ] **B.2 — App wiring** `S`
  - `TurnApplication`/`MainActivity`: kick off anonymous sign-in at launch.
  - Pass `authState` down ( CompositionLocal or via `turnApp` singleton,
    matching how `settingsRepository` reaches screens today).
- [ ] **B.3 — Settings ACCOUNT section** `M`
  - Status row: "Playing as guest" / Google account name.
  - Guest → "SAVE PROGRESS WITH GOOGLE" button (same flow as B.1).
  - Signed-in → "Signed in as X" + "Sign out".
  - Show sync status line (last synced / error) from C.4.
- [ ] **B.4 — Value-before-ask prompt** `S`
  - One-time dialog after the first daily win (or 5 campaign levels):
    "Keep this progress on any device?" → launches Google sign-in.
  - Shown once per install, dismiss = never nag (store flag in settings).
  - PRD guard: never blocks play; skip entirely when already signed in.

### Phase C — Cloud save / load `L`

- [ ] **C.1 — `data/sync/CloudSyncRepository.kt` (upload)** `M`
  - Serialize the 7 syncable DataStores (`turn_progress`, `turn_stats`,
    `turn_daily`, `turn_achievements`, `turn_settings`, `turn_secrets`,
    `turn_endless`) to `users/{uid}/stores/{store}` docs — one key/value
    map per store (Preferences values are primitives; tag types by key
    suffix or store a parallel type map).
  - Exclude `turn_pending` (ephemeral) and `turn_analytics` (device-local).
  - Trigger points: `DefaultLifecycleObserver.onStop` in `TurnApplication`
    (tracker #2 spec), after every `saveLevelResult`/daily win (debounced
    ≤1 write / 30s), and right after Google link (B.1).
- [ ] **C.2 — Merge engine (pure Kotlin, unit-testable)** `M`
  - Per-store rules mirroring local writers exactly:
    - `turn_progress`: per-level `completed` OR, `stars` max, `bestMoves`
      min — must reuse the `saveLevelResult` keep-best semantics
      (ProgressRepository.kt:118); skip tokens max.
    - `turn_daily`: per-epochDay stars max / moves min; streak max;
      history union.
    - `turn_stats`: monotonic counters max.
    - `turn_achievements`, `turn_secrets`: unlocked booleans OR-wins.
    - `turn_endless`: best-run fields max, current-run latest-wins.
    - `turn_settings`: latest-write-wins by per-store `updatedAt`.
  - Result: "download = local merged with cloud, never loses bests" — a
    restore must never downgrade a 3★ to a 2★.
- [ ] **C.3 — Download + merge path** `M`
  - On Google link when cloud doc exists: fetch all stores → run merge
    engine → write merged result locally → push merged snapshot back.
  - Manual "Restore from cloud" row in Settings ACCOUNT as escape hatch.
- [ ] **C.4 — Sync state + hygiene** `S`
  - `SyncStatus` flow (idle/syncing/synced/error + lastSyncedAt) for the
    Settings row; exponential backoff on failure; skip writes when
    snapshot hash unchanged.
- [ ] **C.5 — Firestore security rules** `S`
  - `users/{uid}`: read/write only `request.auth.uid == uid`; deny all
    else. Deploy via console or Firebase CLI; add a `firestore.rules`
    file to the repo.

### Phase D — Verification `M`

- [ ] **D.1 — Unit tests** `M`
  - Merge engine: keep-best (stars max / moves min) mirrors
    `saveLevelResult`; OR-merge; latest-wins; empty-cloud restore;
    empty-local full restore.
- [ ] **D.2 — Device matrix** `M`
  - Guest plays 3 levels → sign in with Google → progress survives (link).
  - Fresh install → sign in → progress restored (cloud → local).
  - Two devices, same account, divergent progress → converges keep-best.
  - Airplane mode: game + local saves work; sync retries on reconnect.
  - Sign out → local data intact; sign back in → merges, no duplicates.
- [ ] **D.3 — Docs** `S`
  - Flip #6 + #2 statuses here; tick IMPROVEMENT_TASKS 5.4 + 5.6.

**Total estimate: ~4–5 days** (A ½ · B 1½ · C 2–3 · D 1).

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
| ~~Portals~~ | #15 | ✅ Implemented (paired teleport inside `PhysicsEngine`, validator enforces pairs) |
| ~~Magnets~~ | #16 | ✅ Implemented as pre-gravity tile pull (`M`) |
| ~~Wind~~ | #17 | ✅ Implemented as directional tiles (`^ v < >`) |
| Liquid | #18 | Cellular-automation fluid — biggest overhaul |
| Fire | #19 | Spread simulation + time pressure |
| ~~Ice~~ | #20 | ✅ Ice tiles (`I`) turn the slide 90°; full friction model still deferred |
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
