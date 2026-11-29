package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littlebridge.turn.data.sync.MergeEngine
import com.littlebridge.turn.data.sync.SyncEntry
import com.littlebridge.turn.data.sync.applySyncEntries
import com.littlebridge.turn.data.sync.toSyncEntry
import com.littlebridge.turn.domain.model.Position
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "turn_progress")

data class LevelProgress(
    val completed: Boolean = false,
    val bestMoves: Int = Int.MAX_VALUE,
    val stars: Int = 0,
)

class ProgressRepository(
    private val context: Context,
) {
    private fun levelCompletedKey(levelId: String) = stringPreferencesKey("${levelId}_completed")

    private fun levelBestMovesKey(levelId: String) = intPreferencesKey("${levelId}_best_moves")

    private fun levelStarsKey(levelId: String) = intPreferencesKey("${levelId}_stars")

    private fun levelReplayKey(levelId: String) = stringPreferencesKey("${levelId}_replay")

    private fun levelSkippedKey(levelId: String) = stringPreferencesKey("${levelId}_skipped")

    private val skipTokensKey = intPreferencesKey("skip_tokens")
    private val totalCoinsKey = intPreferencesKey("total_coins_collected")
    private val resetEpochKey = longPreferencesKey(MergeEngine.RESET_EPOCH)
    private val coinLedgerKey = stringSetPreferencesKey("coin_ledger")
    private val coinLedgerSeededKey = booleanPreferencesKey("coin_ledger_seeded")

    /** Global reset generation — every synced snapshot carries this value. */
    val resetEpoch: Flow<Long> = context.dataStore.data.map { it[resetEpochKey] ?: 0L }

    /** Last winning rotation sequence, "C"/"W" per turn (doc: "Replay"). */
    fun getReplay(levelId: String): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[levelReplayKey(levelId)]
        }

    suspend fun saveReplay(
        levelId: String,
        replay: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[levelReplayKey(levelId)] = replay
        }
    }

    val totalLevelsCompleted: Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs.asMap().count { (key, value) ->
                key.name.endsWith("_completed") && value == "true"
            }
        }

    /** Numbers of completed levels, e.g. {1, 2, 7}; powers world-completion stats. */
    val completedLevelNumbers: Flow<Set<Int>> =
        context.dataStore.data.map { prefs ->
            prefs
                .asMap()
                .mapNotNull { (key, value) ->
                    val name = key.name
                    if (name.endsWith("_completed") && value == "true") {
                        name.removeSuffix("_completed").removePrefix("level_").toIntOrNull()
                    } else {
                        null
                    }
                }.toSet()
        }

    /** Levels with a 3-star best (doc: "Perfect solutions"). */
    val perfectLevels: Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs.asMap().count { (key, value) ->
                key.name.endsWith("_stars") && value == 3
            }
        }

    /** Sum of best star ratings across every completed level (doc §38). */
    val totalStars: Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs.asMap().entries.sumOf { (key, value) ->
                if (key.name.endsWith("_stars") && value is Int) value else 0
            }
        }

    fun getLevelProgress(levelId: String): Flow<LevelProgress> =
        context.dataStore.data.map { prefs ->
            LevelProgress(
                completed = prefs[levelCompletedKey(levelId)] == "true",
                bestMoves = prefs[levelBestMovesKey(levelId)] ?: Int.MAX_VALUE,
                stars = prefs[levelStarsKey(levelId)] ?: 0,
            )
        }

    /** Skip tokens available (doc #9: branching progression). Earned per world. */
    val skipTokens: Flow<Int> = context.dataStore.data.map { it[skipTokensKey] ?: 0 }

    /** Total coins collected across all levels (doc #6: collectibles). */
    val totalCoinsCollected: Flow<Int> = context.dataStore.data.map { it[totalCoinsKey] ?: 0 }

    /** Add [count] coins to the lifetime total without ledger checks.
     *  Kept for migration/manual adjustments — gameplay uses [creditCoins]. */
    suspend fun addCoinsCollected(count: Int) {
        if (count <= 0) return
        context.dataStore.edit { prefs ->
            prefs[totalCoinsKey] = (prefs[totalCoinsKey] ?: 0) + count
        }
    }

    /** Ledger entries: `levelId|row,column`, `levelId|row,column|2x`, or
     *  `levelId|*` for levels completed before the ledger existed. */
    val coinLedger: Flow<Set<String>> = context.dataStore.data.map { it[coinLedgerKey] ?: emptySet() }

    private fun coinEntry(
        levelId: String,
        position: Position,
        bonus: Boolean,
    ): String = "$levelId|${position.row},${position.column}" + if (bonus) "|2x" else ""

    private fun creditedLevelEntry(levelId: String): String = "$levelId|*"

    /**
     * One-time migration: mark levels already completed when the ledger first
     * appears as fully credited, so their coins are neither re-credited nor
     * removed from the lifetime total (audit P2-6 migration rule).
     */
    suspend fun seedCoinLedger() {
        context.dataStore.edit { prefs ->
            if (prefs[coinLedgerSeededKey] == true) return@edit
            val completedBeforeLedger =
                prefs.asMap().entries.mapNotNull { (key, value) ->
                    if (key.name.endsWith("_completed") && value == "true") {
                        key.name.removeSuffix("_completed").takeIf { it.startsWith("level_") }
                    } else {
                        null
                    }
                }
            prefs[coinLedgerKey] =
                (prefs[coinLedgerKey] ?: emptySet()) + completedBeforeLedger.map(::creditedLevelEntry)
            prefs[coinLedgerSeededKey] = true
        }
    }

    /**
     * Credit each `(levelId, coinPosition)` at most once per reward type.
     * Returns the number of coins actually credited, so replays cannot farm
     * lifetime coins (audit P2-7). Call before saving a level completion so
     * migration does not mistake the current win for a legacy completion.
     */
    suspend fun creditCoins(
        levelId: String,
        positions: Set<Position>,
        bonus: Boolean = false,
    ): Int {
        if (positions.isEmpty()) return 0
        seedCoinLedger()
        var credited = 0
        context.dataStore.edit { prefs ->
            val ledger = prefs[coinLedgerKey].orEmpty().toMutableSet()
            if (creditedLevelEntry(levelId) !in ledger) {
                for (position in positions) {
                    if (ledger.add(coinEntry(levelId, position, bonus))) credited++
                }
            }
            prefs[coinLedgerKey] = ledger
            if (credited > 0) prefs[totalCoinsKey] = (prefs[totalCoinsKey] ?: 0) + credited
        }
        return credited
    }

    fun isLevelUnlocked(levelId: String): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            val levelNum = levelId.removePrefix("level_").toIntOrNull() ?: 1
            if (levelNum == 1) return@map true

            val prevLevelId = "level_%03d".format(levelNum - 1)
            // A level opens when the previous one was completed OR skipped —
            // the token passes the gate on the blocker, not the level after.
            // skipped(levelId) stays checked for replay of already-skipped
            // levels written by older versions.
            prefs[levelCompletedKey(prevLevelId)] == "true" ||
                prefs[levelSkippedKey(prevLevelId)] == "true" ||
                prefs[levelSkippedKey(levelId)] == "true"
        }
    }

    /**
     * Spend a skip token to unlock [levelId] (doc #9). The token skips the
     * level *blocking* it — the previous level — which must be the current
     * frontier: unlocked (its predecessor passed) but not yet completed or
     * already skipped. This keeps one token = one gate passed.
     */
    suspend fun skipLevel(levelId: String): Boolean {
        val levelNum = levelId.removePrefix("level_").toIntOrNull() ?: return false
        if (levelNum <= 1) return false
        val prevId = "level_%03d".format(levelNum - 1)
        val prevPrevId = "level_%03d".format(levelNum - 2)
        var success = false
        context.dataStore.edit { prefs ->
            val tokens = prefs[skipTokensKey] ?: 0
            val prevIsFrontier =
                levelNum - 1 == 1 ||
                    prefs[levelCompletedKey(prevPrevId)] == "true" ||
                    prefs[levelSkippedKey(prevPrevId)] == "true"
            if (tokens > 0 && prevIsFrontier &&
                prefs[levelCompletedKey(prevId)] != "true" &&
                prefs[levelSkippedKey(prevId)] != "true"
            ) {
                prefs[skipTokensKey] = tokens - 1
                prefs[levelSkippedKey(prevId)] = "true"
                success = true
            }
        }
        return success
    }

    /** Award a skip token (called on world completion, doc #9). */
    suspend fun awardSkipToken() {
        context.dataStore.edit { prefs ->
            prefs[skipTokensKey] = (prefs[skipTokensKey] ?: 0) + 1
        }
    }

    suspend fun saveLevelResult(
        levelId: String,
        moves: Int,
        stars: Int,
    ) {
        context.dataStore.edit { prefs ->
            prefs[levelCompletedKey(levelId)] = "true"

            val currentBest = prefs[levelBestMovesKey(levelId)] ?: Int.MAX_VALUE
            if (moves < currentBest) {
                prefs[levelBestMovesKey(levelId)] = moves
            }

            val currentStars = prefs[levelStarsKey(levelId)] ?: 0
            if (stars > currentStars) {
                prefs[levelStarsKey(levelId)] = stars
            }
        }
    }

    /**
     * Erase progress and advance the global reset epoch. The epoch is the
     * tombstone: cloud snapshots from before this reset carry a lower epoch
     * and are discarded on restore instead of resurrecting cleared levels.
     */
    suspend fun resetProgress() {
        context.dataStore.edit { prefs ->
            val nextEpoch = (prefs[resetEpochKey] ?: 0L) + 1
            prefs.clear()
            prefs[resetEpochKey] = nextEpoch
        }
    }

    /** Full snapshot for cloud sync (BACKEND_TRACKER §7 C.1). */
    suspend fun syncSnapshot(): Map<String, SyncEntry> =
        context.dataStore.data.first().asMap().entries.associate { (key, value) ->
            key.name to value.toSyncEntry()
        }

    /** Applies a merged snapshot back into the store (§7 C.3). */
    suspend fun applySyncEntries(
        entries: Map<String, SyncEntry>,
        replaceAll: Boolean = false,
    ) = context.dataStore.applySyncEntries(entries, replaceAll)
}
