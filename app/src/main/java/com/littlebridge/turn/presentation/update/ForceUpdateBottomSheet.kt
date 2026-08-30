package com.littlebridge.turn.presentation.update

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet

/**
 * Force update overlay (PRD §6, §7, §31 + UI Enhancement Review).
 *
 * This is NOT a ModalBottomSheet — it is a full-screen Box overlay with a
 * bottom-aligned card. This guarantees the user cannot dismiss it by:
 *   - Swiping down (no sheet to swipe)
 *   - Tapping outside (the scrim consumes all touches)
 *   - Pressing back (BackHandler swallows it)
 *   - Navigation (the overlay covers all app content)
 *
 * States:
 *   - IDLE: Initial force update prompt
 *   - LOADING: "Opening Update..." with spinner
 *   - ERROR: "Couldn't start update" with Try Again
 *   - RETURNED: "Your app hasn't been updated yet" with Update Again
 */
@Composable
fun ForceUpdateBottomSheet(
    currentVersionName: String,
    updateAttempted: Boolean,
    onUpdateClick: () -> Unit,
) {
    // Intercept back button — swallow it completely (PRD §7)
    BackHandler(enabled = true) { /* No-op: cannot dismiss */ }

    var sheetState by remember { mutableStateOf(ForceSheetState.IDLE) }

    // Full-screen overlay — blocks all interaction with the app beneath
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Bottom card (looks like a bottom sheet but is not dismissible)
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color(0xFF1A1B2E),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AnimatedContent(
                targetState = sheetState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "force_update_state",
            ) { state ->
                when (state) {
                    ForceSheetState.IDLE -> {
                        if (updateAttempted) {
                            ReturnedContent(
                                currentVersionName = currentVersionName,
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
                    ForceSheetState.ERROR -> ErrorContent(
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Icon in rounded box
        UpdateIconBox(icon = "↻", iconColor = Violet)

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = stringResource(R.string.force_update_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Snow,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Description
        Text(
            text = stringResource(R.string.force_update_description),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Perks card
        PerksCard()

        Spacer(modifier = Modifier.height(16.dp))

        // Version info card
        VersionInfoCard(currentVersionName = currentVersionName)

        Spacer(modifier = Modifier.height(20.dp))

        // Update Now button
        UpdateButton(
            text = stringResource(R.string.update_button_now_arrow),
            enabled = true,
            onClick = onUpdateClick,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Footer
        Text(
            text = stringResource(R.string.force_update_footer),
            style = MaterialTheme.typography.labelSmall,
            color = Mist.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ═════════════════════════════════════════════════════════════════
// STATE: RETURNED — User came back from Play Store without updating
// ═════════════════════════════════════════════════════════════════

@Composable
private fun ReturnedContent(
    currentVersionName: String,
    onUpdateClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        UpdateIconBox(icon = "↑", iconColor = Coral)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.force_update_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Snow,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.force_update_returned_message),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpdateButton(
            text = stringResource(R.string.update_button_again_arrow),
            enabled = true,
            onClick = onUpdateClick,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ═════════════════════════════════════════════════════════════════
// STATE: LOADING — Opening update...
// ═════════════════════════════════════════════════════════════════

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Spinner
        Text(
            text = "◌",
            fontSize = 48.sp,
            color = Violet,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.force_update_loading_title),
            style = MaterialTheme.typography.titleMedium,
            color = Snow,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.force_update_loading_message),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.force_update_loading_warning),
            style = MaterialTheme.typography.labelSmall,
            color = Gold.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ═════════════════════════════════════════════════════════════════
// STATE: ERROR — Couldn't start update
// ═════════════════════════════════════════════════════════════════

@Composable
private fun ErrorContent(onTryAgain: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "⚠",
            fontSize = 44.sp,
            color = Coral,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.force_update_error_title),
            style = MaterialTheme.typography.titleMedium,
            color = Snow,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.force_update_error_message),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        Spacer(modifier = Modifier.height(24.dp))

        UpdateButton(
            text = stringResource(R.string.update_button_try_again),
            enabled = true,
            onClick = onTryAgain,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ═════════════════════════════════════════════════════════════════
// SHARED COMPONENTS
// ═════════════════════════════════════════════════════════════════

/** Icon inside a rounded box. */
@Composable
private fun UpdateIconBox(icon: String, iconColor: Color) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(iconColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = icon,
            fontSize = 28.sp,
            color = iconColor,
        )
    }
}

/** Perks card with checkmark list. */
@Composable
private fun PerksCard() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NightElevated.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PerkRow(text = stringResource(R.string.update_perk_features))
            PerkRow(text = stringResource(R.string.update_perk_performance))
            PerkRow(text = stringResource(R.string.update_perk_bugs))
        }
    }
}

@Composable
private fun PerkRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "✓",
            color = Violet,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Mist,
        )
    }
}

/** Version info card showing current version. */
@Composable
private fun VersionInfoCard(currentVersionName: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NightElevated.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.update_version_current),
                    style = MaterialTheme.typography.labelSmall,
                    color = Mist.copy(alpha = 0.6f),
                )
                Text(
                    text = "v$currentVersionName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Snow,
                    fontWeight = FontWeight.Medium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.update_version_latest),
                    style = MaterialTheme.typography.labelSmall,
                    color = Mist.copy(alpha = 0.6f),
                )
                Text(
                    text = stringResource(R.string.update_version_new),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Violet,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
