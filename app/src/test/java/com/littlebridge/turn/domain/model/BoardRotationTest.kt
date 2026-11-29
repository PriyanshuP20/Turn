package com.littlebridge.turn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardRotationTest {
    @Test
    fun `clockwise cycles through all rotations`() {
        assertEquals(BoardRotation.DEG_90, BoardRotation.DEG_0.rotateClockwise())
        assertEquals(BoardRotation.DEG_180, BoardRotation.DEG_90.rotateClockwise())
        assertEquals(BoardRotation.DEG_270, BoardRotation.DEG_180.rotateClockwise())
        assertEquals(BoardRotation.DEG_0, BoardRotation.DEG_270.rotateClockwise())
    }

    @Test
    fun `counter-clockwise cycles through all rotations`() {
        assertEquals(BoardRotation.DEG_270, BoardRotation.DEG_0.rotateCounterClockwise())
        assertEquals(BoardRotation.DEG_0, BoardRotation.DEG_90.rotateCounterClockwise())
        assertEquals(BoardRotation.DEG_90, BoardRotation.DEG_180.rotateCounterClockwise())
        assertEquals(BoardRotation.DEG_180, BoardRotation.DEG_270.rotateCounterClockwise())
    }

    @Test
    fun `four clockwise steps return to origin`() {
        var rotation = BoardRotation.DEG_0
        repeat(4) { rotation = rotation.rotateClockwise() }
        assertEquals(BoardRotation.DEG_0, rotation)
    }

    @Test
    fun `clockwise then counter-clockwise is identity`() {
        for (rotation in BoardRotation.entries) {
            assertEquals(rotation, rotation.rotateClockwise().rotateCounterClockwise())
        }
    }

    @Test
    fun `gravity maps correctly to rotation`() {
        // Board spins clockwise on screen while gravity stays screen-down,
        // so in board coordinates each CW step rotates gravity CCW.
        assertEquals(Direction.DOWN, BoardRotation.DEG_0.toGravity())
        assertEquals(Direction.RIGHT, BoardRotation.DEG_90.toGravity())
        assertEquals(Direction.UP, BoardRotation.DEG_180.toGravity())
        assertEquals(Direction.LEFT, BoardRotation.DEG_270.toGravity())
    }
}

class BoardTest {
    private val board =
        LevelParser
            .parse(
                listOf(
                    "###",
                    "#.#",
                    "###",
                ),
            ).board

    @Test
    fun `tileAt returns correct tile`() {
        assertEquals(TileType.WALL, board.tileAt(0, 0)?.type)
        assertEquals(TileType.EMPTY, board.tileAt(1, 1)?.type)
    }

    @Test
    fun `tileAt out of bounds returns null`() {
        assertNull(board.tileAt(-1, 0))
        assertNull(board.tileAt(0, -1))
        assertNull(board.tileAt(3, 0))
        assertNull(board.tileAt(0, 3))
    }

    @Test
    fun `isInBounds detects boundaries`() {
        assertTrue(board.isInBounds(0, 0))
        assertFalse(board.isInBounds(-1, 0))
        assertFalse(board.isInBounds(3, 3))
    }

    @Test
    fun `isWall true for walls and outside bounds`() {
        assertTrue(board.isWall(0, 0))
        assertFalse(board.isWall(1, 1))
        assertTrue(board.isWall(-1, 5))
    }

    @Test
    fun `rejects incomplete tile grid`() {
        val exception =
            runCatching {
                Board(rows = 2, columns = 2, tiles = listOf(Tile(Position(0, 0), TileType.EMPTY)))
            }.exceptionOrNull()

        assertTrue(exception is IllegalArgumentException)
    }
}
