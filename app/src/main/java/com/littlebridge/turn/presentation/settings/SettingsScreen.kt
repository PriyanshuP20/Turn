@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.littlebridge.turn.presentation.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GoogleSignInResult
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.data.sync.SyncStatus
import kotlinx.coroutines.launch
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

/** Privacy policy shipped with the repo (GitHub Pages / repo blob). */
private const val PRIVACY_POLICY_URL =
    "https://github.com/PriyanshuP20/Turn/blob/main/privacy-policy.html"

/** Sound credits (Kenney interface sounds, CC0). */
private const val SOUND_CREDITS_URL = "https://kenney.nl/assets/interface-sounds"

/** One-line cloud sync state for the ACCOUNT section (§7 C.4). */
private fun syncLine(status: SyncStatus): String = when (status) {
    SyncStatus.Idle -> "Progress is stored on this device."
    SyncStatus.Syncing -> "Syncing…"
    is SyncStatus.Synced -> "Backed up " +
        java.text.SimpleDateFormat("MMM d, HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(status.atEpochMs))
    SyncStatus.Offline -> "Cloud not configured yet — progress stays on this device."
    is SyncStatus.Error -> "Sync error: ${status.message}"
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
    viewModel: SettingsViewModel = viewModel(
        factory = rememberSettingsViewModelFactory(),
    ),
) {
    val context = LocalContext.current
    val app = context.turnApp
    val soundManager = remember { app.soundManager }
    val hapticsManager = remember { app.hapticsManager }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }

    // One-shot confirmations (tutorial replay, reset done).
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SettingsEvent.TutorialReset -> "Gesture tutorial will replay on your next level"
                SettingsEvent.ProgressErased -> "All progress erased — a fresh world awaits"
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
            ) {
                // ── Top bar ─────────────────────────────────────────
                Row(
                    modifier = Modifier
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
                            text = "SETTINGS",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            color = Snow,
                        )
                        Text(
                            text = "Make TURN feel like yours.",
                            fontSize = 10.sp,
                            color = Mist,
                        )
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // ── FEEDBACK ────────────────────────────────────
                    SettingsSection(title = "FEEDBACK") {
                        SettingToggleRow(
                            icon = "🔊",
                            title = "Sound",
                            description = "Mechanical clicks, rolls and win chimes",
                            checked = state.soundEnabled,
                            onCheckedChange = { checked ->
                                if (checked) soundManager.toggle()
                                viewModel.setSound(checked)
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = "📳",
                            title = "Haptics",
                            description = "Vibration on grabs, turns and impacts",
                            checked = state.hapticsEnabled,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                // Feel what you just switched on.
                                if (checked) hapticsManager.lock()
                                viewModel.setHaptics(checked)
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── PERSONALIZE ─────────────────────────────────
                    SettingsSection(title = "PERSONALIZE") {
                        SettingActionRow(
                            icon = "⚪",
                            title = "Character",
                            description = "Equipped: ${CharacterId.from(state.selectedCharacter).displayName}",
                            actionLabel = "CHANGE",
                            onClick = {
                                soundManager.toggle()
                                onCharactersClick()
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = "🤚",
                            title = "Left-handed controls",
                            description = "Mirror the rotate buttons on the play screen",
                            checked = state.leftHanded,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setLeftHanded(checked)
                            },
                        )
                        SettingDivider()
                        SettingActionRow(
                            icon = "👆",
                            title = "Show gesture tutorial",
                            description = "Replay the swipe hint on your next level",
                            onClick = {
                                soundManager.toggle()
                                viewModel.resetTutorial()
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ACCESSIBILITY ───────────────────────────────
                    SettingsSection(title = "ACCESSIBILITY") {
                        SettingToggleRow(
                            icon = "🍃",
                            title = "Reduced motion",
                            description = "Calmer turns, no ambient drift or trails",
                            checked = state.reducedMotion,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setReducedMotion(checked)
                            },
                        )
                        SettingDivider()
                        SettingToggleRow(
                            icon = "◐",
                            title = "High contrast",
                            description = "Crisper outlines for balls, walls and targets",
                            checked = state.highContrast,
                            onCheckedChange = { checked ->
                                soundManager.toggle()
                                viewModel.setHighContrast(checked)
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ACCOUNT ─────────────────────────────────────
                    // Google sign-in + cloud save (BACKEND_TRACKER §7 B.3).
                    SettingsSection(title = "ACCOUNT") {
                        val authState by app.authRepository.state.collectAsStateWithLifecycle()
                        val syncStatus by app.cloudSyncRepository.status.collectAsStateWithLifecycle()
                        val scope = rememberCoroutineScope()
                        when (val current = authState) {
                            is AuthState.Google -> {
                                SettingActionRow(
                                    icon = "☁️",
                                    title = "Signed in as ${current.displayName ?: current.email ?: "Google account"}",
                                    description = "Progress is saved to your account",
                                    actionLabel = "SIGN OUT",
                                    onClick = {
                                        soundManager.toggle()
                                        scope.launch { app.authRepository.signOut() }
                                    },
                                )
                                SettingDivider()
                                SettingActionRow(
                                    icon = "⬇️",
                                    title = "Restore from cloud",
                                    description = "Merge saved progress into this device — never loses a best",
                                    onClick = {
                                        soundManager.toggle()
                                        scope.launch { app.cloudSyncRepository.restoreFromCloud(thenPush = true) }
                                    },
                                )
                            }
                            else -> {
                                SettingActionRow(
                                    icon = "☁️",
                                    title = "Save progress with Google",
                                    description = "Playing as guest — progress lives only on this device",
                                    actionLabel = "SIGN IN",
                                    onClick = {
                                        soundManager.toggle()
                                        scope.launch {
                                            when (val result = app.authRepository.signInWithGoogle(context)) {
                                                is GoogleSignInResult.Success ->
                                                    toast("Progress is now saved to your Google account")
                                                GoogleSignInResult.Cancelled -> Unit
                                                GoogleSignInResult.BackendNotConfigured ->
                                                    toast("Cloud save needs Firebase setup — BACKEND_TRACKER §7 Phase A")
                                                is GoogleSignInResult.Error ->
                                                    toast("Sign-in failed: ${result.message}")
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
                    SettingsSection(title = "WORLD THEME") {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ThemeChip(
                                    label = "MIDNIGHT",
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
                                    label = "AURORA",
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
                                    label = "SUNSET",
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
                                text = when {
                                    state.completedWorlds < 1 ->
                                        "Complete 1 world to unlock AURORA · 3 worlds for SUNSET"
                                    state.completedWorlds < 3 ->
                                        "SUNSET unlocks after ${3 - state.completedWorlds} more world" +
                                            if (3 - state.completedWorlds > 1) "s" else ""
                                    else -> "All worlds unlocked — thank you for wandering."
                                },
                                fontSize = 11.sp,
                                color = Mist,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── DATA ────────────────────────────────────────
                    SettingsSection(title = "DATA") {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingIconBubble("📈")
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${state.completedLevels} levels solved · ★ ${state.totalStars}" +
                                        if (state.skipTokens > 0) " · 🎟 ${state.skipTokens}" else "",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Snow,
                                )
                                Text(
                                    text = "${state.totalTurns} turns taken · stored on this device only",
                                    fontSize = 11.sp,
                                    color = Mist,
                                )
                            }
                        }
                        SettingDivider()
                        SettingActionRow(
                            icon = "⚠️",
                            title = "Reset progress",
                            description = "Erase levels, stars, stats, streaks and achievements",
                            destructive = true,
                            onClick = { showResetDialog = true },
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ── ABOUT ───────────────────────────────────────
                    SettingsSection(title = "ABOUT") {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingIconBubble("🌀")
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "TURN v${BuildConfig.VERSION_NAME}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Snow,
                                )
                                Text(
                                    text = "made with one eye open",
                                    fontSize = 11.sp,
                                    color = Mist,
                                )
                            }
                        }
                        SettingDivider()
                        SettingActionRow(
                            icon = "🛡️",
                            title = "Privacy policy",
                            description = "No accounts, no tracking — local only",
                            actionLabel = "VIEW",
                            onClick = { openUrl(PRIVACY_POLICY_URL) },
                        )
                        SettingDivider()
                        SettingActionRow(
                            icon = "🎵",
                            title = "Sound credits",
                            description = "Interface sounds by Kenney (CC0)",
                            actionLabel = "VIEW",
                            onClick = { openUrl(SOUND_CREDITS_URL) },
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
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
    Surface(
        shape = CircleShape,
        color = NightElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, OutlineSoft),
        modifier = Modifier
            .size(48.dp)
            .semantics {
                // Custom-drawn chevron — give the action a name (task 3.4).
                contentDescription = "Back"
                role = Role.Button
            }
            .pressScale(interaction, pressedScale = 0.9f),
    ) {
        Box(
            modifier = Modifier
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
                    path = Path().apply {
                        moveTo(w * 0.62f, h * 0.14f)
                        lineTo(w * 0.26f, h * 0.5f)
                        lineTo(w * 0.62f, h * 0.86f)
                    },
                    color = Snow,
                    style = Stroke(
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
        modifier = Modifier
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
        modifier = Modifier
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
            colors = SwitchDefaults.colors(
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
        modifier = Modifier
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
        border = BorderStroke(
            1.dp,
            if (selected) Violet.copy(alpha = 0.8f) else OutlineSoft,
        ),
        modifier = modifier.pressScale(interaction, pressedScale = 0.96f),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = !locked,
                    onClick = onClick,
                )
                .padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            Box(
                modifier = Modifier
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
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "🔒", fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = when {
                    locked -> Mist.copy(alpha = 0.5f)
                    selected -> Snow
                    else -> Mist
                },
            )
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
                    text = "RESET PROGRESS?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = Coral,
                )
                Spacer(modifier = Modifier.height(8.dp))
                val levelWord = if (completedLevels == 1) "level" else "levels"
                Text(
                    text = "This erases $completedLevels solved $levelWord, ★ $totalStars, " +
                        "your stats, daily streaks, achievements and the secret world. " +
                        "Your own created levels and settings stay. There is no undo.",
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
                        text = "ERASE EVERYTHING",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp,
                        color = Color(0xFF2A0E14),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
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
                    text = "KEEP MY PROGRESS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Mist,
                    modifier = Modifier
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