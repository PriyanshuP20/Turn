package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val soundEnabled = booleanPreferencesKey("sound_enabled")
        val hapticsEnabled = booleanPreferencesKey("haptics_enabled")
        val darkMode = booleanPreferencesKey("dark_mode")
        val rotateHintSeen = booleanPreferencesKey("rotate_hint_seen")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val highContrast = booleanPreferencesKey("high_contrast")
        val theme = stringPreferencesKey("theme")
        val selectedCharacter = stringPreferencesKey("selected_character")
    }

    val soundEnabled: Flow<Boolean> = context.settingsStore.data.map { it[Keys.soundEnabled] ?: true }
    val hapticsEnabled: Flow<Boolean> = context.settingsStore.data.map { it[Keys.hapticsEnabled] ?: true }
    val darkMode: Flow<Boolean> = context.settingsStore.data.map { it[Keys.darkMode] ?: true }

    /** Shown until the player demonstrates the rotation gesture once (doc §11 tutorial). */
    val rotateHintSeen: Flow<Boolean> = context.settingsStore.data.map { it[Keys.rotateHintSeen] ?: false }
    val reducedMotion: Flow<Boolean> = context.settingsStore.data.map { it[Keys.reducedMotion] ?: false }
    val highContrast: Flow<Boolean> = context.settingsStore.data.map { it[Keys.highContrast] ?: false }

    /** Background world theme: midnight / aurora / sunset (doc: "Board Collectibles"). */
    val theme: Flow<String> = context.settingsStore.data.map { it[Keys.theme] ?: "midnight" }

    /** Equipped character (doc: "Character System" — cosmetic only, engine untouched). */
    val selectedCharacter: Flow<String> =
        context.settingsStore.data.map { it[Keys.selectedCharacter] ?: "CLASSIC_BALL" }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.soundEnabled] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.hapticsEnabled] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.darkMode] = enabled }
    }

    suspend fun setRotateHintSeen(seen: Boolean) {
        context.settingsStore.edit { it[Keys.rotateHintSeen] = seen }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.reducedMotion] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.highContrast] = enabled }
    }

    suspend fun setTheme(theme: String) {
        context.settingsStore.edit { it[Keys.theme] = theme }
    }

    suspend fun setSelectedCharacter(raw: String) {
        context.settingsStore.edit { it[Keys.selectedCharacter] = raw }
    }
}
