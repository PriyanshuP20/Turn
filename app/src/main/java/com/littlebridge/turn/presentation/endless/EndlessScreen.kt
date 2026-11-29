package com.littlebridge.turn.presentation.endless

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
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
 * Stacking modifiers for endless mode (task 6.4): modifiers accumulate
 * as the run progresses. Every 3rd level adds a new modifier on top of
 * the existing ones — by level 15, all 5 modifiers are active at once.
 */
fun endlessStackedModifiers(level: Int): List<Challenge> {
    val mods = mutableListOf<Challenge>()
    if (level >= 3) mods.add(Challenge.FOG)
    if (level >= 6) mods.add(Challenge.BLIND)
    if (level >= 9) mods.add(Challenge.MIRROR)
    if (level >= 12) mods.add(Challenge.HIDDEN_WALLS)
    if (level >= 15) mods.add(Challenge.MEMORY)
    return mods
}

/** Primary modifier (first in the stack) for display purposes. */
fun endlessModifierFor(level: Int): Challenge? = endlessStackedModifiers(level).firstOrNull()

/**
 * Generate a level that stays solvable under the stacked modifiers —
 * MIRROR (and FRAGILE) change the physics, so a board the base validator
 * passes can be impossible once reflections/shatter rules apply.  Walks
 * seeds until a board survives every modifier in the stack.
 */
internal fun generateSolvableWith(
    stacked: List<Challenge>,
    seed: Long,
    difficulty: Int,
): Pair<com.littlebridge.turn.domain.model.Level, Long>? {
    val generator = LevelGenerator()
    val solver =
        com.littlebridge.turn.domain.solver
            .LevelSolver()
    for (attempt in 0 until 24) {
        val usedSeed = seed + attempt
        val level = generator.generate(seed = usedSeed, difficulty = difficulty) ?: continue
        val state = level.toGameState()
        // Physics modifiers must validate TOGETHER — a board solvable
        // under MIRROR alone can still be impossible under MIRROR+FRAGILE.
        // Solving the fully-flagged state once covers single-modifier
        // stacks identically.
        val hasPhysicsModifier =
            stacked.any { it == Challenge.MIRROR || it == Challenge.FRAGILE }
        val survives =
            !hasPhysicsModifier ||
                solver
                    .solve(
                        state.copy(
                            mirrorMode = Challenge.MIRROR in stacked,
                            fragileMode = Challenge.FRAGILE in stacked,
                        ),
                    ).solvable
        if (survives) return level to usedSeed
    }
    return null
}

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
    var generateFailed by remember { mutableStateOf(false) }

    fun startRun(
        seed: Long,
        difficulty: Int,
    ) {
        generating = true
        generateFailed = false
        soundManager.tap()
        scope.launch {
            PendingGame.reset()
            PendingGame.endlessDifficulty = difficulty
            // Stacking modifiers + biome progression (task 6.4):
            // modifiers accumulate every 3rd level; biome changes by tier.
            val stacked = endlessStackedModifiers(difficulty)
            val generated =
                withContext(Dispatchers.Default) {
                    generateSolvableWith(stacked, seed, difficulty)
                }
            if (generated != null) {
                PendingGame.level = generated.first.copy(id = "endless")
                PendingGame.challenge = stacked.firstOrNull()
                PendingGame.stackedChallenges = stacked
                // The displayed seed must be the one that generated THIS
                // level — seed walks during modifier validation change it.
                PendingGame.seedCode = SeedCodec.encode(generated.second)
                onPlayClick()
            } else {
                // 24 seed walks all failed — surface it instead of
                // silently re-enabling the button.
                generating = false
                generateFailed = true
            }
        }
    }

    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    // FX-85: large system text must never clip this screen.
                    .verticalScroll(rememberScrollState())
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
                    text = stringResource(R.string.endless_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.heightIn(min = 24.dp))

            Text(
                text = stringResource(R.string.endless_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = Snow,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Biome progression display (doc #11).
            val biomeRes = endlessBiomeName(bestRun + 1)
            if (biomeRes != null) {
                Text(
                    text = stringResource(R.string.endless_biome_format, stringResource(biomeRes)),
                    style = MaterialTheme.typography.labelLarge,
                    color = Gold,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = stringResource(R.string.endless_description),
                style = MaterialTheme.typography.bodyLarge,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            // Show all active stacked modifiers for the next level (task 6.4).
            val stackedMods = endlessStackedModifiers(bestRun + 1)
            if (stackedMods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.endless_next_modifier, stackedMods.joinToString(" + ") { it.label }),
                    style = MaterialTheme.typography.labelMedium,
                    color = Coral,
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.endless_best_run),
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
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .pressScale(startInteraction),
            ) {
                Text(
                    text = if (generating) stringResource(R.string.endless_generating) else stringResource(R.string.endless_start),
                    style = MaterialTheme.typography.titleMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .clickable(
                                interactionSource = startInteraction,
                                indication = null,
                                enabled = !generating,
                            ) {
                                startRun(seed = System.currentTimeMillis(), difficulty = 1)
                            }.padding(vertical = 16.dp),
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
                placeholder = { Text(stringResource(R.string.endless_seed_hint), color = Mist.copy(alpha = 0.6f)) },
                colors =
                    OutlinedTextFieldDefaults.colors(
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

            if (generateFailed) {
                Text(
                    text = stringResource(R.string.endless_generate_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = Coral,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            val seedInteraction = rememberPressInteraction()
            Surface(
                shape = RoundedCornerShape(50),
                color = NightElevated.copy(alpha = 0.85f),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .pressScale(seedInteraction),
            ) {
                Text(
                    text = stringResource(R.string.endless_play_seed),
                    style = MaterialTheme.typography.labelLarge,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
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
                            }.padding(vertical = 13.dp),
                )
            }

            Spacer(modifier = Modifier.heightIn(min = 32.dp))

            Text(
                text = stringResource(R.string.endless_difficulty_footer),
                style = MaterialTheme.typography.labelMedium,
                color = Gold.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 20.dp),
            )

            val adsManager = remember(context) { context.turnApp.adsManager }
            if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                com.littlebridge.turn.data.ads.ui.AdsBanner(
                    placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                )
            }
        }
    }
}

/** Biome progression names (doc #11): themed tiers as the run continues. */
private fun endlessBiomeName(level: Int): Int? =
    when {
        level >= 15 -> R.string.biome_void
        level >= 12 -> R.string.biome_deep
        level >= 9 -> R.string.biome_frost
        level >= 6 -> R.string.biome_gate
        level >= 3 -> R.string.biome_stoneworks
        else -> R.string.biome_first_light
    }
