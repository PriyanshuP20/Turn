package com.littlebridge.turn.presentation.endless

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.domain.generate.LevelGenerator
import com.littlebridge.turn.domain.generate.SeedCodec
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Endless mode intro (doc: "Endless / Infinite Mode"): generated puzzles
 * that get harder the longer the run lasts.
 */
@Composable
fun EndlessScreen(
    onPlayClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val endlessRepository = remember(context) { EndlessRepository(context) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val bestRun by endlessRepository.bestRun.collectAsState(initial = 0)
    var generating by remember { mutableStateOf(false) }
    var seedInput by remember { mutableStateOf("") }
    var seedError by remember { mutableStateOf(false) }

    fun startRun(seed: Long, difficulty: Int) {
        generating = true
        soundManager.tap()
        scope.launch {
            PendingGame.endlessDifficulty = difficulty
            val level = withContext(Dispatchers.Default) {
                LevelGenerator().generate(seed = seed, difficulty = difficulty)
            }
            if (level != null) {
                PendingGame.level = level.copy(id = "endless")
                // Stacking modifiers + biome progression (doc #11):
                // every 3rd level adds a modifier; biome name changes by tier.
                PendingGame.challenge = endlessModifierFor(difficulty)
                PendingGame.seedCode = SeedCodec.encode(seed)
                onPlayClick()
            } else {
                generating = false
            }
        }
    }

    TurnBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Text(
                    text = "←",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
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
                    text = "ENDLESS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Generated worlds, forever harder.",
                style = MaterialTheme.typography.titleMedium,
                color = Snow,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Biome progression display (doc #11).
            val biomeName = endlessBiomeName(bestRun + 1)
            if (biomeName != null) {
                Text(
                    text = "BIOME: $biomeName",
                    style = MaterialTheme.typography.labelLarge,
                    color = Gold,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = "Every solve raises the difficulty. One fall ends the run.",
                style = MaterialTheme.typography.bodyLarge,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            // Show active modifier for the next level (doc #11).
            val nextMod = endlessModifierFor(bestRun + 1)
            if (nextMod != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "NEXT MODIFIER: ${nextMod.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Coral,
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "BEST RUN",
                    style = MaterialTheme.typography.labelLarge,
                    color = Mist,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Text(
                    text = "$bestRun",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Mint,
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            val startInteraction = rememberPressInteraction()
            Surface(
                shape = RoundedCornerShape(50),
                color = if (generating) NightElevated.copy(alpha = 0.6f) else Violet,
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(startInteraction),
            ) {
                Text(
                    text = if (generating) "GENERATING…" else "START",
                    style = MaterialTheme.typography.titleMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(
                            interactionSource = startInteraction,
                            indication = null,
                            enabled = !generating,
                        ) {
                            startRun(seed = System.currentTimeMillis(), difficulty = 1)
                        }
                        .padding(vertical = 16.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Puzzle seeds (doc: "Puzzle Seeds"): play a shared code.
            var seedField by remember { mutableStateOf(seedInput) }
            OutlinedTextField(
                value = seedField,
                onValueChange = {
                    seedField = it.uppercase().take(10)
                    seedInput = it
                    seedError = false
                },
                singleLine = true,
                isError = seedError,
                placeholder = { Text("ENTER SEED · e.g. 8F29K", color = Mist.copy(alpha = 0.6f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Violet,
                    unfocusedBorderColor = Mist.copy(alpha = 0.4f),
                    cursorColor = Violet,
                    errorBorderColor = Coral,
                    focusedTextColor = Snow,
                    unfocusedTextColor = Snow,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            val seedInteraction = rememberPressInteraction()
            Surface(
                shape = RoundedCornerShape(50),
                color = NightElevated.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(seedInteraction),
            ) {
                Text(
                    text = "PLAY SEED",
                    style = MaterialTheme.typography.labelLarge,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(
                            interactionSource = seedInteraction,
                            indication = null,
                            enabled = !generating,
                        ) {
                            val seed = SeedCodec.decode(seedInput)
                            if (seed == null) {
                                seedError = true
                            } else {
                                startRun(seed = seed, difficulty = 3)
                            }
                        }
                        .padding(vertical = 13.dp),
                )
            }

            Spacer(modifier = Modifier.weight(1.2f))

            Text(
                text = "Difficulty scales ●●●●●",
                style = MaterialTheme.typography.labelMedium,
                color = Gold.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 20.dp),
            )
        }
    }
}

/** Stacking modifiers for endless mode (doc #11): every 3rd level adds one. */
private fun endlessModifierFor(level: Int): Challenge? = when {
    level >= 15 -> Challenge.MEMORY
    level >= 12 -> Challenge.HIDDEN_WALLS
    level >= 9 -> Challenge.MIRROR
    level >= 6 -> Challenge.BLIND
    level >= 3 -> Challenge.FOG
    else -> null
}

/** Biome progression names (doc #11): themed tiers as the run continues. */
private fun endlessBiomeName(level: Int): String? = when {
    level >= 15 -> "THE VOID"
    level >= 12 -> "THE DEEP"
    level >= 9 -> "FROST"
    level >= 6 -> "THE GATE"
    level >= 3 -> "STONEWORKS"
    else -> "FIRST LIGHT"
}
