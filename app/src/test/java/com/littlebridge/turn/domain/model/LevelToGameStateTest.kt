package com.littlebridge.turn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Regression: Level.toGameState used to silently drop the JSON `objects`
 * and `targets` arrays — a level authored that way loaded missing entities
 * (doc #42). Both schema styles must now be honored.
 */
class LevelToGameStateTest {
    private fun level(
        tiles: List<String>,
        objects: List<LevelObject> = emptyList(),
        targets: List<LevelTarget> = emptyList(),
        rules: LevelRules? = null,
    ) = Level(
        id = "test",
        name = "t",
        rows = tiles.size,
        columns = tiles[0].length,
        tiles = tiles,
        objects = objects,
        targets = targets,
        rules = rules,
    )

    @Test
    fun `json objects array adds balls`() {
        val l =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "b1", type = "ball", color = "red", row = 1, column = 1)),
            )
        val state = l.toGameState()
        assertEquals(1, state.objects.size)
        val ball = state.objects.first() as Ball
        assertEquals("b1", ball.id)
        assertEquals(Position(1, 1), ball.position)
        assertEquals(BallColor.RED, ball.color)
    }

    @Test
    fun `json targets array adds targets`() {
        val l =
            level(
                listOf("###", "#.#", "###"),
                targets = listOf(LevelTarget(id = "t1", color = "blue", row = 1, column = 1)),
            )
        val state = l.toGameState()
        assertEquals(1, state.targets.size)
        val target = state.targets.first()
        assertEquals(Position(1, 1), target.position)
        assertEquals(BallColor.BLUE, target.color)
    }

    @Test
    fun `tile-embedded and json entities coexist`() {
        val l =
            level(
                listOf("#####", "#R.r#", "#####"),
                objects = listOf(LevelObject(id = "b2", type = "ball", color = "blue", row = 1, column = 1)),
                targets = listOf(LevelTarget(id = "t2", color = "green", row = 1, column = 3)),
            )
        val state = l.toGameState()
        // Tile ball + json ball, tile target + json target.
        assertEquals(2, state.objects.size)
        assertEquals(2, state.targets.size)
    }

    @Test
    fun unknownObjectTypeThrows() {
        val l =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "w1", type = "wall", row = 1, column = 1)),
            )
        assertThrows(LevelParseException::class.java) { l.toGameState() }
    }

    @Test
    fun unknownColorThrows() {
        val ball =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "b1", type = "ball", color = "octarine", row = 1, column = 1)),
            )
        assertThrows(LevelParseException::class.java) { ball.toGameState() }

        val target = level(listOf("###", "#.#", "###"), targets = listOf(LevelTarget(id = "t1", color = "octarine", row = 1, column = 1)))
        assertThrows(LevelParseException::class.java) { target.toGameState() }
    }

    @Test
    fun outOfBoundsEntityThrows() {
        val badRow =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "b1", type = "ball", color = "red", row = 3, column = 1)),
            )
        assertThrows(LevelParseException::class.java) { badRow.toGameState() }

        val badColumn =
            level(
                listOf("###", "#.#", "###"),
                targets = listOf(LevelTarget(id = "t1", color = "blue", row = 1, column = 3)),
            )
        assertThrows(LevelParseException::class.java) { badColumn.toGameState() }
    }

    @Test
    fun duplicateEntityIdThrows() {
        val sameType =
            level(
                listOf("#####", "#...#", "#####"),
                objects =
                    listOf(
                        LevelObject(id = "dup", type = "ball", color = "red", row = 1, column = 1),
                        LevelObject(id = "dup", type = "ball", color = "blue", row = 1, column = 2),
                    ),
            )
        assertThrows(LevelParseException::class.java) { sameType.toGameState() }

        val mixedType =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "dup", type = "ball", color = "red", row = 1, column = 1)),
                targets = listOf(LevelTarget(id = "dup", color = "red", row = 1, column = 1)),
            )
        assertThrows(LevelParseException::class.java) { mixedType.toGameState() }
    }

    @Test
    fun `null ball color keeps the neutral default`() {
        val l =
            level(
                listOf("###", "#.#", "###"),
                objects = listOf(LevelObject(id = "b1", type = "ball", row = 1, column = 1)),
            )
        assertEquals(BallColor.NEUTRAL, (l.toGameState().objects.first() as Ball).color)
    }

    @Test
    fun `rules wire into the game state`() {
        val l =
            level(
                listOf("###", "#.#", "###"),
                rules = LevelRules(maxMoves = 4, allowUndo = false, bounce = true),
            )
        val state = l.toGameState()
        assertEquals(4, state.declaredMaxMoves)
        assertEquals(false, state.allowUndo)
        assertEquals(PhysicsMode.BOUNCE, state.physicsMode)
    }

    @Test
    fun `matching declared dimensions are accepted`() {
        val l = level(listOf("####", "#..#", "####")).copy(rows = 3, columns = 4)
        val state = l.toGameState()
        assertEquals(3, state.board.rows)
        assertEquals(4, state.board.columns)
    }

    @Test
    fun `mismatched declared rows throw`() {
        val l = level(listOf("####", "#..#", "####")).copy(rows = 4, columns = 4)
        assertThrows(LevelParseException::class.java) { l.toGameState() }
    }

    @Test
    fun `mismatched declared columns throw`() {
        val l = level(listOf("####", "#..#", "####")).copy(rows = 3, columns = 5)
        assertThrows(LevelParseException::class.java) { l.toGameState() }
    }

    @Test
    fun `zero dimensions keep legacy payloads loading`() {
        val l = level(listOf("####", "#..#", "####")).copy(rows = 0, columns = 0)
        val state = l.toGameState()
        assertEquals(3, state.board.rows)
        assertEquals(4, state.board.columns)
    }
}
