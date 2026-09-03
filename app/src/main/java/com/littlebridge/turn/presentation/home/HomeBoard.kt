package com.littlebridge.turn.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.delay

// ═══════════════════════════════════════════════════════════════════
// HOME BOARD — diegetic rotation showcase
// ═══════════════════════════════════════════════════════════════════
//
// A self-contained composable that renders a small puzzle board that
// matches the in-game board's visual style: deep indigo slab, beveled
// violet walls, glossy balls with floor energy glow.
//
// The board auto-rotates 90° clockwise on a loop; after each rotation
// settles, balls animate to their new gravity-resting positions using
// a real gravity simulation.

private const val GRID = 5

// In-game board colors (from PuzzleBoard.kt)
private val SLAB_TOP = Color(0xFF332A5E)
private val SLAB_BOTTOM = Color(0xFF1B1440)
private val SIDE_DEPTH = Color(0xFF161A2E)

// Wall positions (row, col) — an asymmetric inner chamber
private val WALLS =
    setOf(
        0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
        1 to 0, 1 to 4,
        2 to 0, 2 to 2, 2 to 4,
        3 to 0, 3 to 4,
        4 to 0, 4 to 1, 4 to 2, 4 to 3, 4 to 4,
    )

// Ball specs — using in-game ball colors (red + blue)
private val BALL_STARTS =
    listOf(
        BallSpec(1 to 1, Color(0xFFE04040), Color(0xFFC02020), Color(0xFFFF8080)),
        BallSpec(1 to 3, Color(0xFF4080E0), Color(0xFF2060C0), Color(0xFF80B0FF)),
    )

private data class BallSpec(
    val start: Pair<Int, Int>,
    val deep: Color,
    val mid: Color,
    val highlight: Color,
)

/**
 * The hero board on the home screen — matches the in-game board's
 * deep indigo slab, beveled violet walls, and glossy energy-ring balls.
 */
@Composable
fun HomeBoard(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val angle = remember { Animatable(0f) }
    val settle = remember { Animatable(0f) }
    val interaction = rememberPressInteraction()
    val pressed by interaction.collectIsPressedAsState()

    val rotationStep = remember { androidx.compose.runtime.mutableIntStateOf(0) }

    val ballPositions =
        remember(rotationStep.intValue) {
            computeSettledPositions(rotationStep.intValue)
        }

    LaunchedEffect(Unit) {
        if (reducedMotion) return@LaunchedEffect
        var turns = 0
        while (true) {
            delay(2800)
            turns++
            settle.snapTo(1f)
            angle.animateTo(
                turns * 90f,
                tween(900, easing = FastOutSlowInEasing),
            )
            rotationStep.intValue = turns % 4
            settle.snapTo(0f)
            settle.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier =
            modifier
                .size(size)
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            shadowElevation = if (pressed) 6.dp else 12.dp,
            modifier =
                Modifier
                    .fillMaxWidth(0.72f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        rotationZ = angle.value
                        cameraDistance = 14f * density
                    },
        ) {
            Canvas(modifier = Modifier.fillMaxWidth()) {
                drawHomeBoard(
                    ballPositions = ballPositions,
                    settleProgress = settle.value,
                )
            }
        }
    }
}

// ── Gravity simulation ─────────────────────────────────────────────

private fun computeSettledPositions(rotationStep: Int): List<Pair<Int, Int>> {
    val gravity =
        when (rotationStep) {
            0 -> Direction.DOWN
            1 -> Direction.LEFT
            2 -> Direction.UP
            else -> Direction.RIGHT
        }
    val occupied = WALLS.toMutableSet()
    val results = mutableListOf<Pair<Int, Int>>()
    for (spec in BALL_STARTS) {
        val settled = slideToRest(spec.start, gravity, occupied)
        occupied.add(settled)
        results.add(settled)
    }
    return results
}

private enum class Direction(val dRow: Int, val dCol: Int) {
    DOWN(1, 0),
    LEFT(0, -1),
    UP(-1, 0),
    RIGHT(0, 1),
}

private fun slideToRest(
    start: Pair<Int, Int>,
    dir: Direction,
    occupied: Set<Pair<Int, Int>>,
): Pair<Int, Int> {
    var row = start.first
    var col = start.second
    while (true) {
        val nextRow = row + dir.dRow
        val nextCol = col + dir.dCol
        if (nextRow < 0 || nextRow >= GRID || nextCol < 0 || nextCol >= GRID) break
        if (nextRow to nextCol in occupied) break
        row = nextRow
        col = nextCol
    }
    return row to col
}

// ── Drawing — matches in-game PuzzleBoard style ────────────────────

private fun DrawScope.drawHomeBoard(
    ballPositions: List<Pair<Int, Int>>,
    settleProgress: Float,
) {
    val boardSize = size.width
    val frameInset = boardSize * 0.04f
    val fieldSize = boardSize - frameInset * 2
    val cell = fieldSize / GRID
    val faceOrigin = frameInset
    val slabRadius = CornerRadius(fieldSize * 0.09f)

    // ── Slab surface — deep indigo with violet cast (matches in-game) ──
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(SLAB_TOP, SLAB_BOTTOM),
            ),
        topLeft = Offset(frameInset, frameInset),
        size = Size(fieldSize, fieldSize),
        cornerRadius = slabRadius,
    )

    // Atmospheric violet bloom from center
    drawRoundRect(
        brush =
            Brush.radialGradient(
                listOf(Color(0xFF8A5CF6).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(frameInset + fieldSize / 2, frameInset + fieldSize / 2),
                radius = fieldSize * 0.7f,
            ),
        topLeft = Offset(frameInset, frameInset),
        size = Size(fieldSize, fieldSize),
        cornerRadius = slabRadius,
    )

    // Vignette
    drawRoundRect(
        brush =
            Brush.radialGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)),
                center = Offset(frameInset + fieldSize / 2, frameInset + fieldSize / 2),
                radius = fieldSize * 0.75f,
            ),
        topLeft = Offset(frameInset, frameInset),
        size = Size(fieldSize, fieldSize),
        cornerRadius = slabRadius,
    )

    // Top-light bevel
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                startY = frameInset,
                endY = frameInset + fieldSize * 0.4f,
            ),
        topLeft = Offset(frameInset, frameInset),
        size = Size(fieldSize, fieldSize),
        cornerRadius = slabRadius,
    )

    // Edge highlight
    drawRoundRect(
        color = Color.White.copy(alpha = 0.12f),
        topLeft = Offset(frameInset, frameInset),
        size = Size(fieldSize, fieldSize),
        cornerRadius = slabRadius,
        style = Stroke(width = cell * 0.035f),
    )

    // Subtle grid lines
    for (i in 1 until GRID) {
        val pos = faceOrigin + cell * i
        drawLine(
            color = Color.White.copy(alpha = 0.04f),
            start = Offset(pos, faceOrigin + cell * 0.15f),
            end = Offset(pos, faceOrigin + fieldSize - cell * 0.15f),
            strokeWidth = boardSize * 0.005f,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.04f),
            start = Offset(faceOrigin + cell * 0.15f, pos),
            end = Offset(faceOrigin + fieldSize - cell * 0.15f, pos),
            strokeWidth = boardSize * 0.005f,
        )
    }

    // ── Walls — beveled violet blocks (matches in-game drawWallBlock) ──
    for ((row, col) in WALLS) {
        val x = faceOrigin + cell * col
        val y = faceOrigin + cell * row
        drawHomeWall(x, y, cell)
    }

    // ── Balls — glossy with floor energy glow (matches in-game drawBall) ──
    val ballR = cell * 0.33f
    for ((index, spec) in BALL_STARTS.withIndex()) {
        val start = spec.start
        val end = ballPositions.getOrElse(index) { start }
        val t = settleProgress
        val eased = easeOutBack(t)
        val row = start.first + (end.first - start.first) * eased
        val col = start.second + (end.second - start.second) * eased
        val cx = faceOrigin + cell * (col + 0.5f)
        val cy = faceOrigin + cell * (row + 0.5f)
        drawHomeBall(Offset(cx, cy), ballR, spec.highlight, spec.mid, spec.deep)
    }
}

/** Wall block — matches in-game: drop shadow, violet gradient body, bevel, rim. */
private fun DrawScope.drawHomeWall(
    x: Float,
    y: Float,
    cell: Float,
) {
    val inset = cell * 0.045f
    val rectTopLeft = Offset(x + inset, y + inset)
    val rectSize = Size(cell - inset * 2, cell - inset * 2)
    val radius = CornerRadius(cell * 0.17f)

    // Drop shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(rectTopLeft.x + cell * 0.015f, rectTopLeft.y + cell * 0.10f),
        size = rectSize,
        cornerRadius = radius,
    )

    // Body — saturated violet with lavender light at top
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                listOf(Color(0xFF7C52E0), Color(0xFF5430B8), Color(0xFF2E1A66)),
                startY = rectTopLeft.y,
                endY = rectTopLeft.y + rectSize.height,
            ),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )

    // Top bevel highlight
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                startY = rectTopLeft.y,
                endY = rectTopLeft.y + rectSize.height * 0.35f,
            ),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
    )

    // Rim — bright outer edge
    drawRoundRect(
        color = Color.White.copy(alpha = 0.30f),
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = radius,
        style = Stroke(width = cell * 0.018f),
    )
}

/** Glossy ball with radial gradient, floor glow, and specular highlight — matches in-game. */
private fun DrawScope.drawHomeBall(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    deep: Color,
) {
    val cx = center.x
    val cy = center.y

    // Contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.30f),
        topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.55f),
        size = Size(radius * 1.9f, radius * 0.75f),
    )

    // Floor energy glow ring
    drawCircle(
        color = mid.copy(alpha = 0.15f),
        radius = radius * 1.4f,
        center = center,
    )
    drawCircle(
        color = mid.copy(alpha = 0.08f),
        radius = radius * 1.8f,
        center = center,
    )

    // Glossy body — radial gradient
    drawCircle(
        brush =
            Brush.radialGradient(
                0.0f to highlight,
                0.45f to mid,
                0.85f to deep,
                1.0f to deep.darken(0.7f),
                center = Offset(cx - radius * 0.35f, cy - radius * 0.4f),
                radius = radius * 1.6f,
            ),
        radius = radius,
        center = center,
    )

    // Bottom reflected light arc
    drawArc(
        color = highlight.copy(alpha = 0.35f),
        startAngle = 35f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(cx - radius * 0.82f, cy - radius * 0.82f),
        size = Size(radius * 1.64f, radius * 1.64f),
        style = Stroke(width = radius * 0.14f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
    )

    // Specular highlight
    drawOval(
        color = Snow.copy(alpha = 0.75f),
        topLeft = Offset(cx - radius * 0.52f, cy - radius * 0.58f),
        size = Size(radius * 0.52f, radius * 0.38f),
    )
    drawCircle(
        color = Snow.copy(alpha = 0.85f),
        radius = radius * 0.13f,
        center = Offset(cx - radius * 0.34f, cy - radius * 0.40f),
    )
}

private fun Color.darken(factor: Float): Color =
    Color(
        red = red * factor,
        green = green * factor,
        blue = blue * factor,
        alpha = alpha,
    )

/** Ease-out with a subtle overshoot — feels physical for a ball settling. */
private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (t - 1f).let { it * it * it } + c1 * (t - 1f).let { it * it }
}
