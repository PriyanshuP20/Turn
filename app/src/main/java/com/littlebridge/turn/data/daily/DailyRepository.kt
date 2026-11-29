package com.littlebridge.turn.data.daily

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.data.sync.SyncEntry
import com.littlebridge.turn.data.sync.applySyncEntries
import com.littlebridge.turn.data.sync.toSyncEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dailyStore: DataStore<Preferences> by preferencesDataStore(name = "turn_daily")

data class DailyEntry(
    val epochDay: Long,
    val completed: Boolean,
    val bestMoves: Int,
    val stars: Int,
)

/**
 * Daily puzzle results and streaks (doc: "Daily Puzzle", "Streak",
 * "daily history"). Keyed by epochDay so any device date change stays
 * deterministic. Streak rewards consistency and never punishes.
 */
class DailyRepository(
    private val context: Context,
) {
    private fun doneKey(epochDay: Long) = intPreferencesKey("daily_${epochDay}_done")

    private fun movesKey(epochDay: Long) = intPreferencesKey("daily_${epochDay}_moves")

    private fun starsKey(epochDay: Long) = intPreferencesKey("daily_${epochDay}_stars")

    fun getResult(epochDay: Long): Flow<DailyEntry> =
        context.dailyStore.data.map { prefs ->
            DailyEntry(
                epochDay = epochDay,
                completed = prefs[doneKey(epochDay)] == 1,
                bestMoves = prefs[movesKey(epochDay)] ?: Int.MAX_VALUE,
                stars = prefs[starsKey(epochDay)] ?: 0,
            )
        }

    suspend fun recordResult(
        epochDay: Long,
        moves: Int,
        stars: Int,
    ) {
        context.dailyStore.edit { prefs ->
            prefs[doneKey(epochDay)] = 1
            val currentBest = prefs[movesKey(epochDay)] ?: Int.MAX_VALUE
            if (moves < currentBest) prefs[movesKey(epochDay)] = moves
            val currentStars = prefs[starsKey(epochDay)] ?: 0
            if (stars > currentStars) prefs[starsKey(epochDay)] = stars
        }
    }

    /**
     * Consecutive completed days ending at [endEpochDay]; if that day is
     * unplayed the streak from the day before still counts until it expires.
     */
    fun streakEndingAt(endEpochDay: Long): Flow<Int> =
        context.dailyStore.data.map { prefs ->
            var day = endEpochDay
            if (prefs[doneKey(day)] != 1) day -= 1
            var streak = 0
            while (prefs[doneKey(day)] == 1) {
                streak++
                day--
            }
            streak
        }

    /** The last [days] daily entries, oldest first. */
    fun history(
        endEpochDay: Long,
        days: Int = 30,
    ): Flow<List<DailyEntry>> =
        context.dailyStore.data.map { prefs ->
            ((endEpochDay - days + 1)..endEpochDay).map { day ->
                DailyEntry(
                    epochDay = day,
                    completed = prefs[doneKey(day)] == 1,
                    bestMoves = prefs[movesKey(day)] ?: Int.MAX_VALUE,
                    stars = prefs[starsKey(day)] ?: 0,
                )
            }
        }

    val dailyPuzzlesPlayed: Flow<Int> =
        context.dailyStore.data.map { prefs ->
            prefs.asMap().count { (key, value) -> key.name.endsWith("_done") && value == 1 }
        }

    val bestStreak: Flow<Int> =
        context.dailyStore.data.map { prefs ->
            val days =
                prefs
                    .asMap()
                    .filter { it.key.name.endsWith("_done") && it.value == 1 }
                    .keys
                    .mapNotNull {
                        it.name
                            .removePrefix("daily_")
                            .removeSuffix("_done")
                            .toLongOrNull()
                    }.sorted()
            var best = 0
            var run = 0
            var previous = Long.MIN_VALUE
            for (day in days) {
                run = if (day == previous + 1) run + 1 else 1
                if (run > best) best = run
                previous = day
            }
            best
        }

    /** Erases all daily history and streaks (settings "Reset progress"). */
    suspend fun reset() {
        context.dailyStore.edit { it.clear() }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1). */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.dailyStore.data.first().asMap().entries.associate { (key, value) ->
            key.name to value.toSyncEntry()
        }

    /** Applies a merged snapshot back into the store (§7 C.3). */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.dailyStore.applySyncEntries(entries, replaceAll)
}
