package com.littlebridge.turn.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }
    val soundManager = remember { context.turnApp.soundManager }
    val scope = rememberCoroutineScope()

    val soundEnabled by repository.soundEnabled.collectAsState(initial = true)
    val hapticsEnabled by repository.hapticsEnabled.collectAsState(initial = true)
    val darkMode by repository.darkMode.collectAsState(initial = true)
    val reducedMotion by repository.reducedMotion.collectAsState(initial = false)
    val highContrast by repository.highContrast.collectAsState(initial = false)
    val theme by repository.theme.collectAsState(initial = "midnight")
    val progressRepository = remember { ProgressRepository(context) }
    val completedLevels by progressRepository.completedLevelNumbers.collectAsState(initial = emptySet())
    val worlds = completedLevels
        .groupBy { (it - 1) / 5 }
        .count { (_, levels) -> levels.size >= 5 }

    TurnBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )

                Spacer(modifier = Modifier.height(22.dp))

                SectionHeader("FEEDBACK")

                SettingsToggle(
                    title = "Sound",
                    checked = soundEnabled,
                    onCheckedChange = { checked ->
                        if (checked) soundManager.toggle()
                        scope.launch { repository.setSoundEnabled(checked) }
                    },
                )

                SettingsToggle(
                    title = "Haptics",
                    checked = hapticsEnabled,
                    onCheckedChange = { checked ->
                        soundManager.toggle()
                        scope.launch { repository.setHapticsEnabled(checked) }
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("APPEARANCE")

                SettingsToggle(
                    title = "Dark mode",
                    checked = darkMode,
                    onCheckedChange = { checked ->
                        soundManager.toggle()
                        scope.launch { repository.setDarkMode(checked) }
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("ACCESSIBILITY")

                SettingsToggle(
                    title = "Reduced motion",
                    checked = reducedMotion,
                    onCheckedChange = { checked ->
                        soundManager.toggle()
                        scope.launch { repository.setReducedMotion(checked) }
                    },
                )

                SettingsToggle(
                    title = "High contrast",
                    checked = highContrast,
                    onCheckedChange = { checked ->
                        soundManager.toggle()
                        scope.launch { repository.setHighContrast(checked) }
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("WORLD")

                // Board collectibles (doc: "Board Collectibles"): worlds unlock worlds.
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemeChip(
                        label = "MIDNIGHT",
                        color = androidx.compose.ui.graphics.Color(0xFF171C32),
                        selected = theme == "midnight",
                        locked = false,
                        onClick = { scope.launch { repository.setTheme("midnight") } },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeChip(
                        label = "AURORA",
                        color = androidx.compose.ui.graphics.Color(0xFF0B2230),
                        selected = theme == "aurora",
                        locked = worlds < 1,
                        onClick = { scope.launch { repository.setTheme("aurora") } },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeChip(
                        label = "SUNSET",
                        color = androidx.compose.ui.graphics.Color(0xFF2B1533),
                        selected = theme == "sunset",
                        locked = worlds < 3,
                        onClick = { scope.launch { repository.setTheme("sunset") } },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when {
                        worlds < 1 -> "Complete 1 world to unlock AURORA · 3 for SUNSET"
                        worlds < 3 -> "SUNSET unlocks after 3 worlds"
                        else -> "All worlds unlocked"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Mist,
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "TURN v1.0.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = Mist,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Violet,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun ThemeChip(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Violet.copy(alpha = 0.9f) else NightElevated.copy(alpha = 0.85f),
        modifier = modifier.pressScale(interaction),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = !locked,
                    onClick = onClick,
                )
                .padding(vertical = 10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color,
                modifier = Modifier.size(width = 44.dp, height = 28.dp),
            ) {}
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (locked) "🔒 $label" else label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Snow else Mist,
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Snow,
            modifier = Modifier.weight(1f),
        )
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
