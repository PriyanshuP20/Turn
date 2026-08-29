package com.littlebridge.turn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * TURN is an always-dark game (task 2.6 decision): the deep midnight-indigo
 * world is the identity — there is no light scheme to maintain or drift
 * into broken states. The splash theme (Theme.Turn.Splash) matches this.
 */
private val TurnColorScheme =
    darkColorScheme(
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

@Composable
fun TurnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TurnColorScheme,
        typography = Typography,
        content = content,
    )
}
