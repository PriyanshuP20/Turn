package com.littlebridge.turn.presentation.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Ink
import com.littlebridge.turn.ui.theme.InkSoft
import com.littlebridge.turn.ui.theme.StoryBody
import com.littlebridge.turn.ui.theme.StoryDisplay

/**
 * Design tokens for the settings screen ("storybook cream" redesign).
 *
 * Mirrors the [com.littlebridge.turn.ui.theme.HomeTheme] pattern: every
 * color, dimension and text style lives here so the screen never scatters
 * magic values. The palette is the warm cream stage from the reference art
 * with one violet section accent and green as the "active" color.
 */
object SettingsTheme {
    // ── Surfaces ───────────────────────────────────────────────────
    val cardSurface = Color(0xFFFFFCF5)
    val cardBorder = Color(0xFFF0E2CC)
    val headerBubble = Color(0xFFFFF6E7)

    // ── Ink ────────────────────────────────────────────────────────
    val textPrimary = Ink
    val textSecondary = InkSoft

    // ── Accents ────────────────────────────────────────────────────
    val sectionAccent = Color(0xFF8B5CC9)
    val actionGreen = Color(0xFF3F9E5E)
    val destructive = Coral

    // ── Switch ─────────────────────────────────────────────────────
    val switchOnTrack = Color(0xFF3FBF5F)
    val switchOffTrack = Color(0xFFB4A793)
    val switchThumb = Color(0xFFFFFCF5)

    // ── Dimensions ─────────────────────────────────────────────────
    val screenPadding: Dp = 20.dp
    val sectionSpacing: Dp = 20.dp
    val cardCorner: Dp = 20.dp
    val rowPaddingHorizontal: Dp = 14.dp
    val rowPaddingVertical: Dp = 12.dp
    val iconBubbleSize: Dp = 40.dp
    val iconSize: Dp = 20.dp
    val dividerIndent: Dp = 66.dp

    // ── Typography ─────────────────────────────────────────────────
    val screenTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = 2.sp,
        )
    val screenSubtitle =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
    val sectionLabel =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = 2.5.sp,
        )
    val rowTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        )
    val rowDescription =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
        )
    val rowAction =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 2.sp,
        )
    val metadata =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
}
