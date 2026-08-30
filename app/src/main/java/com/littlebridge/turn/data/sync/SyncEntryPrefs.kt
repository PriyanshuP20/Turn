package com.littlebridge.turn.data.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

/** Boxes any DataStore preference value into a typed [SyncEntry]. */
fun Any.toSyncEntry(): SyncEntry =
    when (this) {
        is Int -> SyncEntry.ofInt(this)
        is Long -> SyncEntry.ofLong(this)
        is Float -> SyncEntry.ofFloat(this)
        is Boolean -> SyncEntry.ofBoolean(this)
        is String -> SyncEntry.ofString(this)
        is Set<*> -> SyncEntry.ofStringSet(map { it.toString() }.toSet())
        else -> SyncEntry.ofString(toString())
    }

/** Writes a merged [SyncEntry] back into a Preferences editor with the right key type. */
fun MutablePreferences.setEntry(
    name: String,
    entry: SyncEntry,
) {
    when (entry.type) {
        "i" -> set(intPreferencesKey(name), (entry.value as Number).toInt())
        "l" -> set(longPreferencesKey(name), (entry.value as Number).toLong())
        "f" -> set(floatPreferencesKey(name), (entry.value as Number).toFloat())
        "b" -> set(booleanPreferencesKey(name), entry.value as Boolean)
        "s" -> set(stringPreferencesKey(name), entry.value as String)
        "ss" -> set(stringSetPreferencesKey(name), (entry.value as List<*>).map { it.toString() }.toSet())
    }
}

/** Applies a full merged snapshot in one atomic DataStore edit. */
suspend fun DataStore<Preferences>.applySyncEntries(entries: Map<String, SyncEntry>) {
    edit { prefs -> entries.forEach { (name, entry) -> prefs.setEntry(name, entry) } }
}
