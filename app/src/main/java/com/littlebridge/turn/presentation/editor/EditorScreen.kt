package com.littlebridge.turn.presentation.editor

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.custom.CustomLevelRepository
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.validator.LevelValidator
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.ui.theme.BlueBall
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.HoleVoid
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.RedBall
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val GRID = 5

private data class Tool(
    val char: Char,
    val labelRes: Int,
    val color: Color,
)

private val TOOLS =
    listOf(
        Tool('#', R.string.editor_tool_wall, Color(0xFF4B5274)),
        Tool('R', R.string.editor_tool_red_ball, RedBall),
        Tool('B', R.string.editor_tool_blue_ball, BlueBall),
        Tool('G', R.string.editor_tool_green_ball, Mint),
        Tool('Y', R.string.editor_tool_yellow_ball, com.littlebridge.turn.ui.theme.Gold),
        Tool('N', R.string.editor_tool_neutral_ball, Snow),
        Tool('r', R.string.editor_tool_red_goal, Coral),
        Tool('b', R.string.editor_tool_blue_goal, BlueBall),
        Tool('g', R.string.editor_tool_green_goal, Mint),
        Tool('y', R.string.editor_tool_yellow_goal, com.littlebridge.turn.ui.theme.Gold),
        Tool('n', R.string.editor_tool_neutral_goal, Snow),
        Tool('O', R.string.editor_tool_hole, HoleVoid),
        Tool('D', R.string.editor_tool_door, Violet),
        Tool('I', R.string.editor_tool_ice, Color(0xFF9BD4FF)),
        Tool('S', R.string.editor_tool_switch, Color(0xFF48E0A4)),
        Tool('C', R.string.editor_tool_coin, com.littlebridge.turn.ui.theme.Gold),
        Tool('.', R.string.editor_tool_erase, NightElevated),
    )

/** Automatic difficulty rating (doc: "Automatic Difficulty Rating"). */
private data class LevelAnalysis(
    val valid: Boolean,
    val message: String,
    val optimal: Int = -1,
    val difficultyRes: Int = 0,
    val dna: List<Pair<Int, Float>> = emptyList(),
)

/** Puzzle DNA (doc: "Puzzle DNA"): what kind of thinking the level needs. */
private fun analyze(
    level: Level,
    result: com.littlebridge.turn.domain.validator.ValidationResult,
): LevelAnalysis {
    if (!result.valid) {
        return LevelAnalysis(valid = false, message = result.errors.first())
    }

    val difficultyRes =
        when (result.optimalMoves) {
            in 0..3 -> R.string.difficulty_easy
            in 4..5 -> R.string.difficulty_medium
            in 6..8 -> R.string.difficulty_hard
            else -> R.string.difficulty_expert
        }

    val interior = (level.rows - 2) * (level.columns - 2).coerceAtLeast(1)
    val walls = level.tiles.sumOf { row -> row.count { it == '#' } } - 2 * level.rows - 2 * level.columns + 4
    val holes = level.tiles.sumOf { row -> row.count { it == 'O' } }
    val balls = level.tiles.sumOf { row -> row.count { it == 'R' || it == 'B' } }

    fun bar(value: Float) = value.coerceIn(0f, 1f)
    val dna =
        listOf(
            R.string.dna_gravity to bar((balls - 1) / 2f),
            R.string.dna_planning to bar(result.optimalMoves / 10f),
            R.string.dna_precision to bar(walls.toFloat() / interior * 1.6f),
            R.string.dna_risk to bar(holes.toFloat() / interior * 4f),
        )

    return LevelAnalysis(
        valid = true,
        message = "",
        optimal = result.optimalMoves,
        difficultyRes = difficultyRes,
        dna = dna,
    )
}

/**
 * Level creator (doc: "Level Creator"): paint a board, TEST it with the
 * real solver ("Check My Level"), then SAVE to your local collection.
 */
@Composable
fun EditorScreen(
    onSaved: () -> Unit,
    onPlayInLab: () -> Unit = {},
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
    var testResult by remember { mutableStateOf<LevelAnalysis?>(null) }
    var testing by remember { mutableStateOf(false) }

    fun buildLevel(): Level {
        val rows =
            (0 until GRID).map { row ->
                (0 until GRID).map { column -> cells[row * GRID + column] }.joinToString("")
            }
        return Level(id = "", name = "CUSTOM", rows = GRID, columns = GRID, tiles = rows)
    }

    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    // FX-85: tool labels grow with font scale; let the editor
                    // scroll instead of clipping the palette or save buttons.
                    .verticalScroll(rememberScrollState())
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
                    text = stringResource(R.string.editor_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live board preview; the overlay grid captures tool taps.
            Box(
                modifier =
                    Modifier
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
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable {
                                                testResult = null
                                                soundManager.tap()
                                                cells =
                                                    cells.toMutableList().apply {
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

            testResult?.let { analysis ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (analysis.valid) Mint.copy(alpha = 0.16f) else Coral.copy(alpha = 0.18f),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text =
                                if (analysis.valid) {
                                    stringResource(
                                        R.string.editor_solvable_message,
                                        analysis.optimal,
                                    )
                                } else {
                                    analysis.message
                                },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (analysis.valid) Mint else Coral,
                            textAlign = TextAlign.Center,
                        )
                        if (analysis.valid) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.editor_difficulty_label, stringResource(analysis.difficultyRes)),
                                style = MaterialTheme.typography.labelLarge,
                                color = Snow,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            analysis.dna.forEach { (labelRes, value) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = stringResource(labelRes).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Mist,
                                        modifier = Modifier.width(76.dp),
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        repeat(5) { segment ->
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .width(22.dp)
                                                        .height(7.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(
                                                            if (value * 5 > segment) {
                                                                Violet
                                                            } else {
                                                                Mist.copy(alpha = 0.18f)
                                                            },
                                                        ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            val adsManager = remember(context) { context.turnApp.adsManager }
            if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                com.littlebridge.turn.data.ads.ui.AdsBanner(
                    placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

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
                                modifier =
                                    Modifier
                                        .width(18.dp)
                                        .height(18.dp)
                                        .clip(CircleShape)
                                        .background(item.color),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(item.labelRes),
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
                    label = if (testing) stringResource(R.string.editor_testing) else stringResource(R.string.editor_test),
                    enabled = !testing,
                    filled = false,
                    modifier = Modifier.weight(1f),
                ) {
                    testing = true
                    scope.launch {
                        val level = buildLevel()
                        val result =
                            withContext(Dispatchers.Default) {
                                LevelValidator().validate(level.toGameState())
                            }
                        testResult = analyze(level, result)
                        testing = false
                    }
                }

                TestSaveButton(
                    label = stringResource(R.string.editor_save),
                    enabled = testResult?.valid == true,
                    filled = true,
                    modifier = Modifier.weight(1f),
                ) {
                    val saved = customLevelRepository.save(buildLevel())
                    context.turnApp.analytics.log(AnalyticsEvents.CUSTOM_LEVEL_CREATED, mapOf("level_id" to saved.id))
                    scope.launch { achievementRepository.onLevelCreated() }
                    soundManager.win()
                    onSaved()
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sandbox/LAB (doc: "Sandbox"): play the draft as a physics toy.
            val playInteraction = rememberPressInteraction()
            Surface(
                shape = RoundedCornerShape(50),
                color = NightElevated.copy(alpha = 0.9f),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .pressScale(playInteraction),
            ) {
                Text(
                    text = stringResource(R.string.editor_play_in_lab),
                    style = MaterialTheme.typography.titleMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .clickable(
                                interactionSource = playInteraction,
                                indication = null,
                            ) {
                                soundManager.tap()
                                PendingGame.reset()
                                PendingGame.level = buildLevel().copy(id = "sandbox")
                                PendingGame.sandbox = true
                                onPlayInLab()
                            }.padding(vertical = 13.dp),
                )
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
        color =
            when {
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
            modifier =
                Modifier
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    ).padding(vertical = 13.dp),
        )
    }
}
