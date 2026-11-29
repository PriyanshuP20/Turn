package com.littlebridge.turn.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.littlebridge.turn.R
import com.littlebridge.turn.app.TurnApplication
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.ui.theme.BlueBall
import com.littlebridge.turn.ui.theme.BoardCell
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.Cyan
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.GreenBall
import com.littlebridge.turn.ui.theme.HoleVoid
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NeutralBall
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.RedBall
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.WallBase
import com.littlebridge.turn.ui.theme.YellowBall
import java.io.File

private const val SHARE_IMAGE_WIDTH = 1080
private const val SHARE_IMAGE_HEIGHT = 1350
private const val DAILY_BOARD_SIZE = 760f
private const val DAILY_BOARD_TOP = 280f
private const val DAILY_STATS_OFFSET = 100f
private const val DAILY_ARROWS_OFFSET = 130f

/** Scalar inputs plus the locale-scoped context for one daily share image. */
private data class DailyShareInputs(
    val puzzleNumber: Long,
    val stars: Int,
    val moves: Int,
    val streak: Int,
    val context: Context,
)

/**
 * Locale-aware copy for the share images (FX-85). TURN is the brand mark and
 * is read from [R.string.app_name]; every player-facing line comes from the
 * locale tables instead of a Kotlin literal.
 */
internal data class ShareCopy(
    val dailyTitle: String,
    val puzzleNumber: String,
    val turns: String,
    val streak: String?,
    val cta: String,
    val brand: String,
    val tagline: String,
)

internal fun resolveDailyShareCopy(
    context: Context,
    puzzleNumber: Long,
    moves: Int,
    streak: Int,
): ShareCopy =
    ShareCopy(
        dailyTitle = context.getString(R.string.daily_title),
        puzzleNumber = context.getString(R.string.daily_puzzle_number, puzzleNumber),
        turns = context.getString(R.string.game_turns_format, moves),
        streak = if (streak > 0) context.getString(R.string.share_daily_streak, streak) else null,
        cta = context.getString(R.string.share_daily_cta),
        brand = context.getString(R.string.app_name),
        tagline = context.getString(R.string.share_tagline),
    )

internal fun resolveBrandFooter(context: Context): String =
    "${context.getString(R.string.app_name)} — ${context.getString(R.string.share_tagline)}"

/** Existing call sites pass no context; fall back to the application's locale. */
private fun shareContext(context: Context?): Context = context ?: TurnApplication.instance

// Localized call to action and the TURN brand mark.

/**
 * Puzzle Photography (doc: "Puzzle Photography"): renders the solved board
 * plus its solution sequence into a clean shareable image. Colors come from
 * the theme tokens (task 2.3) so shares always match the in-game look.
 *
 * Task 6.5 adds [renderDaily]: a polished daily-specific share image with
 * puzzle number, stars, streak, and a call-to-action.
 */

private fun drawDailyFooter(
    canvas: Canvas,
    width: Int,
    height: Int,
    copy: ShareCopy,
) {
    val ctaPaint =
        Paint().apply {
            color = Mist.toArgb()
            textSize = 36f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
    canvas.drawText(copy.cta, width / 2f, height - 110f, ctaPaint)

    val brandPaint =
        Paint().apply {
            color = Violet.toArgb()
            textSize = 44f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    canvas.drawText(copy.brand, width / 2f, height - 55f, brandPaint)
}

object BoardImageRenderer {
    fun render(
        board: Board,
        balls: List<Ball>,
        targets: List<Target>,
        solution: List<Rotation>,
        title: String,
        context: Context? = null,
    ): Bitmap {
        val width = SHARE_IMAGE_WIDTH
        val height = SHARE_IMAGE_HEIGHT
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bg = Paint().apply { color = NightElevated.toArgb() }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        // Title.
        val textPaint =
            Paint().apply {
                color = Snow.toArgb()
                textSize = 54f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText(title, width / 2f, 110f, textPaint)

        // Board slab.
        val boardSize = 880f
        val left = (width - boardSize) / 2f
        val top = 200f
        drawBoard(canvas, board, balls, targets, left, top, boardSize, cornerRadius = 48f)

        // Solution sequence.
        val arrows =
            solution
                .map { if (it == Rotation.CLOCKWISE) "↻" else "↺" }
                .joinToString("   ")
        textPaint.textSize = 72f
        canvas.drawText(
            arrows.ifEmpty { "—" },
            width / 2f,
            top + boardSize + 130f,
            textPaint,
        )

        textPaint.textSize = 40f
        textPaint.color = Mist.toArgb()
        canvas.drawText(resolveBrandFooter(shareContext(context)), width / 2f, height - 70f, textPaint)

        return bitmap
    }

    /**
     * Polished daily share image (task 6.5): gradient background, puzzle
     * number, star rating, streak badge, solution arrows, and a
     * "play today's puzzle" call-to-action.
     *
     * The eight named arguments are preserved for existing share call sites;
     * drawing is delegated to small helpers to stay within detekt's method
     * and parameter limits.
     */
    fun renderDaily(
        board: Board,
        balls: List<Ball>,
        targets: List<Target>,
        solution: List<Rotation>,
        puzzleNumber: Long,
        stars: Int,
        moves: Int,
        streak: Int,
    ): Bitmap =
        renderDailyImage(
            board = board,
            balls = balls,
            targets = targets,
            solution = solution,
            inputs =
                DailyShareInputs(
                    puzzleNumber = puzzleNumber,
                    stars = stars,
                    moves = moves,
                    streak = streak,
                    context = TurnApplication.instance,
                ),
        )

    private fun renderDailyImage(
        board: Board,
        balls: List<Ball>,
        targets: List<Target>,
        solution: List<Rotation>,
        inputs: DailyShareInputs,
    ): Bitmap {
        val copy =
            resolveDailyShareCopy(
                context = inputs.context,
                puzzleNumber = inputs.puzzleNumber,
                moves = inputs.moves,
                streak = inputs.streak,
            )
        val width = SHARE_IMAGE_WIDTH
        val height = SHARE_IMAGE_HEIGHT
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val boardTop = DAILY_BOARD_TOP
        val statsY = boardTop + DAILY_BOARD_SIZE + DAILY_STATS_OFFSET
        drawDailyBackground(canvas, width, height)
        drawDailyHeader(canvas, width, copy)
        drawDailyStars(canvas, width, inputs.stars)
        drawBoard(
            canvas = canvas,
            board = board,
            balls = balls,
            targets = targets,
            left = (width - DAILY_BOARD_SIZE) / 2f,
            top = boardTop,
            boardSize = DAILY_BOARD_SIZE,
            cornerRadius = 40f,
        )
        drawDailyStats(canvas, width, statsY, copy)
        drawDailySolution(canvas, width, statsY + DAILY_ARROWS_OFFSET, solution)
        drawDailyFooter(canvas, width, height, copy)
        return bitmap
    }

    /** Gradient background — midnight to deep violet. */
    private fun drawDailyBackground(
        canvas: Canvas,
        width: Int,
        height: Int,
    ) {
        val bgPaint =
            Paint().apply {
                shader =
                    LinearGradient(
                        0f,
                        0f,
                        0f,
                        height.toFloat(),
                        NightElevated.toArgb(),
                        Violet.copy(alpha = 0.3f).toArgb(),
                        Shader.TileMode.CLAMP,
                    )
            }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
    }

    /** Localized header and puzzle number. */
    private fun drawDailyHeader(
        canvas: Canvas,
        width: Int,
        copy: ShareCopy,
    ) {
        val headerPaint =
            Paint().apply {
                color = Mist.toArgb()
                textSize = 36f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                letterSpacing = 0.15f
            }
        canvas.drawText(copy.dailyTitle, width / 2f, 80f, headerPaint)

        val puzzlePaint =
            Paint().apply {
                color = Snow.toArgb()
                textSize = 64f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }
        canvas.drawText(copy.puzzleNumber, width / 2f, 150f, puzzlePaint)
    }

    private fun drawDailyStars(
        canvas: Canvas,
        width: Int,
        stars: Int,
    ) {
        val starPaint =
            Paint().apply {
                textSize = 80f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        val starSpacing = 90f
        val starStart = width / 2f - starSpacing
        for (i in 0 until 3) {
            starPaint.color = if (i < stars) Gold.toArgb() else Mist.copy(alpha = 0.3f).toArgb()
            canvas.drawText("★", starStart + i * starSpacing, 230f, starPaint)
        }
    }

    /** Localized moves count and optional streak badge. */
    private fun drawDailyStats(
        canvas: Canvas,
        width: Int,
        statsY: Float,
        copy: ShareCopy,
    ) {
        val statsPaint =
            Paint().apply {
                color = Snow.toArgb()
                textSize = 48f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText(copy.turns, width / 2f, statsY, statsPaint)

        copy.streak?.let { streakLabel ->
            val streakPaint =
                Paint().apply {
                    color = Gold.toArgb()
                    textSize = 40f
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
            canvas.drawText(streakLabel, width / 2f, statsY + 55f, streakPaint)
        }
    }

    private fun drawDailySolution(
        canvas: Canvas,
        width: Int,
        y: Float,
        solution: List<Rotation>,
    ) {
        val arrows =
            solution
                .map { if (it == Rotation.CLOCKWISE) "↻" else "↺" }
                .joinToString("  ")
        val arrowPaint =
            Paint().apply {
                color = Mint.toArgb()
                textSize = 56f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText(arrows.ifEmpty { "—" }, width / 2f, y, arrowPaint)
    }

    /**
     * Shared board drawing for both share cards.  Draws EVERY tile type —
     * holes, doors, coins, ice, switches, portals, magnets and wind used to
     * vanish from share images — and centers the real grid inside the
     * square slab so non-square boards aren't off-center.
     */
    private fun drawBoard(
        canvas: Canvas,
        board: Board,
        balls: List<Ball>,
        targets: List<Target>,
        left: Float,
        top: Float,
        boardSize: Float,
        cornerRadius: Float,
    ) {
        val cell = boardSize / maxOf(board.columns, board.rows).coerceAtLeast(1)
        // The grid may not fill the square slab — center it.
        val gridW = board.columns * cell
        val gridH = board.rows * cell
        val offX = left + (boardSize - gridW) / 2f
        val offY = top + (boardSize - gridH) / 2f

        val slab = Paint().apply { color = BoardSurface.toArgb() }
        canvas.drawRoundRect(RectF(left, top, left + boardSize, top + boardSize), cornerRadius, cornerRadius, slab)

        val block =
            Paint().apply {
                color = WallBase.toArgb()
                isAntiAlias = true
            }
        val cellPaint =
            Paint().apply {
                color = BoardCell.toArgb()
                isAntiAlias = true
            }
        val holePaint =
            Paint().apply {
                color = HoleVoid.toArgb()
                isAntiAlias = true
            }
        val holeRing =
            Paint().apply {
                color = Violet.copy(alpha = 0.7f).toArgb()
                style = Paint.Style.STROKE
                strokeWidth = cell * 0.05f
                isAntiAlias = true
            }
        val doorPaint =
            Paint().apply {
                color = Mist.copy(alpha = 0.85f).toArgb()
                style = Paint.Style.STROKE
                strokeWidth = cell * 0.08f
                isAntiAlias = true
            }
        val coinPaint =
            Paint().apply {
                color = Gold.toArgb()
                isAntiAlias = true
            }
        val icePaint =
            Paint().apply {
                color = Cyan.copy(alpha = 0.30f).toArgb()
                isAntiAlias = true
            }
        val switchPaint =
            Paint().apply {
                color = Mint.copy(alpha = 0.85f).toArgb()
                isAntiAlias = true
            }
        val portalPaint =
            Paint().apply {
                color = Violet.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = cell * 0.07f
                isAntiAlias = true
            }
        val magnetPaint =
            Paint().apply {
                color = RedBall.toArgb()
                isAntiAlias = true
            }
        val windPaint =
            Paint().apply {
                color = Mist.toArgb()
                textSize = cell * 0.55f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }

        fun cellLeft(tile: com.littlebridge.turn.domain.model.Tile) = offX + tile.position.column * cell

        fun cellTop(tile: com.littlebridge.turn.domain.model.Tile) = offY + tile.position.row * cell

        fun cellCenterX(tile: com.littlebridge.turn.domain.model.Tile) = cellLeft(tile) + cell / 2

        fun cellCenterY(tile: com.littlebridge.turn.domain.model.Tile) = cellTop(tile) + cell / 2

        for (tile in board.tiles) {
            when (tile.type) {
                TileType.EMPTY, TileType.TARGET -> {
                    canvas.drawRoundRect(
                        RectF(
                            cellLeft(tile) + cell * 0.03f,
                            cellTop(tile) + cell * 0.03f,
                            cellLeft(tile) + cell - cell * 0.03f,
                            cellTop(tile) + cell - cell * 0.03f,
                        ),
                        cell * 0.14f,
                        cell * 0.14f,
                        cellPaint,
                    )
                }

                TileType.WALL -> {
                    canvas.drawRoundRect(
                        RectF(
                            cellLeft(tile) + cell * 0.06f,
                            cellTop(tile) + cell * 0.06f,
                            cellLeft(tile) + cell - cell * 0.06f,
                            cellTop(tile) + cell - cell * 0.06f,
                        ),
                        cell * 0.2f,
                        cell * 0.2f,
                        block,
                    )
                }

                TileType.HOLE -> {
                    canvas.drawCircle(cellCenterX(tile), cellCenterY(tile), cell * 0.36f, holePaint)
                    canvas.drawCircle(cellCenterX(tile), cellCenterY(tile), cell * 0.36f, holeRing)
                }

                TileType.DOOR -> {
                    val pad = cell * 0.14f
                    canvas.drawRoundRect(
                        RectF(
                            cellLeft(tile) + pad,
                            cellTop(tile) + pad,
                            cellLeft(tile) + cell - pad,
                            cellTop(tile) + cell - pad,
                        ),
                        cell * 0.12f,
                        cell * 0.12f,
                        doorPaint,
                    )
                }

                TileType.COIN -> {
                    canvas.drawCircle(cellCenterX(tile), cellCenterY(tile), cell * 0.16f, coinPaint)
                }

                TileType.ICE -> {
                    canvas.drawRoundRect(
                        RectF(
                            cellLeft(tile) + cell * 0.03f,
                            cellTop(tile) + cell * 0.03f,
                            cellLeft(tile) + cell - cell * 0.03f,
                            cellTop(tile) + cell - cell * 0.03f,
                        ),
                        cell * 0.14f,
                        cell * 0.14f,
                        icePaint,
                    )
                }

                TileType.SWITCH -> {
                    val cx = cellCenterX(tile)
                    val cy = cellCenterY(tile)
                    val r = cell * 0.2f
                    val diamond =
                        Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                    canvas.drawPath(diamond, switchPaint)
                }

                TileType.PORTAL -> {
                    canvas.drawCircle(cellCenterX(tile), cellCenterY(tile), cell * 0.34f, portalPaint)
                }

                TileType.MAGNET -> {
                    val pad = cell * 0.28f
                    canvas.drawRoundRect(
                        RectF(
                            cellLeft(tile) + pad,
                            cellTop(tile) + pad,
                            cellLeft(tile) + cell - pad,
                            cellTop(tile) + cell - pad,
                        ),
                        cell * 0.1f,
                        cell * 0.1f,
                        magnetPaint,
                    )
                }

                TileType.WIND_UP, TileType.WIND_DOWN, TileType.WIND_LEFT, TileType.WIND_RIGHT -> {
                    val glyph =
                        when (tile.type) {
                            TileType.WIND_UP -> "↑"
                            TileType.WIND_DOWN -> "↓"
                            TileType.WIND_LEFT -> "←"
                            else -> "→"
                        }
                    // TextPaint baseline adjustment: drawText draws from the
                    // baseline, so offset down by ~35% of the text size.
                    canvas.drawText(glyph, cellCenterX(tile), cellCenterY(tile) + cell * 0.19f, windPaint)
                }
            }
        }

        fun paintFor(
            color: BallColor,
            stroke: Boolean = false,
        ): Paint {
            val argb =
                when (color) {
                    BallColor.RED -> RedBall.toArgb()
                    BallColor.BLUE -> BlueBall.toArgb()
                    BallColor.GREEN -> GreenBall.toArgb()
                    BallColor.YELLOW -> YellowBall.toArgb()
                    BallColor.NEUTRAL -> NeutralBall.toArgb()
                }
            return Paint().apply {
                this.color = argb
                isAntiAlias = true
                if (stroke) {
                    style = Paint.Style.STROKE
                    strokeWidth = cell * 0.09f
                }
            }
        }

        for (target in targets) {
            canvas.drawCircle(
                offX + target.position.column * cell + cell / 2,
                offY + target.position.row * cell + cell / 2,
                cell * 0.30f,
                paintFor(target.color, stroke = true),
            )
        }

        for (ball in balls) {
            canvas.drawCircle(
                offX + ball.position.column * cell + cell / 2,
                offY + ball.position.row * cell + cell / 2,
                cell * 0.32f,
                paintFor(ball.color),
            )
        }
    }

    fun saveToCache(
        context: Context,
        bitmap: Bitmap,
        name: String,
    ): File {
        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }
}
