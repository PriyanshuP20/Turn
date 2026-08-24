package com.example.turn.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Accessibility preferences provided app-wide from Settings (doc: "Accessibility").
 * Screens read these instead of querying DataStore directly.
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

val LocalHighContrast = staticCompositionLocalOf { false }

/** Motion duration honoring the reduced-motion preference. */
fun motionMillis(baseMs: Int, reducedMotion: Boolean): Int = if (reducedMotion) 1 else baseMs
