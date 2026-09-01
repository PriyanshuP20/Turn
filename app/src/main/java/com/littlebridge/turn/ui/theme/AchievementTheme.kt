package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the Achievements trophy room — a premium,
 * colorful, magical collection screen. Mirrors the [JourneyTheme] pattern:
 * every color, dimension and typography token lives here.
 *
 * Deep violet leads, but each unlocked achievement carries its own accent
 * identity (gold, cyan, pink, emerald, magenta) so the collection feels
 * like a cabinet of distinct treasures rather than a monochrome list.
 */
object AchievementTheme {
    // ── Screen environment (dark fantasy) ──────────────────────────
    val screenTop = Color(0xFF150C2E)
    val screenMid = Color(0xFF1D1140)
    val screenBottom = Color(0xFF0E0820)
    val glowViolet = Color(0xFF8A5CF6)
    val glowMagenta = Color(0xFFE05FD2)
    val glowCyan = Color(0xFF3EC8F0)
    val glowGold = Color(0xFFFFC24B)

    // ── Ink ────────────────────────────────────────────────────────
    val textPrimary = Color(0xFFF5F2FF)
    val textSecondary = Color(0xFFB9AEE0)
    val textMuted = Color(0xFF8B7FB8)

    // ── Brand ──────────────────────────────────────────────────────
    val royalPurple = Color(0xFF6C4BF4)
    val violet = Color(0xFF8A63F4)
    val violetDeep = Color(0xFF4A2DB8)
    val magenta = Color(0xFFE05FD2)
    val pink = Color(0xFFFF6AC8)
    val cyan = Color(0xFF3EC8F0)
    val emerald = Color(0xFF3BC98B)
    val gold = Color(0xFFFFC24B)
    val goldDeep = Color(0xFFC77E12)

    // ── Cards ──────────────────────────────────────────────────────
    val cardUnlockedTop = Color(0xFF352764)
    val cardUnlockedBottom = Color(0xFF221548)
    val cardLockedTop = Color(0xFF241A44)
    val cardLockedBottom = Color(0xFF180F34)
    val cardTitleLocked = Color(0xFFC3B8E4)
    val cardBodyColor = Color(0xFFB9AEE0)
    val cardBodyLocked = Color(0xFF9C8FC4)

    // ── Badges ─────────────────────────────────────────────────────
    val badgeRimTop = Color(0xFFFFE08A)
    val badgeRimBottom = Color(0xFFC77E12)
    val badgeInnerTop = Color(0xFF4A3390)
    val badgeInnerBottom = Color(0xFF241647)
    val badgeGlow = Color(0xFFB14BF4)

    // ── Progress hero ──────────────────────────────────────────────
    val heroTop = Color(0xFF2E2058)
    val heroBottom = Color(0xFF1C123E)
    val heroBorder = Color(0xFFB98A3C)
    val track = Color(0xFF1A0F38)

    // ── Dimensions ─────────────────────────────────────────────────
    val screenPadding: Dp = 22.dp
    val cardCorner: Dp = 20.dp
    val cardSpacing: Dp = 14.dp
    val badgeSize: Dp = 52.dp

    // ── Typography ─────────────────────────────────────────────────
    val screenTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = 1.5.sp,
        )
    val cardTitle =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 19.sp,
        )
    val cardBody =
        TextStyle(
            fontFamily = StoryBody,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    val bigNumber =
        TextStyle(
            fontFamily = StoryDisplay,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
        )

    // ── Shared brushes ─────────────────────────────────────────────
    val titleBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFD9C8FF), Color(0xFFFF9ED4)))
    val cardUnlockedBrush = Brush.verticalGradient(listOf(Color(0xFF33245E), Color(0xFF1E1440)))
    val cardLockedBrush = Brush.verticalGradient(listOf(Color(0xFF241A44), Color(0xFF170F30)))
    val goldBrush = Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFE8930C)))
    val checkBrush = Brush.verticalGradient(listOf(Color(0xFF5FF0A8), Color(0xFF23B888)))

    /** Per-achievement accent identity (collectible variation). */
    val accentFirstTurn = Color(0xFFFFC24B)
    val accentUntouchable = cyan
    val accentPerfect = Color(0xFFFF8BD4)
    val accentThinkAhead = Color(0xFF8A5CF6)
    val accentNoPanic = pink
    val accentWorldMaster = emerald
    val accentDevotee = magenta
    val accentLocked = Color(0xFF6E5FA8)
}

/** Per-achievement emblem icon (presentation mapping). */
internal fun achievementIconRes(id: String): Int =
    when (id) {
        "first_turn" -> com.littlebridge.turn.R.drawable.ic_stat_trophy
        "untouchable" -> com.littlebridge.turn.R.drawable.ic_ach_shield
        "perfect_10" -> com.littlebridge.turn.R.drawable.ic_prem_star
        "think_ahead" -> com.littlebridge.turn.R.drawable.ic_stat_target
        "no_panic" -> com.littlebridge.turn.R.drawable.ic_ach_heart
        "world_master" -> com.littlebridge.turn.R.drawable.ic_set_globe
        "daily_devotee" -> com.littlebridge.turn.R.drawable.ic_ach_calendar
        "streak_7" -> com.littlebridge.turn.R.drawable.ic_ach_flame
        "endless_5" -> com.littlebridge.turn.R.drawable.ic_stat_bolt
        "creator" -> com.littlebridge.turn.R.drawable.ic_set_tutorial
        else -> com.littlebridge.turn.R.drawable.ic_ach_question
    }

internal fun achievementAccentColor(id: String): Color =
    when (id) {
        "first_turn" -> AchievementTheme.accentFirstTurn
        "untouchable" -> AchievementTheme.accentUntouchable
        "perfect_10" -> AchievementTheme.accentPerfect
        "think_ahead" -> AchievementTheme.accentThinkAhead
        "no_panic" -> AchievementTheme.accentNoPanic
        "world_master" -> AchievementTheme.accentWorldMaster
        "daily_devotee" -> AchievementTheme.accentDevotee
        else -> AchievementTheme.accentLocked
    }
