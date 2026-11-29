package com.littlebridge.turn.presentation.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.littlebridge.turn.R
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
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    val accentColor: Color,
    val tileTypes: Set<TileType>,
) {
    HOLE(
        symbol = "O",
        nameRes = R.string.element_name_hole,
        descriptionRes = R.string.element_desc_hole,
        accentColor = Color(0xFF1A0A2A),
        tileTypes = setOf(TileType.HOLE),
    ),
    ICE(
        symbol = "I",
        nameRes = R.string.element_name_ice,
        descriptionRes = R.string.element_desc_ice,
        accentColor = Color(0xFF80C0F0),
        tileTypes = setOf(TileType.ICE),
    ),
    SWITCH(
        symbol = "S",
        nameRes = R.string.element_name_switch,
        descriptionRes = R.string.element_desc_switch,
        accentColor = Color(0xFFE8A030),
        tileTypes = setOf(TileType.SWITCH),
    ),
    DOOR(
        symbol = "D",
        nameRes = R.string.element_name_door,
        descriptionRes = R.string.element_desc_door,
        accentColor = Color(0xFFD4A830),
        tileTypes = setOf(TileType.DOOR),
    ),
    COIN(
        symbol = "C",
        nameRes = R.string.element_name_coin,
        descriptionRes = R.string.element_desc_coin,
        accentColor = Color(0xFFFFD040),
        tileTypes = setOf(TileType.COIN),
    ),
    PORTAL(
        symbol = "P",
        nameRes = R.string.element_name_portal,
        descriptionRes = R.string.element_desc_portal,
        accentColor = Color(0xFF00D0FF),
        tileTypes = setOf(TileType.PORTAL),
    ),
    MAGNET(
        symbol = "M",
        nameRes = R.string.element_name_magnet,
        descriptionRes = R.string.element_desc_magnet,
        accentColor = Color(0xFFE02020),
        tileTypes = setOf(TileType.MAGNET),
    ),
    WIND(
        symbol = "^v<>",
        nameRes = R.string.element_name_wind,
        descriptionRes = R.string.element_desc_wind,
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
            return ALL
                .filter { info ->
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
