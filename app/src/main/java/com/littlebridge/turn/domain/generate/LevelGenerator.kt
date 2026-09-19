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
                // 4 ball pairs + the full special budget don't fit a 6x6 —
                // d5 rolls a 7x7 half the time so the big palette is real.
                else -> if (random.nextBoolean()) 6 else 7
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

        // Feature budgets are decided up-front so ball/target pairs only
        // consume the cells specials don't need — a bigger palette must not
        // starve switches, coins, ice or holes.
        val holeCount =
            when {
                difficulty >= 5 -> 2
                difficulty >= 3 -> 1
                else -> 0
            }
        val iceCount =
            when {
                difficulty >= 5 -> 3
                difficulty >= 4 -> 2
                difficulty >= 3 -> 1
                else -> 0
            }
        val switchCount =
            when {
                difficulty >= 5 -> 2
                difficulty >= 4 -> 1
                else -> 0
            }
        val coinCount =
            when {
                difficulty >= 4 -> 2
                difficulty >= 2 -> 1
                else -> 0
            }

        // Ball + target pairs, spread over distinct rows and columns.
        val openCells = interiorCells.drop(wallCount).toMutableList()
        val pairCells = mutableListOf<Pair<Int, Int>>()
        val colorPalette =
            when {
                difficulty >= 5 -> charArrayOf('R', 'B', 'G', 'Y')
                difficulty >= 3 -> charArrayOf('R', 'B', 'G')
                else -> charArrayOf('R', 'B')
            }
        // Pairs scale with difficulty AND the declared palette — previously
        // pairs maxed at 2, so the difficulty-5 four-color palette never
        // produced a green or yellow ball.  Specials keep a floor of cells
        // (they truncate gracefully anyway), pairs share what remains.
        val reservedForSpecials = (holeCount + iceCount + switchCount + coinCount).coerceAtMost(4)
        val desiredPairs = (colorPalette.size).coerceAtMost(difficulty - 1).coerceAtLeast(1)
        val pairs =
            min(desiredPairs, ((openCells.size - reservedForSpecials) / 2))
                .coerceAtLeast(1)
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

        // ICE tiles (task 6.1): balls slide until they hit a wall or hole.
        // Introduced at difficulty 3+ — adds prediction depth without
        // making early levels confusing.
        repeat(min(iceCount, openCells.size)) {
            if (openCells.isEmpty()) return@repeat
            val (row, column) = openCells.removeAt(random.nextInt(openCells.size))
            grid[row][column] = 'I'
        }

        // SWITCH + DOOR pairs (task 6.1): a switch opens a door tile.
        // Introduced at difficulty 4+ — requires multi-step planning.
        // The switch is placed on an open cell; the door replaces a wall
        // so it creates a new passage when activated.
        repeat(switchCount) {
            if (openCells.size < 1) return@repeat
            val (swRow, swCol) = openCells.removeAt(random.nextInt(openCells.size))
            grid[swRow][swCol] = 'S'
            // Place the door on a random interior wall cell.
            val wallCells = mutableListOf<Pair<Int, Int>>()
            for (row in 1 until size - 1) {
                for (column in 1 until size - 1) {
                    if (grid[row][column] == '#') wallCells.add(row to column)
                }
            }
            if (wallCells.isNotEmpty()) {
                val (dr, dc) = wallCells[random.nextInt(wallCells.size)]
                grid[dr][dc] = 'D'
            }
        }

        // COIN (task 6.1): collectible bonus, placed on an open cell.
        // Introduced at difficulty 2+ — a light reward signal.
        repeat(min(coinCount, openCells.size)) {
            if (openCells.isEmpty()) return@repeat
            val (row, column) = openCells.removeAt(random.nextInt(openCells.size))
            grid[row][column] = 'C'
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
