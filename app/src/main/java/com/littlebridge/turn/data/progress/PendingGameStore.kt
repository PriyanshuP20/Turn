package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGameSnapshot
import com.littlebridge.turn.app.PersistedGameState
import com.littlebridge.turn.app.RunIdentity
import com.littlebridge.turn.domain.model.Level
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

private val Context.pendingStore: DataStore<Preferences> by preferencesDataStore(name = "turn_pending")

/**
 * Persists the in-memory [PendingGame] payload so a process-death restore
 * can rebuild the exact level the player was on (perf/stability task 1.9).
 *
 * Previously the daily/endless/sandbox level lived ONLY in the [PendingGame]
 * singleton; if the OS killed the app while the game screen was in the back
 * stack, restoring `game/daily` hit a null payload and showed "could not be
 * loaded". This store snapshots that payload on load and clears it when the
 * game screen is disposed normally (process death never dispatches dispose,
 * so the payload survives exactly when it needs to).
 */
class PendingGameStore(
    private val context: Context,
) {
    private object Keys {
        val levelJson = stringPreferencesKey("level_json")
        val challenge = stringPreferencesKey("challenge")
        val difficulty = intPreferencesKey("endless_difficulty")
        val seedCode = stringPreferencesKey("seed_code")
        val sandbox = booleanPreferencesKey("sandbox")
        val stackedChallenges = stringPreferencesKey("stacked_challenges")
        val gameStateJson = stringPreferencesKey("game_state_json")
        val runIdentity = stringPreferencesKey("run_identity")
        val endlessSolvedThisRun = intPreferencesKey("endless_solved_this_run")

        /** Resolved rule source (FX-68) — persisted alongside the payload. */
        val mirror = booleanPreferencesKey("rules_mirror")
        val fragile = booleanPreferencesKey("rules_fragile")
        val allowUndo = booleanPreferencesKey("rules_allow_undo")
        val maxTurns = intPreferencesKey("rules_max_turns")
        val restoredMaxTurns = intPreferencesKey("rules_restored_max_turns")

        /** Reset generation the payload belongs to (Task 7 epoch semantics). */
        val resetEpoch = longPreferencesKey("reset_epoch")

        /** Screen session that last wrote the payload (clear-race guard). */
        val sessionToken = stringPreferencesKey("session_token")
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** Writes made before the session-token guard was introduced. */
        const val LEGACY_SESSION = "legacy"

        /** Each game-screen composition gets its own token. */
        fun newSession(): String =
            java.util.UUID
                .randomUUID()
                .toString()
    }

    private val progressRepo by lazy { ProgressRepository(context) }

    /**
     * The restored payload, or null if nothing was pending, corrupt, or from
     * before a progress reset — a stale run must not resurrect a cleared game.
     */
    fun restore(): Flow<PendingGameSnapshot?> =
        combine(context.pendingStore.data, progressRepo.resetEpoch) { prefs, epoch ->
            if ((prefs[Keys.resetEpoch] ?: 0L) != epoch) return@combine null
            val levelJson = prefs[Keys.levelJson] ?: return@combine null
            val level =
                runCatching { json.decodeFromString(Level.serializer(), levelJson) }.getOrNull()
                    ?: return@combine null
            PendingGameSnapshot(
                level = level,
                challenge =
                    prefs[Keys.challenge]?.let { name ->
                        Challenge.entries.firstOrNull { it.name == name }
                    },
                endlessDifficulty = prefs[Keys.difficulty] ?: 1,
                seedCode = prefs[Keys.seedCode],
                sandbox = prefs[Keys.sandbox] ?: false,
                stackedChallenges =
                    prefs[Keys.stackedChallenges]
                        ?.split(",")
                        ?.mapNotNull { name ->
                            Challenge.entries.firstOrNull { it.name == name }
                        }
                        ?: emptyList(),
                gameState =
                    prefs[Keys.gameStateJson]?.let { encoded ->
                        runCatching {
                            json.decodeFromString(PersistedGameState.serializer(), encoded)
                        }.getOrNull()
                    },
                runIdentity =
                    prefs[Keys.runIdentity]?.let { encoded ->
                        runCatching { json.decodeFromString(RunIdentity.serializer(), encoded) }.getOrNull()
                    },
                endlessSolvedThisRun = prefs[Keys.endlessSolvedThisRun] ?: 0,
                mirror = prefs[Keys.mirror] ?: false,
                fragile = prefs[Keys.fragile] ?: false,
                allowUndo = prefs[Keys.allowUndo] ?: true,
                maxTurns = prefs[Keys.maxTurns] ?: -1,
                restoredMaxTurns = prefs[Keys.restoredMaxTurns] ?: -1,
            )
        }

    /**
     * @param session token of the writing screen. A late clear from a
     *   previous session cannot erase a payload written by a new one.
     */
    suspend fun save(
        snapshot: PendingGameSnapshot,
        session: String = LEGACY_SESSION,
    ) {
        val epoch = progressRepo.resetEpoch.first()
        context.pendingStore.edit { prefs ->
            prefs[Keys.resetEpoch] = epoch
            prefs[Keys.sessionToken] = session
            if (snapshot.level == null) {
                prefs.remove(Keys.levelJson)
            } else {
                val encoded =
                    runCatching {
                        json.encodeToString(Level.serializer(), snapshot.level)
                    }.getOrNull()
                if (encoded == null) prefs.remove(Keys.levelJson) else prefs[Keys.levelJson] = encoded
            }
            if (snapshot.challenge == null) {
                prefs.remove(Keys.challenge)
            } else {
                prefs[Keys.challenge] = snapshot.challenge.name
            }
            prefs[Keys.difficulty] = snapshot.endlessDifficulty
            if (snapshot.seedCode == null) {
                prefs.remove(Keys.seedCode)
            } else {
                prefs[Keys.seedCode] = snapshot.seedCode
            }
            prefs[Keys.sandbox] = snapshot.sandbox
            // Task 6.4: persist stacked challenges for endless mode.
            if (snapshot.stackedChallenges.isEmpty()) {
                prefs.remove(Keys.stackedChallenges)
            } else {
                prefs[Keys.stackedChallenges] = snapshot.stackedChallenges.joinToString(",") { it.name }
            }
            // Task 9: keep the in-progress rotation/history/coins so a killed
            // process resumes the run rather than restarting the puzzle.
            if (snapshot.gameState == null) {
                prefs.remove(Keys.gameStateJson)
            } else {
                val encoded =
                    runCatching {
                        json.encodeToString(PersistedGameState.serializer(), snapshot.gameState)
                    }.getOrNull()
                if (encoded == null) {
                    prefs.remove(Keys.gameStateJson)
                } else {
                    prefs[Keys.gameStateJson] = encoded
                }
            }
            if (snapshot.runIdentity == null) {
                prefs.remove(Keys.runIdentity)
            } else {
                prefs[Keys.runIdentity] = json.encodeToString(RunIdentity.serializer(), snapshot.runIdentity)
            }
            prefs[Keys.endlessSolvedThisRun] = snapshot.endlessSolvedThisRun
            prefs[Keys.mirror] = snapshot.mirror
            prefs[Keys.fragile] = snapshot.fragile
            prefs[Keys.allowUndo] = snapshot.allowUndo
            prefs[Keys.maxTurns] = snapshot.maxTurns
            prefs[Keys.restoredMaxTurns] = snapshot.restoredMaxTurns
        }
    }

    /**
     * Called on normal exit (game screen disposed) — keeps the payload for
     * process death only. With a [session] token, the clear is skipped if a
     * newer screen has already written its own payload (the dispose race).
     * Without a token it clears unconditionally, preserving the legacy API
     * used by tests and campaign-level launches.
     */
    suspend fun clear(session: String? = null) {
        context.pendingStore.edit { prefs ->
            if (session == null || prefs[Keys.sessionToken] == session) {
                prefs.clear()
            }
        }
    }
}
