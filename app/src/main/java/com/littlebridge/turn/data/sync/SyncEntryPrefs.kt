package com.littlebridge.turn.data.sync

import android.content.Context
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
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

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

/**
 * A `(t,v)` pair is usable only when the value matches the declared type.
 * Firestore stores Int as Long and Float as Double, so numeric tags accept
 * any [Number]. Malformed pairs are dropped before merge/apply (P1-3) rather
 * than crashing a DataStore edit halfway through a restore.
 */
fun SyncEntry.isValidSyncEntry(): Boolean =
    when (type) {
        "i", "l", "f" -> value is Number && !value.toString().equals("NaN", ignoreCase = true)
        "b" -> value is Boolean
        "s" -> value is String
        "ss" -> value is List<*> && value.all { it is String }
        else -> false
    }

/** Writes a merged [SyncEntry] back into a Preferences editor with the right key type. */
fun MutablePreferences.setEntry(
    name: String,
    entry: SyncEntry,
) {
    if (!entry.isValidSyncEntry()) return
    when (entry.type) {
        "i" -> set(intPreferencesKey(name), (entry.value as Number).toInt())
        "l" -> set(longPreferencesKey(name), (entry.value as Number).toLong())
        "f" -> set(floatPreferencesKey(name), (entry.value as Number).toFloat())
        "b" -> set(booleanPreferencesKey(name), entry.value as Boolean)
        "s" -> set(stringPreferencesKey(name), entry.value as String)
        "ss" -> set(stringSetPreferencesKey(name), (entry.value as List<*>).map { it.toString() }.toSet())
    }
}

/**
 * Applies a full merged snapshot in one atomic DataStore edit. [replaceAll]
 * is the tombstone path: when a newer reset epoch arrives, keys absent from
 * the incoming snapshot must disappear locally too.
 */
suspend fun DataStore<Preferences>.applySyncEntries(
    entries: Map<String, SyncEntry>,
    replaceAll: Boolean = false,
) {
    edit { prefs ->
        if (replaceAll) prefs.clear()
        entries.filter { (_, entry) -> entry.isValidSyncEntry() }.forEach { (name, entry) -> prefs.setEntry(name, entry) }
    }
}

/**
 * Stable, order-independent fingerprint of a snapshot. Unlike
 * `Map.hashCode()`, it does not depend on map iteration order or on an
 * unsynchronized map being mutated while hashed (P2-10).
 */
fun canonicalFingerprint(entries: Map<String, SyncEntry>): String =
    entries.entries
        .filter { (_, entry) -> entry.isValidSyncEntry() }
        .sortedBy { (name, _) -> name }
        .joinToString(";") { (name, entry) ->
            val value =
                when {
                    entry.type == "ss" -> (entry.value as List<*>).map { it.toString() }.sorted().joinToString(",")
                    else -> entry.value.toString()
                }
            "$name|${entry.type}|$value"
        }

/** The restore-once flag, injectable so the repository can await restore before writing it. */
internal interface SyncedUidStore {
    val cloudSyncedUid: Flow<String>

    suspend fun setCloudSyncedUid(uid: String)
}

/** Persisted uid → store → canonical fingerprint cache (P1-6/P2-10). */
internal interface SyncFingerprintStore {
    suspend fun get(
        uid: String,
        store: String,
    ): String?

    suspend fun set(
        uid: String,
        store: String,
        fingerprint: String,
    )
}

private val Context.syncFingerprintStore: DataStore<Preferences> by preferencesDataStore(name = "turn_sync_dedupe")

/** Production dedupe cache: survives process death so identical snapshots are not re-uploaded. */
internal class PreferencesSyncFingerprintStore(
    context: Context,
) : SyncFingerprintStore {
    private val prefs = context.applicationContext.syncFingerprintStore

    override suspend fun get(
        uid: String,
        store: String,
    ): String? = prefs.data.first()[key(uid, store)]

    override suspend fun set(
        uid: String,
        store: String,
        fingerprint: String,
    ) {
        prefs.edit { it[key(uid, store)] = fingerprint }
    }

    private fun key(
        uid: String,
        store: String,
    ) = stringPreferencesKey("uid=$uid;store=$store")
}
