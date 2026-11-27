package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.TileType
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.File

class ShowcaseDebugTest {
    @Test
    fun `debug showcase level tiles`() {
        val file = File("src/main/assets/levels/level_001.json")
        val json =
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
        val level = json.decodeFromString<com.littlebridge.turn.domain.model.Level>(file.readText())
        val parsed = LevelParser.parse(level.tiles)

        println("=== SHOWCASE DEBUG ===")
        println("Board: ${parsed.board.rows}x${parsed.board.columns}")
        println("Total tiles: ${parsed.board.tiles.size}")

        // Count each tile type
        val typeCounts = parsed.board.tiles.groupBy { it.type }.mapValues { it.value.size }
        for ((type, count) in typeCounts) {
            println("  $type: $count")
        }

        // Find specific tiles
        for (tile in parsed.board.tiles) {
            if (tile.type == TileType.SWITCH) {
                println("  SWITCH found at row=${tile.position.row}, col=${tile.position.column}")
            }
            if (tile.type == TileType.WIND_UP) {
                println("  WIND_UP found at row=${tile.position.row}, col=${tile.position.column}")
            }
            if (tile.type == TileType.WIND_DOWN) {
                println("  WIND_DOWN found at row=${tile.position.row}, col=${tile.position.column}")
            }
            if (tile.type == TileType.DOOR) {
                println("  DOOR found at row=${tile.position.row}, col=${tile.position.column}")
            }
            if (tile.type == TileType.COIN) {
                println("  COIN found at row=${tile.position.row}, col=${tile.position.column}")
            }
            if (tile.type == TileType.ICE) {
                println("  ICE found at row=${tile.position.row}, col=${tile.position.column}")
            }
        }
    }
}
