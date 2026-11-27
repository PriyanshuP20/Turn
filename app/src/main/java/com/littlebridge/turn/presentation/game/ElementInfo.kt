package com.littlebridge.turn.presentation.game

import androidx.compose.ui.graphics.Color
import com.littlebridge.turn.domain.model.Board
import com.littlebridge.turn.domain.model.TileType

/**
 * Catalog of every board element with a short, player-facing description
 * and a representative color. Used by:
 *  - [ElementInfoDialog] — the info icon popup listing elements in the current level.
 *  - [NewElementDialog] — the auto-shown tutorial popup when a level first
 *    introduces an element the player has never encountered before.
 *
 * Only "special" elements are listed — walls, empty tiles, balls, and targets
 * are considered baseline and are not explained.
 */
enum class ElementInfo(
    val symbol: String,
    val displayName: String,
    val shortDescription: String,
    val accentColor: Color,
    val tileTypes: Set<TileType>,
) {
    HOLE(
        symbol = "O",
        displayName = "Hole",
        shortDescription = "A dark void. Balls that roll into a hole fall off the board and are lost.",
        accentColor = Color(0xFF1A0A2A),
        tileTypes = setOf(TileType.HOLE),
    ),
    ICE(
        symbol = "I",
        displayName = "Ice",
        shortDescription = "A slippery surface. Balls slide across ice without stopping until they hit a wall or solid tile.",
        accentColor = Color(0xFF80C0F0),
        tileTypes = setOf(TileType.ICE),
    ),
    SWITCH(
        symbol = "S",
        displayName = "Switch",
        shortDescription = "A pressure plate. When a ball rolls over it, linked doors open.",
        accentColor = Color(0xFFE8A030),
        tileTypes = setOf(TileType.SWITCH),
    ),
    DOOR(
        symbol = "D",
        displayName = "Door",
        shortDescription = "A barred gate that blocks movement. Opens when its linked switch is pressed.",
        accentColor = Color(0xFFD4A830),
        tileTypes = setOf(TileType.DOOR),
    ),
    COIN(
        symbol = "C",
        displayName = "Coin",
        shortDescription = "A shiny collectible. Balls pass through — collect all coins for a perfect run.",
        accentColor = Color(0xFFFFD040),
        tileTypes = setOf(TileType.COIN),
    ),
    PORTAL(
        symbol = "P",
        displayName = "Portal",
        shortDescription = "A swirling gateway. A ball entering one portal teleports to the matching portal exit.",
        accentColor = Color(0xFF00D0FF),
        tileTypes = setOf(TileType.PORTAL),
    ),
    MAGNET(
        symbol = "M",
        displayName = "Magnet",
        shortDescription = "Pulls the nearest ball one cell toward it before gravity acts each turn.",
        accentColor = Color(0xFFE02020),
        tileTypes = setOf(TileType.MAGNET),
    ),
    WIND(
        symbol = "^v<>",
        displayName = "Wind",
        shortDescription = "A directional current that pushes balls one cell in its direction before gravity acts.",
        accentColor = Color(0xFF00E060),
        tileTypes = setOf(TileType.WIND_UP, TileType.WIND_DOWN, TileType.WIND_LEFT, TileType.WIND_RIGHT),
    ),
    ;

    companion object {
        /** All special elements that appear on the board (excluding walls, empty, targets). */
        val ALL: List<ElementInfo> = entries.toList()

        /**
         * Returns the set of [ElementInfo] elements present in the given [board].
         * Only tiles that have a matching [ElementInfo] entry are considered.
         */
        fun elementsInBoard(board: Board): Set<ElementInfo> {
            val presentTypes = board.tiles.map { it.type }.toSet()
            return ALL.filter { info ->
                info.tileTypes.any { it in presentTypes }
            }.toSet()
        }

        /**
         * Returns the subset of [newElements] that are NOT in [alreadySeen].
         * Used to determine which elements to introduce via tutorial dialog.
         */
        fun newElements(
            newElements: Set<ElementInfo>,
            alreadySeen: Set<String>,
        ): Set<ElementInfo> = newElements.filter { it.name !in alreadySeen }.toSet()
    }
}
