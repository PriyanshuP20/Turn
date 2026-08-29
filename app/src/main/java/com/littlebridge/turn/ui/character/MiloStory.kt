package com.littlebridge.turn.ui.character

/**
 * Milo agency + story beats (doc #15).
 *
 * Milo is no longer cosmetic-only.  At key moments — level start, win,
 * stuck, first rotation — Milo offers a one-line narrative beat that
 * ties the mechanic to the world.  Beats are keyed by chapter and moment
 * so they don't repeat within a session.
 */
object MiloStory {
    enum class Moment { START, FIRST_TURN, WIN, STUCK, PERFECT, FAILED }

    /**
     * Returns a story beat for [chapterIndex] (0-based) at [moment].
     * Falls back to generic beats for unknown chapters.
     */
    fun beat(
        chapterIndex: Int,
        moment: Moment,
    ): String =
        when (moment) {
            Moment.START ->
                when (chapterIndex) {
                    0 -> "Milo watches the world wake. \"Turn it,\" they whisper."
                    1 -> "\"Stone remembers,\" Milo says. \"Find the cracks.\""
                    2 -> "\"Two paths. One turn. Think carefully.\""
                    3 -> "Milo counts the balls. \"Everyone moves together.\""
                    4 -> "Milo peers into the void. \"Don't look down.\""
                    5 -> "\"You've learned the world. Now use it.\""
                    6 -> "\"Ice forgets you were here. Keep moving.\""
                    7 -> "\"Switches hold the doors. Hold the switches.\""
                    8 -> "\"The world pushes back. Predict it.\""
                    9 -> "\"Every color has a home. Help them find it.\""
                    10 -> "\"Frost, gates, springs — all at once. Breathe.\""
                    else -> "\"This is it. Show me what you know.\""
                }
            Moment.FIRST_TURN ->
                when (chapterIndex) {
                    0 -> "Milo nods. \"Gravity is yours now.\""
                    else -> "Milo watches. \"The world obeys.\""
                }
            Moment.WIN ->
                when (chapterIndex) {
                    0 -> "Milo smiles. \"You turned the world.\""
                    else -> "Milo nods. \"Solved.\""
                }
            Moment.PERFECT -> "Milo's eyes widen. \"Flawless.\""
            Moment.STUCK -> "Milo tilts their head. \"Nothing falls here. Rotate.\""
            Moment.FAILED -> "Milo reaches out. \"Again. The world forgives.\""
        }
}
