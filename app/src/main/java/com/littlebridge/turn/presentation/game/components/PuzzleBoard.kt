package com.littlebridge.turn.presentation.game.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import com.littlebridge.turn.R
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.Direction
import com.littlebridge.turn.domain.model.GameObject
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.Tile
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.ui.character.CharacterId
import com.littlebridge.turn.ui.character.drawCharacterCreature
import com.littlebridge.turn.ui.theme.BoardCell
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.GameMotion
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.LocalHighContrast
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.motionMillis
import com.littlebridge.turn.ui.theme.rememberAmbientTransition
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Board surface tokens (task 2.3): shared with Color.kt where exact matches
// exist; tonal variants stay local so the board keeps its depth palette.
private val cellFill = BoardCell
private val sideDepthFill = Color(0xFF161A2E)
private val contactShadow = Color.Black.copy(alpha = 0.55f)

/** Test anchor for the TalkBack board summary (FX-71). */
private const val BOARD_SEMANTICS_TAG = "puzzle_board"

// Premium fantasy treatment (visual redesign): jewel tiles, gold frame and
// colorful edge accents. Presentation only — geometry and logic untouched.
private val frameAccentCyan = Color(0xFF3EC8F0)
private val frameAccentPink = Color(0xFFFF6AC8)
private val slabTopColor = Color(0xFF332A5E)
private val slabBottomColor = Color(0xFF1B1440)

// Colour mapping, shape cues, interpolation and colour maths live in
// PuzzleBoardDrawHelpers.kt (same package) to keep this composable file small.

/**
 * FX-81 helper for screens that own a win/fail overlay (currently GameScreen).
 *
 * Wrapping the screen content and the overlay in this host makes the result
 * modal to TalkBack: while [modal] is true the app behind the result is hidden
 * from accessibility and the result pane is the first traversal stop. The
 * companion [ConsumeInputScrim] stops pointer events reaching the board.
 */
@Composable
fun GameResultOverlayHost(
    modal: Boolean,
    content: @Composable () -> Unit,
    overlay: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .semantics { if (modal) hideFromAccessibility() },
        ) {
            content()
        }
        Box(
            Modifier
                .fillMaxSize()
                .semantics {
                    isTraversalGroup = true
                    traversalIndex = -1f
                },
        ) {
            overlay()
        }
    }
}

/** A full-screen scrim that consumes every pointer event (FX-81). */
@Composable
fun ConsumeInputScrim(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            },
    ) {
        content()
    }
}

/** One-shot world reaction attached to a cell: hole fall, absorb, win ripple. */
private enum class FxKind { SHRINK_HOLE, ABSORB, WIN_RIPPLE, SPARKLE }

private data class BoardFx(
    val key: String,
    val kind: FxKind,
    val color: BallColor?,
    val cell: Offset,
)

// `DustMote` and its deterministic generator live in PuzzleBoardDrawHelpers.kt.

/**
 * The hero element: a small physical artifact sitting in the player's hand
 * (doc: "Think of the board as a physical object", Tab 7).
 *
 * Layered 2.5D illusion:
 *   rotation trail → ambient shadow → side depth (thickness) → slab →
 *   lighting → edge highlight → walls/objects/targets → effects → contact
 *   shadow.
 *
 * Physicality (Tab 7 checklist ①–⑩):
 *   - finger-following drag offset ([dragAngle]) with spring snap + overshoot
 *   - grab response (scale 0.995), shadow tightens under the finger
 *   - phases: grab → lift (+ squash anticipation) → rotate (spring) →
 *     impact (lock) → settle → [pause] → gravity wakes → balls fall
 *   - cinematic camera: zoom breathes in while turning, follows long falls
 *   - rotation trail ghosts: the world visibly turns through space
 *   - directional lighting + parallax shadows follow the angle
 *   - living idle: dust motes drift, targets breathe while untouched
 *   - ball anticipation squash, per-cell roll ticks, impact micro-shift,
 *     end-of-travel bounce, hole shrink + absorb ripples
 */
@Composable
fun PuzzleBoard(
    board: Board,
    objects: List<GameObject>,
    targets: List<Target>,
    rotation: BoardRotation,
    modifier: Modifier = Modifier,
    highlightBallId: String? = null,
    wallsHidden: Boolean = false,
    fog: Boolean = false,
    contentsHidden: Boolean = false,
    dragProgressProvider: () -> Float = { 0f },
    onDragConsumed: () -> Unit = {},
    grabbed: Boolean = false,
    celebrate: Boolean = false,
    perfect: Boolean = false,
    idleSecondsProvider: () -> Float = { 0f },
    character: CharacterId = CharacterId.CLASSIC_BALL,
    onRotationSettled: () -> Unit = {},
    onBallImpact: (panX: Float, strength: Float) -> Unit = { _, _ -> },
    onCellTick: (panX: Float) -> Unit = {},
    onBallAbsorbed: (panX: Float) -> Unit = {},
    onBallLost: () -> Unit = {},
    /** Live prediction ghosts (doc #1: "predict what happens"): ball-id →
     *  predicted settle position after the pending rotation.  Rendered as
     *  translucent ghost balls so the player can see the outcome before
     *  committing — making the drag *predictive*, not decorative. */
    predictedGhosts: List<Pair<String, com.littlebridge.turn.domain.model.Position>> = emptyList(),
    /** 0–1 fade-in for ghosts, driven by drag progress. */
    ghostAlpha: Float = 0f,
    /** Drag preview positions (doc #20: "make the drag true"): ball-id →
     *  predicted grid position.  When non-empty and the board is grabbed,
     *  balls slide toward these positions in real-time, proportional to
     *  drag progress.  This makes the drag the *input*, not decoration —
     *  balls creep while you tilt, you commit when you release. */
    dragPreview: Map<String, Offset> = emptyMap(),
    /** Full travel paths for drag preview (task 6.2: "continuous gravity
     *  during drag"): ball-id → ordered list of grid positions (start,
     *  waypoints, final).  When non-empty, balls follow their actual
     *  path during drag instead of a straight line — showing bounces
     *  and ice turns in real-time. */
    dragPaths: Map<String, List<Offset>> = emptyMap(),
    /** Bounce waypoints from the most recent physics step (doc #2):
     *  ball-id → ordered intermediate positions for multi-bounce
     *  animation.  When non-empty, balls animate through each waypoint
     *  instead of a straight line from start to end. */
    bouncePaths: Map<String, List<com.littlebridge.turn.domain.model.Position>> = emptyMap(),
    /** Coin positions already collected this run — skipped during rendering. */
    collectedCoins: Set<com.littlebridge.turn.domain.model.Position> = emptySet(),
    /** Ball id → the hole cell it fell into during the last settle.  Removed
     *  balls are absent from `objects`, so their death cell must come from
     *  the engine — using their previous resting cell plays the effect at
     *  the wrong place with the wrong kind. */
    doomedPositions: Map<String, com.littlebridge.turn.domain.model.Position> = emptyMap(),
    /** Corner-compressed settle trajectories across ALL physics steps —
     *  ball-id → ordered turn points ending at the resting cell.  Unlike
     *  [bouncePaths] (last step only, bounce legs only) this captures ice
     *  turns, portal hops and wind nudges, so multi-step settles animate
     *  along the real path instead of a straight line through walls. */
    trajectoryPaths: Map<String, List<com.littlebridge.turn.domain.model.Position>> = emptyMap(),
) {
    val reducedMotion = LocalReducedMotion.current
    val highContrast = LocalHighContrast.current

    // FX-72: `filterIsInstance<Ball>()` used to run inside the Canvas draw
    // lambda — once per animation frame. It only changes when `objects`
    // changes, so resolve it once here and share the same list with the
    // effects and the renderer (no gameplay state is derived from it).
    val balls = remember(objects) { objects.filterIsInstance<Ball>() }

    val angle = remember { Animatable(rotation.degrees.toFloat()) }
    val squash = remember { Animatable(1f) }
    val lift = remember { Animatable(0f) }
    val settleDrop = remember { Animatable(0f) }
    val impactShift = remember { Animatable(0f) }
    val ballSquash = remember { Animatable(1f) }
    val cameraZoom = remember { Animatable(1f) }
    val trailStrength = remember { Animatable(0f) }
    val tilt = remember { Animatable(0f) }
    val brightnessFlash = remember { Animatable(0f) }
    var angleInitialized by remember { mutableStateOf(false) }

    // True between commit and lock: ball travel waits for the world to stop
    // turning, then breathes for a beat before gravity wakes (Tab 7 §20).
    var isRotating by remember { mutableStateOf(false) }
    var trailDirection by remember { mutableFloatStateOf(1f) }

    // Smoothed finger-follow: instead of reading dragProgressProvider() raw
    // at draw time (which causes jitter from pixel-level noise), we chase it
    // with a critically-damped spring.  This gives the board a tiny bit of
    // inertia that filters out hand tremor without feeling laggy.
    val smoothDrag =
        remember {
            androidx.compose.animation.core
                .Animatable(0f)
        }
    // While grabbed, chase the raw finger value with a fast spring —
    // smooths jitter but stays responsive (no perceptible lag).
    // snapshotFlow only emits when the provider's value actually changes,
    // so a still finger costs nothing (the old while(true) loop spun hot).
    LaunchedEffect(grabbed) {
        if (grabbed) {
            snapshotFlow { dragProgressProvider() }
                .collect { target ->
                    smoothDrag.animateTo(
                        target.coerceIn(-1.15f, 1.15f),
                        androidx.compose.animation.core.spring(
                            dampingRatio = 1.2f,
                            stiffness = 600f,
                        ),
                    )
                }
        } else {
            // When the finger lifts, let the spring settle to 0 naturally.
            smoothDrag.animateTo(
                0f,
                androidx.compose.animation.core.spring(
                    dampingRatio = 0.8f,
                    stiffness = 400f,
                ),
            )
        }
    }

    // Rotation phases (doc: "Rotation should have phases"):
    // grab (caller) → lift → rotate (spring) → impact → settle.
    LaunchedEffect(rotation) {
        if (!angleInitialized) {
            angleInitialized = true
            angle.snapTo(rotation.degrees.toFloat())
            return@LaunchedEffect
        }

        // Finger handoff (doc: "75% → ~70°; release → spring to 90°"):
        // capture the tilt under the finger FIRST, then tell the gesture
        // layer to clear it — the board continues from that exact angle in
        // one unbroken spring. Reading after a clear would see 0 and the
        // world would snap back before turning (the "double rotation").
        val handoff = smoothDrag.value.coerceIn(-1.15f, 1.15f) * GameMotion.DRAG_MAX_DEGREES
        onDragConsumed()
        smoothDrag.snapTo(0f)
        if (handoff != 0f) {
            angle.snapTo(angle.value + handoff)
        }
        val targetDegrees = rotation.degrees.toFloat()
        val delta = shortestAngleDelta(angle.value, targetDegrees)

        if (reducedMotion) {
            angle.snapTo(angle.value + delta)
            onRotationSettled()
            return@LaunchedEffect
        }

        isRotating = true
        trailDirection = if (delta >= 0f) 1f else -1f

        // §2 "The Board Has Physical Weight": a beat of resistance before
        // the world gives — grab haptic has already fired under the finger.
        if (!reducedMotion) {
            delay(GameMotion.ROTATE_RESISTANCE_MS)
        }

        // Cinematic camera: the lens leans in while the world turns.
        launch {
            cameraZoom.animateTo(
                GameMotion.CAMERA_ROTATE_ZOOM,
                tween(durationMillis = GameMotion.CAMERA_EASE_MS),
            )
            cameraZoom.animateTo(
                1f,
                tween(durationMillis = GameMotion.CAMERA_EASE_MS + 80),
            )
        }
        // §3 "True 3D Rotation": the slab leans into the turn on its
        // perspective axis, then settles flat — thickness you can feel.
        if (!reducedMotion) {
            launch {
                tilt.animateTo(
                    -trailDirection * GameMotion.TILT_MAX_DEGREES,
                    tween(durationMillis = GameMotion.TILT_IN_MS),
                )
                tilt.animateTo(
                    0f,
                    tween(
                        durationMillis = GameMotion.BOARD_ROTATION_MS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }
        // Rotation trail: ghosts fade out through the turn (doc: "Rotation Trails").
        launch {
            trailStrength.animateTo(1f, tween(durationMillis = 90))
            trailStrength.animateTo(
                0f,
                tween(
                    durationMillis = GameMotion.BOARD_ROTATION_MS + 140,
                    easing = LinearEasing,
                ),
            )
        }
        // Phase 1 — Grab anticipation + Phase 2 — Lift: the board compresses
        // a hair and separates from the surface (doc: "Use anticipation").
        launch {
            squash.animateTo(0.97f, tween(durationMillis = GameMotion.BOARD_LIFT_MS))
        }
        launch {
            lift.animateTo(1f, tween(durationMillis = GameMotion.BOARD_LIFT_MS))
        }
        // Phase 3 — Rotate: spring to the continuous target (angle + delta),
        // NOT the wrapped rotation.degrees.  This prevents the "reset" where
        // after 3 CW rotations (angle=270°) a 4th CW (target=0°) would spin
        // backwards 270° instead of forward 90°.
        angle.animateTo(
            angle.value + delta,
            spring(
                dampingRatio = GameMotion.ROTATE_DAMPING,
                stiffness = GameMotion.ROTATE_STIFFNESS,
                visibilityThreshold = 0.05f,
            ),
        )
        squash.animateTo(1f, tween(durationMillis = GameMotion.IMPACT_MS))
        // Phase 4 — Impact + settle: ~1px drop, shadow compresses.
        lift.animateTo(0f, tween(durationMillis = GameMotion.IMPACT_MS))
        launch {
            settleDrop.animateTo(GameMotion.SETTLE_DROP_PX, tween(durationMillis = 45))
            settleDrop.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 500f))
        }
        isRotating = false
        onRotationSettled()
    }

    // Screen-relative gravity flow hint, shown right after each turn: dots
    // plus a short-lived directional wake (doc: "Give gravity a visual wake").
    val wakeProgress = remember { Animatable(0f) }
    val hintAlpha = remember { Animatable(0f) }
    var hintDirection by remember { mutableStateOf(Direction.DOWN) }
    var hintInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(rotation) {
        if (!hintInitialized) {
            hintInitialized = true
            hintDirection = rotation.toGravity()
            return@LaunchedEffect
        }
        hintDirection = rotation.toGravity()
        if (reducedMotion) return@LaunchedEffect
        delay(GameMotion.BOARD_ROTATION_MS - 80L)
        launch {
            wakeProgress.snapTo(0f)
            wakeProgress.animateTo(1f, tween(durationMillis = GameMotion.GRAVITY_HINT_MS))
        }
        hintAlpha.animateTo(0.45f, tween(durationMillis = 120))
        hintAlpha.animateTo(0f, tween(durationMillis = GameMotion.GRAVITY_HINT_MS - 120))
    }

    // Target halo pulse + dust-mote clock. Torn down while the app is not
    // RESUMED and under reduced motion (perf task 1.5b) — an idle board
    // requests zero frames in the background. Rest values freeze a calm
    // frame: mid halo, neutral sway, and a dust phase outside the blink
    // window so Milo never holds a closed-eye frame.
    val pulse = rememberAmbientTransition(enabled = !reducedMotion, label = "targetPulse")
    val pulsePhaseState =
        pulse?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = GameMotion.TARGET_PULSE_MS * 2),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "pulsePhase",
        )

    // Living world: dust motes drift inside the slab, nearly imperceptible.
    val dust =
        remember(board.columns, board.rows) {
            buildDustMotes(GameMotion.DUST_MOTES)
        }
    val dustPhaseState =
        pulse?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = GameMotion.DUST_CYCLE_MS, easing = LinearEasing),
                ),
            label = "dustPhase",
        )

    // Coin spin: continuous rotation for the "revolving on its axis" effect.
    // A full revolution every ~2.5s; the coin squashes horizontally as it
    // turns to fake 3D rotation in 2D.
    val coinSpinState =
        pulse?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 2500, easing = LinearEasing),
                ),
            label = "coinSpin",
        )

    // Ball travel animation between engine states, with anticipation squash,
    // per-cell roll ticks, impact reaction and an end-of-travel bounce.
    var startPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var endPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var lastBallColors by remember { mutableStateOf(emptyMap<String, BallColor>()) }
    var travelProgress by remember { mutableFloatStateOf(1f) }
    var appearProgress by remember { mutableFloatStateOf(1f) }
    var bounceDirs by remember { mutableStateOf(emptyMap<String, Offset>()) }

    /** Bounce waypoints for the current animation (doc #2): ball-id →
     *  ordered list of intermediate grid positions.  When non-empty,
     *  [bounceSegment] selects which segment of the trajectory is active. */
    var bounceWaypoints by remember { mutableStateOf(emptyMap<String, List<Offset>>()) }
    var bounceSegment by remember { mutableFloatStateOf(0f) }

    /** When bounce waypoints are active, this holds the wall-impact
     *  positions (first waypoint per ball) so the initial slide animates
     *  to the wall, not the final resting position. */
    var slideEndPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var pendingFx by remember { mutableStateOf(emptyList<BoardFx>()) }
    val bounceT = remember { Animatable(0f) }
    val fxProgress = remember { Animatable(1f) }
    // Cached native paints for the board shadows — allocation-free drawing
    // (perf task 1.1: Paint + BlurMaskFilter were previously created every frame).
    // All cached draw resources live in one remembered object so the hot
    // drawWorld signature stays stable (audit P1-8).
    val shadowPaints = remember(board) { ShadowPaintCache(BoardTileIndex(board)) }

    LaunchedEffect(objects) {
        val newEnds =
            objects.associate { obj ->
                obj.id to Offset(obj.position.column.toFloat(), obj.position.row.toFloat())
            }
        if (endPositions.isEmpty()) {
            // Fresh board: snap into place, then let the pieces pop in.
            startPositions = newEnds
            endPositions = newEnds
            lastBallColors = balls.associate { it.id to it.color }
            travelProgress = 1f
            appearProgress = if (reducedMotion) 1f else 0f
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = motionMillis(GameMotion.SCREEN_TRANSITION_MS, reducedMotion)),
            ) { value, _ -> appearProgress = value }
            return@LaunchedEffect
        }

        // One-shot world reactions for pieces that left the board this step:
        // hole falls shrink away, target entries ripple (doc: "Target Design",
        // "Hole Design"). Played after the gravity wake, with the fall.
        val removed = startPositions.keys.subtract(newEnds.keys)
        val effects =
            removed.mapNotNull { id ->
                // The engine reports the actual hole cell in doomedPositions
                // (the ball is gone from `objects`); the previous resting
                // cell is where it left FROM — never the hole it died in.
                val doomed = doomedPositions[id]
                val cell =
                    doomed?.let { Offset(it.column.toFloat(), it.row.toFloat()) }
                        ?: endPositions[id]
                        ?: return@mapNotNull null
                if (doomed != null) {
                    BoardFx(id, FxKind.SHRINK_HOLE, null, cell)
                } else {
                    BoardFx(id, FxKind.ABSORB, lastBallColors[id], cell)
                }
            }
        startPositions = endPositions
        endPositions = newEnds
        lastBallColors = balls.associate { it.id to it.color }

        // Hold every piece at its previous cell through the turn and the
        // gravity wake. travelProgress is still 1f from the last move, so
        // without this the ball renders at its destination for a beat,
        // snaps back, then animates — the exact glitch this prevents.
        travelProgress = 0f
        bounceDirs = emptyMap()
        bounceWaypoints = emptyMap()
        bounceSegment = 0f
        slideEndPositions = emptyMap()

        // Convert settle paths to Offset coordinates for rendering.  The
        // full corner-compressed trajectory (all settle steps) is preferred;
        // bouncePaths (last step's rebound waypoints) is the fallback.
        val currentBounceWaypoints =
            (trajectoryPaths.takeIf { it.isNotEmpty() } ?: bouncePaths).mapValues { (_, waypoints) ->
                waypoints.map { wp -> Offset(wp.column.toFloat(), wp.row.toFloat()) }
            }

        // When bounce waypoints exist, the "end" of the initial slide is
        // the first waypoint (wall impact), not the final resting position.
        // We animate to the wall first, then through each bounce segment.
        val slideEnds =
            if (currentBounceWaypoints.isNotEmpty()) {
                endPositions.mapValues { (id, end) ->
                    currentBounceWaypoints[id]?.firstOrNull() ?: end
                }
            } else {
                endPositions
            }
        if (currentBounceWaypoints.isNotEmpty()) {
            slideEndPositions = slideEnds
        }

        val maxDistance =
            slideEnds.keys.maxOfOrNull { id ->
                val s = startPositions[id] ?: endPositions.getValue(id)
                val e = endPositions.getValue(id)
                maxOf(kotlin.math.abs(s.x - e.x), kotlin.math.abs(s.y - e.y))
            } ?: 1f

        // Gravity waits for the world to stop turning, then a short beat
        // (doc: "Don't make the ball move during rotation": 50–100 ms pause).
        if (isRotating) {
            snapshotFlow { isRotating }.first { !it }
        }
        if (!reducedMotion) {
            delay(GameMotion.GRAVITY_WAKE_PAUSE_MS)
        }

        // Now the world reacts: hole falls and absorbs play with the fall.
        if (effects.isNotEmpty()) {
            effects.forEach { effect ->
                when (effect.kind) {
                    FxKind.SHRINK_HOLE -> {
                        onBallLost()
                    }

                    FxKind.ABSORB -> {
                        onBallAbsorbed(
                            effect.cell.x / board.columns.coerceAtLeast(1) * 2f - 1f,
                        )
                    }

                    FxKind.WIN_RIPPLE, FxKind.SPARKLE -> {
                        Unit
                    }
                }
            }
            pendingFx = effects
            fxProgress.snapTo(0f)
            fxProgress.animateTo(1f, tween(durationMillis = GameMotion.HOLE_SHRINK_MS))
            pendingFx = emptyList()
        }

        val duration =
            if (reducedMotion) {
                1
            } else {
                (GameMotion.BALL_MOVE_MS * maxDistance)
                    .toInt()
                    .coerceIn(GameMotion.BALL_MOVE_MS, GameMotion.MAX_BALL_TRAVEL_MS)
            }
        if (duration <= 1) {
            travelProgress = 1f
            return@LaunchedEffect
        }
        // Anticipation: tiny compression before the movement (doc: "Use anticipation").
        ballSquash.animateTo(GameMotion.BALL_ANTICIPATION_SCALE, tween(durationMillis = 55))
        // The squash recovers as the ball travels.
        launch {
            ballSquash.animateTo(1f, tween(durationMillis = duration))
        }

        // Cinematic camera leans toward long falls (doc: "Cinematic Camera").
        val longFall = maxDistance >= 3f && !reducedMotion
        if (longFall) {
            launch {
                cameraZoom.animateTo(
                    GameMotion.CAMERA_TRAVEL_ZOOM,
                    tween(durationMillis = GameMotion.CAMERA_EASE_MS),
                )
                cameraZoom.animateTo(1f, tween(durationMillis = GameMotion.CAMERA_EASE_MS + 60))
            }
        }

        var lastTick = 0
        val mover =
            slideEnds.keys.firstOrNull { id ->
                val s = startPositions[id] ?: Offset.Zero
                val e = slideEnds.getValue(id)
                s != e
            }
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
        ) { value, _ ->
            travelProgress = value
            // Roll ticks: the player hears the physics cross each cell.
            if (!reducedMotion && mover != null) {
                val crossed = (value * maxDistance).toInt()
                if (crossed > lastTick) {
                    lastTick = crossed
                    val e = slideEnds[mover] ?: return@animate
                    onCellTick(e.x / board.columns.coerceAtLeast(1) * 2f - 1f)
                }
            }
        }
        // Collision micro-animation: the world reacts to the impact
        // (doc: "Collision should affect the board") — with sound, haptic
        // strength scaled by the fall, and a small end-of-travel bounce.
        if (maxDistance > 0.5f) {
            val strength = (maxDistance / 6f).coerceIn(0.25f, 1f)
            val impactEnd = slideEnds[mover]
            if (impactEnd != null) {
                onBallImpact(impactEnd.x / board.columns.coerceAtLeast(1) * 2f - 1f, strength)
            }
            // Run the board-impact reaction concurrently so it doesn't
            // block the bounce animation — the ball should start rebounding
            // immediately on wall contact, not wait for the shake to settle.
            launch {
                impactShift.animateTo(1f, tween(durationMillis = 40))
                impactShift.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 600f))
            }

            // Multi-bounce waypoint animation (doc #2): if the physics
            // engine provided bounce waypoints, animate through each
            // segment in sequence — the ball rebounds back and forth
            // with decreasing amplitude until it settles.
            val hasWaypoints = currentBounceWaypoints.any { (_, wps) -> wps.size > 1 }
            if (hasWaypoints && !reducedMotion) {
                bounceWaypoints = currentBounceWaypoints
                for (id in currentBounceWaypoints.keys) {
                    val wps = currentBounceWaypoints[id] ?: continue
                    if (wps.size < 2) continue
                    // Animate through each bounce segment: wps[0]→wps[1],
                    // wps[1]→wps[2], etc.  Each segment gets progressively
                    // faster as the bounce decays.  Segments chain
                    // seamlessly — no pause between rebounds.
                    for (seg in 1 until wps.size) {
                        val segLen =
                            kotlin.math.max(
                                kotlin.math.abs(wps[seg].x - wps[seg - 1].x),
                                kotlin.math.abs(wps[seg].y - wps[seg - 1].y),
                            )
                        if (segLen < 0.5f) continue
                        val segDuration =
                            (GameMotion.BALL_BOUNCE_MS * segLen)
                                .toInt()
                                .coerceIn(40, GameMotion.MAX_BALL_TRAVEL_MS)
                        // Set the segment index and snap progress to 0 so
                        // the ball starts at the segment's beginning with
                        // no visual gap or jump from the previous segment.
                        bounceSegment = (seg - 1).toFloat()
                        travelProgress = 0f
                        animate(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec =
                                tween(
                                    durationMillis = segDuration,
                                    easing = LinearEasing,
                                ),
                        ) { value, _ ->
                            travelProgress = value
                        }
                        // Impact at each wall hit — fire-and-forget, don't
                        // block the next bounce segment.
                        val impactPos = wps[seg]
                        onBallImpact(
                            impactPos.x / board.columns.coerceAtLeast(1) * 2f - 1f,
                            (segLen / 6f).coerceIn(0.15f, 0.7f),
                        )
                        launch {
                            impactShift.snapTo(0f)
                            impactShift.animateTo(1f, tween(durationMillis = 25))
                            impactShift.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 800f))
                        }
                    }
                }
                bounceWaypoints = emptyMap()
                slideEndPositions = emptyMap()
                travelProgress = 1f
            } else if (!reducedMotion) {
                // No bounce waypoints: use the original visual overshoot
                // (doc: "fall → bounce → roll → stop").
                bounceDirs =
                    endPositions
                        .mapValues { (id, end) ->
                            val s = startPositions[id] ?: end
                            val d = end - s
                            val len = kotlin.math.max(kotlin.math.abs(d.x), kotlin.math.abs(d.y))
                            if (len < 0.5f) Offset.Zero else d / len
                        }.filterValues { it != Offset.Zero }
                if (bounceDirs.isNotEmpty()) {
                    bounceT.snapTo(1f)
                    bounceT.animateTo(
                        0f,
                        spring(
                            dampingRatio = 0.42f,
                            stiffness = Spring.StiffnessMediumLow,
                            visibilityThreshold = 0.001f,
                        ),
                    )
                    bounceDirs = emptyMap()
                }
            }
        }
    }

    // Solve celebration: matched targets release soft expanding ripples
    // (doc: "Level Completion Transition" — let the player see their success).
    // A perfect solve earns the doc-§22 moment: golden sparkles, a brightness
    // flash, and the camera's tiny cinematic zoom-out.
    LaunchedEffect(celebrate, perfect, targets, objects) {
        if (!celebrate) {
            if (cameraZoom.value != 1f) {
                cameraZoom.animateTo(1f, tween(durationMillis = GameMotion.CAMERA_EASE_MS))
            }
            return@LaunchedEffect
        }
        launch {
            cameraZoom.animateTo(
                GameMotion.WIN_ZOOM_OUT,
                tween(durationMillis = GameMotion.CAMERA_EASE_MS + 60),
            )
        }
        val matched =
            targets.filter { target ->
                balls.any { it.color == target.color && it.position == target.position }
            }
        if (matched.isEmpty()) return@LaunchedEffect
        val ripples =
            matched.map { target ->
                BoardFx(
                    "win_${target.id}",
                    FxKind.WIN_RIPPLE,
                    target.color,
                    Offset(target.position.column.toFloat(), target.position.row.toFloat()),
                )
            }
        if (perfect) {
            launch {
                brightnessFlash.animateTo(1f, tween(durationMillis = 90))
                brightnessFlash.animateTo(
                    0f,
                    tween(
                        durationMillis = GameMotion.PERFECT_FLASH_MS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            val sparkles =
                matched.flatMap { target ->
                    (0 until 6).map { k ->
                        BoardFx(
                            "spark_${target.id}_$k",
                            FxKind.SPARKLE,
                            target.color,
                            Offset(target.position.column.toFloat(), target.position.row.toFloat()),
                        )
                    }
                }
            pendingFx = ripples + sparkles
            fxProgress.snapTo(0f)
            fxProgress.animateTo(1f, tween(durationMillis = GameMotion.PERFECT_FLASH_MS + 200))
            pendingFx = emptyList()
        } else {
            pendingFx = ripples
            fxProgress.snapTo(0f)
            fxProgress.animateTo(1f, tween(durationMillis = GameMotion.ABSORB_RIPPLE_MS + 160))
            pendingFx = emptyList()
        }
    }

    // Grab response: the contact shadow tightens under the finger
    // (doc: "touch → board responds → shadow tightens").
    val grabAmount by animateFloatAsState(
        targetValue = if (grabbed) 1f else 0f,
        animationSpec = tween(durationMillis = GameMotion.GRAB_MS),
        label = "grabAmount",
    )

    val grabScale =
        animateFloatAsState(
            targetValue = if (grabbed) GameMotion.GRAB_SCALE else 1f,
            animationSpec = tween(durationMillis = GameMotion.GRAB_MS),
            label = "grabScale",
        ).value

    // FX-71: the drag/rotate gesture is visual, so TalkBack gets a structured,
    // always-current summary instead of a bare ball count. Every field is
    // resolved outside `semantics` because that receiver is not composable.
    val boardDescription =
        boardAccessibilityDescription(
            board = board,
            balls = balls,
            targets = targets,
            gravity = rotation.toGravity(),
            celebrate = celebrate,
        )

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag(BOARD_SEMANTICS_TAG)
                .semantics { contentDescription = boardDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(board.columns.toFloat() / board.rows.toFloat())
                    .graphicsLayer {
                        // Deferred reads only: the drag offset is sampled at draw
                        // time so finger movement never recomposes the tree.
                        // smoothDrag filters out pixel-level jitter.
                        rotationZ = angle.value +
                            smoothDrag.value * GameMotion.DRAG_MAX_DEGREES
                        rotationX = tilt.value
                        val zoom = cameraZoom.value
                        // §10: the board arrives slightly small and settles to full.
                        val arrival =
                            GameMotion.SLAB_APPEAR_SCALE + (1f - GameMotion.SLAB_APPEAR_SCALE) * appearProgress
                        scaleX = squash.value * grabScale * zoom * arrival
                        scaleY = squash.value * grabScale * zoom * arrival
                        cameraDistance = 12f * density
                    },
        ) {
            // Thinking/ambient softening computed at draw time — the idle
            // clock must never recompose the tree mid-gesture.
            val idle = idleSecondsProvider()
            val drawCalm =
                (
                    (idle - GameMotion.IDLE_THINKING_S) /
                        (GameMotion.IDLE_THINKING_FULL_S - GameMotion.IDLE_THINKING_S)
                ).coerceIn(0f, 1f)
            val drawAmbient =
                (
                    (idle - GameMotion.IDLE_AMBIENT_S) /
                        (GameMotion.IDLE_AMBIENT_FULL_S - GameMotion.IDLE_AMBIENT_S)
                ).coerceIn(0f, 1f)
            translate(impactShift.value * size.width * 0.0012f, settleDrop.value) {
                // Drag progress for live ball sliding (doc #20: "make the
                // drag true").  When we have predicted positions and the
                // board is tilted (grabbed or springing back from a
                // cancelled drag), balls slide toward their destinations
                // in real-time.  As smoothDrag springs to 0 on cancel,
                // balls gracefully return to their original positions.
                val dragProgress =
                    if (dragPreview.isNotEmpty()) {
                        kotlin.math.abs(smoothDrag.value).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                drawWorld(
                    board = board,
                    targets = targets,
                    balls = balls,
                    ballStarts = startPositions,
                    ballEnds = endPositions,
                    slideEnds = slideEndPositions,
                    travel = travelProgress,
                    appear = appearProgress,
                    pulsePhase = pulsePhaseState?.value ?: 0f,
                    coinSpin = coinSpinState?.value ?: 0f,
                    highlightBallId = highlightBallId,
                    highContrast = highContrast,
                    wallsHidden = wallsHidden && rotation == BoardRotation.DEG_0,
                    contentsHidden = contentsHidden,
                    fog = fog,
                    ballSquash = ballSquash.value,
                    lift = lift.value,
                    grab = grabAmount,
                    visualAngleDegrees = angle.value + smoothDrag.value * GameMotion.DRAG_MAX_DEGREES,
                    trailStrength = trailStrength.value,
                    trailDirection = trailDirection,
                    dust = dust,
                    dustPhase = dustPhaseState?.value ?: 0.03f,
                    showDust = !reducedMotion,
                    calm = drawCalm,
                    ambient = drawAmbient,
                    flash = brightnessFlash.value,
                    bounceT = bounceT.value,
                    bounceDirs = bounceDirs,
                    bounceWaypoints = bounceWaypoints,
                    bounceSegment = bounceSegment,
                    fx = pendingFx,
                    fxT = fxProgress.value,
                    character = character,
                    predictedGhosts = predictedGhosts,
                    ghostAlpha = ghostAlpha,
                    dragPreview = dragPreview,
                    dragPaths = dragPaths,
                    dragProgress = dragProgress,
                    shadowPaints = shadowPaints,
                    collectedCoins = collectedCoins,
                )
            }
        }

        // Gravity flow hint lives outside the rotated layer: gravity is
        // screen-relative, the world is what turns.
        Canvas(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = hintAlpha.value },
        ) {
            drawGravityHint(hintDirection, board.columns.coerceAtLeast(board.rows), wakeProgress.value)
        }
    }
}

/**
 * FX-71 — one TalkBack sentence describing everything the Canvas hides.
 *
 * Colour is always paired with a shape word ("red, triangle mark") so a
 * colour-blind player or a screen reader gets the same identity. Positions
 * use 1-based row/column numbers to match how levels are authored.
 */
@Composable
private fun boardAccessibilityDescription(
    board: Board,
    balls: List<Ball>,
    targets: List<Target>,
    gravity: Direction,
    celebrate: Boolean,
): String {
    val matched = matchedTargetCount(balls, targets)
    val summary =
        stringResource(
            R.string.board_cd_summary,
            pluralStringResource(R.plurals.board_cd_balls, balls.size, balls.size),
            pluralStringResource(R.plurals.board_cd_targets, targets.size, targets.size),
            boardGravityWord(gravity),
            stringResource(R.string.board_cd_result, matched, targets.size),
            boardOutcomeWord(celebrate, matched, targets.size),
        )
    return summary +
        " " + boardBallPhrases(balls) +
        " " + boardTargetPhrases(balls, targets) +
        " " + boardObstacleWord(board) +
        " " + stringResource(R.string.board_cd_rotate)
}

/**
 * One pass over the board's tiles per level instead of ~15 passes per frame
 * (audit P1-8). The board is immutable for its lifetime, so the index is
 * computed with `remember(board)` in the composable.
 */
private class BoardTileIndex(
    board: Board,
) {
    val empty: List<Tile> = board.tiles.filter { it.type == TileType.EMPTY }
    val hole: List<Tile> = board.tiles.filter { it.type == TileType.HOLE }
    val wall: List<Tile> = board.tiles.filter { it.type == TileType.WALL }
    val magnet: List<Tile> = board.tiles.filter { it.type == TileType.MAGNET }
    val ice: List<Tile> = board.tiles.filter { it.type == TileType.ICE }
    val switchTiles: List<Tile> = board.tiles.filter { it.type == TileType.SWITCH }
    val door: List<Tile> = board.tiles.filter { it.type == TileType.DOOR }
    val coin: List<Tile> = board.tiles.filter { it.type == TileType.COIN }
    val portal: List<Tile> = board.tiles.filter { it.type == TileType.PORTAL }
    val wind: List<Tile> = board.tiles.filter { it.type.windDirection() != null }
    val hasSwitch: Boolean = switchTiles.isNotEmpty()
}

/**
 * Static brushes and the slab clip path are rebuilt only when the canvas
 * geometry changes — never on every animation frame (audit P1-8).
 */
private class BoardDrawCache {
    private data class Key(
        val cell: Int,
        val width: Int,
        val height: Int,
        val rows: Int,
    )

    private var key: Key? = null
    private var slotGradients: List<Brush> = emptyList()

    /**
     * FX-72: the ornamental frame paints the same gradients on every frame.
     * Brushes are immutable once built, so keep them keyed by a stable name
     * and rebuild only when the canvas geometry changes (`update` clears).
     */
    private val frameBrushes = HashMap<String, Brush>()
    private val cachedPaths = HashMap<String, Path>()

    fun frameBrush(
        key: String,
        build: () -> Brush,
    ): Brush = frameBrushes.getOrPut(key, build)

    fun cachedPath(
        key: String,
        build: () -> Path,
    ): Path = cachedPaths.getOrPut(key, build)

    lateinit var slabGradient: Brush
        private set
    lateinit var bloomBrush: Brush
        private set
    lateinit var vignetteBrush: Brush
        private set
    lateinit var clipPath: Path
        private set

    fun update(
        cell: Float,
        slabRect: Rect,
        slabRadius: CornerRadius,
        rows: Int,
    ) {
        val newKey =
            Key(
                cell = cell.toBits(),
                width = slabRect.width.toBits(),
                height = slabRect.height.toBits(),
                rows = rows,
            )
        if (key == newKey) return
        key = newKey
        // Geometry changed: every cached frame brush/path belongs to the old size.
        frameBrushes.clear()
        cachedPaths.clear()
        val center = slabRect.center
        slabGradient = Brush.verticalGradient(listOf(slabTopColor, slabBottomColor))
        bloomBrush =
            Brush.radialGradient(
                listOf(Color(0xFF8A5CF6).copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = slabRect.width * 0.7f,
            )
        vignetteBrush =
            Brush.radialGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)),
                center = center,
                radius = slabRect.width * 0.75f,
            )
        clipPath = Path().apply { addRoundRect(RoundRect(slabRect, slabRadius)) }
        val inset = cell * 0.14f
        val slotSize = cell - inset * 2
        slotGradients =
            List(rows.coerceAtLeast(0)) { row ->
                val startY = row * cell + inset
                Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent),
                    startY = startY,
                    endY = startY + slotSize * 0.6f,
                )
            }
    }

    fun slotGradient(row: Int): Brush = slotGradients.getOrElse(row) { slabGradient }
}

/**
 * All per-board draw caches, shared with [drawWorld] through one parameter.
 *
 * `Paint` + `BlurMaskFilter` construction is expensive and was previously
 * repeated on every draw frame while the board animated (perf task 1.1).
 * The paints live for the composable's lifetime; per frame only the color
 * is updated in place and the `BlurMaskFilter` is rebuilt solely when the
 * radius moves by more than half a pixel — so steady-state frames
 * allocate nothing. The tile index and static brushes/paths were added here
 * for the same reason (audit P1-8).
 */
private class ShadowPaintCache(
    val tileIndex: BoardTileIndex,
) {
    val drawCache = BoardDrawCache()
    val ambient = android.graphics.Paint().apply { isAntiAlias = true }
    val contact = android.graphics.Paint().apply { isAntiAlias = true }

    /** FX-71: unit-space shape cues, built once per board instead of per ball per frame. */
    val cuePaths: Map<BallColor, Path> =
        BallColor.values().associateWith { color -> colorCuePath(color) }

    private var ambientRadiusPx = Float.NaN
    private var contactRadiusPx = Float.NaN

    /**
     * Refresh the paints for the current frame.
     * [cell] board cell size in px; [lift] and [grab] are the 0..1
     * grab/lift animation values that modulate alpha and blur.
     */
    fun update(
        cell: Float,
        lift: Float,
        grab: Float,
    ) {
        // Ambient: large, soft, opposite the rotation. Alpha fades as the
        // board lifts off the surface.
        ambient.color =
            android.graphics.Color.argb(
                ((0.42f - lift * 0.10f).coerceIn(0f, 1f) * 255f).toInt(),
                0,
                0,
                0,
            )
        val ambientRadius = quantize(cell * (0.45f + lift * 0.10f))
        if (ambientRadius != ambientRadiusPx) {
            ambientRadiusPx = ambientRadius
            ambient.maskFilter =
                android.graphics.BlurMaskFilter(
                    ambientRadius,
                    android.graphics.BlurMaskFilter.Blur.NORMAL,
                )
        }

        // Contact: tight, dark, directly under the slab. Tightens while
        // grabbed, softens while lifted (doc: "grab → shadow tightens").
        val base = contactShadow
        contact.color =
            android.graphics.Color.argb(
                ((0.5f + grab * 0.08f - lift * 0.12f).coerceIn(0f, 1f) * 255f).toInt(),
                (base.red * 255f).toInt(),
                (base.green * 255f).toInt(),
                (base.blue * 255f).toInt(),
            )
        val contactRadius = quantize(cell * (0.10f - grab * 0.02f + lift * 0.05f))
        if (contactRadius != contactRadiusPx) {
            contactRadiusPx = contactRadius
            contact.maskFilter =
                android.graphics.BlurMaskFilter(
                    contactRadius,
                    android.graphics.BlurMaskFilter.Blur.NORMAL,
                )
        }
    }

    /** Quantize to half-pixel steps so tiny animation deltas don't rebuild the filter. */
    private fun quantize(px: Float): Float = (px * 2f).toInt() / 2f
}

private fun DrawScope.drawWorld(
    board: Board,
    targets: List<Target>,
    balls: List<Ball>,
    ballStarts: Map<String, Offset>,
    ballEnds: Map<String, Offset>,
    slideEnds: Map<String, Offset>,
    travel: Float,
    appear: Float,
    pulsePhase: Float,
    coinSpin: Float,
    highlightBallId: String?,
    highContrast: Boolean,
    wallsHidden: Boolean,
    contentsHidden: Boolean,
    fog: Boolean,
    ballSquash: Float,
    lift: Float,
    grab: Float,
    visualAngleDegrees: Float,
    trailStrength: Float,
    trailDirection: Float,
    dust: List<DustMote>,
    dustPhase: Float,
    showDust: Boolean,
    calm: Float,
    ambient: Float,
    flash: Float,
    bounceT: Float,
    bounceDirs: Map<String, Offset>,
    bounceWaypoints: Map<String, List<Offset>>,
    bounceSegment: Float,
    fx: List<BoardFx>,
    fxT: Float,
    character: CharacterId,
    predictedGhosts: List<Pair<String, com.littlebridge.turn.domain.model.Position>> = emptyList(),
    ghostAlpha: Float = 0f,
    dragPreview: Map<String, Offset> = emptyMap(),
    dragPaths: Map<String, List<Offset>> = emptyMap(),
    dragProgress: Float = 0f,
    shadowPaints: ShadowPaintCache,
    collectedCoins: Set<com.littlebridge.turn.domain.model.Position> = emptySet(),
) {
    val tileIndex = shadowPaints.tileIndex
    val drawCache = shadowPaints.drawCache
    val cuePaths = shadowPaints.cuePaths
    // Room for the ornamental frame + breathing gap around the play field.
    val frameZone = size.width * 0.038f
    val fieldW = size.width - frameZone * 2
    val fieldH = size.height - frameZone * 2
    val cell = fieldW / board.columns.coerceAtLeast(1)
    val slabRadius = CornerRadius(fieldW * 0.09f)
    val depth = cell * GameMotion.BOARD_DEPTH_FRACTION
    val angleRad = Math.toRadians(visualAngleDegrees.toDouble())
    val lightFacing = kotlin.math.cos(angleRad).toFloat() // 1 at 0°, -1 at 180°
    // Stillness on grab (doc: "Everything becomes still for a split second")
    // and softening while the player thinks (doc: "Thinking Mode").
    val pulseGain = (1f - 0.8f * grab) * (1f - 0.35f * calm)
    val dustGain = (1f - 0.85f * grab) * (0.85f + 0.5f * ambient)

    translate(frameZone, frameZone) {
        val slabRect =
            Rect(
                offset = Offset(cell * 0.04f, cell * 0.02f),
                size = Size(fieldW - cell * 0.08f, fieldH - cell * 0.10f),
            )
        drawCache.update(cell, slabRect, slabRadius, board.rows)

        // Rotation trail: faint ghost slabs lagging behind the turn — the world
        // visibly turns through space (doc: "Rotation Trails").
        if (trailStrength > 0.01f) {
            val pivot = Offset(slabRect.center.x, slabRect.center.y)
            for (k in 1..GameMotion.TRAIL_GHOSTS) {
                val ghostAlpha =
                    GameMotion.TRAIL_ALPHA * trailStrength * (1f - k / (GameMotion.TRAIL_GHOSTS + 1f))
                rotate(degrees = -trailDirection * k * 9f * trailStrength, pivot = pivot) {
                    drawRoundRect(
                        color = sideDepthFill.copy(alpha = ghostAlpha),
                        topLeft = Offset(slabRect.left, slabRect.top + depth),
                        size = slabRect.size,
                        cornerRadius = slabRadius,
                    )
                    drawRoundRect(
                        color = BoardSurface.copy(alpha = ghostAlpha * 1.6f),
                        topLeft = slabRect.topLeft,
                        size = slabRect.size,
                        cornerRadius = slabRadius,
                    )
                }
            }
        }

        // Ambient shadow: large and soft, shifts opposite the rotation (parallax).
        // Paints come from the cached pool (perf task 1.1) — no per-frame allocation.
        val ambientShift = -kotlin.math.sin(angleRad).toFloat() * cell * 0.22f
        shadowPaints.update(cell = cell, lift = lift, grab = grab)
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRoundRect(
                slabRect.left + cell * 0.25f + ambientShift,
                slabRect.top + cell * 0.7f + lift * cell * 0.12f,
                slabRect.right + cell * 0.25f + ambientShift,
                slabRect.bottom + cell * 0.7f + lift * cell * 0.12f,
                slabRadius.x,
                slabRadius.y,
                shadowPaints.ambient,
            )
        }

        // Contact shadow: tight and dark, directly under the board. Tightens
        // while grabbed/lifted (doc: "grab → shadow tightens").
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRoundRect(
                slabRect.left + cell * 0.10f - ambientShift * 0.3f,
                slabRect.bottom - cell * 0.06f,
                slabRect.right + cell * 0.10f - ambientShift * 0.3f,
                slabRect.bottom + cell * 0.22f + lift * cell * 0.05f,
                slabRadius.x,
                slabRadius.y,
                shadowPaints.contact,
            )
        }

        // Side depth: a slightly darker band of board material peeking below
        // the slab — thickness (doc: "Give the board thickness").
        drawRoundRect(
            color = sideDepthFill,
            topLeft = Offset(slabRect.left, slabRect.top + depth),
            size = Size(slabRect.width, slabRect.height),
            cornerRadius = slabRadius,
        )
        // Side shading darkens as the edge turns away from the light.
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.25f - 0.12f * lightFacing),
            topLeft = Offset(slabRect.left, slabRect.top + depth),
            size = Size(slabRect.width, slabRect.height),
            cornerRadius = slabRadius,
        )

        // Slab surface — deep indigo with a violet cast so the jewel tiles pop.
        drawRoundRect(
            brush = drawCache.slabGradient,
            topLeft = slabRect.topLeft,
            size = slabRect.size,
            cornerRadius = slabRadius,
        )
        // Atmospheric lighting: a violet bloom rising from the center and a
        // vignette pressing the edges back. Brushes are cached with the
        // geometry (audit P1-8) — no gradient allocation per frame.
        drawRoundRect(
            brush = drawCache.bloomBrush,
            topLeft = slabRect.topLeft,
            size = slabRect.size,
            cornerRadius = slabRadius,
        )
        drawRoundRect(
            brush = drawCache.vignetteBrush,
            topLeft = slabRect.topLeft,
            size = slabRect.size,
            cornerRadius = slabRadius,
        )

        clipPath(drawCache.clipPath) {
            // Directional lighting: the top-light bevel brightens when the
            // light-facing edge turns toward the virtual light (doc: "Make the
            // lighting directional").
            drawRoundRect(
                brush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.08f + 0.05f * lightFacing),
                                Color.Transparent,
                            ),
                        startY = slabRect.top,
                        endY = slabRect.top + slabRect.height * 0.4f,
                    ),
                topLeft = slabRect.topLeft,
                size = slabRect.size,
                cornerRadius = slabRadius,
            )

            // Edge highlight: a thin bright line on the light-facing edge.
            drawRoundRect(
                color = Color.White.copy(alpha = (0.10f + 0.10f * lightFacing) * (1f - 0.25f * calm)),
                topLeft = slabRect.topLeft,
                size = slabRect.size,
                cornerRadius = slabRadius,
                style = Stroke(width = cell * 0.035f),
            )

            // Living world: microscopic dust drifting across the surface
            // (doc: "The 'Living World' Board"). Stillness otherwise.
            if (showDust && dustGain > 0.02f) {
                for (mote in dust) {
                    val life = dustPhase + mote.phase
                    val fy = (life - kotlin.math.floor(life.toDouble())).toFloat()
                    val cx =
                        slabRect.left +
                            (mote.startX + mote.driftX * fy) * slabRect.width
                    val cy =
                        slabRect.top +
                            ((mote.startY + mote.driftY * fy + 1f) % 1f) * slabRect.height
                    val twinkle = 0.5f + 0.5f * kotlin.math.sin((fy * 6.28318f + mote.phase * 6.28318f).toDouble()).toFloat()
                    drawCircle(
                        color = Snow.copy(alpha = 0.05f * twinkle * dustGain),
                        radius = cell * mote.size,
                        center = Offset(cx, cy),
                    )
                }
            }

            // Soft cell insets for open floor — recessed slots that sit visibly
            // lower than the jewel tiles (inner shadow sells the depth).
            for (tile in tileIndex.empty) {
                val inset = cell * 0.14f
                val slotTopLeft =
                    Offset(
                        tile.position.column * cell + inset,
                        tile.position.row * cell + inset,
                    )
                val slotSize = Size(cell - inset * 2, cell - inset * 2)
                val slotRadius = CornerRadius(cell * 0.18f)
                drawRoundRect(
                    color = cellFill.copy(alpha = 0.55f),
                    topLeft = slotTopLeft,
                    size = slotSize,
                    cornerRadius = slotRadius,
                )
                drawRoundRect(
                    brush = drawCache.slotGradient(tile.position.row),
                    topLeft = slotTopLeft,
                    size = slotSize,
                    cornerRadius = slotRadius,
                )
            }

            // Holes: deep black/purple void with subtle inner glow.
            if (!contentsHidden) {
                for (tile in tileIndex.hole) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * 0.40f
                    // Purple glow halo
                    drawCircle(Color(0xFF4A1080).copy(alpha = 0.3f), r * 1.15f, Offset(cx, cy))
                    // Deep void — black with purple tint
                    drawCircle(Color(0xFF0A0410), r, Offset(cx, cy))
                    // Inner purple glow
                    drawCircle(Color(0xFF2A0850).copy(alpha = 0.5f), r * 0.6f, Offset(cx, cy))
                    // Dark center
                    drawCircle(Color(0xFF000000), r * 0.35f, Offset(cx, cy))
                }
            }

            // Targets under balls.
            if (!contentsHidden) {
                for (target in targets) {
                    drawTarget(target, cell, pulsePhase, pulseGain, highContrast, cuePaths)
                }
            }

            // Walls: stone blocks belonging to the world. Hidden-wall challenges
            // reveal them only on horizontal gravities (doc: "Hidden World").
            val wallAlpha = if (wallsHidden) 0.12f else 1f
            if (wallAlpha < 1f) {
                drawIntoCanvas { canvas ->
                    val paint = Paint()
                    paint.asFrameworkPaint().alpha = (wallAlpha * 255).toInt()
                    canvas.saveLayer(Rect(Offset.Zero, size), paint)
                }
            }
            for (tile in tileIndex.wall) {
                drawWallBlock(tile.position.column * cell, tile.position.row * cell, cell, highContrast, drawCache)
            }
            if (wallAlpha < 1f) {
                drawIntoCanvas { it.restore() }
            }

            // --- Element effect halos: subtle circular/directional rings that
            // visualize each special element's area of influence on the ball.
            // Drawn behind the element details so they read as a "field" rather
            // than a foreground decoration.  Circular halos show omni-directional
            // influence (magnet pull field, portal link, hole danger, ice slip,
            // switch/door link, coin glow).  Directional halos show a specific
            // push direction (wind) by highlighting the target cell the ball is
            // pushed toward.
            if (!contentsHidden) {
                val haloPulse = 0.5f + 0.5f * pulsePhase

                // Magnet: circular pull-field ring (affects balls in all directions).
                for (tile in tileIndex.magnet) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * (0.48f + 0.03f * haloPulse)
                    // Outer field ring — blue
                    drawCircle(
                        Color(0xFF4080FF).copy(alpha = 0.10f + 0.06f * haloPulse),
                        r,
                        Offset(cx, cy),
                        style = Stroke(cell * 0.04f),
                    )
                    // Inner field glow
                    drawCircle(
                        Color(0xFF60A0FF).copy(alpha = 0.06f + 0.04f * haloPulse),
                        r * 0.75f,
                        Offset(cx, cy),
                    )
                }

                // Wind: directional halo highlighting the target cell in the push
                // direction.  A gradient glow trails from the wind tile into the
                // adjacent cell, and a ring marks the cell the ball is pushed to.
                for (tile in tileIndex.wind) {
                    val windDir = tile.type.windDirection() ?: continue
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val (dx, dy) =
                        when (windDir) {
                            Direction.UP -> 0f to -1f
                            Direction.DOWN -> 0f to 1f
                            Direction.LEFT -> -1f to 0f
                            Direction.RIGHT -> 1f to 0f
                        }
                    val glowColor =
                        when (windDir) {
                            Direction.UP -> Color(0xFF00E060)
                            Direction.DOWN -> Color(0xFF00D0FF)
                            Direction.LEFT -> Color(0xFFB060FF)
                            Direction.RIGHT -> Color(0xFFFFC020)
                        }
                    // Target cell center (adjacent cell in wind direction)
                    val targetCx = cx + dx * cell
                    val targetCy = cy + dy * cell
                    // Directional gradient glow from wind tile toward target cell
                    for (i in 0..4) {
                        val t = i / 4f
                        val px = cx + dx * cell * t
                        val py = cy + dy * cell * t
                        drawCircle(
                            glowColor.copy(alpha = (0.12f - 0.02f * i) * (0.7f + 0.3f * haloPulse)),
                            cell * 0.30f,
                            Offset(px, py),
                        )
                    }
                    // Target cell ring — shows where the ball will be pushed
                    drawCircle(
                        glowColor.copy(alpha = 0.15f + 0.10f * haloPulse),
                        cell * 0.42f,
                        Offset(targetCx, targetCy),
                        style = Stroke(cell * 0.035f),
                    )
                }

                // Portal: ring on each portal + dashed connecting beam between
                // the paired portals, showing the teleport link.
                val portalTiles = tileIndex.portal
                if (portalTiles.size >= 2) {
                    val p1 = portalTiles[0].position
                    val p2 = portalTiles[1].position
                    val x1 = p1.column * cell + cell / 2
                    val y1 = p1.row * cell + cell / 2
                    val x2 = p2.column * cell + cell / 2
                    val y2 = p2.row * cell + cell / 2
                    // Dashed connecting beam
                    val dashCount = 10
                    for (i in 0 until dashCount) {
                        if (i % 2 == 0) {
                            val t1 = i / dashCount.toFloat()
                            val t2 = (i + 1) / dashCount.toFloat()
                            val sx = x1 + (x2 - x1) * t1
                            val sy = y1 + (y2 - y1) * t1
                            val ex = x1 + (x2 - x1) * t2
                            val ey = y1 + (y2 - y1) * t2
                            drawLine(
                                Color(0xFF00D0FF).copy(alpha = 0.08f + 0.06f * haloPulse),
                                Offset(sx, sy),
                                Offset(ex, ey),
                                cell * 0.02f,
                            )
                        }
                    }
                }
                for (tile in portalTiles) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * (0.44f + 0.03f * haloPulse)
                    drawCircle(
                        Color(0xFF00D0FF).copy(alpha = 0.12f + 0.08f * haloPulse),
                        r,
                        Offset(cx, cy),
                        style = Stroke(cell * 0.035f),
                    )
                }

                // Hole: dark danger ring warning the player the ball will be lost.
                for (tile in tileIndex.hole) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * (0.46f + 0.03f * haloPulse)
                    drawCircle(
                        Color(0xFF800020).copy(alpha = 0.12f + 0.08f * haloPulse),
                        r,
                        Offset(cx, cy),
                        style = Stroke(cell * 0.035f),
                    )
                }

                // Ice: subtle blue glow extending slightly beyond the tile edges,
                // hinting at the slippery surface.
                for (tile in tileIndex.ice) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    drawCircle(
                        Color(0xFF80C0F0).copy(alpha = 0.08f + 0.05f * haloPulse),
                        cell * 0.48f,
                        Offset(cx, cy),
                    )
                }

                // Switch + Door: the switch gets an amber ring, and every linked
                // door gets a matching amber halo — visualizing the switch→door
                // link.  If there is no switch, doors get a standalone barrier halo.
                val hasSwitch = tileIndex.hasSwitch
                if (hasSwitch) {
                    for (tile in tileIndex.switchTiles) {
                        val cx = tile.position.column * cell + cell / 2
                        val cy = tile.position.row * cell + cell / 2
                        val r = cell * (0.46f + 0.03f * haloPulse)
                        drawCircle(
                            Color(0xFFE8A030).copy(alpha = 0.12f + 0.08f * haloPulse),
                            r,
                            Offset(cx, cy),
                            style = Stroke(cell * 0.035f),
                        )
                    }
                    for (tile in tileIndex.door) {
                        val cx = tile.position.column * cell + cell / 2
                        val cy = tile.position.row * cell + cell / 2
                        val r = cell * (0.46f + 0.03f * haloPulse)
                        drawCircle(
                            Color(0xFFE8A030).copy(alpha = 0.08f + 0.06f * haloPulse),
                            r,
                            Offset(cx, cy),
                            style = Stroke(cell * 0.03f),
                        )
                    }
                } else {
                    for (tile in tileIndex.door) {
                        val cx = tile.position.column * cell + cell / 2
                        val cy = tile.position.row * cell + cell / 2
                        val r = cell * (0.46f + 0.03f * haloPulse)
                        drawCircle(
                            Color(0xFFD4A830).copy(alpha = 0.10f + 0.06f * haloPulse),
                            r,
                            Offset(cx, cy),
                            style = Stroke(cell * 0.03f),
                        )
                    }
                }

                // Coin: golden glow ring showing the collectible.
                for (tile in tileIndex.coin) {
                    if (tile.position in collectedCoins) continue
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * (0.40f + 0.03f * haloPulse)
                    drawCircle(
                        Color(0xFFFFD700).copy(alpha = 0.10f + 0.06f * haloPulse),
                        r,
                        Offset(cx, cy),
                        style = Stroke(cell * 0.03f),
                    )
                }
            }

            // --- Ice: 3D glossy ice crystal with depth, facets, light refraction.
            if (!contentsHidden) {
                for (tile in tileIndex.ice) {
                    val x = tile.position.column * cell
                    val y = tile.position.row * cell
                    val cx = x + cell / 2
                    val cy = y + cell / 2
                    val inset = cell * 0.04f
                    val sz = Size(cell - inset * 2, cell - inset * 2)
                    val corner = CornerRadius(cell * 0.08f)
                    // Deep ice base — dark blue gives depth
                    drawRoundRect(
                        Color(0xFF2060A0).copy(alpha = 0.5f),
                        Offset(x + inset, y + inset),
                        sz,
                        corner,
                    )
                    // Mid ice layer — lighter blue, slightly smaller
                    drawRoundRect(
                        Color(0xFF60A0E0).copy(alpha = 0.4f),
                        Offset(x + inset + cell * 0.03f, y + inset + cell * 0.03f),
                        Size(cell - inset * 2 - cell * 0.06f, cell - inset * 2 - cell * 0.06f),
                        CornerRadius(cell * 0.06f),
                    )
                    // Top glossy surface — bright cyan-white
                    drawRoundRect(
                        Color(0xFFC0F0FF).copy(alpha = 0.35f),
                        Offset(x + inset + cell * 0.06f, y + inset + cell * 0.06f),
                        Size(cell - inset * 2 - cell * 0.12f, cell - inset * 2 - cell * 0.12f),
                        CornerRadius(cell * 0.04f),
                    )
                    // Facet lines — diagonal crystalline planes
                    drawLine(
                        Color.White.copy(alpha = 0.35f),
                        Offset(x + cell * 0.15f, y + cell * 0.85f),
                        Offset(x + cell * 0.85f, y + cell * 0.15f),
                        cell * 0.02f,
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.25f),
                        Offset(x + cell * 0.20f, y + cell * 0.20f),
                        Offset(x + cell * 0.80f, y + cell * 0.80f),
                        cell * 0.015f,
                    )
                    // Top edge bevel highlight — bright white
                    drawLine(
                        Color.White.copy(alpha = 0.6f),
                        Offset(x + cell * 0.12f, y + cell * 0.12f),
                        Offset(x + cell * 0.88f, y + cell * 0.12f),
                        cell * 0.025f,
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.6f),
                        Offset(x + cell * 0.12f, y + cell * 0.12f),
                        Offset(x + cell * 0.12f, y + cell * 0.88f),
                        cell * 0.025f,
                    )
                    // Specular shine — large bright spot top-left
                    drawOval(
                        Color.White.copy(alpha = 0.4f),
                        Offset(x + cell * 0.15f, y + cell * 0.10f),
                        Size(cell * 0.35f, cell * 0.15f),
                    )
                    // Small sparkle star
                    drawLine(
                        Color.White.copy(alpha = 0.8f),
                        Offset(cx + cell * 0.15f, cy - cell * 0.05f),
                        Offset(cx + cell * 0.25f, cy - cell * 0.05f),
                        cell * 0.015f,
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.8f),
                        Offset(cx + cell * 0.20f, cy - cell * 0.10f),
                        Offset(cx + cell * 0.20f, cy),
                        cell * 0.015f,
                    )
                }
            }

            // --- Switch: premium raised metallic button with LED glow, beveled chrome ring.
            if (!contentsHidden) {
                for (tile in tileIndex.switchTiles) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * 0.40f
                    // Drop shadow for depth
                    drawCircle(Color.Black.copy(alpha = 0.3f), r, Offset(cx + cell * 0.02f, cy + cell * 0.03f))
                    // Outer chrome ring — dark base
                    drawCircle(Color(0xFF404048), r, Offset(cx, cy))
                    // Chrome ring — brushed silver
                    drawCircle(Color(0xFF9090A0), r * 0.93f, Offset(cx, cy))
                    drawCircle(Color(0xFFD0D0E0), r * 0.88f, Offset(cx, cy))
                    // Inner bevel — dark recess
                    drawCircle(Color(0xFF202028), r * 0.78f, Offset(cx, cy))
                    // Button surface — deep amber
                    drawCircle(Color(0xFFB07010), r * 0.70f, Offset(cx, cy))
                    // Button top — bright amber
                    drawCircle(Color(0xFFE8A030), r * 0.62f, Offset(cx, cy))
                    // Button highlight — glossy top
                    drawCircle(Color(0xFFFFD060), r * 0.48f, Offset(cx, cy))
                    // Top specular arc — white shine
                    drawOval(
                        Color.White.copy(alpha = 0.4f),
                        Offset(cx - r * 0.35f, cy - r * 0.45f),
                        Size(r * 0.7f, r * 0.25f),
                    )
                    // LED center — bright glowing dot
                    drawCircle(Color(0xFFFFE080).copy(alpha = 0.5f), r * 0.20f, Offset(cx, cy))
                    drawCircle(Color(0xFFFFF0A0), r * 0.12f, Offset(cx, cy))
                    drawCircle(Color.White, r * 0.06f, Offset(cx, cy))
                }
            }

            // --- Door: ornate magical gate with golden arch, runic frame, glowing center.
            if (!contentsHidden) {
                for (tile in tileIndex.door) {
                    val x = tile.position.column * cell
                    val y = tile.position.row * cell
                    val cx = x + cell / 2
                    val cy = y + cell / 2
                    val inset = cell * 0.03f
                    val w = cell - inset * 2
                    val h = cell - inset * 2
                    // Shadow
                    drawRoundRect(
                        Color.Black.copy(alpha = 0.3f),
                        Offset(x + inset + cell * 0.02f, y + inset + cell * 0.03f),
                        Size(w, h),
                        CornerRadius(cell * 0.08f),
                    )
                    // Outer golden frame — dark gold
                    drawRoundRect(
                        Color(0xFF8B6914),
                        Offset(x + inset, y + inset),
                        Size(w, h),
                        CornerRadius(cell * 0.08f),
                    )
                    // Bright gold frame
                    drawRoundRect(
                        Color(0xFFD4A830),
                        Offset(x + inset + cell * 0.02f, y + inset + cell * 0.02f),
                        Size(w - cell * 0.04f, h - cell * 0.04f),
                        CornerRadius(cell * 0.06f),
                    )
                    // Light gold bevel
                    drawRoundRect(
                        Color(0xFFFFD060),
                        Offset(x + inset + cell * 0.04f, y + inset + cell * 0.04f),
                        Size(w - cell * 0.08f, h - cell * 0.08f),
                        CornerRadius(cell * 0.05f),
                    )
                    // Dark inner — deep purple magical interior
                    drawRoundRect(
                        Color(0xFF2A0A40),
                        Offset(x + inset + cell * 0.07f, y + inset + cell * 0.07f),
                        Size(w - cell * 0.14f, h - cell * 0.14f),
                        CornerRadius(cell * 0.03f),
                    )
                    // Inner glow — purple
                    drawRoundRect(
                        Color(0xFF502080).copy(alpha = 0.5f),
                        Offset(x + inset + cell * 0.09f, y + inset + cell * 0.09f),
                        Size(w - cell * 0.18f, h - cell * 0.18f),
                        CornerRadius(cell * 0.02f),
                    )
                    // Runic accents — small gold dots at corners
                    for (rx in listOf(x + cell * 0.12f, x + cell * 0.88f)) {
                        for (ry in listOf(y + cell * 0.12f, y + cell * 0.88f)) {
                            drawCircle(Color(0xFFFFD060), cell * 0.025f, Offset(rx, ry))
                            drawCircle(Color(0xFFFFE8A0), cell * 0.012f, Offset(rx, ry))
                        }
                    }
                    // Central jewel — large purple gem with facets
                    drawCircle(Color(0xFF6020A0), cell * 0.11f, Offset(cx, cy))
                    drawCircle(Color(0xFFA050D0), cell * 0.08f, Offset(cx, cy))
                    drawCircle(Color(0xFFD080FF), cell * 0.05f, Offset(cx, cy))
                    // Jewel sparkle
                    drawCircle(Color.White, cell * 0.02f, Offset(cx - cell * 0.02f, cy - cell * 0.02f))
                    // Top arch highlight
                    drawLine(
                        Color.White.copy(alpha = 0.4f),
                        Offset(x + cell * 0.15f, y + cell * 0.08f),
                        Offset(x + cell * 0.85f, y + cell * 0.08f),
                        cell * 0.02f,
                    )
                }
            }

            // --- Coin: thick polished gold coin with raised star emblem, specular highlights, revolving.
            if (!contentsHidden) {
                for (tile in tileIndex.coin) {
                    if (tile.position in collectedCoins) continue
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val baseR = cell * 0.28f
                    // Spin: 0→1 maps to 0→2π; widthFactor simulates 3D revolution
                    val spinAngle = coinSpin * 2f * Math.PI.toFloat()
                    val widthFactor = kotlin.math.abs(kotlin.math.cos(spinAngle))
                    val spinW = 0.15f + 0.85f * widthFactor
                    val coinW = baseR * spinW
                    val coinH = baseR
                    // Glow halo
                    drawCircle(
                        Color(0xFFFFD700).copy(alpha = 0.15f + 0.20f * widthFactor),
                        baseR * 1.6f,
                        Offset(cx, cy),
                    )
                    // Coin body — thick gold disc (oval for 3D spin)
                    drawOval(
                        Color(0xFFC08020),
                        Offset(cx - coinW, cy - coinH),
                        Size(coinW * 2, coinH * 2),
                    )
                    drawOval(
                        Color(0xFFFFD040),
                        Offset(cx - coinW * 0.85f, cy - coinH * 0.85f),
                        Size(coinW * 1.7f, coinH * 1.7f),
                    )
                    // Raised star emblem (5-point) — only when face is visible
                    if (widthFactor > 0.25f) {
                        val starAlpha = widthFactor
                        val starColor = Color(0xFFB06010).copy(alpha = starAlpha)
                        val starR = coinH * 0.55f
                        for (i in 0..4) {
                            val outerAngle = Math.toRadians((i * 72.0 - 90)).toFloat()
                            val innerAngle = Math.toRadians((i * 72.0 - 90 + 36)).toFloat()
                            val ox = cx + starR * kotlin.math.cos(outerAngle) * spinW
                            val oy = cy + starR * kotlin.math.sin(outerAngle)
                            val ix = cx + starR * 0.4f * kotlin.math.cos(innerAngle) * spinW
                            val iy = cy + starR * 0.4f * kotlin.math.sin(innerAngle)
                            if (i == 0) {
                                // First line from top point to first inner
                                drawLine(starColor, Offset(ox, oy), Offset(ix, iy), cell * 0.02f)
                            }
                            val nextOuterAngle = Math.toRadians(((i + 1) * 72.0 - 90)).toFloat()
                            val nox = cx + starR * kotlin.math.cos(nextOuterAngle) * spinW
                            val noy = cy + starR * kotlin.math.sin(nextOuterAngle)
                            drawLine(starColor, Offset(ix, iy), Offset(nox, noy), cell * 0.02f)
                        }
                    }
                    // Specular highlight — bright white spot
                    if (widthFactor > 0.2f) {
                        drawCircle(
                            Color.White.copy(alpha = 0.6f * widthFactor),
                            coinW * 0.2f,
                            Offset(cx - coinW * 0.3f, cy - coinH * 0.3f),
                        )
                    }
                }
            }

            // --- Portal: glowing electric-blue oval portal with bright rim and energy particles.
            if (!contentsHidden) {
                for (tile in tileIndex.portal) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * 0.36f
                    // Outer glow
                    drawCircle(Color(0xFF00B0FF).copy(alpha = 0.2f), r * 1.3f, Offset(cx, cy))
                    // Bright rim — electric blue
                    drawCircle(Color(0xFF00D0FF), r, Offset(cx, cy), style = Stroke(cell * 0.06f))
                    // Inner dark
                    drawCircle(Color(0xFF001030), r * 0.85f, Offset(cx, cy))
                    // Energy swirl — blue gradient inner
                    drawCircle(Color(0xFF0080D0).copy(alpha = 0.5f), r * 0.65f, Offset(cx, cy))
                    drawCircle(Color(0xFF00B0FF).copy(alpha = 0.4f), r * 0.45f, Offset(cx, cy))
                    // Bright center spark
                    drawCircle(Color.White.copy(alpha = 0.7f), r * 0.15f, Offset(cx, cy))
                    // Energy particles — small dots around the rim
                    val particlePhase = coinSpin * 2f * Math.PI.toFloat()
                    for (i in 0..3) {
                        val pa = particlePhase + i * (Math.PI.toFloat() / 2f)
                        val px = cx + r * 0.9f * kotlin.math.cos(pa)
                        val py = cy + r * 0.9f * kotlin.math.sin(pa)
                        drawCircle(Color(0xFF80E0FF).copy(alpha = 0.6f), cell * 0.03f, Offset(px, py))
                    }
                }
            }

            // --- Magnet: premium glossy horseshoe — red left, blue right, chrome tips, EM field.
            if (!contentsHidden) {
                for (tile in tileIndex.magnet) {
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * 0.34f
                    // EM field glow — subtle blue aura
                    drawCircle(Color(0xFF3060FF).copy(alpha = 0.10f), r * 1.4f, Offset(cx, cy))
                    drawCircle(Color(0xFF4080FF).copy(alpha = 0.08f), r * 1.1f, Offset(cx, cy))
                    // Drop shadow
                    drawCircle(Color.Black.copy(alpha = 0.25f), r * 0.5f, Offset(cx + cell * 0.02f, cy + r * 0.4f))
                    // Left arm — deep red shadow
                    drawRoundRect(
                        Color(0xFF801010),
                        Offset(cx - r * 0.52f, cy - r * 0.65f),
                        Size(r * 0.30f, r * 1.05f),
                        CornerRadius(cell * 0.03f),
                    )
                    // Left arm — bright red
                    drawRoundRect(
                        Color(0xFFE02020),
                        Offset(cx - r * 0.50f, cy - r * 0.65f),
                        Size(r * 0.26f, r * 1.0f),
                        CornerRadius(cell * 0.025f),
                    )
                    // Left arm — glossy highlight
                    drawRoundRect(
                        Color(0xFFFF6060),
                        Offset(cx - r * 0.48f, cy - r * 0.60f),
                        Size(r * 0.08f, r * 0.9f),
                        CornerRadius(cell * 0.02f),
                    )
                    // Right arm — deep blue shadow
                    drawRoundRect(
                        Color(0xFF101080),
                        Offset(cx + r * 0.22f, cy - r * 0.65f),
                        Size(r * 0.30f, r * 1.05f),
                        CornerRadius(cell * 0.03f),
                    )
                    // Right arm — bright blue
                    drawRoundRect(
                        Color(0xFF2040E0),
                        Offset(cx + r * 0.24f, cy - r * 0.65f),
                        Size(r * 0.26f, r * 1.0f),
                        CornerRadius(cell * 0.025f),
                    )
                    // Right arm — glossy highlight
                    drawRoundRect(
                        Color(0xFF6080FF),
                        Offset(cx + r * 0.26f, cy - r * 0.60f),
                        Size(r * 0.08f, r * 0.9f),
                        CornerRadius(cell * 0.02f),
                    )
                    // Bottom connector — dark blend
                    drawCircle(Color(0xFF501030), r * 0.38f, Offset(cx, cy + r * 0.32f))
                    drawRect(
                        Color(0xFF501030),
                        Offset(cx - r * 0.38f, cy + r * 0.05f),
                        Size(r * 0.76f, r * 0.35f),
                    )
                    // Bottom connector — red half
                    drawRect(
                        Color(0xFFC01020),
                        Offset(cx - r * 0.38f, cy + r * 0.05f),
                        Size(r * 0.38f, r * 0.35f),
                    )
                    // Bottom connector — blue half
                    drawRect(
                        Color(0xFF1030C0),
                        Offset(cx, cy + r * 0.05f),
                        Size(r * 0.38f, r * 0.35f),
                    )
                    // Silver pole tip — left (chrome with bevel)
                    drawRoundRect(
                        Color(0xFF888890),
                        Offset(cx - r * 0.52f, cy - r * 0.65f),
                        Size(r * 0.30f, r * 0.20f),
                        CornerRadius(cell * 0.02f),
                    )
                    drawRoundRect(
                        Color(0xFFE0E0E8),
                        Offset(cx - r * 0.50f, cy - r * 0.63f),
                        Size(r * 0.26f, r * 0.14f),
                        CornerRadius(cell * 0.015f),
                    )
                    // Silver pole tip — right
                    drawRoundRect(
                        Color(0xFF888890),
                        Offset(cx + r * 0.22f, cy - r * 0.65f),
                        Size(r * 0.30f, r * 0.20f),
                        CornerRadius(cell * 0.02f),
                    )
                    drawRoundRect(
                        Color(0xFFE0E0E8),
                        Offset(cx + r * 0.24f, cy - r * 0.63f),
                        Size(r * 0.26f, r * 0.14f),
                        CornerRadius(cell * 0.015f),
                    )
                    // Chrome specular highlights
                    drawLine(
                        Color.White.copy(alpha = 0.7f),
                        Offset(cx - r * 0.44f, cy - r * 0.58f),
                        Offset(cx - r * 0.30f, cy - r * 0.58f),
                        cell * 0.015f,
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.7f),
                        Offset(cx + r * 0.30f, cy - r * 0.58f),
                        Offset(cx + r * 0.44f, cy - r * 0.58f),
                        cell * 0.015f,
                    )
                    // EM field lines — subtle arcs between poles
                    val fieldPhase = coinSpin * 2f * Math.PI.toFloat()
                    for (i in 0..2) {
                        val fa = fieldPhase + i * 0.8f
                        val fx = cx + r * 0.15f * kotlin.math.sin(fa)
                        val fy = cy - r * 0.5f + r * 0.1f * kotlin.math.cos(fa)
                        drawCircle(Color(0xFF60A0FF).copy(alpha = 0.3f), cell * 0.015f, Offset(fx, fy))
                    }
                }
            }

            // --- Wind tiles: premium glowing arrows with air streams, particle trails, depth.
            // ^ Up = green, v Down = cyan, < Left = violet, > Right = golden
            if (!contentsHidden) {
                for (tile in tileIndex.wind) {
                    val windDir = tile.type.windDirection() ?: continue
                    val cx = tile.position.column * cell + cell / 2
                    val cy = tile.position.row * cell + cell / 2
                    val r = cell * 0.42f
                    // Per-direction colors: arrow, glow, stream
                    val windColors = windDir.colors()
                    // Outer glow
                    drawCircle(windColors.glow.copy(alpha = 0.08f), r * 1.1f, Offset(cx, cy))
                    // Dark base disc for depth
                    drawCircle(Color(0xFF0A0A1A).copy(alpha = 0.4f), r * 0.85f, Offset(cx, cy))
                    // Tinted inner
                    drawCircle(windColors.glow.copy(alpha = 0.12f), r * 0.75f, Offset(cx, cy))
                    // Ring — glowing
                    drawCircle(windColors.arrow.copy(alpha = 0.4f), r * 0.85f, Offset(cx, cy), style = Stroke(cell * 0.025f))
                    // Direction vector
                    val (dx, dy) =
                        when (windDir) {
                            Direction.UP -> 0f to -1f
                            Direction.DOWN -> 0f to 1f
                            Direction.LEFT -> -1f to 0f
                            Direction.RIGHT -> 1f to 0f
                        }
                    // Air stream trails — 3 curved lines behind arrow
                    val streamPhase = coinSpin * 2f * Math.PI.toFloat()
                    for (i in -1..1) {
                        val perpX = -dy
                        val perpY = dx
                        val offset = i * r * 0.25f
                        val streamAlpha = 0.4f - kotlin.math.abs(i) * 0.1f
                        // Wavy stream line
                        val sx1 = cx + perpX * offset - dx * r * 0.5f
                        val sy1 = cy + perpY * offset - dy * r * 0.5f
                        val sx2 = cx + perpX * (offset + r * 0.08f * kotlin.math.sin(streamPhase + i)) - dx * r * 0.15f
                        val sy2 = cy + perpY * (offset + r * 0.08f * kotlin.math.sin(streamPhase + i)) - dy * r * 0.15f
                        val sx3 = cx + perpX * offset + dx * r * 0.1f
                        val sy3 = cy + perpY * offset + dy * r * 0.1f
                        drawLine(windColors.stream.copy(alpha = streamAlpha), Offset(sx1, sy1), Offset(sx2, sy2), cell * 0.02f)
                        drawLine(windColors.stream.copy(alpha = streamAlpha * 0.7f), Offset(sx2, sy2), Offset(sx3, sy3), cell * 0.015f)
                    }
                    // Arrow shadow for depth
                    val arrowSw = cell * 0.13f
                    val tailX = cx - dx * r * 0.35f
                    val tailY = cy - dy * r * 0.35f
                    val tipX = cx + dx * r * 0.5f
                    val tipY = cy + dy * r * 0.5f
                    // Dark arrow outline
                    drawLine(
                        windColors.dark,
                        Offset(tailX + cell * 0.01f, tailY + cell * 0.01f),
                        Offset(tipX + cell * 0.01f, tipY + cell * 0.01f),
                        arrowSw + cell * 0.02f,
                    )
                    // Main arrow — bright
                    drawLine(windColors.arrow, Offset(tailX, tailY), Offset(tipX, tipY), arrowSw)
                    // Arrowhead — dark outline then bright
                    val headLen = r * 0.32f
                    val headAngle = 2.4f
                    val aRad = Math.atan2(dy.toDouble(), dx.toDouble()).toFloat()
                    drawLine(
                        windColors.dark,
                        Offset(tipX, tipY),
                        Offset(
                            tipX - headLen * kotlin.math.cos(aRad + headAngle),
                            tipY - headLen * kotlin.math.sin(aRad + headAngle),
                        ),
                        arrowSw + cell * 0.02f,
                    )
                    drawLine(
                        windColors.dark,
                        Offset(tipX, tipY),
                        Offset(
                            tipX - headLen * kotlin.math.cos(aRad - headAngle),
                            tipY - headLen * kotlin.math.sin(aRad - headAngle),
                        ),
                        arrowSw + cell * 0.02f,
                    )
                    drawLine(
                        windColors.arrow,
                        Offset(tipX, tipY),
                        Offset(
                            tipX - headLen * kotlin.math.cos(aRad + headAngle),
                            tipY - headLen * kotlin.math.sin(aRad + headAngle),
                        ),
                        arrowSw,
                    )
                    drawLine(
                        windColors.arrow,
                        Offset(tipX, tipY),
                        Offset(
                            tipX - headLen * kotlin.math.cos(aRad - headAngle),
                            tipY - headLen * kotlin.math.sin(aRad - headAngle),
                        ),
                        arrowSw,
                    )
                    // Arrow glossy highlight — thin bright line on top
                    drawLine(
                        windColors.stream.copy(alpha = 0.6f),
                        Offset(tailX, tailY),
                        Offset(tipX, tipY),
                        cell * 0.03f,
                    )
                    // Floating particles — animated around the arrow
                    for (i in 0..4) {
                        val pa = streamPhase + i * (Math.PI.toFloat() * 0.4f)
                        val pr = r * (0.5f + 0.15f * kotlin.math.sin(pa * 2f))
                        val px = cx + pr * kotlin.math.cos(pa)
                        val py = cy + pr * kotlin.math.sin(pa)
                        drawCircle(windColors.stream.copy(alpha = 0.5f), cell * 0.02f, Offset(px, py))
                    }
                }
            }

            if (!contentsHidden) {
                if (highlightBallId != null) {
                    val end = ballEnds[highlightBallId]
                    if (end != null) {
                        val haloPulse = (0.5f + 0.5f * pulsePhase) * pulseGain
                        drawCircle(
                            color = Snow.copy(alpha = 0.35f + 0.25f * haloPulse),
                            radius = cell * (0.42f + 0.04f * haloPulse),
                            center =
                                Offset(
                                    end.x * cell + cell / 2,
                                    end.y * cell + cell / 2,
                                ),
                            style = Stroke(width = cell * 0.06f),
                        )
                    }
                }

                // Live prediction target rings (doc #1/#20: "predict what
                // happens"): a pulsing ring at where each ball will settle after
                // the pending rotation.  The real ball slides toward this ring
                // in real-time (dragPreview), so we no longer render a ghost
                // ball — just the destination marker.  Fades in as the drag
                // crosses the threshold.
                if (ghostAlpha > 0.01f && predictedGhosts.isNotEmpty()) {
                    val ballsList = balls
                    for ((ballId, predPos) in predictedGhosts) {
                        val ball = ballsList.firstOrNull { it.id == ballId } ?: continue
                        // Skip if the ball isn't actually moving.
                        if (ball.position == predPos) continue
                        val targetCenter =
                            Offset(
                                predPos.column.toFloat() * cell + cell / 2,
                                predPos.row.toFloat() * cell + cell / 2,
                            )
                        // Pulsing ring at the predicted landing spot.
                        val pulse = 0.5f + 0.5f * pulsePhase
                        drawCircle(
                            color = ballColor(ball.color).copy(alpha = 0.3f * ghostAlpha),
                            radius = cell * (0.38f + 0.03f * pulse),
                            center = targetCenter,
                            style = Stroke(width = cell * 0.06f),
                        )
                    }
                }

                // Balls last: they are the brightest interactive elements.
                val eased = FastOutSlowInEasing.transform(travel)
                val dragEased = FastOutSlowInEasing.transform(dragProgress)
                for (ball in balls) {
                    val end =
                        ballEnds[ball.id]
                            ?: Offset(ball.position.column.toFloat(), ball.position.row.toFloat())
                    val start = ballStarts[ball.id] ?: end
                    // When bounce waypoints are active, the initial slide
                    // animates to the wall-impact position (first waypoint),
                    // not the final resting position.  The bounce segments
                    // then animate through the remaining waypoints.
                    val slideEnd = slideEnds[ball.id] ?: end
                    // During drag: balls follow their actual travel path in
                    // real-time (task 6.2: "continuous gravity during drag").
                    // The drag IS the input — balls creep along their path
                    // while you tilt, you commit when you release.  When not
                    // dragging, the normal start→end travel animation runs.
                    val dragTarget = dragPreview[ball.id]
                    val dragPath = dragPaths[ball.id]
                    val wps = bounceWaypoints[ball.id]
                    val pos =
                        if (dragTarget != null && dragProgress > 0.01f) {
                            if (dragPath != null && dragPath.size >= 2) {
                                // Path-following: interpolate along the actual
                                // travel path (start → waypoints → final) so
                                // bounces and ice turns are visible during drag.
                                interpolatePath(dragPath, dragEased)
                            } else {
                                // Fallback: straight-line to destination.
                                Offset(
                                    end.x + (dragTarget.x - end.x) * dragEased,
                                    end.y + (dragTarget.y - end.y) * dragEased,
                                )
                            }
                        } else if (wps != null && wps.size >= 2) {
                            // Multi-bounce animation (doc #2): interpolate within
                            // the current bounce segment.  bounceSegment selects
                            // which pair of waypoints to interpolate between.
                            val seg = bounceSegment.toInt().coerceIn(0, wps.size - 2)
                            val segStart = wps[seg]
                            val segEnd = wps[seg + 1]
                            Offset(
                                segStart.x + (segEnd.x - segStart.x) * eased,
                                segStart.y + (segEnd.y - segStart.y) * eased,
                            )
                        } else {
                            Offset(
                                start.x + (slideEnd.x - start.x) * eased,
                                start.y + (slideEnd.y - start.y) * eased,
                            )
                        }
                    val bounce = bounceDirs[ball.id] ?: Offset.Zero
                    val bouncePx = GameMotion.BALL_BOUNCE_FRACTION * bounceT
                    // If the ball is sliding toward a hole during drag, shrink
                    // it as it approaches — the ball is being "swallowed."
                    val headingToHole =
                        dragTarget != null && dragProgress > 0.01f &&
                            board
                                .tileAt(
                                    com.littlebridge.turn.domain.model.Position(
                                        dragTarget.y.toInt(),
                                        dragTarget.x.toInt(),
                                    ),
                                )?.type == TileType.HOLE
                    val dragAppear =
                        if (headingToHole) {
                            appear * (1f - dragProgress * 0.65f)
                        } else {
                            appear
                        }
                    if (character == CharacterId.MILO) {
                        // Milo (doc: "Character PRD 2"): same physics, expressive
                        // renderer. One large eye tracks the matching target —
                        // tutorialization through character behavior.
                        val match = targets.firstOrNull { it.color == ball.color }
                        val onTarget = match != null && ball.position == match.position
                        val moveDir = bounceDirs[ball.id] ?: Offset.Zero
                        val look =
                            when {
                                onTarget -> {
                                    Offset.Zero
                                }

                                moveDir != Offset.Zero -> {
                                    moveDir
                                }

                                match != null -> {
                                    val d =
                                        Offset(
                                            match.position.column.toFloat() - ball.position.column.toFloat(),
                                            match.position.row.toFloat() - ball.position.row.toFloat(),
                                        )
                                    val len = d.getDistance()
                                    if (len > 0.01f) d / len else Offset.Zero
                                }

                                else -> {
                                    Offset.Zero
                                }
                            }
                        // Occasional idle blink (~every 4.5s, offset per ball).
                        val blink = ((dustPhase * 2f + (ball.id.hashCode() and 7) * 0.125f) % 1f) < 0.05f
                        // The ribbon hangs with gravity; it trails behind motion.
                        val ribbonDir =
                            if (moveDir != Offset.Zero) {
                                Offset(-moveDir.x, -moveDir.y)
                            } else {
                                Offset(0f, 1f)
                            }
                        drawMilo(
                            cellPos = pos + bounce * bouncePx,
                            color = ball.color,
                            cell = cell,
                            appear = dragAppear,
                            highContrast = highContrast,
                            squash = ballSquash,
                            look = look,
                            onTarget = onTarget,
                            blink = blink,
                            ribbonDir = ribbonDir,
                            sway = pulsePhase,
                        )
                    } else if (character != CharacterId.CLASSIC_BALL) {
                        // The extended roster (task: 12 new characters): each a
                        // persona with its own body, face, accessory, trail and
                        // squash/wobble/bob physics — same engine ball, though.
                        val match = targets.firstOrNull { it.color == ball.color }
                        val onTarget = match != null && ball.position == match.position
                        val moveDir = bounceDirs[ball.id] ?: Offset.Zero
                        val look =
                            when {
                                moveDir != Offset.Zero -> {
                                    moveDir
                                }

                                match != null -> {
                                    val d =
                                        Offset(
                                            match.position.column.toFloat() - ball.position.column.toFloat(),
                                            match.position.row.toFloat() - ball.position.row.toFloat(),
                                        )
                                    val len = d.getDistance()
                                    if (len > 0.01f) d / len else Offset.Zero
                                }

                                else -> {
                                    Offset.Zero
                                }
                            }
                        val moving =
                            start != slideEnd ||
                                (wps != null && wps.size >= 2) ||
                                (dragTarget != null && dragProgress > 0.01f && dragTarget != end)
                        drawCharacterCreature(
                            id = character,
                            cellPos = pos + bounce * bouncePx,
                            base = ballColor(ball.color),
                            cell = cell,
                            appear = dragAppear,
                            highContrast = highContrast,
                            squash = ballSquash,
                            look = look,
                            onTarget = onTarget,
                            moving = moving,
                            phase = dustPhase,
                            ballHash = ball.id.hashCode(),
                        )
                    } else {
                        drawBall(
                            pos + bounce * bouncePx,
                            ball.color,
                            cell,
                            dragAppear,
                            highContrast,
                            ballSquash,
                            cuePaths,
                        )
                    }
                    // FX-71: the character skin replaces the orb body, so the
                    // identity cue is drawn above every renderer variant.
                    if (character != CharacterId.CLASSIC_BALL) {
                        drawColorCue(
                            pos + bounce * bouncePx,
                            cell * 0.22f * (0.6f + 0.4f * dragAppear),
                            ball.color,
                            cuePaths,
                            highContrast,
                        )
                    }
                }
            }

            // One-shot world effects: hole falls, absorbs, win ripples, sparkles.
            if (fx.isNotEmpty() && !contentsHidden) {
                for (effect in fx) {
                    drawFx(effect, fxT.coerceIn(0f, 1f), cell)
                }
            }

            // §22 "Perfect": the board material briefly brightens — 300ms of
            // perfection is enough.
            if (flash > 0.01f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.12f * flash),
                    topLeft = slabRect.topLeft,
                    size = slabRect.size,
                    cornerRadius = slabRadius,
                )
            }

            // Fog of war (doc: "Fog of War"): dim the world except around balls.
            if (fog) {
                drawIntoCanvas { canvas ->
                    // The fog must be its own layer: a CLEAR punch on the shared
                    // canvas would erase the board AND the balls underneath.
                    // Inside a saveLayer, CLEAR only removes fog-layer pixels.
                    val layerId =
                        canvas.nativeCanvas.saveLayer(
                            0f,
                            0f,
                            fieldW,
                            fieldH,
                            null,
                        )
                    val fogPaint =
                        Paint().asFrameworkPaint().apply {
                            color = android.graphics.Color.argb(215, 11, 15, 30)
                        }
                    canvas.nativeCanvas.drawRect(
                        0f,
                        0f,
                        fieldW,
                        fieldH,
                        fogPaint,
                    )
                    val clear =
                        Paint().asFrameworkPaint().apply {
                            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                        }
                    val cellW = fieldW / board.columns.coerceAtLeast(1)
                    val cellH = fieldH / board.rows.coerceAtLeast(1)
                    balls.forEach { ball ->
                        val end =
                            ballEnds[ball.id]
                                ?: Offset(ball.position.column.toFloat(), ball.position.row.toFloat())
                        // During drag, the ball follows its travel path —
                        // clear fog around the visual spot.
                        val dragTarget = dragPreview[ball.id]
                        val dragPath = dragPaths[ball.id]
                        val visualPos =
                            if (dragTarget != null && dragProgress > 0.01f) {
                                val de = FastOutSlowInEasing.transform(dragProgress)
                                if (dragPath != null && dragPath.size >= 2) {
                                    interpolatePath(dragPath, de)
                                } else {
                                    Offset(
                                        end.x + (dragTarget.x - end.x) * de,
                                        end.y + (dragTarget.y - end.y) * de,
                                    )
                                }
                            } else {
                                end
                            }
                        canvas.nativeCanvas.drawCircle(
                            visualPos.x * cellW + cellW / 2,
                            visualPos.y * cellH + cellH / 2,
                            cellW * 1.9f,
                            clear,
                        )
                    }
                    canvas.nativeCanvas.restoreToCount(layerId)
                }
            }
        }

        // The ornamental frame draws after the clip so its full band and gems
        // extend past the slab edge.
        drawOrnamentalFrame(slabRect, slabRadius, cell, drawCache)
    }
}

/**
 * The magical artifact's frame: a gold ring hugging the slab, cyan/pink
 * edge accents and small diamond gems at the corners and edge midpoints.
 * Pure presentation — drawn over the slab perimeter, never over cells.
 */
private fun DrawScope.drawOrnamentalFrame(
    slabRect: Rect,
    slabRadius: CornerRadius,
    cell: Float,
    cache: BoardDrawCache,
) {
    val expand = cell * 0.10f
    val frameTopLeft = Offset(slabRect.left - expand, slabRect.top - expand)
    val frameSize = Size(slabRect.width + expand * 2, slabRect.height + expand * 2)
    val frameRadius = CornerRadius(slabRadius.x + expand)
    val band = cell * 0.15f
    val frameCenter = Offset(frameTopLeft.x + frameSize.width / 2f, frameTopLeft.y + frameSize.height / 2f)

    drawFrameShadowAndAura(frameTopLeft, frameSize, frameRadius, band, cache)
    drawFrameMetal(frameTopLeft, frameSize, frameRadius, band, frameCenter, cache)
    drawFrameInnerBevel(slabRect, slabRadius, cell, cache)
    drawEdgeAccents(slabRect, slabRadius, cache)

    // ── Corner armor: gold plates binding the frame joints. ─────────
    val cornerCenters =
        listOf(
            Offset(frameTopLeft.x + frameRadius.x, frameTopLeft.y + frameRadius.x),
            Offset(frameTopLeft.x + frameSize.width - frameRadius.x, frameTopLeft.y + frameRadius.x),
            Offset(frameTopLeft.x + frameRadius.x, frameTopLeft.y + frameSize.height - frameRadius.x),
            Offset(frameTopLeft.x + frameSize.width - frameRadius.x, frameTopLeft.y + frameSize.height - frameRadius.x),
        )
    // Sweep start angles for TL, TR, BR, BL.
    listOf(180f, 270f, 0f, 90f).forEachIndexed { i, start ->
        drawArc(
            brush =
                cache.frameBrush("corner_arc_$i") {
                    Brush.sweepGradient(
                        listOf(Color(0xFFFFE08A), Color(0xFFC77E12), Color(0xFFFFE08A)),
                        center = cornerCenters[i],
                    )
                },
            startAngle = start,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cornerCenters[i].x - frameRadius.x, cornerCenters[i].y - frameRadius.x),
            size = Size(frameRadius.x * 2f, frameRadius.x * 2f),
            style = Stroke(width = band * 1.25f),
        )
        drawArc(
            color = Color.White.copy(alpha = 0.55f),
            startAngle = start,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cornerCenters[i].x - frameRadius.x, cornerCenters[i].y - frameRadius.x),
            size = Size(frameRadius.x * 2f, frameRadius.x * 2f),
            style = Stroke(width = band * 0.14f),
        )
    }

    drawFrameHighlights(frameTopLeft, frameSize, band)

    // ── Midpoint jewels embedded into the frame. ────────────────────
    val midTop = Offset(frameCenter.x, frameTopLeft.y)
    val midBottom = Offset(frameCenter.x, frameTopLeft.y + frameSize.height)
    val midLeft = Offset(frameTopLeft.x, frameCenter.y)
    val midRight = Offset(frameTopLeft.x + frameSize.width, frameCenter.y)
    // Top center — the prominent keystone with metallic extensions.
    drawFrameExtension(midTop, band, horizontal = true, cache)
    drawFrameJewel(midTop, cell * 0.26f, prominent = true, key = "jewel_top", cache = cache)
    // Bottom center — slightly smaller mirror.
    drawFrameExtension(midBottom, band * 0.85f, horizontal = true, cache)
    drawFrameJewel(midBottom, cell * 0.21f, prominent = false, key = "jewel_bottom", cache = cache)
    // Side locks.
    drawFrameJewel(midLeft, cell * 0.19f, prominent = false, key = "jewel_left", cache = cache)
    drawFrameJewel(midRight, cell * 0.19f, prominent = false, key = "jewel_right", cache = cache)
    // Corner gems.
    val cornerInset = frameRadius.x * 0.30f
    listOf(
        Offset(frameTopLeft.x + cornerInset, frameTopLeft.y + cornerInset),
        Offset(frameTopLeft.x + frameSize.width - cornerInset, frameTopLeft.y + cornerInset),
        Offset(frameTopLeft.x + cornerInset, frameTopLeft.y + frameSize.height - cornerInset),
        Offset(frameTopLeft.x + frameSize.width - cornerInset, frameTopLeft.y + frameSize.height - cornerInset),
    ).forEachIndexed { i, center -> drawGem(center, cell * 0.17f, "gem_$i", cache) }
}

/** Layer 1+2 — floating shadow and the multicolor energy aura. */
private fun DrawScope.drawFrameShadowAndAura(
    frameTopLeft: Offset,
    frameSize: Size,
    frameRadius: CornerRadius,
    band: Float,
    cache: BoardDrawCache,
) {
    drawRoundRect(
        color = Color(0xFF0A0620).copy(alpha = 0.55f),
        topLeft = Offset(frameTopLeft.x - cellShadowPad(band), frameTopLeft.y + band * 1.4f),
        size = Size(frameSize.width + band * 2f, frameSize.height + band * 2f),
        cornerRadius = CornerRadius(frameRadius.x + band),
        style = Stroke(width = band * 3.4f),
    )
    val auraSteps =
        listOf(
            AuraStep(2.6f, Color(0xFF8A5CF6), 0.30f),
            AuraStep(1.9f, Color(0xFFFF6AC8), 0.24f),
            AuraStep(1.3f, Color(0xFF3EC8F0), 0.18f),
            AuraStep(0.8f, Color(0xFFFFC24B), 0.14f),
        )
    auraSteps.forEach { step ->
        drawRoundRect(
            color = step.color.copy(alpha = step.alpha),
            topLeft = Offset(frameTopLeft.x - band * step.scale, frameTopLeft.y - band * step.scale),
            size = Size(frameSize.width + band * 2f * step.scale, frameSize.height + band * 2f * step.scale),
            cornerRadius = CornerRadius(frameRadius.x + band * step.scale),
            style = Stroke(width = band * 1.15f),
        )
    }
    listOf(
        Offset(frameTopLeft.x, frameTopLeft.y),
        Offset(frameTopLeft.x + frameSize.width, frameTopLeft.y),
        Offset(frameTopLeft.x, frameTopLeft.y + frameSize.height),
        Offset(frameTopLeft.x + frameSize.width, frameTopLeft.y + frameSize.height),
    ).forEachIndexed { i, corner ->
        drawCircle(
            brush =
                cache.frameBrush("aura_corner_$i") {
                    Brush.radialGradient(
                        listOf(
                            Color(0xFFFF6AC8).copy(alpha = 0.30f),
                            Color(0xFF8A5CF6).copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                        center = corner,
                    )
                },
            radius = band * 3.2f,
            center = corner,
        )
    }
}

private data class AuraStep(
    val scale: Float,
    val color: Color,
    val alpha: Float,
)

/** Layer 3+4 — the polished metal band and its beveled edges. */
private fun DrawScope.drawFrameMetal(
    frameTopLeft: Offset,
    frameSize: Size,
    frameRadius: CornerRadius,
    band: Float,
    frameCenter: Offset,
    cache: BoardDrawCache,
) {
    drawRoundRect(
        color = Color(0xFF140B2E),
        topLeft = Offset(frameTopLeft.x - band * 0.30f, frameTopLeft.y - band * 0.30f),
        size = Size(frameSize.width + band * 0.6f, frameSize.height + band * 0.6f),
        cornerRadius = CornerRadius(frameRadius.x + band * 0.30f),
        style = Stroke(width = band * 1.6f),
    )
    drawRoundRect(
        brush =
            cache.frameBrush("frame_metal_sweep") {
                Brush.sweepGradient(
                    0.00f to Color(0xFF3EC8F0),
                    0.12f to Color(0xFF7FD8F0),
                    0.25f to Color(0xFFFF8A5E),
                    0.38f to Color(0xFFFFC24B),
                    0.50f to Color(0xFF8A5CF6),
                    0.62f to Color(0xFFB14BF4),
                    0.75f to Color(0xFFFFD9EC),
                    0.88f to Color(0xFFFFC24B),
                    1.00f to Color(0xFF3EC8F0),
                    center = frameCenter,
                )
            },
        topLeft = frameTopLeft,
        size = frameSize,
        cornerRadius = frameRadius,
        style = Stroke(width = band),
    )
    drawRoundRect(
        brush =
            cache.frameBrush("frame_metal_bevel") {
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.10f)),
                    startY = frameTopLeft.y,
                    endY = frameTopLeft.y + frameSize.height,
                )
            },
        topLeft = Offset(frameTopLeft.x + band * 0.28f, frameTopLeft.y + band * 0.28f),
        size = Size(frameSize.width - band * 0.56f, frameSize.height - band * 0.56f),
        cornerRadius = CornerRadius(frameRadius.x - band * 0.28f),
        style = Stroke(width = band * 0.16f),
    )
    drawRoundRect(
        color = Color(0xFF1A0E38).copy(alpha = 0.9f),
        topLeft = Offset(frameTopLeft.x + band * 0.62f, frameTopLeft.y + band * 0.62f),
        size = Size(frameSize.width - band * 1.24f, frameSize.height - band * 1.24f),
        cornerRadius = CornerRadius(frameRadius.x - band * 0.62f),
        style = Stroke(width = band * 0.14f),
    )
}

/** Layer 5+6 — inner bevel and the recessed field boundary. */
private fun DrawScope.drawFrameInnerBevel(
    slabRect: Rect,
    slabRadius: CornerRadius,
    cell: Float,
    cache: BoardDrawCache,
) {
    drawRoundRect(
        color = Color(0xFFC9AEFA).copy(alpha = 0.65f),
        topLeft = Offset(slabRect.left - cell * 0.015f, slabRect.top - cell * 0.015f),
        size = Size(slabRect.width + cell * 0.03f, slabRect.height + cell * 0.03f),
        cornerRadius = CornerRadius(slabRadius.x + cell * 0.015f),
        style = Stroke(width = cell * 0.035f),
    )
    drawRoundRect(
        brush =
            cache.frameBrush("frame_inner_bevel") {
                Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.15f)),
                    startY = slabRect.top,
                    endY = slabRect.top + slabRect.height,
                )
            },
        topLeft = Offset(slabRect.left + cell * 0.012f, slabRect.top + cell * 0.012f),
        size = Size(slabRect.width - cell * 0.024f, slabRect.height - cell * 0.024f),
        cornerRadius = CornerRadius(slabRadius.x - cell * 0.012f),
        style = Stroke(width = cell * 0.05f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.14f),
        topLeft = Offset(slabRect.left + cell * 0.045f, slabRect.top + cell * 0.045f),
        size = Size(slabRect.width - cell * 0.09f, slabRect.height - cell * 0.09f),
        cornerRadius = CornerRadius(slabRadius.x - cell * 0.045f),
        style = Stroke(width = cell * 0.018f),
    )
    drawRoundRect(
        color = Color(0xFF150C30),
        topLeft = Offset(slabRect.left + cell * 0.075f, slabRect.top + cell * 0.075f),
        size = Size(slabRect.width - cell * 0.15f, slabRect.height - cell * 0.15f),
        cornerRadius = CornerRadius(slabRadius.x - cell * 0.075f),
        style = Stroke(width = cell * 0.05f),
    )
}

/** Short reflective segments scattered along the metal band. */
private fun DrawScope.drawFrameHighlights(
    frameTopLeft: Offset,
    frameSize: Size,
    band: Float,
) {
    val segments =
        listOf(
            // Small capsules on the band — polished metal catching light.
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width * 0.16f,
                y = frameTopLeft.y,
                w = frameSize.width * 0.10f,
                h = band * 0.30f,
                color = Color.White.copy(alpha = 0.85f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width * 0.44f,
                y = frameTopLeft.y,
                w = frameSize.width * 0.08f,
                h = band * 0.26f,
                color = Color(0xFFFFE9A8).copy(alpha = 0.80f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width * 0.72f,
                y = frameTopLeft.y,
                w = frameSize.width * 0.09f,
                h = band * 0.26f,
                color = Color(0xFFFF9ED4).copy(alpha = 0.70f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width * 0.30f,
                y = frameTopLeft.y + frameSize.height - band * 0.30f,
                w = frameSize.width * 0.09f,
                h = band * 0.26f,
                color = Color(0xFFFFC24B).copy(alpha = 0.70f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width * 0.66f,
                y = frameTopLeft.y + frameSize.height - band * 0.30f,
                w = frameSize.width * 0.10f,
                h = band * 0.26f,
                color = Color(0xFFFF9ED4).copy(alpha = 0.60f),
            ),
            HighlightSegment(
                x = frameTopLeft.x,
                y = frameTopLeft.y + frameSize.height * 0.22f,
                w = band * 0.30f,
                h = frameSize.height * 0.08f,
                color = Color(0xFF9AD8F0).copy(alpha = 0.70f),
            ),
            HighlightSegment(
                x = frameTopLeft.x,
                y = frameTopLeft.y + frameSize.height * 0.62f,
                w = band * 0.30f,
                h = frameSize.height * 0.07f,
                color = Color(0xFFC9AEFA).copy(alpha = 0.60f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width - band * 0.30f,
                y = frameTopLeft.y + frameSize.height * 0.30f,
                w = band * 0.30f,
                h = frameSize.height * 0.08f,
                color = Color(0xFF9AD8F0).copy(alpha = 0.65f),
            ),
            HighlightSegment(
                x = frameTopLeft.x + frameSize.width - band * 0.30f,
                y = frameTopLeft.y + frameSize.height * 0.68f,
                w = band * 0.30f,
                h = frameSize.height * 0.07f,
                color = Color(0xFFFFC24B).copy(alpha = 0.55f),
            ),
        )
    segments.forEach { segment ->
        drawRoundRect(
            color = segment.color,
            topLeft = Offset(segment.x - segment.w / 2f, segment.y - segment.h / 2f),
            size = Size(segment.w, segment.h),
            cornerRadius = CornerRadius(kotlin.math.min(segment.w, segment.h) * 0.5f),
        )
    }
}

private data class HighlightSegment(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val color: Color,
)

/** Small metallic bars connecting a keystone jewel to the frame. */
private fun DrawScope.drawFrameExtension(
    center: Offset,
    band: Float,
    horizontal: Boolean,
    cache: BoardDrawCache,
) {
    val length = band * 2.6f
    val thickness = band * 0.42f
    val size =
        if (horizontal) {
            Size(length, thickness)
        } else {
            Size(thickness, length)
        }
    drawRoundRect(
        brush =
            cache.frameBrush("frame_extension") {
                Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFC77E12)))
            },
        topLeft = Offset(center.x - size.width / 2f, center.y - size.height / 2f),
        size = size,
        cornerRadius = CornerRadius(thickness * 0.5f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(center.x - size.width / 2f, center.y - size.height / 2f),
        size = Size(size.width, size.height * 0.45f),
        cornerRadius = CornerRadius(thickness * 0.5f),
    )
}

/** A jewel embedded into the frame: glow → gold frame → purple core. */
private fun DrawScope.drawFrameJewel(
    center: Offset,
    radius: Float,
    prominent: Boolean,
    key: String,
    cache: BoardDrawCache,
) {
    // Outer glow.
    drawCircle(
        brush =
            cache.frameBrush("$key-glow") {
                Brush.radialGradient(
                    listOf(
                        Color(0xFFFFC24B).copy(alpha = if (prominent) 0.50f else 0.35f),
                        Color.Transparent,
                    ),
                    center = center,
                )
            },
        radius = radius * (if (prominent) 2.6f else 2.1f),
        center = center,
    )
    rotate(degrees = 45f, pivot = center) {
        // Gold diamond frame.
        drawRoundRect(
            brush =
                cache.frameBrush("$key-gold") {
                    Brush.linearGradient(
                        listOf(Color(0xFFFFF3C4), Color(0xFFFFC24B), Color(0xFFC77E12)),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius),
                    )
                },
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            cornerRadius = CornerRadius(radius * 0.34f),
        )
        // Purple inner diamond.
        drawRoundRect(
            brush =
                cache.frameBrush("$key-core") {
                    Brush.linearGradient(
                        listOf(Color(0xFFC9AEFA), Color(0xFF7C3FC0), Color(0xFF4A2DB8)),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius),
                    )
                },
            topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.62f),
            size = Size(radius * 1.24f, radius * 1.24f),
            cornerRadius = CornerRadius(radius * 0.22f),
        )
        // Top facet highlight.
        drawRoundRect(
            brush =
                cache.frameBrush("$key-facet") {
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                        startY = center.y - radius,
                        endY = center.y,
                    )
                },
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius),
            cornerRadius = CornerRadius(radius * 0.34f),
        )
    }
    // Tiny white/pink highlight.
    drawCircle(Color.White.copy(alpha = 0.95f), radius * 0.16f, Offset(center.x - radius * 0.28f, center.y - radius * 0.32f))
    if (prominent) {
        drawCircle(Color(0xFFFF9ED4).copy(alpha = 0.8f), radius * 0.10f, Offset(center.x + radius * 0.26f, center.y + radius * 0.20f))
    }
}

/** Cyan top-left / pink bottom-right light catching the slab edges. */
private fun DrawScope.drawEdgeAccents(
    slabRect: Rect,
    slabRadius: CornerRadius,
    cache: BoardDrawCache,
) {
    // FX-72: reuse the clip path and gradient objects cached by drawWorld for
    // this exact slab geometry instead of allocating three per frame.
    clipPath(cache.clipPath) {
        drawRoundRect(
            brush =
                cache.frameBrush("edge_cyan") {
                    Brush.linearGradient(
                        listOf(frameAccentCyan.copy(alpha = 0.55f), Color.Transparent),
                        start = Offset(slabRect.left, slabRect.top),
                        end = Offset(slabRect.left + slabRect.width * 0.6f, slabRect.top + slabRect.height * 0.4f),
                    )
                },
            topLeft = slabRect.topLeft,
            size = slabRect.size,
            cornerRadius = slabRadius,
            style = Stroke(width = cellAccentWidth(slabRect)),
        )
        drawRoundRect(
            brush =
                cache.frameBrush("edge_pink") {
                    Brush.linearGradient(
                        listOf(Color.Transparent, frameAccentPink.copy(alpha = 0.45f)),
                        start = Offset(slabRect.left, slabRect.top),
                        end = Offset(slabRect.left + slabRect.width * 0.7f, slabRect.top + slabRect.height),
                    )
                },
            topLeft = slabRect.topLeft,
            size = slabRect.size,
            cornerRadius = slabRadius,
            style = Stroke(width = cellAccentWidth(slabRect) * 0.9f),
        )
    }
}

/** One polished diamond gem: glow, faceted body, dark seat and speculars. */
private fun DrawScope.drawGem(
    center: Offset,
    radius: Float,
    key: String,
    cache: BoardDrawCache,
) {
    // Glow.
    drawCircle(
        brush =
            cache.frameBrush("$key-glow") {
                Brush.radialGradient(
                    listOf(Color(0xFFFFC24B).copy(alpha = 0.30f), Color.Transparent),
                    center = center,
                )
            },
        radius = radius * 1.8f,
        center = center,
    )
    rotate(degrees = 45f, pivot = center) {
        // Dark seat.
        drawRoundRect(
            color = Color(0xFF2A1A08),
            topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
            size = Size(radius * 1.84f, radius * 1.84f),
            cornerRadius = CornerRadius(radius * 0.34f),
        )
        // Faceted body — light top-left falling into deep gold.
        drawRoundRect(
            brush =
                cache.frameBrush("$key-body") {
                    Brush.linearGradient(
                        listOf(Color(0xFFFFF3C4), Color(0xFFFFC24B), Color(0xFFC77E12)),
                        start = Offset(center.x - radius, center.y - radius),
                        end = Offset(center.x + radius, center.y + radius),
                    )
                },
            topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.8f),
            size = Size(radius * 1.6f, radius * 1.6f),
            cornerRadius = CornerRadius(radius * 0.3f),
        )
        // Top facet highlight.
        drawRoundRect(
            brush =
                cache.frameBrush("$key-facet") {
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.75f), Color.Transparent),
                        startY = center.y - radius * 0.8f,
                        endY = center.y,
                    )
                },
            topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.8f),
            size = Size(radius * 1.6f, radius * 0.8f),
            cornerRadius = CornerRadius(radius * 0.3f),
        )
    }
    // Speculars.
    drawCircle(Color.White.copy(alpha = 0.95f), radius * 0.18f, Offset(center.x - radius * 0.26f, center.y - radius * 0.3f))
    drawCircle(Color.White.copy(alpha = 0.5f), radius * 0.09f, Offset(center.x + radius * 0.22f, center.y + radius * 0.18f))
}

/** Hole fall / absorb / win ripple, all sharing one progress clock. */
private fun DrawScope.drawFx(
    effect: BoardFx,
    t: Float,
    cell: Float,
) {
    val center = Offset(effect.cell.x * cell + cell / 2, effect.cell.y * cell + cell / 2)
    val color = effect.color?.let { ballColor(it) } ?: Snow
    when (effect.kind) {
        FxKind.SHRINK_HOLE -> {
            // The piece shrinks away into the void (doc: "Hole Design").
            val scale = (1f - t).coerceAtLeast(0f)
            if (scale <= 0.01f) return
            drawCircle(
                brush =
                    Brush.radialGradient(
                        listOf(Color(0xFF9BA3CC), Color(0xFF39406A)),
                        center = center - Offset(0f, cell * 0.14f * t),
                        radius = cell * 0.34f * scale + 0.01f,
                    ),
                radius = cell * 0.33f * scale + 0.01f,
                center = center - Offset(0f, cell * 0.14f * t),
            )
        }

        FxKind.ABSORB -> {
            // Expanding ripple as the socket swallows its ball.
            drawCircle(
                color = color.copy(alpha = 0.55f * (1f - t)),
                radius = cell * (0.30f + 0.55f * t),
                center = center,
                style = Stroke(width = cell * 0.07f * (1f - t * 0.7f)),
            )
        }

        FxKind.WIN_RIPPLE -> {
            // Softer, wider celebration ripple on every matched socket.
            val ease = FastOutSlowInEasing.transform(t)
            drawCircle(
                color = color.copy(alpha = 0.40f * (1f - ease)),
                radius = cell * (0.32f + 0.85f * ease),
                center = center,
                style = Stroke(width = cell * 0.09f * (1f - ease * 0.8f)),
            )
        }

        FxKind.SPARKLE -> {
            // §22: golden sparks radiating from a perfectly matched socket.
            val index = effect.key.substringAfterLast('_').toIntOrNull() ?: 0
            val angle = (index * 60f) + t * 40f
            val distance = cell * (0.35f + 0.75f * FastOutSlowInEasing.transform(t))
            val dir =
                Offset(
                    kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(),
                    kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat(),
                )
            val pos = center + dir * distance
            drawCircle(
                color = Gold.copy(alpha = 0.9f * (1f - t)),
                radius = cell * 0.055f * (1f - t * 0.6f) + 0.01f,
                center = pos,
            )
            drawCircle(
                color = Gold.copy(alpha = 0.35f * (1f - t)),
                radius = cell * 0.11f * (1f - t * 0.5f) + 0.01f,
                center = pos,
            )
        }
    }
}

private fun DrawScope.drawTarget(
    target: Target,
    cell: Float,
    pulsePhase: Float,
    pulseGain: Float,
    highContrast: Boolean,
    cuePaths: Map<BallColor, Path>,
) {
    val center =
        Offset(
            target.position.column * cell + cell / 2,
            target.position.row * cell + cell / 2,
        )
    val color = ballColor(target.color)
    val haloPulse = (0.5f + 0.5f * pulsePhase) * pulseGain

    // Recessed socket under the ring sells depth.
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = cell * 0.34f,
        center = center,
    )
    // Wide neon bloom — two passes for the charged look.
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(color.copy(alpha = 0.40f * pulseGain), Color.Transparent),
                center = center,
            ),
        radius = cell * 0.72f,
        center = center,
    )
    // Pulsing halo.
    drawCircle(
        color = color.copy(alpha = if (highContrast) 0.30f else 0.20f * (0.6f + 0.4f * haloPulse)),
        radius = cell * (0.40f + 0.05f * haloPulse),
        center = center,
    )
    // Outer ring — soft pass then crisp pass (neon).
    drawCircle(
        color = color.copy(alpha = if (highContrast) 0.55f else 0.30f),
        radius = cell * 0.30f,
        center = center,
        style = Stroke(width = cell * 0.16f),
    )
    drawCircle(
        color = if (highContrast) color else color.lighten(1.25f),
        radius = cell * 0.30f,
        center = center,
        style = Stroke(width = cell * (if (highContrast) 0.11f else 0.07f)),
    )
    // Bright inner ring — reads as "ball lands here" at a glance.
    drawCircle(
        color = if (highContrast) color else color.lighten(1.2f).copy(alpha = 0.85f),
        radius = cell * 0.195f,
        center = center,
        style = Stroke(width = cell * 0.04f),
    )
    // Inner dot with a hot center.
    drawCircle(color = color.copy(alpha = if (highContrast) 1f else 0.85f), radius = cell * 0.12f, center = center)
    drawCircle(color = color.lighten(1.5f).copy(alpha = 0.9f), radius = cell * 0.05f, center = center)
    // FX-71: shape cue — the socket's family is readable without colour.
    drawColorCue(center, cell * 0.19f, target.color, cuePaths, highContrast)
}

private fun DrawScope.drawWallBlock(
    x: Float,
    y: Float,
    cell: Float,
    highContrast: Boolean,
    cache: BoardDrawCache,
) {
    val inset = cell * 0.045f
    val rectTopLeft = Offset(x + inset, y + inset)
    val rectSize = Size(cell - inset * 2, cell - inset * 2)
    val radius = CornerRadius(cell * 0.17f)
    // FX-72: one clip path per tile geometry, reused across animation frames.
    val tilePath =
        cache.cachedPath("wall_${x.toBits()}_${y.toBits()}_${cell.toBits()}") {
            Path().apply {
                addRoundRect(
                    RoundRect(
                        rectTopLeft.x,
                        rectTopLeft.y,
                        rectTopLeft.x + rectSize.width,
                        rectTopLeft.y + rectSize.height,
                        radius.x,
                        radius.y,
                    ),
                )
            }
        }

    // 1. Drop shadow — soft, offset down; lifts the tile off the slab.
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(rectTopLeft.x + cell * 0.015f, rectTopLeft.y + cell * 0.10f),
        size = rectSize,
        cornerRadius = radius,
    )

    // 2. Body — saturated violet with lavender light at the top.
    drawRoundRect(
        brush =
            cache.frameBrush("wall_body_${rectTopLeft.y.toBits()}_${rectSize.height.toBits()}") {
                Brush.verticalGradient(
                    listOf(Color(0xFF7C52E0), Color(0xFF5430B8), Color(0xFF2E1A66)),
                    startY = rectTopLeft.y,
                    endY = rectTopLeft.y + rectSize.height,
                )
            },
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )

    // 3. Bevels + gloss, clipped to the tile so the strips stay inside.
    clipPath(tilePath) {
        drawTileBevels(rectTopLeft, rectSize, cell, highContrast)
    }

    // 4. Rim — bright outer edge, then a darker seat where the tile meets
    // the slab.
    drawRoundRect(
        color = Color.White.copy(alpha = if (highContrast) 0.80f else 0.30f),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
        style = Stroke(width = cell * 0.018f),
    )
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.30f),
        topLeft = Offset(rectTopLeft.x - cell * 0.012f, rectTopLeft.y - cell * 0.012f),
        size = Size(rectSize.width + cell * 0.024f, rectSize.height + cell * 0.024f),
        cornerRadius = CornerRadius(radius.x + cell * 0.012f),
        style = Stroke(width = cell * 0.014f),
    )

    // 5. Specular glint.
    drawCircle(
        Color.White.copy(alpha = if (highContrast) 0.95f else 0.8f),
        radius = cell * 0.045f,
        center = Offset(rectTopLeft.x + rectSize.width * 0.24f, rectTopLeft.y + rectSize.height * 0.18f),
    )
    drawCircle(
        Color.White.copy(alpha = 0.35f),
        radius = cell * 0.08f,
        center = Offset(rectTopLeft.x + rectSize.width * 0.24f, rectTopLeft.y + rectSize.height * 0.18f),
    )
}

/** The four bevel strips plus the glossy window, all inside the tile. */
private fun DrawScope.drawTileBevels(
    rectTopLeft: Offset,
    rectSize: Size,
    cell: Float,
    highContrast: Boolean,
) {
    val l = rectTopLeft.x
    val t = rectTopLeft.y
    val w = rectSize.width
    val h = rectSize.height
    // Top bevel — bright.
    drawRect(
        brush =
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = if (highContrast) 0.46f else 0.16f), Color.Transparent),
                startY = t,
                endY = t + h * 0.24f,
            ),
        topLeft = Offset(l, t),
        size = Size(w, h * 0.45f),
    )
    // Left bevel — light.
    drawRect(
        brush =
            Brush.horizontalGradient(
                listOf(Color.White.copy(alpha = if (highContrast) 0.22f else 0.06f), Color.Transparent),
                startX = l,
                endX = l + w * 0.22f,
            ),
        topLeft = Offset(l, t),
        size = Size(w * 0.4f, h),
    )
    // Bottom bevel — dark.
    drawRect(
        brush =
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                startY = t + h * 0.50f,
                endY = t + h,
            ),
        topLeft = Offset(l, t + h * 0.5f),
        size = Size(w, h * 0.5f),
    )
    // Right bevel — dark.
    drawRect(
        brush =
            Brush.horizontalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.38f)),
                startX = l + w * 0.60f,
                endX = l + w,
            ),
        topLeft = Offset(l + w * 0.6f, t),
        size = Size(w * 0.4f, h),
    )
    // Glossy window — the soft rounded sheen across the upper face.
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = if (highContrast) 0.30f else 0.11f), Color.White.copy(alpha = 0.02f)),
                startY = t + h * 0.08f,
                endY = t + h * 0.32f,
            ),
        topLeft = Offset(l + w * 0.18f, t + h * 0.10f),
        size = Size(w * 0.64f, h * 0.22f),
        cornerRadius = CornerRadius(cell * 0.12f),
    )
}

private fun DrawScope.drawBall(
    cellPos: Offset,
    color: BallColor,
    cell: Float,
    appear: Float,
    highContrast: Boolean,
    squash: Float = 1f,
    cuePaths: Map<BallColor, Path> = emptyMap(),
) {
    val cx = cellPos.x * cell + cell / 2
    val cy = cellPos.y * cell + cell / 2
    val center = Offset(cx, cy)
    val radius = cell * 0.33f * (0.6f + 0.4f * appear) * squash
    val base = ballColor(color)

    // Contact shadow: squashes with the ball during anticipation.
    drawOval(
        color = Color.Black.copy(alpha = 0.30f * appear),
        topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.55f),
        size = Size(radius * 1.9f / squash, radius * 0.75f),
    )

    // Glowing energy ring on the floor beneath the orb — the signature
    // "charged piece" look.
    drawBallFloorGlow(cx, cy, radius, base, appear)

    // Glossy body.
    drawCircle(
        brush =
            Brush.radialGradient(
                0.0f to base.lighten(1.45f),
                0.45f to base,
                0.85f to base.darken(0.72f),
                1.0f to base.darken(0.5f),
                center = Offset(cx - radius * 0.35f, cy - radius * 0.4f),
                radius = radius * 1.6f,
            ),
        radius = radius,
        center = center,
    )
    if (highContrast) {
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = radius,
            center = center,
            style = Stroke(width = cell * 0.045f),
        )
    }
    // Bottom reflected light — the environment bouncing off the underside.
    drawArc(
        color = base.lighten(1.3f).copy(alpha = 0.35f * appear),
        startAngle = 35f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(cx - radius * 0.82f, cy - radius * 0.82f),
        size = Size(radius * 1.64f, radius * 1.64f),
        style = Stroke(width = radius * 0.14f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )
    // Specular highlight: the tiny reflection that sells the material.
    drawOval(
        color = Snow.copy(alpha = 0.75f * appear),
        topLeft = Offset(cx - radius * 0.52f, cy - radius * 0.58f),
        size = Size(radius * 0.52f, radius * 0.38f),
    )
    drawCircle(
        color = Snow.copy(alpha = 0.85f * appear),
        radius = radius * 0.13f,
        center = Offset(cx - radius * 0.34f, cy - radius * 0.40f),
    )
    // FX-71: colour-blind-safe identity marker.
    drawColorCue(center, radius * 0.52f, color, cuePaths, highContrast)
}

/** Floor energy ring + bloom halos — the orb lights its surroundings. */
private fun DrawScope.drawBallFloorGlow(
    cx: Float,
    cy: Float,
    radius: Float,
    base: Color,
    appear: Float,
) {
    val center = Offset(cx, cy)
    drawOval(
        color = base.copy(alpha = 0.55f * appear),
        topLeft = Offset(cx - radius * 1.15f, cy + radius * 0.72f),
        size = Size(radius * 2.3f, radius * 0.55f),
        style = Stroke(width = radius * 0.16f),
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(base.copy(alpha = 0.45f * appear), Color.Transparent),
                center = Offset(cx, cy + radius * 0.95f),
            ),
        radius = radius * 1.5f,
        center = Offset(cx, cy + radius * 0.95f),
    )
    // Bloom — two soft halos make the orb feel lit from within.
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(base.copy(alpha = 0.50f * appear), Color.Transparent),
                center = center,
            ),
        radius = radius * 1.7f,
        center = center,
    )
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(base.copy(alpha = 0.22f * appear), Color.Transparent),
                center = center,
            ),
        radius = radius * 2.3f,
        center = center,
    )
}

private val miloPupil = Color(0xFF141830)

/**
 * Milo — the signature TURN character (doc: "Character PRD 2").
 *
 * A small asymmetric soft-bodied blob with one large eye and a tiny ribbon
 * that responds to gravity. Same physics as the classic ball — this is a
 * renderer swap, nothing else.
 *
 * Personality (doc: "The character should look at things"):
 *   - the eye tracks the matching target ("that's where it wants to go")
 *   - looks along its motion while falling
 *   - occasional idle blink, offset per ball so a pair never syncs
 *   - happy closed eye resting on its target
 *   - squash on impact, stretch while falling (shared ballSquash param)
 *   - ribbon hangs with gravity and trails behind motion
 */
private fun DrawScope.drawMilo(
    cellPos: Offset,
    color: BallColor,
    cell: Float,
    appear: Float,
    highContrast: Boolean,
    squash: Float = 1f,
    look: Offset,
    onTarget: Boolean,
    blink: Boolean,
    ribbonDir: Offset,
    sway: Float,
) {
    val cx = cellPos.x * cell + cell / 2
    val cy = cellPos.y * cell + cell / 2
    val radius = cell * 0.33f * (0.6f + 0.4f * appear)
    val base = ballColor(color)

    // Contact shadow: squashes with the body during anticipation.
    drawOval(
        color = Color.Black.copy(alpha = 0.30f * appear),
        topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.55f),
        size = Size(radius * 1.9f / squash, radius * 0.75f),
    )

    // Ribbon: secondary physics — hangs with gravity, trails motion,
    // sways gently while idle (doc: "The scarf idea").
    val ribbonLen = radius * 1.05f
    val swayAngle = kotlin.math.sin(sway * 6.28318f.toDouble()).toFloat() * 0.18f
    val perp = Offset(-ribbonDir.y, ribbonDir.x)
    val rotated =
        Offset(
            ribbonDir.x + perp.x * swayAngle,
            ribbonDir.y + perp.y * swayAngle,
        )
    val ribbonBase = Offset(cx, cy - radius * 0.85f)
    val ribbonEnd = ribbonBase + rotated * ribbonLen
    val ribbonMid = ribbonBase + rotated * (ribbonLen * 0.55f) + perp * (radius * 0.18f * swayAngle * 3f)
    val ribbonPath =
        Path().apply {
            moveTo(ribbonBase.x, ribbonBase.y)
            quadraticBezierTo(ribbonMid.x, ribbonMid.y, ribbonEnd.x, ribbonEnd.y)
        }
    drawPath(
        path = ribbonPath,
        color = base.darken(0.72f),
        style =
            Stroke(
                width = radius * 0.16f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
    )
    drawPath(
        path = ribbonPath,
        brush =
            Brush.horizontalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.18f)),
                startX = ribbonBase.x,
                endX = ribbonEnd.x,
            ),
        style =
            Stroke(
                width = radius * 0.16f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
    )

    // Soft asymmetric body: a touch wider than tall, sitting low.
    val bodyTop = Offset(cx - radius * 1.06f, cy - radius * 0.94f * squash)
    val bodySize = Size(radius * 2.12f, radius * 1.94f * squash)
    drawOval(
        brush =
            Brush.radialGradient(
                *arrayOf(
                    0.0f to base.lighten(1.32f),
                    0.55f to base,
                    1.0f to base.darken(0.60f),
                ),
                center = Offset(cx - radius * 0.3f, cy - radius * 0.42f),
                radius = radius * 1.7f,
            ),
        topLeft = bodyTop,
        size = bodySize,
    )
    if (highContrast) {
        drawOval(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = bodyTop,
            size = bodySize,
            style = Stroke(width = cell * 0.045f),
        )
    }

    // The eye: one large, expressive (doc: "Why one eye?").
    val eyeCenter = Offset(cx + look.x * radius * 0.16f, cy - radius * 0.12f + look.y * radius * 0.16f)
    val eyeRadius = radius * 0.52f
    when {
        onTarget -> {
            // Happy closed eye — a tiny, quiet celebration.
            drawArc(
                color = miloPupil,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(eyeCenter.x - eyeRadius * 0.7f, eyeCenter.y - eyeRadius * 0.7f),
                size = Size(eyeRadius * 1.4f, eyeRadius * 1.4f),
                style = Stroke(width = radius * 0.09f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        }

        blink -> {
            // Idle blink: a soft closed lid.
            drawLine(
                color = miloPupil,
                start = Offset(eyeCenter.x - eyeRadius * 0.62f, eyeCenter.y),
                end = Offset(eyeCenter.x + eyeRadius * 0.62f, eyeCenter.y),
                strokeWidth = radius * 0.08f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }

        else -> {
            drawCircle(color = Snow, radius = eyeRadius, center = eyeCenter)
            val pupil = eyeCenter + look * (eyeRadius * 0.34f)
            drawCircle(color = miloPupil, radius = eyeRadius * 0.52f, center = pupil)
            drawCircle(
                color = Snow.copy(alpha = 0.9f),
                radius = eyeRadius * 0.14f,
                center = pupil - Offset(eyeRadius * 0.16f, eyeRadius * 0.18f),
            )
        }
    }

    // Specular highlight: sells the soft material.
    drawCircle(
        color = Snow.copy(alpha = 0.55f * appear),
        radius = radius * 0.14f,
        center = Offset(cx - radius * 0.42f, cy - radius * 0.52f),
    )
    drawCircle(
        color = Snow.copy(alpha = 0.18f * appear),
        radius = radius * 0.07f,
        center = Offset(cx - radius * 0.30f, cy - radius * 0.64f),
    )
}

private fun DrawScope.drawGravityHint(
    direction: Direction,
    cells: Int,
    wake: Float,
) {
    val cell = size.width / cells.coerceAtLeast(1)
    val center = Offset(size.width / 2, size.height / 2)
    val spacing = cell * 0.85f
    val alphas = listOf(0.30f, 0.20f, 0.11f)

    val dirVec =
        when (direction) {
            Direction.DOWN -> Offset(0f, 1f)
            Direction.UP -> Offset(0f, -1f)
            Direction.LEFT -> Offset(-1f, 0f)
            Direction.RIGHT -> Offset(1f, 0f)
        }

    for ((index, alpha) in alphas.withIndex()) {
        val dotCenter = center + dirVec * (spacing * (index + 1))
        drawCircle(
            color = Snow.copy(alpha = alpha),
            radius = cell * (0.10f - index * 0.02f),
            center = dotCenter,
        )
    }

    // Gravity wake: faint streaks sweeping outward in the gravity direction,
    // fading with the hint itself (doc: "The environment itself subtly moves
    // in the direction of gravity").
    if (wake > 0f && wake < 1f) {
        val lanes = listOf(-1.6f, -0.55f, 0.55f, 1.6f)
        val perpendicular = Offset(-dirVec.y, dirVec.x)
        for ((laneIndex, lane) in lanes.withIndex()) {
            val head = (wake + laneIndex * 0.13f) % 1f
            val tail = (head - 0.16f).coerceAtLeast(0f)
            val from =
                center +
                    perpendicular * (lane * cell * 0.55f) +
                    dirVec * (spacing * (0.6f + head * 2.2f))
            val to =
                center +
                    perpendicular * (lane * cell * 0.55f) +
                    dirVec * (spacing * (0.6f + tail * 2.2f))
            drawLine(
                color = Snow.copy(alpha = 0.16f * (1f - wake)),
                start = from,
                end = to,
                strokeWidth = cell * 0.035f,
            )
        }
    }
}

// `Direction.colors()` and WindColors live in PuzzleBoardDrawHelpers.kt.
