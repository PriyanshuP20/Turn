package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the "Go Premium" screen — a bright, magical,
 * premium game paywall. Mirrors the [JourneyTheme] pattern: every color,
 * dimension and typography token lives here.
 *
 * The stage is light (lavender → warm white → pale pink); purple is the
 * premium lead, gold signals reward/exclusive, pink and peach add warmth,
 * cyan appears only as a supporting sparkle.
 */
object PremiumTheme {
    // ── Screen environment ─────────────────────────────────────────
    val screenTop = Color(0xFFEFE9FD)
    val screenMid = Color(0xFFFBF8F3)
    val screenBottom = Color(0xFFFBE9EF)
    val glowViolet = Color(0xFFB79CFF)
    val glowPeach = Color(0xFFF7BE85)
    val glowPink = Color(0xFFFF9ECF)

    // ── Ink ────────────────────────────────────────────────────────
    val textPrimary = Color(0xFF3A2B66)
    val textSecondary = Color(0xFF7C6FA0)
    val textMuted = Color(0xFFA99BC8)

    // ── Brand ──────────────────────────────────────────────────────
    val royalPurple = Color(0xFF6C4BF4)
    val violet = Color(0xFF8A63F4)
    val violetDeep = Color(0xFF4A2DB8)
    val magenta = Color(0xFFE05FD2)
    val pink = Color(0xFFFF5FA8)
    val gold = Color(0xFFFFC24B)
    val goldDeep = Color(0xFFF09A2E)
    val cyan = Color(0xFF3EC8F0)

    // ── Jewel feature card ─────────────────────────────────────────
    val jewelTop = Color(0xFF3D2B72)
    val jewelBottom = Color(0xFF241647)
    val jewelBorderOuter = Color(0xFFFFC24B)
    val jewelBorderInner = Color(0xFFFF8BD4)
    val jewelTitle = Color(0xFFF5F2FF)
    val jewelBody = Color(0xFFB9AEE0)
    val iconDiscTop = Color(0xFF9D7BFF)
    val iconDiscBottom = Color(0xFF6C3FD8)

    // ── Gift banner ────────────────────────────────────────────────
    val giftTop = Color(0xFFFFF6DE)
    val giftBottom = Color(0xFFFFE9C4)
    val giftBorder = Color(0xFFF5D48A)
    val giftTitle = Color(0xFF8A5A12)

    // ── Gold CTA ───────────────────────────────────────────────────
    val goldCtaBright = Color(0xFFFFE9A8)
    val goldCtaTop = Color(0xFFFFD159)
    val goldCtaBottom = Color(0xFFE89A1F)
    val goldCtaDeep = Color(0xFFB96E0E)
    val goldEdge = Color(0xFFFFF6D8)
    val goldGlow = Color(0xFFFFBE45)
    val goldShimmer = Color(0xFFFFFFFF)
    val goldText = Color(0xFF6B4409)

    // ── Dimensions ─────────────────────────────────────────────────
    val screenPadding: Dp = 22.dp
    val cardCorner: Dp = 26.dp
    val orbSize: Dp = 148.dp
    val rowSpacing: Dp = 14.dp

    // ── Typography ─────────────────────────────────────────────────
    val screenTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 34.sp,
            lineHeight = 40.sp,
        )
    val screenSubtitle =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 19.sp,
        )
    val perkTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 19.sp,
        )
    val perkBody =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    val bannerTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
        )
    val bannerBody =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    val ctaLabel =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.5.sp,
        )
    val legal =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )

    // ── Shared brushes ─────────────────────────────────────────────
    val titleBrush = Brush.verticalGradient(listOf(Color(0xFF8A5CF6), Color(0xFF5B34C8)))
    val goldCtaBrush =
        Brush.verticalGradient(
            listOf(goldCtaBright, goldCtaTop, goldCtaBottom, goldCtaDeep),
        )
    val goldEdgeBrush =
        Brush.horizontalGradient(listOf(goldEdge, goldCtaTop, goldEdge))
    val jewelBrush = Brush.verticalGradient(listOf(jewelTop, jewelBottom))
    val jewelBorderBrush = Brush.horizontalGradient(listOf(gold, jewelBorderInner, gold))
    val goldBrush = Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFF5A623)))
    val discBrush = Brush.verticalGradient(listOf(iconDiscTop, iconDiscBottom))
}
