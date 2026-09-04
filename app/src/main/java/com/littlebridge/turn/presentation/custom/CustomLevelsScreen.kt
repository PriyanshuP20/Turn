package com.littlebridge.turn.presentation.custom

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.custom.CustomLevelRepository
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.launch

/**
 * Local level collection (doc: "Community Levels", local-first): play,
 * share as text, import from text, delete.
 */
@Composable
fun CustomLevelsScreen(
    onPlayLevel: () -> Unit,
    onCreateClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val repository = remember(context) { CustomLevelRepository(context) }
    val communityRepository = remember(context) { context.turnApp.communityRepository }
    val scope = rememberCoroutineScope()
    var levels by remember { mutableStateOf(repository.list()) }
    var showImport by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var uploadStatus by remember { mutableStateOf<String?>(null) }

    fun share(level: Level) {
        val intent =
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, repository.export(level))
            }
        context.startActivity(android.content.Intent.createChooser(intent, context.getString(R.string.custom_share_chooser)))
    }

    fun uploadToCommunity(level: Level) {
        scope.launch {
            val success = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                communityRepository.uploadLevel(level, level.name.ifBlank { "Custom Level" })
            }
            uploadStatus = if (success) "Level uploaded to community!" else "Upload failed — level may be invalid"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Text(
                    text = stringResource(R.string.glyph_back),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .padding(end = 16.dp)
                            .pressScale(backInteraction)
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                            ) {
                                soundManager.back()
                                onBackClick()
                            },
                )
                Text(
                    text = stringResource(R.string.custom_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val adsManager = remember(context) { context.turnApp.adsManager }
            if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                com.littlebridge.turn.data.ads.ui.AdsBanner(
                    placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionChip(stringResource(R.string.custom_create), Modifier.weight(1f), filled = true) {
                    soundManager.tap()
                    onCreateClick()
                }
                ActionChip(stringResource(R.string.custom_import), Modifier.weight(1f), filled = false) {
                    soundManager.tap()
                    importText = ""
                    showImport = true
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (levels.isEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.custom_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Mist,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.weight(1.2f))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(levels.size) { index ->
                        val level = levels[index]
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NightElevated.copy(alpha = 0.85f),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = level.name.ifBlank { stringResource(R.string.custom_default_level_name) },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Snow,
                                        modifier = Modifier.weight(1f),
                                    )
                                    LinkText(stringResource(R.string.custom_play), Mint) {
                                        soundManager.tap()
                                        PendingGame.level = level
                                        PendingGame.challenge = null
                                        onPlayLevel()
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    modifier = Modifier.padding(top = 4.dp),
                                ) {
                                    LinkText(stringResource(R.string.custom_share), Mist) { share(level) }
                                    LinkText("Upload", Mint) {
                                        soundManager.tap()
                                        uploadToCommunity(level)
                                    }
                                    LinkText(stringResource(R.string.custom_delete), Mist) {
                                        repository.delete(level.id)
                                        context.turnApp.analytics.log(AnalyticsEvents.CUSTOM_LEVEL_DELETED, mapOf("level_id" to level.id))
                                        levels = repository.list()
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (showImport) {
        AlertDialog(
            onDismissRequest = { showImport = false },
            title = { Text(stringResource(R.string.custom_import_title), color = Snow) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    placeholder = { Text(stringResource(R.string.custom_import_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val imported = repository.import(importText)
                    if (imported != null) {
                        context.turnApp.analytics.log(AnalyticsEvents.CUSTOM_LEVEL_IMPORTED, mapOf("level_id" to imported.id))
                        levels = repository.list()
                        showImport = false
                        soundManager.win()
                    }
                }) { Text(stringResource(R.string.custom_import_confirm), color = Mint) }
            },
            dismissButton = {
                TextButton(onClick = { showImport = false }) { Text(stringResource(R.string.custom_import_cancel), color = Mist) }
            },
        )
    }

    // Upload status toast
    uploadStatus?.let { status ->
        androidx.compose.material3.Snackbar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            action = {
                androidx.compose.material3.TextButton(onClick = { uploadStatus = null }) {
                    Text("OK", color = Mint)
                }
            },
        ) {
            Text(status)
        }
        LaunchedEffect(status) {
            kotlinx.coroutines.delay(3000)
            uploadStatus = null
        }
    }
    } // Box
}

@Composable
private fun LinkText(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        modifier =
            Modifier
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    )
}

@Composable
private fun ActionChip(
    label: String,
    modifier: Modifier = Modifier,
    filled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = if (filled) Violet else NightElevated.copy(alpha = 0.85f),
        modifier = modifier.pressScale(interaction),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Snow,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    ).padding(vertical = 12.dp),
        )
    }
}
