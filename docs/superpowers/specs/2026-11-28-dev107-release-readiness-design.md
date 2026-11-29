# TURN 1.0.7 Release Readiness — Design

- **Status:** APPROVED by user on 2026-11-28 (including detekt baseline regeneration and pre-13 notification fix)
- **Date:** 2026-11-28
- **Target branch:** `development/1.0.7` (local branch tracking `origin/development/1.0.7`)
- **Do not touch:** published `release/1.0.6`, `main`, or any remote state

## Intent and why

The status audit found that the live 1.0.6 release builds and passes its 317 unit tests, but all three static gates fail, CI is disabled and never evaluated the release branch, the ads Remote Config template in the repo has drifted from the code, and notification nudging is broken on API 26–32. The user wants these fixed on `development/1.0.7`; the release branch will be planned later. Goal: a branch that can be cut into a release without shipping known, avoidable defects.

## Goals

1. All five repository gates exit 0 on `development/1.0.7`: `:app:ktlintCheck`, `:app:detekt`, `assembleDebug`, `testDebugUnitTest`, `:app:lintRelease`.
2. Zero lint errors with no new suppressions or disabled tests; the existing detekt baseline is restored deliberately (see §2).
3. The repo's `remoteconfig.json` contains every key the app reads, with defaults matching `DefaultAdConfig`; the missing-key fallback introduced in commit `6343674` has regression coverage.
4. Notification nudging works correctly on minSdk 26 through targetSdk 36 and respects `POST_NOTIFICATIONS` on Android 13+.
5. CI configuration and docs describe what actually happens; a 1.0.7 release-notes draft exists.

## Non-goals (require separate approval / console access)

- Play Store listing text and Data safety declarations (Play Console).
- Publishing the updated Remote Config template (Firebase Console).
- Enabling GitHub Actions workflows via the GitHub API, pushing, merging, tagging, cutting a release branch, or opening PRs.
- Merging `fix/website-app-sync` (backend), redeploying the backend, or changing the community-level cron.
- Adding dependencies with material license/security/bundle impact.
- Rewriting published release history.

## Constraints

- Approval policy is semi-autonomous: edits to task-scoped source/test/doc files and non-destructive Gradle checks are allowed; external/account actions need explicit approval.
- No test disabling, lint suppressions, or threshold changes solely to turn a red gate green.
- Preserve ad kill-switch semantics: published Remote Config values always win; a missing key must fall back to the in-code default.
- Locale contract stays `en`, `es`, `de` (`localeFilters`, `locales_config.xml`, in-app `LocaleManager`).
- Behavior changes are limited to fixes explicitly listed below.

## Approaches considered

**Quality gates**
- **A — Fix the code (chosen for ktlint and lint):** apply deterministic formatting and correct the real defects. Keeps gates meaningful; touches a number of files but no behavior change for formatting.
- **B — Weaken config, add new suppressions/baselines to hide defects (rejected):** hides debt, contradicts the docs that claim green gates, and violates the engineering rules.
- **C — Hybrid (chosen for detekt):** fix the small genuine findings in code; regenerate the project's *existing, stale* baseline for long-standing structural debt in 3,000-line Compose files, document it, and keep the gate strict for new findings. No threshold bump and no blanket new suppression.

**Ads Remote Config**
- **A — Restore template keys from `DefaultAdConfig` + parity tests (chosen):** keeps remote tunability and removes template/code drift.
- **B — Rely only on in-code defaults (rejected):** would make the remote kill switch inert and leave the docs false.
- **C — Console-only edit (rejected):** the repo template would remain wrong and unreviewable.

**Notifications**
- **A — In-method, SDK-gated checks using the existing `NotificationPermissionManager` pattern + tests (chosen).**
- **B — `@SuppressLint("MissingPermission")` (rejected):** there is no precedent for it in this codebase and it hides real gaps.
- **C — Delete `fireNow()` (rejected):** it is a documented PRD §32 debug hook; deletion needs its own decision.

## Design details

### 1. ktlint

**Root cause (measured):** `ktlint-gradle 12.1.1` resolves ktlint engine 1.0.1, whose default code style changed to `ktlint_official`. `.editorconfig` never pins a style, and `android.set(true)` in `app/build.gradle.kts` is inert for ktlint ≥ 0.49 (verified in plugin bytecode; there is no `--android` flag in the 1.0.1 CLI). The tree is actually closest to `ktlint_official` (`gradle.properties` already says `kotlin.code.style=official`), but the config claims Android style. With the effective style: **4,295 findings** — 4,189 in 94 main files and 106 in 18 test files. (Earlier reports of "121" were the txt report's line count, not findings.) The 1.0.6 run only reported test files because that source-set task failed first and Gradle skipped the rest; main was never checked. The same gate failed on `main` on 2026-09-04, so this is pre-existing drift, not a release regression.

**Fix:**
1. Pin `ktlint_code_style = ktlint_official` in `.editorconfig` under `[*.{kt,kts}]`; keep the existing `ktlint_standard_*` disables. Remove the misleading `android.set(true)` from `app/build.gradle.kts`, replacing it with a comment that style is pinned in `.editorconfig`.
2. Run `./gradlew :app:ktlintFormat` **once**, then `:app:ktlintCheck` twice to prove idempotence. Expected touch set: 112 Kotlin files (94 main, 18 test); build scripts are already clean. Manually wrap the 9 `max-line-length` findings that are not autocorrectable.
3. Commit formatting as a separate, diff-only change (no logic edits) to keep review and conflict surface explicit.
4. Do **not** use `ignoreFailures`, test-source exclusions, or a style that produces more findings (`intellij_idea` 6,813; `android_studio` 9,674).

Risk: this is a large mechanical diff concentrated in `PuzzleBoard.kt`, `GameScreen.kt` and `LevelSelectScreen.kt`. Compile plus Robolectric UI/screenshot tests are the guard that formatting did not change behavior.

### 2. detekt

**Root cause:** the findings are genuine debt, not threshold noise. `config/detekt/detekt.yml` is already 25–40% more relaxed than detekt 1.23.7 defaults and `maxIssues` is 0. The configured baseline `app/detekt-baseline.xml` (115 entries) was last regenerated on 2026-08-31, 49 commits and 368 files ago; signature drift means 25 previously baselined findings no longer match and 36 findings have no entry, giving **61 weighted issues** on dev1.0.7 (59 on 1.0.6; +2 are `LongMethod`s in the new `UpdateDownloadBanner.kt`). A second, unreferenced `config/detekt/baseline.xml` (91 entries) is an ownership trap.

**Fix:**
1. Fix the 9 small, unambiguous findings in code: delete dead private `drawHole` (`PuzzleBoard.kt:2800`), `drawCrown` (`LevelSelectScreen.kt:1992`) and `stackFor` (`LevelAuditTest.kt:85`); drop unused `accentBottom` (`UpdateIllustration.kt:53`); split `UpdateSheetTokens`/`UpdateOrbSymbol` into correctly named files; wrap the four 165–168-character lines at `PuzzleBoard.kt:1846-1849`.
2. `PhysicsEngine.isPassable(rotation)` (`PhysicsEngine.kt:338`): **investigation completed during planning** — `TileType` has no one-way tiles, `rotation` is unused in the function body, and the stale KDoc claims a `direction` parameter that does not exist. There is no latent gameplay bug. Remove the unused parameter from the declaration and all 5 call sites, correct the KDoc, and add a physics test asserting passability is rotation-invariant (no behavior change).
3. Regenerate the **existing** `app/detekt-baseline.xml` with detekt's baseline task as its own reviewable commit. This restores the project's existing debt mechanism rather than adding a new suppression; the accepted structural debt (22 `LongMethod`, 10 `CyclomaticComplexMethod`, 8 `LongParameterList`, etc., in 3,000-line Compose files such as `GameScreen.kt` / `PuzzleBoard.kt`) is explicitly documented, with a follow-up item for decomposition. A full refactor of those files is not release-blocking and is out of scope here.
4. Delete the unreferenced `config/detekt/baseline.xml` so nobody regenerates the wrong file. No threshold bump and no blanket `@Suppress` for the structural findings.

This baseline decision is called out explicitly for approval because it accepts existing debt; it does not add a new suppression mechanism and the gate still fails on any new finding.

### 3. Lint: missing translations (10 errors → 20 strings)

Add the 10 journey/map strings to `values-de/strings.xml` and `values-es/strings.xml`, preserving exact positional format args (`%1$02d`, `%2$s`, `%1$d/%2$d`) and reusing existing terminology (`WEITER`/`CONTINUAR`, `SPIELEN`/`JUGAR`, `WELT`/`MUNDO`, `VOLLSTÄNDIG`/`COMPLETO`). Root cause: strings added by commit `69f3453` (2026-08-31) were never localized; a parity audit found exactly these 10 gaps and no others.

Add `app/src/test/java/com/littlebridge/turn/presentation/StringResourceParityTest.kt`: a pure-JVM test that parses the three `strings.xml` files and asserts key-set equality plus identical positional format-argument sequences. This prevents recurrence without relying on lint alone.

### 4. Lint: notification permission (3 errors on dev1.0.7)

Lint only recognizes a guard inside the method that calls `notify()`. Make each posting method self-guarding with an inline, SDK-gated `ContextCompat.checkSelfPermission(...)` check:

- `LocalNudgeWorker.fireNotification()`: return `Boolean` from the posting method; skip `persistence.recordNotification()` and `analytics.logFired()` when nothing was posted; always keep the `scheduleNext()` early-outs intact.
- `LocalNudgeScheduler.fireNow()`: guard before building the notification and before recording state.
- `UpdateNotifier.post()`: add the inline guard (its `canNotify()` caller-side check is invisible to lint); keep `canNotify()` for the existing early-outs.

Use the existing `NotificationPermissionManager.hasPermission()` in `LocalNudgeWorker.doWork()` in place of the unguarded `checkSelfPermission`. This also fixes a real functional bug: `POST_NOTIFICATIONS` resolves to DENIED on API 26–32, so nudges and daily reminders currently never fire there. `DailyReminderWorker.showNotification()` gets the same SDK-gated treatment. **This changes user-visible behavior on pre-13 devices (nudges start working) and is explicitly part of this design's approval.**

Add Robolectric tests for `NotificationPermissionManager.hasPermission()` at SDK 30 (true) and 33 (denied/granted), plus a worker test for the denied-permission path if it can be written with existing dependencies.

### 5. Ads Remote Config template and coverage

- Regenerate `remoteconfig.json` with all keys read by `AdRemoteConfig`: 23 global keys plus `placement_<name>_enabled|_cooldown|_max_session|_max_day` for each of the 13 `AdPlacement` entries (75 parameters total), with `defaultValue` values taken verbatim from `DefaultAdConfig`. Update the stale "47 keys" comment in `AdRemoteConfig.kt`.
- Add `RemoteConfigTemplateTest` asserting that every key the app reads is present in the checked-in template **with the exact `defaultValue` and `valueType` expected from `DefaultAdConfig`** (a generated fixture covering all 75 keys, not a type-only check). This locks template/code parity and catches a wrong kill-switch default.
- Extract the parsing of `FirebaseRemoteConfig` values behind a tiny read-only abstraction so `parseRemoteConfig` can be unit-tested with a fake. Tests prove: missing/static keys yield in-code defaults; published remote values win; defaults from a real Firebase template are respected. Production behavior must stay identical.

### 6. CI and documentation

- `.github/workflows/ci.yml`: broaden `push`/`pull_request` filters to `main`, `development/**`, `release/**`. The workflow's **enabled/disabled state is external** and is not changed here; enabling it needs approval.
- `docs/IMPROVEMENT_TASKS.md`: correct the claims that CI runs all pre-release checks on every push/PR and that ktlint/detekt both pass, so the doc records actual current state after the fixes.
- `docs/STAGED_ROLLOUT.md` and the version comment in `app/build.gradle.kts`: replace the `major*10000+minor*100+patch` formula with the scheme actually used (`1.0.6` → 7, `1.0.7` → 8: a monotonically increasing integer bumped with each versionName), and note that published codes cannot be reused. Do **not** change `versionCode = 8`.
- Add `docs/RELEASE_NOTES.md` with a 1.0.7 draft covering the ads fallback fix, flexible-update UX, localization, and notification correctness.

## Verification plan

| Check | Command | Expected |
|---|---|---|
| Formatting | `./gradlew :app:ktlintCheck` (twice, after `:app:ktlintFormat`) | exit 0 both times (idempotent) |
| Static analysis | `./gradlew :app:detekt` | exit 0 with the regenerated baseline; no new entries |
| Build | `./gradlew assembleDebug` and `./gradlew :app:assembleRelease` | exit 0 (release unsigned locally — signing secrets absent) |
| Tests | `./gradlew testDebugUnitTest` | exit 0, including new tests and Robolectric UI/screenshot tests |
| Release lint | `./gradlew :app:lintRelease` | exit 0, zero errors |

Additional: grep the lint report for `MissingTranslation`, `MissingPermission`, `NotificationPermission` → no entries. Gate sanity: in a scratch copy, introduce a trailing space in one test file and confirm `ktlintCheck` fails. Confirm `git status` shows only intended files. No device is attached, so visual checks of long German strings and on-device notification behavior remain **UNVERIFIED** and must be listed as such in the delivery report.

## Risks

- Long German labels in the journey ribbon/badges may overflow; English has no `maxLines` on the ribbon. Shorter fallbacks are documented in the lint investigation; a device screenshot is needed to decide.
- Fixing the pre-13 permission gate makes nudges start firing on API 26–32 — intended, but user-visible.
- Adding 75 Remote Config parameters could conflict with a live console template that has manual edits; the repo change does **not** deploy anything.
- detekt fixes may touch large Compose files; keep changes scoped to reported findings.
- Regenerating the baseline accepts 61 findings as existing debt; the gate must still fail on new entries, and the decomposition of `GameScreen`/`PuzzleBoard` remains an open follow-up.
- Formatting 94 main files is a large diff; compile plus Robolectric tests are required before trusting it.

## Proposed ownership (no overlapping edits)

- Source formatting, detekt config/fixes, CI YAML, docs/release notes: orchestrator.
- Translations + notification permission code + their tests: `android-engineer`.
- Remote Config template + parse abstraction/tests: `general` or `backend-engineer`.

## Success criteria

All five gates green on `development/1.0.7`; new regression tests pass; no new lint suppressions, disabled tests, or raised thresholds (existing detekt debt explicitly re-baselined as documented); docs and CI YAML match reality; zero external/account actions taken.
