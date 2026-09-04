package com.littlebridge.turn.data.backend

import com.littlebridge.turn.ui.character.CharacterId

/**
 * Backend-backed character repository.
 *
 * Fetches dynamic character definitions from the Render backend,
 * allowing characters to be added/updated at runtime.
 *
 * Falls back to the local CharacterId enum when the backend is
 * unreachable or has no characters configured.
 */
class BackendCharacterRepository(
    private val client: BackendClient,
) {
    /** Set after construction to enable preloaded cache lookups (avoids circular DI). */
    var preloader: BackendPreloader? = null

    private var cachedCharacters: List<BackendCharacter>? = null
    private var cacheTime: Long = 0L
    private val cacheTtlMs = 10 * 60 * 1000L // 10 minutes

    /** Get all characters from preloaded cache, backend, or fall back to local enum. */
    suspend fun getAllCharacters(): List<BackendCharacter> {
        // Use preloaded data if available
        preloader?.let { if (it.isReady && it.characters.isNotEmpty()) return it.characters }

        val now = System.currentTimeMillis()
        val cached = cachedCharacters
        if (cached != null && now - cacheTime < cacheTtlMs) {
            return cached
        }

        val response = client.get("/characters")
        val chars = client.decode<List<BackendCharacter>>(response)

        if (!chars.isNullOrEmpty()) {
            cachedCharacters = chars
            cacheTime = now
            return chars
        }

        // Fallback to local enum defaults
        return CharacterId.entries.map { it.toBackendCharacter() }
    }

    /** Check if a character is free (no ad or premium required). */
    suspend fun isCharacterFree(characterId: String): Boolean {
        val chars = getAllCharacters()
        return chars.find { it.id == characterId }?.unlockType == "free"
    }

    /** Check if a character requires premium to unlock. */
    suspend fun isCharacterPremium(characterId: String): Boolean {
        val chars = getAllCharacters()
        return chars.find { it.id == characterId }?.unlockType == "premium"
    }

    /** Check if a character requires a rewarded ad to unlock. */
    suspend fun isCharacterAdUnlock(characterId: String): Boolean {
        val chars = getAllCharacters()
        return chars.find { it.id == characterId }?.unlockType == "rewarded_ad"
    }

    /** Force refresh on next access. */
    fun invalidateCache() {
        cachedCharacters = null
        cacheTime = 0L
    }

    private fun CharacterId.toBackendCharacter(): BackendCharacter =
        BackendCharacter(
            id = name,
            name = name,
            displayName = name.replace("_", " ").lowercase(),
            spriteUrl = null,
            unlockType = if (unlocked) "free" else "rewarded_ad",
            cost = if (unlocked) 0 else 1,
            sortOrder = ordinal,
            isActive = true,
        )
}
