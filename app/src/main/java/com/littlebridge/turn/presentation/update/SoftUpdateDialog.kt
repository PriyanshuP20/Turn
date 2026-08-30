package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet

/**
 * Soft update dialog (PRD §14, §15, §32).
 *
 * Non-blocking — user can choose Update or Later.
 * App remains fully usable if dismissed.
 */
@Composable
fun SoftUpdateDialog(
    targetVersionCode: Long,
    onUpdateClick: () -> Unit,
    onLaterClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = androidx.compose.ui.graphics.Color(0xFF1A1B2E),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.update_icon),
                fontSize = 36.sp,
                color = Violet,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.soft_update_title),
                style = MaterialTheme.typography.titleMedium,
                color = Snow,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.soft_update_message),
                style = MaterialTheme.typography.bodySmall,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Later button
                UpdateButton(
                    text = stringResource(R.string.update_button_later),
                    enabled = true,
                    onClick = onLaterClick,
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                )
                // Update button
                UpdateButton(
                    text = stringResource(R.string.update_button_update),
                    enabled = true,
                    onClick = onUpdateClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
