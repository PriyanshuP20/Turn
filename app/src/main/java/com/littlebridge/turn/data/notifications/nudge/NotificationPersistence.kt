package com.littlebridge.turn.data.notifications.nudge

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.nudgeStore: DataStore<Preferences> by preferencesDataStore(name = "nudge_state")

/**
 * Persists minimum scheduler state (PRD §28).
 *
 * Stores:
 * - last_notification_timestamp
 * - last_message_key (index of last selected message)
 * - daily_notification_count
 * - config_hash (for change detection)
 */
class NotificationPersistence(
    context: Context,
) {
    private val store = context.applicationContext.nudgeStore

    private object Keys {
        val lastNotificationTimestamp = longPreferencesKey("last_notification_ts")
        val lastMessageKey = intPreferencesKey("last_message_key")
        val dailyNotificationCount = intPreferencesKey("daily_notification_count")
        val dailyCountDate = stringPreferencesKey("daily_count_date")
        val configHash = stringPreferencesKey("config_hash")
    }

    val lastNotificationTimestamp: Flow<Long> = store.data.map { it[Keys.lastNotificationTimestamp] ?: 0L }
    val lastMessageKey: Flow<Int?> = store.data.map { it[Keys.lastMessageKey] }
    val configHash: Flow<String> = store.data.map { it[Keys.configHash] ?: "" }

    /** Get the current daily notification count, resetting if it's a new day. */
    suspend fun getDailyCount(): Int {
        val today =
            java.time.LocalDate
                .now()
                .toString()
        return store.data.first().let { prefs ->
            val countDate = prefs[Keys.dailyCountDate]
            if (countDate != today) 0 else prefs[Keys.dailyNotificationCount] ?: 0
        }
    }

    /** Record that a notification was fired. */
    suspend fun recordNotification(messageKey: Int) {
        val today =
            java.time.LocalDate
                .now()
                .toString()
        store.edit { prefs ->
            val countDate = prefs[Keys.dailyCountDate]
            val currentCount = if (countDate != today) 0 else prefs[Keys.dailyNotificationCount] ?: 0
            prefs[Keys.lastNotificationTimestamp] = System.currentTimeMillis()
            prefs[Keys.lastMessageKey] = messageKey
            prefs[Keys.dailyNotificationCount] = currentCount + 1
            prefs[Keys.dailyCountDate] = today
        }
    }

    /** Update the stored config hash for change detection. */
    suspend fun setConfigHash(hash: String) {
        store.edit { it[Keys.configHash] = hash }
    }

    /** Reset all state (for reinstall / clear data scenario). */
    suspend fun reset() {
        store.edit { it.clear() }
    }
}
