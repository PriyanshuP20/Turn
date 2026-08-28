package com.littlebridge.turn.presentation.levels

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.LevelProgress
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.ui.theme.MapTheme
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.worldThemes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LEVELS_PER_CHAPTER = 5

// ═══════════════════════════════════════════════════════════════════
// DATA MODELS
// ═══════════════════════════════════════════════════════════════════

private data class NodeLayout(
    val level: Level,
    val levelNumber: Int,
    val worldIndex: Int,
    val indexInWorld: Int,
    val xRatio: Float,
    val y: Float,
)

private data class NodeState(val isUnlocked: Boolean, val stars: Int)

private enum class NodeVisualState { LOCKED, AVAILABLE, CURRENT, COMPLETED, PERFECT }

private data class LayoutResult(
    val nodes: List<NodeLayout>,
    val totalHeight: Float,
    val worldStartY: Map<Int, Float>,
)

// ═══════════════════════════════════════════════════════════════════
// MAIN SCREEN
// ═══════════════════════════════════════════════════════════════════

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

    val levels = remember(context, secretUnlocked) {
        levelRepository.getAllLevels().filter { it.id != "level_031" || secretUnlocked }
    }
    var challengeForLevel by remember { mutableStateOf<Level?>(null) }

    TurnBackground {
        Scaffold(containerColor = Color.Transparent) { padding ->
            WorldMap(
                levels = levels,
                progressRepository = progressRepository,
                onLevelClick = { levelId ->
                    soundManager.tap()
                    onLevelClick(levelId)
                },
                onLevelLongClick = { level ->
                    soundManager.tap()
                    challengeForLevel = level
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }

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
                    TextButton(onClick = { challengeForLevel = null }) {
                        Text("CANCEL", color = Mist)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {},
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD MAP
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WorldMap(
    levels: List<Level>,
    progressRepository: ProgressRepository,
    onLevelClick: (String) -> Unit,
    onLevelLongClick: (Level) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    // Pixels.
    val nodeRadiusPx = with(density) { MapTheme.nodeRadius.toPx() }
    val nodeSpacingPx = with(density) { MapTheme.nodeSpacing.toPx() }
    val pathAmplitudePx = with(density) { MapTheme.pathAmplitude.toPx() }
    val chapterHeaderPx = with(density) { MapTheme.chapterHeaderHeight.toPx() }
    val topPaddingPx = with(density) { MapTheme.topPadding.toPx() }
    val bottomPaddingPx = with(density) { MapTheme.bottomPadding.toPx() }
    val pathStrokePx = with(density) { MapTheme.pathStrokeWidth.toPx() }
    val pathGlowPx = with(density) { MapTheme.pathGlowWidth.toPx() }
    val starSizePx = with(density) { MapTheme.starSize.toPx() }
    val starSpacingPx = with(density) { MapTheme.starSpacing.toPx() }
    val touchTargetPx = with(density) { MapTheme.touchTargetSize.toPx() }
    val ringWidthPx = with(density) { MapTheme.nodeRingWidth.toPx() }

    // Layout.
    val layout = remember(levels.size) {
        val nodes = mutableListOf<NodeLayout>()
        val worldStartY = mutableMapOf<Int, Float>()
        var y = topPaddingPx + chapterHeaderPx
        levels.forEachIndexed { index, level ->
            val worldIndex = index / LEVELS_PER_CHAPTER
            val indexInWorld = index % LEVELS_PER_CHAPTER
            if (indexInWorld == 0) {
                if (worldIndex > 0) y += chapterHeaderPx
                worldStartY[worldIndex] = y - chapterHeaderPx
            }
            val phase = index * 0.85f + worldIndex * 0.4f
            val xRatio = sin(phase * PI / 3.2).toFloat() * 0.85f
            val levelNum = level.id.removePrefix("level_").toIntOrNull() ?: (index + 1)
            nodes.add(NodeLayout(level, levelNum, worldIndex, indexInWorld, xRatio, y))
            y += nodeSpacingPx
        }
        LayoutResult(nodes, y + bottomPaddingPx, worldStartY)
    }

    // Collect states.
    val statesMap = remember(levels) { mutableMapOf<String, NodeState>() }
    levels.forEach { level ->
        val progress by progressRepository.getLevelProgress(level.id)
            .collectAsState(initial = LevelProgress())
        val unlocked by progressRepository.isLevelUnlocked(level.id)
            .collectAsState(initial = level.id == "level_001")
        statesMap[level.id] = NodeState(isUnlocked = unlocked, stars = progress.stars)
    }
    val statesSnapshot = statesMap.toMap()

    // Current level (where Milo stands).
    val currentNode = remember(statesSnapshot) {
        layout.nodes.firstOrNull { node ->
            val state = statesSnapshot[node.level.id]
            state?.isUnlocked == true && state.stars == 0
        }
    }

    // Overall progress stats.
    val totalLevels = levels.size
    val completedCount = statesSnapshot.values.count { it.stars > 0 }
    val totalStars = statesSnapshot.values.sumOf { it.stars }
    val maxStars = totalLevels * 3

    // Per-world completion counts.
    val worldCompletion = remember(statesSnapshot) {
        layout.nodes.groupBy { it.worldIndex }.mapValues { (_, nodes) ->
            nodes.count { (statesSnapshot[it.level.id]?.stars ?: 0) > 0 }
        }
    }

    // Animations.
    val infiniteTransition = rememberInfiniteTransition(label = "map")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "breath",
    )
    val miloSwayPhase by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "miloSway",
    )
    val sparklePhase by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "sparkle",
    )

    // Auto-scroll to current level once DataStore values have loaded.
    // On first composition, all levels show default progress (0 stars),
    // so currentNode = level 1. When real DataStore data arrives,
    // currentNode changes to the actual current level and we scroll.
    // We track the last node we scrolled to so we only auto-scroll on
    // the initial data load, not on every progress change.
    val lastScrolledNodeId = remember { mutableStateOf<String?>(null) }
    LaunchedEffect(currentNode?.level?.id) {
        if (currentNode != null && currentNode.level.id != lastScrolledNodeId.value) {
            // Wait a frame for layout to settle after DataStore loads.
            kotlinx.coroutines.delay(100)
            val targetPx = (currentNode.y - nodeSpacingPx * 2.5f)
                .coerceIn(0f, layout.totalHeight)
            // Only auto-scroll if the user hasn't manually scrolled away
            // from the top (initial position).
            if (scrollState.value < nodeSpacingPx) {
                scrollState.animateScrollTo(targetPx.toInt())
            }
            lastScrolledNodeId.value = currentNode.level.id
        }
    }

    // Determine which world is currently visible for the sticky header.
    val scrollPx = scrollState.value
    val currentVisibleWorld = remember(scrollPx, layout.worldStartY) {
        var found: Int? = null
        layout.worldStartY.forEach { (worldIndex, startY) ->
            if (scrollPx >= startY) found = worldIndex
        }
        found
    }

    Box(modifier = modifier) {
        // ── Scrollable map content ──────────────────────────────────
        Box(modifier = Modifier.verticalScroll(scrollState)) {
            // ── Progress header (top of map) ────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$completedCount / $totalLevels LEVELS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MapTheme.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalStars ★  of  $maxStars",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp,
                    color = MapTheme.starFilled.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Progress bar.
                val progressFraction = if (totalLevels > 0) completedCount.toFloat() / totalLevels else 0f
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(4.dp),
                ) {
                    drawRoundRect(
                        color = MapTheme.nodeLocked,
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                    drawRoundRect(
                        color = MapTheme.nodeCompleted,
                        cornerRadius = CornerRadius(size.height / 2f),
                        size = Size(size.width * progressFraction, size.height),
                    )
                }
            }

            // ── World headers + per-world progress ─────────────────
            layout.worldStartY.forEach { (worldIndex, startY) ->
                val world = worldThemes.getOrElse(worldIndex) { worldThemes.last() }
                val headerDp = with(density) { startY.toDp() }
                val completed = worldCompletion[worldIndex] ?: 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = headerDp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "WORLD %02d".format(world.number),
                        fontSize = MapTheme.worldNumberSize,
                        fontWeight = MapTheme.worldNumberWeight,
                        letterSpacing = MapTheme.worldNumberLetterSpacing,
                        color = MapTheme.textWorldNumber,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = world.name,
                        fontSize = MapTheme.worldTitleSize,
                        fontWeight = MapTheme.worldTitleWeight,
                        letterSpacing = MapTheme.worldTitleLetterSpacing,
                        color = MapTheme.textPrimary.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$completed/$LEVELS_PER_CHAPTER  ·  ${completed * 3}★",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.5.sp,
                        color = if (completed == LEVELS_PER_CHAPTER) MapTheme.nodeCompleted else MapTheme.textMuted,
                    )
                }
            }

            // ── Canvas: zones, path, nodes, Milo, stars ────────────
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { layout.totalHeight.toDp() })
                .pointerInput(layout.nodes.size) {
                    detectTapGestures(
                        onTap = { offset ->
                            val cx = size.width / 2f
                            val hitR = maxOf(touchTargetPx, nodeRadiusPx * 1.5f)
                            val hit = layout.nodes.firstOrNull { node ->
                                val nx = cx + node.xRatio * pathAmplitudePx
                                val dx = offset.x - nx
                                val dy = offset.y - node.y
                                dx * dx + dy * dy <= hitR * hitR
                            }
                            if (hit != null && statesSnapshot[hit.level.id]?.isUnlocked == true) {
                                onLevelClick(hit.level.id)
                            }
                        },
                        onLongPress = { offset ->
                            val cx = size.width / 2f
                            val hitR = maxOf(touchTargetPx, nodeRadiusPx * 1.5f)
                            val hit = layout.nodes.firstOrNull { node ->
                                val nx = cx + node.xRatio * pathAmplitudePx
                                val dx = offset.x - nx
                                val dy = offset.y - node.y
                                dx * dx + dy * dy <= hitR * hitR
                            }
                            if (hit != null && statesSnapshot[hit.level.id]?.isUnlocked == true) {
                                onLevelLongClick(hit.level)
                            }
                        },
                    )
                },
        ) {
            val canvasWidth = size.width
            val cx = canvasWidth / 2f

            // World zone backgrounds.
            layout.worldStartY.forEach { (worldIndex, startY) ->
                val world = worldThemes.getOrElse(worldIndex) { worldThemes.last() }
                val endY = layout.worldStartY[worldIndex + 1] ?: layout.totalHeight
                drawWorldZone(cx, canvasWidth, startY, endY, world.ambientTint)
            }

            // Winding path.
            drawWindingPath(cx, layout.nodes, pathAmplitudePx, pathStrokePx, pathGlowPx, statesSnapshot)

            // Nodes.
            layout.nodes.forEach { node ->
                val x = cx + node.xRatio * pathAmplitudePx
                val state = statesSnapshot[node.level.id]
                val isUnlocked = state?.isUnlocked ?: false
                val stars = state?.stars ?: 0
                val isCurrent = currentNode?.level?.id == node.level.id
                val visualState = when {
                    !isUnlocked -> NodeVisualState.LOCKED
                    stars == 3 -> NodeVisualState.PERFECT
                    stars > 0 -> NodeVisualState.COMPLETED
                    isCurrent -> NodeVisualState.CURRENT
                    else -> NodeVisualState.AVAILABLE
                }
                val breathScale = if (isCurrent) {
                    1f + 0.03f * sin(breathPhase * PI.toFloat() * 2)
                } else 1f
                drawNode(
                    center = Offset(x, node.y),
                    radius = nodeRadiusPx * breathScale,
                    ringWidth = ringWidthPx,
                    state = visualState,
                    isCurrent = isCurrent,
                    breathPhase = breathPhase,
                )
                if (stars > 0) {
                    drawStars(
                        center = Offset(x, node.y + nodeRadiusPx + starSizePx * 1.8f),
                        count = stars,
                        size = starSizePx,
                        spacing = starSpacingPx,
                    )
                }
            }

            // Milo standing at the current level node.
            if (currentNode != null) {
                val miloX = cx + currentNode.xRatio * pathAmplitudePx
                val miloY = currentNode.y - nodeRadiusPx * 2.8f
                drawMapMilo(
                    center = Offset(miloX, miloY),
                    size = nodeRadiusPx * 1.6f,
                    swayPhase = miloSwayPhase,
                    breathPhase = breathPhase,
                )
            }
        }

        // ── Level number text overlays ─────────────────────────────
        layout.nodes.forEach { node ->
            val state = statesSnapshot[node.level.id]
            val isUnlocked = state?.isUnlocked ?: false
            val yDp = with(density) { node.y.toDp() }
            val shiftPx = node.xRatio * pathAmplitudePx
            Text(
                text = "%02d".format(node.levelNumber),
                fontSize = MapTheme.levelNumberSize,
                fontWeight = MapTheme.levelNumberWeight,
                color = if (isUnlocked) MapTheme.textPrimary else MapTheme.textMuted.copy(alpha = 0.4f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = yDp - 12.dp)
                    .graphicsLayer { translationX = shiftPx },
            )
        }
        } // end scrollable Box

        // ── Sticky world header ─────────────────────────────────────
        // Overlays at the top of the screen, showing the current world
        // name while its levels are visible. Fades out when near the
        // top (progress header) or bottom of the map.
        if (currentVisibleWorld != null && scrollPx > chapterHeaderPx * 0.5f) {
            val world = worldThemes.getOrElse(currentVisibleWorld) { worldThemes.last() }
            val completed = worldCompletion[currentVisibleWorld] ?: 0
            // Fade: fully visible after 1 chapter header, fades at edges.
            val fade = (scrollPx / chapterHeaderPx).coerceIn(0f, 1f)
            StickyWorldHeader(
                worldNumber = world.number,
                worldName = world.name,
                completed = completed,
                total = LEVELS_PER_CHAPTER,
                alpha = fade,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun StickyWorldHeader(
    worldNumber: Int,
    worldName: String,
    completed: Int,
    total: Int,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MapTheme.bgTop.copy(alpha = 0.95f),
                        MapTheme.bgMid.copy(alpha = 0.7f),
                        Color.Transparent,
                    ),
                ),
            )
            .padding(top = 8.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "WORLD %02d".format(worldNumber),
                fontSize = MapTheme.worldNumberSize,
                fontWeight = MapTheme.worldNumberWeight,
                letterSpacing = MapTheme.worldNumberLetterSpacing,
                color = MapTheme.textWorldNumber,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = worldName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = MapTheme.worldTitleLetterSpacing,
                color = MapTheme.textPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$completed/$total  ·  ${completed * 3}★",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                color = if (completed == total) MapTheme.nodeCompleted else MapTheme.textMuted,
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// DRAWING — World zones, path, nodes, stars
// ═══════════════════════════════════════════════════════════════════

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWorldZone(
    cx: Float, canvasWidth: Float, topY: Float, bottomY: Float, tint: Color,
) {
    val h = bottomY - topY
    if (h <= 0) return
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = 0.0f),
                tint.copy(alpha = 0.12f),
                tint.copy(alpha = 0.08f),
                tint.copy(alpha = 0.0f),
            ),
            startY = topY, endY = bottomY,
        ),
        topLeft = Offset(0f, topY),
        size = Size(canvasWidth, h),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWindingPath(
    cx: Float, nodes: List<NodeLayout>, pathAmplitudePx: Float,
    pathStrokePx: Float, pathGlowPx: Float,
    states: Map<String, NodeState>,
) {
    if (nodes.size < 2) return
    val path = Path()
    for (i in nodes.indices) {
        val node = nodes[i]
        val x = cx + node.xRatio * pathAmplitudePx
        if (i == 0) {
            path.moveTo(x, node.y)
        } else {
            val prev = nodes[i - 1]
            val prevX = cx + prev.xRatio * pathAmplitudePx
            val midY = (prev.y + node.y) / 2f
            path.cubicTo(prevX, midY, x, midY, x, node.y)
        }
    }
    drawPath(path, MapTheme.pathGlow.copy(alpha = 0.15f), style = Stroke(width = pathGlowPx))
    drawPath(path, MapTheme.pathBase, style = Stroke(width = pathStrokePx))
    // Completed segments.
    val completedPath = Path()
    var started = false
    for (i in nodes.indices) {
        val node = nodes[i]
        val isCompleted = (states[node.level.id]?.stars ?: 0) > 0
        val x = cx + node.xRatio * pathAmplitudePx
        if (isCompleted) {
            if (!started) { completedPath.moveTo(x, node.y); started = true }
            else {
                val prev = nodes[i - 1]
                val prevX = cx + prev.xRatio * pathAmplitudePx
                val midY = (prev.y + node.y) / 2f
                completedPath.cubicTo(prevX, midY, x, midY, x, node.y)
            }
        } else started = false
    }
    drawPath(completedPath, MapTheme.pathCompleted.copy(alpha = 0.5f), style = Stroke(width = pathStrokePx))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNode(
    center: Offset, radius: Float, ringWidth: Float,
    state: NodeVisualState, isCurrent: Boolean,
    breathPhase: Float, sparklePhase: Float = 0f,
) {
    val (mainColor, deepColor) = when (state) {
        NodeVisualState.LOCKED -> MapTheme.nodeLocked to MapTheme.nodeLockedRing
        NodeVisualState.AVAILABLE -> MapTheme.nodeAvailable to MapTheme.nodeAvailableDeep
        NodeVisualState.CURRENT -> MapTheme.nodeCurrent to MapTheme.nodeCurrentDeep
        NodeVisualState.COMPLETED -> MapTheme.nodeCompleted to MapTheme.nodeCompletedDeep
        NodeVisualState.PERFECT -> MapTheme.nodePerfect to MapTheme.nodePerfectDeep
    }
    val alpha = if (state == NodeVisualState.LOCKED) 0.5f else 1f

    if (isCurrent) {
        val pulse = 0.5f + 0.5f * sin(breathPhase * PI.toFloat() * 2)
        drawCircle(mainColor.copy(alpha = 0.08f + 0.06f * pulse), radius * (1.5f + 0.15f * pulse), center)
    }
    drawCircle(Color.Black.copy(alpha = 0.25f), radius * 1.02f,
        Offset(center.x + radius * 0.05f, center.y + radius * 0.08f))
    drawCircle(deepColor.copy(alpha = alpha * 0.8f), radius, center)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(mainColor.copy(alpha = alpha), deepColor.copy(alpha = alpha * 0.7f)),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.4f,
        ),
        radius - ringWidth, center,
    )
    drawCircle(
        Color.White.copy(alpha = if (state == NodeVisualState.LOCKED) 0.05f else 0.15f),
        radius * 0.25f,
        Offset(center.x - radius * 0.32f, center.y - radius * 0.32f),
    )
    if (state == NodeVisualState.LOCKED) {
        val lockR = radius * 0.28f
        val lockY = center.y + radius * 0.05f
        drawCircle(MapTheme.textMuted.copy(alpha = 0.5f), lockR * 0.7f,
            Offset(center.x, lockY - lockR * 0.5f), style = Stroke(width = radius * 0.06f))
        drawRoundRect(MapTheme.textMuted.copy(alpha = 0.5f),
            Offset(center.x - lockR, lockY), Size(lockR * 2, lockR * 1.4f),
            CornerRadius(lockR * 0.3f))
    }
    if (state == NodeVisualState.COMPLETED || state == NodeVisualState.PERFECT) {
        val checkR = radius * 0.35f
        val checkColor = Color.White.copy(alpha = 0.7f)
        val sw = radius * 0.08f
        val cx2 = center.x + radius * 0.35f
        val cy2 = center.y - radius * 0.35f
        drawLine(checkColor, Offset(cx2 - checkR * 0.4f, cy2), Offset(cx2 - checkR * 0.1f, cy2 + checkR * 0.3f), sw)
        drawLine(checkColor, Offset(cx2 - checkR * 0.1f, cy2 + checkR * 0.3f), Offset(cx2 + checkR * 0.5f, cy2 - checkR * 0.3f), sw)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStars(
    center: Offset, count: Int, size: Float, spacing: Float,
) {
    for (i in 0 until 3) {
        drawStar(
            Offset(center.x + (i - 1) * spacing, center.y),
            size,
            if (i < count) MapTheme.starFilled else MapTheme.starEmpty,
            i < count,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset, radius: Float, color: Color, filled: Boolean,
) {
    val path = Path()
    // Deeper inner radius for a sharper, more elegant star shape.
    val innerR = radius * 0.38f
    for (i in 0 until 10) {
        val angle = (i * PI / 5 - PI / 2).toFloat()
        val r = if (i % 2 == 0) radius else innerR
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (filled) {
        // Soft outer glow.
        drawPath(path, color.copy(alpha = 0.2f), style = Stroke(width = radius * 0.5f))
        // Filled body with gradient.
        drawPath(
            path,
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = 1f),
                    color.copy(alpha = 0.7f),
                ),
                center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                radius = radius * 1.2f,
            ),
        )
        // Specular highlight.
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = radius * 0.15f,
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
        )
    } else {
        // Empty star: thin outline only.
        drawPath(path, color, style = Stroke(width = radius * 0.12f))
    }
}

// ═══════════════════════════════════════════════════════════════════
// MILO — Companion character on the map
// Stands at the current level, sways gently, blinks occasionally.
// ═══════════════════════════════════════════════════════════════════

private val miloBody = Color(0xFF7C6CFF)
private val miloBodyDeep = Color(0xFF5B4BD4)
private val miloRibbon = Color(0xFF48E0A4)
private val miloPupil = Color(0xFF141830)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMapMilo(
    center: Offset,
    size: Float,
    swayPhase: Float,
    breathPhase: Float,
) {
    val cx = center.x
    val cy = center.y
    val radius = size * 0.5f
    val breath = 1f + 0.02f * sin(breathPhase * PI.toFloat() * 2)
    val sway = sin(swayPhase * PI.toFloat() * 2).toFloat() * 0.15f

    // Contact shadow.
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(cx - radius * 0.9f, cy + radius * 0.7f),
        size = Size(radius * 1.8f, radius * 0.5f),
    )

    // Ribbon trailing in the wind.
    val ribbonLen = radius * 1.2f
    val ribbonDir = Offset(0.3f + sway, 0.9f)
    val perp = Offset(-ribbonDir.y, ribbonDir.x)
    val ribbonBase = Offset(cx, cy - radius * 0.7f)
    val ribbonEnd = ribbonBase + ribbonDir * ribbonLen
    val ribbonMid = ribbonBase + ribbonDir * (ribbonLen * 0.5f) + perp * (radius * 0.15f * sway * 3f)
    val ribbonPath = Path().apply {
        moveTo(ribbonBase.x, ribbonBase.y)
        quadraticBezierTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
    }
    drawPath(ribbonPath, miloRibbon, style = Stroke(width = radius * 0.18f, cap = StrokeCap.Round))

    // Body — soft oval with radial gradient.
    val bodyTop = Offset(cx - radius * 1.05f, cy - radius * 0.9f * breath)
    val bodySize = Size(radius * 2.1f, radius * 1.9f * breath)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(miloBody.copy(alpha = 0.9f), miloBody, miloBodyDeep),
            center = Offset(cx - radius * 0.3f, cy - radius * 0.4f),
            radius = radius * 1.6f,
        ),
        topLeft = bodyTop,
        size = bodySize,
    )

    // One large eye — the signature Milo feature.
    val eyeCenter = Offset(cx + sway * radius * 0.1f, cy - radius * 0.1f)
    val eyeRadius = radius * 0.5f
    // Occasional blink (every ~3s, brief).
    val blinkCycle = (swayPhase * 3f) % 1f
    if (blinkCycle > 0.92f) {
        // Blinking — closed eye line.
        drawLine(
            miloPupil,
            Offset(eyeCenter.x - eyeRadius * 0.6f, eyeCenter.y),
            Offset(eyeCenter.x + eyeRadius * 0.6f, eyeCenter.y),
            strokeWidth = radius * 0.08f, cap = StrokeCap.Round,
        )
    } else {
        // Open eye with pupil.
        drawCircle(Snow, eyeRadius, eyeCenter)
        drawCircle(miloPupil, eyeRadius * 0.5f, eyeCenter)
        // Specular highlight on eye.
        drawCircle(
            Snow.copy(alpha = 0.9f), eyeRadius * 0.14f,
            Offset(eyeCenter.x - eyeRadius * 0.16f, eyeCenter.y - eyeRadius * 0.18f),
        )
    }

    // Specular highlight on body.
    drawCircle(
        Snow.copy(alpha = 0.4f), radius * 0.12f,
        Offset(cx - radius * 0.4f, cy - radius * 0.5f),
    )
}
