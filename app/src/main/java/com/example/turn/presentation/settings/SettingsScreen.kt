package com.example.turn.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.turn.app.turnApp
import com.example.turn.data.progress.SettingsRepository
import com.example.turn.ui.theme.Mint
import com.example.turn.ui.theme.Mist
import com.example.turn.ui.theme.NightElevated
import com.example.turn.ui.theme.Snow
import com.example.turn.ui.theme.TurnBackground
import com.example.turn.ui.theme.Violet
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

    TurnBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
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

                Spacer(modifier = Modifier.weight(1f))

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
