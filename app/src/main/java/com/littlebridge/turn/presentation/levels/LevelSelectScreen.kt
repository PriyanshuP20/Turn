package com.littlebridge.turn.presentation.levels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.LevelProgress
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.presentation.game.components.ballColor
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.WallBase

private data class Chapter(val name: String, val subtitle: String)

private val chapters = listOf(
    Chapter("FIRST LIGHT", "The world wakes. Gravity is yours."),
    Chapter("STONEWORKS", "Stone rises. Paths narrow."),
    Chapter("THE CROSSING", "Every turn moves everything."),
    Chapter("CROWD", "Two balls. One world. Choose carefully."),
    Chapter("THE ABYSS", "The void watches. Do not fall."),
    Chapter("CONVERGENCE", "All you've learned, at once."),
    Chapter("FROST", "Ice remembers nothing. You slide or you stop."),
    Chapter("THE GATE", "Switches hold the doors. Hold the switches."),
    Chapter("SPRING", "The world pushes back. Predict the rebound."),
    Chapter("SPECTRUM", "Every color has a home. Find them all."),
    Chapter("THE DEEP", "Frost, gates, springs, color — together."),
    Chapter("MASTERY", "You know the world. Now master it."),
)

private const val LEVELS_PER_CHAPTER = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectScreen(
    onLevelClick: (String) -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val levelRepository = remember(context) { LevelRepository(context) }
    val progressRepository = remember(context) { ProgressRepository(context) }
    val soundManager = remember { context.turnApp.soundManager }
    val secretRepository = remember(context) { SecretRepository(context) }
    val secretUnlocked by secretRepository.secretWorldUnlocked.collectAsState(initial = false)

    // THE VOID stays invisible until the home-screen secret is found.
    val levels = remember(context, secretUnlocked) {
        levelRepository.getAllLevels().filter { it.id != "level_031" || secretUnlocked }
    }
    var challengeForLevel by remember { mutableStateOf<Level?>(null) }

    TurnBackground {
        Scaffold(
            containerColor = Color.Transparent,
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item(key = "header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "LEVELS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Snow,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sixty tiny worlds to turn.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Mist,
                        )
                    }
                }

                levels.chunked(LEVELS_PER_CHAPTER).forEachIndexed { chapterIndex, chapterLevels ->
                    val chapterNumber = chapterIndex + 1
                    val chapter = chapters.getOrElse(chapterIndex) {
                        Chapter("WORLD $chapterNumber", "")
                    }

                    item(key = "chapter_$chapterNumber") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 22.dp, bottom = 12.dp),
                        ) {
                            Text(
                                text = "WORLD $chapterNumber · ${chapter.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Violet,
                            )
                            if (chapter.subtitle.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Mist,
                                )
                            }
                        }
                    }

                    item(key = "levels_$chapterNumber") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            chapterLevels.forEach { level ->
                                val isUnlocked by progressRepository.isLevelUnlocked(level.id)
                                    .collectAsState(initial = level.id == "level_001")
                                val progress by progressRepository.getLevelProgress(level.id)
                                    .collectAsState(initial = LevelProgress())
                                val levelNum = level.id.removePrefix("level_").toIntOrNull() ?: 1

                                MiniBoardLevelTile(
                                    level = level,
                                    levelNumber = levelNum,
                                    isUnlocked = isUnlocked,
                                    stars = progress.stars,
                                    onClick = {
                                        if (isUnlocked) {
                                            soundManager.tap()
                                            onLevelClick(level.id)
                                        }
                                    },
                                    onLongClick = {
                                        if (isUnlocked && levelNum <= 61) {
                                            soundManager.tap()
                                            challengeForLevel = level
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            // Pad incomplete final chapters so rows stay aligned.
                            repeat(LEVELS_PER_CHAPTER - chapterLevels.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }

    // Challenge picker (doc: "Challenge Mode"): long-press a level tile.
    challengeForLevel?.let { level ->
        AlertDialog(
            onDismissRequest = { challengeForLevel = null },
            title = { Text("CHALLENGE", color = Snow) },
            text = {
                Column {
                    Text(
                        text = "Solve %02d with a restriction.".format(
                            level.id.removePrefix("level_").toIntOrNull() ?: 0,
                        ),
                        color = Mist,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Challenge.entries.forEach { challenge ->
                        TextButton(onClick = {
                            soundManager.tap()
                            challengeForLevel = null
                            PendingGame.level = null
                            PendingGame.challenge = challenge
                            onLevelClick(level.id)
                        }) {
                            Column {
                                Text(challenge.label, color = Mint)
                                Text(
                                    challenge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Mist,
                                )
                            }
                        }
                    }
                    TextButton(onClick = {
                        challengeForLevel = null
                    }) {
                        Text("CANCEL", color = Mist)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {},
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MiniBoardLevelTile(
    level: Level,
    levelNumber: Int,
    isUnlocked: Boolean,
    stars: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        !isUnlocked -> OutlineSoft.copy(alpha = 0.5f)
        stars > 0 -> Mint.copy(alpha = 0.65f)
        else -> Violet.copy(alpha = 0.85f)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(NightElevated, BoardSurface),
                    ),
                    shape = RoundedCornerShape(16.dp),
                )
                .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
                .combinedClickable(
                    enabled = isUnlocked,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            MiniBoardPreview(
                level = level,
                alpha = if (isUnlocked) 1f else 0.35f,
            )

            if (!isUnlocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = Mist,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "%02d".format(levelNumber),
            style = MaterialTheme.typography.labelLarge,
            color = if (isUnlocked) Snow else Mist,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = if (stars > 0) "★".repeat(stars) + "☆".repeat((3 - stars).coerceAtLeast(0)) else "",
            style = MaterialTheme.typography.labelMedium,
            color = Gold,
        )
    }
}

/** Tiny wall/ball/target layout preview so every level reads as a small world. */
@Composable
private fun MiniBoardPreview(
    level: Level,
    alpha: Float,
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize(0.86f)
            .graphicsLayer { this.alpha = alpha },
    ) {
        val rows = level.tiles.size.coerceAtLeast(1)
        val columns = level.tiles.maxOf { it.length }.coerceAtLeast(1)
        // Preview is always drawn square-ish inside its tile; scale to fit.
        val cell = size.width / columns.coerceAtLeast(rows)

        for ((rowIndex, row) in level.tiles.withIndex()) {
            for ((colIndex, char) in row.withIndex()) {
                val x = colIndex * cell + size.width / 2 - columns * cell / 2
                val y = rowIndex * cell + size.height / 2 - rows * cell / 2
                when (char) {
                    '#' -> drawRoundRect(
                        color = WallBase,
                        topLeft = Offset(x, y),
                        size = Size(cell * 0.92f, cell * 0.92f),
                        cornerRadius = CornerRadius(cell * 0.24f),
                    )
                    'O' -> drawCircle(
                        color = Color(0xFF07091A),
                        radius = cell * 0.34f,
                        center = Offset(x + cell / 2, y + cell / 2),
                    )
                    'R', 'B', 'G', 'Y', 'N' -> drawBallMini(x, y, cell, char)
                    'r', 'b', 'g', 'y', 'n' -> drawTargetMini(x, y, cell, char)
                    else -> Unit
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBallMini(
    x: Float,
    y: Float,
    cell: Float,
    char: Char,
) {
    val center = Offset(x + cell / 2, y + cell / 2)
    val color = ballColor(when (char) {
        'R' -> BallColor.RED
        'B' -> BallColor.BLUE
        'G' -> BallColor.GREEN
        'Y' -> BallColor.YELLOW
        else -> BallColor.NEUTRAL
    })
    drawCircle(color = color, radius = cell * 0.32f, center = center)
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = cell * 0.09f,
        center = Offset(center.x - cell * 0.1f, center.y - cell * 0.1f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTargetMini(
    x: Float,
    y: Float,
    cell: Float,
    char: Char,
) {
    val center = Offset(x + cell / 2, y + cell / 2)
    val color = ballColor(when (char) {
        'r' -> BallColor.RED
        'b' -> BallColor.BLUE
        'g' -> BallColor.GREEN
        'y' -> BallColor.YELLOW
        else -> BallColor.NEUTRAL
    })
    drawCircle(
        color = color,
        radius = cell * 0.30f,
        center = center,
        style = Stroke(width = cell * 0.09f),
    )
}
