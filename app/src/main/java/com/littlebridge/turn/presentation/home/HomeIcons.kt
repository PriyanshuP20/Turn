package com.littlebridge.turn.presentation.home

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.littlebridge.turn.R

/**
 * Icon system for the home screen, matching the cream "storybook" redesign.
 * Every glyph is a vector drawable (res/drawable/ic_home_*.xml) drawn in the
 * same rounded, filled style so the set reads as one family. Tint is applied
 * by the caller; icons are always paired with a text label, so they are
 * decorative for accessibility purposes.
 */
enum class HomeIconKind(
    @DrawableRes val resId: Int,
) {
    PLAY(R.drawable.ic_home_play),
    LEVELS(R.drawable.ic_home_levels),
    DAILY(R.drawable.ic_home_daily),
    ENDLESS(R.drawable.ic_home_endless),
    CHARACTER(R.drawable.ic_home_character),
    CREATE(R.drawable.ic_home_create),
    STATS(R.drawable.ic_home_stats),
    SETTINGS(R.drawable.ic_home_settings),
    CROWN(R.drawable.ic_home_crown),
    SPARKLE(R.drawable.ic_home_sparkle),
}

@Composable
fun HomeIcon(
    kind: HomeIconKind,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(kind.resId),
        contentDescription = null,
        tint = tint,
        modifier = modifier,
    )
}
