package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet

/**
 * Soft update bottom sheet (PRD §14, §15, §32 + UI Enhancement Review).
 *
 * Related to force update but clearly less aggressive:
 *   - ✨ icon instead of ↻
 *   - "A New Version Is Here" title
 *   - Perks list
 *   - "Update Now" primary + "Maybe Later" text button
 *   - Dismissible (back, outside tap, swipe all allowed)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoftUpdateDialog(
    currentVersionName: String,
    onUpdateClick: () -> Unit,
    onLaterClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onLaterClick, // Swipe down or outside tap = Later
        sheetState = sheetState,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(OutlineSoft),
            )
        },
        scrimColor = Color.Black.copy(alpha = 0.6f),
        containerColor = Color(0xFF1A1B2E),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ✨ icon in rounded box
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Gold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "✨",
                    fontSize = 26.sp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = stringResource(R.string.soft_update_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Snow,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Description
            Text(
                text = stringResource(R.string.soft_update_description),
                style = MaterialTheme.typography.bodyMedium,
                color = Mist,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Perks card
            PerksCard()

            Spacer(modifier = Modifier.height(20.dp))

            // Update Now button
            UpdateButton(
                text = stringResource(R.string.update_button_now_arrow),
                enabled = true,
                onClick = onUpdateClick,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Maybe Later — text button, not aggressive
            Surface(
                onClick = onLaterClick,
                color = Color.Transparent,
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.update_button_maybe_later),
                    style = MaterialTheme.typography.labelLarge,
                    color = Mist.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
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
            PerkRow(text = stringResource(R.string.update_perk_performance))
            PerkRow(text = stringResource(R.string.update_perk_improvements))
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
