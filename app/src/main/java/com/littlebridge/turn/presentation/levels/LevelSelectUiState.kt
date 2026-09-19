package com.littlebridge.turn.presentation.levels

import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.ui.theme.WorldTheme

/**
 * Data-driven world-map state (doc §38 "Data-Driven UI"). Built entirely
 * in [LevelSelectViewModel] and delivered as one immutable snapshot so
 * the screen never touches repositories or per-level flows.
 */
data class MapUiState(
    val sections: List<WorldSection> = emptyList(),
    val nodeStates: Map<String, MapNodeState> = emptyMap(),
    val currentNodeId: String? = null,
    val currentWorldIndex: Int = 0,
    val completedLevels: Int = 0,
    val totalLevels: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = 0,
    val skipTokens: Int = 0,
    val isLoading: Boolean = true,
) {
    /** Progress fraction 0..1 across the whole campaign. */
    val campaignProgress: Float
        get() = if (totalLevels <= 0) 0f else completedLevels.toFloat() / totalLevels

    fun nodeState(levelId: String): MapNodeState = nodeStates[levelId] ?: MapNodeState()

    /**
     * True when [levelId] is the first locked level — the node itself is
     * locked AND its predecessor is reachable.  Skip tokens only work on
     * the frontier; deeper locked nodes can't jump the queue.
     */
    fun isFrontier(levelId: String): Boolean {
        val levelNum = levelId.removePrefix("level_").toIntOrNull() ?: return false
        if (levelNum <= 1) return false
        if (nodeState(levelId).isUnlocked) return false
        val prevId = "level_%03d".format(levelNum - 1)
        return nodeState(prevId).isUnlocked
    }
}

/** Per-level map status. */
data class MapNodeState(
    val isUnlocked: Boolean = false,
    val stars: Int = 0,
) {
    val isCompleted: Boolean get() = stars > 0
    val isPerfect: Boolean get() = stars == 3
}

/** One level node on the winding path (pure layout math, density-free). */
data class MapNode(
    val level: Level,
    val levelNumber: Int,
    val worldIndex: Int,
    val indexInWorld: Int,
    /** Horizontal offset factor in [-1, 1]; multiplied by path amplitude. */
    val xRatio: Float,
)

/** One world (chapter) region of the map. */
data class WorldSection(
    val theme: WorldTheme,
    val index: Int,
    val nodes: List<MapNode>,
    val completedCount: Int,
    val totalStars: Int,
    val comingSoon: Boolean = false,
) {
    val levelCount: Int get() = nodes.size
    val isComplete: Boolean get() = completedCount == levelCount && levelCount > 0
}
