package com.example.turn.presentation.endless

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.turn.app.PendingGame
import com.example.turn.app.turnApp
import com.example.turn.data.endless.EndlessRepository
import com.example.turn.domain.generate.LevelGenerator
import com.example.turn.ui.theme.Gold
import com.example.turn.ui.theme.Mint
import com.example.turn.ui.theme.Mist
import com.example.turn.ui.theme.NightElevated
import com.example.turn.ui.theme.Snow
import com.example.turn.ui.theme.TurnBackground
import com.example.turn.ui.theme.Violet
import com.example.turn.ui.theme.pressScale
import com.example.turn.ui.theme.rememberPressInteraction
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

            Text(
                text = "Every solve raises the difficulty. One fall ends the run.",
                style = MaterialTheme.typography.bodyLarge,
                color = Mist,
                textAlign = TextAlign.Center,
            )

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
                            generating = true
                            soundManager.tap()
                            scope.launch {
                                PendingGame.endlessDifficulty = 1
                                val level = withContext(Dispatchers.Default) {
                                    LevelGenerator().generate(
                                        seed = System.currentTimeMillis(),
                                        difficulty = 1,
                                    )
                                }
                                if (level != null) {
                                    PendingGame.level = level.copy(id = "endless")
                                    PendingGame.challenge = null
                                    onPlayClick()
                                } else {
                                    generating = false
                                }
                            }
                        }
                        .padding(vertical = 16.dp),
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
