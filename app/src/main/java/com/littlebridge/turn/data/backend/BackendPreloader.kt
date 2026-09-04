package com.littlebridge.turn.data.backend

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import com.littlebridge.turn.domain.model.Level
import java.util.concurrent.atomic.AtomicInteger

/**
 * Preloads all static backend data at app startup so screens can
 * read from cache with zero runtime API calls.
 *
 * Data loaded:
 * - Campaign levels (dynamic, falls back to local assets)
 * - Characters (dynamic, falls back to local enum)
 * - Worlds (dynamic, falls back to local defaults)
 * - Ad config (per-placement enabled flags + cooldowns)
 * - Premium config (feature flags + product IDs)
 *
 * All fetches run in parallel. If any fetch fails, that data
 * falls back to local defaults and the app continues.
 */
class BackendPreloader(
    private val backendLevelRepository: BackendLevelRepository,
    private val backendCharacterRepository: BackendCharacterRepository,
    private val backendWorldRepository: BackendWorldRepository,
    private val backendConfigRepository: BackendConfigRepository,
) {
    sealed interface PreloadState {
        data object Idle : PreloadState
        data class Loading(val progress: Float) : PreloadState
        data object Ready : PreloadState
        data object Failed : PreloadState
    }

    private val _state = MutableStateFlow<PreloadState>(PreloadState.Idle)
    val state: StateFlow<PreloadState> = _state.asStateFlow()

    // Cached data — populated after preload completes
    var levels: List<Level> = emptyList()
        private set

    var characters: List<BackendCharacter> = emptyList()
        private set

    var worlds: List<BackendWorld> = emptyList()
        private set

    var adConfigs: List<BackendAdConfig> = emptyList()
        private set

    var premiumConfigs: Map<String, String> = emptyMap()
        private set

    var worldAssets: Map<Int, WorldAssets> = emptyMap()
        private set

    /** True if preload has completed successfully at least once. */
    val isReady: Boolean get() = _state.value is PreloadState.Ready

    /**
     * Fetch all static data in parallel. Safe to call again to refresh.
     * Times out gracefully — individual fetch failures use local fallbacks.
     * Skips re-fetching if already ready (e.g., after rotation).
     */
    suspend fun preload() = withContext(Dispatchers.IO) {
        // Skip if already ready — avoids re-fetching after rotation
        if (isReady) return@withContext
        _state.value = PreloadState.Loading(0f)

        var completed = AtomicInteger(0)
        fun reportProgress() {
            _state.value = PreloadState.Loading(completed.incrementAndGet() / 6f)
        }

        runCatching {
            coroutineScope {
                val levelsDeferred = async {
                    runCatching { backendLevelRepository.getAllLevels() }
                        .getOrDefault(emptyList())
                        .also { reportProgress() }
                }
                val charactersDeferred = async {
                    runCatching { backendCharacterRepository.getAllCharacters() }
                        .getOrDefault(emptyList())
                        .also { reportProgress() }
                }
                val worldsDeferred = async {
                    runCatching { backendWorldRepository.getAllWorlds() }
                        .getOrDefault(emptyList())
                        .also { reportProgress() }
                }
                val adConfigsDeferred = async {
                    runCatching { backendConfigRepository.getAdConfigs() }
                        .getOrDefault(emptyList())
                        .also { reportProgress() }
                }
                val premiumConfigsDeferred = async {
                    runCatching { backendConfigRepository.getPremiumConfigs() }
                        .getOrDefault(emptyMap())
                        .also { reportProgress() }
                }

                levels = levelsDeferred.await()
                characters = charactersDeferred.await()
                worlds = worldsDeferred.await()
                adConfigs = adConfigsDeferred.await()
                premiumConfigs = premiumConfigsDeferred.await()

                // Build world assets map from worlds data
                worldAssets = worlds.associate { world ->
                    (world.worldNumber - 1) to WorldAssets(
                        bannerUrl = world.bannerUrl,
                        backgroundUrl = world.backgroundUrl,
                    )
                }
                reportProgress()
            }
        }

        _state.value = if (levels.isNotEmpty()) PreloadState.Ready else PreloadState.Failed
    }

    /** Get world assets for a 0-based world index. */
    fun getWorldAssets(worldIndex: Int): WorldAssets? = worldAssets[worldIndex]

    /** Get a specific level by ID from preloaded cache. */
    fun getLevelById(id: String): Level? = levels.find { it.id == id }

    /** Get ad config for a placement from preloaded cache. */
    fun getAdConfig(placement: String): BackendAdConfig? =
        adConfigs.find { it.placement == placement }

    /** Get premium config value from preloaded cache. */
    fun getPremiumValue(key: String): String? = premiumConfigs[key]
}
