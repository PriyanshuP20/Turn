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
        return GameState(
            levelId = id,
            board = parsed.board,
            objects = parsed.balls,
            targets = parsed.targets,
            rotation = BoardRotation.DEG_0,
            moveCount = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
            physicsMode = if (rules?.bounce == true) PhysicsMode.BOUNCE else PhysicsMode.SLIDE,
        )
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
