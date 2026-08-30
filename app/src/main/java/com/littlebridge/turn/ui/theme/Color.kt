package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color

// Deep midnight-indigo environment (doc "Color System").
val Night = Color(0xFF101426)
val NightElevated = Color(0xFF171C32)
val BoardSurface = Color(0xFF242A45)
val BoardCell = Color(0xFF2B3150)
val WallBase = Color(0xFF4B5274)

// Accents - saturated only for gameplay objects and feedback.
val Violet = Color(0xFF7C6CFF)
val VioletDeep = Color(0xFF5B4BD4)
val Mint = Color(0xFF48E0A4)
val Coral = Color(0xFFFF647C)
val Gold = Color(0xFFFFD166)
val Cyan = Color(0xFF4DD9FF)
val Snow = Color(0xFFF5F7FF)

// Muted indigo-gray for secondary text.
val Mist = Color(0xFF9BA3CC)
val OutlineSoft = Color(0xFF333A5E)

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
        glowA = Violet.copy(alpha = 0.10f),
        glowB = Cyan.copy(alpha = 0.07f),
    )

val AuroraTheme =
    WorldThemeColors(
        top = Color(0xFF0B2230),
        bottom = Color(0xFF0A1A26),
        glowA = Mint.copy(alpha = 0.10f),
        glowB = Violet.copy(alpha = 0.08f),
    )

val SunsetTheme =
    WorldThemeColors(
        top = Color(0xFF2B1533),
        bottom = Color(0xFF1E0E24),
        glowA = Color(0xFFFF8A65).copy(alpha = 0.10f),
        glowB = Gold.copy(alpha = 0.08f),
    )

fun worldThemeColors(name: String): WorldThemeColors =
    when (name) {
        "aurora" -> AuroraTheme
        "sunset" -> SunsetTheme
        else -> MidnightTheme
    }
