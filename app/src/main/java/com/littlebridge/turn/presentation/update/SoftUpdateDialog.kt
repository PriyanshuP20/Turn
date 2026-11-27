package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Cyan
import com.littlebridge.turn.ui.theme.EndlessBottom
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.SuccessBottom

/**
 * Soft update sheet — a friendly, optional update invitation built on the
 * shared [UpdateSheetOverlay] design system.
 *
 * Related to force update but clearly less aggressive:
 *   - Sparkle orb instead of the refresh orb
 *   - Primary "Update Now" CTA plus a secondary "Maybe Later" pill
 *   - Dismissible (back, outside tap, and the Later button all dismiss)
 */
@Composable
fun SoftUpdateDialog(
    currentVersionName: String,
    onUpdateClick: () -> Unit,
    onLaterClick: () -> Unit,
) {
    UpdateSheetOverlay(dismissable = true, onDismiss = onLaterClick) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UpdateOrb(symbol = UpdateOrbSymbol.SPARKLE)

            Spacer(modifier = Modifier.height(18.dp))

            UpdateTitle(text = stringResource(R.string.soft_update_title))

            Spacer(modifier = Modifier.height(10.dp))

            UpdateBodyText(text = stringResource(R.string.soft_update_description))

            Spacer(modifier = Modifier.height(20.dp))

            UpdateFeatureCard(items = softUpdateFeatures())

            Spacer(modifier = Modifier.height(22.dp))

            UpdateButton(
                text = stringResource(R.string.update_button_now_arrow),
                enabled = true,
                onClick = onUpdateClick,
                showDownloadIcon = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            UpdateButton(
                text = stringResource(R.string.update_button_maybe_later),
                enabled = true,
                onClick = onLaterClick,
                isPrimary = false,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun softUpdateFeatures(): List<UpdateFeatureItem> =
    listOf(
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_performance),
            subtitle = null,
            icon = UpdateFeatureIcon.SPEED,
            accentTop = Cyan,
            accentBottom = EndlessBottom,
        ),
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_improvements),
            subtitle = null,
            icon = UpdateFeatureIcon.STAR,
            accentTop = PlayTop,
            accentBottom = PlayBottom,
        ),
        UpdateFeatureItem(
            title = stringResource(R.string.update_perk_bugs),
            subtitle = null,
            icon = UpdateFeatureIcon.SHIELD,
            accentTop = Mint,
            accentBottom = SuccessBottom,
        ),
    )
