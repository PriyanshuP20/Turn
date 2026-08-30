package com.littlebridge.turn.presentation.monetization

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.monetization.billing.PurchaseState
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow

/**
 * Purchase result dialog (PREMIUM_USER_FLOW_SPEC §9).
 */
@Composable
fun PurchaseResultDialog(
    state: PurchaseState,
    onDismiss: () -> Unit,
) {
    when (state) {
        PurchaseState.SUCCESS -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = NightElevated,
                title = { Text(stringResource(R.string.purchase_success_title), color = Snow, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = stringResource(R.string.purchase_success_message),
                        color = Mist,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    Surface(
                        onClick = onDismiss,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                        color = Mint,
                    ) {
                        Text(
                            text = stringResource(R.string.purchase_done),
                            color = Snow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                },
            )
        }
        PurchaseState.FAILED -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = NightElevated,
                title = { Text(stringResource(R.string.purchase_failed_title), color = Snow, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = stringResource(R.string.purchase_failed_message),
                        color = Mist,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.purchase_done), color = Mist)
                    }
                },
            )
        }
        PurchaseState.PENDING -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = NightElevated,
                title = { Text(stringResource(R.string.purchase_pending_title), color = Snow, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = stringResource(R.string.purchase_pending_message),
                        color = Mist,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.purchase_done), color = Mist)
                    }
                },
            )
        }
        PurchaseState.CANCELLED -> {
            // Don't show a dialog for cancellations — just dismiss
        }
        else -> { /* IDLE, IN_PROGRESS, VERIFYING — no dialog */ }
    }
}
