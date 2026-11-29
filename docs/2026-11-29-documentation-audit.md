# TURN — Documentation Audit (2026-11-29)

- **Date:** 2026-11-29
- **Scope:** every Markdown/HTML document in the repository (docs, superpowers
  specs/plans, level docs, landing/website pages, privacy policy, licenses).
- **Code state:** `development/1.0.7`, HEAD `ec209b1`.
- **No production code or level asset was changed by this docs pass.**
  Concurrent mechanics-remediation edits exist in the working tree from a
  separate workstream; they were preserved untouched.

---

## 1. Method

1. Enumerated every document:

   ```text
   docs/*.md
   docs/levels/world_01.md … world_10.md
   docs/superpowers/specs/*.md
   docs/superpowers/plans/*.md
   docs/licenses/*
   landing-page.html
   privacy-policy.html
   website/README.md
   website/public/index.html
   ```

2. Grepped for `TODO`, `FIXME`, `pending`, `not implemented`, `TBD`,
   `coming soon`, unchecked `- [ ]` boxes and status claims.
3. Compared the claims against the current code:
   - `LEVELS_PER_CHAPTER = 10`, `LEVELS_PER_WORLD = 10`
   - 100 playable level assets; worlds 11–20 appended as coming-soon
   - no secret-level filter in level select
   - tile/engine support for holes, ice, switches, doors, coins, portals,
     magnets and wind (P/M/wind unshipped)
   - 15 achievements, 14 characters, editor palette
   - ads/billing/backend classes and 93-key Remote Config template
4. Parsed all 100 level assets and compared sizes, par, balls, colors, coins
   and mechanics against the docs.
5. Solved every level with the real `LevelSolver` and replayed the solution
   through `GameEngine`; used that output to regenerate the per-level docs.
6. Updated completed plan checkboxes where commits/artifacts prove completion;
   left unverified steps open.

The temporary level-dump test used for regeneration was removed. The only
non-doc files in `git status` are the concurrent mechanics workstream; this
audit did not edit them.

---

## 2. Document-by-document result

### 2.1 Root `docs/`

| Document | Prior state | Action taken | Current state |
|---|---|---|---|
| `docs/LEVEL_DESIGN_GUIDE.md` | **Stale.** 20×5 world model, old 30-level par table, wrong examples, implied P/M/wind shipped, omitted current coin/Perfect-Run defects | Rewritten from the 100 assets + engine | Current |
| `docs/WORLD_ELEMENT_REQUIREMENTS.md` | **Stale.** “Not yet implemented,” all worlds 5×5/par 2, wrong per-level table, false monotonicity claims | Rewritten as design contract vs shipped reality; 100-row actual table; corrected gaps | Current |
| `docs/SPEC_10_LEVELS_PER_WORLD.md` | **Stale status.** “Ready for implementation” and pre-change current-state table | Marked implemented; current-state table added; historical change list retained | Current |
| `docs/GENERIC_GAPS.md` | **Historical but read as current.** Claimed ICE/SWITCH do nothing, 2 colors, 30-level campaign, 5-symbol editor, no share/stats | Added 20-row status reconciliation table at top; original audit retained as historical | Current with historical body |
| `docs/PLAYTEST_SOLUTIONS.md` | **Stale.** 2026-09-02 layouts/solutions no longer match assets | Marked historical; points to generated docs | Historical |
| `docs/BACKEND_TRACKER.md` | Current status block; external items open | Added 2026-11-29 review note | Current |
| `docs/ADS_SPEC_PLAN.md` | Top status current; Part C still read as open plan; D.5 checklist stale | Added implementation-history note; ticked D.5 code items; external items remain | Current with historical plan |
| `docs/PREMIUM_USER_FLOW_SPEC.md` | Design spec from 2026-08-30; no implementation status; manual matrix read as code TODO | Added implemented status; marked unchecked manual cases as verification-only | Current |
| `docs/IMPROVEMENT_TASKS.md` | Mostly complete; 6.3 named wrong worlds, 6.7 used `W` for wind, 6.1 had stale follow-up | Corrected those rows; added review note | Current |
| `docs/KNOWN_ISSUES.md` | Historical audit; 280-test note snapshot-only | Added review note; clarified test count is historical | Historical with current status note |
| `docs/STAGED_ROLLOUT.md` | Current; performance gate still RED | Added review note | Current |
| `docs/EXTERNAL_ACTION_RUNBOOK.md` | Current; 93-key count verified | Added review note/HEAD | Current |
| `docs/RELEASE_NOTES.md` | 1.0.7 draft, accurate | Added draft/review note | Current |
| `docs/2026-11-29-todo.md` | New | Collected all pending TODOs with source, priority and status | New |
| `docs/2026-11-29-documentation-audit.md` | New | This report | New |

### 2.2 `docs/levels/`

| Document | Prior state | Action taken | Current state |
|---|---|---|---|
| `world_01.md` … `world_10.md` | **Stale.** Every file described older grids, pars, objects and solutions; “13-section spec” metadata was wrong | Regenerated all 10 files from assets + solver. Each level now has actual grid, objects, solver trace, validation, coin/Perfect-Run status and known issues | Current |

The generated files are `892–1,373` lines per world (`~12,947` lines total).
They are derived from the shipped assets and solver, not hand-written.

### 2.3 `docs/superpowers/specs/`

| Document | Status | Action |
|---|---|---|
| `2026-11-28-audit-remediation-design.md` | Implemented | No content change; behavior matches the implemented audit fixes |
| `2026-11-28-dev107-release-readiness-design.md` | Implemented | No content change; release-readiness work is in HEAD |
| `2026-11-28-home-revamp-design.md` | Implemented | No content change; Home revamp commits and artifacts exist |
| `2026-11-29-mechanics-remediation-design.md` | Approved; implementation in progress (uncommitted) | Kept as the code-level source; corrected HEAD and the 8→15 unreachable-coin count; linked from TODO/fixes |
| `2026-11-29-level-review-remediation-plan.md` | New fixes doc | Extended with §19 docs-reconciliation fixes (FX-44…FX-48) |

### 2.4 `docs/superpowers/plans/`

| Plan | Prior checkboxes | Action | Current state |
|---|---|---|---|
| `2026-11-28-audit-remediation.md` | 60 checked, 4 open | Marked Task 14 gate/device steps 2–4 complete (artifact: `build/ui-verification/smoke/20261128-0435/`); left the whole-branch independent review step open | One open step (TODO-55) |
| `2026-11-28-dev107-release-readiness.md` | 39 open despite being implemented | Marked all steps complete; added status block | Complete |
| `2026-11-28-home-revamp.md` | 16 open despite being implemented/device-verified | Marked all steps complete; added artifact path | Complete |
| `2026-11-29-mechanics-remediation.md` | 35 open | Kept open; added “approved, implementation in progress” status | In progress (TODO-27…33) |

### 2.5 Root/website documents

| Document | Finding | Action |
|---|---|---|
| `landing-page.html` | Said “60+ hand-crafted levels” and “six chapters”; promised skip tokens by completing worlds | Updated to 100 levels / ten worlds; skip-token copy now says the map shows how many tokens you have |
| `PrdDoc/Homepage redesign.txt` | Reference design prompt from before the Home revamp; could read as a current TODO | Marked historical; points to the implemented Home design/plan |
| `website/public/index.html` | Said “13 worlds”; editor copy listed portals, which are not in the palette | Updated to 10 playable worlds; removed portals from editor copy |
| `privacy-policy.html` | Ads/analytics/Crashlytics/Billing/community-not-available disclosures match the shipped SDKs and the hidden community route | No change |
| `website/README.md` | Hosting/deploy/content list is accurate | No change |
| `docs/licenses/*` | License texts, not product docs | No change |

---

## 3. Code evidence used

| Claim | Evidence |
|---|---|
| 10 levels per world | `LevelSelectViewModel.LEVELS_PER_CHAPTER = 10`; `SettingsRepository.LEVELS_PER_WORLD = 10`; `LevelRepository.LEVELS_PER_CHAPTER = 10` |
| 10 playable + 10 coming-soon worlds | `LevelSelectViewModel` appends `comingSoonSections`; `StatsViewModel` appends 10 coming-soon entries |
| No secret-level filter | No `SECRET_LEVEL_ID` in the level-select path; `level_031` is a normal world-4 level |
| 100 assets | 100 `level_*.json` files; `LevelAssetsTest` passes (it still skips L001) |
| 10×10 campaign | 10 worlds × 10 levels; per-world ranges from assets |
| Tiles implemented | `TileType` + `PhysicsEngine` branches for holes, ice, switches, doors, coins, portals, magnets, wind; P/M/wind absent from campaign assets |
| 5 ball colors | Red, blue, green, yellow, neutral in assets and parser |
| 15 achievements | `AchievementRepository` list |
| 14 characters | `CharacterId`: 2 default (Classic Ball, Milo) + 12 ad/premium unlockable |
| Editor palette | `EditorScreen.TOOLS`: R/B/G/Y/N, targets, O, D, I, S, C, wall/erase; no P/M/wind |
| Ads/premium/backend implemented | `data/ads/*`, `data/monetization/*`, `data/sync/*`, `firebase` rules/indexes, 93-key `remoteconfig.json` |
| No code change in this pass | `git status` shows doc edits plus a separate concurrent mechanics workstream; no production file was touched by this audit |

---

## 4. Corrected claims (highest-impact)

1. **World structure:** 10×10, not 20×5. Worlds 11–20 are coming-soon.
2. **Campaign size:** 100 levels, not 30/60.
3. **Par:** actual 2–10; L050 and L085 are inflated (7 vs 5, 10 vs 8).
4. **Mechanics:** ice, switches, doors, coins, bounce, magnets, wind and portals
   are implemented; P/M/wind are experimental and unshipped. The campaign uses
   holes, ice, switches, doors, coins and bounce.
5. **Colors:** five ball colors, not two.
6. **Editor:** palette includes all campaign tiles; no portals/magnets/wind.
7. **Stats/share/meta:** Journey stats, daily share, home revamp and characters
   are implemented; the “no social/meta” claims are historical.
8. **Skip tokens:** the UI supports spending them, but
   `ProgressRepository.awardSkipToken()` has no caller. This is a real open
   issue (FX-45), not a marketing feature.
9. **Docs/levels:** all 10 world files are regenerated; the old
   `PLAYTEST_SOLUTIONS.md` is historical.
10. **Map “perfect”:** means 3★, not Perfect Run. The docs now state this.

---

## 5. Pending work and fixes

- **Fix list:** `docs/superpowers/specs/2026-11-29-level-review-remediation-plan.md`
  (`FX-01…FX-48`).
- **TODO list:** `docs/2026-11-29-todo.md` (`TODO-01…TODO-132`), grouped by
  level data, gameplay, tests, mechanics remediation, external actions,
  verification gaps, product decisions and documentation.
- **New fixes found during this docs audit:**
  - **FX-44** — committed level-docs generator/parity test.
  - **FX-45** — skip-token award path or remove the dead method/promise.
  - **FX-46** — revalidate guide/world docs after coin/par fixes.
  - **FX-47** — measure World 2 wall density or soften the contract.
  - **FX-48** — decide whether to keep/delete the historical playtest doc.
  - **FX-49…FX-53** — element behavior: bounce-off-ball, coin-before-hole,
    canceled/net-zero coin paths, magnet/wind occupancy, portal post-step occupancy.
  - **FX-54…FX-60** — rotation/gesture: threshold drift, missing main-board gesture
    tests, fixed settle timer, dead gesture state, drag-tilt range, no-op input,
    Home preview diagonal-drag cancellation.
  - **FX-61…FX-95** — full-repository review findings (release/security, cloud
    sync, leaderboard, persistence, replay/experiment recording, challenge
    ownership, solver units, accessibility, performance, tests, billing, ads,
    notifications, dependencies). Full report: `docs/2026-11-29-full-review.md`.

---

## 6. Verification

- `LevelAssetsTest` was run earlier in the review and passed (it skips L001).
- The 100-level dump used for docs regeneration passed and was removed.
- No production code, assets, tests or build files were edited in this pass.
- The full Gradle suite was **not** re-run at the end of this docs pass because the
  working tree contains in-flight mechanics-remediation code/test edits from a
  separate workstream. `LevelAssetsTest` had passed earlier in the review.
- `git status` contains the docs listed above plus a separate concurrent
  mechanics workstream; those code/test files were not touched by this audit.

**Residual risk:** the generated level docs should be regenerated again after
FX-01…FX-18 change coin/par data. That is TODO-05/TODO-67 and FX-46.
