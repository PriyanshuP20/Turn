package com.littlebridge.turn.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.PersistedGameState
import com.littlebridge.turn.app.TurnApplication
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GoogleSignInResult
import com.littlebridge.turn.data.custom.CustomLevelRepository
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.PendingGameStore
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.domain.generate.LevelGenerator
import com.littlebridge.turn.domain.generate.SeedCodec
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.presentation.endless.endlessStackedModifiers
import com.littlebridge.turn.presentation.endless.generateSolvableWith
import com.littlebridge.turn.presentation.game.components.ConsumeInputScrim
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.ui.theme.Coral
import com.littlebridge.turn.ui.theme.GameButton
import com.littlebridge.turn.ui.theme.GameGradients
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Night
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.StatsBottom
import com.littlebridge.turn.ui.theme.StatsTop
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.maxBoardWidth
import com.littlebridge.turn.ui.theme.maxContentWidth
import com.littlebridge.turn.ui.theme.motionMillis
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.abs

/** Where the current level came from; drives win behavior (doc §product map). */
private enum class GameMode { CAMPAIGN, DAILY, ENDLESS, CUSTOM, SANDBOX }

/**
 * MAX_TURNS cap resolution (fix round 1). Only a cap restored from a saved run
 * is authoritative before the solver finishes. A fresh launch has no cap until
 * the true solver optimum is published — declared par is not a substitute.
 */
internal fun resolveMaxTurns(
    ui: GameUiState,
    restoredCap: Int,
): Int {
    // An already-armed cap is legitimate: it was armed from a restored run or
    // from a completed solve. Effect/action re-runs must not clear it (fix
    // round 2). Only then fall back to restored and solver-derived values.
    if (ui.maxTurns > 0) return ui.maxTurns
    if (restoredCap > 0) return restoredCap
    if (!ui.solverCompleted) return -1
    return ui.optimalMoves.takeIf { it > 0 }?.plus(2) ?: -1
}

@Composable
fun GameScreen(
    levelId: String,
    onBackClick: () -> Unit,
    onNextLevel: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onPremiumClick: () -> Unit = {},
    viewModel: GameViewModel =
        viewModel(
            factory =
                GameViewModelFactory(
                    ProgressRepository(LocalContext.current),
                    LocalContext.current.turnApp.analytics,
                ),
        ),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val soundManager = remember { context.turnApp.soundManager }
    val gameHaptics = remember { context.turnApp.hapticsManager }

    val levelRepository = remember(context) { LevelRepository(context) }
    val settingsRepository = remember(context) { SettingsRepository(context) }
    val statsRepository = remember(context) { StatsRepository(context) }
    val progressRepository = remember(context) { ProgressRepository(context) }
    val dailyRepository = remember(context) { DailyRepository(context) }
    val endlessRepository = remember(context) { EndlessRepository(context) }
    val achievementRepository = remember(context) { AchievementRepository(context) }
    val customLevelRepository = remember(context) { CustomLevelRepository(context) }
    val pendingGameStore = remember(context) { PendingGameStore(context) }
    // One token per composition: a dispose from the previous screen can only
    // clear its own payload, never the payload a newly opened screen saved.
    val pendingSession = remember { PendingGameStore.newSession() }
    val analytics = remember(context) { Analytics(context) }
    val adsManager = remember(context) { context.turnApp.adsManager }
    val monetizationManager = remember(context) { context.turnApp.monetizationManager }
    val isPremium by monetizationManager.entitlementType.collectAsState(
        initial = com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
    )
    val hapticsEnabled by settingsRepository.hapticsEnabled.collectAsState(initial = true)
    val rotateHintSeen by settingsRepository.rotateHintSeen.collectAsState(initial = true)
    val seenElementsFlow by settingsRepository.seenElements.collectAsState(initial = emptySet())
    val selectedCharacterRaw by settingsRepository.selectedCharacter.collectAsState(initial = "CLASSIC_BALL")
    val leftHanded by settingsRepository.leftHanded.collectAsState(initial = false)
    val character =
        com.littlebridge.turn.ui.character.CharacterId
            .from(selectedCharacterRaw)
    val scope = rememberCoroutineScope()

    val mode =
        when {
            levelId == "daily" -> GameMode.DAILY
            levelId == "endless" -> GameMode.ENDLESS
            levelId == "sandbox" -> GameMode.SANDBOX
            levelId.startsWith("custom") -> GameMode.CUSTOM
            else -> GameMode.CAMPAIGN
        }
    // State, not a one-shot remember: a process-death restore (task 1.9)
    // hydrates PendingGame asynchronously from PendingGameStore and must
    // recompose the whole screen with the recovered challenge.
    var challenge by remember { mutableStateOf(PendingGame.challenge) }
    // Task 6.4: all stacked modifiers apply simultaneously (endless mode
    // accumulates them). `challenge` stays the primary for dialogs/labels.
    val activeChallenges =
        remember(challenge, PendingGame.stackedChallenges) {
            (PendingGame.stackedChallenges + listOfNotNull(challenge)).toSet()
        }

    fun hasChallenge(c: Challenge) = c in activeChallenges

    /**
     * Push the one immutable rule set into the VM. This never mutates the
     * global [PendingGame] payload from composition (FX-68).
     */
    fun applyChallengeRules() {
        val rules = PendingGame.rules()
        viewModel.setMirror(rules.mirror)
        viewModel.setFragile(rules.fragile)
        viewModel.setAllowUndo(rules.allowUndo)
        viewModel.setSandbox(rules.sandbox)
        viewModel.setMaxTurns(rules.maxTurns)
    }

    /** Snapshot the live run, refreshing the cached [PendingGame.gameState]. */
    fun snapshotRun(gameState: GameState?): com.littlebridge.turn.app.PendingGameSnapshot {
        val persisted =
            gameState?.let {
                PersistedGameState.from(
                    state = it,
                    maxTurns = viewModel.currentMaxTurns(),
                    runIdentity = PendingGame.runIdentity,
                    sandbox = PendingGame.sandbox,
                )
            }
        PendingGame.gameState = persisted
        PendingGame.maxTurns = viewModel.currentMaxTurns()
        return PendingGame.snapshot().copy(gameState = persisted)
    }

    var showModifierInfo by remember { mutableStateOf(false) }
    // Element info dialog (info icon) and new-element tutorial dialog.
    var showElementInfo by remember { mutableStateOf(false) }
    var newElementIntro by remember { mutableStateOf<Set<ElementInfo>?>(null) }
    // Elements the player has already encountered (loaded from settings).
    var seenElements by remember { mutableStateOf<Set<String>>(emptySet()) }
    var dailyStreak by remember { mutableStateOf(0) }
    // FX-74: the counter is part of the persisted run, not composition state.
    var endlessSolvedThisRun by remember { mutableStateOf(PendingGame.endlessSolvedThisRun) }
    var endlessSolvedTotal by remember { mutableStateOf(0) }

    // Replay player (doc: "Replay", "Ghost Solution").
    var replayMoves by remember { mutableStateOf<List<Rotation>?>(null) }
    var replayLabel by remember { mutableStateOf("") }

    // Input is locked while the board rotates and balls settle, then released.
    // Keyed on moveCount so it recovers even when the status value repeats.
    var awaitingSettle by remember { mutableStateOf(false) }
    // No-op rotations have no moveCount change to key the release off; the
    // board's own rotation-settled callback releases this instead (FX-84).
    var noOpSettlePending by remember { mutableStateOf(false) }
    var adInProgress by remember { mutableStateOf(false) }
    var lastMoveSeen by remember { mutableStateOf(-1) }
    var showPaywall by remember { mutableStateOf<String?>(null) } // trigger: "undo_limit", "hint_locked"
    val reducedMotion = LocalReducedMotion.current

    // Back during a settle/animation is consumed so the screen never tears
    // down mid-physics (task 1.11). Once settled, default predictive back
    // pops the game normally.
    BackHandler(enabled = awaitingSettle) { /* absorbed — finish the settle */ }

    // Finger-following rotation (doc: "Make the board react to the finger"):
    // touch → grab response → the board tilts with the finger → release
    // hands the tilt to the board's own spring, which completes the 90°.
    // The progress is read at draw time only — never recomposes.
    var fingerProgress by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val releaseTilt =
        remember {
            androidx.compose.animation.core
                .Animatable(0f)
        }
    var grabbed by remember { mutableStateOf(false) }

    // Live prediction ghosts (doc #1/#20: "predict what happens"):
    // while dragging, show translucent ghost balls at where they'll settle
    // after the pending rotation.  Computed once when the drag direction is
    // determined, not on every frame.
    var predictedGhosts by remember {
        mutableStateOf<List<Pair<String, com.littlebridge.turn.domain.model.Position>>>(emptyList())
    }
    var ghostAlpha by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }

    // Full travel paths for drag preview (task 6.2: "continuous gravity
    // during drag").  ball-id → ordered list of grid positions (start,
    // waypoints, final) so balls follow their actual path during drag
    // instead of a straight line.
    var dragPaths by remember {
        mutableStateOf<Map<String, List<com.littlebridge.turn.domain.model.Position>>>(emptyMap())
    }

    fun springDragBack() {
        scope.launch {
            releaseTilt.snapTo(fingerProgress)
            fingerProgress = 0f
            releaseTilt.animateTo(
                0f,
                androidx.compose.animation.core.spring(
                    dampingRatio = 0.72f,
                    stiffness = 320f,
                ),
            )
        }
    }

    fun commitTurn(clockwise: Boolean) {
        // Guard: ignore input while the board is still settling from the
        // previous rotation, or once the puzzle is decided.  Swipes that
        // finish during the settle window are queued instead (pendingTurn).
        if (awaitingSettle || state.status != GameStatus.PLAYING) return

        // Clear any stale drag preview from a cancelled drag.
        predictedGhosts = emptyList()
        ghostAlpha = 0f
        dragPaths = emptyMap()

        // Audio + haptic start WITH the motion, not at commit — the board
        // resists for a beat first (doc storyboard: "100 ms — board begins
        // rotating. A subtle mechanical sound starts.").
        scope.launch {
            if (!reducedMotion) delay(GameMotion.ROTATE_RESISTANCE_MS)
            soundManager.rotate(clockwise)
            if (hapticsEnabled) gameHaptics.rotateStart()
        }
        scope.launch { statsRepository.recordRotation(clockwise) }
        val movesBefore = viewModel.uiState.value.moveCount
        viewModel.onAction(
            if (clockwise) GameAction.RotateClockwise else GameAction.RotateCounterClockwise,
        )
        awaitingSettle = viewModel.uiState.value.moveCount != movesBefore
        // FX-84: a no-op rotation still plays a ~320ms visual turn. Lock for
        // that animation instead of leaving input open (and never deadlock —
        // the release is tied to the turn animation, not to moveCount).
        if (!awaitingSettle) {
            awaitingSettle = true
            noOpSettlePending = true
        }
    }

    // Queued swipe (doc: "input buffering"): a full swipe that lands while
    // the world is still settling fires the moment it settles, so rapid
    // swipe-swipe-swipe play never drops input.  The moveCount snapshot
    // invalidates the queue if the player undoes / restarts instead.
    var pendingTurn by remember { mutableStateOf<Pair<Boolean, Int>?>(null) }
    LaunchedEffect(awaitingSettle, pendingTurn, state.moveCount) {
        val pending = pendingTurn ?: return@LaunchedEffect
        if (awaitingSettle) return@LaunchedEffect
        pendingTurn = null
        // Fire only if the world still sits exactly where the swipe queued —
        // an undo/restart diverged the moveCount, so a stale queue is dropped
        // rather than firing as a ghost rotation turns later.
        if (state.moveCount == pending.second) {
            commitTurn(pending.first)
        }
    }

    // Memory challenge: 2s preview, then the board contents hide until settle.
    var memoryRevealed by remember { mutableStateOf(true) }
    LaunchedEffect(levelId, activeChallenges) {
        if (hasChallenge(Challenge.MEMORY)) {
            memoryRevealed = true
            delay(2000)
            memoryRevealed = false
        }
    }

    LaunchedEffect(levelId, activeChallenges) {
        applyChallengeRules()
    }

    // Failsafe: the lock must never outlive the settle window by much —
    // restart/undo-to-0 while settling, or any missed release path, would
    // otherwise freeze every input until the level is re-entered.
    LaunchedEffect(awaitingSettle) {
        if (awaitingSettle) {
            delay(SETTLE_DURATION_MS * 5)
            awaitingSettle = false
        }
    }

    // Input lock only. Terminal SFX are driven exclusively by the once-per-run
    // result event below, so restoring a saved state cannot buzz twice (FX-79).
    LaunchedEffect(state.moveCount, state.status) {
        if (state.moveCount != lastMoveSeen) {
            lastMoveSeen = state.moveCount
            if (state.moveCount > 0 && !state.playback) {
                awaitingSettle = true
                if (!rotateHintSeen) {
                    scope.launch { settingsRepository.setRotateHintSeen(true) }
                }
                delay(if (reducedMotion) 60L else SETTLE_DURATION_MS)
                awaitingSettle = false
                // NOTE: the gesture detector is stable (pointerInput(Unit)) and
                // re-arms itself when `awaitingSettle` clears — no gesture state
                // resets needed here anymore.
            } else {
                // moveCount reset to 0 — restart or undo-to-empty while the
                // lock was armed.  Release it or all input wedges.
                awaitingSettle = false
            }
        } else {
            awaitingSettle = false
        }
    }

    // Terminal SFX fire once per real result, after the world finishes moving.
    LaunchedEffect(state.resultEvent?.id) {
        val event = state.resultEvent ?: return@LaunchedEffect
        delay(if (reducedMotion) 60L else SETTLE_DURATION_MS)
        if (event.won) {
            soundManager.win()
            // Task 2.7: star + perfect sounds layered on win.
            if (state.isPerfectRun) {
                scope.launch {
                    delay(300)
                    soundManager.perfect()
                }
            } else if (state.earnedStars > 0) {
                scope.launch {
                    delay(200)
                    soundManager.star()
                }
            }
            if (hapticsEnabled) gameHaptics.success()
        } else {
            soundManager.fail()
            if (hapticsEnabled) gameHaptics.fail()
        }
    }

    // Value-before-ask prompt (§7 B.4), triggered by the first daily win.
    var showSignInPrompt by remember { mutableStateOf(false) }

    // Win bookkeeping per mode: daily result, replay recording, achievements.
    // Keyed on the once-per-run result event (FX-66/FX-67): sandbox,
    // start-solved, experiment, replay and process-death restore never fire it.
    LaunchedEffect(state.resultEvent?.id) {
        val result = state.resultEvent ?: return@LaunchedEffect
        if (!result.won) return@LaunchedEffect
        analytics.log(
            AnalyticsEvents.LEVEL_WIN,
            mapOf("mode" to mode.name, "level" to state.levelId, "moves" to state.moveCount, "stars" to state.earnedStars),
        )
        // Cloud save: debounced push of changed stores (§7 C.1).
        context.turnApp.cloudSyncRepository.syncAfterWin()
        when (mode) {
            GameMode.DAILY -> {
                val epochDay = LocalDate.now().toEpochDay()
                dailyRepository.recordResult(epochDay, state.moveCount, state.earnedStars)
                val streak = dailyRepository.streakEndingAt(epochDay).first()
                dailyStreak = streak
                analytics.log(AnalyticsEvents.DAILY_COMPLETE, mapOf("streak" to streak))
                achievementRepository.onDailyCompleted(streak).forEach { id ->
                    analytics.log(AnalyticsEvents.ACHIEVEMENT_UNLOCKED, mapOf("achievement" to id))
                }

                // Submit to daily leaderboard (task 5.5) — best-effort.
                val authState = context.turnApp.authRepository.state.value
                // Store an explicit guest flag with a blank name, never a
                // localized placeholder — viewers render their own label.
                val playerName = if (authState is AuthState.Google) authState.displayName.orEmpty() else ""
                runCatching {
                    context.turnApp.leaderboardRepository.submitScore(
                        epochDay = epochDay,
                        moves = state.moveCount,
                        stars = state.earnedStars,
                        displayName = playerName,
                        anonymous = authState !is AuthState.Google || playerName.isBlank(),
                    )
                }

                // Value-before-ask (§7 B.4): after the first daily win, offer
                // Google sign-in once — never again after dismissal.
                if (!settingsRepository.signInPromptShown.first() &&
                    context.turnApp.authRepository.state.value !is AuthState.Google
                ) {
                    settingsRepository.setSignInPromptShown(true)
                    showSignInPrompt = true
                }
            }

            GameMode.CAMPAIGN -> {
                val replay =
                    state.moveHistory
                        .map { if (it == Rotation.CLOCKWISE) "C" else "W" }
                        .joinToString("")
                progressRepository.saveReplay(state.levelId, replay)

                achievementRepository
                    .onWin(
                        usedUndo = state.usedUndo,
                        moves = state.moveCount,
                        optimalMoves = state.optimalMoves,
                        stars = state.earnedStars,
                    ).forEach { id ->
                        analytics.log(AnalyticsEvents.ACHIEVEMENT_UNLOCKED, mapOf("achievement" to id))
                    }

                // World Master: every level in this world at 3 stars.
                val worldLevels = levelRepository.getLevelsByChapter()[worldOf(state.levelNumber)]
                if (worldLevels != null && worldLevels.isNotEmpty()) {
                    val allPerfect =
                        worldLevels.all { level ->
                            progressRepository.getLevelProgress(level.id).first().stars == 3
                        }
                    if (allPerfect) {
                        achievementRepository.unlock("world_master").let { newly ->
                            if (newly) analytics.log(AnalyticsEvents.ACHIEVEMENT_UNLOCKED, mapOf("achievement" to "world_master"))
                        }
                    }
                }
            }

            GameMode.ENDLESS -> {
                endlessSolvedThisRun += 1
                endlessSolvedTotal += 1
                PendingGame.endlessSolvedThisRun = endlessSolvedThisRun
                endlessRepository.recordRun(endlessSolvedThisRun)
                achievementRepository.onEndlessSolved(endlessSolvedThisRun).forEach { id ->
                    analytics.log(AnalyticsEvents.ACHIEVEMENT_UNLOCKED, mapOf("achievement" to id))
                }
            }

            GameMode.CUSTOM, GameMode.SANDBOX -> {
                Unit
            }
        }

        // Secret achievements (doc #10) — play-pattern unlocks on any real
        // win.  checkSecrets was never called before, so all five secrets
        // were unobtainable.
        if (mode == GameMode.CAMPAIGN || mode == GameMode.DAILY || mode == GameMode.ENDLESS) {
            val ballColors =
                state.objects
                    .filterIsInstance<com.littlebridge.turn.domain.model.Ball>()
                    .map { it.color }
                    .toSet()
            achievementRepository
                .checkSecrets(
                    oneDirection = state.moveHistory.toSet().size <= 1,
                    allCoinsCollected = state.totalCoins > 0 && state.collectedCoins.size >= state.totalCoins,
                    colorCount = ballColors.size,
                    isBounceLevel = state.physicsMode == com.littlebridge.turn.domain.model.PhysicsMode.BOUNCE,
                    isIceLevel =
                        state.board?.tiles?.any {
                            it.type == com.littlebridge.turn.domain.model.TileType.ICE
                        } == true,
                    isPerfect = state.isPerfectRun,
                ).forEach { id ->
                    analytics.log(AnalyticsEvents.ACHIEVEMENT_UNLOCKED, mapOf("achievement" to id))
                }
        }
    }

    // "Keep this progress forever?" (§7 B.4) — once, after the first daily
    // win. Dismissal marks the flag; it never blocks play and never nags.
    val signInSuccessToast = stringResource(R.string.sign_in_success_toast)
    if (showSignInPrompt) {
        AlertDialog(
            onDismissRequest = { showSignInPrompt = false },
            containerColor = NightElevated,
            title = {
                Text(stringResource(R.string.sign_in_prompt_title), color = Snow)
            },
            text = {
                Text(
                    stringResource(R.string.sign_in_prompt_body),
                    color = Mist,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSignInPrompt = false
                    scope.launch {
                        when (val result = context.turnApp.authRepository.signInWithGoogle(context)) {
                            is GoogleSignInResult.Success -> {
                                android.widget.Toast
                                    .makeText(
                                        context,
                                        signInSuccessToast,
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                            }

                            else -> {
                                Unit
                            }
                        }
                    }
                }) { Text(stringResource(R.string.sign_in_confirm), color = Mint) }
            },
            dismissButton = {
                TextButton(onClick = { showSignInPrompt = false }) { Text(stringResource(R.string.not_now), color = Mist) }
            },
        )
    }

    // Challenge modifier info popup (doc #12).
    if (showModifierInfo && challenge != null) {
        ModifierInfoDialog(
            challenge = challenge!!,
            onDismiss = { showModifierInfo = false },
        )
    }

    // Element info popup — lists all special elements in the current level.
    if (showElementInfo && state.board != null) {
        val boardElements = ElementInfo.elementsInBoard(state.board!!)
        // Logged once per open — composition re-fires on every recompose.
        LaunchedEffect(Unit) {
            analytics.log(
                AnalyticsEvents.ELEMENT_INFO_OPENED,
                mapOf("level" to state.levelId, "element_count" to boardElements.size),
            )
        }
        ElementInfoDialog(
            elements = boardElements,
            onDismiss = { showElementInfo = false },
        )
    }

    // New-element tutorial — auto-shown the first time an element appears.
    // Shows ALL elements in the level, with new ones highlighted as "New!"
    newElementIntro?.let { newElements ->
        val allBoardElements = state.board?.let { ElementInfo.elementsInBoard(it) } ?: emptySet()
        // Logged once per dialog — composition re-fires on every recompose.
        LaunchedEffect(newElements) {
            analytics.log(
                AnalyticsEvents.NEW_ELEMENT_DIALOG_SHOWN,
                mapOf("level" to state.levelId, "new_elements" to newElements.size),
            )
        }
        NewElementDialog(
            allElements = allBoardElements,
            newElements = newElements,
            onDismiss = {
                analytics.log(AnalyticsEvents.NEW_ELEMENT_DIALOG_DISMISSED, mapOf("level" to state.levelId))
                newElementIntro = null
            },
        )
    }

    // Premium paywall (undo limit, hint locked)
    showPaywall?.let { trigger ->
        com.littlebridge.turn.presentation.monetization.Paywall(
            trigger = trigger,
            onUpgrade = {
                showPaywall = null
                onPremiumClick()
            },
            onDismiss = { showPaywall = null },
        )
    }

    LaunchedEffect(state.status) {
        if (state.status == GameStatus.FAILED) {
            analytics.log(
                AnalyticsEvents.LEVEL_FAIL,
                mapOf("mode" to mode.name, "level" to state.levelId, "moves" to state.moveCount),
            )
        }
    }

    // New-element tutorial: when a campaign level loads its board, check which
    // special elements it contains. Any element the player has never seen
    // before triggers an auto-shown introduction dialog. Seen elements are
    // persisted so the dialog never repeats for the same element.
    LaunchedEffect(state.board, state.levelId) {
        val board = state.board ?: return@LaunchedEffect
        if (mode != GameMode.CAMPAIGN) return@LaunchedEffect
        val elementsInLevel = ElementInfo.elementsInBoard(board)
        if (elementsInLevel.isEmpty()) return@LaunchedEffect
        seenElements = seenElementsFlow
        val newOnes = ElementInfo.newElements(elementsInLevel, seenElements)
        if (newOnes.isNotEmpty()) {
            newElementIntro = newOnes
            settingsRepository.markElementsSeen(newOnes.map { it.name }.toSet())
        }
    }

    // Terminal haptics fire once, from the settle-resolution effect above.
    // A second LaunchedEffect on state.status used to buzz twice per result.

    // Error strings resolved at the composable level — the LaunchedEffect
    // below runs in a coroutine where stringResource cannot be called.
    val errorLevelLoad = stringResource(R.string.error_level_load, levelId.removePrefix("level_").toIntOrNull() ?: 1)
    val errorPuzzleLoad = stringResource(R.string.error_puzzle_load)
    val errorCustomLevelNotFound = stringResource(R.string.error_custom_level_not_found)

    LaunchedEffect(levelId) {
        // Record user action for first-session ad grace period (PRD §22)
        adsManager.recordAction()
        // Warm the interstitial cache at level start; preload is consent-gated.
        adsManager.preload(AdPlacement.LEVEL_COMPLETE)
        when (mode) {
            GameMode.CAMPAIGN -> {
                pendingGameStore.clear()
                val levelNumber = levelId.removePrefix("level_").toIntOrNull() ?: 1
                val level = levelRepository.getLevelById(levelId)
                if (level != null) {
                    val levelState = level.toGameState()
                    PendingGame.prepareRules(activeChallenges, levelState.allowUndo, sandboxEnabled = false)
                    PendingGame.startRun(levelId)
                    applyChallengeRules()
                    viewModel.loadLevel(levelNumber, levelState, rules = PendingGame.rules())
                    analytics.log(AnalyticsEvents.LEVEL_START, mapOf("mode" to "campaign", "level" to levelId, "number" to levelNumber))
                } else {
                    viewModel.setLoadError(errorLevelLoad)
                }
            }

            GameMode.DAILY, GameMode.ENDLESS, GameMode.SANDBOX -> {
                var level = PendingGame.level
                // A launcher always resets the singleton identity; null means
                // this composition is starting a brand-new puzzle.
                val freshLaunch = level != null && PendingGame.runIdentity == null
                // Process death (task 1.9): the in-memory payload is gone.
                // Rebuild it from the persisted snapshot so the game resumes
                // where the player left — not an error screen.
                val restored = pendingGameStore.restore().firstOrNull()
                if (level == null && restored?.level != null) {
                    PendingGame.restore(restored)
                    challenge = restored.challenge
                    level = restored.level
                }
                if (level != null) {
                    // FX-65: a launcher always resets the singleton, so a null
                    // identity means this is a brand-new puzzle. Give it a new
                    // seed/session/startedAt identity and refuse any snapshot
                    // saved by an earlier run of the constant level id.
                    if (PendingGame.runIdentity == null) PendingGame.startRun(PendingGame.seedCode)
                    val identity = PendingGame.runIdentity
                    val freshState = level.toGameState()
                    val saved =
                        restored?.gameState?.takeIf { state ->
                            identity != null && PendingGame.isCurrentRun(state, level.id)
                        }
                    if (saved != null) {
                        PendingGame.applyRestoredRules(saved, freshState.allowUndo)
                    } else {
                        PendingGame.gameState = null
                        PendingGame.prepareRules(
                            activeChallenges,
                            freshState.allowUndo,
                            sandboxEnabled = mode == GameMode.SANDBOX || PendingGame.sandbox,
                        )
                    }
                    // FX-74: restore the endless run position only when this
                    // composition is resuming an existing run.
                    if (!freshLaunch) {
                        restored?.endlessSolvedThisRun?.let { PendingGame.endlessSolvedThisRun = it }
                    }
                    endlessSolvedThisRun = PendingGame.endlessSolvedThisRun
                    applyChallengeRules()
                    // FX-73: restart/optimal/hints use the pristine level board,
                    // while currentState keeps the restored mid-run position.
                    viewModel.loadLevel(
                        0,
                        saved?.applyTo(freshState) ?: freshState,
                        rules = PendingGame.rules(),
                        startState = freshState,
                    )
                    analytics.log(AnalyticsEvents.LEVEL_START, mapOf("mode" to mode.name, "level" to levelId))
                    // Clear any previous session's payload before writing
                    // this run (awaited), then tag the new payload with this
                    // screen's session so a late dispose cannot erase it.
                    pendingGameStore.clear()
                    pendingGameStore.save(snapshotRun(viewModel.currentGameState()), session = pendingSession)
                } else {
                    viewModel.setLoadError(errorPuzzleLoad)
                }
            }

            GameMode.CUSTOM -> {
                val level = customLevelRepository.load(levelId)
                val levelState = level?.let { runCatching { it.toGameState() }.getOrNull() }
                if (levelState != null) {
                    PendingGame.prepareRules(activeChallenges, levelState.allowUndo, sandboxEnabled = false)
                    PendingGame.startRun(levelId)
                    applyChallengeRules()
                    viewModel.loadLevel(0, levelState, rules = PendingGame.rules())
                    analytics.log(AnalyticsEvents.LEVEL_START, mapOf("mode" to "custom", "level" to levelId))
                } else {
                    viewModel.setLoadError(errorCustomLevelNotFound)
                }
            }
        }
    }

    // Normal (non-process-death) exit clears the persisted payload; process
    // death never disposes, so the snapshot survives exactly when needed.
    DisposableEffect(Unit) {
        onDispose {
            // The composition scope may already be cancelling here — use the
            // application scope and guard the write with this session's token.
            context.turnApp.applicationScope.launch { pendingGameStore.clear(pendingSession) }
        }
    }

    // Task 9: keep the persisted run current as the player turns the board.
    // Campaign levels are rebuilt from assets, so only generated modes need
    // the in-progress snapshot.
    LaunchedEffect(
        mode,
        state.moveCount,
        state.rotation,
        state.objects,
        state.collectedCoins,
        state.status,
    ) {
        if (mode == GameMode.CAMPAIGN) return@LaunchedEffect
        // FX-66: playback must never overwrite the saved player run.
        if (state.playback || replayMoves != null) return@LaunchedEffect
        val gameState = viewModel.currentGameState() ?: return@LaunchedEffect
        pendingGameStore.save(snapshotRun(gameState), session = pendingSession)
    }

    // Challenge: turn limit — solver-optimal + 2, never declared par + 2.
    // A restored cap is the only value usable before the solver completes;
    // caching a computed cap must not freeze a stale par-derived value.
    LaunchedEffect(state.optimalMoves, state.solverCompleted, activeChallenges) {
        // FX-68: only the ViewModel owns the armed cap. The immutable
        // RunRules passed to loadLevel decides whether MAX_TURNS is active;
        // composition no longer writes rule fields back into PendingGame.
        if (hasChallenge(Challenge.MAX_TURNS)) {
            viewModel.setMaxTurns(resolveMaxTurns(state, PendingGame.restoredMaxTurns))
        } else {
            viewModel.setMaxTurns(-1)
        }
    }

    // Task 2.7: coin collection SFX — fires when collectedCoins grows.
    var lastCoinCount by remember { mutableStateOf(0) }
    LaunchedEffect(state.collectedCoins) {
        val count = state.collectedCoins.size
        if (count > lastCoinCount) soundManager.coin()
        lastCoinCount = count
    }

    // Replay player: reset then apply each recorded turn with settle pauses.
    // FX-66: playback rotations are routed through the ViewModel's recording
    // boundary, so no win/stars/achievements/daily/leaderboard/cloud writes.
    LaunchedEffect(replayMoves) {
        val moves = replayMoves ?: return@LaunchedEffect
        viewModel.onAction(GameAction.StartPlayback)
        viewModel.onAction(GameAction.Restart)
        delay(if (reducedMotion) 200L else 700L)
        for (move in moves) {
            viewModel.onAction(GameAction.PlaybackRotation(clockwise = move == Rotation.CLOCKWISE))
            delay(if (reducedMotion) 150L else SETTLE_DURATION_MS + 120L)
        }
        replayMoves = null
        viewModel.onAction(GameAction.EndPlayback)
    }

    // FX-81: hide the playfield from TalkBack while a result overlay owns
    // the screen; the overlay pane title becomes the first traversal stop.
    val resultOverlayVisible =
        !state.playback &&
            replayMoves == null &&
            !awaitingSettle &&
            ((state.isWon && !state.experimental) || state.isFailed)
    com.littlebridge.turn.presentation.game.components.GameBackdrop(
        modifier =
            Modifier.semantics {
                if (resultOverlayVisible) hideFromAccessibility()
            },
    ) {
        // Solution Cinema (doc: "Solution Cinema"): the UI vanishes while a
        // recorded/optimal run plays itself.
        val cinema = replayMoves != null

        // §8 "Thinking Mode" + §9 "Ambient Pause": an idle clock reset by any
        // touch. After a few seconds the world softens; after ~20s the HUD
        // fades away and the board sits there like a tiny world on a desk.
        var lastInteractionAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
        // Derived-state emission: only publish while the HUD fade is actually
        // changing (audit P1-10). The board reads wall-clock time in its draw
        // phase instead, so no 500ms ticker recomposes the whole game screen
        // forever after the fade has completed.
        val ambientIdleSeconds = remember { mutableFloatStateOf(0f) }
        LaunchedEffect(lastInteractionAt) {
            ambientIdleSeconds.value = 0f
            val ambientStart = lastInteractionAt + (GameMotion.IDLE_AMBIENT_S * 1000L).toLong()
            val ambientEnd = lastInteractionAt + (GameMotion.IDLE_AMBIENT_FULL_S * 1000L).toLong()
            var now = System.currentTimeMillis()
            if (now < ambientStart) {
                delay(ambientStart - now)
                now = System.currentTimeMillis()
            }
            while (now < ambientEnd) {
                ambientIdleSeconds.value = (now - lastInteractionAt) / 1000f
                delay(500)
                now = System.currentTimeMillis()
            }
            ambientIdleSeconds.value = GameMotion.IDLE_AMBIENT_FULL_S
        }
        val ambientUi =
            (
                (ambientIdleSeconds.value - GameMotion.IDLE_AMBIENT_S) /
                    (GameMotion.IDLE_AMBIENT_FULL_S - GameMotion.IDLE_AMBIENT_S)
            ).coerceIn(0f, 1f)
        val hudAlpha = 1f - (1f - GameMotion.UI_AMBIENT_ALPHA) * ambientUi

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .maxContentWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally),
        ) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(top = 12.dp, bottom = 20.dp)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                lastInteractionAt = System.currentTimeMillis()
                            }
                        },
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().maxBoardWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AnimatedVisibility(visible = !cinema, modifier = Modifier.graphicsLayer { alpha = hudAlpha }) {
                        // Minimal top bar: back - level - menu.
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircleIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                description = stringResource(R.string.cd_back),
                                onClick = {
                                    soundManager.back()
                                    onBackClick()
                                },
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.game_hud_level),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Mist,
                                )
                                Text(
                                    text = "%02d".format(state.levelNumber),
                                    style =
                                        MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    color = Snow,
                                )
                                // Milo opening beat (doc #15): narrative context per chapter.
                                if (state.moveCount == 0 && state.status == GameStatus.PLAYING) {
                                    Text(
                                        text =
                                            com.littlebridge.turn.ui.character.MiloStory.beat(
                                                SettingsRepository.worldIndexOf(state.levelNumber),
                                                com.littlebridge.turn.ui.character.MiloStory.Moment.START,
                                            ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Mist.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Element info icon — shows what special elements are in this level.
                                if (state.board != null && ElementInfo.elementsInBoard(state.board!!).isNotEmpty()) {
                                    CircleIconButton(
                                        icon = Icons.Filled.Info,
                                        description = stringResource(R.string.cd_element_info),
                                        onClick = {
                                            soundManager.tap()
                                            showElementInfo = true
                                        },
                                    )
                                }
                                HintButton(
                                    enabled = state.status == GameStatus.PLAYING,
                                    hintLevel = state.hintLevel,
                                    onClick = {
                                        val premium =
                                            com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM
                                        if (state.hintLevel >= 1 && isPremium != premium) {
                                            showPaywall = "hint_locked"
                                        } else {
                                            soundManager.tap()
                                            analytics.log(
                                                AnalyticsEvents.HINT_USED,
                                                mapOf("mode" to mode.name, "level" to state.levelId, "hintLevel" to state.hintLevel),
                                            )
                                            viewModel.onHint()
                                        }
                                    },
                                )
                                CircleIconButton(
                                    icon = Icons.Filled.Settings,
                                    description = stringResource(R.string.cd_settings),
                                    onClick = {
                                        soundManager.tap()
                                        onSettingsClick()
                                    },
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = !cinema, modifier = Modifier.graphicsLayer { alpha = hudAlpha }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(10.dp))

                            // Turn counter as a premium HUD pill.
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF221A4A).copy(alpha = 0.78f),
                                shadowElevation = 6.dp,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .clip(RoundedCornerShape(50))
                                            .border(
                                                1.dp,
                                                Brush.horizontalGradient(listOf(Color(0xFFB79CFF), Color(0xFF3EC8F0))),
                                                RoundedCornerShape(50),
                                            ).padding(horizontal = 18.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text =
                                            if (state.maxTurns > 0) {
                                                stringResource(
                                                    R.string.game_turn_max_format,
                                                    pluralStringResource(R.plurals.turns_count, state.moveCount, state.moveCount),
                                                    state.maxTurns,
                                                )
                                            } else {
                                                pluralStringResource(R.plurals.turns_count, state.moveCount, state.moveCount)
                                            },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Snow,
                                        modifier =
                                            Modifier.semantics {
                                                // Announce move counts as the board settles (task 3.4).
                                                liveRegion = LiveRegionMode.Polite
                                            },
                                    )
                                }
                            }

                            if (mode == GameMode.ENDLESS && PendingGame.seedCode != null) {
                                val seedCode = PendingGame.seedCode!!
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.game_seed_format, seedCode),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Mist,
                                )
                            }

                            // Challenge modifier badge with info icon (doc #12).
                            if (challenge != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ModifierBadge(
                                    challenge = challenge!!,
                                    onClick = { showModifierInfo = true },
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            TurnHistoryStrip(
                                history = state.moveHistory,
                                modifier = Modifier.height(18.dp),
                            )

                            HintPanel(
                                hintText = state.hintText,
                                hintSolution = state.hintSolution,
                            )

                            // Stuck hint (doc #14): no ball can move under current
                            // gravity — the player must rotate to a different angle.
                            if (state.isStuck && state.status == GameStatus.PLAYING) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Coral.copy(alpha = 0.14f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Coral.copy(alpha = 0.45f)),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.game_stuck_hint),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Coral,
                                            textAlign = TextAlign.Center,
                                        )
                                        // Milo story beat on stuck (doc #15).
                                        Text(
                                            text =
                                                com.littlebridge.turn.ui.character.MiloStory.beat(
                                                    SettingsRepository.worldIndexOf(state.levelNumber),
                                                    com.littlebridge.turn.ui.character.MiloStory.Moment.STUCK,
                                                ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Mist,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    when {
                        state.loadError != null -> {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = state.loadError.orEmpty(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Coral,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(32.dp),
                                )
                            }
                        }

                        state.board != null -> {
                            val swipeThresholdPx =
                                with(LocalDensity.current) {
                                    GameMotion.COMMIT_THRESHOLD_DP.dp.toPx()
                                }
                            val flickVelocityPxMs =
                                with(LocalDensity.current) {
                                    GameMotion.FLICK_VELOCITY_DP_MS.dp.toPx()
                                }

                            // Fail shake (doc: "Hole Design": tiny restrained shake).
                            val shakeOffset =
                                remember {
                                    androidx.compose.animation.core
                                        .Animatable(0f)
                                }
                            LaunchedEffect(state.status) {
                                if (state.status == GameStatus.FAILED && !reducedMotion) {
                                    shakeOffset.animateTo(
                                        1f,
                                        androidx.compose.animation.core.keyframes {
                                            durationMillis = GameMotion.FAIL_SHAKE_MS
                                            0f at 0
                                            1f at 45
                                            -0.7f at 110
                                            0.45f at 180
                                            -0.2f at 245
                                            0f at GameMotion.FAIL_SHAKE_MS
                                        },
                                    )
                                } else {
                                    shakeOffset.snapTo(0f)
                                }
                            }

                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            translationX = shakeOffset.value *
                                                GameMotion.FAIL_SHAKE_AMPLITUDE_DP.dp.toPx()
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                PuzzleBoard(
                                    board = state.board!!,
                                    objects = state.objects,
                                    targets = state.targets,
                                    rotation = state.rotation,
                                    highlightBallId = state.highlightedBallId,
                                    wallsHidden = hasChallenge(Challenge.HIDDEN_WALLS),
                                    fog = hasChallenge(Challenge.FOG),
                                    contentsHidden = hasChallenge(Challenge.MEMORY) && !memoryRevealed && !awaitingSettle,
                                    dragProgressProvider = { fingerProgress + releaseTilt.value },
                                    onDragConsumed = {
                                        // Board captured the tilt — clear the gesture
                                        // offset so the draw no longer adds it.
                                        fingerProgress = 0f
                                        if (releaseTilt.value != 0f) {
                                            scope.launch { releaseTilt.snapTo(0f) }
                                        }
                                    },
                                    grabbed = grabbed,
                                    celebrate =
                                        state.isWon && !state.experimental && !awaitingSettle &&
                                            !state.playback && replayMoves == null,
                                    perfect =
                                        state.isWon && !state.experimental && !awaitingSettle &&
                                            !state.playback && state.earnedStars == 3,
                                    idleSecondsProvider = { (System.currentTimeMillis() - lastInteractionAt) / 1000f },
                                    character = character,
                                    onRotationSettled = {
                                        if (hapticsEnabled) gameHaptics.lock()
                                        // FX-84: release the no-op input lock when the
                                        // board's rotation animation actually settles.
                                        if (noOpSettlePending) {
                                            noOpSettlePending = false
                                            awaitingSettle = false
                                        }
                                    },
                                    onBallImpact = { panX, strength ->
                                        // Task 2.7: play bounce SFX for bounce waypoints,
                                        // collision SFX for normal impacts.
                                        if (state.bouncePaths.isNotEmpty()) {
                                            soundManager.bounce(panX, strength)
                                        } else {
                                            soundManager.collision(panX, strength)
                                        }
                                        if (hapticsEnabled) gameHaptics.collision(strength)
                                    },
                                    onCellTick = { panX -> soundManager.rollTick(panX) },
                                    onBallAbsorbed = { panX ->
                                        soundManager.absorb(panX)
                                        if (hapticsEnabled) gameHaptics.target()
                                    },
                                    onBallLost = {
                                        if (hapticsEnabled) gameHaptics.hole()
                                    },
                                    predictedGhosts = predictedGhosts,
                                    ghostAlpha = ghostAlpha,
                                    dragPreview =
                                        predictedGhosts.associate { (id, pos) ->
                                            id to
                                                androidx.compose.ui.geometry.Offset(
                                                    pos.column.toFloat(),
                                                    pos.row.toFloat(),
                                                )
                                        },
                                    dragPaths =
                                        dragPaths.mapValues { (_, path) ->
                                            path.map { pos ->
                                                androidx.compose.ui.geometry.Offset(
                                                    pos.column.toFloat(),
                                                    pos.row.toFloat(),
                                                )
                                            }
                                        },
                                    bouncePaths = state.bouncePaths,
                                    collectedCoins = state.collectedCoins,
                                    doomedPositions = state.doomedPositions,
                                    trajectoryPaths = state.trajectoryPaths,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 600.dp)
                                            .padding(horizontal = 20.dp)
                                            .pointerInput(Unit) {
                                                // STABLE detector for the screen's whole
                                                // lifetime (doc: "fix the swipe issues").
                                                // The old version keyed this block on
                                                // `awaitingSettle`, which killed the
                                                // detector mid-gesture on every commit —
                                                // swipes started during the settle window
                                                // were silently dropped and onDragEnd
                                                // never fired. State is now read LIVE
                                                // inside the handlers instead.
                                                var totalX = 0f
                                                var totalY = 0f
                                                var axis = 0 // 0 undecided · 1 horizontal · 2 vertical
                                                var lastTime = 0L
                                                var velocity = 0f
                                                var lastPredictedCw = false

                                                fun clockwiseFor(): Boolean = if (axis == 2) totalY > 0 else totalX > 0

                                                fun progressFor(): Float {
                                                    val along = if (axis == 2) abs(totalY) else abs(totalX)
                                                    return along / swipeThresholdPx
                                                }

                                                fun resetDragTotals() {
                                                    totalX = 0f
                                                    totalY = 0f
                                                    velocity = 0f
                                                    lastTime = 0L
                                                }

                                                detectDragGestures(
                                                    onDragStart = {
                                                        grabbed = true
                                                        totalX = 0f
                                                        totalY = 0f
                                                        axis = 0
                                                        velocity = 0f
                                                        lastTime = 0L
                                                        predictedGhosts = emptyList()
                                                        ghostAlpha = 0f
                                                        dragPaths = emptyMap()
                                                        // Fresh input supersedes a queued turn.
                                                        pendingTurn = null
                                                        if (releaseTilt.value != 0f) {
                                                            scope.launch { releaseTilt.snapTo(0f) }
                                                        }
                                                        // FX-81: no grab cue on a decided board.
                                                        if (hapticsEnabled &&
                                                            state.status == GameStatus.PLAYING &&
                                                            !state.playback
                                                        ) {
                                                            gameHaptics.grab()
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        grabbed = false
                                                        ghostAlpha = 0f
                                                        if (axis != 0 && replayMoves == null) {
                                                            val progress = abs(progressFor())
                                                            val isFlick =
                                                                velocity >= flickVelocityPxMs &&
                                                                    progress >= GameMotion.FLICK_MIN_PROGRESS
                                                            if (progress >= 1f || isFlick) {
                                                                predictedGhosts = emptyList()
                                                                dragPaths = emptyMap()
                                                                val cw = clockwiseFor()
                                                                if (awaitingSettle) {
                                                                    // World still turning — buffer the
                                                                    // swipe; it fires on settle.
                                                                    pendingTurn = cw to state.moveCount
                                                                } else {
                                                                    commitTurn(cw)
                                                                }
                                                                return@detectDragGestures
                                                            }
                                                        }
                                                        // Cancelled: keep predictedGhosts and
                                                        // dragPaths populated so balls spring
                                                        // back smoothly via smoothDrag → 0
                                                        // (doc #20: graceful return).
                                                        springDragBack()
                                                    },
                                                    onDragCancel = {
                                                        grabbed = false
                                                        ghostAlpha = 0f
                                                        // Keep predictedGhosts populated so
                                                        // balls spring back smoothly.
                                                        springDragBack()
                                                    },
                                                ) { change, dragAmount ->
                                                    change.consume()
                                                    totalX += dragAmount.x
                                                    totalY += dragAmount.y

                                                    // Flick energy: blend recent speed so a
                                                    // decisive swipe commits early
                                                    // (doc: "Gesture controls energy").
                                                    val now = change.uptimeMillis
                                                    if (lastTime > 0L) {
                                                        val dt = (now - lastTime).coerceAtLeast(1L)
                                                        val step =
                                                            kotlin.math
                                                                .hypot(
                                                                    dragAmount.x.toDouble(),
                                                                    dragAmount.y.toDouble(),
                                                                ).toFloat() / dt
                                                        velocity = velocity * 0.55f + step * 0.45f
                                                    }
                                                    lastTime = now

                                                    if (axis == 0 &&
                                                        kotlin.math.hypot(
                                                            totalX.toDouble(),
                                                            totalY.toDouble(),
                                                        ) > 12f
                                                    ) {
                                                        axis = if (abs(totalX) > abs(totalY)) 1 else 2
                                                        // Direction just locked — compute prediction
                                                        // ghosts and full travel paths so balls
                                                        // follow their actual path during drag
                                                        // (doc #1 + task 6.2).  Recompute if
                                                        // direction flips.
                                                        val cw = clockwiseFor()
                                                        lastPredictedCw = cw
                                                        val paths = viewModel.previewRotationPaths(cw)
                                                        dragPaths = paths.associate { (id, path) -> id to path }
                                                        predictedGhosts = paths.map { (id, path) -> id to path.last() }
                                                    }
                                                    if (axis == 0) return@detectDragGestures

                                                    // Direction flip check: if the player drags
                                                    // back past the start and crosses to the other
                                                    // direction, recompute the prediction and paths.
                                                    val currentCw = clockwiseFor()
                                                    if (currentCw != lastPredictedCw && progressFor() > 0.05f) {
                                                        lastPredictedCw = currentCw
                                                        val paths = viewModel.previewRotationPaths(currentCw)
                                                        dragPaths = paths.associate { (id, path) -> id to path }
                                                        predictedGhosts = paths.map { (id, path) -> id to path.last() }
                                                    }

                                                    // The world leans into the finger — the drag
                                                    // IS the input (doc #1/#20, task 6.2). Tilt is
                                                    // live whenever the world is free; during settle
                                                    // the drag is tracked but inert.
                                                    // FX-81: never tilt a decided board or a board
                                                    // being replayed by the solution cinema.
                                                    val canTilt =
                                                        !awaitingSettle &&
                                                            state.status == GameStatus.PLAYING &&
                                                            !state.playback &&
                                                            replayMoves == null
                                                    if (canTilt) {
                                                        val sign = if (currentCw) 1f else -1f
                                                        // Task 6.2: clamp at 1.0 — balls sit at
                                                        // their destinations but the rotation does
                                                        // NOT commit until the player releases.
                                                        // This makes the drag a true "tilt and
                                                        // release" interaction.
                                                        fingerProgress = sign *
                                                            progressFor()
                                                                .coerceIn(0f, 1f)

                                                        // Ghost fade: appear as the drag gets
                                                        // serious (past 30%), full at 80%.
                                                        ghostAlpha = (abs(fingerProgress) - 0.3f)
                                                            .coerceIn(0f, 1f) / 0.5f
                                                    }

                                                    // Settle→re-arm for chained swipes: once the
                                                    // world finishes turning, the same gesture may
                                                    // chain the next rotation. But we no longer
                                                    // auto-commit mid-drag — the player must
                                                    // release and re-swipe (task 6.2: commit on
                                                    // release). This gives the player full control
                                                    // to cancel by dragging back.
                                                }
                                            },
                                )

                                // Live gravity preview (doc #1: "free-angle with
                                // snap zones"): while the finger drags, show which
                                // way gravity will pull after the commit.  The drag
                                // is the input — this makes the cause-effect visible.
                                // A soft mint halo grounds the arrow so it reads as
                                // part of the HUD, not a stray glyph.
                                if (grabbed && abs(fingerProgress) > 0.15f && !awaitingSettle) {
                                    // Cached full-alpha halo brush — the per-frame
                                    // alpha modulation is applied via the draw
                                    // `alpha` param instead of reallocating a
                                    // radial gradient (perf task 1.4).
                                    val haloBrush =
                                        remember {
                                            androidx.compose.ui.graphics.Brush.radialGradient(
                                                colors =
                                                    listOf(
                                                        Mint,
                                                        androidx.compose.ui.graphics.Color.Transparent,
                                                    ),
                                            )
                                        }
                                    val nextRotation =
                                        if (fingerProgress > 0f) {
                                            state.rotation.rotateClockwise()
                                        } else {
                                            state.rotation.rotateCounterClockwise()
                                        }
                                    val arrow =
                                        when (nextRotation.toGravity()) {
                                            com.littlebridge.turn.domain.model.Direction.DOWN -> stringResource(R.string.gravity_down)
                                            com.littlebridge.turn.domain.model.Direction.UP -> stringResource(R.string.gravity_up)
                                            com.littlebridge.turn.domain.model.Direction.LEFT -> stringResource(R.string.gravity_left)
                                            com.littlebridge.turn.domain.model.Direction.RIGHT -> stringResource(R.string.gravity_right)
                                        }
                                    val intensity = (abs(fingerProgress) * 0.75f).coerceIn(0f, 0.75f)
                                    Box(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(top = 2.dp)
                                                .size(56.dp)
                                                .graphicsLayer {
                                                    scaleX = 0.7f + 0.3f * intensity / 0.75f
                                                    scaleY = 0.7f + 0.3f * intensity / 0.75f
                                                },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        androidx.compose.foundation.Canvas(
                                            modifier = Modifier.matchParentSize(),
                                        ) {
                                            drawCircle(
                                                brush = haloBrush,
                                                alpha = 0.22f * intensity,
                                                radius = size.minDimension / 2f,
                                            )
                                        }
                                        Text(
                                            text = arrow,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Mint.copy(alpha = intensity),
                                        )
                                    }
                                }

                                // Blind challenge: the world hides itself mid-turn.
                                if (hasChallenge(Challenge.BLIND) && awaitingSettle) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .matchParentSize()
                                                .background(Night.copy(alpha = 0.94f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.game_blind_placeholder),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = Mist,
                                        )
                                    }
                                }

                                // Replay banner while a recorded/optimal run plays.
                                if (replayMoves != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Violet.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(top = 6.dp),
                                    ) {
                                        Text(
                                            text = replayLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Snow,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }

                            // Teach through play: hint only until first rotation ever
                            // (doc: "Tutorial Interaction" — a tiny animated hand).
                            // Gated to RESUMED + full-motion (perf task 1.5b): the
                            // hand holds a neutral pose instead of ticking forever.
                            AnimatedVisibility(visible = showRotateHint(state, rotateHintSeen)) {
                                val handTransition =
                                    rememberAmbientTransition(
                                        enabled = !reducedMotion,
                                        label = "handHint",
                                    )
                                val handPhaseState =
                                    handTransition?.animateFloat(
                                        initialValue = 0f,
                                        targetValue = 1f,
                                        animationSpec =
                                            androidx.compose.animation.core.infiniteRepeatable(
                                                animation =
                                                    androidx.compose.animation.core.tween(
                                                        durationMillis = 1300,
                                                        easing = androidx.compose.animation.core.LinearEasing,
                                                    ),
                                                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                                            ),
                                        label = "handPhase",
                                    )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.game_tutorial_hand),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier =
                                            Modifier.graphicsLayer {
                                                val handPhase = handPhaseState?.value ?: 0.5f
                                                translationX = (handPhase - 0.5f) * 26.dp.toPx()
                                                alpha = 0.5f + 0.5f * handPhase
                                            },
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.game_tutorial_swipe),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Mist,
                                    )
                                }
                            }

                            // Bottom controls: subtle, board is the hero.
                            AnimatedVisibility(visible = !cinema, modifier = Modifier.graphicsLayer { alpha = hudAlpha }) {
                                // FX-76: a MAX_TURNS failure is just one over-cap
                                // rotation — Undo must be able to rewind it.
                                val canUndoNow =
                                    state.isUndoAvailable &&
                                        !hasChallenge(Challenge.NO_UNDO) &&
                                        !state.playback &&
                                        (
                                            state.status == GameStatus.PLAYING ||
                                                (state.status == GameStatus.FAILED && state.maxTurns > 0)
                                        )
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 600.dp)
                                            .padding(horizontal = 28.dp)
                                            .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ControlButton(
                                        label = stringResource(R.string.glyph_undo),
                                        description = stringResource(R.string.cd_undo),
                                        enabled = canUndoNow,
                                        // Hold to rewind through history (doc: "Time-Rewind").
                                        holdRepeat = {
                                            if (canUndoNow) {
                                                if (state.usedUndo &&
                                                    isPremium != com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM
                                                ) {
                                                    showPaywall = "undo_limit"
                                                } else {
                                                    awaitingSettle = false
                                                    pendingTurn = null
                                                    soundManager.undo()
                                                    viewModel.onAction(GameAction.Undo)
                                                }
                                            }
                                        },
                                        onClick = {
                                            if (!canUndoNow) return@ControlButton
                                            if (state.usedUndo &&
                                                isPremium != com.littlebridge.turn.data.monetization.entitlement.EntitlementType.PREMIUM
                                            ) {
                                                showPaywall = "undo_limit"
                                            } else {
                                                awaitingSettle = false
                                                pendingTurn = null
                                                soundManager.undo()
                                                viewModel.onAction(GameAction.Undo)
                                            }
                                        },
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                        // Left-handed setting mirrors the rotate pair
                                        // so the primary direction sits under the thumb.
                                        if (leftHanded) {
                                            ControlButton(
                                                label = stringResource(R.string.glyph_cw),
                                                description = stringResource(R.string.cd_rotate_clockwise),
                                                accent = true,
                                                enabled = state.status == GameStatus.PLAYING && !awaitingSettle,
                                                onClick = { commitTurn(true) },
                                            )
                                            ControlButton(
                                                label = stringResource(R.string.glyph_ccw),
                                                description = stringResource(R.string.cd_rotate_counter_clockwise),
                                                accent = true,
                                                enabled = state.status == GameStatus.PLAYING && !awaitingSettle,
                                                onClick = { commitTurn(false) },
                                            )
                                        } else {
                                            ControlButton(
                                                label = stringResource(R.string.glyph_ccw),
                                                description = stringResource(R.string.cd_rotate_counter_clockwise),
                                                accent = true,
                                                enabled = state.status == GameStatus.PLAYING && !awaitingSettle,
                                                onClick = { commitTurn(false) },
                                            )
                                            ControlButton(
                                                label = stringResource(R.string.glyph_cw),
                                                description = stringResource(R.string.cd_rotate_clockwise),
                                                accent = true,
                                                enabled = state.status == GameStatus.PLAYING && !awaitingSettle,
                                                onClick = { commitTurn(true) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Strings resolved at the composable level for use inside
                // non-composable lambdas (replay labels, share text).
                val replayLabelText = stringResource(R.string.game_replay_label)
                val optimalSolutionLabelText = stringResource(R.string.game_optimal_solution_label)
                val glyphCw = stringResource(R.string.glyph_cw)
                val glyphCcw = stringResource(R.string.glyph_ccw)
                val starFilled = stringResource(R.string.star_filled)
                val starEmpty = stringResource(R.string.star_empty)
                val shareTitleDaily = stringResource(R.string.share_title_daily, state.levelNumber)
                val shareTitleEndless = stringResource(R.string.share_title_endless)
                val shareTitleLab = stringResource(R.string.share_title_lab)
                val shareTitleCustom = stringResource(R.string.share_title_custom)
                val shareTitleLevel = stringResource(R.string.share_title_level, state.levelNumber)
                val shareTurnLabel = pluralStringResource(R.plurals.turns_count, state.moveCount, state.moveCount)
                val shareStarsString = starFilled.repeat(state.earnedStars) + starEmpty.repeat(3 - state.earnedStars)
                val shareSolvedBody = stringResource(R.string.share_solved_body, shareTurnLabel, shareStarsString)
                val shareSeedChallenge = PendingGame.seedCode?.let { stringResource(R.string.share_seed_challenge, it) }
                val shareChooserTitle = stringResource(R.string.share_chooser_title)

                OverlayAnimated(
                    visible =
                        state.isWon && !state.experimental && !awaitingSettle &&
                            !state.playback && replayMoves == null,
                    paneTitleText = stringResource(R.string.win_solved),
                ) {
                    WinOverlay(
                        moveCount = state.moveCount,
                        stars = state.earnedStars,
                        eleganceStars = state.eleganceStars,
                        isNewBest = state.isNewBest,
                        coinsCollected = if (state.coinsDoubled) state.coinsDisplay else state.collectedCoins.size,
                        totalCoins = state.totalCoins,
                        isPerfectRun = state.isPerfectRun,
                        levelId = state.levelId,
                        nextLabel =
                            when {
                                mode == GameMode.DAILY -> {
                                    stringResource(R.string.win_next_done)
                                }

                                mode == GameMode.ENDLESS -> {
                                    stringResource(R.string.win_next_puzzle)
                                }

                                mode == GameMode.CAMPAIGN && state.levelNumber >= 100 -> {
                                    stringResource(R.string.win_next_finish)
                                }

                                else -> {
                                    stringResource(R.string.win_next_level)
                                }
                            },
                        onNextLevel = {
                            // FX-78: backend single-flight is authoritative; this
                            // guard also prevents a second navigation callback.
                            if (adsManager.interstitialInFlight.value) return@WinOverlay
                            soundManager.tap()
                            when (mode) {
                                GameMode.DAILY -> {
                                    // Interstitial at daily completion (PRD §9)
                                    scope.launch {
                                        adsManager.showInterstitial(
                                            placement = com.littlebridge.turn.data.ads.core.AdPlacement.DAILY_COMPLETE,
                                            onDismissed = { onBackClick() },
                                            onFailed = { onBackClick() },
                                        )
                                    }
                                }

                                GameMode.CUSTOM -> {
                                    onBackClick()
                                }

                                GameMode.ENDLESS -> {
                                    // Task 6.4: difficulty scales with run count,
                                    // and stacked modifiers accumulate every 3rd level.
                                    val nextRun = endlessSolvedThisRun + 1
                                    val difficulty = (1 + nextRun / 3).coerceAtMost(5)
                                    PendingGame.endlessSolvedThisRun = endlessSolvedThisRun
                                    PendingGame.endlessDifficulty = difficulty
                                    // Stack modifiers based on total run count.
                                    val stacked = endlessStackedModifiers(nextRun)
                                    scope.launch {
                                        // MIRROR/FRAGILE in the stack change the
                                        // physics — generate under those rules so
                                        // a stacked board can't be impossible.
                                        val generated =
                                            withContext(Dispatchers.Default) {
                                                generateSolvableWith(stacked, System.currentTimeMillis(), difficulty)
                                            }
                                        if (generated != null) {
                                            val (level, usedSeed) = generated
                                            PendingGame.level = level.copy(id = "endless")
                                            PendingGame.challenge = stacked.firstOrNull()
                                            PendingGame.stackedChallenges = stacked
                                            challenge = stacked.firstOrNull()
                                            PendingGame.seedCode = SeedCodec.encode(usedSeed)
                                            PendingGame.startRun(PendingGame.seedCode)
                                            PendingGame.prepareRules(
                                                stacked,
                                                level.toGameState().allowUndo,
                                                sandboxEnabled = false,
                                            )
                                            applyChallengeRules()
                                            awaitingSettle = false
                                            viewModel.loadLevel(
                                                0,
                                                level.toGameState(),
                                                rules = PendingGame.rules(),
                                                startState = level.toGameState(),
                                            )
                                            scope.launch {
                                                pendingGameStore.save(snapshotRun(viewModel.currentGameState()), session = pendingSession)
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    // Interstitial at campaign level completion (PRD §9)
                                    scope.launch {
                                        adsManager.showInterstitial(
                                            placement = com.littlebridge.turn.data.ads.core.AdPlacement.LEVEL_COMPLETE,
                                            onDismissed = { onNextLevel() },
                                            onFailed = { onNextLevel() },
                                        )
                                    }
                                }
                            }
                        },
                        onReplay = {
                            soundManager.tap()
                            analytics.log(AnalyticsEvents.LEVEL_RESTART, mapOf("mode" to mode.name, "level" to state.levelId))
                            analytics.log(AnalyticsEvents.WIN_OVERLAY_TAP, mapOf("action" to "replay", "level" to state.levelId))
                            awaitingSettle = false
                            pendingTurn = null
                            viewModel.onAction(GameAction.Restart)
                        },
                        onExperiment =
                            if (mode != GameMode.ENDLESS) {
                                {
                                    soundManager.tap()
                                    analytics.log(
                                        AnalyticsEvents.WIN_OVERLAY_TAP,
                                        mapOf("action" to "experiment", "level" to state.levelId),
                                    )
                                    viewModel.beginExperiment()
                                }
                            } else {
                                null
                            },
                        onWatchReplay =
                            if (mode == GameMode.CAMPAIGN) {
                                {
                                    soundManager.tap()
                                    analytics.log(
                                        AnalyticsEvents.WIN_OVERLAY_TAP,
                                        mapOf("action" to "watch_replay", "level" to state.levelId),
                                    )
                                    scope.launch {
                                        val encoded = progressRepository.getReplay(state.levelId).first()
                                        if (!encoded.isNullOrEmpty()) {
                                            replayLabel = replayLabelText
                                            replayMoves =
                                                encoded.map { c ->
                                                    if (c == 'C') Rotation.CLOCKWISE else Rotation.COUNTER_CLOCKWISE
                                                }
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                        onShowOptimal =
                            if (mode != GameMode.SANDBOX) {
                                {
                                    soundManager.tap()
                                    analytics.log(
                                        AnalyticsEvents.WIN_OVERLAY_TAP,
                                        mapOf("action" to "show_optimal", "level" to state.levelId),
                                    )
                                    // BFS solve — off the main thread.
                                    scope.launch {
                                        val solution =
                                            withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                viewModel.optimalSolution()
                                            }
                                        if (solution.isNotEmpty()) {
                                            replayLabel = optimalSolutionLabelText
                                            replayMoves = solution
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                        onShare = {
                            soundManager.tap()
                            analytics.log(AnalyticsEvents.WIN_OVERLAY_TAP, mapOf("action" to "share", "level" to state.levelId))
                            val title =
                                when (mode) {
                                    GameMode.DAILY -> shareTitleDaily
                                    GameMode.ENDLESS -> shareTitleEndless
                                    GameMode.SANDBOX -> shareTitleLab
                                    GameMode.CUSTOM -> shareTitleCustom
                                    else -> shareTitleLevel
                                }
                            val arrows =
                                state.moveHistory
                                    .map { if (it == Rotation.CLOCKWISE) glyphCw else glyphCcw }
                                    .joinToString(" ")
                            val challengeLine = if (mode == GameMode.ENDLESS) shareSeedChallenge else null
                            val shareText =
                                buildString {
                                    appendLine(title)
                                    appendLine(shareSolvedBody)
                                    if (arrows.isNotEmpty()) appendLine(arrows)
                                    challengeLine?.let { appendLine(it) }
                                }
                            // Daily share image (task 6.5): polished image with
                            // puzzle number, stars, streak, and CTA. Rendering
                            // runs off-main inside the share helpers.
                            scope.launch {
                                if (mode == GameMode.DAILY) {
                                    val epochDay =
                                        java.time.LocalDate
                                            .now()
                                            .toEpochDay()
                                    val puzzleNum = epochDay - 19723L
                                    shareDailyResult(
                                        context = context,
                                        state = state,
                                        puzzleNumber = puzzleNum,
                                        stars = state.earnedStars,
                                        moves = state.moveCount,
                                        streak = dailyStreak,
                                        shareText = shareText,
                                        chooserTitle = shareChooserTitle,
                                    )
                                } else {
                                    shareResult(context, state, title, shareText, shareChooserTitle)
                                }
                            }
                        },
                        onWatchAdForDoubleReward =
                            if (state.totalCoins > 0 && !state.coinsDoubled && !adInProgress) {
                                {
                                    adInProgress = true
                                    scope.launch {
                                        try {
                                            adsManager.showRewarded(
                                                placement = com.littlebridge.turn.data.ads.core.AdPlacement.DOUBLE_REWARD,
                                                onReward = { viewModel.doubleReward() },
                                                onDismissed = { adInProgress = false },
                                                onFailed = { adInProgress = false },
                                            )
                                        } catch (e: Exception) {
                                            adInProgress = false
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                        coinsDoubled = state.coinsDoubled,
                    )
                }

                OverlayAnimated(
                    visible = state.isFailed && !awaitingSettle && !state.playback && replayMoves == null,
                    paneTitleText =
                        stringResource(
                            if (hasChallenge(Challenge.MAX_TURNS)) R.string.fail_out_of_turns else R.string.fail_fell,
                        ),
                ) {
                    FailOverlay(
                        turnLimit = hasChallenge(Challenge.MAX_TURNS),
                        onWatchAdForExtraLife =
                            if (mode == GameMode.ENDLESS &&
                                adsManager.canShow(
                                    com.littlebridge.turn.data.ads.core.AdPlacement.EXTRA_LIFE,
                                ) && !adInProgress
                            ) {
                                {
                                    adInProgress = true
                                    scope.launch {
                                        try {
                                            adsManager.showRewarded(
                                                placement = com.littlebridge.turn.data.ads.core.AdPlacement.EXTRA_LIFE,
                                                onReward = {
                                                    // Resume the current level without resetting the run
                                                    awaitingSettle = false
                                                    viewModel.onAction(GameAction.Resume)
                                                },
                                                onDismissed = { adInProgress = false },
                                                onFailed = { adInProgress = false },
                                            )
                                        } catch (e: Exception) {
                                            adInProgress = false
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                        onRetry = {
                            soundManager.tap()
                            when (mode) {
                                // One fall ends the run (doc: "Endless Mode").
                                GameMode.ENDLESS -> {
                                    // Interstitial at endless run end (PRD §9)
                                    val resetRun = {
                                        endlessSolvedThisRun = 0
                                        PendingGame.endlessSolvedThisRun = 0
                                        PendingGame.endlessDifficulty = 1
                                        PendingGame.stackedChallenges = emptyList()
                                        PendingGame.challenge = null
                                        challenge = null
                                        val seed = System.currentTimeMillis()
                                        val level =
                                            LevelGenerator().generate(
                                                seed = seed,
                                                difficulty = 1,
                                            )
                                        if (level != null) {
                                            PendingGame.level = level.copy(id = "endless")
                                            PendingGame.seedCode = SeedCodec.encode(seed)
                                            PendingGame.startRun(PendingGame.seedCode)
                                            PendingGame.prepareRules(
                                                emptyList(),
                                                level.toGameState().allowUndo,
                                                sandboxEnabled = false,
                                            )
                                            applyChallengeRules()
                                            awaitingSettle = false
                                            viewModel.loadLevel(
                                                0,
                                                level.toGameState(),
                                                rules = PendingGame.rules(),
                                                startState = level.toGameState(),
                                            )
                                            scope.launch {
                                                pendingGameStore.save(snapshotRun(viewModel.currentGameState()), session = pendingSession)
                                            }
                                        } else {
                                            awaitingSettle = false
                                            pendingTurn = null
                                            viewModel.onAction(GameAction.Restart)
                                        }
                                        Unit
                                    }
                                    scope.launch {
                                        adsManager.showInterstitial(
                                            placement = com.littlebridge.turn.data.ads.core.AdPlacement.ENDLESS_RUN_END,
                                            onDismissed = resetRun,
                                            onFailed = resetRun,
                                        )
                                    }
                                }

                                else -> {
                                    analytics.log(AnalyticsEvents.LEVEL_RESTART, mapOf("mode" to mode.name, "level" to state.levelId))
                                    awaitingSettle = false
                                    pendingTurn = null
                                    viewModel.onAction(GameAction.Restart)
                                }
                            }
                        },
                    )
                }

                // "What If?" mode bar (doc: "What If? Mode").
                androidx.compose.animation.AnimatedVisibility(visible = state.experimental) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Violet.copy(alpha = 0.9f),
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.game_experimenting),
                                style = MaterialTheme.typography.labelLarge,
                                color = Snow,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            val doneInteraction = rememberPressInteraction()
                            Text(
                                text = stringResource(R.string.game_experiment_done),
                                style = MaterialTheme.typography.labelLarge,
                                color = Snow,
                                modifier =
                                    Modifier
                                        .pressScale(doneInteraction)
                                        .clickable(
                                            interactionSource = doneInteraction,
                                            indication = null,
                                        ) {
                                            soundManager.tap()
                                            viewModel.endExperiment()
                                        },
                            )
                        }
                    }
                }
            }

            // Banner ad — fixed at the bottom of the game screen.
            // The game content above uses weight(1f) so it shifts up to
            // make room. Premium users never see this (canShow returns false).
            if (adsManager.canShow(AdPlacement.GAME_BOTTOM)) {
                Surface(
                    color = Color(0xFF0D0A1F),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdsBanner(placement = AdPlacement.GAME_BOTTOM)
                }
            }
        }
    }
}

// Locks input through the full turn sequence: resistance + rotation +
// gravity wake + the longest possible ball travel + bounce. Win/fail
// overlays stay hidden until this clears so the animation is never
// interrupted mid-flight (doc: "Let the player see their success").
private val SETTLE_DURATION_MS: Long
    get() =
        GameMotion.ROTATE_RESISTANCE_MS + GameMotion.BOARD_ROTATION_MS +
            GameMotion.GRAVITY_WAKE_PAUSE_MS + GameMotion.MAX_BALL_TRAVEL_MS +
            GameMotion.BALL_BOUNCE_MS + 120L

private fun showRotateHint(
    state: GameUiState,
    rotateHintSeen: Boolean,
): Boolean =
    !rotateHintSeen &&
        state.board != null &&
        state.moveCount == 0 &&
        state.status == GameStatus.PLAYING

private fun worldOf(levelNumber: Int): Int = SettingsRepository.worldIndexOf(levelNumber) + 1

/** Recent rotation history (doc: "Undo History"): oldest first, latest emphasized. */
@Composable
private fun TurnHistoryStrip(
    history: List<Rotation>,
    modifier: Modifier = Modifier,
) {
    val visible = history.takeLast(8)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visible.forEachIndexed { index, rotation ->
            val isLatest = index == visible.lastIndex
            Text(
                text = if (rotation == Rotation.CLOCKWISE) stringResource(R.string.glyph_cw) else stringResource(R.string.glyph_ccw),
                style = MaterialTheme.typography.labelLarge,
                color = if (isLatest) Snow else Mist.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
internal fun HintButton(
    enabled: Boolean,
    hintLevel: Int,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    val hintCd = stringResource(R.string.cd_hint)
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = if (enabled) 8.dp else 0.dp,
        modifier =
            Modifier
                .size(48.dp)
                .pressScale(interaction),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    )
                    // Label and click action must be on the SAME node — a
                    // labelled parent with a clickable child is unfocusable
                    // for TalkBack's action menu.
                    .semantics {
                        contentDescription = hintCd
                        role = Role.Button
                    },
            contentAlignment = Alignment.Center,
        ) {
            // Jewel surface with a gold rim — the hint is the premium tool.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF4A3A2A).copy(alpha = 0.92f), Color(0xFF2A2038).copy(alpha = 0.92f)),
                            ),
                        ).border(1.5.dp, Brush.verticalGradient(listOf(Gold, Color(0xFFE8930C))), CircleShape),
            )
            Icon(
                painter = painterResource(R.drawable.ic_prem_hint),
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(22.dp),
            )
            // Live hint level from game state — only when the player has
            // already revealed something.
            if (hintLevel > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Gold),
                ) {
                    Text(
                        text = hintLevel.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF3A2B10),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun HintPanel(
    hintText: String?,
    hintSolution: List<Rotation>,
) {
    AnimatedVisibility(visible = hintText != null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NightElevated.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = hintText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Mist,
                    textAlign = TextAlign.Center,
                )
                if (hintSolution.isNotEmpty()) {
                    val glyphCw = stringResource(R.string.glyph_cw)
                    val glyphCcw = stringResource(R.string.glyph_ccw)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text =
                            hintSolution
                                .map { if (it == Rotation.CLOCKWISE) glyphCw else glyphCcw }
                                .joinToString("  "),
                        style = MaterialTheme.typography.titleMedium,
                        color = Snow,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
internal fun OverlayAnimated(
    visible: Boolean,
    paneTitleText: String = "",
    content: @Composable () -> Unit,
) {
    // Win/fail/hint transitions snap instead of sliding under reduced
    // motion (task 3.6).
    val reducedMotion = LocalReducedMotion.current
    val duration = motionMillis(GameMotion.SCREEN_TRANSITION_MS, reducedMotion)
    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(
                animationSpec =
                    androidx.compose.animation.core
                        .tween(duration),
            ) +
                slideInVertically(
                    animationSpec =
                        androidx.compose.animation.core
                            .tween(duration),
                ) { it / 4 },
        exit =
            fadeOut(
                animationSpec =
                    androidx.compose.animation.core
                        .tween(duration),
            ) +
                slideOutVertically(
                    animationSpec =
                        androidx.compose.animation.core
                            .tween(duration),
                ) { it / 4 },
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Night.copy(alpha = 0.55f))
                    .semantics {
                        if (paneTitleText.isNotEmpty()) paneTitle = paneTitleText
                    },
        ) {
            // FX-81/R-21: shared scrim consumes every pointer event so taps
            // and swipes cannot reach the board behind the result overlay.
            ConsumeInputScrim(content = content)
        }
    }
}

@Composable
private fun WinOverlay(
    moveCount: Int,
    stars: Int,
    eleganceStars: Int = 0,
    isNewBest: Boolean,
    coinsCollected: Int = 0,
    totalCoins: Int = 0,
    isPerfectRun: Boolean = false,
    nextLabel: String = stringResource(R.string.win_next_level),
    levelId: String? = null,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onExperiment: (() -> Unit)? = null,
    onWatchReplay: (() -> Unit)? = null,
    onShowOptimal: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onWatchAdForDoubleReward: (() -> Unit)? = null,
    coinsDoubled: Boolean = false,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 44.dp),
        ) {
            Text(
                text = stringResource(R.string.win_solved),
                style =
                    MaterialTheme.typography.headlineLarge.copy(
                        brush =
                            Brush.verticalGradient(
                                listOf(StatsTop, StatsBottom),
                            ),
                    ),
                modifier =
                    Modifier.semantics {
                        // Announce the outcome without requiring focus (task 3.4).
                        liveRegion = LiveRegionMode.Polite
                    },
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Two-axis star rating (doc #7): efficiency + elegance.
            StarRow(stars)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.game_elegance_icon),
                    style = MaterialTheme.typography.labelMedium,
                    color = Mist,
                )
                EleganceRow(eleganceStars)
            }

            // Coins collected (doc #6: collectibles).
            if (totalCoins > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.win_coins_format, coinsCollected, totalCoins),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (coinsCollected >= totalCoins) Gold else Mist,
                )
                // Rewarded ad: double coins (PRD §11)
                if (onWatchAdForDoubleReward != null && !coinsDoubled && coinsCollected > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OverlayLink(
                        stringResource(R.string.ad_watch_double_coins),
                        onWatchAdForDoubleReward,
                    )
                }
            }

            // Perfect run: no undo + optimal + all coins (doc #6).
            if (isPerfectRun) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Gold.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = stringResource(R.string.win_perfect_run),
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            } else if (stars == 3) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Gold.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = stringResource(R.string.win_perfect),
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = pluralStringResource(R.plurals.turns_count, moveCount, moveCount),
                style = MaterialTheme.typography.labelLarge,
                color = Mist,
            )

            if (isNewBest) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Mint.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = stringResource(R.string.win_new_best),
                        style = MaterialTheme.typography.labelMedium,
                        color = Mint,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }

            // Difficulty rating (task 5.8): let players rate the level.
            if (levelId != null) {
                Spacer(modifier = Modifier.height(16.dp))
                LevelDifficultyRating(levelId = levelId)
            }

            Spacer(modifier = Modifier.height(26.dp))

            // The victory CTA — the same tactile gradient language as the
            // home screen's play button.
            GameButton(
                label = nextLabel,
                gradient = GameGradients.Play,
                onClick = onNextLevel,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (onExperiment != null) {
                    OverlayLink(stringResource(R.string.win_link_experiment), onExperiment)
                }
                if (onWatchReplay != null) {
                    OverlayLink(stringResource(R.string.win_link_watch_replay), onWatchReplay)
                }
                if (onShowOptimal != null) {
                    OverlayLink(stringResource(R.string.win_link_show_optimal), onShowOptimal)
                }
                OverlayLink(stringResource(R.string.win_link_replay_level), onReplay)
                if (onShare != null) {
                    OverlayLink(stringResource(R.string.win_link_share), onShare)
                }
            }
        }
    }
}

/**
 * Difficulty rating widget (task 5.8): 5-dot scale letting players
 * rate how hard they found the level. Stored locally via
 * [LevelRatingRepository] and sync-ready for aggregate difficulty.
 */
@Composable
private fun LevelDifficultyRating(levelId: String) {
    val context = LocalContext.current
    val ratingRepo =
        remember {
            com.littlebridge.turn.data.level
                .LevelRatingRepository(context)
        }
    val currentRating by ratingRepo.getRating(levelId).collectAsState(initial = 0)
    val scope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.rate_difficulty),
            style = MaterialTheme.typography.labelMedium,
            color = Mist,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..5) {
                val interaction = rememberPressInteraction()
                val isSelected = i <= currentRating
                val dotDescription = stringResource(R.string.cd_rate_difficulty, i)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .pressScale(interaction)
                            .clickable(interactionSource = interaction, indication = null) {
                                scope.launch {
                                    ratingRepo.setRating(levelId, i)
                                    context.turnApp.analytics.log(
                                        AnalyticsEvents.DIFFICULTY_RATED,
                                        mapOf("level" to levelId, "rating" to i),
                                    )
                                }
                            }.semantics {
                                contentDescription = dotDescription
                                role = Role.Button
                            },
                ) {
                    Text(
                        text = "●",
                        style = MaterialTheme.typography.titleLarge,
                        // Unselected dots must still clear 4.5:1 on the HUD.
                        color = if (isSelected) Violet else Mist.copy(alpha = 0.7f),
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                }
            }
        }
        if (currentRating > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text =
                    com.littlebridge.turn.data.level
                        .difficultyLabel(currentRating),
                style = MaterialTheme.typography.labelSmall,
                color = Mist.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun OverlayLink(
    label: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Mist.copy(alpha = 0.08f))
                .border(
                    width = 1.dp,
                    color = Mist.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(20.dp),
                ).pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Mist.copy(alpha = 0.85f),
        )
    }
}

/** Share card (doc: "Share Result", "Can You Beat This?"): board image + solution. */
private suspend fun shareResult(
    context: android.content.Context,
    state: GameUiState,
    title: String,
    shareText: String,
    chooserTitle: String,
) {
    // Puzzle Photography: attach a rendered board image when possible.
    // Rendering + PNG compression are off-main (audit P1-9); only the chooser
    // launch returns to the main thread.
    val file =
        state.board?.let { board ->
            withContext(kotlinx.coroutines.Dispatchers.Default) {
                runCatching {
                    val bitmap =
                        com.littlebridge.turn.ui.share.BoardImageRenderer.render(
                            board = board,
                            balls = state.objects.filterIsInstance<com.littlebridge.turn.domain.model.Ball>(),
                            targets = state.targets,
                            solution = state.moveHistory,
                            title = title,
                            context = context,
                        )
                    com.littlebridge.turn.ui.share.BoardImageRenderer.saveToCache(
                        context,
                        bitmap,
                        "turn_share.png",
                    )
                }.getOrNull()
            }
        }
    val intent =
        if (file != null) {
            val uri =
                androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            }
        }
    withContext(kotlinx.coroutines.Dispatchers.Main) {
        context.startActivity(android.content.Intent.createChooser(intent, chooserTitle))
    }
}

/**
 * Daily share card (task 6.5): polished image with puzzle number, stars,
 * streak, solution arrows, and a "can you beat today's puzzle?" CTA.
 */
private suspend fun shareDailyResult(
    context: android.content.Context,
    state: GameUiState,
    puzzleNumber: Long,
    stars: Int,
    moves: Int,
    streak: Int,
    shareText: String,
    chooserTitle: String,
) {
    // Render + PNG encode off-main; chooser launch back on main.
    val file =
        state.board?.let { board ->
            withContext(kotlinx.coroutines.Dispatchers.Default) {
                runCatching {
                    val bitmap =
                        com.littlebridge.turn.ui.share.BoardImageRenderer.renderDaily(
                            board = board,
                            balls = state.objects.filterIsInstance<com.littlebridge.turn.domain.model.Ball>(),
                            targets = state.targets,
                            solution = state.moveHistory,
                            puzzleNumber = puzzleNumber,
                            stars = stars,
                            moves = moves,
                            streak = streak,
                        )
                    com.littlebridge.turn.ui.share.BoardImageRenderer.saveToCache(
                        context,
                        bitmap,
                        "turn_daily_share.png",
                    )
                }.getOrNull()
            }
        }
    val intent =
        if (file != null) {
            val uri =
                androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            // Fallback: text-only share.
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            }
        }
    withContext(kotlinx.coroutines.Dispatchers.Main) {
        context.startActivity(android.content.Intent.createChooser(intent, chooserTitle))
    }
}

@Composable
private fun StarRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { index ->
            val earned = index < stars
            Text(
                text = stringResource(R.string.star_filled),
                style = MaterialTheme.typography.headlineLarge,
                color = if (earned) Gold else OutlineSoft,
                modifier =
                    Modifier.graphicsLayer {
                        scaleX = if (earned) 1f else 0.9f
                        scaleY = if (earned) 1f else 0.9f
                    },
            )
        }
    }
}

/** Elegance axis (doc #7): smaller stars for the direction-change score. */
@Composable
private fun EleganceRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { index ->
            val earned = index < stars
            Text(
                text = stringResource(R.string.elegance_star),
                style = MaterialTheme.typography.titleMedium,
                color = if (earned) Mint else OutlineSoft,
            )
        }
    }
}

@Composable
private fun FailOverlay(
    turnLimit: Boolean,
    onRetry: () -> Unit,
    onWatchAdForExtraLife: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 44.dp),
        ) {
            Text(
                text = if (turnLimit) stringResource(R.string.fail_out_of_turns) else stringResource(R.string.fail_fell),
                style = MaterialTheme.typography.headlineLarge,
                color = Coral,
                modifier =
                    Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text =
                    if (turnLimit) {
                        stringResource(R.string.fail_out_of_turns_body)
                    } else {
                        stringResource(R.string.fail_fell_body)
                    },
                style = MaterialTheme.typography.bodyLarge,
                color = Mist,
            )

            // Rewarded ad: extra life (Endless mode only, PRD §11)
            if (onWatchAdForExtraLife != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PillButton(
                    label = stringResource(R.string.ad_watch_extra_life),
                    container = Mint.copy(alpha = 0.9f),
                    contentColor = Snow,
                    onClick = onWatchAdForExtraLife,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            PillButton(
                label = stringResource(R.string.fail_try_again),
                container = NightElevated,
                contentColor = Snow,
                onClick = onRetry,
                outlined = true,
            )
        }
    }
}

/** Premium circular HUD button: jewel surface, violet→pink rim, gold halo. */
@Composable
private fun CircleIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = 8.dp,
        modifier =
            Modifier
                .size(48.dp)
                .pressScale(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                ).semantics {
                    contentDescription = description
                    role = Role.Button
                },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3A2E6E).copy(alpha = 0.92f), Color(0xFF221A4A).copy(alpha = 0.92f)),
                            ),
                        ).border(
                            1.5.dp,
                            Brush.verticalGradient(listOf(Color(0xFFB79CFF), Color(0xFFFF6AC8))),
                            CircleShape,
                        ),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .border(0.5.dp, Gold.copy(alpha = 0.30f), CircleShape),
            )
            Icon(
                imageVector = icon,
                // Named on the full 48dp Surface instead of this 22dp glyph.
                contentDescription = null,
                tint = Snow,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun ControlButton(
    label: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    accent: Boolean = false,
    holdRepeat: (() -> Unit)? = null,
) {
    val interaction = rememberPressInteraction()
    val pressed by interaction.collectIsPressedAsState()

    // Time-Rewind: holding the button keeps rewinding through history.
    LaunchedEffect(pressed, holdRepeat) {
        if (!pressed || holdRepeat == null || !enabled) return@LaunchedEffect
        delay(420)
        while (true) {
            holdRepeat()
            delay(300)
        }
    }

    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = if (enabled) 10.dp else 0.dp,
        modifier =
            Modifier
                .size(64.dp)
                .semantics {
                    // The glyphs (↻ ↺ ↶) are read poorly by TalkBack; give the
                    // action a real name (task 3.4).
                    contentDescription = description
                    role = Role.Button
                }.pressScale(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    // Availability is also enforced here, not only by the
                    // modifier: a stale frame must never fire a disabled
                    // action (doc: ControlButton guard).
                    onClick = { if (enabled) onClick() },
                ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (accent && enabled) {
                // Soft outer glow behind the primary rotate controls.
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 0.55f }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFF6AC8).copy(alpha = 0.55f), Color.Transparent),
                                ),
                            ).scale(1.35f),
                )
            }
            ControlButtonSurface(accent = accent && enabled)
            // Gloss highlight across the top half of accent buttons.
            if (accent && enabled) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                                    startY = 0f,
                                    endY = 999f,
                                ),
                            ),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium,
                color = if (enabled) Snow else Mist.copy(alpha = 0.6f),
            )
        }
    }
}

/** The control's jewel body: pink→violet gradient with gold rim, or dark. */
@Composable
private fun ControlButtonSurface(accent: Boolean) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    if (accent) {
                        Brush.verticalGradient(listOf(Color(0xFFFF6AC8), Color(0xFF8A5CF6)))
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A2E6E).copy(alpha = 0.92f), Color(0xFF221A4A).copy(alpha = 0.92f)),
                        )
                    },
                ).border(
                    width = if (accent) 2.dp else 1.5.dp,
                    brush =
                        if (accent) {
                            Brush.verticalGradient(listOf(Color(0xFFFFD76A), Color(0xFFE8930C)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFB79CFF), Color(0xFF6C4BF4)))
                        },
                    shape = CircleShape,
                ),
    )
}

@Composable
private fun PillButton(
    label: String,
    container: Color,
    contentColor: Color,
    onClick: () -> Unit,
    outlined: Boolean = false,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        border =
            if (outlined) {
                androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft)
            } else {
                null
            },
        shadowElevation = if (outlined) 0.dp else 8.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .pressScale(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

private class GameViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val analytics: Analytics,
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
        GameViewModel(progressRepository, analytics, TurnApplication.instance.stringResolver) as T
}

// ═══════════════════════════════════════════════════════════════════
// CHALLENGE MODIFIER BADGE + INFO POPUP (doc #12)
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun ModifierBadge(
    challenge: Challenge,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = Gold.copy(alpha = 0.15f),
        modifier =
            Modifier
                .pressScale(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = challengeName(challenge),
                style = MaterialTheme.typography.labelMedium,
                color = Gold,
            )
            Text(
                text = "ⓘ",
                style = MaterialTheme.typography.labelMedium,
                color = Gold.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun challengeName(challenge: Challenge): String =
    when (challenge) {
        Challenge.FOG -> stringResource(R.string.modifier_fog)
        Challenge.BLIND -> stringResource(R.string.modifier_blind)
        Challenge.MIRROR -> stringResource(R.string.modifier_mirror)
        Challenge.MEMORY -> stringResource(R.string.modifier_memory)
        Challenge.HIDDEN_WALLS -> stringResource(R.string.modifier_hidden_walls)
        Challenge.NO_UNDO -> stringResource(R.string.modifier_no_undo)
        Challenge.MAX_TURNS -> stringResource(R.string.modifier_limited_turns)
        Challenge.FRAGILE -> stringResource(R.string.modifier_fragile)
    }

@Composable
private fun challengeDescription(challenge: Challenge): String =
    when (challenge) {
        Challenge.FOG -> stringResource(R.string.modifier_desc_fog)
        Challenge.BLIND -> stringResource(R.string.modifier_desc_blind)
        Challenge.MIRROR -> stringResource(R.string.modifier_desc_mirror)
        Challenge.MEMORY -> stringResource(R.string.modifier_desc_memory)
        Challenge.HIDDEN_WALLS -> stringResource(R.string.modifier_desc_hidden_walls)
        Challenge.NO_UNDO -> stringResource(R.string.modifier_desc_no_undo)
        Challenge.MAX_TURNS -> stringResource(R.string.modifier_desc_limited_turns)
        Challenge.FRAGILE -> stringResource(R.string.modifier_desc_fragile)
    }

@Composable
private fun ModifierInfoDialog(
    challenge: Challenge,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightElevated,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.modifier_info_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = Mist,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = challengeName(challenge),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Gold,
                )
            }
        },
        text = {
            Text(
                text = challengeDescription(challenge),
                style = MaterialTheme.typography.bodyMedium,
                color = Snow,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.modifier_info_got_it),
                    color = Mint,
                )
            }
        },
    )
}

/**
 * Info-icon dialog: lists every special element present in the current level
 * with a 1–2 line description. Shown when the player taps the info icon.
 */
@Composable
private fun ElementInfoDialog(
    elements: Set<ElementInfo>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightElevated,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.element_dialog_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = Mist,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.element_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Gold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                elements.sortedBy { it.ordinal }.forEach { element ->
                    Row(verticalAlignment = Alignment.Top) {
                        // Miniature board element icon — exact visual match
                        ElementIcon(
                            element = element,
                            modifier = Modifier.padding(end = 10.dp),
                            size = 36.dp,
                        )
                        Column {
                            Text(
                                text = stringResource(element.nameRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = Snow,
                            )
                            Text(
                                text = stringResource(element.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.got_it), color = Mint)
            }
        },
    )
}

/**
 * Auto-shown tutorial dialog: appears the first time a new element is
 * encountered in a campaign level. Shows ALL elements in the level, with
 * newly introduced ones highlighted with a "New!" badge.
 */
@Composable
private fun NewElementDialog(
    allElements: Set<ElementInfo>,
    newElements: Set<ElementInfo>,
    onDismiss: () -> Unit,
) {
    val title =
        stringResource(
            if (newElements.size == 1) R.string.element_new_title_one else R.string.element_new_title_many,
        )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightElevated,
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = Mint,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text =
                        if (newElements.size == 1) {
                            stringResource(newElements.first().nameRes)
                        } else {
                            stringResource(R.string.element_new_count, newElements.size)
                        },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Gold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                allElements.sortedBy { it.ordinal }.forEach { element ->
                    val isNew = element in newElements
                    Row(verticalAlignment = Alignment.Top) {
                        // Miniature board element icon — exact visual match
                        ElementIcon(
                            element = element,
                            modifier = Modifier.padding(end = 10.dp),
                            size = 36.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(element.nameRes),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isNew) Snow else Mist,
                                )
                                if (isNew) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.element_new_badge),
                                        style =
                                            MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        color = Mint,
                                    )
                                }
                            }
                            Text(
                                text = stringResource(element.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.got_it), color = Mint)
            }
        },
    )
}
