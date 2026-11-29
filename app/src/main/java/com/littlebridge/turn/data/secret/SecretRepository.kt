package com.littlebridge.turn.data.secret

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.data.sync.SyncEntry
import com.littlebridge.turn.data.sync.applySyncEntries
import com.littlebridge.turn.data.sync.toSyncEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.secretStore: DataStore<Preferences> by preferencesDataStore(name = "turn_secrets")

/**
 * Hidden content (doc: "Secrets", "Easter Eggs"): long-press the title on
 * the home screen to unlock THE VOID.
 */
class SecretRepository(
    private val context: Context,
) {
    private object Keys {
        val secretWorldUnlocked = booleanPreferencesKey("secret_world_unlocked")
    }

    val secretWorldUnlocked: Flow<Boolean> =
        context.secretStore.data.map {
            it[Keys.secretWorldUnlocked] ?: false
        }

    /** Returns true if this press revealed the secret for the first time. */
    suspend fun unlockSecret(): Boolean {
        var newly = false
        context.secretStore.edit { prefs ->
            newly = prefs[Keys.secretWorldUnlocked] != true
            prefs[Keys.secretWorldUnlocked] = true
        }
        return newly
    }

    /** Re-hides the secret world (settings "Reset progress"). */
    suspend fun reset() {
        context.secretStore.edit { it.clear() }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1). */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.secretStore.data.first().asMap().entries.associate { (key, value) ->
            key.name to value.toSyncEntry()
        }

    /** Applies a merged snapshot back into the store (§7 C.3). */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.secretStore.applySyncEntries(entries, replaceAll)
}
