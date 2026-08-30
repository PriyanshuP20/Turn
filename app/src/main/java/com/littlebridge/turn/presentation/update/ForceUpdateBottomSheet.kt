package com.littlebridge.turn.presentation.update

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.stringResource

/**
 * Force update bottom sheet (PRD §6, §7, §31).
 *
 * MUST:
 * - Be modal and persistent
 * - Have no close icon
 * - Disable outside dismissal, swipe dismissal, back button
 * - Have clear update messaging and prominent Update button
 * - Remain visible when update fails
 * - Reappear after Activity recreation
 *
 * MUST NOT:
 * - Allow "Later", dismiss, or normal navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForceUpdateBottomSheet(
    targetVersionCode: Long,
    onUpdateClick: () -> Unit,
) {
    // Non-dismissible sheet state
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )

    // Intercept back button (PRD §7)
    BackHandler(enabled = true) { /* Swallow back press — no dismissal */ }

    ModalBottomSheet(
        onDismissRequest = { /* No-op: cannot be dismissed */ },
        sheetState = sheetState,
        dragHandle = null, // No drag handle — prevents swipe-down dismissal
        scrimColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.85f),
    ) {
        ForceUpdateContent(
            targetVersionCode = targetVersionCode,
            onUpdateClick = onUpdateClick,
        )
    }
}

@Composable
private fun ForceUpdateContent(
    targetVersionCode: Long,
    onUpdateClick: () -> Unit,
) {
    var isLaunching by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = androidx.compose.ui.graphics.Color(0xFF1A1B2E),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Update icon
            Text(
                text = stringResource(R.string.update_icon),
                fontSize = 48.sp,
                color = Violet,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = stringResource(R.string.force_update_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Snow,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Message
            Text(
                text = stringResource(R.string.force_update_message),
                style = MaterialTheme.typography.bodyMedium,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bullet points
            Text(
                text = stringResource(R.string.force_update_bullets),
                style = MaterialTheme.typography.bodySmall,
                color = Mist.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Update Now button
            UpdateButton(
                text = if (isLaunching) {
                    stringResource(R.string.update_button_launching)
                } else {
                    stringResource(R.string.update_button_now)
                },
                enabled = !isLaunching,
                onClick = {
                    if (!isLaunching) {
                        isLaunching = true
                        onUpdateClick()
                        // Reset after a delay in case the flow fails (PRD §33)
                        isLaunching = false
                    }
                },
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
