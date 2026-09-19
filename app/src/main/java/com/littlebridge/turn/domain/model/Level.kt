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
        // The JSON `objects`/`targets` arrays are honored when present —
        // silently dropping them would load a level missing entities.
        val extraBalls =
            objects.filter { it.type == "ball" }.map { obj ->
                Ball(
                    id = obj.id,
                    position = Position(obj.row, obj.column),
                    color = parseColor(obj.color),
                )
            }
        val extraTargets =
            targets.map { t ->
                Target(
                    id = t.id,
                    position = Position(t.row, t.column),
                    color = parseColor(t.color),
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

    private fun parseColor(name: String?): BallColor =
        when (name?.lowercase()) {
            "red", "r" -> BallColor.RED
            "blue", "b" -> BallColor.BLUE
            "green", "g" -> BallColor.GREEN
            "yellow", "y" -> BallColor.YELLOW
            else -> BallColor.NEUTRAL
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
