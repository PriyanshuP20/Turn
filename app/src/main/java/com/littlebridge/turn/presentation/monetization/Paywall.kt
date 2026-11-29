package com.littlebridge.turn.presentation.monetization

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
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
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet
import kotlinx.coroutines.launch

/**
 * Paywall modal (PREMIUM_USER_FLOW_SPEC §9).
 *
 * Shown when a free user hits a premium gate (undo limit, hint lock, character lock).
 * Compact version of the premium screen — does NOT block app usage.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paywall(
    trigger: String,
    onUpgrade: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Hide the sheet through Material's animation before removing it from
    // composition; dropping it instantly looks like a jump at large fonts.
    fun dismiss() {
        scope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = { dismiss() },
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        containerColor = NightElevated,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ✨ icon
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Gold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "✨", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.titleLarge,
                color = Snow,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = paywallMessage(trigger),
                style = MaterialTheme.typography.bodyMedium,
                color = Mist,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Compact perks
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NightElevated.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PaywallPerk(text = stringResource(R.string.premium_perk_no_ads))
                    PaywallPerk(text = stringResource(R.string.premium_perk_characters))
                    PaywallPerk(text = stringResource(R.string.premium_perk_undo))
                    PaywallPerk(text = stringResource(R.string.premium_perk_hints))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Upgrade button
            Surface(
                onClick = onUpgrade,
                shape = RoundedCornerShape(14.dp),
                color = Violet,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.paywall_upgrade),
                    style = MaterialTheme.typography.titleMedium,
                    color = Snow,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 14.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Maybe Later
            Surface(
                onClick = { dismiss() },
                color = Color.Transparent,
            ) {
                Text(
                    text = stringResource(R.string.update_button_maybe_later),
                    style = MaterialTheme.typography.labelLarge,
                    color = Mist.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PaywallPerk(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "✓", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = Mist)
    }
}

@Composable
private fun paywallMessage(trigger: String): String =
    stringResource(
        when (trigger) {
            "undo_limit" -> R.string.paywall_msg_undo_limit
            "hint_locked" -> R.string.paywall_msg_hint_locked
            "character_locked" -> R.string.paywall_msg_character_locked
            else -> R.string.paywall_msg_default
        },
    )
