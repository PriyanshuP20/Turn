# Release Notes

This file holds the release notes for each version. Play Store notes are
plain text and should be trimmed from the section below before upload.

---

## 1.0.7 (draft)

> **DRAFT — NOT RELEASED.** This section describes work landed on
> `development/1.0.7` as of 2026-11-28. No release branch has been cut, the
> version has not been uploaded to Play, and the wording below is subject to
> change until the release is cut and signed off.

> **Doc review 2026-11-29:** still a draft; no release branch/tag/upload has
> been made. The publish checklist at the bottom remains open and is tracked in
> `docs/2026-11-29-todo.md`.

- `versionName`: `1.0.7`
- `versionCode`: `8`

### Fixed

- **Ads no longer silently disappear after a successful Remote Config fetch.**
  A key missing from the template previously resolved to `false`, which turned
  ads off on devices whose fetch succeeded while leaving them on elsewhere.
  Missing, static keys now fall back to the in-code defaults; published remote
  values still win, so the remote kill switch is unchanged.
- **Restored the ads Remote Config template to 75 keys**, matching every key the
  app reads and the defaults in `DefaultAdConfig`. Template/code parity and the
  missing-key fallback are now covered by unit tests.
- **Daily nudges and reminders work on Android 8–12 (API 26–32).** Notification
  posting is now guarded by an SDK-aware permission check: `POST_NOTIFICATIONS`
  is only required on Android 13+, where a denied permission correctly skips
  posting (and no longer records a nudge that was never shown).
- **Notifications, including the flexible-update one, cannot post without
  permission on Android 13+.** The guards cover local nudges, daily reminders
  and the update notification.
- **Malformed custom levels are skipped instead of crashing the game.**
  Unknown entity types/colors or out-of-bounds entities are now rejected when
  loading saved custom levels. Older custom/community payloads that use them
  may disappear from the collection; re-import an updated payload to play them.

### Improved

- **Soft-update downloads now show progress.** After accepting a flexible
  update, an in-app banner reports download progress, a restart prompt appears
  when the download completes, and a low-importance system notification keeps
  progress visible after leaving the app. Download state is recovered if the
  process dies, and the install listener is registered before the flow starts.
- **German and Spanish journey screens are fully translated.** The ten journey
  and world-map strings that were missing from `values-de` and `values-es` are
  now localized, with a parity test that fails when locales drift apart.

### Under the hood

- **Static analysis gates restored and verified locally.** ktlint is pinned to
  `ktlint_official` and the sources are formatted to it; `:app:lintRelease`
  reports zero errors; `:app:detekt` uses the project's existing baseline
  mechanism, refreshed in this release-readiness pass, to accept long-standing
  structural debt in the large Compose files while still failing on new
  findings. No thresholds were relaxed and no tests were disabled.
- **Rotation invariance is pinned by a test** after removing an unused rotation
  parameter from the passability check; no gameplay behaviour changed.
- **CI triggers now cover `main`, `development/**` and `release/**`** for both
  pushes and pull requests. The workflow itself remains disabled at the GitHub
  level until it is explicitly enabled.
- **Release signing now fails closed.** `assembleRelease`/`bundleRelease` refuse
  to run without a valid upload keystore; debug signing is no longer selected by
  a task-name substring. Keyless baseline-profile work requires the explicit
  `-Pturn.measurementSigning=true` opt-in. CI asserts fail-closed behaviour and
  verifies that a release APK/AAB is genuinely signed with a certificate
  assertion (using a throwaway CI certificate, not the production one).
- **Dependency and toolchain batch refreshed (FX-93):** Firebase BoM, Google
  Mobile Ads, UMP, Credential Manager, AndroidX/KotlinX and the lint plugins
  were upgraded in one reviewed batch; the Gradle distribution checksum is
  pinned and the Gradle wrapper is validated in CI. Broad R8 keep-all rules
  were narrowed to app-owned reflection targets.
- **Frame-time gate is now measurement-aware (FX-72):** it reports
  `compilationMode` and P50/P90/P95. Uncompiled `run-from-apk` runs are
  advisory; the 30 ms P95 threshold is unchanged and enforced for compiled runs.
  No baseline profile was fabricated or generated in this pass.

---

## Template for future releases

```
## <versionName> (<status>)

### New
- ...

### Improved
- ...

### Fixed
- ...
```

Checklist before publishing:

1. Replace the draft marker with the release date and rollout stage.
2. Keep user-facing bullets short; move internal work under "Under the hood"
   and omit it from the Play Store listing if space is tight.
3. Confirm the notes match the commits on the release branch, not just the
   development branch.
