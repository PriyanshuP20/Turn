package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayGlow
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow

/**
 * Non-blocking status UI for a flexible (soft) update download.
 *
 * Both banners float above the content at the bottom edge inside a
 * touch-transparent full-screen box, so gameplay stays interactive
 * while the update downloads in the background.
 *
 * - [UpdateDownloadBanner] — live progress while Play reports DOWNLOADING.
 * - [UpdateReadySnackbar] — install/restart prompt once Play reports DOWNLOADED.
 */

@Composable
fun UpdateDownloadBanner(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        horizontal = UpdateSheetTokens.SheetMarginHorizontal,
                        vertical = 12.dp,
                    )
                    .widthIn(max = UpdateSheetTokens.MaxSheetWidth)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = UpdateSheetTokens.CardShape,
                        ambientColor = PlayGlow.copy(alpha = 0.30f),
                        spotColor = PlayGlow.copy(alpha = 0.40f),
                    )
                    .clip(UpdateSheetTokens.CardShape)
                    .background(UpdateSheetTokens.CardSurface)
                    .border(1.dp, UpdateSheetTokens.CardBorder, UpdateSheetTokens.CardShape)
                    // Consume taps on the card body so they don't fall through
                    // to the game underneath (same pattern as UpdateSheetOverlay).
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(PlayTop, PlayBottom))),
                contentAlignment = Alignment.Center,
            ) {
                UpdateDownloadIcon(tint = Snow)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.update_downloading_title),
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                color = Snow,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.3.sp,
                            ),
                        modifier = Modifier.weight(1f),
                    )
                    progress?.let {
                        Text(
                            text =
                                stringResource(
                                    R.string.update_download_percent,
                                    (it * 100).toInt(),
                                ),
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    color = Mist,
                                    fontWeight = FontWeight.Medium,
                                ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(UpdateSheetTokens.PillShape),
                        color = PlayTop,
                        trackColor = Snow.copy(alpha = 0.12f),
                    )
                } else {
                    LinearProgressIndicator(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(UpdateSheetTokens.PillShape),
                        color = PlayTop,
                        trackColor = Snow.copy(alpha = 0.12f),
                    )
                }
            }
        }
    }
}

/**
 * "Update downloaded — restart to install" snackbar. Stays visible until
 * the user taps Restart (finishes the install) or Later (hides it for the
 * session; it resurfaces on next launch via the install-status check).
 */
@Composable
fun UpdateReadySnackbar(
    onRestartClick: () -> Unit,
    onLaterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        horizontal = UpdateSheetTokens.SheetMarginHorizontal,
                        vertical = 12.dp,
                    )
                    .widthIn(max = UpdateSheetTokens.MaxSheetWidth)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = UpdateSheetTokens.CardShape,
                        ambientColor = PlayGlow.copy(alpha = 0.30f),
                        spotColor = PlayGlow.copy(alpha = 0.40f),
                    )
                    .clip(UpdateSheetTokens.CardShape)
                    .background(UpdateSheetTokens.CardSurface)
                    .border(1.dp, UpdateSheetTokens.CardBorder, UpdateSheetTokens.CardShape)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.update_downloaded_title),
                style =
                    MaterialTheme.typography.labelLarge.copy(
                        color = Snow,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp,
                    ),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.update_downloaded_message),
                style =
                    MaterialTheme.typography.bodySmall.copy(
                        color = Mist,
                        lineHeight = 18.sp,
                    ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.update_button_later),
                    style =
                        MaterialTheme.typography.labelLarge.copy(
                            color = Mist,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.3.sp,
                        ),
                    modifier =
                        Modifier
                            .clip(UpdateSheetTokens.PillShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onLaterClick,
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier =
                        Modifier
                            .clip(UpdateSheetTokens.PillShape)
                            .background(Brush.horizontalGradient(listOf(PlayTop, PlayBottom)))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onRestartClick,
                            )
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.update_button_restart),
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                color = Snow,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp,
                            ),
                    )
                }
            }
        }
    }
}
