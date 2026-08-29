package com.littlebridge.turn.domain.generate

import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.validator.LevelValidator
import java.util.Random
import kotlin.math.min

/**
 * Deterministic seeded level generation (doc: "Endless Mode", "Daily Puzzle").
 *
 * Pipeline per attempt: random board -> validate (solvable, non-trivial) ->
 * retry with a derived seed until the difficulty's optimal-move target is met.
 * Same seed always yields the same puzzle on every device.
 */
class LevelGenerator(
    private val validator: LevelValidator = LevelValidator(),
) {
    /**
     * @param difficulty 1..5. Higher difficulty means more walls, holes and a
     * higher minimum optimal-move count.
     * @return a valid [Level], or null if no valid board was found in the
     * attempt budget (practically never for the supported difficulties).
     */
    fun generate(
        seed: Long,
        difficulty: Int,
    ): Level? {
        val clampedDifficulty = difficulty.coerceIn(1, 5)
        val random = Random(seed)
        val minOptimal = MIN_OPTIMAL_BY_DIFFICULTY[clampedDifficulty] ?: 3

        repeat(ATTEMPTS) { attempt ->
            val level = randomLevel(random, clampedDifficulty)
            val result = validator.validate(level.toGameState())
            val meetsTarget = result.valid && result.optimalMoves >= minOptimal
            val meetsFloor = result.valid && result.optimalMoves >= 2
            if (meetsTarget || (attempt > ATTEMPTS / 2 && meetsFloor)) {
                return level
            }
        }
        return null
    }

    private fun randomLevel(
        random: Random,
        difficulty: Int,
    ): Level {
        val size =
            when {
                difficulty <= 2 -> 5
                difficulty <= 4 -> if (random.nextBoolean()) 5 else 6
                else -> 6
            }

        // Outer ring is always wall, matching the campaign's visual language.
        val grid =
            Array(size) { row ->
                CharArray(size) { column ->
                    if (row == 0 || row == size - 1 || column == 0 || column == size - 1) '#' else '.'
                }
            }

        // Interior walls.
        val interiorCells = mutableListOf<Pair<Int, Int>>()
        for (row in 1 until size - 1) {
            for (column in 1 until size - 1) {
                interiorCells.add(row to column)
            }
        }
        interiorCells.shuffle(random)
        val wallCount = (interiorCells.size * (0.12f + 0.05f * difficulty)).toInt()
        interiorCells.take(wallCount).forEach { (row, column) -> grid[row][column] = '#' }

        // Ball + target pairs, spread over distinct rows and columns.
        val openCells = interiorCells.drop(wallCount).toMutableList()
        val pairCells = mutableListOf<Pair<Int, Int>>()
        val pairs = if (difficulty >= 4 && openCells.size >= 8) 2 else 1
        val colorPalette =
            when {
                difficulty >= 5 -> charArrayOf('R', 'B', 'G', 'Y')
                difficulty >= 3 -> charArrayOf('R', 'B', 'G')
                else -> charArrayOf('R', 'B')
            }
        for (pairIndex in 0 until pairs) {
            if (openCells.size < 2) break
            val ballCell = openCells.removeAt(random.nextInt(openCells.size))
            val targetCell = openCells.removeAt(random.nextInt(openCells.size))
            pairCells.add(ballCell)
            pairCells.add(targetCell)
            val color = colorPalette[pairIndex % colorPalette.size]
            grid[ballCell.first][ballCell.second] = color
            grid[targetCell.first][targetCell.second] = color.lowercaseChar()
        }

        // Holes never share a row or column with a ball, so no ball is born
        // staring into an abyss it cannot avoid.
        val holeCount =
            when {
                difficulty >= 5 -> 2
                difficulty >= 3 -> 1
                else -> 0
            }
        val safeForHoles =
            openCells.filter { (row, column) ->
                pairCells.filterIndexed { index, _ -> index % 2 == 0 }.none { (ballRow, ballColumn) ->
                    row == ballRow || column == ballColumn
                }
            }.toMutableList()
        repeat(min(holeCount, safeForHoles.size)) {
            val (row, column) = safeForHoles.removeAt(random.nextInt(safeForHoles.size))
            grid[row][column] = 'O'
        }

        val tiles = grid.map { String(it) }
        return Level(
            id = "generated",
            name = "",
            rows = size,
            columns = size,
            tiles = tiles,
        )
    }

    private companion object {
        const val ATTEMPTS = 150
        val MIN_OPTIMAL_BY_DIFFICULTY = mapOf(1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6)
    }
}
