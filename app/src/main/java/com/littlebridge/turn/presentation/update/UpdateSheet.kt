package com.littlebridge.turn.presentation.update

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.PlayGlow
import com.littlebridge.turn.ui.theme.Snow

/**
 * Hosts the app content and any update overlay in one semantics tree.
 *
 * A force update is a modal blocker: the content behind it must not be
 * reachable by TalkBack, and the overlay must be the first traversal stop.
 * [hideContentBehind] is true only for mandatory updates — soft banners and
 * snackbars leave the app's navigation fully accessible.
 */
@Composable
internal fun UpdateOverlayHost(
    hideContentBehind: Boolean,
    content: @Composable () -> Unit,
    overlay: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .semantics { if (hideContentBehind) hideFromAccessibility() },
        ) {
            content()
        }
        Box(
            Modifier
                .fillMaxSize()
                .semantics {
                    isTraversalGroup = true
                    traversalIndex = -1f
                },
        ) {
            overlay()
        }
    }
}

/**
 * Full-screen overlay hosting a floating premium update sheet.
 *
 * The app behind stays visible through a dark scrim with a violet ambient
 * glow, so the sheet feels connected to the app while floating above it.
 *
 * Shared by all update states:
 *   - [dismissable] = false → mandatory update (back is swallowed, scrim
 *     taps are consumed, the sheet cannot be dismissed).
 *   - [dismissable] = true  → optional update (back and scrim taps invoke
 *     [onDismiss]).
 *
 * The sheet slides up and its content fades in with a slight stagger;
 * both are skipped when reduced motion is enabled.
 */
@Composable
fun UpdateSheetOverlay(
    dismissable: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(enabled = true) { if (dismissable) onDismiss() }

    val reducedMotion = LocalReducedMotion.current
    val entrance = remember(reducedMotion) { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion && entrance.value < 1f) {
            entrance.animateTo(
                1f,
                tween(UpdateSheetTokens.SHEET_ENTRANCE_MS, easing = FastOutSlowInEasing),
            )
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val sheetMaxHeight = maxHeight - 40.dp

        // Dark translucent scrim — consumes all touches.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.80f))
                    .pointerInput(dismissable, onDismiss) {
                        detectTapGestures { if (dismissable) onDismiss() }
                    },
        )

        // Ambient violet glow rising from behind the sheet.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.94f
            val radius = size.width * 0.85f
            drawCircle(
                brush =
                    Brush.radialGradient(
                        listOf(PlayGlow.copy(alpha = 0.20f * entrance.value), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = radius,
                    ),
                center = Offset(cx, cy),
                radius = radius,
            )
        }

        // Floating glass sheet.
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = UpdateSheetTokens.SheetMarginBottom)
                    .padding(horizontal = UpdateSheetTokens.SheetMarginHorizontal)
                    .widthIn(max = UpdateSheetTokens.MaxSheetWidth)
                    .fillMaxWidth()
                    .heightIn(max = sheetMaxHeight)
                    .pointerInput(Unit) { detectTapGestures { /* Consume taps on the sheet body */ } }
                    .graphicsLayer {
                        translationY = (1f - entrance.value) * 140.dp.toPx()
                        alpha = entrance.value
                    }
                    .shadow(
                        elevation = 28.dp,
                        shape = UpdateSheetTokens.SheetShape,
                        ambientColor = PlayGlow.copy(alpha = 0.35f),
                        spotColor = PlayGlow.copy(alpha = 0.45f),
                    )
                    .clip(UpdateSheetTokens.SheetShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(UpdateSheetTokens.SheetTop, UpdateSheetTokens.SheetBottom),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush =
                            Brush.verticalGradient(
                                listOf(
                                    UpdateSheetTokens.SheetBorderTop,
                                    UpdateSheetTokens.SheetBorderBottom,
                                ),
                            ),
                        shape = UpdateSheetTokens.SheetShape,
                    ),
        ) {
            // Inner top highlight — a thin light catch along the rim.
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Snow.copy(alpha = 0.28f), Color.Transparent),
                            ),
                        ),
            )

            // Drag handle.
            Box(
                modifier =
                    Modifier
                        .padding(top = 12.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Snow.copy(alpha = 0.30f))
                        .align(Alignment.CenterHorizontally),
            )

            // Scrollable content — never clips on small screens, staggered entrance.
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .graphicsLayer {
                            val p = ((entrance.value - 0.35f) / 0.65f).coerceIn(0f, 1f)
                            alpha = p
                            translationY = (1f - p) * 24.dp.toPx()
                        }
                        .padding(horizontal = UpdateSheetTokens.ContentPaddingHorizontal)
                        .padding(top = 18.dp, bottom = 14.dp),
            ) {
                content()
            }
        }
    }
}

/** Large gradient headline — the strongest textual element of the sheet. */
@Composable
fun UpdateTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style =
            MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp,
                brush = Brush.verticalGradient(listOf(Snow, Color(0xFFC9B8FF))),
            ),
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Sheet description — comfortable, centered, softly lit body copy. */
@Composable
fun UpdateBodyText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style =
            MaterialTheme.typography.bodyMedium.copy(
                color = Mist.copy(alpha = 0.9f),
                lineHeight = 21.sp,
            ),
        textAlign = TextAlign.Center,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
    )
}

/** Small muted note under the CTA (e.g. "Update is required to continue"). */
@Composable
fun UpdateFooterNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UpdateLockIcon(tint = Mist.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style =
                MaterialTheme.typography.labelSmall.copy(
                    color = UpdateSheetTokens.TextMuted,
                    letterSpacing = 0.4.sp,
                ),
            textAlign = TextAlign.Center,
        )
    }
}
