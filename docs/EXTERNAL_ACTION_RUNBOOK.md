# External Action Runbook (turn 1.0.7)

> **Doc review 2026-11-29:** no external action has been performed. This is the
> authoritative checklist; open items are duplicated in
> `docs/2026-11-29-todo.md` for tracking. Current HEAD: `ec209b1`.

**Scope:** actions that cannot be performed from this checkout: Play Console
listing/Data safety, Firebase Remote Config publish, Firestore rule/index
deployment, Cloud Functions + App Check + server-side purchase verification,
and GitHub workflow enablement. **None of these actions were performed by the
audit-remediation work**; local code, tests and documentation are ready, but
every item below still requires an authorized human with console access.

Project: Firebase `turn-b4f1c` (`.firebaserc`), Android application id
`com.littlebridge.turn`, versionCode 8 / versionName 1.0.7. Locale set: en/es/de.

All Gradle commands need:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21)
ANDROID_HOME="$HOME/Library/Android/sdk"
ANDROID_SDK_ROOT="$ANDROID_HOME"
```

---

## 0. Preconditions (run before any console change)

```bash
# Five local gates; must be green on the release commit.
./gradlew :app:ktlintCheck :app:detekt :app:lintRelease assembleDebug testDebugUnitTest --no-daemon

# Remote Config template parity (93 keys, exact types/defaults).
./gradlew testDebugUnitTest --tests '*RemoteConfigTemplateTest' --no-daemon

# Firestore rules emulator (Node harness; dev-only dependencies already pinned).
firebase emulators:exec --project demo-turn --only firestore "npm --prefix rules-tests test"

# Frame gate: KNOWN FAILURE on SM-X115 (~55 ms P95 vs 30 ms threshold).
# check_frame_time.py reports compilationMode + P50/P90/P95. Uncompiled
# run-from-apk results are ADVISORY; the 30 ms threshold is unchanged and is
# enforced for compiled runs (or FRAME_GATE_STRICT=1). Do not claim a green
# performance gate until a compiled, same-device run passes.

# Release signing (fail-closed since FX-62):
./gradlew :app:validateSigningRelease bundleRelease
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
```

Known honest limitations to carry into the release decision:

- Baseline-profile generation is UNVERIFIED (`BaselineProfileRule` rejects the
  SM-X115 `pm dump-profiles` output); no `baseline-prof.txt` was fabricated.
  Generation is an external device action:
  `./gradlew :app:generateBaselineProfile -Pturn.measurementSigning=true`;
  the plugin writes only to `app/build/` (`saveInSrc=false`). A reviewed
  profile must be committed as `app/src/main/baseline-prof.txt` to become active.
- The frame gate is intentionally still RED locally; the 30 ms threshold was
  not changed.
- `gradle/verification-metadata.xml` is a committed scaffold with
  `verify-metadata=false`. Dependency verification is NOT active until a
  central `./gradlew --write-verification-metadata sha256 help` run populates
  it; the wrapper `distributionSha256Sum` and CI wrapper-validation are the
  active supply-chain controls today.
- On-device notification smoke requires POST_NOTIFICATIONS to be granted. If
  UiAutomation is busy: `adb -s <device-id> shell pm grant com.littlebridge.turn android.permission.POST_NOTIFICATIONS`.

---

## 1. Play Console listing and Data safety

1. Build the signed release AAB (requires `keystore.properties`, never committed):
   ```bash
   ./gradlew clean :app:validateSigningRelease bundleRelease --no-daemon
   # artifact: app/build/outputs/bundle/release/app-release.aab
   # Without a valid keystore both assembleRelease and bundleRelease fail closed.
   keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
   ```
2. Play Console → **Test and release → Production → Create release** (or start
   with Internal testing). Upload the AAB; confirm the version code is 8 and
   that Play accepts it (published codes cannot be reused).
3. Store listing assets already in the repository:
   - Icon: `playstore/icon_512.png` / `playstore/icon_1024.png`
   - Feature graphic: `playstore/feature_graphic.png`
   - Phone screenshots: `playstore/screenshots/`
   - Short/long description and release notes: `docs/RELEASE_NOTES.md`
   - Privacy policy URL: host `privacy-policy.html` at a stable public HTTPS URL
     and paste that URL into the listing. Update any placeholder domain first.
4. **Policy and programs → App content**: complete the questionnaire honestly.
   The app has ads (AdMob), Google sign-in, in-app purchases, Firebase
   Analytics/Crashlytics/Installations and a WebView-free, UGC-backed community
   feature (report/block paths and rules are in `firestore.rules`). Target
   audience is not child-directed; the ad SDK TFCD/TFUA flags are published as
   `false` in `remoteconfig.json` and remain configurable.
5. **Data safety** form (mirror the shipped SDKs, not the old "no ads/no
   tracking" marketing copy):
   - Collected/shared: email, display name and profile photo (Google sign-in);
     app activity and gameplay events (Firebase Analytics); crash/diagnostic
     data (Crashlytics); purchase token/entitlement state (Play Billing and the
     entitlement DataStore); advertising identifiers and ad interaction data
     (AdMob); Firebase installation/app identifiers.
   - Purposes: app functionality, analytics, advertising, crash remediation.
   - Shared with third parties: Google (Firebase, AdMob, Play Billing) under
     their respective terms. No sale of data.
   - Encryption in transit: yes (TLS). Deletion: in-app Settings → Account →
     account-deletion request opens a pre-filled email to the support inbox;
     there is **no** self-serve server-side deletion endpoint yet — do not
     claim automatic deletion. Cloud-save deletion follows the reset-epoch
     flow, not a Firestore document wipe.
   - Ads: ads are served; personalization is opt-in only and currently no
     first-party opt-in UI is wired, so ad requests carry `npa=1` (non-personalized).
     UMP/consent must succeed before any ad request; when UMP is unavailable all
     ads are suppressed.
6. Set the staged rollout per `docs/STAGED_ROLLOUT.md` (10% → 50% → 100%, with
   the 99.5% crash-free gate). Halt and bump versionCode for any hotfix.

---

## 2. Publish the Firebase Remote Config template

The checked-in `remoteconfig.json` contains all 93 parameters: 75 ads parameters
(23 global + 13 × 4 placement keys) + 18 update/monetization/notification
parameters. It is **not** live until published.

1. Verify locally: `./gradlew testDebugUnitTest --tests '*RemoteConfigTemplateTest' --no-daemon`
   (asserts all 93 keys, types and defaults).
2. Authenticate and select the project:
   ```bash
   firebase login
   firebase use turn-b4f1c
   gcloud auth login   # REST publish needs an OAuth token with Firebase Remote Config admin
   ```
3. Read the current live template and its ETag, then PUT the checked-in template
   with `If-Match` (prevents clobbering someone else's concurrent edit):
   ```bash
   PROJECT=turn-b4f1c
   URL="https://firebaseremoteconfig.googleapis.com/v1/projects/$PROJECT/remoteConfig"
   TOKEN=$(gcloud auth print-access-token)
   ETAG=$(curl -sS -H "Authorization: Bearer $TOKEN" "$URL" | python3 -c 'import json,sys; print(json.load(sys.stdin)["etag"])')
   curl -X PUT "$URL" \
     -H "Authorization: Bearer $TOKEN" \
     -H 'Content-Type: application/json; charset=UTF-8' \
     -H "If-Match: $ETAG" \
     --data-binary @remoteconfig.json
   ```
   The response contains the new `etag` and an `updateTemplate` result. Save
   that version number in the release record.
4. Verify with `curl -sS -H "Authorization: Bearer $TOKEN" "$URL"` that the
   published defaults match the local file, especially `ads_enabled`,
   `force_update_version`, `soft_update_version`, and all five `noti_*_text`
   values. Release builds use a 1 h minimum fetch interval; debug builds use 0.
   Use a debug build for immediate QA of a newly published template.
5. Rollback if a published value misbehaves: find the version with
   `firebase remoteconfig:versions:list --project turn-b4f1c` and roll back to
   the previous version number (or re-PUT the last known-good template with its
   ETag). Never edit production values directly in the console without
   recording the new defaults back into `remoteconfig.json` — the parity test
   is the drift alarm.

---

## 3. Deploy Firestore rules and indexes

The app writes leaderboard, community and cloud-save documents from the client.
The checked-in `firestore.rules` and `firestore.indexes.json` are **not** live
until deployed.

1. Re-run the emulator suite (must be green before deploy):
   ```bash
   firebase emulators:exec --project demo-turn --only firestore "npm --prefix rules-tests test"
   ```
   The harness is Node-only; its `@firebase/rules-unit-testing` and `firebase`
   packages are dev-only with a pinned `rules-tests/package-lock.json`. No new
   Gradle dependency was introduced.
2. Preview the deploy target set:
   ```bash
   firebase use turn-b4f1c
   firebase deploy --only firestore:rules,firestore:indexes --project turn-b4f1c --dry-run
   ```
   (`--dry-run` is available on recent firebase-tools; if the installed CLI
   rejects it, inspect `firebase.json` instead — it points at `(default)`
   database in `nam5`, `firestore.rules` and `firestore.indexes.json`.)
3. Deploy:
   ```bash
   firebase deploy --only firestore:rules,firestore:indexes --project turn-b4f1c
   ```
4. Verify in the Firebase console → Firestore → Rules that the published rules
   hash matches the local file, and that the `scores` collection-group index
   (`moves ASC`, `submittedAt ASC`) is `Enabled` (index builds may take minutes).
5. Post-deploy smoke on a network-connected device: submit a daily score,
   browse community levels, toggle a like and submit a rating. Negative checks
   (unauthenticated read, writing another uid's document, fabricated score,
   client-controlled `submittedAt`) are already covered by the emulator suite
   and must not be attempted against production with test accounts that leave
   data behind.

---

## 4. Cloud Functions, App Check and server-side purchase verification

None of these exist in the repository yet. They require explicit approval for
new production dependencies and console changes; do not add a service-account
key or any secret to this checkout or the APK.

### 4.1 Server-side purchase verification (authoritative entitlement)

1. Create a Firebase project directory for functions (e.g. `functions/`) with
   Node 20 and `firebase-functions` / `firebase-admin`; register it in
   `firebase.json` under `"functions": {"source": "functions"}`. This adds a
   new production component — obtain approval before merging it.
2. Use the Google Play Developer API with a service account held **only** in
   Cloud Functions environment config (`defineSecret('GOOGLE_PLAY_SERVICE_ACCOUNT')`
   / Secret Manager). The client-side `BillingResultHandler.isPurchaseValid()`
   is provisional only: it checks `PURCHASED && isAcknowledged` and cannot
   detect refunds or revoked tokens.
3. Implement an HTTPS callable `verifyPurchase` that:
   - accepts the purchase token and product id from the signed-in Firebase uid;
   - calls `purchases.products.get` (one-time SKUs) or `purchases.subscriptionsv2.get`
     (subscriptions) with the service account;
   - checks `purchaseState` / `paymentState`, expiry and product id against the
     allow-list in `BillingProducts`;
   - writes the authoritative entitlement to Firestore keyed by uid, and only
     then returns success;
   - rejects tokens from a different uid/package and handles refunds by
     revoking the server entitlement.
4. Wire the app to call the function after `EntitlementManager.handleNewPurchase`
   grants provisional access, and on resume/launch before trusting the 24 h
   offline cache. A definitive invalid response must revoke immediately; an
   unreachable function must not extend the grace window. This mirrors the
   existing `withinGrace` contract (`delta in 0L..OFFLINE_GRACE_MS`).
5. Deploy only after emulator/unit tests for the callable exist:
   ```bash
   firebase deploy --only functions --project turn-b4f1c
   ```
   Then verify with a sandbox/license-tester purchase: valid token grants,
   revoked token and refund revoke, wrong product id is rejected.

### 4.2 App Check

1. Firebase console → **App Check** → register the Android app with the
   **Play Integrity** provider using the release signing certificate's
   SHA-256 from Play Console → App signing. Register a separate **debug**
   provider for local builds and CI/emulators using the debug keystore SHA-256.
2. Add the approved Firebase App Check Play Integrity dependency to the app and
   activate it in `TurnApplication` before Firebase Auth/Firestore/Remote Config
   calls. Passing a debug provider in release builds is forbidden. This is a
   new production dependency and needs explicit sign-off.
3. Start in **monitoring/optional enforcement** mode for Firestore, the
   `verifyPurchase` callable and Remote Config. Watch request metrics for at
   least one release cycle; then switch to enforced. Keep a documented debug
   token rotation path for QA devices.
4. Verify: a device with a valid integrity token can read/write its own
   Firestore docs and call the callable; an unregistered client is rejected
   after enforcement. Do not enforce before the release SHA is registered,
   or production installs will lose cloud save and entitlement checks.

---

## 5. Enable the GitHub workflows

`.github/workflows/ci.yml` and `.github/workflows/validate-levels.yml` are
committed with correct triggers, pinned action SHAs and `permissions: contents: read`,
but——as of this document——CI is **disabled at the GitHub level**. This is an
external setting; it cannot be verified or changed from the repository.

1. GitHub → repository **Actions** tab → "CI" workflow → **Enable workflow**.
   Repeat for "Validate Community Levels" if the hourly cron job is wanted.
   Require admin permission; record who enabled it and when.
2. Confirm `Settings → Secrets and variables → Actions` contains
   `TURN_API_URL` and `VALIDATION_API_KEY` before enabling the validate-levels
   workflow (values are passed via `env:`, never interpolated into shell source).
   The `CI` workflow needs no secrets.
3. Trigger a validation run on this branch: push a trivial documentation commit
   or use `Run workflow` (CI now has `workflow_dispatch` too). Check that:
   - `build` validates the Gradle wrapper, runs ktlint, detekt, assembleDebug,
     testDebugUnitTest, the explicit `*RemoteConfigTemplateTest` parity gate,
     lintRelease, the fail-closed signing assertion, a signed-artifact build
     with a throwaway CI certificate, and the baseline-profile input check;
   - `firestore-rules` runs the 14 emulator rules tests from the pinned
     `rules-tests/package-lock.json`;
   - `performance` boots the Pixel 7 x86_64 API-36 emulator with KVM, runs
     `:benchmark:connectedBenchmarkBenchmarkAndroidTest` and
     `python3 scripts/check_frame_time.py`.
4. **Expected result:** the performance job reports the frame gate as ADVISORY
   for uncompiled `run-from-apk` measurements and does not block on the 30 ms
   threshold in that state. The threshold itself is unchanged and is enforced
   for compiled runs or when the repository variable `FRAME_GATE_STRICT=1` is
   set. A compiled, same-device before/after run is still required before the
   gate can be authoritative; do not relax the threshold or disable the job.
   A passing `build` job does not imply a passing performance gate.
5. If the organization disallows privileged emulators in hosted runners, use a
   self-hosted runner with `/dev/kvm` or an approved device farm; keep the gate
   and the threshold unchanged.

---

## Verification record to keep after each action

For each item, record: date, actor, project/branch, command or console path
used, resulting version/hash/ETag, and the observed verification result. Items
that were not performed must stay `UNVERIFIED` in the final report — a green
local Gradle run is not evidence that any console action happened.
