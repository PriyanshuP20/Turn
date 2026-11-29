package com.littlebridge.turn.domain.model

object LevelParser {
    private const val BALL_CODES = "RBGYN"
    private const val TARGET_CODES = "rbgyn"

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
                appendCell(
                    char = row.getOrNull(colIndex) ?: ' ',
                    position = Position(rowIndex, colIndex),
                    rowIndex = rowIndex,
                    colIndex = colIndex,
                    tiles = tiles,
                    balls = balls,
                    targets = targets,
                )
            }
        }

        return ParsedLevel(
            board = Board(rows = numRows, columns = numColumns, tiles = tiles),
            balls = balls,
            targets = targets,
        )
    }

    private fun appendCell(
        char: Char,
        position: Position,
        rowIndex: Int,
        colIndex: Int,
        tiles: MutableList<Tile>,
        balls: MutableList<Ball>,
        targets: MutableList<Target>,
    ) {
        val spec = cellSpec(char, rowIndex, colIndex)
        tiles.add(Tile(position, spec.type))
        spec.ballColor?.let { color ->
            balls.add(
                Ball(
                    id = "ball_${color.code()}_${rowIndex}_$colIndex",
                    position = position,
                    color = color,
                ),
            )
        }
        spec.targetColor?.let { color ->
            targets.add(
                Target(
                    id = "target_${color.code()}_${rowIndex}_$colIndex",
                    position = position,
                    color = color,
                ),
            )
        }
    }

    /** One grid cell: its terrain plus at most one ball or target. */
    private data class CellSpec(
        val type: TileType,
        val ballColor: BallColor? = null,
        val targetColor: BallColor? = null,
    )

    private fun cellSpec(
        char: Char,
        row: Int,
        column: Int,
    ): CellSpec =
        when (char) {
            in BALL_CODES -> CellSpec(TileType.EMPTY, ballColor = colorFor(char))
            in TARGET_CODES -> CellSpec(TileType.EMPTY, targetColor = colorFor(char.uppercaseChar()))
            else -> terrainSpec(char, row, column)
        }

    private fun colorFor(code: Char): BallColor =
        when (code.uppercaseChar()) {
            'R' -> BallColor.RED
            'B' -> BallColor.BLUE
            'G' -> BallColor.GREEN
            'Y' -> BallColor.YELLOW
            else -> BallColor.NEUTRAL
        }

    private fun terrainSpec(
        char: Char,
        row: Int,
        column: Int,
    ): CellSpec =
        when (char) {
            '#' -> CellSpec(TileType.WALL)

            '.', ' ' -> CellSpec(TileType.EMPTY)

            'O' -> CellSpec(TileType.HOLE)

            'I' -> CellSpec(TileType.ICE)

            'S' -> CellSpec(TileType.SWITCH)

            'D' -> CellSpec(TileType.DOOR)

            'C' -> CellSpec(TileType.COIN)

            // Experimental tiles (task 6.7): parsed, not shipped in campaign.
            'P' -> CellSpec(TileType.PORTAL)

            'M' -> CellSpec(TileType.MAGNET)

            '^' -> CellSpec(TileType.WIND_UP)

            'v' -> CellSpec(TileType.WIND_DOWN)

            '<' -> CellSpec(TileType.WIND_LEFT)

            '>' -> CellSpec(TileType.WIND_RIGHT)

            else -> throw LevelParseException(
                "Unknown character '$char' at row $row, column $column",
            )
        }

    /** Stable short id code: r/b/g/y/n, matching the shipped level data. */
    private fun BallColor.code(): String = name.first().lowercase()
}

class LevelParseException(
    message: String,
) : IllegalArgumentException(message)

data class ParsedLevel(
    val board: Board,
    val balls: List<Ball>,
    val targets: List<Target>,
)
