package com.littlebridge.turn.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.data.backend.BackendLevelRepository
import com.littlebridge.turn.data.backend.BackendWorldRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.ui.theme.worldThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

private const val LEVELS_PER_CHAPTER = 10
private const val PLAYABLE_WORLDS = 10

/**
 * Single source of truth for the world map (doc §38). All per-level
 * DataStore flows are combined into ONE [MapUiState] snapshot, so the UI
 * recomposes once per meaningful change instead of once per collector.
 *
 * Uses [BackendLevelRepository] for dynamic campaign levels (falls back
 * to local assets) and [BackendWorldRepository] for dynamic world
 * definitions (falls back to local themes).
 */
class LevelSelectViewModel(
    private val levelRepository: LevelRepository,
    private val progressRepository: ProgressRepository,
    private val backendLevelRepository: BackendLevelRepository? = null,
    private val backendWorldRepository: BackendWorldRepository? = null,
) : ViewModel() {
    private var allLevels: List<Level> = emptyList()

    /**
     * Loads the level list once (IO), then emits a live map of
     * levelId → [MapNodeState]. Every per-level progress + unlock flow
     * shares the underlying DataStore state flow, so collectors are cheap;
     * the transform runs off the main thread's critical path in the
     * combine pipeline and updates propagate as one emission.
     */
    private val nodeStatesFlow: Flow<Map<String, MapNodeState>> =
        flow {
            if (allLevels.isEmpty()) {
                allLevels = withContext(Dispatchers.IO) {
                    backendLevelRepository?.getAllLevels() ?: levelRepository.getAllLevels()
                }
            }
            emitAll(
                combine(
                    allLevels.map { level ->
                        combine(
                            progressRepository.getLevelProgress(level.id),
                            progressRepository.isLevelUnlocked(level.id),
                        ) { progress, unlocked ->
                            level.id to MapNodeState(unlocked, progress.stars)
                        }
                    },
                ) { pairs -> pairs.toMap() },
            )
        }

    val uiState: StateFlow<MapUiState> =
        combine(
            progressRepository.skipTokens,
            nodeStatesFlow,
        ) { tokens, nodeStates ->
            buildState(tokens, nodeStates)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState(isLoading = true))

    private fun buildState(
        skipTokens: Int,
        nodeStates: Map<String, MapNodeState>,
    ): MapUiState {
        val visibleLevels = allLevels
        val visibleIds = visibleLevels.mapTo(HashSet()) { it.id }
        val states = nodeStates.filterKeys { it in visibleIds }

        val sections =
            visibleLevels.chunked(LEVELS_PER_CHAPTER).mapIndexed { index, levels ->
                val nodes =
                    levels.mapIndexed { i, level ->
                        val globalIndex = index * LEVELS_PER_CHAPTER + i
                        val phase = globalIndex * 0.85f + index * 0.4f
                        val xRatio = sin(phase * PI / 3.2).toFloat() * 0.85f
                        MapNode(
                            level = level,
                            levelNumber =
                                level.id.removePrefix("level_").toIntOrNull()
                                    ?: (globalIndex + 1),
                            worldIndex = index,
                            indexInWorld = i,
                            xRatio = xRatio,
                        )
                    }
                WorldSection(
                    theme = worldThemes.getOrElse(index) { worldThemes.last() },
                    index = index,
                    nodes = nodes,
                    completedCount = nodes.count { states[it.level.id]?.isCompleted == true },
                    totalStars = nodes.sumOf { states[it.level.id]?.stars ?: 0 },
                )
            }

        // Append "Coming Soon" worlds (11–20) — no level nodes, not playable.
        val comingSoonSections =
            (PLAYABLE_WORLDS until worldThemes.size).map { i ->
                WorldSection(
                    theme = worldThemes[i],
                    index = i,
                    nodes = emptyList(),
                    completedCount = 0,
                    totalStars = 0,
                    comingSoon = true,
                )
            }

        val allSections = sections + comingSoonSections

        // Current node = first unlocked level with no stars yet; when the
        // campaign is finished, stand on the last level.
        val currentNode =
            visibleLevels.firstOrNull {
                val s = states[it.id]
                s?.isUnlocked == true && !s.isCompleted
            } ?: visibleLevels.lastOrNull()

        val currentWorldIndex =
            currentNode?.let { node ->
                sections.indexOfFirst { sec -> sec.nodes.any { it.level.id == node.id } }
            }?.takeIf { it >= 0 } ?: 0

        return MapUiState(
            sections = allSections,
            nodeStates = states,
            currentNodeId = currentNode?.id,
            currentWorldIndex = currentWorldIndex,
            completedLevels = states.values.count { it.isCompleted },
            totalLevels = visibleLevels.size,
            totalStars = states.values.sumOf { it.stars },
            maxStars = visibleLevels.size * 3,
            skipTokens = skipTokens,
            isLoading = false,
        )
    }

    /** Spend a skip token on a locked level (doc #9 branching progression). */
    fun skipLevel(
        levelId: String,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(progressRepository.skipLevel(levelId))
        }
    }
}

class LevelSelectViewModelFactory(
    private val levelRepository: LevelRepository,
    private val progressRepository: ProgressRepository,
    private val backendLevelRepository: BackendLevelRepository? = null,
    private val backendWorldRepository: BackendWorldRepository? = null,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LevelSelectViewModel(
            levelRepository,
            progressRepository,
            backendLevelRepository,
            backendWorldRepository,
        ) as T
    }
}
