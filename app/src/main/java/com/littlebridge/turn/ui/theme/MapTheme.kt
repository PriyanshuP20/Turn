package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the world map (doc: "premium atmospheric
 * puzzle-game world map").  All colors, dimensions, and typography live
 * here so the map renderer never scatters magic values.
 */
object MapTheme {
    // ── Background layers (warm plum — the space between worlds) ───
    val bgTop = Color(0xFF241A38)
    val bgMid = Color(0xFF201732)
    val bgBot = Color(0xFF150E22)

    // ── Path ────────────────────────────────────────────────────────
    val pathBase = Color(0xFF30395F)
    val pathCompleted = Color(0xFFC99E43)
    val pathGlow = Color(0xFF4A5588)

    // Deluxe map: conquered path glows gold, future path stays muted.
    val pathProgress = Color(0xFFE8B03C)
    val pathProgressGlow = Color(0xFFC99E43)
    val pathFuture = Color(0xFF2C3357)

    // ── Node states ────────────────────────────────────────────────
    val nodeLocked = Color(0xFF39415E)
    val nodeLockedRing = Color(0xFF2A3050)
    val nodeAvailable = Color(0xFF7C6CFF)
    val nodeAvailableDeep = Color(0xFF5B4BD4)
    val nodeCurrent = Color(0xFFFFD978)
    val nodeCurrentDeep = Color(0xFFE8B03C)
    val nodeCompleted = Color(0xFF3ED6A0)
    val nodeCompletedDeep = Color(0xFF2BB888)
    val nodePerfect = Color(0xFFFFD166)
    val nodePerfectDeep = Color(0xFFE8B03C)

    // ── Deluxe map chrome ──────────────────────────────────────────
    // Hero journey card + world banners + play pill.
    val heroCardBg = Color(0xFF1B2140)
    val heroCtaTop = Color(0xFFFFD978)
    val heroCtaBottom = Color(0xFFE8A93C)
    val heroCtaText = Color(0xFF1A1E38)
    val playPillBg = Color(0xFF48E0A4)
    val playPillText = Color(0xFF0A2A1C)
    val worldBadgeLocked = Color(0xFF3A4268)
    val ribbonGold = Color(0xFFFFD166)
    val sparkleGold = Color(0xFFFFE9B0)

    // ── Stars ───────────────────────────────────────────────────────
    val starFilled = Color(0xFFFFD166)
    val starEmpty = Color(0xFF3A4268)

    // ── Text ────────────────────────────────────────────────────────
    val textPrimary = Color(0xFFF4F6FA)
    val textMuted = Color(0xFF8991AD)
    val textWorldNumber = Color(0xFF6B7399)

    // ── Dimensions ──────────────────────────────────────────────────
    val nodeRadius: Dp = 26.dp
    val nodeRingWidth: Dp = 2.5.dp
    val nodeSpacing: Dp = 118.dp
    val pathAmplitude: Dp = 58.dp
    val chapterHeaderHeight: Dp = 96.dp
    val topPadding: Dp = 24.dp
    val bottomPadding: Dp = 80.dp
    val pathStrokeWidth: Dp = 5.dp
    val pathGlowWidth: Dp = 14.dp
    val starSize: Dp = 13.dp
    val starSpacing: Dp = 18.dp
    val touchTargetSize: Dp = 60.dp

    // ── Typography ──────────────────────────────────────────────────
    val worldTitleSize: TextUnit = 22.sp
    val worldNumberSize: TextUnit = 11.sp
    val levelNumberSize: TextUnit = 16.sp
    val starSize_sp: TextUnit = 12.sp
    val worldTitleWeight = FontWeight.Bold
    val worldNumberWeight = FontWeight.Medium
    val levelNumberWeight = FontWeight.Bold
    val worldTitleLetterSpacing: TextUnit = 3.sp
    val worldNumberLetterSpacing: TextUnit = 2.5.sp
}

/**
 * Per-world visual identity.  Each world owns a vivid hue AND its own sky
 * gradient, so scrolling the campaign reads as travelling through genuinely
 * different regions — dawn gold, terracotta canyons, green meadows, sunset
 * deserts, violet voids, arctic skies, blossom pink and beyond. The accent
 * drives the banner, badge, path glow and scenery; the sky paints the
 * section's atmosphere.
 */
data class WorldTheme(
    val number: Int,
    val name: String,
    val subtitle: String,
    val accent: Color,
    val ambientTint: Color,
    val skyTop: Color,
    val skyBottom: Color,
)

val worldThemes =
    listOf(
        WorldTheme(
            1,
            "FIRST LIGHT",
            "The world wakes. Gravity is yours.",
            accent = Color(0xFFF0C75E),
            ambientTint = Color(0xFF2A2410),
            skyTop = Color(0xFF2E2140),
            skyBottom = Color(0xFF54301F),
        ),
        WorldTheme(
            2,
            "STONEWORKS",
            "Stone rises. Paths narrow.",
            accent = Color(0xFFE09A62),
            ambientTint = Color(0xFF2A1C10),
            skyTop = Color(0xFF33202E),
            skyBottom = Color(0xFF5E3420),
        ),
        WorldTheme(
            3,
            "THE CROSSING",
            "Every turn moves everything.",
            accent = Color(0xFF63D98F),
            ambientTint = Color(0xFF0F2A1A),
            skyTop = Color(0xFF1C3226),
            skyBottom = Color(0xFF2E5530),
        ),
        WorldTheme(
            4,
            "CROWD",
            "Two balls. One world. Choose carefully.",
            accent = Color(0xFFF08A5A),
            ambientTint = Color(0xFF2A150C),
            skyTop = Color(0xFF3A2020),
            skyBottom = Color(0xFF6E3E1E),
        ),
        WorldTheme(
            5,
            "THE ABYSS",
            "The void watches. Do not fall.",
            accent = Color(0xFFA97CF0),
            ambientTint = Color(0xFF170F2E),
            skyTop = Color(0xFF1E1434),
            skyBottom = Color(0xFF3E2258),
        ),
        WorldTheme(
            6,
            "CONVERGENCE",
            "All you've learned, at once.",
            accent = Color(0xFF6AC5F0),
            ambientTint = Color(0xFF0C2230),
            skyTop = Color(0xFF182A42),
            skyBottom = Color(0xFF2C4E6E),
        ),
        WorldTheme(
            7,
            "FROST",
            "Ice remembers nothing. You slide or you stop.",
            accent = Color(0xFF8ADCF0),
            ambientTint = Color(0xFF0C2430),
            skyTop = Color(0xFF162C40),
            skyBottom = Color(0xFF305872),
        ),
        WorldTheme(
            8,
            "THE GATE",
            "Switches hold the doors. Hold the switches.",
            accent = Color(0xFFC8E86A),
            ambientTint = Color(0xFF1E2A0C),
            skyTop = Color(0xFF223016),
            skyBottom = Color(0xFF3E5622),
        ),
        WorldTheme(
            9,
            "SPRING",
            "The world pushes back. Predict the rebound.",
            accent = Color(0xFFF078AC),
            ambientTint = Color(0xFF2A0F1E),
            skyTop = Color(0xFF361C2C),
            skyBottom = Color(0xFF62304A),
        ),
        WorldTheme(
            10,
            "SPECTRUM",
            "Every color has a home. Find them all.",
            accent = Color(0xFF7A96F5),
            ambientTint = Color(0xFF101C3A),
            skyTop = Color(0xFF182440),
            skyBottom = Color(0xFF304872),
        ),
        WorldTheme(
            11,
            "THE DEEP",
            "Frost, gates, springs, color — together.",
            accent = Color(0xFF9A8AF5),
            ambientTint = Color(0xFF161238),
            skyTop = Color(0xFF1E1E3C),
            skyBottom = Color(0xFF363662),
        ),
        WorldTheme(
            12,
            "MASTERY",
            "You know the world. Now master it.",
            accent = Color(0xFFD07AF0),
            ambientTint = Color(0xFF220F30),
            skyTop = Color(0xFF281638),
            skyBottom = Color(0xFF482862),
        ),
        WorldTheme(
            13,
            "THE VOID",
            "Beyond the pattern. Only the devoted arrive.",
            accent = Color(0xFFF07A96),
            ambientTint = Color(0xFF300F1A),
            skyTop = Color(0xFF301624),
            skyBottom = Color(0xFF58263A),
        ),
    )
