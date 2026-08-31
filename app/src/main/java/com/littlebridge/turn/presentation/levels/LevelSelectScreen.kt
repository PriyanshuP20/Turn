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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Deluxe world map — the campaign rendered as a living journey.
 *
 * Structure (top → bottom):
 *  1. [MapTopBar] — back, title, global star tally.
 *  2. [JourneyHeroCard] — "you are here" position, campaign progress and a
 *     gold CONTINUE button that launches the current level directly.
 *  3. One [WorldBanner] + [WorldMapSection] per world: a themed region with
 *     a progress-aware winding path, milestone sparkles on conquered
 *     stretches, stateful level nodes (locked / available / current /
 *     completed / perfect) and Milo bobbing beside the next challenge.
 *
 * Architecture (doc §38 "Data-Driven UI") is unchanged:
 *  - [LevelSelectViewModel] owns all state; the screen renders one
 *    immutable [MapUiState] snapshot and never touches repositories.
 *  - A [LazyColumn] with one section per world means only visible worlds
 *    are composed and drawn — 60+ levels scroll without hitching.
 *  - Ambient motion (node pulse, Milo bob) lives only in the section
 *    holding the current level, is gated by reduced-motion and app-lifecycle,
 *    and is read during the draw phase so it never triggers recomposition.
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
                // Item 0 = hero card; each world contributes header + map.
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

    // Scroll parallax source: each world section's viewport position in
    // [-1, 1]. Read during the draw phase by the scenery canvas — scrolling
    // repaints anyway, so this never triggers recomposition.
    fun sectionParallax(index: Int): Float {
        val layout = listState.layoutInfo
        val info = layout.visibleItemsInfo.firstOrNull { it.key == "map_$index" } ?: return 0f
        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
        if (viewportCenter <= 0) return 0f
        val itemCenter = info.offset + info.size / 2f
        return ((itemCenter - viewportCenter) / viewportCenter).coerceIn(-1f, 1f)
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

    // The level the CONTINUE button launches — the current node, or the
    // final level once the campaign is complete.
    val continueNode =
        remember(state.sections, state.currentNodeId) {
            state.sections
                .flatMap { it.nodes }
                .firstOrNull { it.level.id == state.currentNodeId }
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
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                                    .graphicsLayer {
                                        alpha = entry.value
                                        translationY = (1f - entry.value) * 14f
                                    },
                        )
                    }

                    state.sections.forEachIndexed { index, section ->
                        stickyHeader(key = "header_$index") {
                            WorldBanner(
                                section = section,
                                state = state,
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
                                motion =
                                    MapMotion(
                                        entryProgress = { entry.value },
                                        parallax = { sectionParallax(section.index) },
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
    maxStars: Int,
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
            border = BorderStroke(1.dp, OutlineSoft),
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

        // Star tally chip — filled stars shine, the cap keeps ambition visible.
        Surface(
            shape = RoundedCornerShape(50),
            color = NightElevated.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MapTheme.starFilled.copy(alpha = 0.35f)),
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
    val currentSection =
        continueNode?.let { node -> state.sections.firstOrNull { s -> s.nodes.any { it.level.id == node.level.id } } }
    val interaction = rememberPressInteraction()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MapTheme.heroCardBg.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, OutlineSoft),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Up-next label — or the victory line once everything is done.
                Text(
                    text =
                        if (campaignComplete) {
                            stringResource(R.string.journey_campaign_complete)
                        } else {
                            stringResource(R.string.journey_up_next)
                        },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    color =
                        if (campaignComplete) {
                            MapTheme.ribbonGold
                        } else {
                            MapTheme.textMuted
                        },
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text =
                        currentSection?.let { section ->
                            stringResource(
                                R.string.journey_world_position,
                                section.theme.number,
                                section.theme.name,
                            )
                        } ?: stringResource(R.string.campaign_label),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = MapTheme.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = continueNode?.let { stringResource(R.string.journey_level_number, it.levelNumber) } ?: "",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = MapTheme.textMuted,
                )
                Spacer(modifier = Modifier.height(9.dp))

                // Campaign progress bar with percentage.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(state.campaignProgress * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MapTheme.textMuted,
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = stringResource(R.string.campaign_progress_levels, state.completedLevels, state.totalLevels),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = MapTheme.textMuted,
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // CONTINUE — the one prominent action on the screen.
            if (continueNode != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier =
                        Modifier
                            .pressScale(interaction, pressedScale = 0.93f),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(MapTheme.heroCtaTop, MapTheme.heroCtaBottom),
                                    ),
                                    RoundedCornerShape(50),
                                ).combinedClickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    onClick = { onContinue(continueNode) },
                                ).padding(horizontal = 20.dp, vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.journey_continue),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = MapTheme.heroCtaText,
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD BANNER (sticky) — badge, name, star chip, state
// ═══════════════════════════════════════════════════════════════════

private enum class WorldBannerState { LOCKED, ACTIVE, COMPLETE }

@Composable
private fun WorldBanner(
    section: WorldSection,
    state: MapUiState,
    isCurrentWorld: Boolean,
    modifier: Modifier = Modifier,
) {
    // A world is locked while its first gate level is still locked.
    val bannerState =
        when {
            section.isComplete -> WorldBannerState.COMPLETE
            state.nodeState(section.nodes.first().level.id).isUnlocked -> WorldBannerState.ACTIVE
            else -> WorldBannerState.LOCKED
        }
    val accent =
        when (bannerState) {
            WorldBannerState.COMPLETE -> MapTheme.ribbonGold
            WorldBannerState.ACTIVE -> section.theme.accent
            WorldBannerState.LOCKED -> MapTheme.worldBadgeLocked
        }
    val maxWorldStars = section.levelCount * 3

    Column(
        modifier = modifier.alpha(if (bannerState == WorldBannerState.LOCKED) 0.72f else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ── Badge row: diamond number + status chip + star chip ──────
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
                                    listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.45f)),
                                ),
                                RoundedCornerShape(7.dp),
                            ).border(1.dp, accent.copy(alpha = 0.9f), RoundedCornerShape(7.dp)),
                )
                Text(
                    text = "${section.theme.number}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (bannerState == WorldBannerState.LOCKED) {
                            MapTheme.textMuted
                        } else {
                            Color(0xFF10142A)
                        },
                )
            }

            // Status chip.
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            ) {
                Text(
                    text =
                        when (bannerState) {
                            WorldBannerState.COMPLETE -> stringResource(R.string.world_complete_badge)
                            WorldBannerState.ACTIVE -> stringResource(R.string.world_active_badge)
                            WorldBannerState.LOCKED ->
                                stringResource(R.string.world_header, section.theme.number)
                        },
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = accent.copy(alpha = 0.95f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            // Per-world star tally (hidden while locked — no spoilers).
            if (bannerState != WorldBannerState.LOCKED) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NightElevated.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MapTheme.starFilled.copy(alpha = 0.3f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.star_filled),
                            fontSize = 9.sp,
                            color = MapTheme.starFilled,
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.world_stars_chip, section.totalStars, maxWorldStars),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MapTheme.textPrimary,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = section.theme.name,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            color =
                MapTheme.textPrimary.copy(
                    alpha = if (isCurrentWorld && bannerState != WorldBannerState.LOCKED) 1f else 0.75f,
                ),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text =
                if (bannerState == WorldBannerState.LOCKED) {
                    stringResource(R.string.world_locked_hint)
                } else {
                    section.theme.subtitle
                },
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
            color = MapTheme.textMuted.copy(alpha = 0.85f),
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
                                        accent
                                    } else {
                                        MapTheme.textMuted.copy(alpha = 0.22f)
                                    },
                                shape = RoundedCornerShape(50),
                            ),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// WORLD MAP SECTION — progress-aware path + node buttons + Milo
// ═══════════════════════════════════════════════════════════════════

private val MILO_HEADROOM = 64.dp
private val NODE_TOUCH = 60.dp
private val NODE_FOOTER = 22.dp // star row / PLAY pill below the circle

/** Draw-phase value providers for the map's scroll/entry motion. */
private data class MapMotion(
    val entryProgress: () -> Float,
    val parallax: () -> Float,
)

@Composable
private fun WorldMapSection(
    section: WorldSection,
    state: MapUiState,
    reducedMotion: Boolean,
    motion: MapMotion,
    onNodeTap: (MapNode) -> Unit,
    onNodeLongPress: (MapNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nodeSpacing = MapTheme.nodeSpacing
    val amplitude = MapTheme.pathAmplitude
    val canvasHeight = MILO_HEADROOM + nodeSpacing * section.levelCount + NODE_FOOTER + 16.dp
    val containsCurrent = section.index == state.currentWorldIndex
    val worldLocked = !state.nodeState(section.nodes.first().level.id).isUnlocked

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

    // Deterministic per-world diorama, built once per size.
    val density = LocalDensity.current
    val sceneryHeightPx = with(density) { canvasHeight.toPx() }

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (worldLocked) 0.5f else 1f)
                .height(canvasHeight),
    ) {
        val halfWidth = maxWidth / 2
        val sceneryWidthPx = with(density) { maxWidth.toPx() }
        val scenery =
            remember(section.index, sceneryWidthPx, sceneryHeightPx) {
                buildWorldScenery(section.index, sceneryWidthPx, sceneryHeightPx)
            }

        // ── Scenery + progress-aware path ───────────────────────────
        Canvas(
            modifier =
                Modifier
                    .matchParentSize()
                    .alpha(0.95f),
        ) {
            val densityPx = MILO_HEADROOM.toPx()
            val spacingPx = nodeSpacing.toPx()
            val amplitudePx = amplitude.toPx()
            val cx = size.width / 2f

            // Atmospheric zone tint.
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

            // Layered world diorama with scroll parallax.
            drawWorldScenery(
                scenery = scenery,
                accent = section.theme.accent,
                breath = breathState?.value,
                parallax = motion.parallax(),
            )

            val points =
                section.nodes.map { node ->
                    Offset(
                        cx + node.xRatio * amplitudePx,
                        densityPx + spacingPx / 2f + node.indexInWorld * spacingPx,
                    )
                }
            // A segment counts as conquered when its starting node is done.
            val segmentDone =
                section.nodes.dropLast(1).map { node ->
                    state.nodeState(node.level.id).isCompleted
                }
            drawJourneyPath(points, segmentDone)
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
                entryProgress = motion.entryProgress,
                onUnlockedTap = onNodeTap,
                onLockedTap = onNodeTap,
                onLongPress = onNodeLongPress,
                modifier = Modifier.offset(x = x, y = y),
            )
        }

        // ── Milo bobs beside the current level ──────────────────────
        if (containsCurrent) {
            val currentNode =
                section.nodes.firstOrNull {
                    it.level.id == state.currentNodeId
                }
            if (currentNode != null) {
                val miloX = halfWidth + amplitude * currentNode.xRatio - 26.dp
                val miloY =
                    MILO_HEADROOM + nodeSpacing * currentNode.indexInWorld +
                        nodeSpacing / 2 - NODE_TOUCH / 2 - 44.dp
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

private enum class NodeVisualState { LOCKED, AVAILABLE, CURRENT, COMPLETED, PERFECT }

@Composable
private fun MapNodeButton(
    node: MapNode,
    nodeState: MapNodeState,
    isCurrent: Boolean,
    breathPhase: State<Float>?,
    entryProgress: () -> Float,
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
                    breath = breath?.value ?: 0f,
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

        // Footer: PLAY pill under the current node, stars under solved ones.
        when {
            isCurrent -> {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MapTheme.playPillBg,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.node_play_hint),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = MapTheme.playPillText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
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
 * is a quiet dashed line. Milestone sparkles mark the middle of every
 * conquered stretch.
 */
private fun DrawScope.drawJourneyPath(
    points: List<Offset>,
    segmentDone: List<Boolean>,
) {
    if (points.size < 2) return

    // Soft under-glow along the whole route.
    drawPath(
        path = buildWindingPath(points),
        MapTheme.pathGlow.copy(alpha = 0.12f),
        style = Stroke(width = MapTheme.pathGlowWidth.toPx(), cap = StrokeCap.Round),
    )

    // Segment-by-segment: history is gold, the future is dashed slate.
    for (i in 0 until points.size - 1) {
        val segPath =
            buildWindingPath(listOf(points[i], points[i + 1]))
        if (segmentDone.getOrElse(i) { false }) {
            drawPath(
                segPath,
                brush =
                    Brush.linearGradient(
                        listOf(MapTheme.pathProgressGlow, MapTheme.pathProgress),
                        start = points[i],
                        end = points[i + 1],
                    ),
                style = Stroke(width = MapTheme.pathStrokeWidth.toPx(), cap = StrokeCap.Round),
            )
            // Milestone sparkle at the segment midpoint.
            val mid =
                Offset(
                    (points[i].x + points[i + 1].x) / 2f,
                    (points[i].y + points[i + 1].y) / 2f,
                )
            drawSparkle(mid, size = 5.dp.toPx(), color = MapTheme.sparkleGold)
        } else {
            drawPath(
                segPath,
                MapTheme.pathFuture,
                style =
                    Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect =
                            PathEffect.dashPathEffect(
                                floatArrayOf(7.dp.toPx(), 7.dp.toPx()),
                                0f,
                            ),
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
    state: NodeVisualState,
    breath: Float,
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

    // Current node: two expanding halo rings driven by the ambient breath.
    if (state == NodeVisualState.CURRENT) {
        val phase = (breath % 1f)
        drawCircle(
            MapTheme.nodeCurrent.copy(alpha = 0.22f * (1f - phase)),
            radius * (1.15f + 0.45f * phase),
            c,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(MapTheme.nodeCurrent.copy(alpha = 0.10f), radius * 1.45f, c)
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

    // Perfect nodes wear a gold ring and a tiny crown.
    if (state == NodeVisualState.PERFECT) {
        drawCircle(
            MapTheme.ribbonGold.copy(alpha = 0.9f),
            radius + 2.dp.toPx(),
            c,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCrown(
            center = Offset(c.x, c.y - radius - 5.dp.toPx()),
            width = radius * 0.7f,
            color = MapTheme.ribbonGold,
        )
    }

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

/** Tiny three-spike crown — the mark of a 3-star level. */
private fun DrawScope.drawCrown(
    center: Offset,
    width: Float,
    color: Color,
) {
    val h = width * 0.62f
    val path =
        Path().apply {
            moveTo(center.x - width / 2f, center.y + h / 2f)
            lineTo(center.x - width / 2f, center.y - h / 4f)
            lineTo(center.x - width / 4f, center.y + h * 0.05f)
            lineTo(center.x, center.y - h / 2f)
            lineTo(center.x + width / 4f, center.y + h * 0.05f)
            lineTo(center.x + width / 2f, center.y - h / 4f)
            lineTo(center.x + width / 2f, center.y + h / 2f)
            close()
        }
    drawPath(path, color)
}

/** Small four-point sparkle used as a path milestone. */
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
        // Milo bobs gently above the current node.
        val bob = abs(sin(swayValue * PI.toFloat() * 2)) * radius * 0.14f
        val cy = size.height * 0.58f - bob
        val breath = 1f + 0.02f * sin(breathValue * PI.toFloat() * 2)
        val sway = sin(swayValue * PI.toFloat() * 2).toFloat() * 0.15f

        // Pointer: a small triangle nudging the player toward the node.
        val pointerBase = Offset(cx, size.height * 0.86f)
        drawPath(
            Path().apply {
                moveTo(pointerBase.x - radius * 0.22f, pointerBase.y - radius * 0.28f)
                lineTo(pointerBase.x + radius * 0.22f, pointerBase.y - radius * 0.28f)
                lineTo(pointerBase.x, pointerBase.y + radius * 0.1f)
                close()
            },
            miloBody.copy(alpha = 0.85f),
        )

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
            border = BorderStroke(1.dp, OutlineSoft),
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
                            border = BorderStroke(1.dp, OutlineSoft.copy(alpha = 0.7f)),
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
            border = BorderStroke(1.dp, OutlineSoft),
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
                    border = BorderStroke(1.dp, MapTheme.starFilled.copy(alpha = 0.35f)),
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
