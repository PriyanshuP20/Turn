package com.littlebridge.turn.data.backend

import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json

/**
 * Backend-backed campaign level repository.
 *
 * Fetches dynamic campaign levels from the Render backend, allowing
 * levels to be added/updated at runtime without an app update.
 *
 * Falls back to the local asset-based LevelRepository when the
 * backend is unreachable or has no levels configured.
 */
class BackendLevelRepository(
    private val client: BackendClient,
    private val localLevelRepository: LevelRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** Set after construction to enable preloaded cache lookups (avoids circular DI). */
    var preloader: BackendPreloader? = null

    private var cachedBackendLevels: List<Level>? = null
    private var cacheTime: Long = 0L
    private val cacheTtlMs = 10 * 60 * 1000L // 10 minutes

    /**
     * Get all campaign levels.
     *
     * Uses preloaded data if available (zero API calls).
     * Otherwise tries the backend, then falls back to local assets.
     */
    suspend fun getAllLevels(): List<Level> {
        // Use preloaded data if available
        preloader?.let { if (it.isReady && it.levels.isNotEmpty()) return it.levels }

        val now = System.currentTimeMillis()
        val cached = cachedBackendLevels
        if (cached != null && now - cacheTime < cacheTtlMs) {
            return cached
        }

        val response = client.get("/levels")
        val backendLevels = client.decode<List<BackendCampaignLevel>>(response)

        if (!backendLevels.isNullOrEmpty()) {
            val parsed = backendLevels.mapNotNull { it.toLevel() }
            if (parsed.isNotEmpty()) {
                cachedBackendLevels = parsed
                cacheTime = now
                return parsed
            }
        }

        // Fallback to local
        return localLevelRepository.getAllLevels()
    }

    /** Get a specific level by ID. Uses preloaded cache first, then backend, then local. */
    suspend fun getLevelById(id: String): Level? {
        // Use preloaded data if available
        preloader?.let { if (it.isReady) it.getLevelById(id)?.let { l -> return l } }

        // Check cache first
        val cached = cachedBackendLevels
        if (cached != null) {
            val match = cached.find { it.id == id }
            if (match != null) return match
        }

        // Try backend
        val response = client.get("/levels/$id")
        val backendLevel = client.decode<BackendCampaignLevel>(response)?.toLevel()
        if (backendLevel != null) return backendLevel

        // Fallback to local
        return localLevelRepository.getLevelById(id)
    }

    /** Validate a level JSON via the backend. */
    suspend fun validateLevel(levelJson: String): LevelValidationResponse? {
        val request = LevelValidationRequest(levelJson = levelJson)
        val response = client.post("/levels/validate", client.encode(request))
        return client.decode(response)
    }

    /** Force refresh on next access. */
    fun invalidateCache() {
        cachedBackendLevels = null
        cacheTime = 0L
    }

    private fun BackendCampaignLevel.toLevel(): Level? =
        runCatching {
            json.decodeFromString(Level.serializer(), levelJson)
        }.getOrNull()
}
