package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R

/**
 * Centralized design system for the home screen ("storybook cream" redesign).
 *
 * Mirrors the [MapTheme] pattern: every color, dimension and typography token
 * lives here so the home renderer never scatters magic values. The palette
 * follows the reference art: a warm cream stage, brown ink text, one orange
 * primary action, and three illustrated mode cards (green / orange / purple).
 * Blue appears only as the final note of the logo rainbow — never as a base.
 */
object HomeTheme {
    // ── Screen environment (warm cream) ────────────────────────────
    val screenTop = Color(0xFFFEF9EF)
    val screenBottom = Color(0xFFF8E9CB)

    // Soft peach decorative circles.
    val glowPeach = Color(0xFFF7BE85)

    // ── Ink ────────────────────────────────────────────────────────
    val textPrimary = Color(0xFF4A3A2C)
    val textSecondary = Color(0xFF8A7460)
    val textMuted = Color(0xFFC2A887)

    // ── Logo rainbow (orange → pink → purple → sky) ────────────────
    val logoColors =
        listOf(
            Color(0xFFFF7A3D),
            Color(0xFFFF4D88),
            Color(0xFFB14BF4),
            Color(0xFF4D8DFF),
        )

    // ── Primary CTA (coral → amber) ────────────────────────────────
    val ctaTop = Color(0xFFFF7A4D)
    val ctaMid = Color(0xFFFF9E3E)
    val ctaBottom = Color(0xFFFFB03A)

    // ── Progress ───────────────────────────────────────────────────
    val progressText = Color(0xFFE0813F)
    val meterFill = Color(0xFF5FBF6B)
    val meterTrack = Color(0xFFEFE3C8)
    val meterText = Color(0xFF3F9E5E)

    // ── Mode cards ─────────────────────────────────────────────────
    // LEVELS — green meadow.
    val levelsSkyTop = Color(0xFFC4E39E)
    val levelsSkyBottom = Color(0xFF93C472)
    val levelsHillFar = Color(0xFF5E9E58)
    val levelsHillNear = Color(0xFF3E7A46)
    val levelsIconTint = Color(0xFF3E7A46)

    // DAILY — sunrise desert.
    val dailySkyTop = Color(0xFFFFC46A)
    val dailySkyBottom = Color(0xFFF2913F)
    val dailySun = Color(0xFFFFE9B8)
    val dailyDune = Color(0xFFE07E36)
    val dailyDuneDeep = Color(0xFFD0662C)
    val dailyIconTint = Color(0xFFE07E2F)
    val dailyDoneTint = Color(0xFF3F9E5E)

    // ENDLESS — purple night sky.
    val endlessSkyTop = Color(0xFFA87BD8)
    val endlessSkyBottom = Color(0xFF6E42B0)
    val endlessPlanet = Color(0xFFC9A0E8)
    val endlessPlanetDeep = Color(0xFF8A56C4)
    val endlessIconTint = Color(0xFF6E42B0)

    // ── Secondary bar (white pill) ─────────────────────────────────
    val barSurface = Color(0xFFFFFFFF)
    val charactersTint = Color(0xFF3F9E5E)
    val createTint = Color(0xFFEF6292)
    val statsTint = Color(0xFFF5A63B)
    val settingsTint = Color(0xFF8A94A6)

    // ── Secondary bar, neon-night restyle ────────────────────────────
    // Dark navy glass pill with a neon rim, glowing icon tiles, dividers
    // and end bolts (matches the neon-bar reference art).
    val barDeepTop = Color(0xFF2B3670)
    val barDeepBottom = Color(0xFF12173A)
    val barNeonCyan = Color(0xFF59D8FF)
    val barNeonViolet = Color(0xFF8A6CFF)
    val barLabelIdle = Color(0xFFAEB9E8)

    // ── Premium card ───────────────────────────────────────────────
    val premiumSurface = Color(0xFFF7E9F6)
    val premiumTitle = Color(0xFF5E3A6E)
    val premiumBody = Color(0xFF9B8298)
    val premiumCrownTop = Color(0xFFFFD166)
    val premiumCrownBottom = Color(0xFFF5A623)
    val premiumUpgradeTop = Color(0xFF9B59D8)
    val premiumUpgradeBottom = Color(0xFF7C3FC0)

    // ── Hero board ─────────────────────────────────────────────────
    val boardFrameTop = Color(0xFFF2808F)
    val boardFrameBottom = Color(0xFFD95A78)
    val boardFaceTop = Color(0xFF3E2652)
    val boardFaceBottom = Color(0xFF2A1838)
    val boardCellTop = Color(0xFF8A57A5)
    val boardCellBottom = Color(0xFF6B3F88)

    // ── Dimensions ─────────────────────────────────────────────────
    val horizontalPadding: Dp = 20.dp
    val taglineTopPadding: Dp = 8.dp
    val heroBoardMax: Dp = 300.dp
    val heroBoardMin: Dp = 220.dp
    val heroBoardWidthFraction: Float = 0.62f
    val heroTopSpacing: Dp = 16.dp
    val ctaHeight: Dp = 56.dp
    val ctaWidthMin: Dp = 220.dp
    val ctaWidthMax: Dp = 260.dp
    val ctaTopSpacing: Dp = 20.dp
    val progressTopSpacing: Dp = 12.dp
    val modesTopSpacing: Dp = 18.dp
    val secondaryTopSpacing: Dp = 14.dp
    val bottomSpacing: Dp = 32.dp
    val cardHeight: Dp = 112.dp
    val cardCorner: Dp = 20.dp
    val cardSpacing: Dp = 12.dp
    val cardInnerPadding: Dp = 12.dp
    val cardBadgeSize: Dp = 32.dp
    val barCorner: Dp = 18.dp
    val barVerticalPadding: Dp = 12.dp
    val secondaryIconSize: Dp = 24.dp
    val secondarySpacing: Dp = 6.dp

    // ── Typography ─────────────────────────────────────────────────
    val logo =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            letterSpacing = 8.sp,
        )
    val tagline =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 4.sp,
        )
    val ctaLabel =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 2.sp,
        )
    val progressPrimary =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 2.sp,
        )
    val progressSecondary =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 1.sp,
        )
    val cardTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.8.sp,
        )
    val cardSubtitle =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            letterSpacing = 0.2.sp,
        )
    val secondaryLabel =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            letterSpacing = 1.sp,
        )
    val premiumTitleStyle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.5.sp,
        )
    val premiumBodyStyle =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 13.sp,
        )
    val premiumUpgradeStyle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 1.sp,
        )
    val starSize: TextUnit = 12.sp

    // ── Motion ─────────────────────────────────────────────────────
    const val ENTRY_LOGO_MS = 280
    const val ENTRY_BOARD_MS = 380
    const val ENTRY_CTA_MS = 300
    const val ENTRY_MODES_MS = 280
    const val ENTRY_SECONDARY_MS = 240
    const val ENTRY_STAGGER_MS = 50

    // Idle auto-rotation: the board smoothly turns 90° (the game's actual
    // mechanic), pauses, then turns again — a continuous, calm loop that
    // communicates "this world rotates" without feeling busy or jerky.
    const val IDLE_TURN_DEGREES = 90f
    const val IDLE_TURN_MS = 1400 // smooth 90° turn
    const val IDLE_PAUSE_MS = 2200L // rest between turns
    const val CTA_PULSE_MS = 2400 // subtle glow breathing
}

/** Display font family (Space Grotesk) — the storybook screens' display voice. */
internal val StoryDisplay =
    FontFamily(
        Font(R.font.space_grotesk, FontWeight.Normal),
        Font(R.font.space_grotesk, FontWeight.Medium),
        Font(R.font.space_grotesk, FontWeight.SemiBold),
        Font(R.font.space_grotesk, FontWeight.Bold),
        Font(R.font.space_grotesk, FontWeight.ExtraBold),
    )

/** Body font family (Inter). */
internal val StoryBody =
    FontFamily(
        Font(R.font.inter, FontWeight.Normal),
        Font(R.font.inter, FontWeight.Medium),
        Font(R.font.inter, FontWeight.SemiBold),
        Font(R.font.inter, FontWeight.Bold),
    )
