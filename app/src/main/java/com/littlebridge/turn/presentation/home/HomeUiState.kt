package com.littlebridge.turn.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.theme.worldThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Data-driven home screen state (doc §38 "Data-Driven UI"). Nothing is
 * hard-coded into the UI — every value is read from real player state so
 * the home screen adapts to new and returning players.
 */
data class HomeUiState(
    val hasProgress: Boolean = false,
    val currentLevelNumber: Int = 1,
    val currentLevelId: String = "level_001",
    val currentWorldIndex: Int = 0,
    val currentWorldName: String = "FIRST LIGHT",
    val currentWorldSubtitle: String = "The world wakes. Gravity is yours.",
    val totalLevels: Int = 61,
    val completedLevels: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = 183,
    val selectedCharacter: String = "CLASSIC_BALL",
    val dailyAvailable: Boolean = true,
    val dailyCompletedToday: Boolean = false,
    val dailyStreak: Int = 0,
    val isLoading: Boolean = true,
) {
    /** Progress fraction 0..1 across the whole campaign. */
    val campaignProgress: Float
        get() = if (totalLevels <= 0) 0f else completedLevels.toFloat() / totalLevels

    /** Stars collected as a fraction of the maximum possible. */
    val starProgress: Float
        get() = if (maxStars <= 0) 0f else totalStars.toFloat() / maxStars
}

class HomeViewModel(
    private val progressRepository: ProgressRepository,
    private val levelRepository: LevelRepository,
    private val settingsRepository: SettingsRepository,
    private val dailyRepository: DailyRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Today's daily, in the device's local time zone.
    private val todayEpochDay = LocalDate.now().toEpochDay()

    init {
        // Load level count on a background thread — getAllLevels() reads
        // 61 JSON files from assets and must NOT block the main thread.
        viewModelScope.launch {
            val totalLevels =
                withContext(Dispatchers.IO) {
                    levelRepository.getAllLevels().size
                }
            val maxStars = totalLevels * 3

            combine(
                progressRepository.completedLevelNumbers,
                progressRepository.totalStars,
                settingsRepository.selectedCharacter,
                dailyRepository.getResult(todayEpochDay),
                dailyRepository.streakEndingAt(todayEpochDay),
            ) { completed, totalStars, character, dailyEntry, streak ->
                val completedCount = completed.size

                // Current level = first incomplete level; if everything is
                // done, point at the final level so CONTINUE still works.
                val currentLevelNumber =
                    (1..totalLevels).firstOrNull { it !in completed }
                        ?: totalLevels
                val currentLevelId = "level_%03d".format(currentLevelNumber)
                val worldIndex = SettingsRepository.worldIndexOf(currentLevelNumber)
                val world = worldThemes.getOrNull(worldIndex)

                HomeUiState(
                    hasProgress = completedCount > 0,
                    currentLevelNumber = currentLevelNumber,
                    currentLevelId = currentLevelId,
                    currentWorldIndex = worldIndex,
                    currentWorldName = world?.name ?: "FIRST LIGHT",
                    currentWorldSubtitle =
                        world?.subtitle
                            ?: "The world wakes. Gravity is yours.",
                    totalLevels = totalLevels,
                    completedLevels = completedCount,
                    totalStars = totalStars,
                    maxStars = maxStars,
                    selectedCharacter = character,
                    dailyAvailable = !dailyEntry.completed,
                    dailyCompletedToday = dailyEntry.completed,
                    dailyStreak = streak,
                    isLoading = false,
                )
            }.collect { _uiState.value = it }
        }
    }
}

class HomeViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val levelRepository: LevelRepository,
    private val settingsRepository: SettingsRepository,
    private val dailyRepository: DailyRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(
            progressRepository,
            levelRepository,
            settingsRepository,
            dailyRepository,
        ) as T
    }
}
