package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color

// Deep warm plum environment — the game's stage. Deliberately NOT blue:
// a violet-plum base lets every accent family (pink, coral, mint, gold,
// cyan) read as its own hue instead of dissolving into blue-on-blue.
val Night = Color(0xFF1A1226)
val NightElevated = Color(0xFF261B38)
val BoardSurface = Color(0xFF352748)
val BoardCell = Color(0xFF3D2E52)
val WallBase = Color(0xFF63527F)

// Accents - saturated only for gameplay objects and feedback.
val Violet = Color(0xFF7C6CFF)
val VioletDeep = Color(0xFF5B4BD4)
val Mint = Color(0xFF48E0A4)
val Coral = Color(0xFFFF647C)
val Gold = Color(0xFFFFD166)
val Cyan = Color(0xFF4DD9FF)
val Snow = Color(0xFFF5F7FF)

// Muted warm-gray for secondary text. Lightened in task 11 so small text and
// unselected icon states clear WCAG AA 4.5:1 against the dark HUD surfaces
// (#1A1226 … #3D2E52) instead of only reading well at full opacity.
val Mist = Color(0xFFC4B9DC)
val OutlineSoft = Color(0xFFA697C4)

// ── Playful Cosmos palette ──────────────────────────────────────────
// Every interactive element owns a hue. Gradients come in (top, bottom)
// pairs so buttons, badges and cards share one tactile language: a bright
// face, a deeper edge, and a glow drawn from the same family.

// Primary action — play / continue (violet → pink).
val PlayTop = Color(0xFFA78BFF)
val PlayBottom = Color(0xFFE86AC8)
val PlayGlow = Color(0xFF9D6AFF)

// Daily puzzle — sunrise (coral → amber).
val DailyTop = Color(0xFFFFA45E)
val DailyBottom = Color(0xFFFF647C)
val DailyGlow = Color(0xFFFF8A5E)

// Endless — open sky (cyan → azure).
val EndlessTop = Color(0xFF6FE8FF)
val EndlessBottom = Color(0xFF4D9FFF)
val EndlessGlow = Color(0xFF4DD9FF)

// Characters — friendly mint (mint → spring green).
val CharacterTop = Color(0xFF7BF0C4)
val CharacterBottom = Color(0xFF2BC48E)
val CharacterGlow = Color(0xFF48E0A4)

// Create — imaginative magenta (pink → magenta).
val CreateTop = Color(0xFFFF8BD4)
val CreateBottom = Color(0xFFD456E8)
val CreateGlow = Color(0xFFE86AD4)

// Stats — reward gold (gold → amber).
val StatsTop = Color(0xFFFFE08A)
val StatsBottom = Color(0xFFFFB84D)
val StatsGlow = Color(0xFFFFD166)

// Success / danger semantics (already used across overlays).
val SuccessTop = Color(0xFF7BF0C4)
val SuccessBottom = Color(0xFF2BB888)

// Gameplay semantics.
val RedBall = Coral
val BlueBall = Cyan
val GreenBall = Mint
val YellowBall = Gold
val NeutralBall = Snow
val HoleVoid = Color(0xFF07091A)

// Background world themes (doc: "Board Collectibles"): midnight / aurora /
// sunset. Single source of truth (task 2.3) — TurnBackground, the Settings
// theme chips and any future themed surface read from here, so unlocking a
// world recolors every surface together.
data class WorldThemeColors(
    val top: Color,
    val bottom: Color,
    val glowA: Color,
    val glowB: Color,
)

val MidnightTheme =
    WorldThemeColors(
        top = NightElevated,
        bottom = Night,
        glowA = PlayGlow.copy(alpha = 0.13f),
        glowB = EndlessGlow.copy(alpha = 0.09f),
    )

val AuroraTheme =
    WorldThemeColors(
        top = Color(0xFF0B2230),
        bottom = Color(0xFF0A1A26),
        glowA = CharacterGlow.copy(alpha = 0.11f),
        glowB = PlayGlow.copy(alpha = 0.09f),
    )

val SunsetTheme =
    WorldThemeColors(
        top = Color(0xFF2B1533),
        bottom = Color(0xFF1E0E24),
        glowA = DailyGlow.copy(alpha = 0.12f),
        glowB = StatsGlow.copy(alpha = 0.09f),
    )

fun worldThemeColors(name: String): WorldThemeColors =
    when (name) {
        "aurora" -> AuroraTheme
        "sunset" -> SunsetTheme
        else -> MidnightTheme
    }

// ── Screen color worlds ─────────────────────────────────────────────
// Each major screen owns its own environment. Blue is not the default
// anywhere: home lives at sunset, gameplay in a deep forest-teal, the
// collection in warm orchid, settings on warm cream, and the level map
// travels through per-world skies.

/** HOME — sunset: wine sky into orange, gold horizon, green hills. */
val HomeSunsetTheme =
    WorldThemeColors(
        top = Color(0xFF3A1A3E),
        bottom = Color(0xFF8A3A4E),
        glowA = Color(0xFFFFB84D).copy(alpha = 0.22f),
        glowB = Color(0xFFFF6A8A).copy(alpha = 0.12f),
    )

/** GAMEPLAY — deep forest-teal: focused, natural, not blue. */
val GameForestTheme =
    WorldThemeColors(
        top = Color(0xFF143028),
        bottom = Color(0xFF0C1E18),
        glowA = CharacterGlow.copy(alpha = 0.10f),
        glowB = StatsGlow.copy(alpha = 0.08f),
    )

/**
 * GAMEPLAY — fantasy night: deep navy-violet sky lit by cyan and pink
 * blooms with a warm gold note, so the board sits in a colorful magical
 * world instead of a flat dark field.
 */
val GameFantasyTheme =
    WorldThemeColors(
        top = Color(0xFF171238),
        bottom = Color(0xFF241A4D),
        glowA = Cyan.copy(alpha = 0.16f),
        glowB = Color(0xFFFF6AC8).copy(alpha = 0.14f),
    )

/** CHARACTERS — warm orchid: purple into pink with a peach glow. */
val CharactersOrchardTheme =
    WorldThemeColors(
        top = Color(0xFF341E44),
        bottom = Color(0xFF5E2A48),
        glowA = Color(0xFFFF8BD4).copy(alpha = 0.14f),
        glowB = Color(0xFFFFC46A).copy(alpha = 0.10f),
    )

/** SETTINGS — warm cream, the one light screen: playful and airy. */
val SettingsCreamTheme =
    WorldThemeColors(
        top = Color(0xFFFFF3DF),
        bottom = Color(0xFFFFE0C2),
        glowA = Color(0xFFFFB84D).copy(alpha = 0.16f),
        glowB = Color(0xFFFF8BD4).copy(alpha = 0.10f),
    )

// Ink tokens for light surfaces (settings).
val Ink = Color(0xFF3A2A24)
val InkSoft = Color(0xFF7A6656)
val CardLight = Color(0xFFFFFBF4)
val OutlineWarm = Color(0xFFEBD9C4)
