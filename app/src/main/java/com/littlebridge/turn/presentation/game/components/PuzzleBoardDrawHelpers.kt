package com.littlebridge.turn.presentation.game.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.littlebridge.turn.R
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.Direction
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.ui.theme.BlueBall
import com.littlebridge.turn.ui.theme.GreenBall
import com.littlebridge.turn.ui.theme.NeutralBall
import com.littlebridge.turn.ui.theme.RedBall
import com.littlebridge.turn.ui.theme.YellowBall

/**
 * Pure draw/summary helpers shared by [PuzzleBoard] (FX-71/FX-72).
 *
 * Kept in their own file so the composable stays focused on state and layout;
 * every function here is deterministic and allocates nothing per frame except
 * the one-time cue paths built by [colorCuePath].
 */

fun ballColor(color: BallColor): Color =
    when (color) {
        BallColor.RED -> RedBall
        BallColor.BLUE -> BlueBall
        BallColor.GREEN -> GreenBall
        BallColor.YELLOW -> YellowBall
        BallColor.NEUTRAL -> NeutralBall
    }

/** FX-71: one stable, unit-space shape cue per colour family. */
internal fun colorCuePath(color: BallColor): Path =
    when (color) {
        BallColor.RED -> triangleCuePath()
        BallColor.BLUE -> circleCuePath()
        BallColor.GREEN -> squareCuePath()
        BallColor.YELLOW -> starCuePath()
        BallColor.NEUTRAL -> diamondCuePath()
    }

private fun triangleCuePath(): Path =
    Path().apply {
        moveTo(0f, -0.5f)
        lineTo(0.5f, 0.4f)
        lineTo(-0.5f, 0.4f)
        close()
    }

private fun circleCuePath(): Path = Path().apply { addOval(Rect(-0.45f, -0.45f, 0.45f, 0.45f)) }

private fun squareCuePath(): Path = Path().apply { addRect(Rect(-0.42f, -0.42f, 0.42f, 0.42f)) }

private fun starCuePath(): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90 + i * 36).toDouble())
        val radius = if (i % 2 == 0) 0.5f else 0.22f
        val x = (kotlin.math.cos(angle) * radius).toFloat()
        val y = (kotlin.math.sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun diamondCuePath(): Path =
    Path().apply {
        moveTo(0f, -0.5f)
        lineTo(0.45f, 0f)
        lineTo(0f, 0.5f)
        lineTo(-0.45f, 0f)
        close()
    }

/** Draws the cached shape cue centred on a ball or target. */
internal fun DrawScope.drawColorCue(
    center: Offset,
    size: Float,
    color: BallColor,
    cuePaths: Map<BallColor, Path>,
    highContrast: Boolean,
) {
    val path = cuePaths[color] ?: return
    translate(center.x, center.y) {
        scale(scaleX = size, scaleY = size, pivot = Offset.Zero) {
            drawPath(path = path, color = Color(0xFF241535).copy(alpha = 0.85f))
            drawPath(
                path = path,
                color = Color.White.copy(alpha = if (highContrast) 1f else 0.92f),
                style = Stroke(width = 0.10f),
            )
        }
    }
}

/** Shortest signed arc between two board angles, in degrees. */
internal fun shortestAngleDelta(
    from: Float,
    to: Float,
): Float {
    val raw = (to - from) % 360f
    return when {
        raw > 180f -> raw - 360f
        raw < -180f -> raw + 360f
        else -> raw
    }
}

/**
 * Interpolate along a multi-point path (task 6.2: "continuous gravity
 * during drag"). [path] is an ordered list of grid positions (start,
 * waypoints, final). [t] is 0–1 progress along the ENTIRE path.
 * Each segment gets equal time share so bounces are visible.
 */
internal fun interpolatePath(
    path: List<Offset>,
    t: Float,
): Offset {
    if (path.size < 2) return path.firstOrNull() ?: Offset.Zero
    val segments = path.size - 1
    val scaled = t * segments
    val seg = scaled.toInt().coerceIn(0, segments - 1)
    val localT = (scaled - seg).coerceIn(0f, 1f)
    val a = path[seg]
    val b = path[seg + 1]
    return Offset(
        a.x + (b.x - a.x) * localT,
        a.y + (b.y - a.y) * localT,
    )
}

/** Number of targets currently filled by a matching ball (FX-71 result line). */
internal fun matchedTargetCount(
    balls: List<Ball>,
    targets: List<Target>,
): Int =
    targets.count { target ->
        balls.any { ball -> ball.color == target.color && ball.position == target.position }
    }

internal fun cellShadowPad(band: Float): Float = band * 0.6f

internal fun cellAccentWidth(slabRect: Rect): Float = slabRect.width * 0.011f

internal fun Color.lighten(factor: Float): Color =
    Color(
        red = (red * factor).coerceAtMost(1f),
        green = (green * factor).coerceAtMost(1f),
        blue = (blue * factor).coerceAtMost(1f),
        alpha = alpha,
    )

internal fun Color.darken(factor: Float): Color = Color(red * factor, green * factor, blue * factor, alpha)

/** Deterministic pseudo-random dust layout — no allocation at draw time. */
internal data class WindColors(
    val arrow: Color,
    val glow: Color,
    val stream: Color,
    val dark: Color,
)

internal fun Direction.colors(): WindColors =
    when (this) {
        Direction.UP -> {
            WindColors(
                arrow = Color(0xFF00E060),
                glow = Color(0xFF00E060),
                stream = Color(0xFF80FFA0),
                dark = Color(0xFF008030),
            )
        }

        Direction.DOWN -> {
            WindColors(
                arrow = Color(0xFF00D0FF),
                glow = Color(0xFF00D0FF),
                stream = Color(0xFF80E0FF),
                dark = Color(0xFF0060A0),
            )
        }

        Direction.LEFT -> {
            WindColors(
                arrow = Color(0xFFB060FF),
                glow = Color(0xFFB060FF),
                stream = Color(0xFFD0A0FF),
                dark = Color(0xFF6020A0),
            )
        }

        Direction.RIGHT -> {
            WindColors(
                arrow = Color(0xFFFFC020),
                glow = Color(0xFFFFC020),
                stream = Color(0xFFFFE080),
                dark = Color(0xFFA07010),
            )
        }
    }

internal data class DustMote(
    val startX: Float,
    val startY: Float,
    val driftY: Float,
    val driftX: Float,
    val phase: Float,
    val size: Float,
)

internal fun buildDustMotes(count: Int): List<DustMote> {
    var seed = 0x51A7

    fun next(): Float {
        seed = seed * 1103515245 + 12345
        return ((seed shr 16) and 0x7FFF).toFloat() / 0x7FFF.toFloat()
    }
    return List(count) {
        DustMote(
            startX = 0.08f + next() * 0.84f,
            startY = 0.12f + next() * 0.76f,
            driftY = -(0.05f + next() * 0.10f),
            driftX = (next() - 0.5f) * 0.05f,
            phase = next(),
            size = 0.008f + next() * 0.010f,
        )
    }
}

/** FX-71: resource id for a ball/target colour word. */
internal fun ballColorNameRes(color: BallColor): Int =
    when (color) {
        BallColor.RED -> R.string.board_color_red
        BallColor.BLUE -> R.string.board_color_blue
        BallColor.GREEN -> R.string.board_color_green
        BallColor.YELLOW -> R.string.board_color_yellow
        BallColor.NEUTRAL -> R.string.board_color_neutral
    }

/** FX-71: resource id for the non-colour shape word paired with a colour. */
internal fun ballCueNameRes(color: BallColor): Int =
    when (color) {
        BallColor.RED -> R.string.board_cue_red
        BallColor.BLUE -> R.string.board_cue_blue
        BallColor.GREEN -> R.string.board_cue_green
        BallColor.YELLOW -> R.string.board_cue_yellow
        BallColor.NEUTRAL -> R.string.board_cue_neutral
    }

@Composable
internal fun boardGravityWord(gravity: Direction): String =
    stringResource(
        when (gravity) {
            Direction.DOWN -> R.string.board_cd_gravity_down
            Direction.UP -> R.string.board_cd_gravity_up
            Direction.LEFT -> R.string.board_cd_gravity_left
            Direction.RIGHT -> R.string.board_cd_gravity_right
        },
    )

@Composable
internal fun boardOutcomeWord(
    celebrate: Boolean,
    matched: Int,
    targetCount: Int,
): String =
    if (celebrate || (targetCount > 0 && matched == targetCount)) {
        stringResource(R.string.board_cd_solved)
    } else {
        ""
    }

@Composable
internal fun boardBallPhrases(balls: List<Ball>): String {
    // A plain loop (not `map`) keeps stringResource in the composable context.
    val phrases = StringBuilder()
    for (ball in balls) {
        if (phrases.isNotEmpty()) phrases.append(' ')
        phrases.append(
            stringResource(
                R.string.board_cd_ball,
                ball.position.row + 1,
                ball.position.column + 1,
                stringResource(ballColorNameRes(ball.color)),
                stringResource(ballCueNameRes(ball.color)),
            ),
        )
    }
    return phrases.toString()
}

@Composable
internal fun boardTargetPhrases(
    balls: List<Ball>,
    targets: List<Target>,
): String {
    val phrases = StringBuilder()
    for (target in targets) {
        if (phrases.isNotEmpty()) phrases.append(' ')
        val filled =
            balls.any { ball -> ball.color == target.color && ball.position == target.position }
        phrases.append(
            stringResource(
                R.string.board_cd_target,
                target.position.row + 1,
                target.position.column + 1,
                stringResource(ballColorNameRes(target.color)),
                stringResource(ballCueNameRes(target.color)),
                stringResource(
                    if (filled) R.string.board_cd_target_filled else R.string.board_cd_target_empty,
                ),
            ),
        )
    }
    return phrases.toString()
}

@Composable
internal fun boardObstacleWord(board: Board): String {
    val obstacleTypes =
        setOf(
            TileType.WALL,
            TileType.HOLE,
            TileType.ICE,
            TileType.SWITCH,
            TileType.DOOR,
            TileType.COIN,
            TileType.PORTAL,
            TileType.MAGNET,
            TileType.WIND_UP,
            TileType.WIND_DOWN,
            TileType.WIND_LEFT,
            TileType.WIND_RIGHT,
        )
    val count = board.tiles.count { it.type in obstacleTypes }
    return pluralStringResource(R.plurals.board_cd_obstacles, count, count)
}
