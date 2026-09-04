package com.littlebridge.turn.presentation.characters

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.monetization.entitlement.EntitlementType
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.character.CharacterId
import com.littlebridge.turn.ui.character.drawCharacterPortrait
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlin.random.Random
import kotlinx.coroutines.launch

private val miloPupil = Color(0xFF141830)

// Cosmic palette (reference: "character constellation").
private val CosmicTop = Color(0xFF241A3E)
private val CosmicBottom = Color(0xFF0D0A1F)
private val CardSurfaceDeep = Color(0xFF1A1330)
private val EquipTeal = Color(0xFF3ED6A0)
private val EquipPink = Color(0xFFFF5E9E)
private val GemPurple = Color(0xFFB76BFF)
private val NebulaPink = Color(0xFFE0509A)

/**
 * The collection's rainbow: every character owns a vivid hue so the
 * roster reads as a set of collectible treasures. Locked cards dim the
 * hue; unlocking floods the card with the character's color.
 */
private fun characterAccent(character: CharacterId): Color =
    when (character) {
        CharacterId.CLASSIC_BALL -> Color(0xFFFF6B8A)
        CharacterId.MILO -> Color(0xFFFF5E7E)
        CharacterId.WISP -> Color(0xFFB39AF5)
        CharacterId.SPROUT -> Color(0xFF8FE86A)
        CharacterId.BOUNCE -> Color(0xFFFFD166)
        CharacterId.MAGMA -> Color(0xFFFF8A5E)
        CharacterId.FROST -> Color(0xFF8ADCF0)
        CharacterId.GLOOP -> Color(0xFF6FD66F)
        CharacterId.NOVA -> Color(0xFFFFE08A)
        CharacterId.UMBRA -> Color(0xFF4A5578)
        CharacterId.BIT -> Color(0xFF7A96F5)
        CharacterId.BUMBLE -> Color(0xFFF0C75E)
        CharacterId.BUBBLES -> Color(0xFF63D9C8)
        CharacterId.ASTRA -> Color(0xFFD07AF0)
    }

/**
 * The character collection ("cosmic constellation" redesign).
 *
 * Not a store — a constellation of little inhabitants of the TURN world.
 * Owned characters equip on tap; locked slots stay quiet mysteries that
 * unlock through a rewarded ad. Every character is mechanically identical
 * in gameplay (cosmetics only).
 *
 * Layout: a fullscreen cosmic backdrop with a glowing podium hero, then a
 * responsive adaptive grid — three columns on narrow phones, up to five on
 * wide ones — so the roster never clips horizontally.
 */
@Composable
fun CharactersScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val soundManager = context.turnApp.soundManager
    val haptics = remember { HapticsManager(context) }
    val settingsRepository = remember(context) { SettingsRepository(context) }
    val adsManager = remember(context) { context.turnApp.adsManager }
    val monetizationManager = remember(context) { context.turnApp.monetizationManager }
    val isPremium by monetizationManager.entitlementType.collectAsState(
        initial = EntitlementType.NONE,
    )
    val selectedRaw by settingsRepository.selectedCharacter.collectAsState(initial = "CLASSIC_BALL")
    val selected = CharacterId.from(selectedRaw)
    val adUnlocked by settingsRepository.adUnlockedCharacters.collectAsState(initial = emptyMap())

    // Read preloaded character configs (zero API calls at screen open).
    // Falls back to local enum defaults when backend is unreachable.
    val preloader = remember(context) { context.turnApp.backendPreloader }
    val backendCharacters: Map<String, com.littlebridge.turn.data.backend.BackendCharacter> by remember {
        mutableStateOf(
            if (preloader.isReady) {
                preloader.characters.filter { it.isActive }.associateBy { it.id }
            } else {
                emptyMap()
            },
        )
    }

    // Tick every second for countdown display
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }

    // Toast message state
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var adInProgress by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Reset selected character if its ad-unlock expired while away
    LaunchedEffect(Unit) {
        settingsRepository.cleanupExpiredSelection()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicBackdrop()

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            CharactersHeader(
                onBack = {
                    soundManager.back()
                    onBackClick()
                },
            )

            Spacer(modifier = Modifier.height(4.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                state = rememberLazyGridState(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                // ── Hero podium ─────────────────────────────────────
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HeroPodium(
                        selected = selected,
                        adExpiry = adUnlocked[selected.name],
                        now = now,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // ── Collection header ───────────────────────────────
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 0.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            drawSparkleGlyph(
                                center = Offset(size.width / 2f, size.height / 2f),
                                size = size.width * 0.42f,
                                color = GemPurple,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.characters_collection),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = Snow,
                            modifier = Modifier.weight(1f),
                        )
                        val unlockedCount =
                            CharacterId.entries.count { character ->
                                val backendChar = backendCharacters[character.name]
                                val isFree = backendChar?.unlockType == "free" || (backendChar == null && character.unlocked)
                                isFree || adUnlocked.containsKey(character.name) ||
                                    isPremium == EntitlementType.PREMIUM
                            }
                        Text(
                            text = "$unlockedCount / ${CharacterId.entries.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Snow,
                        )
                        Text(
                            text = " " + stringResource(R.string.characters_unlocked_suffix),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp,
                            color = Color(0xFF8E85AD),
                        )
                    }
                }

                // ── Roster ──────────────────────────────────────────
                // Use backend character ordering if available; fall back to enum order.
                val roster = if (backendCharacters.isNotEmpty()) {
                    CharacterId.entries.sortedBy { character ->
                        backendCharacters[character.name]?.sortOrder ?: Int.MAX_VALUE
                    }
                } else {
                    CharacterId.entries
                }
                items(
                    count = roster.size,
                    key = { index -> roster[index].name },
                ) { index ->
                    val character = roster[index]
                    val backendChar = backendCharacters[character.name]
                    val adExpiry = adUnlocked[character.name]
                    // Backend unlock type overrides local enum: "free" characters are always
                    // unlocked; "premium" characters require premium; "rewarded_ad" uses ad flow.
                    val isFree = backendChar?.unlockType == "free" || (backendChar == null && character.unlocked)
                    val isPremiumOnly = backendChar?.unlockType == "premium"
                    val owned = isFree || adExpiry != null ||
                        isPremium == EntitlementType.PREMIUM ||
                        (isPremiumOnly && isPremium == EntitlementType.PREMIUM)
                    val equipped = character == selected
                    CollectionCard(
                        character = character,
                        owned = owned,
                        equipped = equipped,
                        canUnlockViaAd = !owned && isPremium != EntitlementType.PREMIUM &&
                            (backendChar?.unlockType == "rewarded_ad" || (backendChar == null && !character.unlocked)),
                        adTimeLeftMs = adExpiry?.let { it - now },
                        onClick = {
                            soundManager.toggle()
                            haptics.target()
                            scope.launch {
                                settingsRepository.setSelectedCharacter(character.name)
                            }
                        },
                        onWatchAd = {
                            if (adInProgress) return@CollectionCard
                            adInProgress = true
                            soundManager.tap()
                            scope.launch {
                                try {
                                    adsManager.showRewarded(
                                        placement = com.littlebridge.turn.data.ads.core.AdPlacement.CHARACTER_UNLOCK,
                                        onReward = {
                                            scope.launch {
                                                settingsRepository.unlockCharacterAd(character.name, 3)
                                                toastMessage = "${character.displayName} unlocked for 3 hours!"
                                            }
                                        },
                                        onDismissed = { adInProgress = false },
                                        onFailed = { adInProgress = false },
                                    )
                                } catch (e: Exception) {
                                    adInProgress = false
                                }
                            }
                        },
                    )
                }

                // ── Info banner ─────────────────────────────────────
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CollectionInfoBanner(modifier = Modifier.padding(top = 8.dp))
                }

                // ── Ad ──────────────────────────────────────────────
                if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        com.littlebridge.turn.data.ads.ui.AdsBanner(
                            placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                        )
                    }
                }
            }
        }

        // Toast-style message for unlock confirmation
        toastMessage?.let { message ->
            Snackbar(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                action = {
                    TextButton(onClick = { toastMessage = null }) {
                        Text("OK", color = Mint)
                    }
                },
            ) {
                Text(message)
            }
            LaunchedEffect(message) {
                kotlinx.coroutines.delay(3000)
                toastMessage = null
            }
        }
    }
}

/** Screen header: back control, title and the gem currency chip. */
@Composable
private fun CharactersHeader(onBack: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val backInteraction = rememberPressInteraction()
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.08f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 4.dp,
            modifier =
                Modifier
                    .size(46.dp)
                    .pressScale(backInteraction, pressedScale = 0.9f),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            onClick = onBack,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    drawPath(
                        path =
                            Path().apply {
                                moveTo(w * 0.62f, h * 0.14f)
                                lineTo(w * 0.26f, h * 0.5f)
                                lineTo(w * 0.62f, h * 0.86f)
                            },
                        color = Snow,
                        style =
                            Stroke(
                                width = w * 0.16f,
                                cap = StrokeCap.Round,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round,
                            ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.characters_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = Snow,
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

// ═══════════════════════════════════════════════════════════════════
// COSMIC BACKDROP
// ═══════════════════════════════════════════════════════════════════

/** Deep-space environment: indigo sky, stars, planets, nebula glow. */
@Composable
private fun CosmicBackdrop() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush =
                Brush.verticalGradient(
                    listOf(CosmicTop, Color(0xFF141026), CosmicBottom),
                ),
        )

        // Deterministic star field.
        val random = Random(4242)
        val starCount = (w / 14f).toInt().coerceIn(30, 90)
        repeat(starCount) {
            val x = random.nextFloat() * w
            val y = random.nextFloat() * h * 0.7f
            val r = 0.8f + random.nextFloat() * 1.6f
            drawCircle(Color.White.copy(alpha = 0.12f + random.nextFloat() * 0.4f), r, Offset(x, y))
        }

        // Two distant planets.
        drawPlanet(Offset(w * 0.10f, h * 0.15f), w * 0.08f, Color(0xFF6E4A9E))
        drawPlanet(Offset(w * 0.90f, h * 0.15f), w * 0.055f, Color(0xFF5A3E8E))

        // Pink nebula glow behind the podium.
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(NebulaPink.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.22f),
                    radius = w * 0.55f,
                ),
            radius = w * 0.75f,
            center = Offset(w * 0.5f, h * 0.28f),
        )
    }
}


private fun DrawScope.drawPlanet(
    center: Offset,
    radius: Float,
    base: Color,
) {
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(base.copy(alpha = 0.55f), Color.Transparent),
                center = center,
                radius = radius * 1.6f,
            ),
        radius = radius,
        center = center,
    )
    drawCircle(Color(0xFF3A2A5E).copy(alpha = 0.85f), radius * 0.62f, center)
    drawCircle(
        color = Color.White.copy(alpha = 0.10f),
        radius = radius * 0.16f,
        center = center - Offset(radius * 0.3f, radius * 0.3f),
    )
}

// ═══════════════════════════════════════════════════════════════════
// HERO PODIUM — equipped inhabitant on a neon-lit slab
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun HeroPodium(
    selected: CharacterId,
    adExpiry: Long?,
    now: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.BottomCenter) {
            PodiumCanvas(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .size(width = 210.dp, height = 84.dp),
            )
            CharacterPortrait(
                character = selected,
                animate = true,
                modifier = Modifier.size(150.dp),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selected.displayName.uppercase(),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = Snow,
        )
        Spacer(modifier = Modifier.height(6.dp))
        // EQUIPPED pill — teal outline with a check.
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, EquipTeal),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(10.dp)) {
                    val w = size.width
                    val h = size.height
                    drawLine(
                        color = EquipTeal,
                        start = Offset(w * 0.12f, h * 0.52f),
                        end = Offset(w * 0.4f, h * 0.86f),
                        strokeWidth = w * 0.2f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = EquipTeal,
                        start = Offset(w * 0.38f, h * 0.82f),
                        end = Offset(w * 0.88f, h * 0.16f),
                        strokeWidth = w * 0.22f,
                        cap = StrokeCap.Round,
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.characters_equipped),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = EquipTeal,
                )
            }
        }

        // Countdown timer for ad-unlocked equipped character
        AdUnlockCountdown(adExpiry = adExpiry, now = now)
        Spacer(modifier = Modifier.height(6.dp))
    }
}

/** Countdown label for an ad-unlocked equipped character. */
@Composable
private fun AdUnlockCountdown(adExpiry: Long?, now: Long) {
    val timeLeft = adExpiry ?: return
    if (timeLeft <= now) return
    val hours = (timeLeft - now) / 3_600_000
    val minutes = ((timeLeft - now) % 3_600_000) / 60_000
    val seconds = ((timeLeft - now) % 60_000) / 1000
    val timerText =
        if (hours > 0) {
            String.format("%dh %02dm %02ds left", hours, minutes, seconds)
        } else {
            String.format("%dm %02ds left", minutes, seconds)
        }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = timerText,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = EquipTeal.copy(alpha = 0.85f),
    )
}

/** Dark slab with a pink/cyan neon sweep ring and an under-glow. */
@Composable
private fun PodiumCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.62f
        val rx = size.width * 0.40f
        // Under-glow.
        drawOval(
            brush =
                Brush.radialGradient(
                    colors = listOf(NebulaPink.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = rx * 1.5f,
                ),
            topLeft = Offset(cx - rx * 1.3f, cy - rx * 0.30f),
            size = Size(rx * 2f, rx * 0.7f),
        )
        // Podium body.
        drawOval(
            brush =
                Brush.verticalGradient(listOf(Color(0xFF2A1F3E), Color(0xFF120C24))),
            topLeft = Offset(cx - rx, cy),
            size = Size(rx * 2f, rx * 0.42f),
        )
        // Neon ring.
        drawOval(
            brush =
                Brush.sweepGradient(
                    listOf(EquipPink, Color(0xFF63D9F0), EquipPink),
                    center = Offset(cx, cy),
                ),
            topLeft = Offset(cx - rx, cy - rx * 0.17f),
            size = Size(rx * 2f, rx * 0.34f),
            style = Stroke(width = 3.5.dp.toPx()),
        )
        drawOval(
            color = EquipPink.copy(alpha = 0.25f),
            topLeft = Offset(cx - rx * 1.08f, cy - rx * 0.22f),
            size = Size(rx * 2f, rx * 0.64f),
            style = Stroke(width = 6.dp.toPx()),
        )
    }
}

@Composable
private fun CollectionCard(
    character: CharacterId,
    owned: Boolean,
    equipped: Boolean,
    canUnlockViaAd: Boolean = false,
    adTimeLeftMs: Long? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onWatchAd: () -> Unit = {},
) {
    val interaction = rememberPressInteraction()
    val accent = characterAccent(character)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurfaceDeep,
        shadowElevation = 3.dp,
        modifier =
            modifier
                .pressScale(interaction, pressedScale = 0.95f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = {
                        if (owned) {
                            onClick()
                        } else if (canUnlockViaAd) {
                            onWatchAd()
                        }
                    },
                ),
    ) {
        Box {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    listOf(
                                        accent.copy(alpha = if (owned) 0.30f else 0.12f),
                                        CardSurfaceDeep.copy(alpha = 0.95f),
                                    ),
                                ),
                        ),
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(contentAlignment = Alignment.Center) {
                    if (owned) {
                        // Soft glow behind owned portraits.
                        Canvas(modifier = Modifier.size(64.dp)) {
                            drawCircle(
                                brush =
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                accent.copy(alpha = 0.45f),
                                                Color.Transparent,
                                            ),
                                        center = center,
                                        radius = size.maxDimension / 2f,
                                    ),
                                radius = size.maxDimension / 2f,
                                center = center,
                            )
                        }
                    }
                    CharacterPortrait(
                        character = character,
                        animate = owned,
                        modifier = Modifier.size(52.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (owned) character.displayName else stringResource(R.string.characters_locked_name),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (owned) Snow else Color(0xFFB3A8CC),
                    maxLines = 1,
                )
                val status =
                    when {
                        equipped -> stringResource(R.string.characters_equipped)
                        character == CharacterId.CLASSIC_BALL -> stringResource(R.string.characters_status_free)
                        owned -> stringResource(R.string.characters_status_tap_to_equip)
                        else -> stringResource(R.string.ad_watch_unlock)
                    }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    if (!owned) {
                        // Play glyph — the unlock is a rewarded ad.
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(7.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path =
                                    Path().apply {
                                        moveTo(w * 0.15f, h * 0.05f)
                                        lineTo(w * 0.95f, h * 0.5f)
                                        lineTo(w * 0.15f, h * 0.95f)
                                        close()
                                    },
                                color = Mint.copy(alpha = 0.9f),
                            )
                        }
                        Spacer(modifier = Modifier.width(3.dp))
                    }
                    Text(
                        text = status.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color =
                            when {
                                equipped -> EquipTeal
                                owned -> EquipPink
                                else -> Mint.copy(alpha = 0.9f)
                            },
                    )
                }
                // Time left on an ad-unlocked character.
                if (adTimeLeftMs != null && adTimeLeftMs > 0) {
                    val hours = adTimeLeftMs / 3_600_000
                    val minutes = (adTimeLeftMs % 3_600_000) / 60_000
                    Text(
                        text = if (hours > 0) "${hours}h ${minutes}m left" else "${minutes}m left",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Mint.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
            // Padlock for locked slots.
            if (!owned) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(10.dp)) {
                            val w = size.width
                            val h = size.height
                            drawPath(
                                path =
                                    Path().apply {
                                        moveTo(w * 0.28f, h * 0.52f)
                                        lineTo(w * 0.28f, h * 0.38f)
                                        cubicTo(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.14f, w * 0.72f, h * 0.38f)
                                        lineTo(w * 0.72f, h * 0.52f)
                                    },
                                color = Color.White.copy(alpha = 0.9f),
                                style = Stroke(width = w * 0.16f, cap = StrokeCap.Round),
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.95f),
                                topLeft = Offset(w * 0.18f, h * 0.46f),
                                size = Size(w * 0.6f, h * 0.44f),
                                cornerRadius = CornerRadius(w * 0.12f),
                            )
                        }
                    }
                }
            }
            // Gradient border drawn over the card edges.
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .border(
                            width = 1.5.dp,
                            brush =
                                when {
                                    equipped ->
                                        Brush.linearGradient(listOf(EquipTeal, Color(0xFF63D9F0)))
                                    owned ->
                                        Brush.linearGradient(listOf(accent, EquipPink))
                                    else ->
                                        Brush.linearGradient(
                                            listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                                        )
                                },
                            shape = RoundedCornerShape(16.dp),
                        ),
            )
        }

    }
}

/** Compass medallion + the "cosmetics only" note, with a mini vista. */
@Composable
private fun CollectionInfoBanner(modifier: Modifier = Modifier) {
    val hint = stringResource(R.string.characters_hint)
    val lines = hint.split("\n")
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF2A1F45),
        border = androidx.compose.foundation.BorderStroke(1.dp, GemPurple.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            CompassBadge()
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lines.getOrElse(0) { "" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Snow,
                )
                Text(
                    text = lines.getOrElse(1) { "" },
                    fontSize = 11.sp,
                    color = Color(0xFFB3A8CC),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            // Mini landscape vignette.
            Canvas(modifier = Modifier.size(width = 72.dp, height = 44.dp)) {
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            listOf(Color(0xFFB76BFF).copy(alpha = 0.55f), Color(0xFFE8654F).copy(alpha = 0.6f)),
                        ),
                )
                drawCircle(
                    color = Color(0xFFFFE9B8).copy(alpha = 0.85f),
                    radius = size.width * 0.09f,
                    center = Offset(size.width * 0.72f, size.height * 0.34f),
                )
                drawPath(
                    path =
                        Path().apply {
                            moveTo(0f, size.height)
                            lineTo(0f, size.height * 0.72f)
                            quadraticBezierTo(
                                size.width * 0.5f,
                                size.height * 0.40f,
                                size.width,
                                size.height * 0.80f,
                            )
                            lineTo(size.width, size.height)
                            close()
                        },
                    color = Color(0xFF2E1B3E).copy(alpha = 0.92f),
                )
            }
        }
    }
}

/** Compass medallion in a purple gradient ring. */
@Composable
private fun CompassBadge() {
    Box(
        modifier =
            Modifier
                .size(40.dp)
                .background(
                    brush =
                        Brush.linearGradient(
                            listOf(Color(0xFFB76BFF), Color(0xFF7C4FD0)),
                        ),
                    shape = CircleShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = w * 0.42f,
                center = Offset(w / 2f, h / 2f),
                style = Stroke(width = w * 0.08f),
            )
            drawPath(
                path =
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.16f)
                        lineTo(w * 0.62f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.8f)
                        lineTo(w * 0.38f, h * 0.5f)
                        close()
                    },
                color = Color(0xFFFF5E7E),
            )
            drawCircle(Color.White, w * 0.07f, Offset(w * 0.5f, h * 0.5f))
        }
    }
}

/** Small four-point sparkle used beside section titles. */
private fun DrawScope.drawSparkleGlyph(
    center: Offset,
    size: Float,
    color: Color,
) {
    val path =
        Path().apply {
            moveTo(center.x, center.y - size)
            quadraticBezierTo(
                center.x + size * 0.18f,
                center.y - size * 0.18f,
                center.x + size,
                center.y,
            )
            quadraticBezierTo(center.x + size * 0.18f, center.y + size * 0.18f, center.x, center.y + size)
            quadraticBezierTo(center.x - size * 0.18f, center.y + size * 0.18f, center.x - size, center.y)
            quadraticBezierTo(center.x - size * 0.18f, center.y - size * 0.18f, center.x, center.y - size)
            close()
        }
    drawPath(path, color.copy(alpha = 0.85f))
}

private fun Color.lighten(factor: Float): Color =
    Color(
        red = (red * 1f + (1f - red) * factor).coerceAtMost(1f),
        green = (green * (1f + factor)).coerceAtMost(1f),
        blue = (blue * (1f + factor * 0.5f)).coerceAtMost(1f),
        alpha = alpha,
    )

private fun Color.darken(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)

/**
 * A living portrait: the classic glossy ball, or Milo blinking and
 * glancing around (doc: "idle → blink → look around"). The animation
 * clock is torn down while the app is not RESUMED or reduced motion is
 * on (perf task 1.5b) — static characters never request frames.
 */
@Composable
fun CharacterPortrait(
    character: CharacterId,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val transition = rememberAmbientTransition(enabled = animate && !reducedMotion, label = "portrait")
    val cycleState =
        transition?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 4500, easing = androidx.compose.animation.core.LinearEasing),
                ),
            label = "cycle",
        )
    val swayState =
        transition?.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 2600),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "sway",
        )

    Canvas(modifier = modifier) {
        // Rest at cycle=0.5: outside the blink window (a frozen Milo must
        // hold an open eye) and at the neutral sin() glance position.
        val cycle = cycleState?.value ?: 0.5f
        val sway = swayState?.value ?: 0f
        val r = size.minDimension * 0.26f
        val cx = size.width / 2
        val cy = size.height / 2 + r * 0.08f

        // Small slab under the inhabitant.
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(BoardSurface, Color(0xFF20253F))),
            topLeft = Offset(cx - r * 1.9f, cy + r * 0.9f),
            size = Size(r * 3.8f, r * 0.9f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r * 0.5f),
        )

        when (character) {
            CharacterId.CLASSIC_BALL -> {
                drawOval(
                    color = Color.Black.copy(alpha = 0.30f),
                    topLeft = Offset(cx - r * 0.95f, cy + r * 0.55f),
                    size = Size(r * 1.9f, r * 0.7f),
                )
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            *arrayOf(
                                0.0f to Coral.lighten(1.35f),
                                0.55f to Coral,
                                1.0f to Coral.darken(0.62f),
                            ),
                            center = Offset(cx - r * 0.35f, cy - r * 0.4f),
                            radius = r * 1.6f,
                        ),
                    radius = r,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = Snow.copy(alpha = 0.65f),
                    radius = r * 0.2f,
                    center = Offset(cx - r * 0.38f, cy - r * 0.42f),
                )
            }

            CharacterId.MILO -> {
                val blink = animate && (cycle % 1f) < 0.045f
                val lookX = if (animate) sway * r * 0.16f else 0f
                val lookY = if (animate) kotlin.math.sin(cycle * 6.2832f) * r * 0.08f else 0f

                drawOval(
                    color = Color.Black.copy(alpha = 0.30f),
                    topLeft = Offset(cx - r * 0.95f, cy + r * 0.55f),
                    size = Size(r * 1.9f, r * 0.7f),
                )
                // Ribbon hanging down, swaying.
                val ribbonBase = Offset(cx, cy - r * 0.85f)
                val ribbonEnd = Offset(cx + lookX * 1.2f, ribbonBase.y - r * 1.05f)
                val ribbonMid =
                    Offset(
                        (ribbonBase.x + ribbonEnd.x) / 2 + sway * r * 0.22f,
                        (ribbonBase.y + ribbonEnd.y) / 2,
                    )
                drawPath(
                    path =
                        Path().apply {
                            moveTo(ribbonBase.x, ribbonBase.y)
                            quadraticBezierTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
                        },
                    color = Coral.darken(0.72f),
                    style = Stroke(width = r * 0.16f, cap = StrokeCap.Round),
                )
                // Asymmetric soft body.
                drawOval(
                    brush =
                        Brush.radialGradient(
                            *arrayOf(
                                0.0f to Coral.lighten(1.32f),
                                0.55f to Coral,
                                1.0f to Coral.darken(0.60f),
                            ),
                            center = Offset(cx - r * 0.3f, cy - r * 0.42f),
                            radius = r * 1.7f,
                        ),
                    topLeft = Offset(cx - r * 1.06f, cy - r * 0.94f),
                    size = Size(r * 2.12f, r * 1.94f),
                )
                // One large eye.
                val eye = Offset(cx + lookX, cy - r * 0.12f + lookY)
                val eyeR = r * 0.52f
                if (blink) {
                    drawLine(
                        color = miloPupil,
                        start = Offset(eye.x - eyeR * 0.62f, eye.y),
                        end = Offset(eye.x + eyeR * 0.62f, eye.y),
                        strokeWidth = r * 0.08f,
                        cap = StrokeCap.Round,
                    )
                } else {
                    drawCircle(color = Snow, radius = eyeR, center = eye)
                    drawCircle(
                        color = miloPupil,
                        radius = eyeR * 0.52f,
                        center = Offset(eye.x + lookX * 1.6f, eye.y + lookY * 1.6f),
                    )
                    drawCircle(
                        color = Snow.copy(alpha = 0.9f),
                        radius = eyeR * 0.14f,
                        center = Offset(eye.x + lookX * 1.6f - eyeR * 0.16f, eye.y + lookY * 1.6f - eyeR * 0.18f),
                    )
                }
                drawCircle(
                    color = Snow.copy(alpha = 0.55f),
                    radius = r * 0.14f,
                    center = Offset(cx - r * 0.42f, cy - r * 0.52f),
                )
            }

            // The extended roster (task: 12 new characters) renders through
            // the shared creature renderer — the collection looks exactly
            // like the in-game companions, each with its own idle life.
            else ->
                drawCharacterPortrait(
                    id = character,
                    cx = cx,
                    cy = cy,
                    r = r,
                    cycle = cycle,
                    sway = sway,
                )
        }
    }
}
