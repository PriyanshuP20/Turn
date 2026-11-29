# TURN 1.0.7 Release Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make `development/1.0.7` pass all five repository quality gates and close the ads-template, localization and notification defects found in the status audit, without touching remote state.

**Architecture:** Mechanical formatting plus targeted code fixes on the existing Android app; no module or package restructuring. A small read-only `AdConfigSource` interface is introduced only to make the existing Remote Config parse logic testable. Existing detekt baseline mechanism is restored deliberately after all code changes are complete.

**Tech Stack:** Kotlin 2.0.21, AGP 8.13.2, Gradle 8.13 wrapper, ktlint-gradle 12.1.1 (ktlint 1.0.1), detekt 1.23.7, Android lint 31.13.2, JUnit 4, Robolectric 4.13, kotlinx-serialization, Firebase Remote Config, WorkManager.

**Spec:** `docs/superpowers/specs/2026-11-28-dev107-release-readiness-design.md`

> **Status 2026-11-29:** implemented and verified by the commits on
> `development/1.0.7`. All step checkboxes below are marked complete. Remaining
> release work is external (Play Console, Remote Config publish, CI enablement,
> device/network verification) and is tracked in `docs/2026-11-29-todo.md`.

## Global Constraints

- Target branch: local `development/1.0.7`; do not touch `main`, `release/1.0.6`, or any remote refs.
- No push, merge, tag, PR, deploy, Play Console or Firebase Console action.
- No new dependencies; no `ignoreFailures`, `@SuppressLint`, blanket `@Suppress`, disabled tests, or raised detekt thresholds.
- Do not change `versionCode = 8` / `versionName = "1.0.7"`.
- Locale contract: `en`, `es`, `de` only; format arguments must match `values/strings.xml` exactly.
- Published Remote Config values win; missing keys fall back to `DefaultAdConfig`.
- All Gradle commands on this Mac need `JAVA_HOME=$(/usr/libexec/java_home -v 21)` and `ANDROID_HOME="$HOME/Library/Android/sdk"`.
- Local commits are allowed; every task ends with a commit.

## Review Focus

1. **Remote Config key absent from the published template:** ads must use in-code defaults rather than SDK zero values → `AdRemoteConfigParseTest.missingKeysUseInCodeDefaults` (Task 5).
2. **Remote Config key published as `false`:** the kill switch must win over the in-code `true` default → `AdRemoteConfigParseTest.publishedFalseWinsOverDefault` (Task 5).
3. **`POST_NOTIFICATIONS` denied on API 33:** `fireNotification` returns false, nothing is posted, and `doWork()` skips persistence/analytics while still scheduling the next run → `LocalNudgeWorkerPermissionTest.deniedPermissionDoesNotPost` (Task 4; the test pins the direct posting method, the `doWork()` early-out is covered by code review).
4. **API 26–32, where `POST_NOTIFICATIONS` does not exist:** `hasPermission()` must return true so nudges/reminders work → `NotificationPermissionManagerTest.permissionAbsentBelowTiramisu` (Task 4).
5. **German/Spanish locale with positional format strings:** every key exists and `%1$02d`/`%2$s` sequences match English → `StringResourceParityTest` (Task 3).

---

### Task 1: Pin ktlint style and format the tree

**Files:**
- Modify: `.editorconfig` (`[*.{kt,kts}]` block), `app/build.gradle.kts` (lines 24–34 comment and ~193 `android.set(true)`)
- Modify (formatting only): 94 Kotlin files under `app/src/main`, 18 under `app/src/test`

**Interfaces:** none. Must complete before Tasks 2–5 to avoid edit conflicts on the same lines.

- [x] **Step 1: Reproduce the gate**

Run: `./gradlew :app:ktlintCheck --no-daemon`
Expected: FAIL; report contains 106 findings in 18 test files (main source set not reached).

- [x] **Step 2: Pin the style and remove the misleading flag**

In `.editorconfig` under `[*.{kt,kts}]` add `ktlint_code_style = ktlint_official`, keeping all existing `ktlint_standard_*` disables. In `app/build.gradle.kts` delete `android.set(true)` from the ktlint block, replacing it with a comment that the style is pinned in `.editorconfig` and that the flag is ignored by ktlint ≥ 0.49. In the same file update the version comment to describe the actual scheme: `versionCode` is a monotonically increasing integer bumped with each `versionName` (`1.0.6` → 7, `1.0.7` → 8); published codes cannot be reused. Do not change the values.

- [x] **Step 3: Format once**

Run: `./gradlew :app:ktlintFormat --no-daemon`
Expected: exit 0; `git status --short` shows roughly 112 Kotlin files changed and no `.kts` files.

- [x] **Step 4: Fix non-autocorrectable findings**

Run: `./gradlew :app:ktlintCheck --no-daemon`
If `max-line-length` findings remain (up to 9), manually wrap those lines; re-run until exit 0.

- [x] **Step 5: Prove idempotence and gate wiring**

Run `./gradlew :app:ktlintCheck --no-daemon` a second time. Expected: exit 0 and no files changed. In a scratch copy (not the working tree), add a trailing space to one test file and confirm ktlintCheck fails, then discard the scratch change.

- [x] **Step 6: Commit**

```bash
git add .editorconfig app/build.gradle.kts app/src
git commit -m "chore: pin ktlint official style and format sources"
```

---

### Task 2: Detekt small findings and rotation invariance

**Files:**
- Modify: `app/src/main/java/com/littlebridge/turn/presentation/game/components/PuzzleBoard.kt` (~2800, 1846–1849), `app/src/main/java/com/littlebridge/turn/presentation/levels/LevelSelectScreen.kt` (~1992), `app/src/test/java/com/littlebridge/turn/domain/assets/LevelAuditTest.kt` (~85), `app/src/main/java/com/littlebridge/turn/presentation/update/UpdateIllustration.kt` (~53), `app/src/main/java/com/littlebridge/turn/domain/engine/PhysicsEngine.kt` (333–357 + 5 call sites at 159, 189, 405, 527, 564)
- Create: `app/src/main/java/com/littlebridge/turn/presentation/update/UpdateSheetTokens.kt`, `app/src/main/java/com/littlebridge/turn/presentation/update/UpdateOrbSymbol.kt`
- Test: `app/src/test/java/com/littlebridge/turn/domain/engine/PhysicsEngineRotationTest.kt`

**Interfaces:**
- Consumes: existing `PhysicsEngine.step(state: GameState): StepResult`, `BoardRotation`, `TileType`.
- Produces: `PhysicsEngine.isPassable` no longer takes `rotation`; its 5 call sites updated; no behavior change.

- [x] **Step 1: Write the failing rotation-invariance test**

In `PhysicsEngineRotationTest.kt`, build one board with an empty cell, a wall, a door with an inactive switch, and a hole. For each `BoardRotation` value (90/180/270), call the same public `step`/passability path and assert the resulting ball position and `GameStatus` are identical to the 0° case. Name it `passabilityIsRotationInvariant`.

- [x] **Step 2: Run it to establish the baseline**

Run: `./gradlew :app:testDebugUnitTest --tests '*PhysicsEngineRotationTest*' --no-daemon`
Expected: PASS (the test pins that removing the unused parameter changes nothing).

- [x] **Step 3: Remove the unused parameter**

Delete `rotation: BoardRotation` from `isPassable` in `PhysicsEngine.kt`, update the 5 call sites to drop the argument, and fix the KDoc so it no longer mentions a nonexistent `direction` parameter. Re-run the test from Step 2. Expected: PASS.

- [x] **Step 4: Fix the remaining small detekt findings**

Delete the unreferenced private functions `PuzzleBoard.drawHole`, `LevelSelectScreen.drawCrown`, `LevelAuditTest.stackFor` (grep first to confirm no call sites). Remove the unused `accentBottom` parameter from `UpdateOrb` and its call sites. Wrap the four long `when` branches at `PuzzleBoard.kt:1846-1849`. Move `object UpdateSheetTokens` out of `UpdateSheet.kt` into `UpdateSheetTokens.kt` and `enum class UpdateOrbSymbol` out of `UpdateIllustration.kt` into `UpdateOrbSymbol.kt`, updating imports.

- [x] **Step 5: Verify tests still pass**

Run: `./gradlew testDebugUnitTest --no-daemon`
Expected: exit 0, including the 317 existing tests and the new test. `detekt` is expected to remain red until Task 7 rebaselines the accepted structural debt.

- [x] **Step 6: Commit**

```bash
git add app/src
git commit -m "refactor: clear small detekt findings and pin rotation invariance"
```

---

### Task 3: Localize the 10 journey strings and add a parity test

**Files:**
- Modify: `app/src/main/res/values-de/strings.xml`, `app/src/main/res/values-es/strings.xml` (insert after `toast_no_tokens`, around line 299)
- Test: `app/src/test/java/com/littlebridge/turn/presentation/StringResourceParityTest.kt`

**Interfaces:** none beyond the existing resource names.

- [x] **Step 1: Write the failing parity test**

`StringResourceParityTest` parses `../src/main/res/values/strings.xml` (unit-test CWD is the `app/` module dir), `values-de/strings.xml` and `values-es/strings.xml` with `DocumentBuilderFactory`, extracts `<string>` and `<plurals>` `name` attributes and the ordered positional arguments matching `%(\d+)\$[a-z]`. Assert: key sets are equal across all three files; for each key the argument sequence equals the English one; failure output lists the offending keys. Name it `allLocalesHaveTheSameKeysAndFormatArgs`.

- [x] **Step 2: Run it to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*StringResourceParityTest*' --no-daemon`
Expected: FAIL listing exactly the 10 missing keys in both locales.

- [x] **Step 3: Add the translations**

Insert these blocks, preserving `%1$02d`, `%2$s`, `%1$d/%2$d` verbatim:

`values-es/strings.xml`:
```xml
<string name="journey_up_next">PRÓXIMO</string>
<string name="journey_continue">CONTINUAR</string>
<string name="journey_world_position">MUNDO %1$02d · %2$s</string>
<string name="journey_level_number">NIVEL %1$02d</string>
<string name="journey_campaign_complete">CAMPAÑA COMPLETA</string>
<string name="world_stars_chip">%1$d/%2$d</string>
<string name="world_locked_hint">Completa el mundo anterior para abrir esta región</string>
<string name="world_complete_badge">COMPLETO</string>
<string name="world_active_badge">ESTÁS AQUÍ</string>
<string name="node_play_hint">JUGAR</string>
```

`values-de/strings.xml`:
```xml
<string name="journey_up_next">ALS NÄCHSTES</string>
<string name="journey_continue">WEITER</string>
<string name="journey_world_position">WELT %1$02d · %2$s</string>
<string name="journey_level_number">LEVEL %1$02d</string>
<string name="journey_campaign_complete">KAMPAGNE KOMPLETT</string>
<string name="world_stars_chip">%1$d/%2$d</string>
<string name="world_locked_hint">Schließe die vorherige Welt ab, um diese Region zu öffnen</string>
<string name="world_complete_badge">VOLLSTÄNDIG</string>
<string name="world_active_badge">DU BIST HIER</string>
<string name="node_play_hint">SPIELEN</string>
```

- [x] **Step 4: Verify the test and lint**

Run `./gradlew :app:testDebugUnitTest --tests '*StringResourceParityTest*' --no-daemon` → PASS.
Run `./gradlew :app:lintRelease --no-daemon` → the 10 `MissingTranslation` errors are gone (other errors remain until Task 4).

- [x] **Step 5: Commit**

```bash
git add app/src/main/res app/src/test
git commit -m "fix: localize journey map strings in German and Spanish"
```

---

### Task 4: Notification permission correctness

**Files:**
- Modify: `app/src/main/java/com/littlebridge/turn/data/notifications/nudge/LocalNudgeWorker.kt`, `LocalNudgeScheduler.kt`, `app/src/main/java/com/littlebridge/turn/data/update/UpdateNotifier.kt`, `app/src/main/java/com/littlebridge/turn/data/notifications/DailyReminderWorker.kt`
- Test: `app/src/test/java/com/littlebridge/turn/data/notifications/nudge/NotificationPermissionManagerTest.kt`, `app/src/test/java/com/littlebridge/turn/data/notifications/nudge/LocalNudgeWorkerPermissionTest.kt`

**Interfaces:**
- Consumes: `NotificationPermissionManager.hasPermission(): Boolean` (already SDK-gated), `LocalNudgeWorker.scheduleNext(context: Context, intervalMinutes: Long)`.
- Produces: `internal fun LocalNudgeWorker.fireNotification(context: Context, messageText: String, messageIndex: Int, notificationId: Int): Boolean` (`internal` so the same-package Robolectric test can call it directly; no `work-testing` dependency is available or added).

- [x] **Step 1: Write the failing permission tests**

`NotificationPermissionManagerTest`: name the tests `permissionAbsentBelowTiramisu` (`@Config(sdk = [30])`, assert `hasPermission()` is true) and `permissionHonoredOnTiramisu` (`@Config(sdk = [33])`, false when `POST_NOTIFICATIONS` is denied, true when granted, using Robolectric's `ShadowApplication` grant/deny APIs).

`LocalNudgeWorkerPermissionTest`: a same-package Robolectric test at `@Config(sdk = [33])` calling `fireNotification` directly. Name the tests `deniedPermissionDoesNotPost` and `grantedPermissionPosts`. Denied: assert return `false` and no notification posted (Robolectric `ShadowNotificationManager`). Granted: assert return `true` and one notification posted. Do not use `TestListenableWorkerBuilder` — `androidx.work:work-testing` is not a dependency and must not be added.

- [x] **Step 2: Run them to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests '*NotificationPermissionManagerTest*' --tests '*LocalNudgeWorkerPermissionTest*' --no-daemon`
Expected: FAIL (the worker currently records state unconditionally and has no in-method guard).

- [x] **Step 3: Make posting methods self-guarding**

Change `LocalNudgeWorker.fireNotification` to `internal` and return `Boolean`; add an inline SDK-gated `ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)` guard before building the notification; return `true` only after `NotificationManagerCompat.notify` succeeds. In `doWork()` skip `persistence.recordNotification` and `analytics.logFired` when it returns false while keeping all existing `scheduleNext` early-outs. In `doWork()` replace the unguarded permission check with `NotificationPermissionManager(context).hasPermission()`.

In `LocalNudgeScheduler.fireNow()`, add the same inline guard before `ensureChannel`/building, and return before `recordNotification`/`logFired` when denied.

In `UpdateNotifier.post()`, add the inline SDK-gated guard at the top (keep `canNotify()` for the existing caller-side early-outs). In `DailyReminderWorker.showNotification()`, add the SDK gate around its existing check.

- [x] **Step 4: Verify tests and lint**

Run the two targeted test commands → PASS.
Run `./gradlew :app:lintRelease --no-daemon` → the 3 `MissingPermission` errors are gone; grep `app/build/reports/lint-results-release.txt` for `MissingPermission|NotificationPermission|MissingTranslation` → no matches.

- [x] **Step 5: Commit**

```bash
git add app/src/main/java/com/littlebridge/turn/data/notifications app/src/main/java/com/littlebridge/turn/data/update app/src/test
git commit -m "fix: guard notification posting and restore pre-13 nudges"
```

---

### Task 5: Restore the Remote Config template and cover the ads fallback

**Files:**
- Modify: `remoteconfig.json`, `app/src/main/java/com/littlebridge/turn/data/ads/remoteconfig/AdRemoteConfig.kt` (stale "47 keys" comment, parse function)
- Create: `app/src/test/java/com/littlebridge/turn/data/ads/remoteconfig/AdRemoteConfigParseTest.kt`, `app/src/test/java/com/littlebridge/turn/data/ads/remoteconfig/RemoteConfigTemplateTest.kt`

**Interfaces:**
- Consumes: `DefaultAdConfig` constants and `placementConfigs`, `AdPlacement` (13 entries), `AdConfig`, `AdConfiguration`.
- Produces: `internal interface AdConfigSource { fun isConfigured(key: String): Boolean; fun boolean(key: String): Boolean; fun long(key: String): Long }`, `internal class FirebaseAdConfigSource(rc: FirebaseRemoteConfig): AdConfigSource`, `internal fun parseAdConfig(source: AdConfigSource): AdConfig`.

- [x] **Step 1: Write the failing parse tests**

`AdRemoteConfigParseTest` uses a fake `AdConfigSource` with configurable `isConfigured`/values. Assert:
- `missingKeysUseInCodeDefaults`: all keys report `isConfigured=false`; resulting `AdConfig == AdConfig()` (defaults include `ADS_ENABLED=true`, `BANNER_ENABLED=true`, `INTERSTITIAL_ENABLED=true`, `REWARDED_ENABLED=true`, `NATIVE_ENABLED=false`, `APP_OPEN_ENABLED=false`, `PROVIDER_ADMOB_ENABLED=true`).
- `publishedFalseWinsOverDefault`: `ads_enabled` reports configured=true and boolean=false; result `adsEnabled == false`.
- `templateDefaultsAreRespected`: `isConfigured=true` for all keys returns the fake's values unchanged.

- [x] **Step 2: Run them to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests '*AdRemoteConfigParseTest*' --no-daemon`
Expected: FAIL (types do not exist yet).

- [x] **Step 3: Introduce the abstraction and rewrite parse**

Add `AdConfigSource` and `FirebaseAdConfigSource` in `AdRemoteConfig.kt`; `isConfigured` is `rc.getValue(key).source != FirebaseRemoteConfig.VALUE_SOURCE_STATIC`. Change the Firebase call site to `parseAdConfig(FirebaseAdConfigSource(rc))` and move the existing parse body to `parseAdConfig`, replacing `isStatic(key)` with `!source.isConfigured(key)` and `rc.getBoolean/getLong` with `source.boolean/long`. Keep placement key prefixes and all defaults unchanged. Update the "47 keys" comment to state the template has 75 parameters. Re-run Step 2 → PASS.

- [x] **Step 4: Write the failing template test**

`RemoteConfigTemplateTest` parses `../remoteconfig.json` with `Json.parseToJsonElement` (kotlinx-serialization is already a dependency). For every expected key/value in the table below, assert the parameter exists, `valueType` matches (`BOOLEAN` for booleans, `NUMBER` for ints/longs), and `defaultValue.value` equals the expected value. Include all 23 global keys and all 52 placement keys (13 placements × 4).

Global keys (key → default / type): `ads_enabled` true, `banner_enabled` true, `interstitial_enabled` true, `rewarded_enabled` true, `native_enabled` false, `app_open_enabled` false, `premium_reward_auto_grant` true, `tag_for_child_directed_treatment` false, `tag_for_under_age_of_consent` false, `provider_admob_enabled` true, `provider_unity_enabled` false, `provider_meta_enabled` false, `provider_applovin_enabled` false (BOOLEAN); `interstitial_cooldown` 120, `interstitial_session_limit` 4, `interstitial_daily_limit` 12, `rewarded_cooldown` 60, `first_session_grace_minutes` 5, `min_actions_before_first` 3, `provider_admob_priority` 1, `provider_unity_priority` 2, `provider_meta_priority` 3, `provider_applovin_priority` 4 (NUMBER).

Placement keys are `placement_<lowercase name>_enabled|_cooldown|_max_session|_max_day` with defaults: banners (`HOME_BOTTOM`, `LEVEL_SELECT_BOTTOM`, `SETTINGS_BOTTOM`, `STATS_BOTTOM`, `GAME_BOTTOM`) true/0/2147483647/2147483647; `LEVEL_COMPLETE` true/120/4/12; `DAILY_COMPLETE` true/180/1/3; `ENDLESS_RUN_END` true/120/3/10; `EXTRA_LIFE` true/60/2/6; `DOUBLE_REWARD` true/0/5/20; `HINT_REFRESH` false/0/0/0; `CHARACTER_UNLOCK` true/0/3/10; `APP_FOREGROUND` false/600/1/4. `_enabled` is BOOLEAN, the rest NUMBER.

- [x] **Step 5: Run the template test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests '*RemoteConfigTemplateTest*' --no-daemon`
Expected: FAIL (template has none of the 75 keys).

- [x] **Step 6: Regenerate the template**

Add the 75 parameters to `remoteconfig.json` with the exact values from Step 4, keeping the 19 existing update/payment/notification parameters and their descriptions untouched. Sort keys alphabetically. Re-run Step 5 → PASS. Confirm the file is valid JSON.

- [x] **Step 7: Commit**

```bash
git add remoteconfig.json app/src/main/java/com/littlebridge/turn/data/ads app/src/test
git commit -m "fix: restore ads Remote Config template with parity tests"
```

---

### Task 6: CI configuration and accurate docs

**Files:**
- Modify: `.github/workflows/ci.yml` (lines 4–8), `docs/IMPROVEMENT_TASKS.md` (CI/tooling and release sections), `docs/STAGED_ROLLOUT.md` (Versioning section), `docs/superpowers/specs/2026-11-28-dev107-release-readiness-design.md` (status already APPROVED — no change)
- Create: `docs/RELEASE_NOTES.md`

**Interfaces:** none. Do **not** enable the workflow via GitHub API.

- [x] **Step 1: Broaden CI triggers**

Change both `pull_request.branches` and `push.branches` in `.github/workflows/ci.yml` to `[main, 'development/**', 'release/**']`. Leave every job step unchanged.

- [x] **Step 2: Correct documentation**

In `docs/IMPROVEMENT_TASKS.md`, replace the claims that CI runs on every push/PR and that ktlint/detekt "both pass" with the post-fix reality: CI covers main/development/release branches, is currently disabled at the GitHub level (enablement needs explicit approval), and ktlint/detekt are verified locally with an accepted detekt baseline for long-standing structural debt. In `docs/STAGED_ROLLOUT.md`, replace the `major*10000+minor*100+patch` formula with the monotonic scheme actually used and note that published version codes cannot be reused.

- [x] **Step 3: Write release notes**

Create `docs/RELEASE_NOTES.md` with a `## 1.0.7 (draft)` section listing: ads Remote Config missing-key fallback, restored 75-key template, flexible-update download progress/install prompt, de/es journey-screen translations, notification permission correctness including pre-13 behavior change, ktlint/detekt/lint gate restoration. Mark it draft and note that no release branch has been cut.

- [x] **Step 4: Commit**

```bash
git add .github/workflows/ci.yml docs/IMPROVEMENT_TASKS.md docs/STAGED_ROLLOUT.md docs/RELEASE_NOTES.md
git commit -m "docs: align CI, versioning and release notes with reality"
```

---

### Task 7: Rebaseline detekt and run the full gate suite

**Files:**
- Modify: `app/detekt-baseline.xml` (regenerate)
- Delete: `config/detekt/baseline.xml` (unreferenced stale copy)
- No product source changes expected; if a new finding appears, fix it in its owning file in this task.

**Interfaces:** consumes all previous tasks.

- [x] **Step 1: Identify the baseline task**

Run: `./gradlew :app:tasks --all --no-daemon | grep -i baseline`
Expected: a detekt baseline task (e.g. `detektBaseline` or a source-set variant).

- [x] **Step 2: Regenerate the baseline**

Run the identified task. Expected: `app/detekt-baseline.xml` updated; `git diff --stat` shows only the baseline file. Review the diff for unexpected new entries; any new finding from Tasks 2–6 must be fixed in code instead of baselined.

- [x] **Step 3: Remove the dead config**

Delete `config/detekt/baseline.xml` with `git rm`. Verify no build script references it.

- [x] **Step 4: Run all five gates**

Run in order: `./gradlew :app:ktlintCheck :app:detekt assembleDebug testDebugUnitTest :app:lintRelease --no-daemon`.
Expected: BUILD SUCCESSFUL; no lint errors; all tests green. Record exact command and result for the delivery report.

- [x] **Step 5: Verify release build and repository state**

Run: `./gradlew :app:assembleRelease --no-daemon` → exit 0 (unsigned APK locally; signing secrets absent).
Run: `git status --short` → only intended changes; `git log --oneline -8` → the task commits.

- [x] **Step 6: Commit the baseline separately**

```bash
git add app/detekt-baseline.xml
git commit -m "chore(detekt): refresh baseline and remove stale config copy"
```

Then report results, explicitly listing what remains UNVERIFIED: Play Console listing/Data safety, Firebase template publish, CI workflow enablement, device-visual checks of German strings, and on-device notification behavior.
