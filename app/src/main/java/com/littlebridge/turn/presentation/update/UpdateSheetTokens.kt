package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow

/**
 * Shared design tokens for every update-related sheet (force, soft, and
 * future update states). One source of truth for surfaces, borders,
 * typography accents, spacing and motion timing.
 */
object UpdateSheetTokens {
    val SheetShape = RoundedCornerShape(32.dp)
    val CardShape = RoundedCornerShape(22.dp)
    val PillShape = RoundedCornerShape(50)

    val SheetMarginHorizontal = 14.dp
    val SheetMarginBottom = 16.dp
    val ContentPaddingHorizontal = 24.dp
    val MaxSheetWidth = 440.dp

    // Deep plum glass surface with a subtle violet tint.
    val SheetTop = Color(0xFF2A1C42)
    val SheetBottom = Color(0xFF160E24)
    val CardSurface = Color(0xFF2E2048)
    val CardBorder = OutlineSoft.copy(alpha = 0.55f)

    // Thin luminous border: light catches the top edge, violet the bottom.
    val SheetBorderTop = Snow.copy(alpha = 0.20f)
    val SheetBorderBottom = PlayTop.copy(alpha = 0.10f)

    val TextPrimary = Snow
    val TextSecondary = Mist
    val TextMuted = Mist.copy(alpha = 0.55f)

    const val SHEET_ENTRANCE_MS = 450
}
