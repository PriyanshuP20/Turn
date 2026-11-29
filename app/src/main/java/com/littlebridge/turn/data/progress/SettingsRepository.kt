package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.data.sync.SyncEntry
import com.littlebridge.turn.data.sync.SyncedUidStore
import com.littlebridge.turn.data.sync.setEntry
import com.littlebridge.turn.data.sync.toSyncEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "turn_settings")

class SettingsRepository(
    private val context: Context,
) : SyncedUidStore {
    private object Keys {
        val soundEnabled = booleanPreferencesKey("sound_enabled")
        val hapticsEnabled = booleanPreferencesKey("haptics_enabled")
        val rotateHintSeen = booleanPreferencesKey("rotate_hint_seen")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val highContrast = booleanPreferencesKey("high_contrast")
        val theme = stringPreferencesKey("theme")
        val selectedCharacter = stringPreferencesKey("selected_character")
        val leftHanded = booleanPreferencesKey("left_handed")

        // Cloud sync (BACKEND_TRACKER §7).
        val signInPromptShown = booleanPreferencesKey("sign_in_prompt_shown")
        val cloudSyncedUid = stringPreferencesKey("cloud_synced_uid")

        // Daily reminder notifications (task 5.1) — default OFF.
        val dailyRemindersEnabled = booleanPreferencesKey("daily_reminders_enabled")

        // Ad-unlocked characters with expiry timestamps (PRD §11 — rewarded unlock, 3h).
        val adUnlockedCharacters = stringSetPreferencesKey("ad_unlocked_characters")

        // Element introduction tracking — names of ElementInfo entries the
        // player has already encountered. Used to auto-show a tutorial dialog
        // only the first time a new element appears in a campaign level.
        val seenElements = stringSetPreferencesKey("seen_elements")
    }

    companion object {
        /** Levels per world (doc: worlds of 10 levels each). */
        const val LEVELS_PER_WORLD = 10

        /** 0-based world/chapter index for a 1-based campaign level number. */
        fun worldIndexOf(levelNumber: Int): Int = (levelNumber - 1) / LEVELS_PER_WORLD

        /**
         * Device-local bookkeeping (W2): these describe this installation /
         * account session, not the player's roamable preferences. They are
         * neither uploaded nor accepted from a cloud snapshot.
         */
        val DEVICE_LOCAL_SETTINGS_KEYS =
            setOf("cloud_synced_uid", "sign_in_prompt_shown", "rotate_hint_seen")

        /** Worlds completed given a set of completed level numbers. Shared by
         *  MainActivity (theme unlock) and Settings (theme chips + summary). */
        fun completedWorlds(completedLevelNumbers: Set<Int>): Int =
            completedLevelNumbers
                .groupBy { (it - 1) / LEVELS_PER_WORLD }
                .count { (_, levels) -> levels.size >= LEVELS_PER_WORLD }
    }

    val soundEnabled: Flow<Boolean> = context.settingsStore.data.map { it[Keys.soundEnabled] ?: true }
    val hapticsEnabled: Flow<Boolean> = context.settingsStore.data.map { it[Keys.hapticsEnabled] ?: true }

    /** Shown until the player demonstrates the rotation gesture once (doc §11 tutorial). */
    val rotateHintSeen: Flow<Boolean> = context.settingsStore.data.map { it[Keys.rotateHintSeen] ?: false }
    val reducedMotion: Flow<Boolean> = context.settingsStore.data.map { it[Keys.reducedMotion] ?: false }
    val highContrast: Flow<Boolean> = context.settingsStore.data.map { it[Keys.highContrast] ?: false }

    /** Background world theme: midnight / aurora / sunset (doc: "Board Collectibles"). */
    val theme: Flow<String> = context.settingsStore.data.map { it[Keys.theme] ?: "midnight" }

    /** Equipped character (doc: "Character System" — cosmetic only, engine untouched).
     *  Validates that the selected character is still owned (either always-unlocked
     *  or ad-unlocked and not expired). Falls back to CLASSIC_BALL if the ad-unlock
     *  has expired, and persists the correction so the game doesn't render a locked character. */
    val selectedCharacter: Flow<String> =
        context.settingsStore.data.map { prefs ->
            val raw = prefs[Keys.selectedCharacter] ?: "CLASSIC_BALL"
            val adUnlocked = prefs[Keys.adUnlockedCharacters] ?: emptySet()
            val now = System.currentTimeMillis()
            val character =
                com.littlebridge.turn.ui.character.CharacterId
                    .from(raw)
            val isAdUnlocked =
                adUnlocked.any { entry ->
                    entry.startsWith("$raw:") && (entry.substringAfter(':', "0").toLongOrNull() ?: 0L) > now
                }
            if (character.unlocked || isAdUnlocked) {
                raw
            } else {
                // Selection is no longer valid — reset to default
                "CLASSIC_BALL"
            }
        }

    /** Left-handed layout: mirrors the rotate controls on the play screen. */
    val leftHanded: Flow<Boolean> = context.settingsStore.data.map { it[Keys.leftHanded] ?: false }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.soundEnabled] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.hapticsEnabled] = enabled }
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

    /** Reset selected character to CLASSIC_BALL if the current selection's
     *  ad-unlock has expired. Call on app start and when entering Characters screen. */
    suspend fun cleanupExpiredSelection() {
        context.settingsStore.edit { prefs ->
            val raw = prefs[Keys.selectedCharacter] ?: return@edit
            val adUnlocked = prefs[Keys.adUnlockedCharacters] ?: emptySet()
            val now = System.currentTimeMillis()
            val character =
                com.littlebridge.turn.ui.character.CharacterId
                    .from(raw)
            val isAdUnlocked =
                adUnlocked.any { entry ->
                    entry.startsWith("$raw:") && (entry.substringAfter(':', "0").toLongOrNull() ?: 0L) > now
                }
            if (!character.unlocked && !isAdUnlocked) {
                prefs[Keys.selectedCharacter] = "CLASSIC_BALL"
            }
        }
    }

    suspend fun setLeftHanded(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.leftHanded] = enabled }
    }

    /** One-time "keep your progress" prompt already shown (§7 B.4). */
    val signInPromptShown: Flow<Boolean> =
        context.settingsStore.data.map { it[Keys.signInPromptShown] ?: false }

    suspend fun setSignInPromptShown(shown: Boolean) {
        context.settingsStore.edit { it[Keys.signInPromptShown] = shown }
    }

    /** Last Google uid this device fully synced with (§7 C.3 — restore-once). */
    override val cloudSyncedUid: Flow<String> =
        context.settingsStore.data.map { it[Keys.cloudSyncedUid] ?: "" }

    override suspend fun setCloudSyncedUid(uid: String) {
        context.settingsStore.edit { it[Keys.cloudSyncedUid] = uid }
    }

    /** Daily reminder notifications toggle (task 5.1) — default OFF. */
    val dailyRemindersEnabled: Flow<Boolean> =
        context.settingsStore.data.map { it[Keys.dailyRemindersEnabled] ?: false }

    suspend fun setDailyRemindersEnabled(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.dailyRemindersEnabled] = enabled }
    }

    /** Characters unlocked via rewarded ads, with 3-hour expiry (PRD §11).
     *  Stored as "CharacterName:expiryEpochMs" entries.
     *  Returns a map of CharacterName → expiry epoch millis. */
    val adUnlockedCharacters: Flow<Map<String, Long>> =
        context.settingsStore.data.map { prefs ->
            val now = System.currentTimeMillis()
            (prefs[Keys.adUnlockedCharacters] ?: emptySet())
                .mapNotNull { entry ->
                    val name = entry.substringBefore(':')
                    val expiry = entry.substringAfter(':', "0").toLongOrNull() ?: 0L
                    if (expiry > now) name to expiry else null
                }.toMap()
        }

    suspend fun unlockCharacterAd(
        name: String,
        durationHours: Int = 3,
    ) {
        context.settingsStore.edit { prefs ->
            val current = prefs[Keys.adUnlockedCharacters] ?: emptySet()
            val expiry = System.currentTimeMillis() + durationHours * 60 * 60 * 1000L
            // Remove any existing entry for this character, then add fresh
            val filtered = current.filterNot { it.startsWith("$name:") }
            prefs[Keys.adUnlockedCharacters] = (filtered + "$name:$expiry").toSet()
        }
    }

    /** Element names the player has already encountered in any campaign level.
     *  Used to suppress the new-element tutorial dialog for already-seen elements. */
    val seenElements: Flow<Set<String>> =
        context.settingsStore.data.map { it[Keys.seenElements] ?: emptySet() }

    /** Mark the given element names as seen so their tutorial dialog won't show again. */
    suspend fun markElementsSeen(names: Set<String>) {
        if (names.isEmpty()) return
        context.settingsStore.edit { prefs ->
            val current = prefs[Keys.seenElements] ?: emptySet()
            prefs[Keys.seenElements] = (current + names).toSet()
        }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1), device-local keys excluded. */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.settingsStore.data
            .first()
            .asMap()
            .entries
            .filter { (key, _) -> key.name !in DEVICE_LOCAL_SETTINGS_KEYS }
            .associate { (key, value) -> key.name to value.toSyncEntry() }

    /**
     * Applies a merged snapshot back into the store (§7 C.3), ignoring cloud
     * values for device-local keys. A tombstone replace keeps those local
     * values rather than clearing them with the rest of the store.
     */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.settingsStore.edit { prefs ->
        val preserved =
            if (replaceAll) {
                buildMap {
                    prefs[Keys.cloudSyncedUid]?.let { put("cloud_synced_uid", SyncEntry.ofString(it)) }
                    prefs[Keys.signInPromptShown]?.let { put("sign_in_prompt_shown", SyncEntry.ofBoolean(it)) }
                    prefs[Keys.rotateHintSeen]?.let { put("rotate_hint_seen", SyncEntry.ofBoolean(it)) }
                }
            } else {
                emptyMap()
            }
        if (replaceAll) prefs.clear()
        preserved.forEach { (name, entry) -> prefs.setEntry(name, entry) }
        entries.filterKeys { it !in DEVICE_LOCAL_SETTINGS_KEYS }.forEach { (name, entry) -> prefs.setEntry(name, entry) }
    }
}
