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
// HOME BOARD — diegetic rotation showcase (task 6.6 refined)
// ═══════════════════════════════════════════════════════════════════
//
// A self-contained composable that renders a small puzzle board with
// only walls and balls.  The board auto-rotates 90° clockwise on a
// loop; after each rotation settles, balls animate to their new
// gravity-resting positions using a real gravity simulation — not
// hardcoded start/end points.
//
// The simulation works on a 5×5 grid:
//   • Walls form an inner chamber (see WALLS set below).
//   • Two balls (violet + mint) start at the top of the chamber.
//   • After each 90° CW rotation, gravity direction changes relative
//     to the board.  Balls fall as far as they can until they hit a
//     wall or the board edge, stacking on top of each other if needed.
//   • Ball positions are interpolated smoothly with an spring-like
//     easing curve so the settle feels physical.

private const val GRID = 5

// Wall positions (row, col) — an asymmetric inner chamber so each
// rotation produces a visibly different settle pattern.
private val WALLS =
    setOf(
        0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
        1 to 0, 1 to 4,
        2 to 0, 2 to 2, 2 to 4,
        3 to 0, 3 to 4,
        4 to 0, 4 to 1, 4 to 2, 4 to 3, 4 to 4,
    )

// Ball starting positions (row, col) — both in open cells.
private val BALL_STARTS =
    listOf(
        BallSpec(1 to 1, Color(0xFF58C878), Color(0xFF2E9E63), Color(0xFFBFF5C0)),
        BallSpec(1 to 3, Color(0xFF9B6BD8), Color(0xFF6C3FA8), Color(0xFFE2CCF8)),
    )

private data class BallSpec(
    val start: Pair<Int, Int>,
    val mid: Color,
    val deep: Color,
    val highlight: Color,
)

/**
 * The hero board on the home screen — walls + balls only, with
 * automatic rotation and real gravity settling.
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

    // Track the current rotation step (0=down, 1=left, 2=up, 3=right).
    // Each auto-rotation increments this, and gravity direction follows.
    val rotationStep = remember { androidx.compose.runtime.mutableIntStateOf(0) }

    // Compute ball positions for the current gravity direction.
    // Positions are recomposed when rotationStep changes.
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
            // Phase 1: rotate the board 90° CW.
            settle.snapTo(1f) // balls are settled from previous turn
            angle.animateTo(
                turns * 90f,
                tween(900, easing = FastOutSlowInEasing),
            )
            // Phase 2: update gravity direction and animate balls
            // from their old positions to the new settled positions.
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

/**
 * Given a rotation step (0-3), compute where each ball settles under
 * gravity.  Rotation step maps to gravity direction:
 *   0 → DOWN  (row increases)
 *   1 → LEFT  (col decreases)
 *   2 → UP    (row decreases)
 *   3 → RIGHT (col increases)
 *
 * Balls are processed in order; earlier balls block later ones
 * (stacking).  This mirrors the real PhysicsEngine behaviour.
 */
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

// ── Drawing ────────────────────────────────────────────────────────

private fun DrawScope.drawHomeBoard(
    ballPositions: List<Pair<Int, Int>>,
    settleProgress: Float,
) {
    // Pink storybook frame around a deep purple face (reference art).
    val frameInset = size.width * 0.055f
    val faceSize = size.width - frameInset * 2
    val cell = faceSize / GRID
    val faceOrigin = frameInset

    // Frame — coral-pink with a deeper bottom edge for gentle depth.
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color(0xFFF2808F), Color(0xFFD95A78)),
            ),
        cornerRadius = CornerRadius(size.width * 0.16f),
    )

    // Board face — deep purple.
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                colors = listOf(Color(0xFF402854), Color(0xFF2A1838)),
            ),
        topLeft = Offset(faceOrigin, faceOrigin),
        size = Size(faceSize, faceSize),
        cornerRadius = CornerRadius(size.width * 0.075f),
    )

    // Subtle grid lines inside the face.
    for (i in 1 until GRID) {
        val pos = faceOrigin + cell * i
        drawLine(
            color = Color.White.copy(alpha = 0.05f),
            start = Offset(pos, faceOrigin + cell * 0.15f),
            end = Offset(pos, faceOrigin + faceSize - cell * 0.5f),
            strokeWidth = size.width * 0.006f,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.05f),
            start = Offset(faceOrigin + cell * 0.5f, pos),
            end = Offset(faceOrigin + faceSize - cell * 0.5f, pos),
            strokeWidth = size.width * 0.008f,
        )
    }

    // Walls — rounded purple squares with a soft top light.
    for ((row, col) in WALLS) {
        val x = faceOrigin + cell * col
        val y = faceOrigin + cell * row
        val inset = cell * 0.07f
        drawRoundRect(
            brush =
                Brush.verticalGradient(
                    colors =
                        listOf(
                            Color(0xFF8A57A5),
                            Color(0xFF6B3F88),
                        ),
                    startY = y + inset,
                    endY = y + cell - inset,
                ),
            topLeft = Offset(x + inset, y + inset),
            size = Size(cell - inset * 2, cell - inset * 2),
            cornerRadius = CornerRadius(cell * 0.16f),
        )
        // Top highlight — a quiet bevel, not a gloss.
        drawRoundRect(
            color = Color.White.copy(alpha = 0.10f),
            topLeft = Offset(x + inset, y + inset),
            size = Size(cell - inset * 2, cell * 0.26f),
            cornerRadius = CornerRadius(cell * 0.12f),
        )
    }

    // Balls — interpolate from their start position to the settled
    // position using settleProgress (0 → 1).
    val ballR = cell * 0.32f
    for ((index, spec) in BALL_STARTS.withIndex()) {
        val start = spec.start
        val end = ballPositions.getOrElse(index) { start }
        val t = settleProgress
        // Ease the interpolation with a slight overshoot feel.
        val eased = easeOutBack(t)
        val row = start.first + (end.first - start.first) * eased
        val col = start.second + (end.second - start.second) * eased
        val center = Offset(faceOrigin + cell * (col + 0.5f), faceOrigin + cell * (row + 0.5f))
        drawGlossyBall(center, ballR, spec.highlight, spec.mid, spec.deep)
    }
}

/** Glossy ball with radial gradient + specular highlight. */
private fun DrawScope.drawGlossyBall(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    deep: Color,
) {
    // Shadow under the ball.
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = radius * 0.9f,
        center = Offset(center.x, center.y + radius * 0.15f),
    )
    // Ball body.
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(highlight, mid, deep),
                center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
                radius = radius * 1.35f,
            ),
        radius = radius,
        center = center,
    )
    // Rim.
    drawCircle(
        color = Color.Black.copy(alpha = 0.2f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.05f),
    )
    // Specular highlight.
    drawCircle(
        color = Snow.copy(alpha = 0.6f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.38f),
    )
}

/** Ease-out with a subtle overshoot — feels physical for a ball settling. */
private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (t - 1f).let { it * it * it } + c1 * (t - 1f).let { it * it }
}
