package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.domain.model.TileType
import com.littlebridge.turn.presentation.game.ElementInfo
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.File

class ElementMatchTest {
    @Test
    fun `verify showcase elements match dialog`() {
        val file = File("src/main/assets/levels/level_001.json")
        val json =
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
        val level = json.decodeFromString<com.littlebridge.turn.domain.model.Level>(file.readText())
        val parsed = LevelParser.parse(level.tiles)

        println("=== BOARD TILE TYPES ===")
        val typeCounts = parsed.board.tiles.groupBy { it.type }.mapValues { it.value.size }
        for ((type, count) in typeCounts) {
            println("  $type: $count")
        }

        println("\n=== ELEMENTS DETECTED BY ElementInfo.elementsInBoard ===")
        val elements = ElementInfo.elementsInBoard(parsed.board)
        for (e in elements.sortedBy { it.ordinal }) {
            println("  ${e.name}: nameRes=${e.nameRes} — matches tiles: ${e.tileTypes}")
        }

        println("\n=== SPECIAL TILE TYPES IN BOARD ===")
        val specialTypes =
            parsed.board.tiles.map { it.type }.toSet()
                .filter { it != TileType.EMPTY && it != TileType.WALL }
        for (t in specialTypes) {
            val matched = ElementInfo.ALL.any { info -> t in info.tileTypes }
            println("  $t -> matched by ElementInfo: $matched")
        }
    }
}
