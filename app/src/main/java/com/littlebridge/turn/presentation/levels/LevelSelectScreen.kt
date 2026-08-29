@file:OptIn(ExperimentalFoundationApi::class)

package com.littlebridge.turn.presentation.levels

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.secret.SecretRepository
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.MapTheme
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium world map (doc: "premium atmospheric puzzle-game world map").
 *
 * Architecture (doc §38 "Data-Driven UI"):
 *  - [LevelSelectViewModel] owns all state; the screen renders one
 *    immutable [MapUiState] snapshot and never touches repositories.
 *  - A [LazyColumn] with one section per world means only visible worlds
 *    are composed and drawn — 60+ levels scroll without hitching.
 *  - Each level is a real composable button (press feedback, haptics,
 *    accessibility) laid over a static path [Canvas].
 *  - Ambient motion (node pulse, Milo sway) lives only in the section
 *    holding the current level; every other section is perfectly still.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LevelSelectScreen(
    onLevelClick: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: LevelSelectViewModel =
        viewModel(
            factory =
                LevelSelectViewModelFactory(
                    LevelRepository(LocalContext.current),
                    ProgressRepository(LocalContext.current),
                    SecretRepository(LocalContext.current),
                ),
        ),
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val hapticsManager = remember { context.turnApp.hapticsManager }
    val adsManager = remember { context.turnApp.adsManager }
    val reducedMotion = LocalReducedMotion.current

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var challengeNode by remember { mutableStateOf<MapNode?>(null) }
    var skipNode by remember { mutableStateOf<MapNode?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    // ── Entry animation ─────────────────────────────────────────────
    val entry = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (reducedMotion) {
            entry.snapTo(1f)
        } else {
            entry.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
    }

    // ── Auto-scroll to the current world once, after data loads ─────
    val autoScrolled = remember { mutableStateOf(false) }
    LaunchedEffect(state.isLoading, state.currentWorldIndex) {
        if (!state.isLoading && !autoScrolled.value) {
            autoScrolled.value = true
            if (state.currentWorldIndex > 0) {
                // Item 0 = summary; each world contributes header + map.
                listState.animateScrollToItem(1 + state.currentWorldIndex * 2)
            }
        }
    }

    LaunchedEffect(toast) {
        toast?.let { message ->
            android.widget.Toast
                .makeText(context, message, android.widget.Toast.LENGTH_SHORT)
                .show()
            toast = null
        }
    }

    fun playLevel(node: MapNode) {
        soundManager.tap()
        hapticsManager.grab()
        onLevelClick(node.level.id)
    }

    fun onNodeTap(node: MapNode) {
        val nodeState = state.nodeState(node.level.id)
        when {
            nodeState.isUnlocked -> playLevel(node)
            state.skipTokens > 0 -> {
                soundManager.toggle()
                skipNode = node
            }
            else -> {
                soundManager.tap()
                hapticsManager.fail()
                toast = context.getString(R.string.toast_level_locked, node.levelNumber - 1)
            }
        }
    }

    TurnBackground {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
            ) {
                MapTopBar(
                    totalStars = state.totalStars,
                    onBack = {
                        soundManager.back()
                        onBackClick()
                    },
                    modifier =
                        Modifier.graphicsLayer {
                            alpha = entry.value
                            translationY = (1f - entry.value) * -12f
                        },
                )

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 0.4f + 0.6f * entry.value },
                ) {
                    item(key = "summary") {
                        SummaryCard(
                            state = state,
                            modifier =
                                Modifier
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                                    .graphicsLayer {
                                        alpha = entry.value
                                        translationY = (1f - entry.value) * 14f
                                    },
                        )
                    }

                    state.sections.forEachIndexed { index, section ->
                        stickyHeader(key = "header_$index") {
                            WorldHeader(
                                section = section,
                                isCurrentWorld = index == state.currentWorldIndex,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                colors =
                                                    listOf(
                                                        MapTheme.bgMid.copy(alpha = 0.95f),
                                                        MapTheme.bgMid.copy(alpha = 0.75f),
                                                        Color.Transparent,
                                                    ),
                                            ),
                                        ).padding(top = 18.dp, bottom = 10.dp),
                            )
                        }
                        item(key = "map_$index") {
                            WorldMapSection(
                                section = section,
                                state = state,
                                reducedMotion = reducedMotion,
                                onNodeTap = ::onNodeTap,
                                onNodeLongPress = { node ->
                                    if (state.nodeState(node.level.id).isUnlocked) {
                                        soundManager.toggle()
                                        challengeNode = node
                                    }
                                },
                            )
                        }
                    }
                }

                if (adsManager.canShow(AdPlacement.LEVEL_SELECT_BOTTOM)) {
                    AdsBanner(placement = AdPlacement.LEVEL_SELECT_BOTTOM)
                }
            }
        }
    }

    challengeNode?.let { node ->
        ChallengeDialog(
            levelNumber = node.levelNumber,
            onDismiss = { challengeNode = null },
            onChallenge = { challenge ->
                challengeNode = null
                soundManager.tap()
                PendingGame.level = null
                PendingGame.challenge = challenge
                onLevelClick(node.level.id)
            },
        )
    }

    skipNode?.let { node ->
        SkipTokenDialog(
            levelNumber = node.levelNumber,
            tokensLeft = state.skipTokens,
            onUse = {
                skipNode = null
                viewModel.skipLevel(node.level.id) { success ->
                    if (success) {
                        soundManager.win()
                        hapticsManager.success()
                        toast = context.getString(R.string.toast_level_unlocked, node.levelNumber)
                    } else {
                        hapticsManager.fail()
                        toast = context.getString(R.string.toast_no_tokens)
                    }
                }
            },
            onDismiss = { skipNode = null },
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// TOP BAR
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun MapTopBar(
    totalStars: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Back button.
        Surface(
            shape = CircleShape,
            color = NightElevated.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
            modifier =
                Modifier
                    .size(42.dp)
                    .pressScale(interaction, pressedScale = 0.9f),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onBack,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    drawPath(
                        path =
                            Path().apply {
                                moveTo(w * 0.62f, h * 0.14f)
                                lineTo(w * 0.26f, h * 0.5f)
                                lineTo(w * 0.62f, h * 0.86f)
                            },
                        color = MapTheme.textPrimary,
                        style =
                            Stroke(
                                width = w * 0.14f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.level_select_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = MapTheme.textPrimary,
            )
            Text(
                text = stringResource(R.string.level_select_subtitle),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
                color = MapTheme.textMuted,
            )
        }

        // Star chip.
        Surface(
            shape = RoundedCornerShape(50),
            color = NightElevated.copy(alpha = 0.72f),
            border =
                androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MapTheme.starFilled.copy(alpha = 0.35f),
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.star_filled),
                    fontSize = 13.sp,
                    color = MapTheme.starFilled,
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "$totalStars",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = MapTheme.textPrimary,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// SUMMARY CARD
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SummaryCard(
    state: MapUiState,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = NightElevated.copy(alpha = 0.72f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.campaign_label),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = MapTheme.textMuted,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.campaign_progress_levels, state.completedLevels, state.totalLevels),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MapTheme.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Progress bar.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(0.92f)
                            .height(6.dp)
                            .background(MapTheme.nodeLocked, RoundedCornerShape(50)),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(state.campaignProgress.coerceIn(0.02f, 1f))
                                .height(6.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MapTheme.nodeAvailable, MapTheme.nodeCompleted),
                                    ),
                                    RoundedCornerShape(50),
                                ),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.star_filled) + " ${state.totalStars}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MapTheme.starFilled,
                )
                Text(
                    text = stringResource(R.string.stars_of_max, state.maxStars),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MapTheme.textMuted,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD HEADER (sticky)
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WorldHeader(
    section: WorldSection,
    isCurrentWorld: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = section.theme.accent.copy(alpha = if (section.isComplete) 0.22f else 0.12f),
            border =
                androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (section.isComplete) {
                        MapTheme.nodeCompleted.copy(alpha = 0.6f)
                    } else {
                        section.theme.accent.copy(alpha = 0.45f)
                    },
                ),
        ) {
            Text(
                text =
                    if (section.isComplete) {
                        stringResource(R.string.world_header_complete, section.theme.number)
                    } else {
                        stringResource(R.string.world_header, section.theme.number)
                    },
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp,
                color =
                    if (section.isComplete) {
                        MapTheme.nodeCompleted
                    } else {
                        section.theme.accent.copy(alpha = 0.95f)
                    },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = section.theme.name,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            color = MapTheme.textPrimary.copy(alpha = if (isCurrentWorld) 1f else 0.8f),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = section.theme.subtitle,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
            color = MapTheme.textMuted.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(7.dp))
        // Per-level progress dots.
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            repeat(section.levelCount) { i ->
                val done = i < section.completedCount
                Box(
                    modifier =
                        Modifier
                            .size(7.dp)
                            .background(
                                color =
                                    if (done) {
                                        MapTheme.nodeCompleted
                                    } else {
                                        MapTheme.textMuted.copy(alpha = 0.25f)
                                    },
                                shape = CircleShape,
                            ).let {
                                if (done) {
                                    it.border(1.dp, MapTheme.nodeCompleted.copy(alpha = 0.4f), CircleShape)
                                } else {
                                    it
                                }
                            },
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD MAP SECTION — path canvas + node buttons + Milo
// ═══════════════════════════════════════════════════════════════════

private val MILO_HEADROOM = 64.dp
private val NODE_TOUCH = 56.dp
private val NODE_BOX_HEIGHT = 78.dp // touch target + star row below

@Composable
private fun WorldMapSection(
    section: WorldSection,
    state: MapUiState,
    reducedMotion: Boolean,
    onNodeTap: (MapNode) -> Unit,
    onNodeLongPress: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nodeSpacing = MapTheme.nodeSpacing
    val amplitude = MapTheme.pathAmplitude
    val canvasHeight = MILO_HEADROOM + nodeSpacing * section.levelCount + 20.dp
    val containsCurrent = section.index == state.currentWorldIndex

    // Ambient motion exists ONLY where the current level lives. The
    // animated values are passed as State and read during the draw
    // phase, so ambient breathing never triggers recomposition. The
    // transition is also torn down while the app is not RESUMED
    // (perf task 1.5b) — no frame requests in the background.
    val transition =
        rememberAmbientTransition(
            enabled = containsCurrent && !reducedMotion,
            label = "mapSection",
        )
    val breathState =
        transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
            label = "breath",
        )
    val swayState =
        transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
            label = "sway",
        )

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .height(canvasHeight),
    ) {
        val halfWidth = maxWidth / 2

        // ── Static path + zone glow ─────────────────────────────────
        Canvas(
            modifier =
                Modifier
                    .matchParentSize()
                    .alpha(0.9f),
        ) {
            val densityPx = MILO_HEADROOM.toPx()
            val spacingPx = nodeSpacing.toPx()
            val amplitudePx = amplitude.toPx()
            val cx = size.width / 2f

            // Ambient zone tint.
            drawRect(
                brush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                section.theme.ambientTint.copy(alpha = 0f),
                                section.theme.ambientTint.copy(alpha = 0.14f),
                                section.theme.ambientTint.copy(alpha = 0.10f),
                                section.theme.ambientTint.copy(alpha = 0f),
                            ),
                    ),
            )

            val points =
                section.nodes.map { node ->
                    Offset(
                        cx + node.xRatio * amplitudePx,
                        densityPx + spacingPx / 2f + node.indexInWorld * spacingPx,
                    )
                }
            drawWindingPath(points)
        }

        // ── Nodes ───────────────────────────────────────────────────
        section.nodes.forEach { node ->
            val nodeState = state.nodeState(node.level.id)
            val isCurrent = state.currentNodeId == node.level.id
            val x = halfWidth + amplitude * node.xRatio - NODE_TOUCH / 2
            val y =
                MILO_HEADROOM + nodeSpacing * node.indexInWorld + nodeSpacing / 2 -
                    NODE_TOUCH / 2

            MapNodeButton(
                node = node,
                nodeState = nodeState,
                isCurrent = isCurrent,
                breathPhase = breathState,
                onUnlockedTap = onNodeTap,
                onLockedTap = onNodeTap,
                onLongPress = onNodeLongPress,
                modifier = Modifier.offset(x = x, y = y),
            )
        }

        // ── Milo stands at the current level ────────────────────────
        if (containsCurrent) {
            val currentNode =
                section.nodes.firstOrNull {
                    it.level.id == state.currentNodeId
                }
            if (currentNode != null) {
                val miloX = halfWidth + amplitude * currentNode.xRatio - 26.dp
                val miloY =
                    MILO_HEADROOM + nodeSpacing * currentNode.indexInWorld +
                        nodeSpacing / 2 - NODE_TOUCH / 2 - 40.dp
                MapMilo(
                    swayPhase = swayState,
                    breathPhase = breathState,
                    modifier =
                        Modifier
                            .offset(x = miloX, y = miloY)
                            .size(width = 52.dp, height = 46.dp),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// NODE BUTTON
// ═══════════════════════════════════════════════════════════════════

private enum class NodeVisualState { LOCKED, AVAILABLE, CURRENT, COMPLETED, PERFECT }

@Composable
private fun MapNodeButton(
    node: MapNode,
    nodeState: MapNodeState,
    isCurrent: Boolean,
    breathPhase: State<Float>?,
    onUnlockedTap: (MapNode) -> Unit,
    onLockedTap: (MapNode) -> Unit,
    onLongPress: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val visualState =
        when {
            !nodeState.isUnlocked -> NodeVisualState.LOCKED
            nodeState.isPerfect -> NodeVisualState.PERFECT
            nodeState.isCompleted -> NodeVisualState.COMPLETED
            isCurrent -> NodeVisualState.CURRENT
            else -> NodeVisualState.AVAILABLE
        }

    // Shake feedback when tapping a locked level.
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger == 0) return@LaunchedEffect
        shakeX.animateTo(
            0f,
            keyframes {
                durationMillis = 320
                0f at 0
                -7f at 60
                7f at 120
                -5f at 180
                5f at 240
                0f at 320
            },
        )
    }

    val breath = breathPhase
    Column(
        modifier =
            modifier
                .width(NODE_TOUCH)
                .graphicsLayer {
                    translationX = shakeX.value
                    // Deferred read: ambient pulse never recomposes the node.
                    val pulse =
                        if (isCurrent && breath != null) {
                            1f + 0.035f * sin(breath.value * PI.toFloat() * 2)
                        } else {
                            1f
                        }
                    scaleX = pulse
                    scaleY = pulse
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(NODE_TOUCH)
                    .pressScale(interaction, pressedScale = 0.88f)
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = {
                            if (nodeState.isUnlocked) {
                                onUnlockedTap(node)
                            } else {
                                shakeTrigger++
                                onLockedTap(node)
                            }
                        },
                        onLongClick = { onLongPress(node) },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawMapNode(
                    radius = size.minDimension / 2f - 2.dp.toPx(),
                    state = visualState,
                )
            }
            Text(
                text = "%02d".format(node.levelNumber),
                fontSize = MapTheme.levelNumberSize,
                fontWeight = MapTheme.levelNumberWeight,
                color =
                    if (visualState == NodeVisualState.LOCKED) {
                        MapTheme.textMuted.copy(alpha = 0.55f)
                    } else {
                        MapTheme.textPrimary
                    },
                modifier = Modifier.alpha(if (visualState == NodeVisualState.LOCKED) 0.5f else 1f),
            )
        }

        // Stars under completed nodes.
        if (nodeState.isCompleted) {
            Canvas(
                modifier =
                    Modifier
                        .size(width = 52.dp, height = 14.dp)
                        .padding(top = 1.dp),
            ) {
                drawStarsRow(nodeState.stars, starRadius = size.height * 0.46f)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// DRAWING — path, node, stars
// ═══════════════════════════════════════════════════════════════════

private fun DrawScope.drawWindingPath(points: List<Offset>) {
    if (points.size < 2) return
    val path = Path()
    points.forEachIndexed { i, p ->
        if (i == 0) {
            path.moveTo(p.x, p.y)
        } else {
            val prev = points[i - 1]
            val midY = (prev.y + p.y) / 2f
            path.cubicTo(prev.x, midY, p.x, midY, p.x, p.y)
        }
    }
    drawPath(path, MapTheme.pathGlow.copy(alpha = 0.15f), style = Stroke(width = 8.dp.toPx()))
    drawPath(path, MapTheme.pathBase, style = Stroke(width = 3.dp.toPx()))
}

private fun DrawScope.drawMapNode(
    radius: Float,
    state: NodeVisualState,
) {
    val (mainColor, deepColor) =
        when (state) {
            NodeVisualState.LOCKED -> MapTheme.nodeLocked to MapTheme.nodeLockedRing
            NodeVisualState.AVAILABLE -> MapTheme.nodeAvailable to MapTheme.nodeAvailableDeep
            NodeVisualState.CURRENT -> MapTheme.nodeCurrent to MapTheme.nodeCurrentDeep
            NodeVisualState.COMPLETED -> MapTheme.nodeCompleted to MapTheme.nodeCompletedDeep
            NodeVisualState.PERFECT -> MapTheme.nodePerfect to MapTheme.nodePerfectDeep
        }
    val alpha = if (state == NodeVisualState.LOCKED) 0.55f else 1f
    val c = center

    if (state == NodeVisualState.CURRENT) {
        drawCircle(mainColor.copy(alpha = 0.10f), radius * 1.45f, c)
    }
    // Contact shadow.
    drawCircle(Color.Black.copy(alpha = 0.3f), radius * 1.01f, c + Offset(radius * 0.04f, radius * 0.07f))
    // Base + gradient face.
    drawCircle(deepColor.copy(alpha = alpha * 0.85f), radius, c)
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(mainColor.copy(alpha = alpha), deepColor.copy(alpha = alpha * 0.7f)),
                center = c - Offset(radius * 0.3f, radius * 0.3f),
                radius = radius * 1.4f,
            ),
        radius = radius - 2.dp.toPx(),
        center = c,
    )
    // Specular highlight.
    drawCircle(
        Color.White.copy(alpha = if (state == NodeVisualState.LOCKED) 0.05f else 0.16f),
        radius * 0.22f,
        c - Offset(radius * 0.32f, radius * 0.32f),
    )

    when (state) {
        NodeVisualState.LOCKED -> {
            val lockR = radius * 0.26f
            val lockY = c.y + radius * 0.06f
            drawCircle(
                MapTheme.textMuted.copy(alpha = 0.6f),
                lockR * 0.62f,
                Offset(c.x, lockY - lockR * 0.45f),
                style = Stroke(width = radius * 0.07f),
            )
            drawRoundRect(
                MapTheme.textMuted.copy(alpha = 0.6f),
                Offset(c.x - lockR, lockY),
                Size(lockR * 2, lockR * 1.35f),
                CornerRadius(lockR * 0.3f),
            )
        }
        NodeVisualState.COMPLETED, NodeVisualState.PERFECT -> {
            val checkR = radius * 0.38f
            val sw = radius * 0.09f
            val checkColor = Color.White.copy(alpha = 0.75f)
            drawLine(
                checkColor,
                Offset(c.x - checkR * 0.55f, c.y + checkR * 0.02f),
                Offset(c.x - checkR * 0.12f, c.y + checkR * 0.42f),
                sw,
                StrokeCap.Round,
            )
            drawLine(
                checkColor,
                Offset(c.x - checkR * 0.12f, c.y + checkR * 0.42f),
                Offset(c.x + checkR * 0.58f, c.y - checkR * 0.32f),
                sw,
                StrokeCap.Round,
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawStarsRow(
    stars: Int,
    starRadius: Float,
) {
    val spacing = starRadius * 2.6f
    val c = center
    for (i in 0 until 3) {
        drawStarShape(
            center = Offset(c.x + (i - 1) * spacing, c.y),
            radius = starRadius,
            color = if (i < stars) MapTheme.starFilled else MapTheme.starEmpty,
            filled = i < stars,
        )
    }
}

private fun DrawScope.drawStarShape(
    center: Offset,
    radius: Float,
    color: Color,
    filled: Boolean,
) {
    val path = Path()
    val innerR = radius * 0.42f
    for (i in 0 until 10) {
        val angle = (i * PI / 5 - PI / 2).toFloat()
        val r = if (i % 2 == 0) radius else innerR
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (filled) {
        drawPath(path, color.copy(alpha = 0.25f), style = Stroke(width = radius * 0.5f))
        drawPath(path, color)
        drawCircle(
            Color.White.copy(alpha = 0.4f),
            radius * 0.16f,
            center - Offset(radius * 0.22f, radius * 0.22f),
        )
    } else {
        drawPath(path, color, style = Stroke(width = radius * 0.16f))
    }
}

// ═══════════════════════════════════════════════════════════════════
// MILO — companion on the map
// ═══════════════════════════════════════════════════════════════════

private val miloBody = Color(0xFF7C6CFF)
private val miloBodyDeep = Color(0xFF5B4BD4)
private val miloRibbon = Color(0xFF48E0A4)
private val miloPupil = Color(0xFF141830)

@Composable
private fun MapMilo(
    swayPhase: State<Float>?,
    breathPhase: State<Float>?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val swayValue = swayPhase?.value ?: 0f
        val breathValue = breathPhase?.value ?: 0f
        val radius = size.minDimension * 0.42f
        val cx = size.width / 2f
        val cy = size.height * 0.62f
        val breath = 1f + 0.02f * sin(breathValue * PI.toFloat() * 2)
        val sway = sin(swayValue * PI.toFloat() * 2).toFloat() * 0.15f

        // Contact shadow.
        drawOval(
            color = Color.Black.copy(alpha = 0.25f),
            topLeft = Offset(cx - radius * 0.9f, cy + radius * 0.72f),
            size = Size(radius * 1.8f, radius * 0.45f),
        )

        // Ribbon trailing in the wind.
        val ribbonLen = radius * 1.15f
        val ribbonDir = Offset(0.3f + sway, 0.9f)
        val perp = Offset(-ribbonDir.y, ribbonDir.x)
        val ribbonBase = Offset(cx, cy - radius * 0.7f)
        val ribbonEnd = ribbonBase + ribbonDir * ribbonLen
        val ribbonMid =
            ribbonBase + ribbonDir * (ribbonLen * 0.5f) +
                perp * (radius * 0.45f * sway)
        drawPath(
            Path().apply {
                moveTo(ribbonBase.x, ribbonBase.y)
                quadraticBezierTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
            },
            miloRibbon,
            style = Stroke(width = radius * 0.18f, cap = StrokeCap.Round),
        )

        // Body.
        drawOval(
            brush =
                Brush.radialGradient(
                    colors = listOf(miloBody.copy(alpha = 0.9f), miloBody, miloBodyDeep),
                    center = Offset(cx - radius * 0.3f, cy - radius * 0.4f),
                    radius = radius * 1.6f,
                ),
            topLeft = Offset(cx - radius * 1.05f, cy - radius * 0.9f * breath),
            size = Size(radius * 2.1f, radius * 1.85f * breath),
        )

        // One large eye — the signature Milo feature.
        val eyeCenter = Offset(cx + sway * radius * 0.12f, cy - radius * 0.08f)
        val eyeRadius = radius * 0.48f
        val blinkCycle = (swayValue * 3f) % 1f
        if (blinkCycle > 0.93f) {
            drawLine(
                miloPupil,
                Offset(eyeCenter.x - eyeRadius * 0.6f, eyeCenter.y),
                Offset(eyeCenter.x + eyeRadius * 0.6f, eyeCenter.y),
                strokeWidth = radius * 0.09f,
                cap = StrokeCap.Round,
            )
        } else {
            drawCircle(Snow, eyeRadius, eyeCenter)
            drawCircle(miloPupil, eyeRadius * 0.52f, eyeCenter)
            drawCircle(
                Snow.copy(alpha = 0.9f),
                eyeRadius * 0.14f,
                eyeCenter - Offset(eyeRadius * 0.16f, eyeRadius * 0.18f),
            )
        }

        // Specular highlight.
        drawCircle(
            Snow.copy(alpha = 0.4f),
            radius * 0.12f,
            Offset(cx - radius * 0.4f, cy - radius * 0.5f),
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// DIALOGS — challenge picker & skip token
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun ChallengeDialog(
    levelNumber: Int,
    onDismiss: () -> Unit,
    onChallenge: (Challenge) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NightElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.challenge_dialog_title, levelNumber),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MapTheme.starFilled,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.challenge_dialog_body, levelNumber),
                    fontSize = 11.sp,
                    color = Mist,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier =
                        Modifier
                            .height(330.dp)
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Challenge.entries.forEach { challenge ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.035f),
                            border =
                                androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    OutlineSoft.copy(alpha = 0.7f),
                                ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .combinedClickable(
                                            interactionSource = rememberPressInteraction(),
                                            indication = null,
                                            onClick = { onChallenge(challenge) },
                                        ).padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = challenge.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                    color = Mint,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = challenge.description,
                                    fontSize = 11.sp,
                                    color = Mist,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.challenge_dialog_cancel),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MapTheme.textMuted,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                interactionSource = rememberPressInteraction(),
                                indication = null,
                                onClick = onDismiss,
                            ).padding(vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun SkipTokenDialog(
    levelNumber: Int,
    tokensLeft: Int,
    onUse: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NightElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.skip_token_title, levelNumber),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color = MapTheme.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.skip_token_body, levelNumber - 1),
                    fontSize = 12.sp,
                    color = Mist,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MapTheme.starFilled.copy(alpha = 0.1f),
                    border =
                        androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MapTheme.starFilled.copy(alpha = 0.35f),
                        ),
                ) {
                    Text(
                        text = pluralStringResource(R.plurals.skip_tokens_available, tokensLeft, tokensLeft),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MapTheme.starFilled,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MapTheme.starFilled,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .pressScale(rememberPressInteraction(), pressedScale = 0.96f),
                ) {
                    Text(
                        text = stringResource(R.string.skip_token_use),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp,
                        color = Color(0xFF1A1E38),
                        textAlign = TextAlign.Center,
                        modifier =
                            Modifier
                                .combinedClickable(
                                    interactionSource = rememberPressInteraction(),
                                    indication = null,
                                    onClick = onUse,
                                ).padding(vertical = 13.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.skip_token_not_yet),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MapTheme.textMuted,
                    modifier =
                        Modifier
                            .combinedClickable(
                                interactionSource = rememberPressInteraction(),
                                indication = null,
                                onClick = onDismiss,
                            ).padding(vertical = 8.dp),
                )
            }
        }
    }
}
