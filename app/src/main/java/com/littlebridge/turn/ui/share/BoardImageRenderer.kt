package com.littlebridge.turn.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.Rotation
import com.littlebridge.turn.domain.model.Target
import com.littlebridge.turn.domain.model.TileType
import java.io.File

/**
 * Puzzle Photography (doc: "Puzzle Photography"): renders the solved board
 * plus its solution sequence into a clean shareable image.
 */
object BoardImageRenderer {

    fun render(
        board: com.littlebridge.turn.domain.model.Board,
        balls: List<Ball>,
        targets: List<Target>,
        solution: List<Rotation>,
        title: String,
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bg = Paint().apply { color = 0xFF171C32.toInt() }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        // Title.
        val textPaint = Paint().apply {
            color = 0xFFF5F3FF.toInt()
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

        val slab = Paint().apply { color = 0xFF232945.toInt() }
        canvas.drawRoundRect(RectF(left, top, left + boardSize, top + boardSize), 48f, 48f, slab)

        val block = Paint().apply { color = 0xFF4B5274.toInt() }

        fun paintFor(color: BallColor, stroke: Boolean = false): Paint {
            val argb = when (color) {
                BallColor.RED -> 0xFFF45B69.toInt()
                BallColor.BLUE -> 0xFF4DD9FF.toInt()
                BallColor.GREEN -> 0xFF48E0A4.toInt()
                BallColor.YELLOW -> 0xFFFFD166.toInt()
                BallColor.NEUTRAL -> 0xFFF5F7FF.toInt()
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
                    24f, 24f, block,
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
        val arrows = solution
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
        textPaint.color = 0xFF9BA3C7.toInt()
        canvas.drawText("TURN — rotate the world", width / 2f, height - 70f, textPaint)

        return bitmap
    }

    fun saveToCache(context: Context, bitmap: Bitmap, name: String): File {
        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }
}
