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
    WISP("Wisp", false),
    SPROUT("Sprout", false),
    BOUNCE("Bo", false),
    MAGMA("Magma", false),
    FROST("Frost", false),
    GLOOP("Gloop", false),
    NOVA("Nova", false),
    UMBRA("Umbra", false),
    BIT("Bit", false),
    BUMBLE("Bumble", false),
    BUBBLES("Bubbles", false),
    ASTRA("Astra", false),
    ;

    companion object {
        fun from(raw: String?): CharacterId = entries.firstOrNull { it.name == raw } ?: CLASSIC_BALL
    }
}
