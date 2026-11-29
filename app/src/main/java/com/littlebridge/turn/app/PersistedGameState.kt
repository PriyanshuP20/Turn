package com.littlebridge.turn.app

import com.littlebridge.turn.domain.model.Ball
import com.littlebridge.turn.domain.model.BallColor
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameSnapshot
import com.littlebridge.turn.domain.model.GameState
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.PhysicsMode
import com.littlebridge.turn.domain.model.Position
import kotlinx.serialization.Serializable

/**
 * Serializable mirror of the in-progress [GameState] (Task 9 / audit P2-6).
 *
 * The domain model deliberately has no serialization annotations, so the
 * process-death payload is stored as these small DTOs instead. Enum names are
 * stored as strings and decoded defensively: a corrupt or obsolete payload
 * falls back to a neutral value rather than crashing the game screen.
 */

@Serializable
data class PersistedPosition(
    val row: Int,
    val column: Int,
) {
    fun toPosition(): Position = Position(row, column)

    companion object {
        fun from(position: Position): PersistedPosition = PersistedPosition(position.row, position.column)
    }
}

@Serializable
data class PersistedObject(
    val id: String,
    val type: String,
    val color: String,
    val row: Int,
    val column: Int,
) {
    /** GameState.objects only holds balls; targets come from the level. */
    fun toBall(): Ball {
        val ballColor = runCatching { BallColor.valueOf(color) }.getOrDefault(BallColor.NEUTRAL)
        return Ball(id, Position(row, column), ballColor)
    }

    companion object {
        fun from(ball: Ball): PersistedObject = PersistedObject(ball.id, "BALL", ball.color.name, ball.position.row, ball.position.column)
    }
}

@Serializable
data class PersistedGameSnapshot(
    val objects: List<PersistedObject>,
    val rotation: String,
    val moveCount: Int,
    val collectedCoins: List<PersistedPosition>,
    val wallHits: Map<String, Int>,
) {
    fun toGameSnapshot(): GameSnapshot =
        GameSnapshot(
            objects = objects.map { it.toBall() },
            rotation = runCatching { BoardRotation.valueOf(rotation) }.getOrDefault(BoardRotation.DEG_0),
            moveCount = moveCount,
            collectedCoins = collectedCoins.map { it.toPosition() }.toSet(),
            wallHits = wallHits,
        )

    companion object {
        fun from(snapshot: GameSnapshot): PersistedGameSnapshot =
            PersistedGameSnapshot(
                objects = snapshot.objects.filterIsInstance<Ball>().map { PersistedObject.from(it) },
                rotation = snapshot.rotation.name,
                moveCount = snapshot.moveCount,
                collectedCoins = snapshot.collectedCoins.map { PersistedPosition.from(it) },
                wallHits = snapshot.wallHits,
            )
    }
}

@Serializable
@Suppress("LongParameterList")
data class PersistedGameState(
    val levelId: String,
    val objects: List<PersistedObject>,
    val rotation: String,
    val moveCount: Int,
    val status: String,
    val history: List<PersistedGameSnapshot>,
    val physicsMode: String,
    val allowUndo: Boolean,
    val declaredMaxMoves: Int,
    val fragileMode: Boolean,
    val mirrorMode: Boolean,
    val wallHits: Map<String, Int>,
    val collectedCoins: List<PersistedPosition>,
    /** Armed MAX_TURNS cap for this run (-1 = none); owned by the ViewModel. */
    val maxTurns: Int = -1,
    /** FX-65: identity of the run this snapshot belongs to. */
    val runIdentity: RunIdentity? = null,
    /** FX-65: sandbox/LAB runs must never be restored as real wins. */
    val sandbox: Boolean = false,
) {
    /**
     * Overlay the saved run onto a freshly parsed level. Board/targets come
     * from the level definition; transient render state starts empty because
     * it only describes the settle in progress at save time.
     */
    fun applyTo(base: GameState): GameState =
        base.copy(
            objects = objects.map { it.toBall() },
            rotation = runCatching { BoardRotation.valueOf(rotation) }.getOrDefault(BoardRotation.DEG_0),
            moveCount = moveCount,
            status = runCatching { GameStatus.valueOf(status) }.getOrDefault(GameStatus.PLAYING),
            history = history.map { it.toGameSnapshot() },
            physicsMode = runCatching { PhysicsMode.valueOf(physicsMode) }.getOrDefault(PhysicsMode.SLIDE),
            allowUndo = allowUndo,
            declaredMaxMoves = declaredMaxMoves,
            fragileMode = fragileMode,
            mirrorMode = mirrorMode,
            wallHits = wallHits,
            collectedCoins = collectedCoins.map { it.toPosition() }.toSet(),
        )

    companion object {
        fun from(
            state: GameState,
            maxTurns: Int = -1,
            runIdentity: RunIdentity? = null,
            sandbox: Boolean = false,
        ): PersistedGameState =
            PersistedGameState(
                levelId = state.levelId,
                objects = state.objects.filterIsInstance<Ball>().map { PersistedObject.from(it) },
                rotation = state.rotation.name,
                moveCount = state.moveCount,
                status = state.status.name,
                history = state.history.map { PersistedGameSnapshot.from(it) },
                physicsMode = state.physicsMode.name,
                allowUndo = state.allowUndo,
                declaredMaxMoves = state.declaredMaxMoves,
                fragileMode = state.fragileMode,
                mirrorMode = state.mirrorMode,
                wallHits = state.wallHits,
                collectedCoins = state.collectedCoins.map { PersistedPosition.from(it) },
                maxTurns = maxTurns,
                runIdentity = runIdentity,
                sandbox = sandbox,
            )
    }
}
