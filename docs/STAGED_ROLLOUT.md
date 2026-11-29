# Play Staged Rollout Workflow (task 4.11)

> **Doc review 2026-11-29:** code/gates status is current; the Macrobenchmark
> frame gate is still RED on SM-X115 (~55 ms P95 vs 30 ms). Release actions are
> external and collected in `docs/2026-11-29-todo.md`.

## Overview

This document describes the staged rollout process for publishing Turn to
Google Play. The workflow ensures that each release reaches users gradually,
with crash-free gates at each stage.

## Versioning

- **versionCode**: a monotonically increasing integer, incremented with each
  `versionName` release (`1.0.6` → 7, `1.0.7` → 8). It is not derived from the
  semantic version.
- **versionName**: `major.minor.patch` (semantic, for display)

Each release MUST bump both `versionCode` and `versionName` in
`app/build.gradle.kts`.

**Published version codes cannot be reused.** Play rejects any upload whose
`versionCode` is not strictly greater than every code already published for the
app, including codes shipped to closed or internal tracks. A rollback or hotfix
therefore also needs a fresh, higher `versionCode` — you cannot re-upload an
earlier build or reuse a number.

## Pre-release Checklist

Before starting a rollout:

1. **All release checks pass** on the release branch (run these locally while
   the CI workflow is disabled locally; see `docs/EXTERNAL_ACTION_RUNBOOK.md`
   for exact enablement):
   - `./gradlew :app:ktlintCheck`
   - `./gradlew :app:detekt`
   - `./gradlew assembleDebug`
   - `./gradlew testDebugUnitTest`
   - `./gradlew testDebugUnitTest --tests '*RemoteConfigTemplateTest'`
   - `./gradlew :app:lintRelease`
   - Firestore rules (emulator):
     `npx --yes firebase-tools@14 emulators:exec --project demo-turn --only firestore "npm --prefix rules-tests test"`
   - Record the Macrobenchmark frame-gate result. `scripts/check_frame_time.py`
     reports `compilationMode` and P50/P90/P95. Uncompiled `run-from-apk`
     measurements are ADVISORY (non-blocking) because they are not comparable
     to the threshold; the 30 ms P95 threshold is unchanged and is enforced for
     compiled runs (or with `FRAME_GATE_STRICT=1`). The existing SM-X115 result
     is ~55 ms P95 with no same-device baseline — do not claim a green
     performance gate until a compiled, compatible device run passes.

2. **Release build succeeds with the real upload keystore**:
   ```bash
   # keystore.properties must exist and point at the upload keystore.
   ./gradlew :app:validateSigningRelease assembleRelease bundleRelease
   ```
   Only with a valid keystore does `assembleRelease` produce a signed APK at
   `app/build/outputs/apk/release/app-release.apk`, and `bundleRelease` produce
   the signed AAB at `app/build/outputs/bundle/release/app-release.aab` — the
   AAB is the artifact to upload to Play. Without `keystore.properties` both
   tasks now fail closed (no unsigned or debug-signed "release" is emitted).
   CI additionally builds with a throwaway certificate and asserts the APK/AAB
   certificate identity; that CI artifact is **not** uploadable to Play.

3. **Device smoke test** passed on at least:
   - Phone (portrait)
   - Tablet (portrait). Landscape is explicitly unsupported (orientation is
     locked) — do not list it as a smoke target.
   - Fresh install + upgrade from previous version

4. **Release notes** written in `docs/RELEASE_NOTES.md`

## Staged Rollout Stages

| Stage | Rollout % | Duration | Gate |
|-------|-----------|----------|------|
| 1     | 10%       | 24 hours | Crash-free rate ≥ 99.5% |
| 2     | 50%       | 48 hours | Crash-free rate ≥ 99.5% |
| 3     | 100%      | —        | — |

### Stage 1: 10% rollout

1. Upload the signed AAB to Play Console:
   ```bash
   ./gradlew bundleRelease
   ```
   The AAB is at `app/build/outputs/bundle/release/app-release.aab`.

2. Create a new release in Play Console → Production → Create release.

3. Upload the AAB, add release notes, set rollout to **10%**.

4. Review and roll out.

5. Monitor for 24 hours:
   - **Android Vitals** → Crashes & ANRs
   - Crash-free rate must be ≥ 99.5%
   - No new crash types introduced

### Stage 2: 50% rollout

If Stage 1 gates pass:

1. Edit the existing release in Play Console.
2. Increase rollout to **50%**.
3. Monitor for 48 hours with the same gates.

### Stage 3: 100% rollout

If Stage 2 gates pass:

1. Edit the release and increase to **100%**.
2. Monitor for 1 week post-rollout.

## Rollback Plan

If any stage fails the crash-free gate:

1. **Halt the rollout** in Play Console (set to 0% or pause).
2. **Identify the root cause** from crash reports.
3. **Fix and test** the issue locally.
4. **Bump versionCode** and start a new release from Stage 1.

## Automation

The CI workflow (`.github/workflows/ci.yml`) is configured to run these checks
on pushes and pull requests targeting `main`, `development/**` and `release/**`.
As of this document the workflow is **disabled at the GitHub level** (external
state, not verifiable from the checkout). It does not run until explicitly
enabled — exact steps are in `docs/EXTERNAL_ACTION_RUNBOOK.md`. Until then, run
the checks locally before a release. A future workflow can automate the AAB
build and upload via the Play Console API.

### Manual AAB build for release

```bash
# 1. Ensure keystore.properties is present with the real upload signing config.
#    Without it, step 2 fails closed.
# 2. Validate the signing config and build the release AAB:
./gradlew :app:validateSigningRelease bundleRelease

# 3. Verify the AAB certificate identity (must match Play App Signing):
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab

# 4. Verify the AAB:
bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab --output=app.apks --connected-device

# 5. Upload app-release.aab to Play Console.
```

## Release Notes Template

```
## [versionName]

### New
- ...

### Improved
- ...

### Fixed
- ...
```
