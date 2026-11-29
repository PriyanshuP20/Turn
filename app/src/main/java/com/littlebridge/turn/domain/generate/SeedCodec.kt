package com.littlebridge.turn.domain.generate

/**
 * Shareable puzzle seeds (doc: "Puzzle Seeds", "Can You Beat This?").
 * A seed renders as a short copyable code; entering the code rebuilds
 * the exact same generated puzzle — no accounts needed.
 */
object SeedCodec {
    private val CLEAN = Regex("[^A-Z0-9]")

    fun encode(seed: Long): String = seed.toString(36).uppercase()

    fun decode(code: String): Long? =
        code
            .trim()
            .replace(CLEAN, "")
            .uppercase()
            .takeIf { it.isNotEmpty() }
            ?.toLongOrNull(36)
}
