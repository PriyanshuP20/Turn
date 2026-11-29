package com.littlebridge.turn.data.progress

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

private val Context.statsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_stats")

/**
 * Lifetime play statistics (doc: "Personal Statistics"). Written on every
 * rotation; cheap because DataStore edits are async and batched on disk.
 */
class StatsRepository(
    private val context: Context,
) {
    private object Keys {
        val totalTurns = intPreferencesKey("total_turns")
        val clockwiseCount = intPreferencesKey("clockwise_count")
        val counterClockwiseCount = intPreferencesKey("counter_clockwise_count")
    }

    val totalTurns: Flow<Int> = context.statsStore.data.map { it[Keys.totalTurns] ?: 0 }
    val clockwiseCount: Flow<Int> = context.statsStore.data.map { it[Keys.clockwiseCount] ?: 0 }
    val counterClockwiseCount: Flow<Int> = context.statsStore.data.map { it[Keys.counterClockwiseCount] ?: 0 }

    suspend fun recordRotation(clockwise: Boolean) {
        context.statsStore.edit { prefs ->
            prefs[Keys.totalTurns] = (prefs[Keys.totalTurns] ?: 0) + 1
            if (clockwise) {
                prefs[Keys.clockwiseCount] = (prefs[Keys.clockwiseCount] ?: 0) + 1
            } else {
                prefs[Keys.counterClockwiseCount] = (prefs[Keys.counterClockwiseCount] ?: 0) + 1
            }
        }
    }

    /** Erases all lifetime statistics (settings "Reset progress"). */
    suspend fun reset() {
        context.statsStore.edit { it.clear() }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1). */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.statsStore.data.first().asMap().entries.associate { (key, value) ->
            key.name to value.toSyncEntry()
        }

    /** Applies a merged snapshot back into the store (§7 C.3). */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.statsStore.applySyncEntries(entries, replaceAll)
}
