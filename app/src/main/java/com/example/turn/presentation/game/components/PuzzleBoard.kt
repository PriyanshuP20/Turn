package com.example.turn.presentation.game.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.turn.domain.model.Ball
import com.example.turn.domain.model.BallColor
import com.example.turn.domain.model.Board
import com.example.turn.domain.model.BoardRotation
import com.example.turn.domain.model.Direction
import com.example.turn.domain.model.GameObject
import com.example.turn.domain.model.Target
import com.example.turn.domain.model.TileType
import com.example.turn.ui.theme.BlueBall
import com.example.turn.ui.theme.BoardSurface
import com.example.turn.ui.theme.GameMotion
import com.example.turn.ui.theme.HoleVoid
import com.example.turn.ui.theme.LocalHighContrast
import com.example.turn.ui.theme.LocalReducedMotion
import com.example.turn.ui.theme.RedBall
import com.example.turn.ui.theme.Snow
import com.example.turn.ui.theme.motionMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val wallFill = Color(0xFF4B5274)
private val wallEdgeDark = Color.Black.copy(alpha = 0.22f)
private val cellFill = Color(0xFF2B3150)

fun ballColor(color: BallColor): Color = when (color) {
    BallColor.RED -> RedBall
    BallColor.BLUE -> BlueBall
}

/**
 * The hero element: a physical floating world that rotates.
 *
 * Visual behaviour (design spec):
 *  - rounded slab with ambient shadow, top-light bevel and soft cell insets;
 *  - walls read as stone blocks of the world, not pasted rectangles;
 *  - glossy balls with specular highlight and contact shadow;
 *  - targets pulse gently and match their ball colour;
 *  - holes look like deep voids;
 *  - rotation plays anticipation-squash -> eased 90° turn -> settle;
 *  - after each turn a brief gravity flow hint appears (screen-relative);
 *  - balls animate from their previous to their settled position.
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
) {
    val reducedMotion = LocalReducedMotion.current
    val highContrast = LocalHighContrast.current
    val angle = remember { Animatable(rotation.degrees.toFloat()) }
    val squash = remember { Animatable(1f) }
    var angleInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(rotation) {
        if (!angleInitialized) {
            angleInitialized = true
            angle.snapTo(rotation.degrees.toFloat())
            return@LaunchedEffect
        }
        // Continuous angle so 270° -> 0° spins forward through 360°.
        val spin = launch {
            val delta = shortestAngleDelta(angle.value, rotation.degrees.toFloat())
            angle.animateTo(
                angle.value + delta,
                tween(durationMillis = motionMillis(GameMotion.BOARD_ROTATION_MS, reducedMotion), easing = FastOutSlowInEasing),
            )
        }
        squash.animateTo(0.97f, tween(durationMillis = motionMillis(GameMotion.ANTICIPATION_MS, reducedMotion)))
        squash.animateTo(1f, tween(durationMillis = motionMillis(GameMotion.BOARD_ROTATION_MS / 2, reducedMotion)))
        spin.join()
    }

    // Screen-relative gravity flow hint, shown right after each turn.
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
        hintAlpha.animateTo(0.45f, tween(durationMillis = 120))
        hintAlpha.animateTo(0f, tween(durationMillis = GameMotion.GRAVITY_HINT_MS - 120))
    }

    val pulse = rememberInfiniteTransition(label = "targetPulse")
    val pulsePhase by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = motionMillis(GameMotion.TARGET_PULSE_MS * 2, reducedMotion)),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulsePhase",
    )

    // Ball travel animation between engine states.
    var startPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var endPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var travelProgress by remember { mutableFloatStateOf(1f) }
    var appearProgress by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(objects) {
        val newEnds = objects.associate { obj ->
            obj.id to Offset(obj.position.column.toFloat(), obj.position.row.toFloat())
        }
        if (endPositions.isEmpty()) {
            // Fresh board: snap into place, then let the pieces pop in.
            startPositions = newEnds
            endPositions = newEnds
            travelProgress = 1f
            appearProgress = if (reducedMotion) 1f else 0f
            androidx.compose.animation.core.animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = motionMillis(GameMotion.SCREEN_TRANSITION_MS, reducedMotion)),
            ) { value, _ -> appearProgress = value }
            return@LaunchedEffect
        }
        startPositions = endPositions
        endPositions = newEnds
        val maxDistance = endPositions.keys.maxOfOrNull { id ->
            val s = startPositions[id] ?: endPositions.getValue(id)
            val e = endPositions.getValue(id)
            maxOf(kotlin.math.abs(s.x - e.x), kotlin.math.abs(s.y - e.y))
        } ?: 1f
        val duration = if (reducedMotion) {
            1
        } else {
            (GameMotion.BALL_MOVE_MS * maxDistance)
                .toInt()
                .coerceIn(GameMotion.BALL_MOVE_MS, GameMotion.MAX_BALL_TRAVEL_MS)
        }
        travelProgress = 0f
        androidx.compose.animation.core.animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
        ) { value, _ ->
            travelProgress = value
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(board.columns.toFloat() / board.rows.toFloat())
                .graphicsLayer {
                    rotationZ = angle.value
                    scaleX = squash.value
                    scaleY = squash.value
                    cameraDistance = 12f * density
                },
        ) {
            drawWorld(
                board = board,
                targets = targets,
                balls = objects.filterIsInstance<Ball>(),
                ballStarts = startPositions,
                ballEnds = endPositions,
                travel = travelProgress,
                appear = appearProgress,
                pulsePhase = pulsePhase,
                highlightBallId = highlightBallId,
                highContrast = highContrast,
                wallsHidden = wallsHidden && rotation == BoardRotation.DEG_0,
                contentsHidden = contentsHidden,
                fog = fog,
            )
        }

        // Gravity flow hint lives outside the rotated layer: gravity is
        // screen-relative, the world is what turns.
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = hintAlpha.value },
        ) {
            drawGravityHint(hintDirection, board.columns.coerceAtLeast(board.rows))
        }
    }
}

private fun shortestAngleDelta(from: Float, to: Float): Float {
    val raw = (to - from) % 360f
    return when {
        raw > 180f -> raw - 360f
        raw < -180f -> raw + 360f
        else -> raw
    }
}

private fun DrawScope.drawWorld(
    board: Board,
    targets: List<Target>,
    balls: List<Ball>,
    ballStarts: Map<String, Offset>,
    ballEnds: Map<String, Offset>,
    travel: Float,
    appear: Float,
    pulsePhase: Float,
    highlightBallId: String?,
    highContrast: Boolean,
    wallsHidden: Boolean,
    contentsHidden: Boolean,
    fog: Boolean,
) {
    val cell = size.width / board.columns.coerceAtLeast(1)
    val slabRadius = CornerRadius(size.width * 0.09f)
    val slabRect = Rect(offset = Offset.Zero, size = Size(size.width, size.height))

    // Ambient shadow beneath the slab.
    drawIntoCanvas { canvas ->
        val paint = Paint().asFrameworkPaint().apply {
            isAntiAlias = true
            color = Color.Black.copy(alpha = 0.45f).toArgb()
            maskFilter = android.graphics.BlurMaskFilter(
                cell * 0.45f,
                android.graphics.BlurMaskFilter.Blur.NORMAL,
            )
        }
        canvas.nativeCanvas.drawRoundRect(
            slabRect.left + cell * 0.25f,
            slabRect.top + cell * 0.7f,
            slabRect.right + cell * 0.25f,
            slabRect.bottom + cell * 0.7f,
            slabRadius.x,
            slabRadius.y,
            paint,
        )
    }

    // Slab surface.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(BoardSurface, Color(0xFF20253F)),
        ),
        topLeft = slabRect.topLeft,
        size = slabRect.size,
        cornerRadius = slabRadius,
    )

    val clip = Path().apply {
        addRoundRect(RoundRect(slabRect, slabRadius))
    }
    clipPath(clip) {
        // Inner top-light bevel.
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.35f,
            ),
            topLeft = Offset(cell * 0.10f, cell * 0.10f),
            size = Size(size.width - cell * 0.20f, size.height - cell * 0.20f),
            cornerRadius = slabRadius,
        )

        // Soft cell insets for open floor.
        for (tile in board.tiles) {
            if (tile.type != TileType.EMPTY) continue
            val inset = cell * 0.14f
            drawRoundRect(
                color = cellFill.copy(alpha = 0.55f),
                topLeft = Offset(
                    tile.position.column * cell + inset,
                    tile.position.row * cell + inset,
                ),
                size = Size(cell - inset * 2, cell - inset * 2),
                cornerRadius = CornerRadius(cell * 0.18f),
            )
        }

        // Holes: deep voids (hidden in memory mode until revealed).
        if (!contentsHidden) {
            for (tile in board.tiles) {
                if (tile.type != TileType.HOLE) continue
                drawHole(tile.position.column * cell, tile.position.row * cell, cell)
            }
        }

        // Targets under balls.
        if (!contentsHidden) {
            for (target in targets) {
                drawTarget(target, cell, pulsePhase, highContrast)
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
        for (tile in board.tiles) {
            if (tile.type != TileType.WALL) continue
            drawWallBlock(tile.position.column * cell, tile.position.row * cell, cell, highContrast)
        }
        if (wallAlpha < 1f) {
            drawIntoCanvas { it.restore() }
        }

        if (!contentsHidden) {
            // Hint highlight: pulsing ring under the relevant ball.
            if (highlightBallId != null) {
                val end = ballEnds[highlightBallId]
                if (end != null) {
                    val haloPulse = 0.5f + 0.5f * pulsePhase
                    drawCircle(
                        color = Snow.copy(alpha = 0.35f + 0.25f * haloPulse),
                        radius = cell * (0.42f + 0.04f * haloPulse),
                        center = Offset(
                            end.x * cell + cell / 2,
                            end.y * cell + cell / 2,
                        ),
                        style = Stroke(width = cell * 0.06f),
                    )
                }
            }

            // Balls last: they are the brightest interactive elements.
            val eased = FastOutSlowInEasing.transform(travel)
            for (ball in balls) {
                val end = ballEnds[ball.id]
                    ?: Offset(ball.position.column.toFloat(), ball.position.row.toFloat())
                val start = ballStarts[ball.id] ?: end
                val pos = Offset(
                    start.x + (end.x - start.x) * eased,
                    start.y + (end.y - start.y) * eased,
                )
                drawBall(pos, ball.color, cell, appear, highContrast)
            }
        }

        // Fog of war (doc: "Fog of War"): dim the world except around balls.
        if (fog) {
            drawIntoCanvas { canvas ->
                val fogPaint = Paint().asFrameworkPaint().apply {
                    color = android.graphics.Color.argb(215, 11, 15, 30)
                }
                canvas.nativeCanvas.drawRect(
                    0f, 0f, size.width, size.height,
                    fogPaint,
                )
                val clear = Paint().asFrameworkPaint().apply {
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
                }
                val cellW = size.width / board.columns.coerceAtLeast(1)
                val cellH = size.height / board.rows.coerceAtLeast(1)
                balls.forEach { ball ->
                    val end = ballEnds[ball.id]
                        ?: Offset(ball.position.column.toFloat(), ball.position.row.toFloat())
                    canvas.nativeCanvas.drawCircle(
                        end.x * cellW + cellW / 2,
                        end.y * cellH + cellH / 2,
                        cellW * 1.9f,
                        clear,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHole(x: Float, y: Float, cell: Float) {
    val center = Offset(x + cell / 2, y + cell / 2)
    val radius = cell * 0.42f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(HoleVoid, Color(0xFF12162B)),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
    // Rim shadow sells the depth.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

private fun DrawScope.drawTarget(target: Target, cell: Float, pulsePhase: Float, highContrast: Boolean) {
    val center = Offset(
        target.position.column * cell + cell / 2,
        target.position.row * cell + cell / 2,
    )
    val color = ballColor(target.color)
    val haloPulse = 0.5f + 0.5f * pulsePhase

    // Pulsing halo.
    drawCircle(
        color = color.copy(alpha = if (highContrast) 0.30f else 0.16f * (0.6f + 0.4f * haloPulse)),
        radius = cell * (0.40f + 0.05f * haloPulse),
        center = center,
    )
    // Outer ring.
    drawCircle(
        color = color.copy(alpha = if (highContrast) 1f else 0.9f),
        radius = cell * 0.30f,
        center = center,
        style = Stroke(width = cell * (if (highContrast) 0.11f else 0.075f)),
    )
    // Inner dot.
    drawCircle(
        color = color.copy(alpha = if (highContrast) 1f else 0.75f),
        radius = cell * 0.13f,
        center = center,
    )
}

private fun DrawScope.drawWallBlock(x: Float, y: Float, cell: Float, highContrast: Boolean) {
    val inset = cell * 0.05f
    val rectTopLeft = Offset(x + inset, y + inset)
    val rectSize = Size(cell - inset * 2, cell - inset * 2)
    val radius = CornerRadius(cell * 0.22f)

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(wallFill, wallFill.darken(0.82f)),
        ),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )
    if (highContrast) {
        // Crisp outline so walls read clearly against the slab.
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = radius,
            style = Stroke(width = cell * 0.045f),
        )
    }
    // Top bevel light.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (highContrast) 0.26f else 0.10f),
                Color.Transparent,
            ),
            startY = rectTopLeft.y,
            endY = rectTopLeft.y + rectSize.height * 0.55f,
        ),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )
    // Bottom shade.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, wallEdgeDark),
            startY = rectTopLeft.y + rectSize.height * 0.5f,
            endY = rectTopLeft.y + rectSize.height,
        ),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )
}

private fun DrawScope.drawBall(cellPos: Offset, color: BallColor, cell: Float, appear: Float, highContrast: Boolean) {
    val cx = cellPos.x * cell + cell / 2
    val cy = cellPos.y * cell + cell / 2
    val center = Offset(cx, cy)
    val radius = cell * 0.33f * (0.6f + 0.4f * appear)
    val base = ballColor(color)

    // Contact shadow.
    drawOval(
        color = Color.Black.copy(alpha = 0.30f * appear),
        topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.55f),
        size = Size(radius * 1.9f, radius * 0.75f),
    )

    // Glossy body.
    drawCircle(
        brush = Brush.radialGradient(
            *arrayOf(
                0.0f to base.lighten(1.35f),
                0.55f to base,
                1.0f to base.darken(0.62f),
            ),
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
    // Specular highlight.
    drawCircle(
        color = Snow.copy(alpha = 0.65f * appear),
        radius = radius * 0.22f,
        center = Offset(cx - radius * 0.38f, cy - radius * 0.42f),
    )
}

private fun DrawScope.drawGravityHint(direction: Direction, cells: Int) {
    val cell = size.width / cells.coerceAtLeast(1)
    val center = Offset(size.width / 2, size.height / 2)
    val spacing = cell * 0.85f
    val alphas = listOf(0.30f, 0.20f, 0.11f)

    val dirVec = when (direction) {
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
}

private fun Color.lighten(factor: Float): Color = Color(
    red = (red * factor).coerceAtMost(1f),
    green = (green * factor).coerceAtMost(1f),
    blue = (blue * factor).coerceAtMost(1f),
    alpha = alpha,
)

private fun Color.darken(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)
