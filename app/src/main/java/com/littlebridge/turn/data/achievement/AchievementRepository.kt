package com.littlebridge.turn.data.achievement

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.R
import com.littlebridge.turn.data.sync.SyncEntry
import com.littlebridge.turn.data.sync.applySyncEntries
import com.littlebridge.turn.data.sync.toSyncEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.achievementStore: DataStore<Preferences> by preferencesDataStore(name = "turn_achievements")

data class Achievement(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
)

object Achievements {
    val ALL =
        listOf(
            Achievement("first_turn", R.string.achievement_first_turn_title, R.string.achievement_first_turn_description),
            Achievement("untouchable", R.string.achievement_untouchable_title, R.string.achievement_untouchable_description),
            Achievement("perfect_10", R.string.achievement_perfect_title, R.string.achievement_perfect_description),
            Achievement("think_ahead", R.string.achievement_think_ahead_title, R.string.achievement_think_ahead_description),
            Achievement("no_panic", R.string.achievement_no_panic_title, R.string.achievement_no_panic_description),
            Achievement("world_master", R.string.achievement_world_master_title, R.string.achievement_world_master_description),
            Achievement("daily_devotee", R.string.achievement_daily_devotee_title, R.string.achievement_daily_devotee_description),
            Achievement("streak_7", R.string.achievement_streak_7_title, R.string.achievement_streak_7_description),
            Achievement("endless_5", R.string.achievement_endless_5_title, R.string.achievement_endless_5_description),
            Achievement("creator", R.string.achievement_creator_title, R.string.achievement_creator_description),
            // Secret achievements — hidden until earned (doc #10).
            Achievement("one_direction", R.string.achievement_hidden_title, R.string.achievement_hidden_description),
            Achievement("coin_collector", R.string.achievement_hidden_title, R.string.achievement_hidden_description),
            Achievement("all_colors", R.string.achievement_hidden_title, R.string.achievement_hidden_description),
            Achievement("bounce_master", R.string.achievement_hidden_title, R.string.achievement_hidden_description),
            Achievement("ice_walker", R.string.achievement_hidden_title, R.string.achievement_hidden_description),
        )

    /** IDs that are hidden until unlocked. */
    val SECRET_IDS = setOf("one_direction", "coin_collector", "all_colors", "bounce_master", "ice_walker")

    /** Real names/descriptions, shown only after unlock. */
    fun reveal(id: String): Achievement? =
        when (id) {
            "one_direction" -> {
                Achievement(
                    "one_direction",
                    R.string.achievement_one_direction_revealed_title,
                    R.string.achievement_one_direction_revealed_description,
                )
            }

            "coin_collector" -> {
                Achievement(
                    "coin_collector",
                    R.string.achievement_coin_collector_revealed_title,
                    R.string.achievement_coin_collector_revealed_description,
                )
            }

            "all_colors" -> {
                Achievement(
                    "all_colors",
                    R.string.achievement_all_colors_revealed_title,
                    R.string.achievement_all_colors_revealed_description,
                )
            }

            "bounce_master" -> {
                Achievement(
                    "bounce_master",
                    R.string.achievement_bounce_master_revealed_title,
                    R.string.achievement_bounce_master_revealed_description,
                )
            }

            "ice_walker" -> {
                Achievement(
                    "ice_walker",
                    R.string.achievement_ice_walker_revealed_title,
                    R.string.achievement_ice_walker_revealed_description,
                )
            }

            else -> {
                ALL.find { it.id == id }
            }
        }
}

/**
 * Locally-unlocked achievements (doc: "Achievements"). No accounts,
 * everything offline.
 */
class AchievementRepository(
    private val context: Context,
) {
    private val unlockedKey = stringSetPreferencesKey("unlocked")
    private val winsWithoutUndoKey = intPreferencesKey("wins_without_undo")
    private val perfectCountKey = intPreferencesKey("perfect_count")
    private val allCoinsCountKey = intPreferencesKey("all_coins_count")

    val unlocked: Flow<Set<String>> =
        context.achievementStore.data.map { prefs ->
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

    /**
     * Check secret achievements after a win (doc #10).
     * Called with play-pattern info that reveals hidden achievements.
     */
    suspend fun checkSecrets(
        oneDirection: Boolean,
        allCoinsCollected: Boolean,
        colorCount: Int,
        isBounceLevel: Boolean,
        isIceLevel: Boolean,
        isPerfect: Boolean,
    ): List<String> {
        val newly = mutableListOf<String>()
        context.achievementStore.edit { prefs ->
            val unlocked = prefs[unlockedKey] ?: emptySet()
            val updated = unlocked.toMutableSet()

            fun tryUnlock(id: String) {
                if (id !in updated) {
                    updated.add(id)
                    newly.add(id)
                }
            }

            if (oneDirection) tryUnlock("one_direction")
            if (allCoinsCollected) {
                // Own counter — sharing perfectCountKey conflated this with
                // the 3-star "perfect_10" counter.
                val coinCount = (prefs[allCoinsCountKey] ?: 0) + 1
                prefs[allCoinsCountKey] = coinCount
                if (coinCount >= 10) tryUnlock("coin_collector")
            }
            if (colorCount >= 4) tryUnlock("all_colors")
            if (isBounceLevel && isPerfect) tryUnlock("bounce_master")
            if (isIceLevel && isPerfect) tryUnlock("ice_walker")

            prefs[unlockedKey] = updated
        }
        return newly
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

    /** Erases every unlocked achievement and its counters (settings "Reset progress"). */
    suspend fun reset() {
        context.achievementStore.edit { it.clear() }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1). */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.achievementStore.data.first().asMap().entries.associate { (key, value) ->
            key.name to value.toSyncEntry()
        }

    /** Applies a merged snapshot back into the store (§7 C.3). */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.achievementStore.applySyncEntries(entries, replaceAll)
}
