package com.littlebridge.turn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelParserTest {
    @Test
    fun `parses all tile characters`() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "#####",
                    "#R.B#",
                    "#OIS#",
                    "#r b#",
                    "#####",
                ),
            )

        assertEquals(2, parsed.balls.size)
        assertEquals(2, parsed.targets.size)
        assertEquals(BallColor.RED, parsed.balls[0].color)
        assertEquals(BallColor.BLUE, parsed.balls[1].color)

        val board = parsed.board
        assertEquals(TileType.WALL, board.tileAt(0, 0)?.type)
        assertEquals(TileType.HOLE, board.tileAt(2, 1)?.type)
        assertEquals(TileType.ICE, board.tileAt(2, 2)?.type)
        assertEquals(TileType.SWITCH, board.tileAt(2, 3)?.type)
        assertEquals(TileType.EMPTY, board.tileAt(1, 1)?.type)
    }

    @Test
    fun `pads ragged rows with empty tiles`() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "..",
                    "...",
                ),
            )

        val board = parsed.board
        assertEquals(2, board.rows)
        assertEquals(3, board.columns)
        // (0,2) is padded and must be EMPTY, not shift the grid.
        assertEquals(TileType.EMPTY, board.tileAt(0, 2)?.type)
        assertEquals(TileType.EMPTY, board.tileAt(1, 2)?.type)
    }

    @Test
    fun `unknown character throws LevelParseException`() {
        assertThrows(LevelParseException::class.java) {
            LevelParser.parse(listOf("..X.."))
        }
    }

    @Test
    fun `empty rows list throws`() {
        assertThrows(IllegalArgumentException::class.java) {
            LevelParser.parse(emptyList())
        }
    }

    @Test
    fun `parses portal magnet and directional wind tiles`() {
        val parsed =
            LevelParser.parse(
                listOf(
                    "#########",
                    "#R.P...>#",
                    "#.M.^.<.#",
                    "#.r.v...#",
                    "#########",
                ),
            )

        val board = parsed.board
        assertEquals(TileType.PORTAL, board.tileAt(1, 3)?.type)
        assertEquals(TileType.MAGNET, board.tileAt(2, 2)?.type)
        assertEquals(TileType.WIND_RIGHT, board.tileAt(1, 7)?.type)
        assertEquals(TileType.WIND_UP, board.tileAt(2, 4)?.type)
        assertEquals(TileType.WIND_LEFT, board.tileAt(2, 6)?.type)
        assertEquals(TileType.WIND_DOWN, board.tileAt(3, 4)?.type)
    }

    @Test
    fun `parseToGameState starts at rotation zero and playing`() {
        val state = LevelParser.parseToGameState("level_001", listOf("#R#", "#r#"))

        assertEquals("level_001", state.levelId)
        assertEquals(BoardRotation.DEG_0, state.rotation)
        assertEquals(GameStatus.PLAYING, state.status)
        assertTrue(state.history.isEmpty())
        assertEquals(0, state.moveCount)
    }
}
