package com.littlebridge.turn.data.endless

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.endlessStore: DataStore<Preferences> by preferencesDataStore(name = "turn_endless")

/**
 * Endless mode persistence (doc: "Endless / Infinite Mode"): best solve
 * streak per run. The live run state is session-scoped and lives in the UI.
 */
class EndlessRepository(private val context: Context) {

    private val bestRunKey = intPreferencesKey("endless_best_run")

    val bestRun: Flow<Int> = context.endlessStore.data.map { it[bestRunKey] ?: 0 }

    suspend fun recordRun(solved: Int) {
        if (solved <= 0) return
        context.endlessStore.edit { prefs ->
            val best = prefs[bestRunKey] ?: 0
            if (solved > best) prefs[bestRunKey] = solved
        }
    }

    /** Erases the endless best-run record (settings "Reset progress"). */
    suspend fun reset() {
        context.endlessStore.edit { it.clear() }
    }
}
