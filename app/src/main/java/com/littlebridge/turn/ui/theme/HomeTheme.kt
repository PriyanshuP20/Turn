package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the home screen (doc: "Home Screen Revamp").
 *
 * Mirrors the [MapTheme] pattern: every color, dimension and typography
 * token lives here so the home renderer never scatters magic values. The
 * palette reuses the game's midnight-indigo identity so the home screen
 * and the world map feel like the same world (doc §36 "Visual Relationship
 * with Level Map").
 */
object HomeTheme {
    // ── Surfaces (warm wine — cards float on the sunset sky) ───────
    val cardSurface = Color(0xFF3A2038)
    val cardSurfaceDeep = Color(0xFF2E1830)
    val cardBorder = Color(0xFF5E3452)
    val cardHighlight = Color(0xFF4A2840)

    // ── Primary CTA ────────────────────────────────────────────────
    // The "play" identity: violet blooming into pink.
    val ctaGradientTop = PlayTop
    val ctaGradientMid = Color(0xFFC77BE8)
    val ctaGradientBottom = PlayBottom
    val ctaGlow = PlayGlow
    val ctaHighlight = Color(0xFFFFFFFF)

    // ── Hero board ─────────────────────────────────────────────────
    val boardRing = Color(0xFF3A4274)
    val boardRingActive = Color(0xFF7C6CFF)
    val orbitalFaint = Color(0xFF2A3158)

    // ── Text ───────────────────────────────────────────────────────
    val textPrimary = Snow
    val textSecondary = Mist
    val textMuted = Color(0xFF6B7399)
    val accent = Violet
    val accentMint = Mint
    val accentGold = Gold

    // ── Dimensions ─────────────────────────────────────────────────
    val horizontalPadding: Dp = 24.dp
    val logoSize: Dp = 0.dp // typography-driven
    val taglineTopPadding: Dp = 8.dp
    val heroBoardMax: Dp = 300.dp
    val heroBoardMin: Dp = 220.dp
    val heroBoardWidthFraction: Float = 0.62f
    val heroTopSpacing: Dp = 18.dp
    val ctaHeight: Dp = 56.dp
    val ctaWidthMin: Dp = 220.dp
    val ctaWidthMax: Dp = 260.dp
    val ctaTopSpacing: Dp = 22.dp
    val progressTopSpacing: Dp = 10.dp
    val dividerTopSpacing: Dp = 20.dp
    val modesTopSpacing: Dp = 16.dp
    val secondaryTopSpacing: Dp = 14.dp
    val bottomSpacing: Dp = 12.dp
    val cardHeight: Dp = 92.dp
    val cardCorner: Dp = 18.dp
    val cardSpacing: Dp = 12.dp
    val cardInnerPadding: Dp = 14.dp
    val secondaryIconSize: Dp = 26.dp
    val secondarySpacing: Dp = 8.dp
    val dividerAlpha: Float = 0.5f

    // ── Typography ─────────────────────────────────────────────────
    val logo =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Black,
            fontSize = 44.sp,
            lineHeight = 48.sp,
            letterSpacing = 8.sp,
        )
    val tagline =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 4.sp,
        )
    val ctaLabel =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 2.sp,
        )
    val progressPrimary =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 2.sp,
        )
    val progressSecondary =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 1.5.sp,
        )
    val cardTitle =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 1.sp,
        )
    val cardSubtitle =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            letterSpacing = 0.3.sp,
        )
    val secondaryLabel =
        TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            lineHeight = 12.sp,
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
