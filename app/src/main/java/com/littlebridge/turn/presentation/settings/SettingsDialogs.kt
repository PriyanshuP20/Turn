@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.littlebridge.turn.presentation.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/**
 * Settings dialogs (notification disclosure, language picker, account
 * deletion, reset confirmation) plus the one-shot event toasts — extracted
 * from the screen file so each stays small. Behaviour is unchanged from the
 * original inline implementations.
 */

/** One-shot confirmations (tutorial replay, reset done) surfaced as toasts. */
@Composable
fun SettingsEventToasts(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val tutorialResetToast = stringResource(R.string.toast_tutorial_reset)
    val progressErasedToast = stringResource(R.string.toast_progress_erased)
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message =
                when (event) {
                    SettingsEvent.TutorialReset -> tutorialResetToast
                    SettingsEvent.ProgressErased -> progressErasedToast
                }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}

/** Play-policy disclosure shown before the Android 13+ permission prompt. */
@Composable
fun NotificationDisclosureDialog(
    onAllow: () -> Unit,
    onDeny: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDeny,
        title = { Text(stringResource(R.string.notification_disclosure_title)) },
        text = { Text(stringResource(R.string.notification_disclosure_body)) },
        confirmButton = {
            TextButton(onClick = onAllow) {
                Text(stringResource(R.string.notification_disclosure_allow))
            }
        },
        dismissButton = {
            TextButton(onClick = onDeny) {
                Text(stringResource(R.string.notification_disclosure_deny))
            }
        },
    )
}

/** Per-app language picker (System default / English / Español / Deutsch). */
@Composable
fun LanguagePickerDialog(
    currentLanguageTag: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val options =
        listOf(
            "" to stringResource(R.string.language_system_default),
            "en" to stringResource(R.string.language_english),
            "es" to stringResource(R.string.language_spanish),
            "de" to stringResource(R.string.language_german),
        )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SettingsTheme.cardSurface,
            border = BorderStroke(1.dp, SettingsTheme.cardBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.language_dialog_title),
                    style = SettingsTheme.sectionLabel,
                    color = SettingsTheme.textPrimary,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                options.forEach { (tag, label) ->
                    val selected =
                        if (tag.isEmpty()) {
                            currentLanguageTag.isEmpty()
                        } else {
                            currentLanguageTag.startsWith(tag.substring(0, 2))
                        }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .combinedClickable(onClick = { onPick(tag) })
                                .padding(vertical = 12.dp, horizontal = 4.dp)
                                .semantics { role = Role.RadioButton },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (selected) "●" else "○",
                            fontSize = 16.sp,
                            color = if (selected) SettingsTheme.actionGreen else SettingsTheme.textSecondary,
                            modifier = Modifier.width(28.dp),
                        )
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) SettingsTheme.textPrimary else SettingsTheme.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

/** Play-policy account deletion: pre-filled mailto to the support inbox. */
@Composable
fun DeleteAccountDialog(
    uid: String,
    email: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.turnApp
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_account_dialog_title)) },
        text = { Text(stringResource(R.string.delete_account_dialog_body)) },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                app.analytics.log(AnalyticsEvents.ACCOUNT_DELETION_REQUESTED, mapOf("uid" to uid))
                val subject = context.getString(R.string.delete_account_email_subject)
                val body = context.getString(R.string.delete_account_email_body, uid, email)
                val mailto =
                    "mailto:${DELETION_REQUEST_EMAIL}?subject=" +
                        Uri.encode(subject) + "&body=" + Uri.encode(body)
                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse(mailto)))
            }) {
                Text(stringResource(R.string.delete_account_dialog_email))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.delete_account_dialog_cancel))
            }
        },
    )
}

/** Guarded reset confirmation — spells out exactly what will be erased. */
@Composable
fun ResetConfirmDialog(
    completedLevels: Int,
    totalStars: Int,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SettingsTheme.cardSurface,
            border = BorderStroke(1.dp, SettingsTheme.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.reset_dialog_title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = Coral,
                )
                Spacer(modifier = Modifier.padding(top = 8.dp))
                val levelWord = pluralStringResource(R.plurals.levels_word, completedLevels)
                Text(
                    text = stringResource(R.string.reset_dialog_body, completedLevels, levelWord, totalStars),
                    fontSize = 12.sp,
                    color = SettingsTheme.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.padding(top = 18.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Coral,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.reset_dialog_erase),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp,
                        color = Color(0xFF2A0E14),
                        textAlign = TextAlign.Center,
                        modifier =
                            Modifier
                                .combinedClickable(
                                    interactionSource = rememberPressInteraction(),
                                    indication = null,
                                    onClick = onConfirm,
                                )
                                .padding(vertical = 13.dp),
                    )
                }
                Spacer(modifier = Modifier.padding(top = 6.dp))
                Text(
                    text = stringResource(R.string.reset_dialog_keep),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = SettingsTheme.textSecondary,
                    modifier =
                        Modifier
                            .combinedClickable(
                                interactionSource = rememberPressInteraction(),
                                indication = null,
                                onClick = onCancel,
                            )
                            .padding(vertical = 10.dp),
                )
            }
        }
    }
}
