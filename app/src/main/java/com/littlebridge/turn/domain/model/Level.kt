package com.littlebridge.turn.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Level(
    val id: String,
    val version: Int = 1,
    val name: String = "",
    val rows: Int = 0,
    val columns: Int = 0,
    val tiles: List<String>,
    val objects: List<LevelObject> = emptyList(),
    val targets: List<LevelTarget> = emptyList(),
    val rules: LevelRules? = null,
) {
    fun toGameState(): GameState {
        val parsed = LevelParser.parse(tiles)
        validateDeclaredSize(parsed.board)
        validateEntityIds()
        // The JSON `objects`/`targets` arrays are honored when present —
        // silently dropping them would load a level missing entities.
        // Malformed entities fail here instead of reaching gameplay.
        val extraBalls =
            objects.map { obj ->
                if (obj.type != "ball") {
                    throw LevelParseException("Unsupported object type '${obj.type}' for entity '${obj.id}'")
                }
                Ball(
                    id = obj.id,
                    position = checkedPosition(obj.id, obj.row, obj.column, parsed.board),
                    color = parseColor(obj.id, obj.color),
                )
            }
        val extraTargets =
            targets.map { t ->
                Target(
                    id = t.id,
                    position = checkedPosition(t.id, t.row, t.column, parsed.board),
                    color = parseColor(t.id, t.color),
                )
            }
        return GameState(
            levelId = id,
            board = parsed.board,
            objects = parsed.balls + extraBalls,
            targets = parsed.targets + extraTargets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
            physicsMode = if (rules?.bounce == true) PhysicsMode.BOUNCE else PhysicsMode.SLIDE,
            allowUndo = rules?.allowUndo ?: true,
            declaredMaxMoves = rules?.maxMoves ?: -1,
        )
    }

    /** Declared dimensions are authoritative when present; 0 means "unsized" (legacy/editor). */
    private fun validateDeclaredSize(board: Board) {
        if (rows > 0 && rows != board.rows) {
            throw LevelParseException("Declared rows $rows do not match parsed board rows ${board.rows}")
        }
        if (columns > 0 && columns != board.columns) {
            throw LevelParseException("Declared columns $columns do not match parsed board columns ${board.columns}")
        }
    }

    private fun validateEntityIds() {
        val seen = mutableSetOf<String>()
        for (id in objects.map { it.id } + targets.map { it.id }) {
            if (!seen.add(id)) {
                throw LevelParseException("Duplicate entity id '$id'")
            }
        }
    }

    private fun checkedPosition(
        id: String,
        row: Int,
        column: Int,
        board: Board,
    ): Position {
        if (row !in 0 until board.rows || column !in 0 until board.columns) {
            throw LevelParseException(
                "Entity '$id' at ($row, $column) is outside the ${board.rows}x${board.columns} board",
            )
        }
        return Position(row, column)
    }

    // Only LevelObject.color is nullable in the schema; its existing neutral
    // default is preserved, while unknown names are rejected.
    private fun parseColor(
        entityId: String,
        name: String?,
    ): BallColor =
        when (name?.lowercase()) {
            null -> BallColor.NEUTRAL
            "red", "r" -> BallColor.RED
            "blue", "b" -> BallColor.BLUE
            "green", "g" -> BallColor.GREEN
            "yellow", "y" -> BallColor.YELLOW
            else -> throw LevelParseException("Unknown color '$name' for entity '$entityId'")
        }
}

@Serializable
data class LevelObject(
    val id: String,
    val type: String,
    val color: String? = null,
    val row: Int,
    val column: Int,
)

@Serializable
data class LevelTarget(
    val id: String,
    val color: String,
    val row: Int,
    val column: Int,
)

@Serializable
data class LevelRules(
    val maxMoves: Int? = null,
    val allowUndo: Boolean = true,
    /** Bounce physics: balls rebound off walls at half distance (doc #2). */
    val bounce: Boolean = false,
)
