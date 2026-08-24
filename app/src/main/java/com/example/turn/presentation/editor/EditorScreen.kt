package com.example.turn.presentation.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.example.turn.app.turnApp
import com.example.turn.data.achievement.AchievementRepository
import com.example.turn.data.custom.CustomLevelRepository
import com.example.turn.domain.model.Level
import com.example.turn.domain.validator.LevelValidator
import com.example.turn.presentation.game.components.PuzzleBoard
import com.example.turn.ui.theme.BlueBall
import com.example.turn.ui.theme.Coral
import com.example.turn.ui.theme.HoleVoid
import com.example.turn.ui.theme.Mint
import com.example.turn.ui.theme.Mist
import com.example.turn.ui.theme.NightElevated
import com.example.turn.ui.theme.RedBall
import com.example.turn.ui.theme.Snow
import com.example.turn.ui.theme.TurnBackground
import com.example.turn.ui.theme.Violet
import com.example.turn.ui.theme.pressScale
import com.example.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val GRID = 5

private data class Tool(val char: Char, val label: String, val color: Color)

private val TOOLS = listOf(
    Tool('#', "WALL", Color(0xFF4B5274)),
    Tool('R', "RED BALL", RedBall),
    Tool('B', "BLUE BALL", BlueBall),
    Tool('r', "RED GOAL", Coral),
    Tool('b', "BLUE GOAL", BlueBall),
    Tool('O', "HOLE", HoleVoid),
    Tool('.', "ERASE", NightElevated),
)

/**
 * Level creator (doc: "Level Creator"): paint a board, TEST it with the
 * real solver ("Check My Level"), then SAVE to your local collection.
 */
@Composable
fun EditorScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val customLevelRepository = remember(context) { CustomLevelRepository(context) }
    val achievementRepository = remember(context) { AchievementRepository(context) }
    val scope = rememberCoroutineScope()

    var cells by remember {
        mutableStateOf(
            MutableList(GRID * GRID) { index ->
                val row = index / GRID
                val column = index % GRID
                if (row == 0 || row == GRID - 1 || column == 0 || column == GRID - 1) '#' else '.'
            },
        )
    }
    var tool by remember { mutableStateOf('#') }
    var testResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var testing by remember { mutableStateOf(false) }

    fun buildLevel(): Level {
        val rows = (0 until GRID).map { row ->
            (0 until GRID).map { column -> cells[row * GRID + column] }.joinToString("")
        }
        return Level(id = "", name = "CUSTOM", rows = GRID, columns = GRID, tiles = rows)
    }

    TurnBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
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
                    text = "CREATE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live board preview; the overlay grid captures tool taps.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            ) {
                val state = buildLevel().toGameState()
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = state.rotation,
                )
                Column(
                    modifier = Modifier.matchParentSize(),
                ) {
                    repeat(GRID) { row ->
                        Row(modifier = Modifier.weight(1f)) {
                            repeat(GRID) { column ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clickable {
                                            testResult = null
                                            soundManager.tap()
                                            cells = cells.toMutableList().apply {
                                                this[row * GRID + column] = tool
                                            }
                                        },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            testResult?.let { (valid, message) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (valid) Mint.copy(alpha = 0.16f) else Coral.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (valid) Mint else Coral,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Palette.
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(TOOLS) { item ->
                    val selected = tool == item.char
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Violet.copy(alpha = 0.9f) else NightElevated.copy(alpha = 0.85f),
                        onClick = { tool = item.char },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(item.color),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Snow else Mist,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TestSaveButton(
                    label = if (testing) "TESTING…" else "TEST",
                    enabled = !testing,
                    filled = false,
                    modifier = Modifier.weight(1f),
                ) {
                    testing = true
                    scope.launch {
                        val level = buildLevel()
                        val result = withContext(Dispatchers.Default) {
                            LevelValidator().validate(level.toGameState())
                        }
                        testResult = if (result.valid) {
                            true to "✓ Solvable — optimal ${result.optimalMoves} turns"
                        } else {
                            false to result.errors.first()
                        }
                        testing = false
                    }
                }

                TestSaveButton(
                    label = "SAVE",
                    enabled = testResult?.first == true,
                    filled = true,
                    modifier = Modifier.weight(1f),
                ) {
                    customLevelRepository.save(buildLevel())
                    scope.launch { achievementRepository.onLevelCreated() }
                    soundManager.win()
                    onSaved()
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun TestSaveButton(
    label: String,
    enabled: Boolean,
    filled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = when {
            !enabled -> NightElevated.copy(alpha = 0.5f)
            filled -> Violet
            else -> NightElevated.copy(alpha = 0.9f)
        },
        modifier = modifier.pressScale(interaction),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (filled && enabled) Snow else Mist,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                )
                .padding(vertical = 13.dp),
        )
    }
}
