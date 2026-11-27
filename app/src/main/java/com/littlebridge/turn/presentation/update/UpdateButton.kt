package com.littlebridge.turn.presentation.update

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayGlow
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow

/**
 * Shared update CTA — a premium gradient pill with a soft glow halo,
 * an animated shimmer sweep and gentle press feedback.
 *
 * - Primary: violet→pink gradient fill, white text, glowing aura.
 * - Secondary: translucent pill with a soft outline (for "Maybe Later").
 */
@Composable
fun UpdateButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    showDownloadIcon: Boolean = false,
) {
    if (isPrimary) {
        UpdatePrimaryCta(text, enabled, onClick, showDownloadIcon, modifier)
    } else {
        UpdateSecondaryCta(text, enabled, onClick, modifier)
    }
}

@Composable
private fun UpdatePrimaryCta(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    showDownloadIcon: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "ctaPress",
    )

    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "ctaShimmer")
    val shimmer by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(3200), RepeatMode.Restart),
        label = "shimmerPos",
    )
    val shimmerPos = if (reducedMotion) -0.5f else shimmer
    val ctaAlpha = if (enabled) 1f else 0.45f

    Box(
        modifier =
            modifier
                .shadow(
                    elevation = if (enabled) 18.dp else 0.dp,
                    shape = UpdateSheetTokens.PillShape,
                    ambientColor = PlayGlow.copy(alpha = 0.55f),
                    spotColor = PlayGlow.copy(alpha = 0.75f),
                )
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = ctaAlpha
                }
                .clip(UpdateSheetTokens.PillShape)
                .background(Brush.horizontalGradient(listOf(PlayTop, PlayBottom)))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Top sheen for a subtle 3D feel.
            drawRect(
                brush =
                    Brush.verticalGradient(
                        listOf(Snow.copy(alpha = 0.18f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.55f,
                    ),
            )
            // Shimmer sweep.
            val sx = shimmerPos * size.width
            drawRect(
                brush =
                    Brush.linearGradient(
                        listOf(Color.Transparent, Snow.copy(alpha = 0.22f), Color.Transparent),
                        start = Offset(sx - size.width * 0.18f, 0f),
                        end = Offset(sx + size.width * 0.18f, size.height),
                    ),
            )
        }

        Row(
            modifier =
                Modifier
                    .heightIn(min = 54.dp)
                    .padding(horizontal = 22.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showDownloadIcon) {
                UpdateDownloadIcon()
                Spacer(modifier = Modifier.width(9.dp))
            }
            Text(
                text = text,
                style =
                    MaterialTheme.typography.labelLarge.copy(
                        color = Snow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.4.sp,
                    ),
            )
        }
    }
}

@Composable
private fun UpdateSecondaryCta(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .clip(UpdateSheetTokens.PillShape)
                .background(Color.White.copy(alpha = 0.03f))
                .border(1.dp, OutlineSoft.copy(alpha = 0.7f), UpdateSheetTokens.PillShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    color = Mist,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    letterSpacing = 0.3.sp,
                ),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        )
    }
}
