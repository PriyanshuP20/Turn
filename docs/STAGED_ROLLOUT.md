# Play Staged Rollout Workflow (task 4.11)

## Overview

This document describes the staged rollout process for publishing Turn to
Google Play. The workflow ensures that each release reaches users gradually,
with crash-free gates at each stage.

## Versioning

- **versionCode**: `major * 10000 + minor * 100 + patch` (monotonic integer)
- **versionName**: `major.minor.patch` (semantic, for display)

Example: `1.2.3` → `versionCode = 10203`, `versionName = "1.2.3"`

Each release MUST bump both `versionCode` and `versionName` in
`app/build.gradle.kts`.

## Pre-release Checklist

Before starting a rollout:

1. **All CI checks pass** on the release branch:
   - `./gradlew :app:ktlintCheck`
   - `./gradlew :app:detekt`
   - `./gradlew assembleDebug`
   - `./gradlew test`
   - `./gradlew lintRelease`

2. **Release build succeeds**:
   ```bash
   ./gradlew assembleRelease
   ```
   The signed APK is at `app/build/outputs/apk/release/app-release.apk`.

3. **Device smoke test** passed on at least:
   - Phone (portrait)
   - Tablet or landscape mode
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

The CI workflow (`.github/workflows/ci.yml`) runs all pre-release checks
on every push and PR. A future GitHub Actions workflow can automate the
AAB build and upload via the Play Console API.

### Manual AAB build for release

```bash
# 1. Ensure keystore.properties is present with signing config.
# 2. Build the release AAB:
./gradlew bundleRelease

# 3. Verify the AAB:
bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab --output=app.apks --connected-device

# 4. Upload app-release.aab to Play Console.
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
