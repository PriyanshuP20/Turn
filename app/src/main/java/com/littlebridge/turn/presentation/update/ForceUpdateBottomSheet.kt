package com.littlebridge.turn.presentation.update

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Cyan
import com.littlebridge.turn.ui.theme.EndlessBottom
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.SuccessBottom

/**
 * Force update overlay — a premium, mandatory full-screen barrier built on
 * the shared [UpdateSheetOverlay] design system.
 *
 * This is NOT a ModalBottomSheet — it is a full-screen overlay with a
 * floating glass sheet. The user cannot dismiss it by:
 *   - Swiping down (no sheet to swipe)
 *   - Tapping outside (the scrim consumes all touches)
 *   - Pressing back (BackHandler swallows it)
 *   - Navigation (the overlay covers all app content)
 *
 * States: initial prompt, "returned from Store" prompt, loading, and error.
 */
@Composable
fun ForceUpdateBottomSheet(
    currentVersionName: String,
    updateAttempted: Boolean,
    onUpdateClick: () -> Unit,
) {
    var sheetState by remember { mutableStateOf(ForceSheetState.IDLE) }

    UpdateSheetOverlay(dismissable = false, onDismiss = {}) {
        AnimatedContent(
            targetState = sheetState,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
            },
            label = "force_update_state",
        ) { state ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (state) {
                    ForceSheetState.IDLE -> {
                        if (updateAttempted) {
                            ReturnedContent(
                                onUpdateClick = {
                                    sheetState = ForceSheetState.LOADING
                                    onUpdateClick()
                                },
                            )
                        } else {
                            IdleContent(
                                currentVersionName = currentVersionName,
                                onUpdateClick = {
                                    sheetState = ForceSheetState.LOADING
                                    onUpdateClick()
                                },
                            )
                        }
                    }
                    ForceSheetState.LOADING -> LoadingContent()
                    ForceSheetState.ERROR ->
                        ErrorContent(
                            onTryAgain = {
                                sheetState = ForceSheetState.LOADING
                                onUpdateClick()
                            },
                        )
                }
            }
        }
    }
}

private enum class ForceSheetState { IDLE, LOADING, ERROR }

// ═════════════════════════════════════════════════════════════════
// STATE: IDLE — Initial force update prompt
// ═════════════════════════════════════════════════════════════════

@Composable
private fun IdleContent(
    currentVersionName: String,
    onUpdateClick: () -> Unit,
) {
    UpdateOrb(symbol = UpdateOrbSymbol.REFRESH)

    Spacer(modifier = Modifier.height(18.dp))

    UpdateTitle(text = stringResource(R.string.force_update_title))

    Spacer(modifier = Modifier.height(10.dp))

    UpdateBodyText(text = stringResource(R.string.force_update_description))

    Spacer(modifier = Modifier.height(20.dp))

    UpdateFeatureCard(items = forceUpdateFeatures())

    Spacer(modifier = Modifier.height(14.dp))

    VersionComparisonCard(currentVersionName = currentVersionName)

    Spacer(modifier = Modifier.height(22.dp))

    UpdateButton(
        text = stringResource(R.string.update_button_now_arrow),
        enabled = true,
        onClick = onUpdateClick,
        showDownloadIcon = true,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    UpdateFooterNote(text = stringResource(R.string.force_update_footer))

    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun forceUpdateFeatures(): List<UpdateFeatureItem> =
    listOf(
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_features),
            subtitle = stringResource(R.string.update_perk_features_desc),
            icon = UpdateFeatureIcon.STAR,
            accentTop = PlayTop,
            accentBottom = PlayBottom,
        ),
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_performance),
            subtitle = stringResource(R.string.update_perk_performance_desc),
            icon = UpdateFeatureIcon.SPEED,
            accentTop = Cyan,
            accentBottom = EndlessBottom,
        ),
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_bugs),
            subtitle = stringResource(R.string.update_perk_bugs_desc),
            icon = UpdateFeatureIcon.SHIELD,
            accentTop = Mint,
            accentBottom = SuccessBottom,
        ),
    )

// ═════════════════════════════════════════════════════════════════
// STATE: RETURNED — User came back without updating
// ═════════════════════════════════════════════════════════════════

@Composable
private fun ReturnedContent(onUpdateClick: () -> Unit) {
    UpdateOrb(
        symbol = UpdateOrbSymbol.REFRESH,
        accentTop = Coral,
        accentBottom = Color(0xFFE05570),
        glowColor = Coral,
    )

    Spacer(modifier = Modifier.height(18.dp))

    UpdateTitle(text = stringResource(R.string.force_update_title))

    Spacer(modifier = Modifier.height(10.dp))

    UpdateBodyText(text = stringResource(R.string.force_update_returned_message))

    Spacer(modifier = Modifier.height(26.dp))

    UpdateButton(
        text = stringResource(R.string.update_button_again_arrow),
        enabled = true,
        onClick = onUpdateClick,
        showDownloadIcon = true,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(10.dp))
}

// ═════════════════════════════════════════════════════════════════
// STATE: LOADING — Opening update...
// ═════════════════════════════════════════════════════════════════

@Composable
private fun LoadingContent() {
    UpdateProgressRing()

    Spacer(modifier = Modifier.height(18.dp))

    Text(
        text = stringResource(R.string.force_update_loading_title),
        style = MaterialTheme.typography.titleMedium,
        color = Snow,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
    )

    Spacer(modifier = Modifier.height(8.dp))

    UpdateBodyText(text = stringResource(R.string.force_update_loading_message))

    Spacer(modifier = Modifier.height(16.dp))

    // Warning chip.
    Surface(
        shape = RoundedCornerShape(50),
        color = Gold.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.30f)),
    ) {
        Text(
            text = stringResource(R.string.force_update_loading_warning),
            style =
                MaterialTheme.typography.labelSmall.copy(
                    color = Gold.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
}

// ═════════════════════════════════════════════════════════════════
// STATE: ERROR — Couldn't start update
// ═════════════════════════════════════════════════════════════════

@Composable
private fun ErrorContent(onTryAgain: () -> Unit) {
    UpdateWarningIllustration()

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = stringResource(R.string.force_update_error_title),
        style = MaterialTheme.typography.titleMedium,
        color = Snow,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
    )

    Spacer(modifier = Modifier.height(8.dp))

    UpdateBodyText(text = stringResource(R.string.force_update_error_message))

    Spacer(modifier = Modifier.height(24.dp))

    UpdateButton(
        text = stringResource(R.string.update_button_try_again),
        enabled = true,
        onClick = onTryAgain,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(10.dp))
}
