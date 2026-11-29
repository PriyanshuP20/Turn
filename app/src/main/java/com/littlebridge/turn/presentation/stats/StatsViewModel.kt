package com.littlebridge.turn.presentation.stats

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.turn.R
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.achievement.Achievements
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.endless.EndlessRepository
import com.littlebridge.turn.data.level.LevelRepository
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

/** One world's progress bar model. */
data class WorldProgress(
    val index: Int,
    val solved: Int,
    val total: Int,
    val stars: Int,
    val maxStars: Int,
    val comingSoon: Boolean = false,
)

/**
 * Everything the "Your Journey" screen renders, folded into one immutable
 * snapshot (task 6.8). Loaded once on open — a stats page is a report, not
 * a live feed — so the hero animations always run against final numbers.
 */
data class StatsUiState(
    val isLoading: Boolean = true,
    val levelsSolved: Int = 0,
    val totalLevels: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = 0,
    val perfectLevels: Int = 0,
    val perfectRate: Int = 0,
    val worlds: List<WorldProgress> = emptyList(),
    val worldsCompleted: Int = 0,
    val totalTurns: Int = 0,
    val clockwise: Int = 0,
    val counterClockwise: Int = 0,
    val rotationBalance: Int? = null,
    val averageTurns: Int? = null,
    val skipTokens: Int = 0,
    val streakCurrent: Int = 0,
    val streakBest: Int = 0,
    val dailiesPlayed: Int = 0,
    /** Last 7 days of daily-puzzle completion, oldest first. */
    val weekCompleted: List<Boolean> = emptyList(),
    val endlessBest: Int = 0,
    val totalCoins: Int = 0,
    val unlockedAchievements: Int = 0,
    val totalAchievements: Int = 0,
    val unlockedIds: Set<String> = emptySet(),
    val rank: JourneyRank =
        JourneyRank(
            "🌱",
            R.string.journey_stats_rank_first_steps_title,
            R.string.journey_stats_rank_first_steps_subtitle,
        ),
    val style: ThinkingStyle =
        ThinkingStyle(
            "🔄",
            R.string.journey_stats_style_turner_title,
            R.string.journey_stats_style_turner_subtitle,
        ),
    val insight: JourneyInsight = JourneyInsight(R.string.journey_stats_insight_default),
)

class StatsViewModel(
    private val progressRepository: ProgressRepository,
    private val statsRepository: StatsRepository,
    private val dailyRepository: DailyRepository,
    private val endlessRepository: EndlessRepository,
    private val achievementRepository: AchievementRepository,
    private val levelRepository: LevelRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now()
            val progress = progressRepository.syncSnapshot()

            fun stars(levelId: String): Int = progress["${levelId}_stars"]?.let { runCatching { it.asInt() }.getOrDefault(0) } ?: 0

            fun completed(levelId: String): Boolean = progress["${levelId}_completed"]?.asString() == "true"

            val chapters = levelRepository.getLevelsByChapter()
            val playableWorlds =
                chapters.toSortedMap().map { (index, levels) ->
                    WorldProgress(
                        index = index,
                        solved = levels.count { completed(it.id) },
                        total = levels.size,
                        stars = levels.sumOf { stars(it.id) },
                        maxStars = levels.size * 3,
                    )
                }
            // Append coming-soon worlds (11–20) — no levels, not playable.
            val comingSoonWorlds =
                (playableWorlds.size + 1..20).map { i ->
                    WorldProgress(
                        index = i,
                        solved = 0,
                        total = 0,
                        stars = 0,
                        maxStars = 0,
                        comingSoon = true,
                    )
                }
            val worlds = playableWorlds + comingSoonWorlds

            val levelsSolved = playableWorlds.sumOf { it.solved }
            val totalStars = playableWorlds.sumOf { it.stars }
            val maxStars = playableWorlds.sumOf { it.maxStars }
            val perfectLevels =
                progress.entries.count {
                    it.key.endsWith("_stars") && runCatching { it.value.asInt() }.getOrDefault(0) == 3
                }
            val perfectRate = if (levelsSolved > 0) perfectLevels * 100 / levelsSolved else 0

            val totalTurns = statsRepository.totalTurns.first()
            val clockwise = statsRepository.clockwiseCount.first()
            val counterClockwise = statsRepository.counterClockwiseCount.first()
            val streak = dailyRepository.streakEndingAt(today.toEpochDay()).first()
            val unlocked = achievementRepository.unlocked.first()
            val endlessBest = endlessRepository.bestRun.first()

            _state.value =
                StatsUiState(
                    isLoading = false,
                    levelsSolved = levelsSolved,
                    totalLevels = playableWorlds.sumOf { it.total },
                    totalStars = totalStars,
                    maxStars = maxStars,
                    perfectLevels = perfectLevels,
                    perfectRate = perfectRate,
                    worlds = worlds,
                    worldsCompleted = playableWorlds.count { it.solved >= it.total && it.total > 0 },
                    totalTurns = totalTurns,
                    clockwise = clockwise,
                    counterClockwise = counterClockwise,
                    rotationBalance = rotationBalancePct(clockwise, counterClockwise),
                    averageTurns = averageTurns(totalTurns, levelsSolved),
                    skipTokens =
                        progress["skip_tokens"]
                            ?.let { runCatching { it.asInt() }.getOrDefault(0) } ?: 0,
                    streakCurrent = streak,
                    streakBest = maxOf(streak, dailyRepository.bestStreak.first()),
                    dailiesPlayed = dailyRepository.dailyPuzzlesPlayed.first(),
                    weekCompleted =
                        dailyRepository
                            .history(today.toEpochDay(), days = 7)
                            .first()
                            .map { it.completed },
                    endlessBest = endlessBest,
                    totalCoins = progressRepository.totalCoinsCollected.first(),
                    unlockedAchievements = unlocked.size,
                    totalAchievements = Achievements.ALL.size,
                    unlockedIds = unlocked,
                    rank = journeyRank(levelsSolved),
                    style =
                        thinkingStyle(
                            levelsSolved = levelsSolved,
                            perfectRate = perfectRate,
                            clockwise = clockwise,
                            counterClockwise = counterClockwise,
                            streak = streak,
                        ),
                    insight =
                        journeyInsight(
                            facts =
                                InsightFacts(
                                    totalTurns = totalTurns,
                                    perfectRate = perfectRate,
                                    streak = streak,
                                    endlessBest = endlessBest,
                                    levelsSolved = levelsSolved,
                                    unlockedAchievements = unlocked.size,
                                ),
                            daySeed = today.dayOfYear,
                        ),
                )
        }
    }
}

/**
 * Shared [StatsViewModel] wiring (repositories → factory). Used by every
 * host of the journey sections so the one-shot fold logic stays identical
 * wherever the report renders.
 */
@Composable
fun rememberStatsViewModel(): StatsViewModel {
    val context = LocalContext.current
    return viewModel(
        factory =
            remember {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        StatsViewModel(
                            progressRepository = ProgressRepository(context),
                            statsRepository = StatsRepository(context),
                            dailyRepository = DailyRepository(context),
                            endlessRepository = EndlessRepository(context),
                            achievementRepository = AchievementRepository(context),
                            levelRepository = LevelRepository(context),
                        ) as T
                }
            },
    )
}
