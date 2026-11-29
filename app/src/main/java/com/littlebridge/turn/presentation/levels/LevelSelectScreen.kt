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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.littlebridge.turn.presentation.stats.journeyWorldArt
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.MapTheme
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.isLargeScreen
import com.littlebridge.turn.ui.theme.maxContentWidth
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import com.littlebridge.turn.ui.theme.worldThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Painted region art for every world (4K sources downscaled to 1080px
 * WebP in drawable-nodpi). Worlds without art fall back to the procedural
 * [buildWorldScenery] diorama. Add entries here as new art is dropped in.
 */
private val worldBackgroundArt =
    mapOf(
        0 to R.drawable.map_bg_w01,
        1 to R.drawable.map_bg_w02,
        2 to R.drawable.map_bg_w03,
        3 to R.drawable.map_bg_w04,
        4 to R.drawable.map_bg_w05,
        5 to R.drawable.map_bg_w06,
        6 to R.drawable.map_bg_w07,
        7 to R.drawable.map_bg_w08,
        8 to R.drawable.map_bg_w09,
        9 to R.drawable.map_bg_w10,
        10 to R.drawable.map_bg_w11,
        11 to R.drawable.map_bg_w12,
        12 to R.drawable.map_bg_w13,
        13 to R.drawable.map_bg_w14,
        14 to R.drawable.map_bg_w15,
        15 to R.drawable.map_bg_w16,
        16 to R.drawable.map_bg_w17,
        17 to R.drawable.map_bg_w18,
        18 to R.drawable.map_bg_w19,
        19 to R.drawable.map_bg_w20,
    )

private val worldBannerArt =
    mapOf(
        0 to R.drawable.map_banner_w01,
        1 to R.drawable.map_banner_w02,
        2 to R.drawable.map_banner_w03,
        3 to R.drawable.map_banner_w04,
        4 to R.drawable.map_banner_w05,
        5 to R.drawable.map_banner_w06,
        6 to R.drawable.map_banner_w07,
        7 to R.drawable.map_banner_w08,
        8 to R.drawable.map_banner_w09,
        9 to R.drawable.map_banner_w10,
        10 to R.drawable.map_banner_w11,
        11 to R.drawable.map_banner_w12,
        12 to R.drawable.map_banner_w13,
        13 to R.drawable.map_banner_w14,
        14 to R.drawable.map_banner_w15,
        15 to R.drawable.map_banner_w16,
        16 to R.drawable.map_banner_w17,
        17 to R.drawable.map_banner_w18,
        18 to R.drawable.map_banner_w19,
        19 to R.drawable.map_banner_w20,
    )

/**
 * Sunset journey map — the campaign rendered as a walk through bright,
 * warm regions (reference: "sunset journey" map).
 *
 * Structure (top → bottom):
 *  1. [MapTopBar] — cream header: back, title, gold star tally.
 *  2. [JourneyHeroCard] — "UP NEXT" position, campaign progress and an
 *     orange CONTINUE pill that launches the current level directly.
 *  3. Per world: an unlocked region renders a [WorldBanner] over its own
 *     bright sky plus a [WorldMapSection] (winding dashed path, gold level
 *     nodes with crowns, Milo perched on the current level, green PLAY
 *     pill); a locked region collapses into a compact [WorldCard].
 *
 * Architecture (doc §38 "Data-Driven UI") is unchanged:
 *  - [LevelSelectViewModel] owns all state; the screen renders one
 *    immutable [MapUiState] snapshot and never touches repositories.
 *  - A [LazyColumn] with one section per world means only visible worlds
 *    are composed and drawn — 60+ levels scroll without hitching.
 *  - Ambient motion (node pulse, Milo bob, cloud drift) lives only in the
 *    section holding the current level, is gated by reduced-motion and
 *    app-lifecycle, and is read during the draw phase so it never triggers
 *    recomposition.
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
                ),
        ),
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val hapticsManager = remember { context.turnApp.hapticsManager }
    val adsManager = remember { context.turnApp.adsManager }
    val reducedMotion = LocalReducedMotion.current
    // Tablet/foldable: cap the journey column and give its cards room to breathe.
    val largeScreen = isLargeScreen()
    val cardHorizontalPadding = if (largeScreen) 32.dp else 20.dp

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var challengeNode by remember { mutableStateOf<MapNode?>(null) }
    var skipNode by remember { mutableStateOf<MapNode?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }

    // ── Entry animation / auto-scroll / toasts (extracted effects) ──
    val entry = rememberMapEntry(reducedMotion)
    AutoScrollToCurrentWorldEffect(state, listState)
    MapToastEffect(toast) { toast = null }

    fun playLevel(node: MapNode) {
        soundManager.tap()
        hapticsManager.grab()
        // Campaign tap carries no payload — clear leftovers (sandbox flag,
        // challenge picks) from a previous daily/endless/LAB session.
        PendingGame.reset()
        onLevelClick(node.level.id)
    }

    fun onNodeTap(node: MapNode) {
        val nodeState = state.nodeState(node.level.id)
        when {
            nodeState.isUnlocked -> {
                playLevel(node)
            }

            state.skipTokens > 0 && state.isFrontier(node.level.id) -> {
                // The token passes the gate on the level blocking this node
                // — only the frontier (previous level reachable) can be
                // skipped; deeper locked nodes can't jump the queue.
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

    // A locked world card funnels into the same skip-token flow as a
    // locked node, so branching progression stays reachable.
    fun onLockedWorldTap(section: WorldSection) {
        val gate = section.nodes.first()
        if (state.skipTokens > 0) {
            soundManager.toggle()
            skipNode = gate
        } else {
            soundManager.tap()
            hapticsManager.fail()
            toast = context.getString(R.string.toast_level_locked, gate.levelNumber - 1)
        }
    }

    // The level the CONTINUE button launches — the current node, or the
    // final level once the campaign is complete.
    val continueNode =
        remember(state.sections, state.currentNodeId) {
            val targetId = state.currentNodeId
            if (targetId == null) {
                // Campaign complete — find the last playable level.
                state.sections
                    .lastOrNull { !it.comingSoon }
                    ?.nodes
                    ?.lastOrNull()
            } else {
                // Search without allocating a flattened list.
                for (section in state.sections) {
                    if (section.comingSoon) continue
                    val found = section.nodes.firstOrNull { it.level.id == targetId }
                    if (found != null) return@remember found
                }
                null
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fullscreen environment — the expanded world's landscape fills the
        // whole screen, including the area behind the glass bars.
        // graphicsLayer caches the static background as a GPU texture so
        // scrolling content composites over it without re-rasterizing.
        FullscreenEnvironment(
            worldIndex = state.currentWorldIndex,
            reducedMotion = reducedMotion,
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = entry.value
                        // Force onto a hardware layer so the compositor can
                        // cache the static background as a texture.
                        this.compositingStrategy = CompositingStrategy.ModulateAlpha
                    },
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .maxContentWidth()
                    .align(Alignment.Center)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            MapTopBar(
                totalStars = state.totalStars,
                maxStars = state.maxStars,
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
                        .weight(1f)
                        .graphicsLayer { alpha = 0.4f + 0.6f * entry.value },
            ) {
                item(key = "hero") {
                    JourneyHeroCard(
                        state = state,
                        continueNode = continueNode,
                        onContinue = { node -> playLevel(node) },
                        modifier =
                            Modifier
                                .padding(horizontal = cardHorizontalPadding, vertical = 8.dp)
                                .graphicsLayer {
                                    alpha = entry.value
                                    translationY = (1f - entry.value) * 14f
                                },
                    )
                }

                state.sections.forEachIndexed { index, section ->
                    if (section.comingSoon) {
                        item(key = "soon_$index") {
                            ComingSoonWorldCard(
                                section = section,
                                modifier =
                                    Modifier
                                        .padding(horizontal = cardHorizontalPadding, vertical = 7.dp)
                                        .graphicsLayer { alpha = 0.4f + 0.6f * entry.value },
                            )
                        }
                    } else {
                        val worldLocked =
                            !state
                                .nodeState(
                                    section.nodes
                                        .first()
                                        .level.id,
                                ).isUnlocked
                        if (worldLocked) {
                            item(key = "card_$index") {
                                WorldCard(
                                    section = section,
                                    onClick = { onLockedWorldTap(section) },
                                    modifier =
                                        Modifier
                                            .padding(horizontal = cardHorizontalPadding, vertical = 7.dp)
                                            .graphicsLayer { alpha = 0.4f + 0.6f * entry.value },
                                )
                            }
                        } else {
                            item(key = "header_$index") {
                                WorldBanner(
                                    section = section,
                                    isCurrentWorld = index == state.currentWorldIndex,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors =
                                                        listOf(
                                                            Color.Black.copy(alpha = 0.26f),
                                                            Color.Black.copy(alpha = 0.12f),
                                                            Color.Transparent,
                                                        ),
                                                ),
                                            ).padding(top = 18.dp, bottom = 10.dp),
                                )
                            }
                            item(key = "map_$index") {
                                WorldMapSection(
                                    section = section,
                                    nodeStates = state.nodeStates,
                                    currentNodeId = state.currentNodeId,
                                    isCurrentWorld = index == state.currentWorldIndex,
                                    reducedMotion = reducedMotion,
                                    motion =
                                        MapMotion(
                                            entryProgress = { entry.value },
                                        ),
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
                }
            }

            if (adsManager.canShow(AdPlacement.LEVEL_SELECT_BOTTOM)) {
                AdsBanner(placement = AdPlacement.LEVEL_SELECT_BOTTOM)
            }
        }
    }

    challengeNode?.let { node ->
        // Physics-bending modifiers can make a level impossible — ~60% of
        // the campaign is unsolvable under MIRROR alone.  Solve the board
        // under each modifier's rules off the main thread and only offer
        // challenges that can actually be won.
        val viableChallenges by produceState<List<Challenge>?>(
            initialValue = null,
            node.level.id,
        ) {
            value =
                withContext(Dispatchers.Default) {
                    val solver =
                        com.littlebridge.turn.domain.solver
                            .LevelSolver()
                    val levelState = node.level.toGameState()
                    Challenge.entries.filter { challenge ->
                        when (challenge) {
                            Challenge.MIRROR -> {
                                solver.solve(levelState.copy(mirrorMode = true)).solvable
                            }

                            Challenge.FRAGILE -> {
                                solver.solve(levelState.copy(fragileMode = true)).solvable
                            }

                            else -> {
                                true
                            }
                        }
                    }
                }
        }
        viableChallenges?.let { viable ->
            ChallengeDialog(
                levelNumber = node.levelNumber,
                challenges = viable,
                onDismiss = { challengeNode = null },
                onChallenge = { challenge ->
                    challengeNode = null
                    soundManager.tap()
                    PendingGame.reset()
                    PendingGame.challenge = challenge
                    PendingGame.stackedChallenges = listOf(challenge)
                    onLevelClick(node.level.id)
                },
            )
        }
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

/** Shared screen-entry fade/rise, honoring reduced motion. */
@Composable
private fun rememberMapEntry(reducedMotion: Boolean): Animatable<Float, *> {
    val entry = remember { Animatable(0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            entry.snapTo(1f)
        } else {
            entry.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
    }
    return entry
}

/** Jumps to the current world once, after data loads. */
@Composable
private fun AutoScrollToCurrentWorldEffect(
    state: MapUiState,
    listState: androidx.compose.foundation.lazy.LazyListState,
) {
    val autoScrolled = remember { mutableStateOf(false) }
    LaunchedEffect(state.isLoading, state.currentWorldIndex, state.sections) {
        if (state.isLoading || autoScrolled.value) return@LaunchedEffect
        autoScrolled.value = true
        if (state.currentWorldIndex <= 0) return@LaunchedEffect
        // Item 0 = hero card; unlocked worlds contribute a sticky header +
        // map, locked worlds a single compact card.
        var index = 1
        for (i in 0 until state.currentWorldIndex) {
            val section = state.sections.getOrNull(i) ?: break
            if (section.comingSoon) {
                index += 1
                continue
            }
            val locked =
                !state
                    .nodeState(
                        section.nodes
                            .first()
                            .level.id,
                    ).isUnlocked
            index += if (locked) 1 else 2
        }
        listState.animateScrollToItem(index)
    }
}

/** Surfaces one-shot map messages as toasts. */
@Composable
private fun MapToastEffect(
    toast: String?,
    onConsumed: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(toast) {
        toast?.let { message ->
            android.widget.Toast
                .makeText(context, message, android.widget.Toast.LENGTH_SHORT)
                .show()
            onConsumed()
        }
    }
}

/**
 * The expanded world's landscape as a fullscreen backdrop. The same art
 * that a collapsed world shows inside its card, expanded to fill the
 * screen — sky, sun, clouds, mesas, river, hills and corner foliage.
 * Clouds drift only where ambient motion is allowed.
 */
@Composable
private fun FullscreenEnvironment(
    worldIndex: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundArt = worldBackgroundArt[worldIndex]
    // Only animate the procedural fallback — painted art is static and
    // needs zero animation frames. Skipping the transition entirely avoids
    // continuous redraws of the fullscreen background.
    val transition =
        rememberAmbientTransition(
            enabled = backgroundArt == null && !reducedMotion,
            label = "mapBg",
        )
    val breath =
        transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
            label = "bgBreath",
        )
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val sceneryWidth = with(density) { maxWidth.toPx() }
        val sceneryHeight = with(density) { maxHeight.toPx() }
        val theme = worldThemes.getOrElse(worldIndex) { worldThemes.last() }
        val scenery =
            remember(worldIndex, sceneryWidth, sceneryHeight) {
                buildWorldScenery(worldIndex, sceneryWidth, sceneryHeight)
            }
        if (backgroundArt != null) {
            Image(
                painter = painterResource(backgroundArt),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            listOf(theme.skyTop, theme.skyBottom),
                        ),
                )
                drawWorldScenery(
                    scenery = scenery,
                    skyTop = theme.skyTop,
                    skyBottom = theme.skyBottom,
                    breath = breath?.value,
                    parallax = 0f,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// TOP BAR — cream header with gold star tally
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun MapTopBar(
    totalStars: Int,
    maxStars: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MapTheme.glassFill.copy(alpha = 0.60f))
                .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Back button — cream circle, warm ink chevron.
        MapBackButton(onBack = onBack)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            // Single-line where it fits, clean two-line word break on
            // narrow screens — never more.
            Text(
                text = stringResource(R.string.level_select_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp,
                color = MapTheme.textPrimary,
                maxLines = 2,
                lineHeight = 24.sp,
            )
        }

        // Star tally chip — cream pill, gold star, warm ink numbers.
        Surface(
            shape = RoundedCornerShape(50),
            color = MapTheme.headerBubble.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, MapTheme.glassBorder.copy(alpha = 0.6f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawStarShape(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.width * 0.46f,
                        color = MapTheme.starFilled,
                        filled = true,
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "$totalStars",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = MapTheme.textPrimary,
                )
                Text(
                    text = stringResource(R.string.stars_of_max, maxStars),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MapTheme.textMuted,
                    modifier = Modifier.padding(start = 3.dp),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// JOURNEY HERO CARD — position, progress, CONTINUE
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun JourneyHeroCard(
    state: MapUiState,
    continueNode: MapNode?,
    onContinue: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val campaignComplete =
        state.totalLevels > 0 && state.completedLevels >= state.totalLevels
    val currentSection = state.sections.getOrNull(state.currentWorldIndex)
    val interaction = rememberPressInteraction()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MapTheme.glassFill.copy(alpha = 0.66f),
        border = BorderStroke(1.dp, MapTheme.glassBorder.copy(alpha = 0.55f)),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box {
            Row(
                modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1.02f)) {
                    // Up-next label — or the victory line once everything is done.
                    Text(
                        text =
                            if (campaignComplete) {
                                stringResource(R.string.journey_campaign_complete)
                            } else {
                                stringResource(R.string.journey_up_next)
                            },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        color =
                            if (campaignComplete) {
                                MapTheme.ribbonGold
                            } else {
                                MapTheme.accentViolet
                            },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text =
                            currentSection?.let { section ->
                                stringResource(R.string.up_next_world, section.theme.number)
                            } ?: stringResource(R.string.campaign_label),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.sp,
                        color = MapTheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = continueNode?.let { stringResource(R.string.journey_level_number, it.levelNumber) } ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MapTheme.accentViolet,
                    )
                    Text(
                        text = currentSection?.theme?.name ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.sp,
                        color = MapTheme.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Campaign progress bar with percentage.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .background(MapTheme.progressTrack, RoundedCornerShape(50)),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth(state.campaignProgress.coerceIn(0.02f, 1f))
                                        .height(6.dp)
                                        .background(MapTheme.progressFill, RoundedCornerShape(50)),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(state.campaignProgress * 100).toInt()}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MapTheme.progressText,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Compact grid glyph — levels at a glance.
                        Box(
                            modifier =
                                Modifier
                                    .size(42.dp)
                                    .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val cell = size.width / 2f
                                val gutter = cell * 0.18f
                                val side = cell - gutter * 2f
                                val radius = CornerRadius(side * 0.28f)
                                drawRoundRect(
                                    color = MapTheme.textPrimary,
                                    topLeft = Offset(gutter, gutter),
                                    size =
                                        androidx.compose.ui.geometry
                                            .Size(side, side),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = MapTheme.textPrimary,
                                    topLeft = Offset(cell + gutter, gutter),
                                    size =
                                        androidx.compose.ui.geometry
                                            .Size(side, side),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = MapTheme.textPrimary,
                                    topLeft = Offset(gutter, cell + gutter),
                                    size =
                                        androidx.compose.ui.geometry
                                            .Size(side, side),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = MapTheme.textPrimary,
                                    topLeft = Offset(cell + gutter, cell + gutter),
                                    size =
                                        androidx.compose.ui.geometry
                                            .Size(side, side),
                                    cornerRadius = radius,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.campaign_progress_levels, state.completedLevels, state.totalLevels),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = MapTheme.textPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(R.string.up_next_tagline),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp,
                                color = MapTheme.textMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(0.98f)) {
                    // Scenic preview of the current world.
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                                .clip(RoundedCornerShape(20.dp)),
                    ) {
                        Image(
                            painter = painterResource(journeyWorldArt(currentSection?.index ?: 0)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        if (continueNode != null) {
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "%02d".format(continueNode.levelNumber),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    // CONTINUE — the one prominent action on the screen.
                    if (continueNode != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .shadow(8.dp, RoundedCornerShape(50), spotColor = MapTheme.heroCtaTop)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(MapTheme.heroCtaTop, MapTheme.heroCtaBottom),
                                        ),
                                        RoundedCornerShape(50),
                                    ).combinedClickable(
                                        interactionSource = interaction,
                                        indication = null,
                                        onClick = { onContinue(continueNode) },
                                    ).padding(horizontal = 8.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                // Play glyph in a bright disc — instantly readable.
                                Box(
                                    modifier =
                                        Modifier
                                            .size(22.dp)
                                            .background(Color.White, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.size(10.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        drawPath(
                                            path =
                                                Path().apply {
                                                    moveTo(w * 0.22f, h * 0.08f)
                                                    lineTo(w * 0.92f, h * 0.5f)
                                                    lineTo(w * 0.22f, h * 0.92f)
                                                    close()
                                                },
                                            color = MapTheme.heroCtaTop,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.journey_continue),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = MapTheme.heroCtaText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Gold sparkles framing the card, as in the reference art.
            Canvas(modifier = Modifier.matchParentSize()) {
                drawSparkle(Offset(size.width * 0.60f, size.height * 0.16f), size = 6.dp.toPx(), color = MapTheme.sparkleGold)
                drawSparkle(Offset(size.width * 0.97f, size.height * 0.42f), size = 4.5.dp.toPx(), color = MapTheme.sparkleGold)
                drawSparkle(Offset(size.width * 0.55f, size.height * 0.90f), size = 4.dp.toPx(), color = MapTheme.sparkleGold)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD CARD — compact locked-region row
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WorldCard(
    section: WorldSection,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val accent = section.theme.accent
    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier =
            modifier
                .fillMaxWidth()
                .pressScale(interaction, pressedScale = 0.98f),
    ) {
        Box {
            CardBackdrop(section = section, modifier = Modifier.matchParentSize())
            // Quiet scrim so the white label stays readable.
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.34f)),
                            ),
                        ),
            )
            Row(
                modifier =
                    Modifier
                        .combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick,
                        ).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Number medallion — white disc, accent numeral.
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${section.theme.number}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.world_header, section.theme.number),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Text(
                        text = section.theme.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.world_locked_hint),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                LockMedallion()
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════
// COMING SOON CARD — dimmed art card for unreleased worlds (11–20)
// ═════════════════════════════════════════════════════════════════

@Composable
private fun ComingSoonWorldCard(
    section: WorldSection,
    modifier: Modifier = Modifier,
) {
    val accent = section.theme.accent
    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box {
            CardBackdrop(section = section, modifier = Modifier.matchParentSize())
            // Heavy dim so the art reads as a teaser, not active content.
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.50f), Color.Black.copy(alpha = 0.68f)),
                            ),
                        ),
            )
            Row(
                modifier =
                    Modifier
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Number medallion — dimmed white disc, accent numeral.
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${section.theme.number}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent.copy(alpha = 0.7f),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.world_header, section.theme.number),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                    Text(
                        text = section.theme.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = Color.White.copy(alpha = 0.75f),
                    )
                    Text(
                        text = section.theme.subtitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.50f),
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                // "Coming Soon" pill.
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.30f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = stringResource(R.string.world_coming_soon),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color.White.copy(alpha = 0.90f),
                    )
                }
            }
        }
    }
}

/** Card backdrop: painted banner art when shipped, else the diorama. */
@Composable
private fun CardBackdrop(
    section: WorldSection,
    modifier: Modifier = Modifier,
) {
    val bannerArt = worldBannerArt[section.index]
    if (bannerArt != null) {
        Image(
            painter = painterResource(bannerArt),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        CardLandscape(section = section, modifier = modifier)
    }
}

/**
 * The region's own landscape, miniaturized — the same art that expands to
 * the fullscreen background when the world opens.
 */
@Composable
private fun CardLandscape(
    section: WorldSection,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val sceneryWidth = with(density) { maxWidth.toPx() }
        val sceneryHeight = with(density) { maxHeight.toPx() }
        val cardScenery =
            remember(section.index, sceneryWidth, sceneryHeight) {
                buildWorldScenery(section.index, sceneryWidth, sceneryHeight)
            }
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush =
                    Brush.verticalGradient(
                        listOf(section.theme.skyTop, section.theme.skyBottom),
                    ),
            )
            drawWorldScenery(
                scenery = cardScenery,
                skyTop = section.theme.skyTop,
                skyBottom = section.theme.skyBottom,
                breath = null,
                parallax = 0f,
            )
        }
    }
}

/** Dark translucent circle with a white padlock — the locked-region mark. */
@Composable
private fun LockMedallion() {
    Box(
        modifier =
            Modifier
                .size(34.dp)
                .background(Color.Black.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val w = size.width
            val h = size.height
            // Shackle.
            drawPath(
                path =
                    Path().apply {
                        moveTo(w * 0.28f, h * 0.52f)
                        lineTo(w * 0.28f, h * 0.38f)
                        cubicTo(w * 0.28f, h * 0.16f, w * 0.72f, h * 0.16f, w * 0.72f, h * 0.38f)
                        lineTo(w * 0.72f, h * 0.52f)
                    },
                color = Color.White,
                style = Stroke(width = w * 0.14f, cap = StrokeCap.Round),
            )
            // Body.
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.18f, h * 0.48f),
                size = Size(w * 0.64f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.12f),
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD BANNER (sticky) — badge, chips, name over the region sky
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WorldBanner(
    section: WorldSection,
    isCurrentWorld: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = section.theme.accent
    val maxWorldStars = section.levelCount * 3

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BannerBadgeRow(section = section, isCurrentWorld = isCurrentWorld)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = section.theme.name,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp,
            color = Color.White.copy(alpha = if (isCurrentWorld) 1f else 0.85f),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = section.theme.subtitle,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Segmented level progress bar — one segment per level.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(section.levelCount) { i ->
                val done = i < section.completedCount
                Box(
                    modifier =
                        Modifier
                            .size(width = 16.dp, height = 4.dp)
                            .background(
                                color =
                                    if (done) {
                                        MapTheme.ribbonGold
                                    } else {
                                        Color.White.copy(alpha = 0.35f)
                                    },
                                shape = RoundedCornerShape(50),
                            ),
                )
            }
        }
    }
}

/** Diamond world number, status chip and per-world star tally. */
@Composable
private fun BannerBadgeRow(
    section: WorldSection,
    isCurrentWorld: Boolean,
) {
    val accent = section.theme.accent
    val maxWorldStars = section.levelCount * 3
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Diamond world-number badge.
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = 45f }
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.95f), accent.copy(alpha = 0.6f)),
                            ),
                            RoundedCornerShape(7.dp),
                        ).border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(7.dp)),
            )
            Text(
                text = "${section.theme.number}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        // Status chip — "you are here" on the live region.
        val chipColor = if (isCurrentWorld) MapTheme.accentViolet else accent
        Surface(
            shape = RoundedCornerShape(50),
            color = chipColor.copy(alpha = 0.9f),
        ) {
            Text(
                text =
                    when {
                        section.isComplete -> stringResource(R.string.world_complete_badge)
                        isCurrentWorld -> stringResource(R.string.world_active_badge)
                        else -> stringResource(R.string.world_header, section.theme.number)
                    },
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        // Per-world star tally — dark pill, gold star, white numbers.
        Surface(
            shape = RoundedCornerShape(50),
            color = MapTheme.textPrimary.copy(alpha = 0.72f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(modifier = Modifier.size(10.dp)) {
                    drawStarShape(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.width * 0.46f,
                        color = MapTheme.starFilled,
                        filled = true,
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.world_stars_chip, section.totalStars, maxWorldStars),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD MAP SECTION — progress-aware path + node buttons + Milo
// ═══════════════════════════════════════════════════════════════════

private val MILO_HEADROOM = 52.dp
private val NODE_TOUCH = 56.dp
private val NODE_FOOTER = 20.dp // star row / PLAY pill below the circle

/** Draw-phase value provider for the map's entry motion. */
private data class MapMotion(
    val entryProgress: () -> Float,
)

/**
 * Precomputed journey path geometry — avoids per-frame Path, Brush, and
 * PathEffect allocations in the draw phase. All segments are built once
 * from the section's stable node layout; only the done/not-done flag is
 * consulted at draw time.
 */
private class JourneyPathCache(
    val segments: List<JourneySegment>,
    val dashEffect: PathEffect,
)

private class JourneySegment(
    val path: Path,
    val doneBrush: Brush,
    val midpoint: Offset,
    val sparklePath: Path,
)

/**
 * Cached radial-gradient brushes for node drawing. Since every node Canvas
 * is the same [NODE_TOUCH] size, the brush geometry (center, radius) is
 * identical for all nodes — only the colors differ per [NodeVisualState].
 * Precomputing these eliminates 2–3 gradient allocations per node per frame.
 */
internal class NodeBrushCache(
    val radius: Float,
    val center: Offset,
    val glowBrush: Brush,
    val faceBrushUnlocked: Brush,
    val faceBrushLocked: Brush,
    val crownPath: Path,
)

@Composable
private fun WorldMapSection(
    section: WorldSection,
    nodeStates: Map<String, MapNodeState>,
    currentNodeId: String?,
    isCurrentWorld: Boolean,
    reducedMotion: Boolean,
    motion: MapMotion,
    onNodeTap: (MapNode) -> Unit,
    onNodeLongPress: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nodeSpacing = MapTheme.nodeSpacing
    val amplitude = MapTheme.pathAmplitude
    val canvasHeight = MILO_HEADROOM + nodeSpacing * section.levelCount + NODE_FOOTER + 16.dp
    val containsCurrent = isCurrentWorld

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
        val density = LocalDensity.current

        // ── Precompute journey path geometry (once per section/size) ──
        val pathCache =
            remember(section, halfWidth, density) {
                val cx = with(density) { halfWidth.toPx() }
                val headroomPx = with(density) { MILO_HEADROOM.toPx() }
                val spacingPx = with(density) { nodeSpacing.toPx() }
                val amplitudePx = with(density) { amplitude.toPx() }
                val points =
                    section.nodes.map { node ->
                        Offset(
                            cx + node.xRatio * amplitudePx,
                            headroomPx + spacingPx / 2f + node.indexInWorld * spacingPx,
                        )
                    }
                val dashPx = with(density) { 7.dp.toPx() }
                val sparkleSize = with(density) { 5.dp.toPx() }
                val segments =
                    (0 until points.size - 1).map { i ->
                        val mid =
                            Offset(
                                (points[i].x + points[i + 1].x) / 2f,
                                (points[i].y + points[i + 1].y) / 2f,
                            )
                        JourneySegment(
                            path = buildWindingPath(listOf(points[i], points[i + 1])),
                            doneBrush =
                                Brush.linearGradient(
                                    listOf(MapTheme.pathProgressGlow, MapTheme.pathProgress),
                                    start = points[i],
                                    end = points[i + 1],
                                ),
                            midpoint = mid,
                            sparklePath = buildSparklePath(mid, sparkleSize),
                        )
                    }
                JourneyPathCache(segments, PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx), 0f))
            }

        // ── Cached node brushes (same radius/center for all nodes) ──
        val nodeBrushes =
            remember(density) {
                val touchPx = with(density) { NODE_TOUCH.toPx() }
                val r = touchPx / 2f - with(density) { 2.dp.toPx() }
                val c = Offset(touchPx / 2f, touchPx / 2f)
                val crownCenter = Offset(c.x, c.y - r - with(density) { 4.dp.toPx() })
                val crownW = r * 0.72f
                val crownH = crownW * 0.62f
                NodeBrushCache(
                    radius = r,
                    center = c,
                    glowBrush =
                        Brush.radialGradient(
                            colors = listOf(MapTheme.nodeFace.copy(alpha = 0.38f), Color.Transparent),
                            center = c,
                            radius = r * 1.7f,
                        ),
                    faceBrushUnlocked =
                        Brush.radialGradient(
                            colors = listOf(MapTheme.nodeFace, MapTheme.nodeFaceDeep.copy(alpha = 0.85f)),
                            center = c - Offset(r * 0.3f, r * 0.3f),
                            radius = r * 1.4f,
                        ),
                    faceBrushLocked =
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    MapTheme.nodeLocked.copy(alpha = 0.92f),
                                    MapTheme.nodeLockedRing.copy(alpha = 0.92f * 0.85f),
                                ),
                            center = c - Offset(r * 0.3f, r * 0.3f),
                            radius = r * 1.4f,
                        ),
                    crownPath =
                        Path().apply {
                            moveTo(crownCenter.x - crownW / 2f, crownCenter.y + crownH / 2f)
                            lineTo(crownCenter.x - crownW / 2f, crownCenter.y - crownH / 4f)
                            lineTo(crownCenter.x - crownW / 4f, crownCenter.y + crownH * 0.05f)
                            lineTo(crownCenter.x, crownCenter.y - crownH / 2f)
                            lineTo(crownCenter.x + crownW / 4f, crownCenter.y + crownH * 0.05f)
                            lineTo(crownCenter.x + crownW / 2f, crownCenter.y - crownH / 4f)
                            lineTo(crownCenter.x + crownW / 2f, crownCenter.y + crownH / 2f)
                            close()
                        },
                )
            }

        // ── Progress-aware path over the fullscreen environment ─────
        Canvas(
            modifier = Modifier.matchParentSize(),
        ) {
            val segmentDone =
                section.nodes.dropLast(1).map { node ->
                    nodeStates[node.level.id]?.isCompleted == true
                }
            drawJourneyPathCached(pathCache, segmentDone)
        }

        // ── Nodes ───────────────────────────────────────────────────
        section.nodes.forEach { node ->
            val nodeState = nodeStates[node.level.id] ?: MapNodeState()
            val isCurrent = currentNodeId == node.level.id
            val x = halfWidth + amplitude * node.xRatio - NODE_TOUCH / 2
            val y =
                MILO_HEADROOM + nodeSpacing * node.indexInWorld + nodeSpacing / 2 -
                    NODE_TOUCH / 2

            MapNodeButton(
                node = node,
                nodeState = nodeState,
                isCurrent = isCurrent,
                breathPhase = breathState,
                entryProgress = motion.entryProgress,
                nodeBrushes = nodeBrushes,
                onUnlockedTap = onNodeTap,
                onLockedTap = onNodeTap,
                onLongPress = onNodeLongPress,
                modifier = Modifier.offset(x = x, y = y),
            )
        }

        // ── Milo perches on the current level ───────────────────────
        if (containsCurrent) {
            val currentNode =
                section.nodes.firstOrNull {
                    it.level.id == currentNodeId
                }
            if (currentNode != null) {
                val miloX = halfWidth + amplitude * currentNode.xRatio - 26.dp
                val miloY =
                    MILO_HEADROOM + nodeSpacing * currentNode.indexInWorld +
                        nodeSpacing / 2 - NODE_TOUCH / 2 - 42.dp
                MapMilo(
                    swayPhase = swayState,
                    breathPhase = breathState,
                    modifier =
                        Modifier
                            .offset(x = miloX, y = miloY)
                            .size(width = 52.dp, height = 50.dp),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// NODE BUTTON
// ═══════════════════════════════════════════════════════════════════

internal enum class NodeVisualState { LOCKED, AVAILABLE, CURRENT, COMPLETED, PERFECT }

/**
 * TalkBack text for a level node. The node itself is a Canvas, so this is the
 * only way a screen reader can tell locked / completed / current apart.
 */
@Composable
internal fun mapNodeDescription(
    levelNumber: Int,
    nodeState: MapNodeState,
    isCurrent: Boolean,
): String =
    when {
        !nodeState.isUnlocked -> {
            stringResource(R.string.cd_level_locked, levelNumber)
        }

        nodeState.isCompleted -> {
            pluralStringResource(
                R.plurals.cd_level_completed,
                nodeState.stars,
                levelNumber,
                nodeState.stars,
            )
        }

        isCurrent -> {
            stringResource(R.string.cd_level_current, levelNumber)
        }

        else -> {
            stringResource(R.string.cd_level_available, levelNumber)
        }
    }

/**
 * The clickable node face. Its label, role and click/long-click actions are
 * all on this one semantics node so TalkBack can operate it.
 */
@Composable
internal fun MapNodeTouchTarget(
    description: String,
    levelNumber: Int,
    visualState: NodeVisualState,
    nodeBrushes: NodeBrushCache,
    breath: Float,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    val challengesLabel = stringResource(R.string.cd_level_challenges)
    Box(
        modifier =
            Modifier
                .size(NODE_TOUCH)
                .pressScale(interaction, pressedScale = 0.88f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClickLabel = description,
                    onLongClickLabel = challengesLabel,
                    onClick = onTap,
                    onLongClick = onLongPress,
                ).semantics {
                    contentDescription = description
                    role = Role.Button
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawMapNode(
                radius = nodeBrushes.radius,
                center = nodeBrushes.center,
                state = visualState,
                breath = breath,
                glowBrush = nodeBrushes.glowBrush,
                faceBrushUnlocked = nodeBrushes.faceBrushUnlocked,
                faceBrushLocked = nodeBrushes.faceBrushLocked,
                crownPath = nodeBrushes.crownPath,
            )
        }
        // Locked nodes show the lock alone — a ghosted number behind it
        // reads as a rendering glitch.
        if (visualState != NodeVisualState.LOCKED) {
            Text(
                text = "%02d".format(levelNumber),
                fontSize = MapTheme.levelNumberSize,
                fontWeight = MapTheme.levelNumberWeight,
                color = Color.White,
                // Decorative: the node's description already says which
                // level this is, so don't append "01" to TalkBack output.
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

@Composable
private fun MapNodeButton(
    node: MapNode,
    nodeState: MapNodeState,
    isCurrent: Boolean,
    breathPhase: State<Float>?,
    entryProgress: () -> Float,
    nodeBrushes: NodeBrushCache,
    onUnlockedTap: (MapNode) -> Unit,
    onLockedTap: (MapNode) -> Unit,
    onLongPress: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nodeDescription = mapNodeDescription(node.levelNumber, nodeState, isCurrent)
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
                    // Staggered entry: each node pops in slightly after the
                    // one above it. Reads the shared entry animation in the
                    // draw phase — no per-node animators.
                    val delay = node.indexInWorld * 0.07f
                    val t = ((entryProgress() - delay) / 0.55f).coerceIn(0f, 1f)
                    val eased = FastOutSlowInEasing.transform(t)
                    alpha = eased
                    // Deferred read: ambient pulse never recomposes the node.
                    val pulse =
                        if (isCurrent && breath != null) {
                            1f + 0.035f * sin(breath.value * PI.toFloat() * 2)
                        } else {
                            1f
                        }
                    val pop = 0.7f + 0.3f * eased
                    scaleX = pulse * pop
                    scaleY = pulse * pop
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MapNodeTouchTarget(
            description = nodeDescription,
            levelNumber = node.levelNumber,
            visualState = visualState,
            nodeBrushes = nodeBrushes,
            breath = breath?.value ?: 0f,
            onTap = {
                if (nodeState.isUnlocked) {
                    onUnlockedTap(node)
                } else {
                    shakeTrigger++
                    onLockedTap(node)
                }
            },
            onLongPress = { onLongPress(node) },
        )

        // Footer: PLAY pill under the current node, stars under solved ones.
        // The footer must stay within the inter-node gap (56dp node +
        // ~32dp footer ≤ 92dp spacing) so the next node never covers it.
        when {
            isCurrent -> {
                val pillInteraction = rememberPressInteraction()
                Box(contentAlignment = Alignment.Center) {
                    // Soft green glow radiating from the pill.
                    Canvas(modifier = Modifier.size(width = 84.dp, height = 32.dp)) {
                        drawCircle(
                            brush =
                                Brush.radialGradient(
                                    colors =
                                        listOf(
                                            MapTheme.playPillBg.copy(alpha = 0.45f),
                                            Color.Transparent,
                                        ),
                                    center = center,
                                    radius = size.maxDimension / 2f,
                                ),
                            radius = size.maxDimension / 2f,
                            center = center,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MapTheme.playPillBg,
                        shadowElevation = 3.dp,
                        modifier =
                            Modifier
                                .padding(top = 3.dp)
                                .pressScale(pillInteraction, pressedScale = 0.92f)
                                .combinedClickable(
                                    interactionSource = pillInteraction,
                                    indication = null,
                                    onClick = { onUnlockedTap(node) },
                                )
                                // The pill duplicates the node's action — one
                                // TalkBack target (the node) is enough.
                                .clearAndSetSemantics {},
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Canvas(modifier = Modifier.size(7.dp)) {
                                val w = size.width
                                val h = size.height
                                drawPath(
                                    path =
                                        Path().apply {
                                            moveTo(w * 0.2f, h * 0.06f)
                                            lineTo(w * 0.94f, h * 0.5f)
                                            lineTo(w * 0.2f, h * 0.94f)
                                            close()
                                        },
                                    color = MapTheme.playPillText,
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.node_play_hint),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = MapTheme.playPillText,
                            )
                        }
                    }
                }
            }

            nodeState.isCompleted -> {
                Canvas(
                    modifier =
                        Modifier
                            .size(width = 52.dp, height = 15.dp)
                            .padding(top = 1.dp),
                ) {
                    drawStarsRow(nodeState.stars, starRadius = size.height * 0.46f)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// DRAWING — journey path, node, stars, crown
// ═══════════════════════════════════════════════════════════════════

/**
 * The winding journey path. Conquered stretches glow gold; the road ahead
 * is a warm plum dashed line. Milestone sparkles mark the middle of every
 * conquered stretch. Uses precomputed [JourneyPathCache] to avoid per-frame
 * Path/Brush/PathEffect allocations.
 */
private fun DrawScope.drawJourneyPathCached(
    cache: JourneyPathCache,
    segmentDone: List<Boolean>,
) {
    cache.segments.forEachIndexed { i, seg ->
        if (segmentDone.getOrElse(i) { false }) {
            drawPath(
                seg.path,
                brush = seg.doneBrush,
                style = Stroke(width = MapTheme.pathStrokeWidth.toPx(), cap = StrokeCap.Round),
            )
            drawSparklePath(seg.sparklePath, color = MapTheme.sparkleGold)
        } else {
            drawPath(
                seg.path,
                MapTheme.pathFuture.copy(alpha = 0.85f),
                style =
                    Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = cache.dashEffect,
                    ),
            )
        }
    }
}

private fun buildWindingPath(points: List<Offset>): Path {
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
    return path
}

private fun DrawScope.drawMapNode(
    radius: Float,
    center: Offset,
    state: NodeVisualState,
    breath: Float,
    glowBrush: Brush,
    faceBrushUnlocked: Brush,
    faceBrushLocked: Brush,
    crownPath: Path,
) {
    val c = center
    val locked = state == NodeVisualState.LOCKED
    val deep = if (locked) MapTheme.nodeLockedRing else MapTheme.nodeFaceDeep
    val alpha = if (locked) 0.92f else 1f

    // Current node: a white ring plus breathing halo — the strongest
    // emphasis on the map, as in the reference art.
    if (state == NodeVisualState.CURRENT) {
        val phase = (breath % 1f)
        drawCircle(
            Color.White.copy(alpha = 0.35f * (1f - phase)),
            radius * (1.2f + 0.4f * phase),
            c,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(Color.White.copy(alpha = 0.18f), radius * 1.42f, c)
        drawCircle(MapTheme.nodeCurrentRing, radius + 2.5.dp.toPx(), c)
    }

    // Warm glow behind every reachable level — the map feels alive.
    if (!locked) {
        drawCircle(brush = glowBrush, radius = radius * 1.7f, center = c)
    }

    // Contact shadow.
    drawCircle(Color.Black.copy(alpha = 0.22f), radius * 1.01f, c + Offset(radius * 0.04f, radius * 0.07f))
    // Base + gradient face — gold for every reachable level.
    drawCircle(deep.copy(alpha = alpha), radius, c)
    drawCircle(
        brush = if (locked) faceBrushLocked else faceBrushUnlocked,
        radius = radius - 1.5.dp.toPx(),
        center = c,
    )
    // Specular highlight.
    drawCircle(
        Color.White.copy(alpha = if (locked) 0.08f else 0.30f),
        radius * 0.22f,
        c - Offset(radius * 0.32f, radius * 0.32f),
    )

    // Perfect nodes wear a bright gold ring.
    if (state == NodeVisualState.PERFECT) {
        drawCircle(
            MapTheme.nodePerfectRing,
            radius + 2.dp.toPx(),
            c,
            style = Stroke(width = 2.dp.toPx()),
        )
    }

    // Completed levels wear a small crown, as in the reference art.
    if (state == NodeVisualState.COMPLETED || state == NodeVisualState.PERFECT) {
        drawPath(crownPath, MapTheme.ribbonGold)
    }

    if (locked) {
        val lockR = radius * 0.26f
        val lockY = c.y + radius * 0.06f
        drawCircle(
            Color.White.copy(alpha = 0.95f),
            lockR * 0.62f,
            Offset(c.x, lockY - lockR * 0.45f),
            style = Stroke(width = radius * 0.08f),
        )
        drawRoundRect(
            Color.White.copy(alpha = 0.95f),
            Offset(c.x - lockR, lockY),
            Size(lockR * 2, lockR * 1.35f),
            CornerRadius(lockR * 0.3f),
        )
    }
}

/** Small four-point sparkle used as a path milestone / card decoration. */
private fun DrawScope.drawSparkle(
    center: Offset,
    size: Float,
    color: Color,
) {
    val path =
        Path().apply {
            moveTo(center.x, center.y - size)
            quadraticBezierTo(center.x + size * 0.18f, center.y - size * 0.18f, center.x + size, center.y)
            quadraticBezierTo(center.x + size * 0.18f, center.y + size * 0.18f, center.x, center.y + size)
            quadraticBezierTo(center.x - size * 0.18f, center.y + size * 0.18f, center.x - size, center.y)
            quadraticBezierTo(center.x - size * 0.18f, center.y - size * 0.18f, center.x, center.y - size)
            close()
        }
    drawPath(path, color.copy(alpha = 0.85f))
}

/** Builds a sparkle [Path] once so the draw phase never allocates. */
private fun buildSparklePath(
    center: Offset,
    size: Float,
): Path =
    Path().apply {
        moveTo(center.x, center.y - size)
        quadraticBezierTo(center.x + size * 0.18f, center.y - size * 0.18f, center.x + size, center.y)
        quadraticBezierTo(center.x + size * 0.18f, center.y + size * 0.18f, center.x, center.y + size)
        quadraticBezierTo(center.x - size * 0.18f, center.y + size * 0.18f, center.x - size, center.y)
        quadraticBezierTo(center.x - size * 0.18f, center.y - size * 0.18f, center.x, center.y - size)
        close()
    }

/** Draws a precomputed sparkle path. */
private fun DrawScope.drawSparklePath(
    path: Path,
    color: Color,
) {
    drawPath(path, color.copy(alpha = 0.85f))
}

private val miloRibbonPath = Path()

private val starShapePath = Path()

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
    val innerR = radius * 0.42f
    starShapePath.reset()
    for (i in 0 until 10) {
        val angle = (i * PI / 5 - PI / 2).toFloat()
        val r = if (i % 2 == 0) radius else innerR
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) starShapePath.moveTo(x, y) else starShapePath.lineTo(x, y)
    }
    starShapePath.close()
    if (filled) {
        // Shiny gold: bright face, deep rim, specular sparkle.
        drawPath(starShapePath, color.copy(alpha = 0.55f), style = Stroke(width = radius * 0.5f))
        drawPath(
            starShapePath,
            brush =
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE08A), color),
                    center = center - Offset(radius * 0.35f, radius * 0.35f),
                    radius = radius * 1.7f,
                ),
        )
        drawCircle(
            Color.White.copy(alpha = 0.75f),
            radius * 0.18f,
            center - Offset(radius * 0.28f, radius * 0.34f),
        )
    } else {
        drawPath(starShapePath, color, style = Stroke(width = radius * 0.16f))
    }
}

// ═══════════════════════════════════════════════════════════════════
// MILO — companion perched on the current level
// ═══════════════════════════════════════════════════════════════════

private val miloBody = Color(0xFF8B5CC9)
private val miloBodyDeep = Color(0xFF6E42B0)
private val miloRibbon = Color(0xFF48E0A4)
private val miloPupil = Color(0xFF2A1838)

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
        // Milo bobs gently above the current node.
        val bob = abs(sin(swayValue * PI.toFloat() * 2)) * radius * 0.14f
        val cy = size.height * 0.58f - bob
        val breath = 1f + 0.02f * sin(breathValue * PI.toFloat() * 2)
        val sway = sin(swayValue * PI.toFloat() * 2).toFloat() * 0.15f

        // Contact shadow.
        drawOval(
            color = Color.Black.copy(alpha = 0.22f),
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
        miloRibbonPath.reset()
        miloRibbonPath.moveTo(ribbonBase.x, ribbonBase.y)
        miloRibbonPath.quadraticBezierTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
        drawPath(
            miloRibbonPath,
            miloRibbon,
            style = Stroke(width = radius * 0.18f, cap = StrokeCap.Round),
        )

        // Body.
        drawOval(
            brush =
                Brush.radialGradient(
                    colors = listOf(miloBody.copy(alpha = 0.95f), miloBody, miloBodyDeep),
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
    challenges: List<Challenge>,
    onDismiss: () -> Unit,
    onChallenge: (Challenge) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MapTheme.heroCardBg,
            border = BorderStroke(1.dp, MapTheme.heroCardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.challenge_dialog_title, levelNumber),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MapTheme.accentViolet,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.challenge_dialog_body, levelNumber),
                    fontSize = 11.sp,
                    color = MapTheme.textMuted,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier =
                        Modifier
                            .height(330.dp)
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    challenges.forEach { challenge ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MapTheme.heroCardBorder),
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
                                    color = MapTheme.progressText,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = challenge.description,
                                    fontSize = 11.sp,
                                    color = MapTheme.textMuted,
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
            color = MapTheme.heroCardBg,
            border = BorderStroke(1.dp, MapTheme.heroCardBorder),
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
                    color = MapTheme.textMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MapTheme.starFilled.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MapTheme.starFilled.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = pluralStringResource(R.plurals.skip_tokens_available, tokensLeft, tokensLeft),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MapTheme.ribbonGold,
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
                        color = Color(0xFF3A2A14),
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
