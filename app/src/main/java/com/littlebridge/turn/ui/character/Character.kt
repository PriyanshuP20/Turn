package com.littlebridge.turn.ui.character

/**
 * The Character System (doc: "Character PRD 2").
 *
 * Characters are visual representations of the same gameplay object —
 * the engine sees an identical ball every time; only the renderer swaps.
 * Every character is mechanically identical, forever (doc: cosmetics-only).
 */
enum class CharacterId(val displayName: String, val unlocked: Boolean) {
    CLASSIC_BALL("Classic", true),
    MILO("Milo", true),
    // Future collection slots (doc: locked slots create quiet curiosity).
    WISP("Wisp", false),
    SPROUT("Sprout", false);

    companion object {
        fun from(raw: String?): CharacterId =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_BALL
    }
}
