# SPEC: 10 Levels Per World + "Coming Soon" Worlds 11–20

**Status:** Implemented — verified against the current tree on 2026-11-29
**Branch at implementation:** `development/1.0.7`
**Original date:** 2026-09-02

> **Current status (2026-11-29):** all code changes in §4 are present:
> `LEVELS_PER_CHAPTER = 10`, `LEVELS_PER_WORLD = 10`, `LevelRepository`
> chunks by 10, worlds 11–20 are appended as coming-soon sections, stats
> renders 20 worlds, and the secret-level filter is gone from the level-select
> path. `SecretRepository` still exists for other features (settings/home
> secrets), which matches the spec's “leave it intact if other touchpoints”
> note. Strings exist in en/es/de. The verification steps in §7 remain the
> on-device acceptance checklist; they are not a code TODO.

---

## 1. Objective

Restructure the campaign map so that:

- **Worlds 1–10** contain **10 levels each** (100 levels total), fully playable.
- **Worlds 11–20** are marked **"Coming Soon"** — visible on the map and stats screen but not playable, with no level nodes.

The 100 existing level files are reused as-is (no renumbering, no content changes).

---

## 2. State Before This Change (historical)

The table below describes the pre-change tree. It is kept for context; do not
use it as the current state.

| Aspect | Current |
|---|---|
| Level files | 100 JSON files (`level_001`…`level_100`) in `app/src/main/assets/levels/` |
| Levels per world | **5** (`LEVELS_PER_CHAPTER = 5` in `LevelSelectViewModel.kt`, `LEVELS_PER_WORLD = 5` in `SettingsRepository.kt`) |
| Worlds | **20** (100 ÷ 5), all playable |
| World themes | 20 defined in `ui/theme/MapTheme.kt` (`worldThemes` list — worlds 1–20 with names, subtitles, accent colors, sky gradients) |
| World art | 20 painted backgrounds (`map_bg_w01`…`map_bg_w20`) + 20 banners (`map_banner_w01`…`w20`) — all already exist in `drawable-nodpi/` |
| Secret level | `level_031` — hidden unless the "secret world" is unlocked; currently the first level of world 7 (levels 31–35). Filtered out in `LevelSelectViewModel.buildState()`. |
| Unlock logic | Sequential by level number — level N is unlocked when level N-1 is completed (`ProgressRepository.isLevelUnlocked()`). World-agnostic; unaffected by chunk size. |
| Skip tokens | `ProgressRepository.awardSkipToken()` exists but is **never called** (dead code). No world-completion hook exists, so changing world size does not break token awards. |
| Theme unlocks | Aurora theme = 1 completed world, Sunset theme = 3 completed worlds (via `SettingsRepository.completedWorlds()`, used in `MainActivity` and `SettingsScreen`). |
| Navigation cap | `Navigation.kt` line 100: `(levelNumber + 1).coerceAtMost(100)` — stays at 100. |
| Stats screen | Hex grid of worlds from `LevelRepository.getLevelsByChapter()`, 5 hexes per row, `VISIBLE_WORLD_ROWS = 10` (shows 2 rows of 5 = 10 worlds). |
| Locked-world UI | Already exists — a world whose first level is locked renders as a compact `WorldCard` in `LevelSelectScreen.kt`. |

---

## 2.1 Current State (2026-11-29)

| Aspect | Current |
|---|---|
| Level files | 100 JSON files (`level_001`…`level_100`) |
| Levels per world | **10** (`LEVELS_PER_CHAPTER = 10`, `LEVELS_PER_WORLD = 10`) |
| Worlds | **10 playable** (1–10) + **10 coming-soon** (11–20) |
| Level select | 10 played sections + 10 dimmed coming-soon cards; no secret filter |
| Stats | 10 playable hexes + 10 coming-soon hexes |
| Theme unlocks | Aurora at 1 completed world, Sunset at 3, via `completedWorlds()` |
| Secret level | `level_031` is a normal world-4 level; no level-select filter |
| Strings | `world_coming_soon` / `world_coming_soon_short` in en/es/de |

The original change list and migration notes below are retained as historical
implementation detail.

---

## 3. Confirmed Decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | **Keep 10-level threshold for theme unlocks** | Aurora = 1 world (10 levels), Sunset = 3 worlds (30 levels). Existing users keep already-unlocked themes (persisted). New users complete more levels. One constant everywhere — simplest. |
| 2 | **Remove the secret level** | `level_031` was at a world boundary under 5-per-world; under 10-per-world it lands mid-world 4, breaking the reveal. All 100 levels are always visible in order. Delete the `SECRET_LEVEL_ID` filter. |
| 3 | **Dimmed art cards for Coming Soon** | Each world 11–20 renders as a compact card with its painted art dimmed (~40% alpha), world name, subtitle, and a "Coming Soon" pill. Scrollable below world 10. Not tappable for gameplay. |
| 4 | **Stats screen shows all 20** | 10 playable hexes + 10 coming-soon hexes (dimmed/locked style). Shows the full roadmap. |

---

## 4. Changes Required

### 4.1 Level Grouping (5 → 10)

| File | Change |
|---|---|
| `presentation/levels/LevelSelectViewModel.kt` | Change `LEVELS_PER_CHAPTER` from `5` to `10`. Chunking 100 levels by 10 produces 10 playable `WorldSection`s. Remove `SECRET_LEVEL_ID` constant and the `visibleLevels` filter line (`allLevels.filter { it.id != SECRET_LEVEL_ID || secretUnlocked }`). |
| `data/level/LevelRepository.kt` | In `getLevelsByChapter()`: change `.chunked(5)` to `.chunked(10)`. Used by the Stats screen. |
| `data/progress/SettingsRepository.kt` | Change `LEVELS_PER_WORLD` from `5` to `10`. Used by `completedWorlds()` for theme unlocks. |

### 4.2 "Coming Soon" Worlds (11–20)

| File | Change |
|---|---|
| `presentation/levels/LevelSelectUiState.kt` | Add `comingSoon: Boolean = false` field to `WorldSection`. |
| `presentation/levels/LevelSelectViewModel.kt` | After building the 10 playable sections, append 10 coming-soon sections: `WorldSection(theme = worldThemes[10 + i], index = 10 + i, nodes = emptyList(), completedCount = 0, totalStars = 0, comingSoon = true)`. These do not affect `currentWorldIndex`, `completedLevels`, `totalLevels`, or star totals (empty node lists contribute zero). |
| `presentation/levels/LevelSelectScreen.kt` | New `ComingSoonWorldCard` composable. Renders the world's painted art (from `worldBackgroundArt[10 + i]`) dimmed at ~40% alpha, world name, subtitle, and a "Coming Soon" pill. In the scroll list, render `ComingSoonWorldCard` for any `section.comingSoon == true` instead of `WorldCard`/`WorldBanner`/`WorldMapSection`. Not tappable for gameplay (no `onClick` that launches a level). |

### 4.3 Stats Screen

| File | Change |
|---|---|
| `presentation/stats/StatsViewModel.kt` | After building 10 `WorldProgress` entries from `getLevelsByChapter()`, append 10 coming-soon entries: `WorldProgress(index = 11 + i, solved = 0, total = 0, stars = 0, maxStars = 0, comingSoon = true)`. `worldsCompleted` counts only playable worlds (where `total > 0` and `solved >= total`). |
| `presentation/stats/StatsUiState.kt` | Add `comingSoon: Boolean = false` to `WorldProgress` data class. |
| `presentation/stats/JourneyWorlds.kt` | Render coming-soon hexes with the existing dimmed/locked hex style (reuse `WorldHexBadge` locked path, or add a `comingSoon` branch that shows a small "soon" indicator instead of the padlock). `VISIBLE_WORLD_ROWS = 10` already shows 2 rows of 5 = 10; with 20 worlds, the "View All" expand shows 4 rows. |

### 4.4 Strings

| File | Key | Value |
|---|---|---|
| `res/values/strings.xml` | `world_coming_soon` | `Coming Soon` |
| `res/values-de/strings.xml` | `world_coming_soon` | `Bald verfügbar` |
| `res/values-es/strings.xml` | `world_coming_soon` | `Próximamente` |

### 4.5 Cleanup (Secret Level Removal)

| File | Change |
|---|---|
| `presentation/levels/LevelSelectViewModel.kt` | Remove `SECRET_LEVEL_ID` constant. Remove the `secretRepository` constructor parameter and the `secretRepository.secretWorldUnlocked` flow from the `combine()` in `uiState` (verify no other usage first). Simplify `buildState()` to use `allLevels` directly without the secret filter. |
| `presentation/levels/LevelSelectViewModelFactory.kt` | Remove `secretRepository` parameter if the above removes its last usage. Update the call site in the navigation graph / screen that creates the factory. |

> **Note:** Before removing `secretRepository`, grep for all usages of `SecretRepository` and `secretWorldUnlocked` to confirm nothing else depends on it. If the secret-world feature has other touchpoints (analytics, achievements), leave `SecretRepository` intact and only remove the level-filtering usage in the ViewModel.

---

## 5. What Stays Unchanged

- **100 level JSON files** — no renumbering, no content changes, no new files.
- **Sequential unlock logic** — `ProgressRepository.isLevelUnlocked()` is purely by level number; world boundaries are irrelevant.
- **Navigation cap** — `Navigation.kt` stays at `coerceAtMost(100)`.
- **20 world themes, 20 painted arts, 20 banner arts** — all reused as-is.
- **`awardSkipToken()` dead code** — left as-is, not in scope.
- **All existing progress data** — level completion is persisted by level ID (`level_001_completed`, etc.), world-agnostic. Existing users' progress carries over seamlessly; they just see worlds regrouped (a user who completed 15 levels now has 1.5 worlds done instead of 3).
- **Level content / difficulty curve** — levels 1–100 stay in the same order; only the visual grouping changes.

---

## 6. Migration Impact on Existing Users

| Scenario | Before (5/world) | After (10/world) |
|---|---|---|
| User completed 5 levels | 1 world done | 0.5 worlds done |
| User completed 10 levels | 2 worlds done | 1 world done |
| User completed 50 levels | 10 worlds done | 5 worlds done |
| User completed 100 levels | 20 worlds done | 10 worlds done |
| Aurora theme unlock | 5 levels | 10 levels |
| Sunset theme unlock | 15 levels | 30 levels |

**Already-unlocked themes persist** — the `theme` preference key is a string (`"aurora"`/`"sunset"`) that doesn't re-lock. The unlock *check* in `MainActivity` uses `worlds >= N`, so a user who had 3 worlds (15 levels) under the old system still has `worlds >= 3` evaluate correctly only if they completed 30 levels now — but since the theme is already saved as their preference, the `when` block in `MainActivity` keeps it. New users hit the new thresholds.

---

## 7. Verification Plan

1. **Compile** — `./gradlew :app:compileDebugKotlin`
2. **Install on device** — verify:
   - 10 worlds with 10 levels each on the level-select map
   - Worlds 11–20 show as dimmed "Coming Soon" cards below world 10
   - Tapping a coming-soon card does not launch gameplay
3. **Stats screen** — verify 20 hexes render (10 active + 10 locked/coming-soon)
4. **Theme unlocks** — verify Aurora unlocks at 10 completed levels, Sunset at 30
5. **Sequential unlock** — verify completing level 10 unlocks level 11 (cross-world boundary)
6. **Secret level gone** — verify `level_031` is always visible as the 1st node of world 4
7. **Existing progress** — verify a user with prior completions sees their stars/progress preserved on the regrouped map

---

## 8. Files Touched (Summary)

| File | Type |
|---|---|
| `presentation/levels/LevelSelectViewModel.kt` | Modified |
| `presentation/levels/LevelSelectUiState.kt` | Modified |
| `presentation/levels/LevelSelectScreen.kt` | Modified |
| `data/level/LevelRepository.kt` | Modified |
| `data/progress/SettingsRepository.kt` | Modified |
| `presentation/stats/StatsViewModel.kt` | Modified |
| `presentation/stats/StatsUiState.kt` | Modified |
| `presentation/stats/JourneyWorlds.kt` | Modified |
| `presentation/levels/LevelSelectViewModelFactory.kt` | Modified (if secret repo removed) |
| `res/values/strings.xml` | Modified |
| `res/values-de/strings.xml` | Modified |
| `res/values-es/strings.xml` | Modified |

**No new files. No new level content. No asset changes.**
