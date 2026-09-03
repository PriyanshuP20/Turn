package com.littlebridge.turn.domain.model

object LevelParser {
    fun parseToGameState(
        levelId: String,
        rows: List<String>,
    ): GameState {
        val parsed = parse(rows)
        return GameState(
            levelId = levelId,
            board = parsed.board,
            objects = parsed.balls,
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
        )
    }

    /**
     * Parses a human-readable level grid.
     *
     * Legend:
     *  # = wall   . = empty   (space) = empty
     *  R = red ball    r = red target
     *  B = blue ball   b = blue target
     *  G = green ball  g = green target
     *  Y = yellow ball y = yellow target
     *  N = neutral ball  n = neutral target (any color matches)
     *  O = hole        I = ice
     *  S = switch      D = door
     *  C = coin (collectible, balls pass through)
     *  P = portal      M = magnet
     *  ^ = wind up     v = wind down   < = wind left   > = wind right
     *
     * Rows are padded to equal length. Unknown characters throw
     * [LevelParseException] so malformed levels never reach gameplay.
     */
    fun parse(rows: List<String>): ParsedLevel {
        require(rows.isNotEmpty()) { "Level has no rows" }

        val numRows = rows.size
        val numColumns = rows.maxOf { it.length }
        require(numColumns > 0) { "Level has no columns" }

        val tiles = mutableListOf<Tile>()
        val balls = mutableListOf<Ball>()
        val targets = mutableListOf<Target>()

        for ((rowIndex, row) in rows.withIndex()) {
            for (colIndex in 0 until numColumns) {
                val char = row.getOrNull(colIndex) ?: ' '
                val position = Position(rowIndex, colIndex)
                when (char) {
                    '#' -> tiles.add(Tile(position, TileType.WALL))
                    '.', ' ' -> tiles.add(Tile(position, TileType.EMPTY))
                    'R' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        balls.add(Ball(id = "ball_r_${rowIndex}_$colIndex", position = position, color = BallColor.RED))
                    }
                    'r' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        targets.add(Target(id = "target_r_${rowIndex}_$colIndex", position = position, color = BallColor.RED))
                    }
                    'B' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        balls.add(Ball(id = "ball_b_${rowIndex}_$colIndex", position = position, color = BallColor.BLUE))
                    }
                    'b' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        targets.add(Target(id = "target_b_${rowIndex}_$colIndex", position = position, color = BallColor.BLUE))
                    }
                    'G' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        balls.add(Ball(id = "ball_g_${rowIndex}_$colIndex", position = position, color = BallColor.GREEN))
                    }
                    'g' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        targets.add(Target(id = "target_g_${rowIndex}_$colIndex", position = position, color = BallColor.GREEN))
                    }
                    'Y' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        balls.add(Ball(id = "ball_y_${rowIndex}_$colIndex", position = position, color = BallColor.YELLOW))
                    }
                    'y' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        targets.add(Target(id = "target_y_${rowIndex}_$colIndex", position = position, color = BallColor.YELLOW))
                    }
                    'N' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        balls.add(Ball(id = "ball_n_${rowIndex}_$colIndex", position = position, color = BallColor.NEUTRAL))
                    }
                    'n' -> {
                        tiles.add(Tile(position, TileType.EMPTY))
                        targets.add(Target(id = "target_n_${rowIndex}_$colIndex", position = position, color = BallColor.NEUTRAL))
                    }
                    'O' -> tiles.add(Tile(position, TileType.HOLE))
                    'I' -> tiles.add(Tile(position, TileType.ICE))
                    'S' -> tiles.add(Tile(position, TileType.SWITCH))
                    'D' -> tiles.add(Tile(position, TileType.DOOR))
                    'C' -> tiles.add(Tile(position, TileType.COIN))
                    // Task 6.7: deferred physics tiles.
                    'P' -> tiles.add(Tile(position, TileType.PORTAL))
                    'M' -> tiles.add(Tile(position, TileType.MAGNET))
                    '^' -> tiles.add(Tile(position, TileType.WIND_UP))
                    'v' -> tiles.add(Tile(position, TileType.WIND_DOWN))
                    '<' -> tiles.add(Tile(position, TileType.WIND_LEFT))
                    '>' -> tiles.add(Tile(position, TileType.WIND_RIGHT))
                    else -> throw LevelParseException(
                        "Unknown character '$char' at row $rowIndex, column $colIndex",
                    )
                }
            }
        }

        return ParsedLevel(
            board = Board(rows = numRows, columns = numColumns, tiles = tiles),
            balls = balls,
            targets = targets,
        )
    }
}

class LevelParseException(message: String) : IllegalArgumentException(message)

data class ParsedLevel(
    val board: Board,
    val balls: List<Ball>,
    val targets: List<Target>,
)
