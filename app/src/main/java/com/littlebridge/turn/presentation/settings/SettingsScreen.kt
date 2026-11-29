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
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdsManager
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GoogleSignInResult
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.monetization.entitlement.EntitlementType
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.data.sync.SyncStatus
import com.littlebridge.turn.presentation.home.PremiumUpgradeCard
import com.littlebridge.turn.ui.character.CharacterId
import com.littlebridge.turn.ui.theme.CreamBackdrop
import com.littlebridge.turn.ui.theme.Ink
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import com.littlebridge.turn.ui.theme.worldThemeColors
import kotlinx.coroutines.launch

/**
 * Deployed privacy policy on Firebase Hosting. The repo copies of the policy
 * must be published to this host by an authorized human; no HTML is edited
 * here. ProfileScreen has its own copy of this URL and must be repointed too.
 */
private const val PRIVACY_POLICY_URL = "https://turn-b4f1c.web.app/privacy-policy.html"

/** Inbox monitored for account-deletion requests (Play policy: apps with
 *  sign-in must offer account deletion; this build routes requests here). */
internal const val DELETION_REQUEST_EMAIL = "littlebridge.team@gmail.com"

/** Sound credits (Kenney interface sounds, CC0). */
private const val SOUND_CREDITS_URL = "https://kenney.nl/assets/interface-sounds"

/** One-line cloud sync state for the ACCOUNT section (§7 C.4). */
@Composable
private fun syncLine(status: SyncStatus): String =
    when (status) {
        SyncStatus.Idle -> {
            stringResource(R.string.sync_status_idle)
        }

        SyncStatus.Syncing -> {
            stringResource(R.string.sync_status_syncing)
        }

        is SyncStatus.Synced -> {
            stringResource(R.string.sync_status_backed_up_prefix) +
                java.text
                    .SimpleDateFormat("MMM d, HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(status.atEpochMs))
        }

        SyncStatus.Offline -> {
            stringResource(R.string.sync_status_offline)
        }

        is SyncStatus.Error -> {
            stringResource(R.string.sync_status_error, status.message)
        }
    }

/**
 * Settings screen ("storybook cream" redesign).
 *
 * Structure follows the reference art: a warm cream stage with corner
 * foliage, a large header, violet section labels over grouped white cards,
 * tinted icon bubbles per row, green switches/actions and the shared
 * premium card at the end.
 *
 * [SettingsViewModel] owns all state; the screen renders one immutable
 * [SettingsUiState] and every toggle writes through instantly. All
 * handlers, analytics, ads and dialogs are exactly as before — only the
 * visual layer changed.
 */
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onCharactersClick: () -> Unit = {},
    onPremiumClick: () -> Unit = {},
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

    // Consent withdrawal / privacy choices (FX-92). UMP owns the form; the
    // manager's flows update ads and measurement gating on completion.
    val onPrivacyChoicesClick = rememberPrivacyChoicesClick(adsManager)

    SettingsEventToasts(viewModel)

    CreamBackdrop {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState()),
            ) {
                // ── Header ──────────────────────────────────────────
                SettingsHeader(
                    onBack = {
                        soundManager.back()
                        onBackClick()
                    },
                )

                SettingsSections(
                    state = state,
                    viewModel = viewModel,
                    soundManager = soundManager,
                    adsManager = adsManager,
                    actions =
                        SettingsActions(
                            onCharactersClick = {
                                soundManager.toggle()
                                onCharactersClick()
                            },
                            onPremiumClick = {
                                soundManager.toggle()
                                onPremiumClick()
                            },
                            onResetClick = { showResetDialog = true },
                            onPrivacyChoicesClick = onPrivacyChoicesClick,
                        ),
                )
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

/** Navigation/reset/consent callbacks for [SettingsSections], bundled to keep
 *  the section list readable and within the parameter-count limit. */
private data class SettingsActions(
    val onCharactersClick: () -> Unit,
    val onPremiumClick: () -> Unit,
    val onResetClick: () -> Unit,
    val onPrivacyChoicesClick: () -> Unit,
)

/** Every settings section, in reference order, with the ad slots. */
@Composable
private fun SettingsSections(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    soundManager: com.littlebridge.turn.ui.audio.SoundManager,
    adsManager: AdsManager,
    actions: SettingsActions,
) {
    Column(modifier = Modifier.padding(horizontal = SettingsTheme.screenPadding)) {
        Spacer(modifier = Modifier.height(6.dp))

        // ── FEEDBACK ────────────────────────────────────
        FeedbackSection(state = state, viewModel = viewModel)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── PERSONALIZE ─────────────────────────────────
        PersonalizeSection(
            state = state,
            viewModel = viewModel,
            onCharactersClick = {
                soundManager.toggle()
                actions.onCharactersClick()
            },
        )

        SettingsAdBanner(adsManager)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── ACCESSIBILITY ───────────────────────────────
        AccessibilitySection(state = state, viewModel = viewModel)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── LANGUAGE ────────────────────────────────────
        LanguageSection()

        SettingsAdBanner(adsManager)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── ACCOUNT ─────────────────────────────────────
        AccountSection()

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── WORLD ───────────────────────────────────────
        // World theme section is hidden for now — the game uses a
        // single fantasy look. WorldThemeSection(state, viewModel)
        // returns here when themes ship.

        SettingsAdBanner(adsManager)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── DATA ────────────────────────────────────────
        DataSection(state = state, onResetClick = actions.onResetClick)

        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))

        // ── ABOUT ───────────────────────────────────────
        AboutSection(onPrivacyChoicesClick = actions.onPrivacyChoicesClick)

        // ── PREMIUM ─────────────────────────────────────
        PremiumGate(onPremiumClick = {
            soundManager.toggle()
            actions.onPremiumClick()
        })

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════
// SECTIONS — one composable per card, handlers preserved verbatim
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun FeedbackSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    val app = context.turnApp
    var showNotificationDisclosure by remember { mutableStateOf(false) }

    // Runtime POST_NOTIFICATIONS request (Android 13+). Launched only after
    // the in-app disclosure dialog is accepted, per Play policy.
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) {
                dailyReminderToggleWriter(context, viewModel).enable()
            } else {
                viewModel.setDailyReminders(false)
                Toast
                    .makeText(
                        context,
                        context.getString(R.string.notification_blocked),
                        Toast.LENGTH_SHORT,
                    ).show()
            }
        }

    SettingsSection(title = stringResource(R.string.settings_section_feedback)) {
        SettingToggleRow(
            icon = SettingIconKind.SOUND,
            title = stringResource(R.string.settings_title_sound),
            description = stringResource(R.string.settings_desc_sound),
            checked = state.soundEnabled,
            onCheckedChange = { checked ->
                if (checked) app.soundManager.toggle()
                viewModel.setSound(checked)
                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "sound", "enabled" to checked))
            },
        )
        SettingDivider()
        SettingToggleRow(
            icon = SettingIconKind.HAPTICS,
            title = stringResource(R.string.settings_title_haptics),
            description = stringResource(R.string.settings_desc_haptics),
            checked = state.hapticsEnabled,
            onCheckedChange = { checked ->
                app.soundManager.toggle()
                // Feel what you just switched on.
                if (checked) app.hapticsManager.lock()
                viewModel.setHaptics(checked)
                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "haptics", "enabled" to checked))
            },
        )
        SettingDivider()
        SettingToggleRow(
            icon = SettingIconKind.BELL,
            title = stringResource(R.string.settings_title_daily_reminders),
            description = stringResource(R.string.settings_desc_daily_reminders),
            checked = state.dailyRemindersEnabled,
            onCheckedChange = { checked ->
                app.soundManager.toggle()
                onDailyRemindersChange(
                    context = context,
                    viewModel = viewModel,
                    checked = checked,
                    onNeedsPermission = { showNotificationDisclosure = true },
                )
            },
        )
        if (showNotificationDisclosure) {
            NotificationDisclosureDialog(
                onAllow = {
                    showNotificationDisclosure = false
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                },
                onDeny = {
                    showNotificationDisclosure = false
                    viewModel.setDailyReminders(false)
                },
            )
        }
    }
}

/** Shared write-through used by the toggle and both permission launchers. */
private fun dailyReminderToggleWriter(
    context: android.content.Context,
    viewModel: SettingsViewModel,
) = DailyReminderToggleWriter(
    context = context,
    onPersist = { enabled -> viewModel.setDailyReminders(enabled) },
    onScheduleFailed = {
        Toast
            .makeText(
                context,
                context.getString(R.string.notification_schedule_failed),
                Toast.LENGTH_SHORT,
            ).show()
    },
)

/**
 * Daily-reminders toggle write-through: on enable, Android 13+ first shows
 * the in-app disclosure then the runtime permission prompt (Play policy);
 * schedulers follow the stored preference either way.
 */
private fun onDailyRemindersChange(
    context: android.content.Context,
    viewModel: SettingsViewModel,
    checked: Boolean,
    onNeedsPermission: () -> Unit,
) {
    val writer = dailyReminderToggleWriter(context, viewModel)
    if (checked) {
        val needsPermission =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            onNeedsPermission()
        } else {
            writer.enable()
        }
    } else {
        writer.disable()
    }
}

@Composable
private fun PersonalizeSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onCharactersClick: () -> Unit,
) {
    val app = LocalContext.current.turnApp
    SettingsSection(title = stringResource(R.string.settings_section_personalize)) {
        SettingActionRow(
            icon = SettingIconKind.CHARACTER,
            title = stringResource(R.string.settings_title_character),
            description =
                stringResource(
                    R.string.settings_desc_equipped,
                    stringResource(CharacterId.from(state.selectedCharacter).nameRes),
                ),
            actionLabel = stringResource(R.string.settings_action_change),
            onClick = onCharactersClick,
        )
        SettingDivider()
        SettingToggleRow(
            icon = SettingIconKind.HAND,
            title = stringResource(R.string.settings_title_left_handed),
            description = stringResource(R.string.settings_desc_left_handed),
            checked = state.leftHanded,
            onCheckedChange = { checked ->
                app.soundManager.toggle()
                viewModel.setLeftHanded(checked)
                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "left_handed", "enabled" to checked))
            },
        )
        SettingDivider()
        SettingActionRow(
            icon = SettingIconKind.TUTORIAL,
            title = stringResource(R.string.settings_title_tutorial),
            description = stringResource(R.string.settings_desc_tutorial),
            onClick = {
                app.soundManager.toggle()
                viewModel.resetTutorial()
            },
        )
    }
}

@Composable
private fun AccessibilitySection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
) {
    val app = LocalContext.current.turnApp
    SettingsSection(title = stringResource(R.string.settings_section_accessibility)) {
        SettingToggleRow(
            icon = SettingIconKind.LEAF,
            title = stringResource(R.string.settings_title_reduced_motion),
            description = stringResource(R.string.settings_desc_reduced_motion),
            checked = state.reducedMotion,
            onCheckedChange = { checked ->
                app.soundManager.toggle()
                viewModel.setReducedMotion(checked)
                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "reduced_motion", "enabled" to checked))
            },
        )
        SettingDivider()
        SettingToggleRow(
            icon = SettingIconKind.CONTRAST,
            title = stringResource(R.string.settings_title_high_contrast),
            description = stringResource(R.string.settings_desc_high_contrast),
            checked = state.highContrast,
            onCheckedChange = { checked ->
                app.soundManager.toggle()
                viewModel.setHighContrast(checked)
                app.analytics.log(AnalyticsEvents.SETTINGS_CHANGE, mapOf("setting" to "high_contrast", "enabled" to checked))
            },
        )
    }
}

@Composable
private fun LanguageSection() {
    val app = LocalContext.current.turnApp
    SettingsSection(title = stringResource(R.string.settings_section_language)) {
        var showLanguageDialog by remember { mutableStateOf(false) }
        // Per-app language switching:
        // API 33+ (Android 13): use the framework LocaleManager directly —
        //   it triggers a config change and activity recreation natively.
        // API < 33: use AppCompatDelegate.setApplicationLocales which
        //   provides a backward-compatible fallback via AppCompat's
        //   configuration override. This split avoids NoClassDefFoundError
        //   for android.app.LocaleManager on devices below Android 13.
        val context = LocalContext.current
        val currentLanguageTag =
            remember {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context
                        .getSystemService(LocaleManager::class.java)
                        .applicationLocales
                        .toLanguageTags()
                } else {
                    AppCompatDelegate.getApplicationLocales().toLanguageTags()
                }
            }
        val currentLanguageName =
            when {
                currentLanguageTag.isEmpty() -> stringResource(R.string.language_system_default)
                currentLanguageTag.startsWith("es") -> stringResource(R.string.language_spanish)
                currentLanguageTag.startsWith("de") -> stringResource(R.string.language_german)
                currentLanguageTag.startsWith("en") -> stringResource(R.string.language_english)
                else -> stringResource(R.string.language_system_default)
            }
        SettingActionRow(
            icon = SettingIconKind.GLOBE,
            title = stringResource(R.string.settings_title_language),
            description = stringResource(R.string.settings_desc_language),
            actionLabel = currentLanguageName,
            showChevron = true,
            onClick = {
                app.soundManager.toggle()
                showLanguageDialog = true
            },
        )
        if (showLanguageDialog) {
            LanguagePickerDialog(
                currentLanguageTag = currentLanguageTag,
                onPick = { tag ->
                    showLanguageDialog = false
                    app.soundManager.toggle()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val localeManager = context.getSystemService(LocaleManager::class.java)
                        if (tag.isEmpty()) {
                            localeManager.applicationLocales = LocaleList.getEmptyLocaleList()
                        } else {
                            localeManager.applicationLocales = LocaleList.forLanguageTags(tag)
                        }
                    } else {
                        if (tag.isEmpty()) {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                        } else {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                        }
                    }
                },
                onDismiss = { showLanguageDialog = false },
            )
        }
    }
}

@Composable
private fun AccountSection() {
    val context = LocalContext.current
    val app = context.turnApp
    SettingsSection(title = stringResource(R.string.settings_section_account)) {
        val authState by app.authRepository.state.collectAsStateWithLifecycle()
        val syncStatus by app.cloudSyncRepository.status.collectAsStateWithLifecycle()
        val scope = rememberCoroutineScope()
        var showSignOutDialog by remember { mutableStateOf(false) }
        when (val current = authState) {
            is AuthState.Google -> {
                SignedInAccountContent(
                    current = current,
                    onSignOut = {
                        app.soundManager.toggle()
                        showSignOutDialog = true
                    },
                    onRestore = {
                        app.soundManager.toggle()
                        scope.launch { app.cloudSyncRepository.restoreFromCloud(thenPush = true) }
                    },
                    onDeleteRequested = { app.soundManager.toggle() },
                )
            }

            else -> {
                GuestSignInRow(onClick = {
                    app.soundManager.toggle()
                    scope.launch {
                        when (val result = app.authRepository.signInWithGoogle(context)) {
                            is GoogleSignInResult.Success -> {
                                app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "success"))
                                toast(context, context.getString(R.string.toast_sign_in_success))
                            }

                            GoogleSignInResult.Cancelled -> {
                                app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "cancelled"))
                            }

                            GoogleSignInResult.BackendNotConfigured -> {
                                app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "backend_not_configured"))
                                toast(context, context.getString(R.string.toast_cloud_not_configured))
                            }

                            is GoogleSignInResult.Error -> {
                                app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "error", "message" to (result.message)))
                                toast(context, context.getString(R.string.toast_sign_in_failed, result.message))
                            }
                        }
                    }
                })
            }
        }
        SettingDivider()
        Text(
            text = syncLine(syncStatus),
            style = SettingsTheme.metadata,
            color = SettingsTheme.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
        if (showSignOutDialog) {
            SignOutDialog(
                onKeep = {
                    showSignOutDialog = false
                    scope.launch {
                        app.analytics.log(AnalyticsEvents.SIGN_OUT)
                        app.authRepository.signOut()
                        // Explicit "keep": clear the taint so cloud sync is not
                        // permanently blocked for the rest of this install.
                        app.authRepository.acknowledgeLocalDataKeep()
                    }
                },
                onErase = {
                    showSignOutDialog = false
                    scope.launch {
                        app.analytics.log(AnalyticsEvents.SIGN_OUT)
                        app.cloudSyncRepository.eraseLocalProgress()
                        app.authRepository.signOut()
                        app.authRepository.acknowledgeLocalDataKeep()
                    }
                },
                onCancel = { showSignOutDialog = false },
            )
        }
    }
}

/** Signed-in rows: account, cloud restore and the guarded deletion request. */
@Composable
private fun SignedInAccountContent(
    current: AuthState.Google,
    onSignOut: () -> Unit,
    onRestore: () -> Unit,
    onDeleteRequested: () -> Unit,
) {
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    SettingActionRow(
        icon = SettingIconKind.CLOUD,
        title =
            stringResource(
                R.string.settings_title_signed_in,
                current.displayName ?: current.email ?: "Google account",
            ),
        description = stringResource(R.string.settings_desc_signed_in),
        actionLabel = stringResource(R.string.settings_action_sign_out),
        onClick = onSignOut,
    )
    SettingDivider()
    SettingActionRow(
        icon = SettingIconKind.RESTORE,
        title = stringResource(R.string.settings_title_restore),
        description = stringResource(R.string.settings_desc_restore),
        onClick = onRestore,
    )
    SettingDivider()
    SettingActionRow(
        icon = SettingIconKind.TRASH,
        title = stringResource(R.string.settings_title_delete_account),
        description = stringResource(R.string.settings_desc_delete_account),
        onClick = {
            onDeleteRequested()
            showDeleteAccountDialog = true
        },
    )
    if (showDeleteAccountDialog) {
        DeleteAccountDialog(
            onDismiss = { showDeleteAccountDialog = false },
        )
    }
}

@Composable
private fun GuestSignInRow(onClick: () -> Unit) {
    SettingActionRow(
        icon = SettingIconKind.CLOUD,
        title = stringResource(R.string.settings_title_sign_in),
        description = stringResource(R.string.settings_desc_guest),
        actionLabel = stringResource(R.string.settings_action_sign_in),
        onClick = onClick,
    )
}

/** One-line toast helper shared by the account flows. */
private fun toast(
    context: android.content.Context,
    message: String,
) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

// World theme section — hidden for now until themes ship. Kept intact so it
// can be re-enabled in the WORLD settings block.
@Suppress("UnusedPrivateMember")
@Composable
private fun WorldThemeSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
) {
    val soundManager = LocalContext.current.turnApp.soundManager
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
                        state.completedWorlds < 1 -> {
                            stringResource(R.string.theme_unlock_hint_0)
                        }

                        state.completedWorlds < 3 -> {
                            stringResource(R.string.theme_unlock_hint_sunset, 3 - state.completedWorlds)
                        }

                        else -> {
                            stringResource(R.string.theme_unlocked_all)
                        }
                    },
                style = SettingsTheme.metadata,
                color = SettingsTheme.textSecondary,
            )
        }
    }
}

@Composable
private fun DataSection(
    state: SettingsUiState,
    onResetClick: () -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_data)) {
        SettingInfoRow(
            icon = SettingIconKind.CHART,
            title =
                stringResource(
                    R.string.settings_data_summary,
                    state.completedLevels,
                    state.totalStars,
                    state.skipTokens,
                ),
            description = stringResource(R.string.settings_data_turns, state.totalTurns),
        )
        SettingDivider()
        SettingActionRow(
            icon = SettingIconKind.WARNING,
            title = stringResource(R.string.settings_title_reset_progress),
            description = stringResource(R.string.settings_desc_reset_progress),
            destructive = true,
            onClick = onResetClick,
        )
    }
}

@Composable
private fun AboutSection(onPrivacyChoicesClick: () -> Unit) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    SettingsSection(title = stringResource(R.string.settings_section_about)) {
        SettingInfoRow(
            icon = SettingIconKind.ABOUT,
            title = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            description = stringResource(R.string.about_tagline),
        )
        SettingDivider()
        SettingActionRow(
            icon = SettingIconKind.SHIELD,
            title = stringResource(R.string.settings_title_privacy),
            description = stringResource(R.string.settings_desc_privacy),
            actionLabel = stringResource(R.string.settings_action_view),
            onClick = { openUrl(PRIVACY_POLICY_URL) },
        )
        SettingDivider()
        SettingActionRow(
            icon = SettingIconKind.SHIELD,
            title = stringResource(R.string.ad_privacy_choices),
            description = stringResource(R.string.settings_desc_privacy_choices),
            actionLabel = stringResource(R.string.settings_action_manage),
            onClick = onPrivacyChoicesClick,
        )
        SettingDivider()
        SettingActionRow(
            icon = SettingIconKind.MUSIC,
            title = stringResource(R.string.settings_title_sound_credits),
            description = stringResource(R.string.settings_desc_sound_credits),
            actionLabel = stringResource(R.string.settings_action_view),
            onClick = { openUrl(SOUND_CREDITS_URL) },
        )
    }
}

/** Go Premium entry — rendered only for free users (entitlement gate). */
@Composable
private fun PremiumGate(onPremiumClick: () -> Unit) {
    val context = LocalContext.current
    val monetizationManager = remember(context) { context.turnApp.monetizationManager }
    val entitlementType by monetizationManager.entitlementType.collectAsStateWithLifecycle(
        initialValue = EntitlementType.NONE,
    )
    if (entitlementType == EntitlementType.NONE) {
        Spacer(modifier = Modifier.height(SettingsTheme.sectionSpacing))
        PremiumUpgradeCard(onClick = onPremiumClick)
    }
}

// ═══════════════════════════════════════════════════════════════════
// HEADER
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsBackButton(onBack = onBack)
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = stringResource(R.string.settings_title),
                style = SettingsTheme.screenTitle,
                color = SettingsTheme.textPrimary,
            )
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = SettingsTheme.screenSubtitle,
                color = SettingsTheme.textSecondary,
            )
        }
    }
}

@Composable
private fun SettingsBackButton(onBack: () -> Unit) {
    val interaction = rememberPressInteraction()
    val backCd = stringResource(R.string.cd_back)
    Surface(
        shape = CircleShape,
        color = SettingsTheme.headerBubble,
        shadowElevation = 2.dp,
        modifier =
            Modifier
                .size(48.dp)
                .semantics {
                    // Custom-drawn chevron — give the action a name (task 3.4).
                    contentDescription = backCd
                    role = Role.Button
                }.pressScale(interaction, pressedScale = 0.9f),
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
            androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                drawPath(
                    path =
                        Path().apply {
                            moveTo(w * 0.62f, h * 0.14f)
                            lineTo(w * 0.26f, h * 0.5f)
                            lineTo(w * 0.62f, h * 0.86f)
                        },
                    color = Ink,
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
private fun SettingsAdBanner(adsManager: AdsManager) {
    if (!adsManager.canShow(AdPlacement.SETTINGS_BOTTOM)) return
    Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 14.dp)) {
        AdsBanner(placement = AdPlacement.SETTINGS_BOTTOM)
    }
}

@Composable
private fun SettingsSection(
    title: String,
    accent: Color = SettingsTheme.sectionAccent,
    content: @Composable () -> Unit,
) {
    Column {
        Text(
            text = title,
            style = SettingsTheme.sectionLabel,
            color = accent.copy(alpha = 0.95f),
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        )
        Surface(
            shape = RoundedCornerShape(SettingsTheme.cardCorner),
            color = SettingsTheme.cardSurface,
            border = BorderStroke(1.dp, SettingsTheme.cardBorder),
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
                .padding(
                    start = SettingsTheme.dividerIndent,
                    end = SettingsTheme.rowPaddingHorizontal,
                ).height(1.dp)
                .background(SettingsTheme.cardBorder.copy(alpha = 0.7f)),
    )
}

/** Tinted circular bubble carrying one row's vector glyph. */
@Composable
private fun SettingIconBubble(kind: SettingIconKind) {
    Box(
        modifier =
            Modifier
                .size(SettingsTheme.iconBubbleSize)
                .background(kind.accent.copy(alpha = 0.13f), CircleShape)
                .border(1.dp, kind.accent.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        SettingIcon(
            kind = kind,
            modifier = Modifier.size(SettingsTheme.iconSize),
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: SettingIconKind,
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
                ).padding(
                    horizontal = SettingsTheme.rowPaddingHorizontal,
                    vertical = SettingsTheme.rowPaddingVertical,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIconBubble(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SettingsTheme.rowTitle,
                color = SettingsTheme.textPrimary,
            )
            Text(
                text = description,
                style = SettingsTheme.rowDescription,
                color = SettingsTheme.textSecondary,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = SettingsTheme.switchThumb,
                    checkedTrackColor = SettingsTheme.switchOnTrack,
                    uncheckedThumbColor = SettingsTheme.switchThumb,
                    uncheckedTrackColor = SettingsTheme.switchOffTrack,
                    uncheckedBorderColor = Color.Transparent,
                ),
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: SettingIconKind,
    title: String,
    description: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
    actionLabel: String? = null,
    showChevron: Boolean = false,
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
                ).padding(
                    horizontal = SettingsTheme.rowPaddingHorizontal,
                    vertical = SettingsTheme.rowPaddingVertical,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIconBubble(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SettingsTheme.rowTitle,
                color = if (destructive) SettingsTheme.destructive else SettingsTheme.textPrimary,
            )
            Text(
                text = description,
                style = SettingsTheme.rowDescription,
                color = SettingsTheme.textSecondary,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        if (actionLabel != null) {
            Text(
                text = actionLabel,
                style = SettingsTheme.rowAction,
                color =
                    if (destructive) {
                        SettingsTheme.destructive.copy(alpha = 0.8f)
                    } else {
                        SettingsTheme.actionGreen
                    },
            )
        }
        if (showChevron) {
            ChevronGlyph(tint = SettingsTheme.actionGreen)
        }
    }
}

/** Static informational row (version, progress summary) — not clickable. */
@Composable
private fun SettingInfoRow(
    icon: SettingIconKind,
    title: String,
    description: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = SettingsTheme.rowPaddingHorizontal,
                    vertical = SettingsTheme.rowPaddingVertical,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIconBubble(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SettingsTheme.rowTitle,
                color = SettingsTheme.textPrimary,
            )
            Text(
                text = description,
                style = SettingsTheme.rowDescription,
                color = SettingsTheme.textSecondary,
            )
        }
    }
}

/** Small rounded chevron for navigation-affordance rows. */
@Composable
private fun ChevronGlyph(tint: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(width = 8.dp, height = 14.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path =
                Path().apply {
                    moveTo(w * 0.3f, h * 0.12f)
                    lineTo(w * 0.82f, h * 0.5f)
                    lineTo(w * 0.3f, h * 0.88f)
                },
            color = tint,
            style =
                Stroke(
                    width = w * 0.32f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round,
                ),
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
        color = if (selected) SettingsTheme.sectionAccent.copy(alpha = 0.12f) else Color.Transparent,
        border =
            BorderStroke(
                1.dp,
                if (selected) SettingsTheme.sectionAccent.copy(alpha = 0.7f) else SettingsTheme.cardBorder,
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
                    ).padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = 52.dp, height = 34.dp)
                        .background(Brush.verticalGradient(gradient), RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            Ink.copy(alpha = if (selected) 0.35f else 0.12f),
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
                        SettingIcon(
                            kind = SettingIconKind.LOCK,
                            modifier = Modifier.size(14.dp),
                        )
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
                        locked -> SettingsTheme.textSecondary.copy(alpha = 0.5f)
                        selected -> SettingsTheme.textPrimary
                        else -> SettingsTheme.textSecondary
                    },
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
