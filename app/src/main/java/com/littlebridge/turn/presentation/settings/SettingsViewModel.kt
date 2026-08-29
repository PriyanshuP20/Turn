package com.littlebridge.turn.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.data.secret.SecretRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Data-driven settings state (doc §38). One immutable snapshot combines
 * every preference plus a progress summary, so the screen renders from a
 * single source and every toggle reflects persisted state instantly.
 */
data class SettingsUiState(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val leftHanded: Boolean = false,
    val dailyRemindersEnabled: Boolean = false,
    val theme: String = "midnight",
    val selectedCharacter: String = "CLASSIC_BALL",
    val completedLevels: Int = 0,
    val totalStars: Int = 0,
    val completedWorlds: Int = 0,
    val skipTokens: Int = 0,
    val totalTurns: Int = 0,
    val isLoading: Boolean = true,
)

/** One-shot messages the screen surfaces as a toast/snackbar. */
sealed interface SettingsEvent {
    data object TutorialReset : SettingsEvent

    data object ProgressErased : SettingsEvent
}

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
    private val statsRepository: StatsRepository,
    private val dailyRepository: DailyRepository,
    private val endlessRepository: EndlessRepository,
    private val achievementRepository: AchievementRepository,
    private val secretRepository: SecretRepository,
) : ViewModel() {
    private val _events = MutableSharedFlow<SettingsEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SettingsEvent> = _events

    /** All preference flows folded into one snapshot (avoids deep nesting). */
    private val preferences =
        combine(
            combine(
                settingsRepository.soundEnabled,
                settingsRepository.hapticsEnabled,
                settingsRepository.reducedMotion,
                settingsRepository.highContrast,
            ) { sound, haptics, reducedMotion, highContrast ->
                listOf(sound, haptics, reducedMotion, highContrast)
            },
            combine(
                settingsRepository.leftHanded,
                settingsRepository.theme,
                settingsRepository.selectedCharacter,
                settingsRepository.dailyRemindersEnabled,
            ) { leftHanded, theme, character, dailyReminders ->
                listOf(leftHanded, theme, character, dailyReminders)
            },
        ) { feedback, rest ->
            PrefSnapshot(
                sound = feedback[0],
                haptics = feedback[1],
                reducedMotion = feedback[2],
                highContrast = feedback[3],
                leftHanded = rest[0] as Boolean,
                theme = rest[1] as String,
                character = rest[2] as String,
                dailyReminders = rest[3] as Boolean,
            )
        }

    /** Progress summary: levels, stars, worlds, tokens, turns. */
    private val progressSummary =
        combine(
            progressRepository.completedLevelNumbers,
            progressRepository.totalStars,
            progressRepository.skipTokens,
            statsRepository.totalTurns,
        ) { completed, stars, tokens, turns ->
            ProgressSummary(
                completedLevels = completed,
                totalStars = stars,
                completedWorlds = SettingsRepository.completedWorlds(completed),
                skipTokens = tokens,
                totalTurns = turns,
            )
        }

    val uiState: StateFlow<SettingsUiState> =
        combine(preferences, progressSummary) { prefs, progress ->
            SettingsUiState(
                soundEnabled = prefs.sound,
                hapticsEnabled = prefs.haptics,
                reducedMotion = prefs.reducedMotion,
                highContrast = prefs.highContrast,
                leftHanded = prefs.leftHanded,
                dailyRemindersEnabled = prefs.dailyReminders,
                theme = prefs.theme,
                selectedCharacter = prefs.character,
                completedLevels = progress.completedLevels.size,
                totalStars = progress.totalStars,
                completedWorlds = progress.completedWorlds,
                skipTokens = progress.skipTokens,
                totalTurns = progress.totalTurns,
                isLoading = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setSound(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setSoundEnabled(enabled)
        }

    fun setHaptics(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }

    fun setReducedMotion(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setReducedMotion(enabled)
        }

    fun setHighContrast(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setHighContrast(enabled)
        }

    fun setLeftHanded(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setLeftHanded(enabled)
        }

    fun setDailyReminders(enabled: Boolean) =
        viewModelScope.launch {
            settingsRepository.setDailyRemindersEnabled(enabled)
        }

    fun setTheme(theme: String) =
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }

    /** Replay the swipe tutorial on the next level (doc §11 tutorial). */
    fun resetTutorial() =
        viewModelScope.launch {
            settingsRepository.setRotateHintSeen(false)
            _events.tryEmit(SettingsEvent.TutorialReset)
        }

    /**
     * Erases ALL play data after confirmation: campaign levels, stars, skip
     * tokens, lifetime stats, daily history/streaks, endless best run,
     * achievements and the secret world. Settings and custom-created levels
     * are preserved.
     */
    fun resetProgress() =
        viewModelScope.launch {
            progressRepository.resetProgress()
            statsRepository.reset()
            dailyRepository.reset()
            endlessRepository.reset()
            achievementRepository.reset()
            secretRepository.reset()
            _events.tryEmit(SettingsEvent.ProgressErased)
        }

    private data class PrefSnapshot(
        val sound: Boolean,
        val haptics: Boolean,
        val reducedMotion: Boolean,
        val highContrast: Boolean,
        val leftHanded: Boolean,
        val dailyReminders: Boolean,
        val theme: String,
        val character: String,
    )

    private data class ProgressSummary(
        val completedLevels: Set<Int>,
        val totalStars: Int,
        val completedWorlds: Int,
        val skipTokens: Int,
        val totalTurns: Int,
    )
}

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
    private val statsRepository: StatsRepository,
    private val dailyRepository: DailyRepository,
    private val endlessRepository: EndlessRepository,
    private val achievementRepository: AchievementRepository,
    private val secretRepository: SecretRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(
            settingsRepository,
            progressRepository,
            statsRepository,
            dailyRepository,
            endlessRepository,
            achievementRepository,
            secretRepository,
        ) as T
    }
}
