package com.littlebridge.turn.presentation.characters

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.character.CharacterId
import com.littlebridge.turn.ui.character.drawCharacterPortrait
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.CharactersOrchardTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.launch

private val miloPupil = Color(0xFF141830)

/**
 * The collection's rainbow: every character owns a vivid hue so the
 * roster reads as a set of collectible treasures. Locked cards dim the
 * hue; unlocking floods the card with the character's color.
 */
private fun characterAccent(character: CharacterId): Color =
    when (character) {
        CharacterId.CLASSIC_BALL -> Color(0xFFC77BE8)
        CharacterId.MILO -> Color(0xFF7BF0C4)
        CharacterId.WISP -> Color(0xFF8ADCF0)
        CharacterId.SPROUT -> Color(0xFFC8E86A)
        CharacterId.BOUNCE -> Color(0xFFFFE08A)
        CharacterId.MAGMA -> Color(0xFFFF8A5E)
        CharacterId.FROST -> Color(0xFF6FE8FF)
        CharacterId.GLOOP -> Color(0xFF9AF08A)
        CharacterId.NOVA -> Color(0xFFFF8BD4)
        CharacterId.UMBRA -> Color(0xFFB39AF5)
        CharacterId.BIT -> Color(0xFF7A96F5)
        CharacterId.BUMBLE -> Color(0xFFF0C75E)
        CharacterId.BUBBLES -> Color(0xFF63D9C8)
        CharacterId.ASTRA -> Color(0xFFD07AF0)
    }

/**
 * The character collection (doc: "Character Menu").
 *
 * Not a store — a row of little inhabitants of the TURN world. Owned
 * characters equip on tap; locked slots stay quiet mysteries. Every
 * character is mechanically identical in gameplay (cosmetics only).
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
        initial = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
    )
    val selectedRaw by settingsRepository.selectedCharacter.collectAsState(initial = "CLASSIC_BALL")
    val selected = CharacterId.from(selectedRaw)
    val adUnlocked by settingsRepository.adUnlockedCharacters.collectAsState(initial = emptyMap())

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
    TurnBackground(palette = CharactersOrchardTheme) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Surface(
                    shape = CircleShape,
                    color = NightElevated.copy(alpha = 0.85f),
                    shadowElevation = 4.dp,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .pressScale(backInteraction),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Snow,
                        modifier =
                            Modifier
                                .padding(12.dp)
                                .clickable(
                                    interactionSource = backInteraction,
                                    indication = null,
                                ) {
                                    soundManager.back()
                                    onBackClick()
                                },
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.characters_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Snow,
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(46.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Interactive showcase: the equipped inhabitant on its slab,
            // breathing and looking around (doc: "character preview").
            CharacterPortrait(
                character = selected,
                animate = true,
                modifier = Modifier.size(150.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = selected.displayName.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = Snow,
            )
            Text(
                text = stringResource(R.string.characters_equipped),
                style = MaterialTheme.typography.labelMedium,
                color = Mint,
            )

            // Countdown timer for ad-unlocked equipped character
            val equippedAdExpiry = adUnlocked[selected.name]
            if (equippedAdExpiry != null) {
                val timeLeft = equippedAdExpiry - now
                if (timeLeft > 0) {
                    val hours = timeLeft / 3_600_000
                    val minutes = (timeLeft % 3_600_000) / 60_000
                    val seconds = (timeLeft % 60_000) / 1000
                    val timerText = if (hours > 0) {
                        String.format("%dh %02dm %02ds left", hours, minutes, seconds)
                    } else {
                        String.format("%dm %02ds left", minutes, seconds)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Mint.copy(alpha = 0.8f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.characters_collection),
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Two rows of seven: the full roster fits without a scroller.
            CharacterId.entries.chunked(7).forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    row.forEach { character ->
                        val adExpiry = adUnlocked[character.name]
                        val owned = character.unlocked || adExpiry != null ||
                            isPremium == com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM
                        val equipped = character == selected
                        CollectionCard(
                            character = character,
                            owned = owned,
                            equipped = equipped,
                            canUnlockViaAd = !owned && isPremium != com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM,
                            adTimeLeftMs = adExpiry?.let { it - now },
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (!owned) return@CollectionCard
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
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.characters_hint),
                style = MaterialTheme.typography.bodySmall,
                color = Mist,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                com.littlebridge.turn.data.ads.ui.AdsBanner(
                    placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                )
            }
        }
    }

    // Toast-style message for unlock confirmation
    toastMessage?.let { message ->
        Snackbar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            action = {
                androidx.compose.material3.TextButton(onClick = { toastMessage = null }) {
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
    } // Box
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
    // Every character owns a hue — cards read as a colorful collection,
    // not a grid of identical blue tiles.
    val accent = characterAccent(character)
    val border =
        when {
            equipped -> Mint.copy(alpha = 0.7f)
            owned -> accent.copy(alpha = 0.55f)
            canUnlockViaAd -> Mint.copy(alpha = 0.4f)
            else -> OutlineSoft.copy(alpha = 0.5f)
        }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .pressScale(interaction, pressedScale = 0.96f)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = true,
                    onClick = {
                        android.util.Log.d("CharactersScreen", "card tapped: owned=$owned canUnlock=$canUnlockViaAd char=${character.name}")
                        if (owned) onClick()
                        else if (canUnlockViaAd) onWatchAd()
                        else android.util.Log.d("CharactersScreen", "no action for ${character.name}")
                    },
                ),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, border, RoundedCornerShape(20.dp)),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    listOf(
                                        accent.copy(alpha = if (owned) 0.34f else 0.14f),
                                        NightElevated.copy(alpha = if (owned) 0.92f else 0.55f),
                                    ),
                                ),
                        ).padding(vertical = 14.dp),
            ) {
                CharacterPortrait(
                    character = character,
                    animate = owned,
                    modifier = Modifier.size(52.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (owned) character.displayName else stringResource(R.string.characters_locked_name),
            style = MaterialTheme.typography.labelLarge,
            color = if (owned) Snow else Mist.copy(alpha = 0.6f),
        )
        val status =
            when {
                equipped -> stringResource(R.string.characters_equipped)
                character == CharacterId.CLASSIC_BALL -> stringResource(R.string.characters_status_free)
                owned -> stringResource(R.string.characters_status_tap_to_equip)
                canUnlockViaAd -> stringResource(R.string.ad_watch_unlock)
                else -> stringResource(R.string.characters_status_locked)
            }
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color =
                when {
                    equipped -> Mint
                    canUnlockViaAd -> Mint.copy(alpha = 0.8f)
                    owned -> Mist
                    else -> Mist.copy(alpha = 0.5f)
                },
        )
        // Countdown timer for ad-unlocked characters (always visible)
        if (adTimeLeftMs != null && adTimeLeftMs > 0) {
            val hours = adTimeLeftMs / 3_600_000
            val minutes = (adTimeLeftMs % 3_600_000) / 60_000
            val timerText = if (hours > 0) "${hours}h ${minutes}m left" else "${minutes}m left"
            Text(
                text = timerText,
                style = MaterialTheme.typography.labelSmall,
                color = Mint.copy(alpha = 0.7f),
            )
        }
    }
}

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

private fun Color.lighten(factor: Float): Color =
    Color(
        red = (red * factor).coerceAtMost(1f),
        green = (green * factor).coerceAtMost(1f),
        blue = (blue * factor).coerceAtMost(1f),
        alpha = alpha,
    )

private fun Color.darken(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)
