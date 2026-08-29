package com.littlebridge.turn.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.ui.theme.BlueBall
import com.littlebridge.turn.ui.theme.BoardSurface
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.GreenBall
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

/**
 * Puzzle Photography (doc: "Puzzle Photography"): renders the solved board
 * plus its solution sequence into a clean shareable image. Colors come from
 * the theme tokens (task 2.3) so shares always match the in-game look.
 *
 * Task 6.5 adds [renderDaily]: a polished daily-specific share image with
 * puzzle number, stars, streak, and a call-to-action.
 */
object BoardImageRenderer {
    fun render(
        board: Board,
        balls: List<Ball>,
        targets: List<Target>,
        solution: List<Rotation>,
        title: String,
    ): Bitmap {
        val width = 1080
        val height = 1350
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
        val cell = boardSize / maxOf(board.columns, board.rows).coerceAtLeast(1)

        val slab = Paint().apply { color = BoardSurface.toArgb() }
        canvas.drawRoundRect(RectF(left, top, left + boardSize, top + boardSize), 48f, 48f, slab)

        val block = Paint().apply { color = WallBase.toArgb() }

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

        for (tile in board.tiles) {
            if (tile.type == TileType.WALL) {
                canvas.drawRoundRect(
                    RectF(
                        left + tile.position.column * cell + cell * 0.06f,
                        top + tile.position.row * cell + cell * 0.06f,
                        left + (tile.position.column + 1) * cell - cell * 0.06f,
                        top + (tile.position.row + 1) * cell - cell * 0.06f,
                    ),
                    24f,
                    24f,
                    block,
                )
            }
        }

        for (target in targets) {
            canvas.drawCircle(
                left + target.position.column * cell + cell / 2,
                top + target.position.row * cell + cell / 2,
                cell * 0.30f,
                paintFor(target.color, stroke = true),
            )
        }

        for (ball in balls) {
            canvas.drawCircle(
                left + ball.position.column * cell + cell / 2,
                top + ball.position.row * cell + cell / 2,
                cell * 0.32f,
                paintFor(ball.color),
            )
        }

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
        canvas.drawText("TURN — rotate the world", width / 2f, height - 70f, textPaint)

        return bitmap
    }

    /**
     * Polished daily share image (task 6.5): gradient background, puzzle
     * number, star rating, streak badge, solution arrows, and a
     * "play today's puzzle" call-to-action.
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
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Gradient background — midnight to deep violet.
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

        // ── Header: "DAILY TURN" + puzzle number ──────────────────
        val headerPaint =
            Paint().apply {
                color = Mist.toArgb()
                textSize = 36f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                letterSpacing = 0.15f
            }
        canvas.drawText("DAILY TURN", width / 2f, 80f, headerPaint)

        val puzzlePaint =
            Paint().apply {
                color = Snow.toArgb()
                textSize = 64f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }
        canvas.drawText("Puzzle #$puzzleNumber", width / 2f, 150f, puzzlePaint)

        // ── Stars row ─────────────────────────────────────────────
        val starPaint =
            Paint().apply {
                textSize = 80f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        val starY = 230f
        val starSpacing = 90f
        val starStart = width / 2f - starSpacing
        for (i in 0 until 3) {
            starPaint.color = if (i < stars) Gold.toArgb() else Mist.copy(alpha = 0.3f).toArgb()
            canvas.drawText("★", starStart + i * starSpacing, starY, starPaint)
        }

        // ── Board slab ────────────────────────────────────────────
        val boardSize = 760f
        val left = (width - boardSize) / 2f
        val top = 280f
        val cell = boardSize / maxOf(board.columns, board.rows).coerceAtLeast(1)

        val slab = Paint().apply { color = BoardSurface.toArgb() }
        canvas.drawRoundRect(RectF(left, top, left + boardSize, top + boardSize), 40f, 40f, slab)

        val block = Paint().apply { color = WallBase.toArgb() }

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

        for (tile in board.tiles) {
            if (tile.type == TileType.WALL) {
                canvas.drawRoundRect(
                    RectF(
                        left + tile.position.column * cell + cell * 0.06f,
                        top + tile.position.row * cell + cell * 0.06f,
                        left + (tile.position.column + 1) * cell - cell * 0.06f,
                        top + (tile.position.row + 1) * cell - cell * 0.06f,
                    ),
                    20f,
                    20f,
                    block,
                )
            }
        }

        for (target in targets) {
            canvas.drawCircle(
                left + target.position.column * cell + cell / 2,
                top + target.position.row * cell + cell / 2,
                cell * 0.30f,
                paintFor(target.color, stroke = true),
            )
        }

        for (ball in balls) {
            canvas.drawCircle(
                left + ball.position.column * cell + cell / 2,
                top + ball.position.row * cell + cell / 2,
                cell * 0.32f,
                paintFor(ball.color),
            )
        }

        // ── Stats row: moves + streak ─────────────────────────────
        val statsY = top + boardSize + 100f
        val statsPaint =
            Paint().apply {
                color = Snow.toArgb()
                textSize = 48f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText("$moves turns", width / 2f, statsY, statsPaint)

        if (streak > 0) {
            val streakPaint =
                Paint().apply {
                    color = Gold.toArgb()
                    textSize = 40f
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
            canvas.drawText("🔥 $streak day streak", width / 2f, statsY + 55f, streakPaint)
        }

        // ── Solution arrows ───────────────────────────────────────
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
        canvas.drawText(arrows.ifEmpty { "—" }, width / 2f, statsY + 130f, arrowPaint)

        // ── Call-to-action footer ─────────────────────────────────
        val ctaPaint =
            Paint().apply {
                color = Mist.toArgb()
                textSize = 36f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText("Can you beat today's puzzle?", width / 2f, height - 110f, ctaPaint)

        val brandPaint =
            Paint().apply {
                color = Violet.toArgb()
                textSize = 44f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }
        canvas.drawText("TURN", width / 2f, height - 55f, brandPaint)

        return bitmap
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
