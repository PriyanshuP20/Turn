package com.littlebridge.turn.data.level

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.levelRatingStore: DataStore<Preferences> by preferencesDataStore(name = "turn_level_ratings")

/**
 * Per-level difficulty rating (task 5.8). Players rate levels after
 * solving them — 1 (too easy) to 5 (very hard). Ratings are stored
 * locally and can be synced to Firestore for aggregate difficulty
 * calibration.
 *
 * The rating UI appears on the win overlay after solving a level,
 * and on the level select screen as a community difficulty indicator.
 */
class LevelRatingRepository(
    private val context: Context,
) {
    private fun key(levelId: String) = intPreferencesKey("rating_$levelId")

    /** Flow of the player's rating for a level (0 = unrated). */
    fun getRating(levelId: String): Flow<Int> = context.levelRatingStore.data.map { it[key(levelId)] ?: 0 }

    /** Set the player's difficulty rating for a level (1-5). */
    suspend fun setRating(
        levelId: String,
        rating: Int,
    ) {
        val clamped = rating.coerceIn(0, 5)
        context.levelRatingStore.edit { prefs ->
            prefs[key(levelId)] = clamped
        }
    }

    /** Clear a rating (used when resetting progress). */
    suspend fun clearRating(levelId: String) {
        context.levelRatingStore.edit { prefs ->
            prefs.remove(key(levelId))
        }
    }

    /** Get all ratings as a map (for cloud sync). */
    suspend fun getAllRatings(): Map<String, Int> {
        val data = context.levelRatingStore.data.first()
        val result = mutableMapOf<String, Int>()
        for ((key, value) in data.asMap()) {
            val name = key.name
            if (name.startsWith("rating_") && value is Int) {
                result[name.removePrefix("rating_")] = value
            }
        }
        return result
    }
}

/** Difficulty label for a rating value. */
fun difficultyLabel(rating: Int): String =
    when (rating) {
        0 -> "Not rated"
        1 -> "Very easy"
        2 -> "Easy"
        3 -> "Medium"
        4 -> "Hard"
        5 -> "Very hard"
        else -> "Unknown"
    }
