package com.littlebridge.turn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Violet,
    onPrimary = Snow,
    primaryContainer = VioletDeep,
    onPrimaryContainer = Snow,
    secondary = Cyan,
    onSecondary = Night,
    tertiary = Mint,
    onTertiary = Night,
    background = Night,
    onBackground = Snow,
    surface = NightElevated,
    onSurface = Snow,
    surfaceVariant = BoardSurface,
    onSurfaceVariant = Mist,
    outline = OutlineSoft,
    error = Coral,
    onError = Snow,
)

private val LightColorScheme = lightColorScheme(
    primary = VioletDeep,
    onPrimary = Snow,
    secondary = Cyan,
    tertiary = Mint,
    background = Color(0xFFEEF0FB),
    onBackground = Night,
    surface = Color(0xFFF7F8FF),
    onSurface = Night,
    surfaceVariant = Color(0xFFE2E5F6),
    onSurfaceVariant = Color(0xFF4A5079),
    outline = Color(0xFFC0C5E0),
    error = Coral,
    onError = Snow,
)

@Composable
fun TurnTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
