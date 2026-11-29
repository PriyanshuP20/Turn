# Third-party notices for the Turn Android app (2026-11-29)

This file is the source of truth for the licence texts that accompany the
shipped app. It is prepared for the in-app **Licenses** screen, which is
UI-owner work (FX-93). No licence text was invented: the full texts are checked
in next to this file.

## Bundled fonts — SIL Open Font License 1.1

| Asset | Family | Licence | Full text |
|---|---|---|---|
| `app/src/main/res/font/inter.ttf` | Inter | OFL 1.1 | `docs/licenses/OFL-Inter.txt` |
| `app/src/main/res/font/space_grotesk.ttf` | Space Grotesk | OFL 1.1 | `docs/licenses/OFL-SpaceGrotesk.txt` |

The OFL requires the licence and copyright notice to accompany the font when
it is redistributed. The texts above must therefore be shipped with the APK,
not only referenced from documentation — see the open item below.

## Apache License 2.0 components

Full text: `docs/licenses/LICENSE-APACHE-2.0.txt`.

Open-source components used by the app that are published under Apache 2.0
include (non-exhaustive; regenerate the full list with a dependency licence
report before publication):

- Kotlin standard library, `kotlinx-coroutines`, `kotlinx-serialization`
- AndroidX (`core`, `appcompat`, `activity`, `lifecycle`, `navigation`,
  `datastore`, `work`, `compose`, `credentials`, `benchmark`, `test`)
- Firebase Android SDK open-source modules (`firebase-auth`,
  `firebase-firestore`, `firebase-config`, `firebase-analytics`,
  `firebase-crashlytics`)
- Coil (`coil-compose`)

## Components under other terms

- Google Mobile Ads (legacy `play-services-ads`), User Messaging Platform,
  Google Play Billing, Play In-App Updates and Google Play services:
  proprietary Google SDK terms, not Apache 2.0. Link to the published terms;
  do not relabel them as Apache.
- Test-only: JUnit 4 (EPL 1.0), Robolectric (MIT), Firebase rules-test harness
  packages (MIT/Apache as declared in `rules-tests/package-lock.json`).

## Open items for other owners

1. **UI owner:** add a Licenses screen/row that renders the two OFL texts and
   the Apache 2.0 text from this directory (or their in-app copies), and link
   the proprietary SDK terms. This is the UI half of FX-93.
2. **Release owner / UI owner:** copy `docs/licenses/OFL-Inter.txt`,
   `docs/licenses/OFL-SpaceGrotesk.txt` and
   `docs/licenses/LICENSE-APACHE-2.0.txt` into `app/src/main/assets/licenses/`
   so the OFL notice actually ships inside the APK. This repository change was
   not made here (outside build/CI ownership).
3. **Release owner:** run a dependency licence report on the final release
   commit and reconcile it with this list before completing the Play Data
   Safety / App content questionnaire.
