package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the "Your Journey" screen (premium light
 * redesign). Mirrors the [HomeTheme] pattern: every color, dimension and
 * typography token lives here so the journey renderer never scatters magic
 * values.
 *
 * The palette is a controlled multi-color system on a very light lavender
 * stage: royal purple leads, and each section owns an accent identity
 * (hero purple+gold, streak orange, worlds purple/cyan/emerald, stats pastel
 * mix, rotation cyan/purple/pink/orange, trophies gold+violet, seed green).
 * Blue never dominates — it only appears inside the ring's spectrum.
 */
object JourneyTheme {
    // ── Screen environment (very pale lavender) ────────────────────
    val screenTop = Color(0xFFFBF8FF)
    val screenBottom = Color(0xFFF1EAFA)
    val glowPeach = Color(0xFFF7BE85)
    val glowLilac = Color(0xFFD9C6F7)

    // ── Ink ────────────────────────────────────────────────────────
    val textPrimary = Color(0xFF3D3160)
    val textSecondary = Color(0xFF857A9E)
    val textMuted = Color(0xFFB4A8CC)

    // ── Brand palette ──────────────────────────────────────────────
    val royalPurple = Color(0xFF6C4BF4)
    val violet = Color(0xFF8A63F4)
    val magenta = Color(0xFFE05FD2)
    val cyan = Color(0xFF3EC8F0)
    val teal = Color(0xFF23B5A0)
    val emerald = Color(0xFF3BC98B)
    val orange = Color(0xFFFF8A3C)
    val coral = Color(0xFFFF6A5E)
    val gold = Color(0xFFFFC24D)
    val pink = Color(0xFFFF5FA8)
    val slate = Color(0xFF8A94A6)

    // ── Card environment ───────────────────────────────────────────
    val cardTop = Color(0xFFFFFFFF)
    val cardBottom = Color(0xFFF8F5FF)
    val cardBorder = Color(0xFFECE5F8)
    val cardTrack = Color(0xFFEDE7F8)

    // ── Hero card ──────────────────────────────────────────────────
    val medalRingTop = Color(0xFFFFE08A)
    val medalRingBottom = Color(0xFFF09A2E)
    val medalDiscTop = Color(0xFF8F6BFF)
    val medalDiscBottom = Color(0xFF5433C4)
    val ribbonPurple = Color(0xFF8250F0)
    val heroFillTop = Color(0xFF8B5CF6)
    val heroFillBottom = Color(0xFFE85BC8)
    val heroTrack = Color(0xFFEDE6FA)
    val starGold = Color(0xFFFFB93D)

    // ── Streak ─────────────────────────────────────────────────────
    val streakTop = Color(0xFFFFF3E4)
    val streakBottom = Color(0xFFFFE2CC)
    val streakBorder = Color(0xFFFFD9BC)
    val flameOrange = Color(0xFFFF7A3D)
    val flameCoral = Color(0xFFFF5E52)
    val flameYellow = Color(0xFFFFC24B)
    val streakTitle = Color(0xFFF2662F)

    // ── Worlds ─────────────────────────────────────────────────────
    val worldFillTop = Color(0xFF8B5CF6)
    val worldFillBottom = Color(0xFF3EC8F0)
    val worldDoneTop = Color(0xFFFFC24B)
    val worldDoneBottom = Color(0xFF3BC98B)
    val lockedHexTop = Color(0xFF7A68E8)
    val lockedHexBottom = Color(0xFF5346B8)

    // ── Rotation ring ──────────────────────────────────────────────
    val ringColors = listOf(Color(0xFF3EC8F0), Color(0xFF8A63F4), Color(0xFFE05FD2), Color(0xFFFF8A3C), Color(0xFF3EC8F0))

    // ── Style / trophy / seed ──────────────────────────────────────
    val styleSurface = Color(0xFFF4EFFF)
    val styleBorder = Color(0xFFE3D8F8)
    val trophyLocked = Color(0xFF4C4070)
    val trophyLockedDeep = Color(0xFF382E52)
    val seedGreen = Color(0xFF3F9E5E)

    // ── Bottom navigation ──────────────────────────────────────────
    val navSurface = Color(0xFFFFFFFF)
    val navInactive = Color(0xFF9AA0B5)
    val navSelectedBg = Color(0xFF6C4BF4)
    val navGlow = Color(0xFF8B6BFF)

    // ── Dimensions ─────────────────────────────────────────────────
    val screenHorizontalPadding: Dp = 20.dp
    val cardCorner: Dp = 24.dp
    val cardSpacing: Dp = 14.dp
    val cardPadding: Dp = 16.dp
    val cardElevation: Dp = 14.dp
    val iconBadge: Dp = 40.dp
    val sectionTopSpacing: Dp = 24.dp

    // ── Typography ─────────────────────────────────────────────────
    val screenTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 27.sp,
            lineHeight = 32.sp,
            letterSpacing = 1.5.sp,
        )
    val screenSubtitle =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 15.sp,
        )
    val sectionTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 1.sp,
        )
    val rankTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.5.sp,
        )
    val medalNumber =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 34.sp,
            lineHeight = 36.sp,
        )
    val statNumber =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            lineHeight = 24.sp,
        )
    val tileNumber =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 21.sp,
        )
    val label =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            letterSpacing = 0.6.sp,
        )
    val body =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    val ribbon =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            letterSpacing = 1.sp,
        )
    val seedCode =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = 3.sp,
        )

    // ── Shared brushes ─────────────────────────────────────────────
    val cardBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF9F6FF)))
    val borderBrush = Brush.verticalGradient(listOf(Color(0xFFEFE9FA), Color(0xFFE4DCF4)))
    val progressBrush = Brush.horizontalGradient(listOf(violet, magenta))
    val goldBrush = Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFF5A623)))
    val purpleButton = Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6C4BF4)))

    /** Soft lavender glow drawn behind selected / highlighted elements. */
    val glowPurple = royalPurple.copy(alpha = 0.22f)

    /** Star glyph size. */
    val starSize: TextUnit = 11.sp
}
