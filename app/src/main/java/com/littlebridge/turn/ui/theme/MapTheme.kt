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
    // ── Background layers ──────────────────────────────────────────
    val bgTop = Color(0xFF171B38)
    val bgMid = Color(0xFF141A35)
    val bgBot = Color(0xFF0C1228)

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
 * Per-world visual identity.  Each world has its own accent and
 * atmospheric tint so the map feels like distinct regions.
 */
data class WorldTheme(
    val number: Int,
    val name: String,
    val subtitle: String,
    val accent: Color,
    val ambientTint: Color,
)

val worldThemes =
    listOf(
        WorldTheme(1, "FIRST LIGHT", "The world wakes. Gravity is yours.", Color(0xFF6B7FAA), Color(0xFF1A2046)),
        WorldTheme(2, "STONEWORKS", "Stone rises. Paths narrow.", Color(0xFF8A7AAA), Color(0xFF1E1838)),
        WorldTheme(3, "THE CROSSING", "Every turn moves everything.", Color(0xFF5AA078), Color(0xFF142820)),
        WorldTheme(4, "CROWD", "Two balls. One world. Choose carefully.", Color(0xFFAA8A6A), Color(0xFF2A2014)),
        WorldTheme(5, "THE ABYSS", "The void watches. Do not fall.", Color(0xFF6A5A9A), Color(0xFF100A22)),
        WorldTheme(6, "CONVERGENCE", "All you've learned, at once.", Color(0xFF7A7AAA), Color(0xFF181438)),
        WorldTheme(7, "FROST", "Ice remembers nothing. You slide or you stop.", Color(0xFF5A9AAA), Color(0xFF0C2030)),
        WorldTheme(8, "THE GATE", "Switches hold the doors. Hold the switches.", Color(0xFF9AAA6A), Color(0xFF1C200E)),
        WorldTheme(9, "SPRING", "The world pushes back. Predict the rebound.", Color(0xFFAA6A8A), Color(0xFF280E1E)),
        WorldTheme(10, "SPECTRUM", "Every color has a home. Find them all.", Color(0xFF6A9ACA), Color(0xFF0E1C2A)),
        WorldTheme(11, "THE DEEP", "Frost, gates, springs, color — together.", Color(0xFF6A6A9A), Color(0xFF121230)),
        WorldTheme(12, "MASTERY", "You know the world. Now master it.", Color(0xFF8A6ACA), Color(0xFF1A0E2E)),
        WorldTheme(13, "THE VOID", "Beyond the pattern. Only the devoted arrive.", Color(0xFF5A5A8A), Color(0xFF0A0A1A)),
    )
