@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.littlebridge.turn.presentation.settings

import android.Manifest
import android.app.LocaleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GoogleSignInResult
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.notifications.DailyReminderScheduler
import com.littlebridge.turn.data.notifications.WeeklyRecapScheduler
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.data.sync.SyncStatus
import com.littlebridge.turn.ui.character.CharacterId
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import com.littlebridge.turn.ui.theme.worldThemeColors
import kotlinx.coroutines.launch

/** Privacy policy shipped with the repo (GitHub Pages / repo blob). */
private const val PRIVACY_POLICY_URL =
    "https://priyanshup20.github.io/privacy-policies/policies/turn.html"

/** Inbox monitored for account-deletion requests (Play policy: apps with
 *  sign-in must offer account deletion; this build routes requests here). */
private const val DELETION_REQUEST_EMAIL = "littlebridge.team@gmail.com"

/** Sound credits (Kenney interface sounds, CC0). */
private const val SOUND_CREDITS_URL = "https://kenney.nl/assets/interface-sounds"

/** One-line cloud sync state for the ACCOUNT section (§7 C.4). */
@Composable
private fun syncLine(status: SyncStatus): String =
    when (status) {
        SyncStatus.Idle -> stringResource(R.string.sync_status_idle)
        SyncStatus.Syncing -> stringResource(R.string.sync_status_syncing)
        is SyncStatus.Synced ->
            stringResource(R.string.sync_status_backed_up_prefix) +
                java.text.SimpleDateFormat("MMM d, HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(status.atEpochMs))
        SyncStatus.Offline -> stringResource(R.string.sync_status_offline)
        is SyncStatus.Error -> stringResource(R.string.sync_status_error, status.message)
    }

/**
 * Refactored settings (doc §38 "Data-Driven UI"):
 *  - [SettingsViewModel] owns all state; the screen renders one immutable
 *    [SettingsUiState] and every toggle writes through instantly.
 *  - Card-grouped sections with icon bubbles and plain-language
 *    descriptions — each row explains what it changes.
 *  - UX features: left-handed controls, gesture-tutorial replay with
 *    confirmation toast, haptic preview when re-enabling haptics, a live
 *    progress summary (levels · stars · tokens · turns), a Character
 *    shortcut, an About section (version + privacy + credits) and a
 *    guarded reset that truly erases everything.
 */
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onCharactersClick: () -> Unit = {},
    viewModel: SettingsViewModel =
        viewModel(
            factory = rememberSettingsViewModelFactory(),
        ),
) {
    val context = LocalContext.current
    val app = context.turnApp
    val soundManager = remember { app.soundManager }
    val hapticsManager = remember { app.hapticsManager }
    val adsManager = remember { app.adsManager }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }
    var showNotificationDisclosure by remember { mutableStateOf(false) }

    // Runtime POST_NOTIFICATIONS request (Android 13+). Launched only after
    // the in-app disclosure dialog is accepted, per Play policy.
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) {
                DailyReminderScheduler.enable(context)
                WeeklyRecapScheduler.enable(context)
                viewModel.setDailyReminders(true)
            } else {
                viewModel.setDailyReminders(false)
                Toast.makeText(
                    context,
                    context.getString(R.string.notification_blocked),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }

    // One-shot confirmations (tutorial replay, reset done).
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

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    TurnBackground {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState()),
            ) {
                // ── Top bar ─────────────────────────────────────────
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SettingsBackButton(onBack = {
                        soundManager.back()
                        onBackClick()
                    })
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_title),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            color = Snow,
                        )
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            fontSize = 10.sp,
                            color = Mist,
                        )
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // ── FEEDBACK ────────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_feedback)) {
                        SettingToggleRow(
                            icon = stringResource(R.string.settings_icon_sound),
                            title = stringResource(R.string.settings_title_sound),
                            description = stringResource(R.string.settings_desc_sound),
                            checked = state.soundEnabled,
                            onCheckedChange = { checked ->
                                if (checked) soundManager.toggle()
                                viewModel.setSound(checked)
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "sound", "enabled" to checked))
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = stringResource(R.string.settings_icon_haptics),
                            title = stringResource(R.string.settings_title_haptics),
                            description = stringResource(R.string.settings_desc_haptics),
                            checked = state.hapticsEnabled,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                // Feel what you just switched on.
                                if (checked) hapticsManager.lock()
                                viewModel.setHaptics(checked)
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "haptics", "enabled" to checked))
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = "🔔",
                            title = stringResource(R.string.settings_title_daily_reminders),
                            description = stringResource(R.string.settings_desc_daily_reminders),
                            checked = state.dailyRemindersEnabled,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                if (checked) {
                                    // Android 13+ requires runtime POST_NOTIFICATIONS.
                                    // Show a prominent in-app disclosure first, then
                                    // the system prompt (Play policy compliance).
                                    val needsPermission =
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS,
                                            ) != PackageManager.PERMISSION_GRANTED
                                    if (needsPermission) {
                                        showNotificationDisclosure = true
                                    } else {
                                        viewModel.setDailyReminders(true)
                                        DailyReminderScheduler.enable(context)
                                        WeeklyRecapScheduler.enable(context)
                                    }
                                } else {
                                    viewModel.setDailyReminders(false)
                                    DailyReminderScheduler.disable(context)
                                    WeeklyRecapScheduler.disable(context)
                                }
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "daily_reminders", "enabled" to checked))
                            },
                        )
                        if (showNotificationDisclosure) {
                            AlertDialog(
                                onDismissRequest = {
                                    showNotificationDisclosure = false
                                    viewModel.setDailyReminders(false)
                                },
                                title = { Text(stringResource(R.string.notification_disclosure_title)) },
                                text = { Text(stringResource(R.string.notification_disclosure_body)) },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showNotificationDisclosure = false
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS,
                                        )
                                    }) {
                                        Text(stringResource(R.string.notification_disclosure_allow))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = {
                                        showNotificationDisclosure = false
                                        viewModel.setDailyReminders(false)
                                    }) {
                                        Text(stringResource(R.string.notification_disclosure_deny))
                                    }
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── PERSONALIZE ─────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_personalize)) {
                        SettingActionRow(
                            icon = stringResource(R.string.settings_icon_character),
                            title = stringResource(R.string.settings_title_character),
                            description =
                                stringResource(
                                    R.string.settings_desc_equipped,
                                    CharacterId.from(state.selectedCharacter).displayName,
                                ),
                            actionLabel = stringResource(R.string.settings_action_change),
                            onClick = {
                                soundManager.toggle()
                                onCharactersClick()
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = stringResource(R.string.settings_icon_left_handed),
                            title = stringResource(R.string.settings_title_left_handed),
                            description = stringResource(R.string.settings_desc_left_handed),
                            checked = state.leftHanded,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setLeftHanded(checked)
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "left_handed", "enabled" to checked))
                            },
                        )
                        SettingDivider()
                        SettingActionRow(
                            icon = stringResource(R.string.settings_icon_tutorial),
                            title = stringResource(R.string.settings_title_tutorial),
                            description = stringResource(R.string.settings_desc_tutorial),
                            onClick = {
                                soundManager.toggle()
                                viewModel.resetTutorial()
                            },
                        )
                    }

                    SettingsAdBanner(adsManager)

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ACCESSIBILITY ───────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_accessibility)) {
                        SettingToggleRow(
                            icon = stringResource(R.string.settings_icon_reduced_motion),
                            title = stringResource(R.string.settings_title_reduced_motion),
                            description = stringResource(R.string.settings_desc_reduced_motion),
                            checked = state.reducedMotion,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setReducedMotion(checked)
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "reduced_motion", "enabled" to checked))
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = stringResource(R.string.settings_icon_high_contrast),
                            title = stringResource(R.string.settings_title_high_contrast),
                            description = stringResource(R.string.settings_desc_high_contrast),
                            checked = state.highContrast,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setHighContrast(checked)
                                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "high_contrast", "enabled" to checked))
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── LANGUAGE ────────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_language)) {
                        var showLanguageDialog by remember { mutableStateOf(false) }
                        val localeManager = remember { context.getSystemService(LocaleManager::class.java) }
                        val currentLocales = localeManager.applicationLocales
                        val currentLanguageTag = currentLocales.toLanguageTags()
                        val currentLanguageName =
                            when {
                                currentLanguageTag.isEmpty() -> stringResource(R.string.language_system_default)
                                currentLanguageTag.startsWith("es") -> stringResource(R.string.language_spanish)
                                currentLanguageTag.startsWith("de") -> stringResource(R.string.language_german)
                                currentLanguageTag.startsWith("en") -> stringResource(R.string.language_english)
                                else -> stringResource(R.string.language_system_default)
                            }
                        SettingActionRow(
                            icon = "🌐",
                            title = stringResource(R.string.settings_title_language),
                            description = stringResource(R.string.settings_desc_language),
                            actionLabel = currentLanguageName,
                            onClick = {
                                soundManager.toggle()
                                showLanguageDialog = true
                            },
                        )
                        if (showLanguageDialog) {
                            LanguagePickerDialog(
                                currentLanguageTag = currentLanguageTag,
                                onPick = { tag ->
                                    showLanguageDialog = false
                                    soundManager.toggle()
                                    if (tag.isEmpty()) {
                                        localeManager.applicationLocales = LocaleList.getEmptyLocaleList()
                                    } else {
                                        localeManager.applicationLocales = LocaleList.forLanguageTags(tag)
                                    }
                                },
                                onDismiss = { showLanguageDialog = false },
                            )
                        }
                    }

                    SettingsAdBanner(adsManager)

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ACCOUNT ─────────────────────────────────────
                    // Google sign-in + cloud save (BACKEND_TRACKER §7 B.3).
                    SettingsSection(title = stringResource(R.string.settings_section_account)) {
                        val authState by app.authRepository.state.collectAsStateWithLifecycle()
                        val syncStatus by app.cloudSyncRepository.status.collectAsStateWithLifecycle()
                        val scope = rememberCoroutineScope()
                        var showDeleteAccountDialog by remember { mutableStateOf(false) }
                        when (val current = authState) {
                            is AuthState.Google -> {
                                SettingActionRow(
                                    icon = stringResource(R.string.settings_icon_cloud),
                                    title =
                                        stringResource(
                                            R.string.settings_title_signed_in,
                                            current.displayName ?: current.email ?: "Google account",
                                        ),
                                    description = stringResource(R.string.settings_desc_signed_in),
                                    actionLabel = stringResource(R.string.settings_action_sign_out),
                                    onClick = {
                                        soundManager.toggle()
                                        app.analytics.log(AnalyticsEvents.SIGN_OUT)
                                        scope.launch { app.authRepository.signOut() }
                                    },
                                )
                                SettingDivider()
                                SettingActionRow(
                                    icon = stringResource(R.string.settings_icon_restore),
                                    title = stringResource(R.string.settings_title_restore),
                                    description = stringResource(R.string.settings_desc_restore),
                                    onClick = {
                                        soundManager.toggle()
                                        scope.launch { app.cloudSyncRepository.restoreFromCloud(thenPush = true) }
                                    },
                                )
                                SettingDivider()
                                SettingActionRow(
                                    icon = "🗑",
                                    title = stringResource(R.string.settings_title_delete_account),
                                    description = stringResource(R.string.settings_desc_delete_account),
                                    onClick = {
                                        soundManager.toggle()
                                        showDeleteAccountDialog = true
                                    },
                                )
                                if (showDeleteAccountDialog) {
                                    AlertDialog(
                                        onDismissRequest = { showDeleteAccountDialog = false },
                                        title = { Text(stringResource(R.string.delete_account_dialog_title)) },
                                        text = { Text(stringResource(R.string.delete_account_dialog_body)) },
                                        confirmButton = {
                                            TextButton(onClick = {
                                                showDeleteAccountDialog = false
                                                app.analytics.log(AnalyticsEvents.ACCOUNT_DELETION_REQUESTED, mapOf("uid" to current.uid))
                                                val email = current.email ?: ""
                                                val subject = context.getString(R.string.delete_account_email_subject)
                                                val body =
                                                    context.getString(
                                                        R.string.delete_account_email_body,
                                                        current.uid,
                                                        email,
                                                    )
                                                val mailto =
                                                    "mailto:${DELETION_REQUEST_EMAIL}?subject=" +
                                                        Uri.encode(subject) + "&body=" + Uri.encode(body)
                                                context.startActivity(
                                                    Intent(Intent.ACTION_SENDTO, Uri.parse(mailto)),
                                                )
                                            }) {
                                                Text(stringResource(R.string.delete_account_dialog_email))
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = { showDeleteAccountDialog = false }) {
                                                Text(stringResource(R.string.delete_account_dialog_cancel))
                                            }
                                        },
                                    )
                                }
                            }
                            else -> {
                                SettingActionRow(
                                    icon = stringResource(R.string.settings_icon_cloud),
                                    title = stringResource(R.string.settings_title_sign_in),
                                    description = stringResource(R.string.settings_desc_guest),
                                    actionLabel = stringResource(R.string.settings_action_sign_in),
                                    onClick = {
                                        soundManager.toggle()
                                        scope.launch {
                                            when (val result = app.authRepository.signInWithGoogle(context)) {
                                                is GoogleSignInResult.Success -> {
                                                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "success"))
                                                    toast(context.getString(R.string.toast_sign_in_success))
                                                }
                                                GoogleSignInResult.Cancelled ->
                                                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "cancelled"))
                                                GoogleSignInResult.BackendNotConfigured -> {
                                                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "backend_not_configured"))
                                                    toast(context.getString(R.string.toast_cloud_not_configured))
                                                }
                                                is GoogleSignInResult.Error -> {
                                                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "error", "message" to (result.message)))
                                                    toast(context.getString(R.string.toast_sign_in_failed, result.message))
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        SettingDivider()
                        Text(
                            text = syncLine(syncStatus),
                            fontSize = 11.sp,
                            color = Mist,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── WORLD ───────────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_world_theme)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ThemeChip(
                                    label = stringResource(R.string.theme_midnight),
                                    gradient = listOf(worldThemeColors("midnight").top, worldThemeColors("midnight").bottom),
                                    selected = state.theme == "midnight",
                                    locked = false,
                                    onClick = {
                                        soundManager.toggle()
                                        viewModel.setTheme("midnight")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                ThemeChip(
                                    label = stringResource(R.string.theme_aurora),
                                    gradient = listOf(worldThemeColors("aurora").top, worldThemeColors("aurora").bottom),
                                    selected = state.theme == "aurora",
                                    locked = state.completedWorlds < 1,
                                    onClick = {
                                        soundManager.toggle()
                                        viewModel.setTheme("aurora")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                ThemeChip(
                                    label = stringResource(R.string.theme_sunset),
                                    gradient = listOf(worldThemeColors("sunset").top, worldThemeColors("sunset").bottom),
                                    selected = state.theme == "sunset",
                                    locked = state.completedWorlds < 3,
                                    onClick = {
                                        soundManager.toggle()
                                        viewModel.setTheme("sunset")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text =
                                    when {
                                        state.completedWorlds < 1 ->
                                            stringResource(R.string.theme_unlock_hint_0)
                                        state.completedWorlds < 3 ->
                                            stringResource(R.string.theme_unlock_hint_sunset, 3 - state.completedWorlds)
                                        else -> stringResource(R.string.theme_unlocked_all)
                                    },
                                fontSize = 11.sp,
                                color = Mist,
                            )
                        }
                    }

                    SettingsAdBanner(adsManager)

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── DATA ────────────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_data)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingIconBubble(stringResource(R.string.settings_icon_data))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text =
                                        stringResource(
                                            R.string.settings_data_summary,
                                            state.completedLevels,
                                            state.totalStars,
                                            state.skipTokens,
                                        ),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Snow,
                                )
                                Text(
                                    text = stringResource(R.string.settings_data_turns, state.totalTurns),
                                    fontSize = 11.sp,
                                    color = Mist,
                                )
                            }
                        }
                        SettingDivider()
                        SettingActionRow(
                            icon = stringResource(R.string.settings_icon_reset),
                            title = stringResource(R.string.settings_title_reset_progress),
                            description = stringResource(R.string.settings_desc_reset_progress),
                            destructive = true,
                            onClick = { showResetDialog = true },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ABOUT ───────────────────────────────────────
                    SettingsSection(title = stringResource(R.string.settings_section_about)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingIconBubble(stringResource(R.string.settings_icon_about))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Snow,
                                )
                                Text(
                                    text = stringResource(R.string.about_tagline),
                                    fontSize = 11.sp,
                                    color = Mist,
                                )
                            }
                        }
                        SettingDivider()
                        SettingActionRow(
                            icon = stringResource(R.string.settings_icon_privacy),
                            title = stringResource(R.string.settings_title_privacy),
                            description = stringResource(R.string.settings_desc_privacy),
                            actionLabel = stringResource(R.string.settings_action_view),
                            onClick = { openUrl(PRIVACY_POLICY_URL) },
                        )
                        SettingDivider()
                        SettingActionRow(
                            icon = stringResource(R.string.settings_icon_sound_credits),
                            title = stringResource(R.string.settings_title_sound_credits),
                            description = stringResource(R.string.settings_desc_sound_credits),
                            actionLabel = stringResource(R.string.settings_action_view),
                            onClick = { openUrl(SOUND_CREDITS_URL) },
                        )
                    }

                    // ── DEBUG (debug builds only) ──────────────────
                    if (BuildConfig.DEBUG) {
                        Spacer(modifier = Modifier.height(18.dp))
                        SettingsSection(title = "Debug — Premium Testing") {
                            val monetizationManager = remember(context) { context.turnApp.monetizationManager }
                            val entitlementType by monetizationManager.entitlementType.collectAsStateWithLifecycle(
                                initialValue = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
                            )
                            val isPremium = entitlementType == com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM

                            SettingToggleRow(
                                icon = "✨",
                                title = "Simulate Premium",
                                description = if (isPremium) "Premium active — ads hidden, all features unlocked" else "Free user — ads shown, features limited",
                                checked = isPremium,
                                onCheckedChange = { enabled ->
                                    val adEntitlement = adsManager.entitlementRepository
                                    if (enabled) {
                                        adEntitlement.setPremium(true)
                                        monetizationManager.entitlementManager.setDebugPremium(true)
                                    } else {
                                        adEntitlement.setPremium(false)
                                        monetizationManager.entitlementManager.setDebugPremium(false)
                                    }
                                },
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        SettingsSection(title = "Debug — Nudge Notifications") {
                            val nudgeScheduler = remember(context) { context.turnApp.nudgeScheduler }
                            val nudgeScope = rememberCoroutineScope()
                            val nudgeConfig by context.turnApp.nudgeConfigRepository.config.collectAsStateWithLifecycle(
                                initialValue = com.littlebridge.turn.data.notifications.nudge.LocalNotificationConfig(
                                    enabled = false,
                                    intervalMinutes = 1440,
                                    messages = emptyList(),
                                ),
                            )
                            Text(
                                text = "Enabled: ${nudgeConfig.enabled}  |  Interval: ${nudgeConfig.intervalMinutes}m  |  Messages: ${nudgeConfig.messages.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                            SettingActionRow(
                                icon = "🔔",
                                title = "Send Nudge Now",
                                description = "Fire a test notification immediately",
                                actionLabel = "Send",
                                onClick = {
                                    nudgeScope.launch { nudgeScheduler.fireNow() }
                                },
                            )
                            SettingDivider()
                            SettingActionRow(
                                icon = "🔄",
                                title = "Re-fetch Config",
                                description = "Force refresh Remote Config and reschedule",
                                actionLabel = "Refresh",
                                onClick = {
                                    nudgeScope.launch { nudgeScheduler.initialize() }
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                SettingsAdBanner(adsManager)
            }
        }
    }

    if (showResetDialog) {
        ResetConfirmDialog(
            completedLevels = state.completedLevels,
            totalStars = state.totalStars,
            onCancel = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                soundManager.fail()
                viewModel.resetProgress()
                app.analytics.log(AnalyticsEvents.RESET_PROGRESS)
            },
        )
    }
}

/** Builds the settings ViewModel once per composition from app-scoped repos. */
@Composable
private fun rememberSettingsViewModelFactory(): SettingsViewModelFactory {
    val context = LocalContext.current
    return remember {
        SettingsViewModelFactory(
            settingsRepository = context.turnApp.settingsRepository,
            progressRepository = ProgressRepository(context),
            statsRepository = StatsRepository(context),
            dailyRepository = DailyRepository(context),
            endlessRepository = EndlessRepository(context),
            achievementRepository = AchievementRepository(context),
            secretRepository = SecretRepository(context),
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// TOP BAR
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SettingsBackButton(onBack: () -> Unit) {
    val interaction = rememberPressInteraction()
    val backCd = stringResource(R.string.cd_back)
    Surface(
        shape = CircleShape,
        color = NightElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, OutlineSoft),
        modifier =
            Modifier
                .size(48.dp)
                .semantics {
                    // Custom-drawn chevron — give the action a name (task 3.4).
                    contentDescription = backCd
                    role = Role.Button
                }
                .pressScale(interaction, pressedScale = 0.9f),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onBack,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                drawPath(
                    path =
                        Path().apply {
                            moveTo(w * 0.62f, h * 0.14f)
                            lineTo(w * 0.26f, h * 0.5f)
                            lineTo(w * 0.62f, h * 0.86f)
                        },
                    color = Snow,
                    style =
                        Stroke(
                            width = w * 0.14f,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round,
                        ),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// SECTION CARD + ROWS
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SettingsAdBanner(adsManager: com.littlebridge.turn.data.ads.core.AdsManager) {
    if (!adsManager.canShow(AdPlacement.SETTINGS_BOTTOM)) return
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = NightElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, OutlineSoft),
        modifier = Modifier.fillMaxWidth(),
    ) {
        AdsBanner(placement = AdPlacement.SETTINGS_BOTTOM)
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.5.sp,
            color = Violet.copy(alpha = 0.9f),
            modifier = Modifier.padding(start = 6.dp, bottom = 7.dp),
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = NightElevated.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, OutlineSoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingDivider() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(1.dp)
                .background(OutlineSoft.copy(alpha = 0.55f)),
    )
}

@Composable
private fun SettingIconBubble(icon: String) {
    Surface(
        shape = CircleShape,
        color = Violet.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Violet.copy(alpha = 0.28f)),
    ) {
        Box(
            modifier = Modifier.size(38.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = icon, fontSize = 16.sp)
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: String,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .combinedClickable(
                    interactionSource = rememberPressInteraction(),
                    indication = null,
                    onClick = { onCheckedChange(!checked) },
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIconBubble(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Snow,
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = Mist,
                lineHeight = 14.sp,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = NightElevated,
                    checkedTrackColor = Mint,
                    uncheckedThumbColor = Mist,
                    uncheckedTrackColor = NightElevated,
                    uncheckedBorderColor = Mist.copy(alpha = 0.4f),
                ),
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
    actionLabel: String? = null,
) {
    val interaction = rememberPressInteraction()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction, pressedScale = 0.985f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIconBubble(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (destructive) Coral else Snow,
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = Mist,
                lineHeight = 14.sp,
            )
        }
        val label = actionLabel ?: if (destructive) "RESET" else "GO"
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = if (destructive) Coral.copy(alpha = 0.8f) else Mint,
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// THEME CHIP — gradient preview + lock state
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun ThemeChip(
    label: String,
    gradient: List<Color>,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Violet.copy(alpha = 0.16f) else Color.Transparent,
        border =
            BorderStroke(
                1.dp,
                if (selected) Violet.copy(alpha = 0.8f) else OutlineSoft,
            ),
        modifier = modifier.pressScale(interaction, pressedScale = 0.96f),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = !locked,
                        onClick = onClick,
                    )
                    .padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = 52.dp, height = 34.dp)
                        .background(Brush.verticalGradient(gradient), RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            Snow.copy(alpha = if (selected) 0.35f else 0.12f),
                            RoundedCornerShape(8.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (locked) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = stringResource(R.string.theme_locked_icon), fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color =
                    when {
                        locked -> Mist.copy(alpha = 0.5f)
                        selected -> Snow
                        else -> Mist
                    },
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// LANGUAGE PICKER DIALOG
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun LanguagePickerDialog(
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
            color = NightElevated,
            border = BorderStroke(1.dp, OutlineSoft),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.language_dialog_title),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = Snow,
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
                            color = if (selected) Mint else Mist,
                            modifier = Modifier.width(28.dp),
                        )
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) Snow else Mist,
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// RESET CONFIRM DIALOG
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun ResetConfirmDialog(
    completedLevels: Int,
    totalStars: Int,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NightElevated,
            border = BorderStroke(1.dp, OutlineSoft),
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
                Spacer(modifier = Modifier.height(8.dp))
                val levelWord = pluralStringResource(R.plurals.levels_word, completedLevels)
                Text(
                    text = stringResource(R.string.reset_dialog_body, completedLevels, levelWord, totalStars),
                    fontSize = 12.sp,
                    color = Mist,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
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
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.reset_dialog_keep),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Mist,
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
