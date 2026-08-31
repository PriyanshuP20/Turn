package com.littlebridge.turn.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized design system for the world map ("sunset journey" redesign).
 *
 * The chrome (header, hero card, chips) uses the shared storybook cream
 * language; the map itself trades the old midnight palette for bright,
 * warm region skies painted per world in [worldThemes]. All colors,
 * dimensions and typography live here so the map renderer never scatters
 * magic values.
 */
object MapTheme {
    // ── Chrome (storybook cream) ────────────────────────────────────
    val screenBg = Color(0xFFFDF3E3)
    val headerBubble = Color(0xFFF9E9CD)
    val heroCardBg = Color(0xFFFBEED3)
    val heroCardBorder = Color(0xFFF0DFC0)

    // Glass morphism — bars float over the fullscreen sky.
    val glassFill = Color(0xFFFFF6E3)
    val glassBorder = Color(0xFFFFFFFF)

    // ── Ink ─────────────────────────────────────────────────────────
    val textPrimary = Color(0xFF4A3A2C)
    val textMuted = Color(0xFFB49B7E)
    val accentViolet = Color(0xFF8B5CC9)

    // ── Hero CTA (coral → amber, matches the home screen) ──────────
    val heroCtaTop = Color(0xFFFF8A4C)
    val heroCtaBottom = Color(0xFFFFB03A)
    val heroCtaText = Color(0xFFFFFFFF)

    // ── Progress ────────────────────────────────────────────────────
    val progressTrack = Color(0xFFEFE3C8)
    val progressFill = Color(0xFF5FBF6B)
    val progressText = Color(0xFF3F9E5E)

    // ── Path ────────────────────────────────────────────────────────
    // The road ahead is a warm plum dash; conquered stretches turn gold.
    val pathFuture = Color(0xFF96606E)
    val pathProgress = Color(0xFFF0A83C)
    val pathProgressGlow = Color(0xFFFFC85C)
    val pathGlow = Color(0xFFFFC85C)

    // ── Node states ────────────────────────────────────────────────
    val nodeFace = Color(0xFFFFC85C)
    val nodeFaceDeep = Color(0xFFF0A03C)
    val nodeLocked = Color(0xFF9A6B7A)
    val nodeLockedRing = Color(0xFF7A5060)
    val nodeCurrentRing = Color(0xFFFFFFFF)
    val nodePerfectRing = Color(0xFFFFE08A)

    // ── Play pill ──────────────────────────────────────────────────
    val playPillBg = Color(0xFF3FBF5F)
    val playPillText = Color(0xFFFFFFFF)

    // ── Stars ───────────────────────────────────────────────────────
    val starFilled = Color(0xFFF5B93D)
    val starEmpty = Color(0xFFE8D9BC)

    // ── Misc chrome ────────────────────────────────────────────────
    val ribbonGold = Color(0xFFF5B93D)
    val sparkleGold = Color(0xFFFFC85C)
    val worldBadgeLocked = Color(0xFFB4A793)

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
 * Per-world visual identity. Each world owns a vivid accent AND a bright
 * region sky (top → horizon), so scrolling the campaign reads as travelling
 * through genuinely different times of day and terrains. Accents reuse the
 * game's multi-color language — gold, terracotta, green, coral, violet,
 * sky, frost, lime, blossom, periwinkle, twilight, magenta, rose — so no
 * single hue dominates the journey.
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
            skyTop = Color(0xFFF2B084),
            skyBottom = Color(0xFFC47B96),
        ),
        WorldTheme(
            2,
            "STONEWORKS",
            "Stone rises. Paths narrow.",
            accent = Color(0xFFE09A62),
            ambientTint = Color(0xFF2A1C10),
            skyTop = Color(0xFFEFA984),
            skyBottom = Color(0xFFC4756A),
        ),
        WorldTheme(
            3,
            "THE CROSSING",
            "Every turn moves everything.",
            accent = Color(0xFF63D98F),
            ambientTint = Color(0xFF0F2A1A),
            skyTop = Color(0xFFB8D8A0),
            skyBottom = Color(0xFF7FB886),
        ),
        WorldTheme(
            4,
            "CROWD",
            "Two balls. One world. Choose carefully.",
            accent = Color(0xFFF08A5A),
            ambientTint = Color(0xFF2A150C),
            skyTop = Color(0xFFF2A084),
            skyBottom = Color(0xFFD8708A),
        ),
        WorldTheme(
            5,
            "THE ABYSS",
            "The void watches. Do not fall.",
            accent = Color(0xFFA97CF0),
            ambientTint = Color(0xFF170F2E),
            skyTop = Color(0xFFB08CC8),
            skyBottom = Color(0xFF8A5CA8),
        ),
        WorldTheme(
            6,
            "CONVERGENCE",
            "All you've learned, at once.",
            accent = Color(0xFF6AC5F0),
            ambientTint = Color(0xFF0C2230),
            skyTop = Color(0xFF8FC4E8),
            skyBottom = Color(0xFF6FA8D8),
        ),
        WorldTheme(
            7,
            "FROST",
            "Ice remembers nothing. You slide or you stop.",
            accent = Color(0xFF8ADCF0),
            ambientTint = Color(0xFF0C2430),
            skyTop = Color(0xFFA8DCE8),
            skyBottom = Color(0xFF7FB8D0),
        ),
        WorldTheme(
            8,
            "THE GATE",
            "Switches hold the doors. Hold the switches.",
            accent = Color(0xFFC8E86A),
            ambientTint = Color(0xFF1E2A0C),
            skyTop = Color(0xFFC8E08A),
            skyBottom = Color(0xFFA8C468),
        ),
        WorldTheme(
            9,
            "SPRING",
            "The world pushes back. Predict the rebound.",
            accent = Color(0xFFF078AC),
            ambientTint = Color(0xFF2A0F1E),
            skyTop = Color(0xFFF0A8C0),
            skyBottom = Color(0xFFE088A8),
        ),
        WorldTheme(
            10,
            "SPECTRUM",
            "Every color has a home. Find them all.",
            accent = Color(0xFF7A96F5),
            ambientTint = Color(0xFF101C3A),
            skyTop = Color(0xFFA8B0F0),
            skyBottom = Color(0xFF8890D8),
        ),
        WorldTheme(
            11,
            "THE DEEP",
            "Frost, gates, springs, color — together.",
            accent = Color(0xFF9A8AF5),
            ambientTint = Color(0xFF161238),
            skyTop = Color(0xFF9890D0),
            skyBottom = Color(0xFF7870B0),
        ),
        WorldTheme(
            12,
            "MASTERY",
            "You know the world. Now master it.",
            accent = Color(0xFFD07AF0),
            ambientTint = Color(0xFF220F30),
            skyTop = Color(0xFFD890E0),
            skyBottom = Color(0xFFB870C8),
        ),
        WorldTheme(
            13,
            "THE VOID",
            "Beyond the pattern. Only the devoted arrive.",
            accent = Color(0xFFF07A96),
            ambientTint = Color(0xFF300F1A),
            skyTop = Color(0xFFC87890),
            skyBottom = Color(0xFFA85878),
        ),
        WorldTheme(
            14,
            "THE LABYRINTH",
            "Walls wake. Choose your turn well.",
            accent = Color(0xFFE0B05A),
            ambientTint = Color(0xFF2A2010),
            skyTop = Color(0xFFF2C484),
            skyBottom = Color(0xFFD89A6A),
        ),
        WorldTheme(
            15,
            "SUNSET FIELDS",
            "Long light. Long turns.",
            accent = Color(0xFFF09A5A),
            ambientTint = Color(0xFF2A180C),
            skyTop = Color(0xFFF2B084),
            skyBottom = Color(0xFFD88070),
        ),
        WorldTheme(
            16,
            "THE ORCHARD",
            "Ripe paths. Easy mistakes.",
            accent = Color(0xFF7CC96B),
            ambientTint = Color(0xFF12260F),
            skyTop = Color(0xFFB8D8A0),
            skyBottom = Color(0xFF8FC48E),
        ),
        WorldTheme(
            17,
            "EMBER PEAKS",
            "The higher you climb, the further it falls.",
            accent = Color(0xFFE8756B),
            ambientTint = Color(0xFF2A100C),
            skyTop = Color(0xFFF2A08A),
            skyBottom = Color(0xFFC86878),
        ),
        WorldTheme(
            18,
            "MIRROR LAKE",
            "Still water. Moving world.",
            accent = Color(0xFF5ABFB0),
            ambientTint = Color(0xFF0C2622),
            skyTop = Color(0xFFA0D8CC),
            skyBottom = Color(0xFF78B8B0),
        ),
        WorldTheme(
            19,
            "THE SPIRE",
            "One tower. Every trick.",
            accent = Color(0xFFA97CF0),
            ambientTint = Color(0xFF170F2E),
            skyTop = Color(0xFFB09CE0),
            skyBottom = Color(0xFF8A6CC8),
        ),
        WorldTheme(
            20,
            "DAYBREAK",
            "The journey ends where it began.",
            accent = Color(0xFFF5C75E),
            ambientTint = Color(0xFF2A2410),
            skyTop = Color(0xFFFFD9A0),
            skyBottom = Color(0xFFE8A87C),
        ),
    )
