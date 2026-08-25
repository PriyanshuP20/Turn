package com.littlebridge.turn.data.achievement

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.achievementStore: DataStore<Preferences> by preferencesDataStore(name = "turn_achievements")

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
)

object Achievements {
    val ALL = listOf(
        Achievement("first_turn", "First Turn", "Complete your first puzzle."),
        Achievement("untouchable", "Untouchable", "Complete 10 levels without using Undo."),
        Achievement("perfect_10", "Perfect", "Get 10 perfect (3-star) solutions."),
        Achievement("think_ahead", "Think Ahead", "Solve a level in exactly the optimal turns."),
        Achievement("no_panic", "No Panic", "Complete a level after using Undo."),
        Achievement("world_master", "World Master", "Complete an entire world with 3 stars."),
        Achievement("daily_devotee", "Devotee", "Complete your first daily puzzle."),
        Achievement("streak_7", "On Fire", "Reach a 7-day daily streak."),
        Achievement("endless_5", "Marathon", "Solve 5 endless puzzles in one run."),
        Achievement("creator", "Architect", "Create and save your own level."),
    )
}

/**
 * Locally-unlocked achievements (doc: "Achievements"). No accounts,
 * everything offline.
 */
class AchievementRepository(private val context: Context) {

    private val unlockedKey = stringSetPreferencesKey("unlocked")
    private val winsWithoutUndoKey = intPreferencesKey("wins_without_undo")
    private val perfectCountKey = intPreferencesKey("perfect_count")

    val unlocked: Flow<Set<String>> = context.achievementStore.data.map { prefs ->
        prefs[unlockedKey] ?: emptySet()
    }

    /** Unlocks [id]; returns true if newly unlocked. */
    suspend fun unlock(id: String): Boolean {
        var newly = false
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            if (id !in unlocked) {
                prefs[unlockedKey] = unlocked + id
                newly = true
            }
        }
        return newly
    }

    /**
     * Called after every campaign win. Returns the ids newly unlocked by
     * this win so the caller can celebrate them.
     */
    suspend fun onWin(
        usedUndo: Boolean,
        moves: Int,
        optimalMoves: Int,
        stars: Int,
    ): List<String> {
        val newlyUnlocked = mutableListOf<String>()
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            val updated = unlocked.toMutableSet()

            fun tryUnlock(id: String) {
                if (id !in updated) {
                    updated.add(id)
                    newlyUnlocked.add(id)
                }
            }

            tryUnlock("first_turn")

            val withoutUndo = if (!usedUndo) (prefs[winsWithoutUndoKey] ?: 0) + 1 else prefs[winsWithoutUndoKey] ?: 0
            if (!usedUndo) prefs[winsWithoutUndoKey] = withoutUndo
            if (withoutUndo >= 10) tryUnlock("untouchable")

            if (stars == 3) {
                val perfect = (prefs[perfectCountKey] ?: 0) + 1
                prefs[perfectCountKey] = perfect
                if (perfect >= 10) tryUnlock("perfect_10")
            }

            if (optimalMoves in 1..moves && moves == optimalMoves) tryUnlock("think_ahead")
            if (usedUndo) tryUnlock("no_panic")

            prefs[unlockedKey] = updated
        }
        return newlyUnlocked
    }

    suspend fun onDailyCompleted(streak: Int): List<String> {
        val newly = mutableListOf<String>()
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            val updated = unlocked.toMutableSet()
            if ("daily_devotee" !in updated) {
                updated.add("daily_devotee")
                newly.add("daily_devotee")
            }
            if (streak >= 7 && "streak_7" !in updated) {
                updated.add("streak_7")
                newly.add("streak_7")
            }
            prefs[unlockedKey] = updated
        }
        return newly
    }

    suspend fun onEndlessSolved(solvedThisRun: Int): List<String> {
        if (solvedThisRun < 5) return emptyList()
        val newly = mutableListOf<String>()
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            if ("endless_5" !in unlocked) {
                prefs[unlockedKey] = unlocked + "endless_5"
                newly.add("endless_5")
            }
        }
        return newly
    }

    suspend fun onLevelCreated() {
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            prefs[unlockedKey] = unlocked + "creator"
        }
    }

    suspend fun isUnlocked(id: String): Boolean = unlocked.first().contains(id)
}
