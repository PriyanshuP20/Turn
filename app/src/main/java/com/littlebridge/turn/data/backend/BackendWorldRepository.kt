package com.littlebridge.turn.data.backend

/**
 * Backend-backed world repository.
 *
 * Fetches dynamic world definitions (themes, banners, backgrounds)
 * from the Render backend, allowing worlds to be configured at
 * runtime via the admin dashboard.
 *
 * Falls back to the local hardcoded world themes when the backend
 * is unreachable or has no worlds configured.
 */
class BackendWorldRepository(
    private val client: BackendClient,
) {
    /** Set after construction to enable preloaded cache lookups (avoids circular DI). */
    var preloader: BackendPreloader? = null

    private var cachedWorlds: List<BackendWorld>? = null
    private var cacheTime: Long = 0L
    private val cacheTtlMs = 10 * 60 * 1000L // 10 minutes

    /** Get all worlds from preloaded cache, backend, or fall back to local defaults. */
    suspend fun getAllWorlds(): List<BackendWorld> {
        // Use preloaded data if available
        preloader?.let { if (it.isReady && it.worlds.isNotEmpty()) return it.worlds }

        val now = System.currentTimeMillis()
        val cached = cachedWorlds
        if (cached != null && now - cacheTime < cacheTtlMs) {
            return cached
        }

        val response = client.get("/worlds")
        val worlds = client.decode<List<BackendWorld>>(response)

        if (!worlds.isNullOrEmpty()) {
            cachedWorlds = worlds
            cacheTime = now
            return worlds
        }

        // Fallback: 10 active worlds (1-10) + 10 coming-soon (11-20)
        return (1..20).map { num ->
            BackendWorld(
                id = num,
                worldNumber = num,
                themeName = "World $num",
                bannerUrl = null,
                backgroundUrl = null,
                levelStart = (num - 1) * 10 + 1,
                levelEnd = num * 10,
                comingSoon = num > 10,
                sortOrder = num,
                isActive = num <= 10,
            )
        }
    }

    /** Get active (non-coming-soon) worlds only. */
    suspend fun getActiveWorlds(): List<BackendWorld> =
        getAllWorlds().filter { it.isActive && !it.comingSoon }

    /** Get coming-soon worlds. */
    suspend fun getComingSoonWorlds(): List<BackendWorld> =
        getAllWorlds().filter { it.comingSoon }

    /** Force refresh on next access. */
    fun invalidateCache() {
        cachedWorlds = null
        cacheTime = 0L
    }
}
