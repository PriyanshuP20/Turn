package com.littlebridge.turn.ui.character

import androidx.annotation.StringRes
import com.littlebridge.turn.R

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
enum class CharacterId(
    @StringRes val nameRes: Int,
    val unlocked: Boolean,
) {
    CLASSIC_BALL(R.string.character_name_classic, true),
    MILO(R.string.character_name_milo, true),
    WISP(R.string.character_name_wisp, false),
    SPROUT(R.string.character_name_sprout, false),
    BOUNCE(R.string.character_name_bounce, false),
    MAGMA(R.string.character_name_magma, false),
    FROST(R.string.character_name_frost, false),
    GLOOP(R.string.character_name_gloop, false),
    NOVA(R.string.character_name_nova, false),
    UMBRA(R.string.character_name_umbra, false),
    BIT(R.string.character_name_bit, false),
    BUMBLE(R.string.character_name_bumble, false),
    BUBBLES(R.string.character_name_bubbles, false),
    ASTRA(R.string.character_name_astra, false),
    ;

    companion object {
        fun from(raw: String?): CharacterId = entries.firstOrNull { it.name == raw } ?: CLASSIC_BALL
    }
}
