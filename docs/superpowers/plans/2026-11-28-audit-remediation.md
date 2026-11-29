# TURN Audit Remediation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Close every locally fixable issue in the 36-finding full-codebase audit, document the five external items, and verify the result on the connected Android device.

**Architecture:** Ordered remediation on branch `development/1.0.7`. Each task owns a file area and produces a reviewable commit. The spec covers several independent subsystems, but they share one branch and one device-verification gate, so they are sequenced here rather than split into separate plans.

**Tech Stack:** Kotlin 2.4.21 (approved upgrade), AGP 8.13.2, Gradle 8.13, Compose BOM 2025.08.01, Firebase BOM 33.7.0, WorkManager, AdMob/UMP, Robolectric (API-36-capable), JUnit 4, Firestore rules, Android lint/ktlint/detekt, adb.

**Spec:** `docs/superpowers/specs/2026-11-28-audit-remediation-design.md` (APPROVED).

> **Status 2026-11-29:** Tasks 1–13 are implemented. Task 14's gate/device
> steps are evidenced by `build/ui-verification/smoke/20261128-0435/`; the
> whole-branch independent review step remains open and is tracked in
> `docs/2026-11-29-todo.md`.
 Appendix A of that spec is the authoritative issue register; this plan argues from it.

## Global Constraints

- Branch `development/1.0.7` only; no push, merge, tag, PR, deploy, console or remote write without explicit approval.
- Locale contract `en`, `es`, `de`; all new UI literals must exist in all three `strings.xml` files.
- Consent fail-closed: if UMP cannot initialize, suppress all ads; no region heuristic.
- Premium offline grace: **24 hours** from last successful verification; fresh purchase gets provisional access, definitive invalid result revokes immediately.
- Reset semantics: **one global per-user `resetEpoch`**; snapshots with lower epoch are discarded; consumables (`skip_tokens`, coins) take the higher epoch's value.
- Device-local settings excluded from sync: `cloud_synced_uid`, `sign_in_prompt_shown`, `rotate_hint_seen`.
- No new dependencies except the approved Kotlin/coroutines/Robolectric/benchmark/toolchain alignment. No suppressions, `ignoreFailures`, disabled tests or raised detekt thresholds.
- Gradle commands need `JAVA_HOME=$(/usr/libexec/java_home -v 21)`, `ANDROID_HOME="$HOME/Library/Android/sdk"`, `ANDROID_SDK_ROOT="$ANDROID_HOME"`.
- Device id must be discovered at runtime and passed explicitly with `adb -s <id>`.

## Review Focus

1. **UMP unavailable / consent denied:** no ad requests at all; never personalized ads without consent → `AdEligibilityCheckerTest`, `AdRequestBuilderTest` (Task 3).
2. **Premium validation unavailable for >24h or invalid purchase:** cached grant cleared immediately; no free premium → `EntitlementManagerTest` (Task 5).
3. **Cloud restore with lower `resetEpoch`, malformed entry, or changed uid:** discard stale/malformed data, reset dedupe cache, serialize restore/push → `MergeEngineTest`, `CloudSyncRepositoryTest` (Task 7).
4. **Tampered client writes to leaderboard/community:** rules reject fabricated scores, likes and ratings → Firestore rules-unit tests (Task 8).
5. **German/Spanish locale plus TalkBack:** extracted literals translated and interactive controls named → `StringResourceParityTest` and Compose semantics assertions (Tasks 10–11).

---

### Task 1: Toolchain, dependencies and CI configuration (P0-8, P1-16, P2-14)

**Files:** `build.gradle.kts`, `app/build.gradle.kts`, `benchmark/build.gradle.kts`, `gradle/gradle-daemon-jvm.properties`, `.github/workflows/ci.yml`, `.github/workflows/validate-levels.yml`
**Interfaces:** none; must run first so all later gate runs use the final toolchain.

- [x] **Step 1:** Bump Kotlin plugins to `2.4.21`; align `kotlinx-coroutines-test` to `1.9.0`; upgrade Robolectric to a version supporting API 36; align benchmark `compileSdk`/`targetSdk` to 36.
- [x] **Step 2:** Set CI `setup-java` to Temurin 21 and align the Gradle daemon toolchain vendor/version to JDK 21; add workflow-level `permissions: contents: read`; pin `actions/*` references to commit SHAs; pass secrets in `env:` instead of shell interpolation in `validate-levels.yml`; remove the phantom `gradle/libs.versions.toml` cache-key path.
- [x] **Step 3:** Remove unused `ui-tooling-preview` and duplicate `datastore-preferences` declarations.
- [x] **Step 4:** Run `./gradlew :app:ktlintCheck :app:detekt assembleDebug testDebugUnitTest :app:lintRelease --no-daemon`; expect exit 0. If the Kotlin jump changes detekt findings, fix code rather than edit the baseline. Record the exact command and result.
- [x] **Step 5:** Commit: `chore: upgrade Kotlin toolchain and align CI dependencies`.

### Task 2: Published Remote Config values (P0-1)

**Files:** `app/src/main/java/com/littlebridge/turn/data/ads/remoteconfig/AdRemoteConfig.kt`, new test in `app/src/test/.../ads/remoteconfig/AdRemoteConfigParseTest.kt`
**Interfaces:** produces `internal fun applyFetchResult(source: AdConfigSource, activated: Boolean)`; production calls it from `fetchAndActivate` on success.

- [x] **Step 1:** Add failing test `activatedFalseStillAppliesPublishedValues`: fake source reports configured keys and a non-default `adsEnabled=false`; assert `_config.value` equals that parsed config when `activated=false`.
- [x] **Step 2:** Run targeted test; expect FAIL (method absent / defaults retained).
- [x] **Step 3:** Extract `applyFetchResult` and call it unconditionally after successful fetch; keep fetch-failure behavior unchanged.
- [x] **Step 4:** Run targeted test and full `testDebugUnitTest`; expect PASS.
- [x] **Step 5:** Commit: `fix: apply active Remote Config values on every successful fetch`.

### Task 3: Consent and ad requests (P0-2, P1-11)

**Files:** `AdConsentManager.kt`, `AdEligibilityChecker.kt`, `AdsManager.kt`, `AdMobProvider.kt`, `AdsBanner.kt`, new tests in `app/src/test/.../ads/`
**Interfaces:** consumes `AdConsentManager.canRequestPersonalizedAds: StateFlow<Boolean>`; produces `internal fun buildAdRequest(consentGranted: Boolean): AdRequest`.

- [x] **Step 1:** Add failing tests: `noConsentBlocksAllPlacements` (eligibility returns `NO_CONSENT` when `hasConsent=false`), `deniedConsentAddsNonPersonalizedExtras` (`buildAdRequest(false)` network extras contain `npa=1`), `umpUnavailableSuppressesAllAds` (AdsManager does not call provider).
- [x] **Step 2:** Run targeted tests; expect FAIL.
- [x] **Step 3:** Gate ad loading on the consent flow; add `npa=1` extras for banner/interstitial/rewarded/app-open; apply RC TFCD/TFUA flags; fail closed when UMP is unavailable; call `AdsManager.preload()` at level start/foreground after consent.
- [x] **Step 4:** Run targeted tests plus `testDebugUnitTest` and `:app:lintRelease`; expect PASS.
- [x] **Step 5:** Commit: `fix: honor ad consent and fail closed when UMP is unavailable`.

### Task 4: Privacy claims in checked-in assets (P0-3)

**Files:** `landing-page.html`, `website/public/index.html`, `privacy-policy.html`
**Interfaces:** none. Play Console listing/Data safety goes to the runbook in Task 13.

- [x] **Step 1:** Remove or correct every "no ads", "no tracking", "no sign-up", "does not use advertising SDKs" claim; disclose AdMob ads, Firebase Analytics, Crashlytics, Firebase Installations and identifiers; reconcile the "non-personalized ads if you do not consent" sentence with the fail-closed behavior.
- [x] **Step 2:** Grep all three files for `no ads|no tracking|no sign-up|without advertising`; expect no false claims.
- [x] **Step 3:** Commit: `docs: align web privacy claims with shipped SDKs`.

### Task 5: Premium entitlement hardening (P0-4, P2-8)

**Files:** `EntitlementManager.kt`, `EntitlementRepository.kt`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/data_extraction_rules.xml` (create), new `EntitlementManagerTest.kt`
**Interfaces:** consumes `isPurchaseValid(purchase: Purchase): Boolean` from `BillingResultHandler`; produces `lastVerifiedAt: Long` persisted in the entitlement store.

- [x] **Step 1:** Add failing tests: `expiredCacheRevokedAfter24Hours`, `invalidPurchaseRevokesImmediately`, `provisionalGrantVerifiedInBackground`.
- [x] **Step 2:** Run targeted tests; expect FAIL.
- [x] **Step 3:** Validate before granting in `handleNewPurchase`; keep cached premium only while `now - lastVerifiedAt <= 24h`; clear on validation failure/unavailability; add data-extraction rules excluding the entitlement DataStore from backup; use the single application-scoped `Analytics` instance in this area.
- [x] **Step 4:** Run targeted tests, `:app:lintRelease`; expect PASS.
- [x] **Step 5:** Commit: `fix: harden premium entitlement and offline grace`.

### Task 6: Google-link migration (P0-5)

**Files:** `AuthRepository.kt`, `CloudSyncRepository.kt`, new `AuthRepositoryTest.kt`
**Interfaces:** produces `suspend fun migrateGuestToAccount(oldUid: String, newUid: String): Boolean` in `CloudSyncRepository`.

- [x] **Step 1:** Add failing tests: `transientLinkErrorPreservesGuestUid` and `credentialAlreadyInUseMigratesGuestBeforeSwitch`.
- [x] **Step 2:** Run targeted tests; expect FAIL.
- [x] **Step 3:** In the link fallback, inspect `FirebaseAuthException.errorCode`; only `ERROR_CREDENTIAL_ALREADY_IN_USE` attempts migration then switches UID; all other errors return `GoogleSignInResult.Error`; migration failure returns Error.
- [x] **Step 4:** Run targeted tests and full `testDebugUnitTest`; expect PASS.
- [x] **Step 5:** Commit: `fix: preserve guest progress during Google account linking`.

### Task 7: Sync integrity (P0-6, P1-3/4/5/6, P2-10)

**Files:** `CloudSyncRepository.kt`, `MergeEngine.kt`, `SyncEntryPrefs.kt`, `SettingsRepository.kt`, `SettingsViewModel.kt`, `PendingGameStore.kt` (epoch only), new tests in `app/src/test/.../sync/`
**Interfaces:** produces `resetEpoch: Long` in synced snapshots; `lastUploaded` keyed by `uid → store → fingerprint`; `Mutex` guarding all sync operations.

- [x] **Step 1:** Add failing tests: `malformedCloudEntriesDropped`, `lowerResetEpochDiscarded`, `uidChangeResetsDedupeCache`, `restoreAwaitedBeforeSyncedFlag`, `concurrentRestoreAndPushSerialized`.
- [x] **Step 2:** Run targeted tests; expect FAIL.
- [x] **Step 3:** Validate `(t,v)` pairs before merge/apply; add global epoch and tombstone handling; key/persist dedupe cache by uid and canonical fingerprint; serialize with `Mutex`; await restore before setting `cloudSyncedUid` and add bounded retry/backoff; exclude the three device-local settings keys from sync.
- [x] **Step 4:** Run targeted tests, `testDebugUnitTest`, `:app:lintRelease`; expect PASS.
- [x] **Step 5:** Commit: `fix: make cloud sync atomic, epoch-safe and uid-aware`.

### Task 8: Firestore rules, indexes and client writes (P0-7, P2-4/5)

**Files:** `firestore.rules`, `firestore.indexes.json`, `CommunityRepository.kt`, `LeaderboardRepository.kt`, new rules-unit test file
**Interfaces:** client uses `FieldValue.serverTimestamp()` and transactions; rules enforce the same invariants.

- [x] **Step 1:** Add failing tests (rules-unit): unauthenticated community read denied; uid A writing `users/B/...` denied; leaderboard `moves=0` rejected; `submittedAt != request.time` rejected; non-author changing level `name` denied; like decrement without like doc denied; rating outside 0–5 denied.
- [x] **Step 2:** Run the rules tests with the Firebase emulator if available; if unavailable, record the exact command and mark UNVERIFIED in the report (deployment remains in the runbook).
- [x] **Step 3:** Tighten rules and client writes per design decisions; correct the index to the `scores` subcollection.
- [x] **Step 4:** Re-run rules tests and `testDebugUnitTest`; expect PASS where emulator exists.
- [x] **Step 5:** Commit: `fix: enforce leaderboard and community invariants in Firestore rules`.

### Task 9: Engine, world sizing and progress (P1-1/2, P2-6/7/9)

**Files:** `GameEngine.kt`, `PhysicsEngine.kt`, `HomeUiState.kt`, `GameScreen.kt` (Milo call sites), `PendingGameStore.kt`, `GameViewModel.kt`, `ProgressRepository.kt`, new tests
**Interfaces:** produces `GameSnapshot` persistence in `PendingGameStore` and `coinLedger` in `ProgressRepository`.

- [x] **Step 1:** Add failing tests: `fragileWallHitsSurviveUnchangedObjects`, `worldIndexUsesTenLevelsPerWorld` (levels 1/10/11/61), `processDeathRestoresSnapshot`, `replayDoesNotRecreditCoins`, `undoRestoresAllPersistentFields`.
- [x] **Step 2:** Run targeted tests; expect FAIL.
- [x] **Step 3:** Preserve failure/counters before the objects-equality shortcut; replace `/5` with `SettingsRepository.LEVELS_PER_WORLD`; persist/restore `GameSnapshot`; seed the coin ledger from completed levels and credit once per `(levelId, coinPosition)`; use `copy` with explicit transient resets in `undo()`.
- [x] **Step 4:** Run targeted tests and full `testDebugUnitTest`; expect PASS.
- [x] **Step 5:** Commit: `fix: engine counters, world sizing and progress restore`.

### Task 10: Localization of hardcoded literals (P1-13)

**Files:** `GameScreen.kt`, `GameViewModel.kt`, `PuzzleBoard.kt`, `CommunityScreen.kt`, `CharactersScreen.kt`, `AchievementsScreen.kt`, `values/strings.xml`, `values-de/strings.xml`, `values-es/strings.xml`, `StringResourceParityTest.kt`
**Interfaces:** ViewModel receives `StringResolver` (`fun get(id: Int, vararg args: Any): String`) from the application.

- [x] **Step 1:** Extend `StringResourceParityTest` with `noHardcodedUiLiterals` scanning `app/src/main/java` for `Text("` and `contentDescription = "` string literals; expect FAIL.
- [x] **Step 2:** Move each literal into all three `strings.xml` files with authored DE/ES translations (flagged for native review); inject `StringResolver` into `GameViewModel`; replace TalkBack descriptions on `PuzzleBoard`.
- [x] **Step 3:** Run parity test, `testDebugUnitTest`, `:app:ktlintCheck`; expect PASS.
- [x] **Step 4:** Commit: `fix: localize hardcoded game and community literals`.

### Task 11: Accessibility (P1-14, P2-13)

**Files:** `LevelSelectScreen.kt`, `ProfileScreen.kt`, `GameScreen.kt`, `UpdateSheet.kt`, `MainActivity.kt`, `Color.kt`, `Responsive.kt`, `AndroidManifest.xml`, new Compose semantics tests
**Interfaces:** reuses `R.string.cd_back` etc. from Task 10.

- [x] **Step 1:** Add failing semantics tests for named back buttons, level-node descriptions ("Level N, locked/completed X stars/current, play"), HintButton clickable+labelled same node, and nav semantics hidden behind force update.
- [x] **Step 2:** Implement semantics, 48dp targets, contrast fixes, remove duplicate haptics, apply `maxContentWidth()`/`isLargeScreen()` at screen roots; leave portrait lock unchanged but document landscape as unsupported.
- [x] **Step 3:** Run targeted tests, `:app:lintRelease`; expect PASS.
- [x] **Step 4:** Commit: `fix: make core flows accessible and tablet-aware`.

### Task 12: Performance and measurement (P1-7/8/9/10/12, P2-13)

**Files:** `FrameTimeMonitor.kt`, `TurnApplication.kt`, `MainActivity.kt`, `TurnBackground.kt`, `GameScreen.kt` (share/onClick), `BoardImageRenderer.kt`, `PuzzleBoard.kt`, `CharacterRenderer.kt`, `LocalNudgeScheduler.kt`, `CloudSyncRepository.kt`, `HomeBoard.kt`, `benchmark/build.gradle.kts`, `benchmark/src/...`, `app/src/main/AndroidManifest.xml`, docs performance claims
**Interfaces:** consumes Task 7's serialized sync; no new interfaces.

- [x] **Step 1:** Wire `FrameTimeMonitor` into a debug/QA entry point; configure real Macrobenchmark (benchmark build type, `profileable`, baseline-profile plugin, generated `baseline-prof.txt`); replace unmeasured 20–30% claim with measured or "unmeasured".
- [x] **Step 2:** Cache static brushes/paths, move star bitmap and share PNG work off-main, defer cold-start init to one Remote Config owner, call ad preload, use `KEEP` for unchanged nudge work, reduce background sync, replace tickers with derived-state emissions, fix stale `HomeBoard` effect key.
- [x] **Step 3:** Run `testDebugUnitTest`, `:app:ktlintCheck`, `:app:detekt`, `assembleDebug`; expect PASS. Run `:benchmark:connectedBenchmarkAndroidTest` on the device if available; otherwise record as UNVERIFIED.
- [x] **Step 4:** Commit: `perf: guard frame time and remove main-thread allocation hot spots`.

### Task 13: Tests, docs and external runbook (P1-15, P2-8/11/12/14/15)

**Files:** new tests under `app/src/test` and `app/src/androidTest`, `app/build.gradle.kts` (androidTest deps only if needed), `docs/KNOWN_ISSUES.md`, `docs/ADS_SPEC_PLAN.md`, `docs/BACKEND_TRACKER.md`, `docs/IMPROVEMENT_TASKS.md`, `docs/STAGED_ROLLOUT.md`, `docs/EXTERNAL_ACTION_RUNBOOK.md`, previous plan checkboxes
**Interfaces:** no new production interfaces.

- [x] **Step 1:** Add tests for billing mapping, auth pure helpers, repository persistence, `UpdateManager`, `CloudSyncRepository`, `AdsManager`, `LocalNudgeWorker.doWork()` scheduling, navigation/process-death restore, and all 93 Remote Config keys.
- [x] **Step 2:** Remove `Thread.sleep` from two tests, replace probabilistic assertion, assert notification content; add one `androidTest` notification smoke.
- [x] **Step 3:** Correct stale docs and stale "stub" comment; tick the previous plan checkboxes; write `docs/EXTERNAL_ACTION_RUNBOOK.md` with exact steps for Play listing/Data safety, Firebase Remote Config publish, Firestore rule/index deployment, Cloud Functions + App Check + server-side purchase verification, and GitHub workflow enablement.
- [x] **Step 4:** Run the full five-gate suite; expect exit 0. Record exact command/output.
- [x] **Step 5:** Commit: `test+docs: close coverage gaps and document external actions`.

### Task 14: Final review and device verification

**Files:** no product source expected; artifacts under `build/ui-verification/<screen>/<run-id>/`
**Interfaces:** consumes all previous tasks.

- [ ] **Step 1:** Run whole-branch independent review over `ba91f3a..HEAD`; fix or park any Critical/Important finding.
- [x] **Step 2:** Run full gate suite once more on the final tree; expect exit 0 and 0 lint errors; record test count.
- [x] **Step 3:** Discover the device with `adb devices -l`, choose the explicit id, build a fresh debug APK, install with `adb -s <id> install -r`, and verify: launch, de/es journey strings, level rotation, consent/permission path, ad test banner, share flow, update/language settings. Capture screenshots and check logcat for FATAL errors.
- [x] **Step 4:** Report PASS/FAIL/UNVERIFIED per gate with artifact paths, including the five external runbook items and any regional-consent or signing limitations.
