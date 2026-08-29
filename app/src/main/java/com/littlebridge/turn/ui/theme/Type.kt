package com.littlebridge.turn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R

/**
 * Type system (task 2.1): Space Grotesk carries the display voice — titles,
 * level counters, win screens, section labels — while Inter handles body
 * copy. Both are OFL-licensed variable fonts (licenses in docs/licenses/);
 * every weight below resolves through the variable `wght` axis from a
 * single file per family.
 */
private val Display =
    FontFamily(
        Font(R.font.space_grotesk, FontWeight.Normal),
        Font(R.font.space_grotesk, FontWeight.Medium),
        Font(R.font.space_grotesk, FontWeight.SemiBold),
        Font(R.font.space_grotesk, FontWeight.Bold),
        Font(R.font.space_grotesk, FontWeight.ExtraBold),
    )

private val Body =
    FontFamily(
        Font(R.font.inter, FontWeight.Normal),
        Font(R.font.inter, FontWeight.Medium),
        Font(R.font.inter, FontWeight.SemiBold),
        Font(R.font.inter, FontWeight.Bold),
    )

val Typography =
    Typography(
        displayLarge =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 52.sp,
                lineHeight = 60.sp,
                letterSpacing = 6.sp,
            ),
        displayMedium =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 42.sp,
                lineHeight = 50.sp,
                letterSpacing = 5.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                lineHeight = 42.sp,
                letterSpacing = 4.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = 2.sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                letterSpacing = 1.5.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                letterSpacing = 3.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 1.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.8.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = Body,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = Body,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = Body,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 2.5.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 2.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = Display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.5.sp,
            ),
    )
