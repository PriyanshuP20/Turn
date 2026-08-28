package com.littlebridge.turn.ui.character

/**
 * The Character System (doc: "Character PRD 2").
 *
 * Characters are visual representations of the same gameplay object —
 * the engine sees an identical ball every time; only the renderer swaps.
 * Every character is mechanically identical, forever (doc: cosmetics-only).
 *
 * The full 14-character roster (task: "12 new characters"): each entry has
 * a [persona] — body shape, face, accessory, trail and squash/wobble/bob
 * physics — rendered by `CharacterRenderer`. Identity colors only apply in
 * portraits and on neutral balls; in-game the ball's color coding always
 * wins so target matching stays readable.
 */
enum class CharacterId(val displayName: String, val unlocked: Boolean) {
    CLASSIC_BALL("Classic", true),
    MILO("Milo", true),
    WISP("Wisp", true),
    SPROUT("Sprout", true),
    BOUNCE("Bo", true),
    MAGMA("Magma", true),
    FROST("Frost", true),
    GLOOP("Gloop", true),
    NOVA("Nova", true),
    UMBRA("Umbra", true),
    BIT("Bit", true),
    BUMBLE("Bumble", true),
    BUBBLES("Bubbles", true),
    ASTRA("Astra", true);

    companion object {
        fun from(raw: String?): CharacterId =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_BALL
    }
}
