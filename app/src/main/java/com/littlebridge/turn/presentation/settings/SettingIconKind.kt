package com.littlebridge.turn.presentation.settings

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.littlebridge.turn.R

/**
 * Icon system for the settings screen. Every glyph is a vector drawable
 * (res/drawable/ic_set_*.xml) in the same rounded, friendly family as the
 * home icons; each row owns an accent hue used for both the glyph and its
 * bubble tint, so sections stay colorful without becoming a rainbow.
 */
enum class SettingIconKind(
    @DrawableRes val resId: Int,
    val accent: Color,
) {
    SOUND(R.drawable.ic_set_sound, Color(0xFF7C6CFF)),
    HAPTICS(R.drawable.ic_set_haptics, Color(0xFFF5A63B)),
    BELL(R.drawable.ic_set_bell, Color(0xFFF0A93B)),
    CHARACTER(R.drawable.ic_set_character, Color(0xFF8A94A6)),
    HAND(R.drawable.ic_set_hand, Color(0xFFE8975A)),
    TUTORIAL(R.drawable.ic_set_tutorial, Color(0xFFEF6292)),
    LEAF(R.drawable.ic_set_leaf, Color(0xFF5FAE5A)),
    CONTRAST(R.drawable.ic_set_contrast, Color(0xFF5B6472)),
    GLOBE(R.drawable.ic_set_globe, Color(0xFF4D9FFF)),
    CLOUD(R.drawable.ic_set_cloud, Color(0xFF4D9FFF)),
    RESTORE(R.drawable.ic_set_restore, Color(0xFF3FB8A8)),
    TRASH(R.drawable.ic_set_trash, Color(0xFFE8654F)),
    CHART(R.drawable.ic_set_chart, Color(0xFF9B59D8)),
    WARNING(R.drawable.ic_set_warning, Color(0xFFE8654F)),
    ABOUT(R.drawable.ic_set_about, Color(0xFFB76BFF)),
    SHIELD(R.drawable.ic_set_shield, Color(0xFF3F9E5E)),
    MUSIC(R.drawable.ic_set_music, Color(0xFFEF6292)),
    LOCK(R.drawable.ic_set_lock, Color(0xFF8A7460)),
}

@Composable
fun SettingIcon(
    kind: SettingIconKind,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(kind.resId),
        contentDescription = null,
        tint = kind.accent,
        modifier = modifier,
    )
}
