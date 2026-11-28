# TURN — Full Audit Remediation Design

- **Status:** APPROVED by user on 2026-11-28, including the Kotlin 2.4.21 / coroutines / Robolectric / benchmark toolchain upgrade
- **Date:** 2026-11-28
- **Branch:** `development/1.0.7` (currently pushed at `ba91f3a`); all new work is local until explicitly pushed
- **Trigger:** full-codebase audit produced 36 deduplicated issues (8 P0, ~15 P1, ~13 P2)

## Intent and why

The release-readiness work made the five local gates green and the device smoke test passed, but the broader audit found correctness, privacy, entitlement, cloud-sync, accessibility, performance-measurement and test-coverage defects that those gates do not catch. The user wants every locally fixable issue repaired and the result verified on the connected Android device. Anything requiring Play Console, Firebase Console, Cloud Functions/App Check deployment or a backend with Play Developer API credentials must be converted into a precise runbook rather than silently left open.

## Goals

1. Fix all repo-local P0 defects: published Remote Config values ignored on returning launches; consent rejection not honored; false "no ads/no tracking" claims in checked-in web assets; client-side-only premium entitlement; catch-all Google-link fallback that can orphan progress; cloud restore marked complete without awaiting; client-authored Firestore scores/counters; Kotlin plugin CVE.
2. Fix the repo-local P1/P2 defects across engine, sync, i18n, accessibility, performance, tests, dependencies and documentation.
3. Add automated coverage for the previously untested high-risk boundaries: billing/purchase mapping, auth linking, Firestore rules, repository persistence, notification worker behavior, and Remote Config parity for all 93 template keys.
4. Produce `docs/EXTERNAL_ACTION_RUNBOOK.md` with exact steps for the five non-local items.
5. Rebuild, install on the discovered physical device, and verify the changed behavior with screenshots plus logcat evidence.

## Non-goals (need explicit approval/access)

- Play Store listing text and Data-safety declaration edits (Play Console).
- Publishing Remote Config template or deploying Firestore rules/indexes (Firebase Console/CLI).
- Building/deploying Cloud Functions, enabling App Check, or implementing server-side purchase verification with Play Developer API credentials.
- Enabling the GitHub Actions workflow via API (YAML triggers are already broadened locally).
- Push, merge, tag, PR, release-branch cut, or any remote write.
- New product features or rewriting published release history.

## Constraints

- Approval policy: local source/test/doc edits and non-destructive Gradle checks are allowed; external/account actions and dependency changes with material maintenance risk require explicit approval. The user selected local-first approach A, which includes the Kotlin toolchain upgrade as part of "fix everything"; this design calls it out again for sign-off.
- No stubs/fake data in production paths; no disabled tests, suppressions, `ignoreFailures`, or raised thresholds to make gates pass.
- Preserve behavior except for explicitly documented bug fixes.
- Locale contract remains `en`, `es`, `de`; locale parity must be enforced beyond XML files.
- Device id must be discovered at runtime (`adb devices -l` or Maestro `list_devices`) and passed explicitly; never hardcode a serial.
- UI verification artifacts go under `build/ui-verification/<screen>/<run-id>/` (git-ignored).

## Approaches considered

- **A — Local-first (chosen):** fix everything reachable in the repository, add tests, write the external runbook, then device-verify. Trade-off: five external items stay open until the user acts, but no unauthorized account/deployment action occurs.
- **B — Local + external attempts:** additionally use available tools/CLI to enable CI, deploy rules and publish Remote Config. Rejected for now because each is an external side effect needing per-action approval, and Play Console/backend work is impossible from here anyway.
- **C — P0 only:** faster to a safe release but does not satisfy "fix everything".

## Builder-check decisions (my calls unless marked "user")

- **Scope:** Appendix A is the authoritative 36-issue register. "Fix everything" means every locally fixable item in it; the five external items become runbook entries.
- **Premium offline behavior (P0-4):** keep cached premium for a bounded 24h grace after the last successful verification so paying users are not revoked offline; clear it after that; a fresh purchase grants provisional access immediately while verification runs in the background, and a definitive invalid result revokes it immediately. Never grant on an invalid token.
- **Consent fail-closed (P0-2):** when UMP cannot initialize, suppress ads entirely — no region heuristic, no `npa=1` fallback — because no reliable region signal exists without UMP. Cost: ad revenue is lost until UMP works, which is the safe direction.
- **Reset semantics (W2):** one global per-user `resetEpoch` in the progress store, incremented on reset; every synced snapshot carries it and restore discards lower epochs. Consumables (`skip_tokens`, coins) are excluded from max-wins merging and instead take the higher epoch's value. Cost: a stale device cannot resurrect progress, but concurrent resets from two devices pick the higher epoch.
- **Firestore rule/client split (P0-7):** keep client writes but enforce safe invariants in rules — like increments require the matching like doc, unlike requires its removal in the same transaction, ratings are 0–5 via `increment(sum/count)` with a client transaction, leaderboard `submittedAt` uses `FieldValue.serverTimestamp()` pinned to `request.time`. Trusted replay validation and aggregate Cloud Functions stay in the external runbook.
- **Account linking (P0-5):** on the legitimate `ERROR_CREDENTIAL_ALREADY_IN_USE` case, migrate the guest's local stores to the existing account before switching UID; if migration fails, return Error rather than silently switching.
- **Device-local settings (W2):** exclude `cloud_synced_uid`, `sign_in_prompt_shown`, `rotate_hint_seen` from sync; keep sound, haptics, theme, character, left-handed, reduced motion, high contrast and daily reminders as roamable settings with latest-write-wins. Values already in Firestore are left untouched rather than deleted.
- **Coin ledger migration (W2):** when the per-`(levelId, coinPosition)` ledger is first created, seed it from already-completed levels so existing lifetime coins are neither re-credited nor lost; uncompleted levels remain eligible.
- **Translations (W2):** I author the de/es strings for newly extracted literals and flag them for native-speaker review in the final report rather than blocking on assets.
- **User decision still needed:** whether the Kotlin plugin/toolchain upgrade to 2.4.21 (plus coroutines/Robolectric/benchmark alignment) is approved in this round. If not, that item moves to the runbook and device verification proceeds on the current toolchain.

## Design details — workstreams

### W1 — P0 correctness, privacy and toolchain

1. **Published Remote Config values:** in `AdRemoteConfig.kt`, call `parseAdConfig(FirebaseAdConfigSource(rc))` after a successful `fetchAndActivate()` regardless of the `activated` boolean, and add a test proving a non-activated fetch still applies active values.
2. **Consent:** consume `AdConsentManager.canRequestPersonalizedAds` in `AdsManager`/`AdEligibilityChecker`; attach non-personalized extras (`npa=1`) for banner, interstitial, rewarded and app-open `AdRequest`s in `AdMobProvider`/`AdsBanner`; apply `tag_for_child_directed_treatment`/`tag_for_under_age_of_consent` from Remote Config; fail closed when UMP is unavailable in consent regions. Add tests for denied consent and UMP failure.
3. **Privacy claims:** rewrite `landing-page.html`, `website/public/index.html` and `privacy-policy.html` so one accurate claim set discloses ads, analytics, Crashlytics and identifiers, and remove the internal contradiction about non-personalized ads. Play listing itself goes to the runbook.
4. **Premium:** in `EntitlementManager.handleNewPurchase()`, run the existing validity check before granting; clear cached entitlement when validation is unavailable/fails; add `dataExtractionRules`/`fullBackupContent` excluding the entitlement DataStore from backup. Server-side verification remains in the runbook.
5. **Auth linking:** in `AuthRepository.kt`, fall back to plain sign-in only on `ERROR_CREDENTIAL_ALREADY_IN_USE`; all other failures return `Error`. Add a test for a transient link error preserving the guest UID.
6. **Cloud restore:** in `CloudSyncRepository.kt`, await `restoreFromCloud()` and set `cloudSyncedUid` only on success; add bounded retry/backoff on reconnect. Serialize sync operations with a `Mutex` keyed by uid.
7. **Firestore rules/data:** lock community-level `create` to safe defaults (`likes=0`, `difficulty=0`, bounded name, `uploadedAt == request.time`), require the matching like doc for counter updates, validate ratings 0–5, pin leaderboard `submittedAt == request.time`, and correct `firestore.indexes.json` to target the `scores` subcollection actually queried. Add rules-unit tests; emulator execution documented in the runbook if the CLI/emulator is unavailable locally.
8. **Toolchain:** upgrade Kotlin plugins from `2.0.21` to `2.4.21` (verified compatible with AGP 8.13.2/Gradle 8.13); align coroutines artifacts to one version; align CI JDK with the Gradle daemon (21); upgrade Robolectric to a version supporting API 36; align benchmark SDK 36; remove unused declarations; pin GitHub Actions to SHAs and add workflow permissions. Re-run every gate after the upgrade.

### W2 — P1 engine, sync, i18n, accessibility, performance

- **Engine:** preserve `FAILED` status and `wallHits` in `GameEngine.rotate()` before the objects-equality shortcut so FRAGILE works; replace hard-coded `/5` in `HomeUiState.kt` and `GameScreen.kt` Milo beats with `SettingsRepository.LEVELS_PER_WORLD`; add tests at levels 1, 10, 11, 61.
- **Sync integrity:** validate/drop malformed cloud entries in `MergeEngine`/`SyncEntryPrefs`; key the dedupe cache by `uid → store → canonical fingerprint`; persist hashes; serialize restore/push; add a `resetEpoch`/tombstone so reset and consumables are not resurrected; exclude device-local keys from sync. Tests for malformed entries, reset, and uid change.
- **Progress:** persist `GameSnapshot` (rotation, move history, collected coins) in `PendingGameStore` and restore it; credit coins once per `(levelId, coinPosition)` in `GameViewModel/ProgressRepository`; add tests.
- **i18n:** move hardcoded game hints, tutorials, dialogs, TalkBack descriptions, community/characters/achievements literals into `values/strings.xml` with exact `de`/`es` translations; extend `StringResourceParityTest` to scan composable sources for new literals.
- **Accessibility:** add semantics/content descriptions and 48dp targets to icon-only back buttons, level-map nodes, HintButton, and difficulty dots; trap TalkBack behind the force-update overlay; fix small-text contrast; add a Compose accessibility test where practical.
- **Performance measurement:** wire `FrameTimeMonitor` into a debug/QA entry point; configure a real Macrobenchmark module (benchmark build type, `profileable`, BaselineProfile plugin, packaged `baseline-prof.txt`) and generate it on the device; replace the docs' unmeasured 20–30% claim with measured results or mark it unmeasured.
- **Hot paths:** cache static brush/path layers in `PuzzleBoard`/`CharacterRenderer`; build the star bitmap off-main and skip it when unused; move share-image render/PNG work off-main; defer cold-start initialization; use one Remote Config owner/fetch; call `adsManager.preload()`; use `KEEP` for unchanged nudge work; reduce background sync writes; replace 500ms/idle and 1s tickers with derived-state emissions; fix stale `HomeBoard` effect key; remove duplicate haptics; apply tablet layout helpers.

### W3 — Test coverage and documentation

- Add tests for `BillingResultHandler`/`PurchaseProcessor`/`EntitlementManager`, `AuthRepository`, Firestore rules, `ProgressRepository`/`DailyRepository`, `UpdateManager`, `CloudSyncRepository`, `AdsManager` consent/timeout, `LocalNudgeWorker.doWork()` scheduling, navigation/process-death restore, and all 93 Remote Config keys.
- Remove `Thread.sleep` from `AdCacheTest`/`AdSessionTrackerTest`; replace probabilistic assertion with seeded randomness; assert notification content, not just count.
- Add one instrumented `androidTest` smoke (notification posted after permission grant) with required dependencies.
- Correct stale claims in `docs/KNOWN_ISSUES.md`, `docs/ADS_SPEC_PLAN.md`, `docs/BACKEND_TRACKER.md`, `docs/IMPROVEMENT_TASKS.md`, `docs/STAGED_ROLLOUT.md`, entitlement stub comment, and tick the previous plan checkboxes.
- Write `docs/EXTERNAL_ACTION_RUNBOOK.md` covering Play listing/Data safety, Firebase Remote Config publish, Firestore rule/index deployment, Cloud Functions + App Check + server-side purchase verification, and GitHub workflow enablement.

## Verification plan

1. Full gates after each workstream: `./gradlew :app:ktlintCheck :app:detekt assembleDebug testDebugUnitTest :app:lintRelease --no-daemon`, with JDK 21 and Android SDK env exported.
2. New targeted tests for every fixed defect; confirm RED→GREEN for regressions where practical.
3. `./gradlew :app:assembleRelease` remains expected to fail at signing without `keystore.properties`; report as environmental, do not alter signing config.
4. Device: discover id with `adb devices -l`, install the freshly built debug APK with `adb -s <id> install -r`, launch with explicit id, and verify: home launch, de/es journey strings, level rotation, notification permission deny/grant path, ad test banners, share flow, and force-update/language settings. Capture screenshots under `build/ui-verification/<screen>/<run-id>/` and check logcat for FATAL/AMANDA errors.
5. Record exact commands, exit codes, artifact paths, and every UNVERIFIED item.

## Risks

- Very large diff across UI/draw paths; roster of fixes must be task-scoped and independently reviewed.
- Firestore schema/tombstone changes need migration care; a wrong epoch rule could erase progress.
- Consent semantics are regional and hard to exercise locally; EU/UK behavior will remain partially UNVERIFIED.
- Kotlin 2.4 upgrade can change R8/Compose behavior; full gates and device smoke are mandatory after it.
- Kotlin script/KDoc changes may reintroduce detekt findings; baseline must not hide new ones.
- Play Console/Firebase/backend items remain open by design and must be tracked in the runbook, not claimed fixed.

## Proposed ownership / sequencing

1. W1 P0 correctness + toolchain (most capable implementer; independent review).
2. W2 engine/sync/progress (logic-heavy), then i18n/accessibility, then performance.
3. W3 tests/docs/runbook.
4. Final whole-branch review, then device verification.

No two implementation subagents may edit the same file area in the same round.

## Success criteria

All locally fixable P0/P1/P2 issues closed with tests; five local gates green; external items documented verbatim in the runbook; fresh device verification with artifacts; no push/merge/console/deploy action taken.

## Appendix A — Authoritative issue register

Derived from the seven-auditor review of `ba91f3a`; 36 deduplicated findings expressed as 39 entries where related findings are bundled. This is the completeness checklist for "fix everything".

### P0 (8)

| ID | Issue | Primary evidence |
|---|---|---|
| P0-1 | Published Remote Config values ignored unless `activated=true` | `AdRemoteConfig.kt:54-63` |
| P0-2 | Consent rejection does not change ad requests; UMP failure fails open | `AdConsentManager.kt:49,91,119,126-129`; `AdMobProvider.kt:99,121,245-248` |
| P0-3 | "No ads/no tracking" claims contradict shipped SDKs | `landing-page.html:353,452`; `privacy-policy.html:87,193`; `website/public/index.html:2918` |
| P0-4 | Premium entitlement is a writable local cache; no server verification | `EntitlementRepository.kt:13,33-60`; `EntitlementManager.kt:58-69,119-138`; `AndroidManifest.xml:11` |
| P0-5 | Any Google-link failure switches UID, orphaning guest progress | `AuthRepository.kt:214-233` |
| P0-6 | Cloud restore marked complete without awaiting; no retry | `CloudSyncRepository.kt:82-91` |
| P0-7 | Client-authored Firestore scores/counters; anonymous identities unlimited | `firestore.rules:24-51,59-79`; `CommunityRepository.kt:77-90,151-193` |
| P0-8 | Kotlin Gradle plugin CVE-2026-53914 | `build.gradle.kts:3-5` |

### P1 (16)

| ID | Issue | Primary evidence |
|---|---|---|
| P1-1 | FRAGILE failure/wallHits discarded on objects-equality shortcut | `GameEngine.kt:57-59`; `PhysicsEngine.kt:305-332` |
| P1-2 | Hard-coded 5-levels/world in home and Milo beats | `HomeUiState.kt:88`; `GameScreen.kt:819,969`; `SettingsRepository.kt:49` |
| P1-3 | Malformed cloud entry aborts/partially applies restore | `MergeEngine.kt:57-70,161-179`; `SyncEntryPrefs.kt:27-38` |
| P1-4 | Reset resurrected by keep-best merge | `MergeEngine.kt:90-95,119,161-179`; `CloudSyncRepository.kt:136-142` |
| P1-5 | Concurrent restore/push races overwrite cloud with pre-merge state | `CloudSyncRepository.kt:95-110,131-145` |
| P1-6 | Sync dedupe cache keyed by store only, not uid | `CloudSyncRepository.kt:76,179-181` |
| P1-7 | Frame-time gate is two greps; `FrameTimeMonitor` unused; no baseline profile | `ci.yml:56-73`; `FrameTimeMonitor.kt`; `benchmark/` |
| P1-8 | `drawWorld` allocates brushes/paths per frame and scans board ~15× | `PuzzleBoard.kt:1185-1222,1275-1302` |
| P1-9 | Main-thread full-screen star bitmap and share PNG encode | `TurnBackground.kt:113-117,299-324`; `GameScreen.kt:2366-2404` |
| P1-10 | Cold start launches ~12 coroutines and three RC clients | `TurnApplication.kt:154-330`; `MainActivity.kt:91-132` |
| P1-11 | `AdsManager.preload()` has no callers | `AdsManager.kt:215-224`; `AdOrchestrator.kt:154-196` |
| P1-12 | Nudge WorkManager timer reset on every launch | `LocalNudgeScheduler.kt:104-120` |
| P1-13 | Core game UX hardcoded English despite DE/ES resources | `GameScreen.kt:835,2922-2996`; `GameViewModel.kt:305-355`; `PuzzleBoard.kt:814-816` |
| P1-14 | Accessibility blockers: unnamed icon buttons, canvas-only map state, HintButton semantics, update overlay | `LevelSelectScreen.kt:621-660,1617-1771`; `GameScreen.kt:1967-1989`; `UpdateSheet.kt:88-100` |
| P1-15 | No tests for billing, auth, Firestore rules or repository persistence; no androidTest; CI disabled | `app/src/test`; `app/src/androidTest`; `ci.yml` |
| P1-16 | CI JDK 17 vs daemon 21; coroutines skew; benchmark SDK 35 vs 36 | `ci.yml:23-27`; `gradle-daemon-jvm.properties:12-13`; `app/build.gradle.kts:146,172`; `benchmark/build.gradle.kts:8,12` |

### P2 (15)

| ID | Issue | Primary evidence |
|---|---|---|
| P2-1 | UID/free-text/raw exceptions mirrored into telemetry and logs | `TurnApplication.kt:297-311`; `CloudSyncRepository.kt:129`; `CommunityRepository.kt:91` |
| P2-2 | Exported MainActivity actions and NudgeBootReceiver; backup unconfigured | `AndroidManifest.xml:30-62,11` |
| P2-3 | Force/soft update fail-open, stale cache indefinite | `UpdateConfigRepository.kt:20-22,70-105`; `remoteconfig.json:31-36` |
| P2-4 | Leaderboard `submittedAt` client-controlled; tie-break after limit; wrong index collection | `LeaderboardRepository.kt:76,105-124`; `firestore.indexes.json:4-9` |
| P2-5 | Like toggle read-then-batch race; rating aggregation unbounded/racy | `CommunityRepository.kt:151-190`; `firestore.rules:87-90` |
| P2-6 | Process-death restore saves level definition, not in-progress snapshot | `PendingGameStore.kt:32-39`; `GameScreen.kt:662-679` |
| P2-7 | Coins farmable by replaying campaign levels | `GameViewModel.kt:492-510`; `ProgressRepository.kt:106-112` |
| P2-8 | Duplicate `Analytics` instances with independent scopes; stale stub comment | `TurnApplication.kt:60`; six other sites; `EntitlementRepository.kt:10` |
| P2-9 | `undo()` reconstructs 13 of 19 `GameState` fields | `GameEngine.kt:91-113` |
| P2-10 | `lastUploaded` uses `Map.hashCode()` on unsynchronized map | `CloudSyncRepository.kt:75-77,143,181` |
| P2-11 | Settings state folds typed flows into `List<Any>` with positional casts | `SettingsViewModel.kt:62-92` |
| P2-12 | Dead duplicate `AdOrchestrator.show()`; `!!` on nullable game state | `AdOrchestrator.kt:73-117`; `GameScreen.kt:550,557,916,929,1043` |
| P2-13 | Contrast below 4.5:1, sub-48dp targets, doubled haptics, dead tablet helpers/portrait lock | `Color.kt:24-25`; `GameScreen.kt:376,380,630-637`; `Responsive.kt:29-44` |
| P2-14 | Robolectric 4.13 caps API 34; no version catalog/locking; unused deps; stale docs/cache key | `app/build.gradle.kts:112,132,175,174`; `ci.yml:35`; `docs/ADS_SPEC_PLAN.md:18-29` |
| P2-15 | Flaky/weak tests: `Thread.sleep`, probabilistic assertion, count-only notification assertions | `AdCacheTest.kt:77`; `AdSessionTrackerTest.kt:54`; `NotificationMessageProviderTest.kt:93-104` |
