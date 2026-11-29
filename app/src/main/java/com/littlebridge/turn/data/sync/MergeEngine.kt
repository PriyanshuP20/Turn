package com.littlebridge.turn.data.sync

/**
 * One DataStore preference, tagged with its type so cloud round-trips keep
 * DataStore semantics ("i" Int, "l" Long, "f" Float, "b" Boolean, "s" String,
 * "ss" Set<String>). Firestore stores the Int/Float flavors as Long/Double.
 */
data class SyncEntry(
    val type: String,
    val value: Any,
) {
    fun asInt(): Int =
        when (type) {
            "i", "l" -> (value as Number).toInt()
            else -> throw IllegalStateException("type $type is not numeric")
        }

    fun asBoolean(): Boolean = value as Boolean

    fun asString(): String = value as String

    fun asStringSet(): Set<String> = (value as List<*>).map { it.toString() }.toSet()

    companion object {
        fun ofInt(v: Int) = SyncEntry("i", v)

        fun ofLong(v: Long) = SyncEntry("l", v)

        fun ofFloat(v: Float) = SyncEntry("f", v.toDouble())

        fun ofBoolean(v: Boolean) = SyncEntry("b", v)

        fun ofString(v: String) = SyncEntry("s", v)

        fun ofStringSet(v: Set<String>) = SyncEntry("ss", v.toList())
    }
}

/** Reads numeric entries defensively; an unusable tag/value is treated as absent. */
private fun SyncEntry?.asLongOrNull(): Long? = this?.let { runCatching { (it.value as? Number)?.toLong() }.getOrNull() }

private fun SyncEntry?.asIntOrNull(): Int? = this?.let { runCatching { it.asInt() }.getOrNull() }

/**
 * Pure per-store merge rules for cloud save (BACKEND_TRACKER §7 Phase C).
 *
 * The one hard rule: **a restore must never lose a best** — every rule here
 * mirrors what the local repositories already do on write, so merging a
 * cloud snapshot into local data behaves exactly like the player replaying
 * the same wins locally (stars max / moves min / unlocks OR-wins). Settings
 * are the one exception: the device in hand wins, because the player is
 * actively using it.
 *
 * The same function is used for the equal-epoch *push* path (FX-63): merging
 * before `set()` prevents a device that never restored from erasing keys the
 * other device contributed. It is symmetric for keep-best keys, so the merge
 * result is the same on both devices.
 */
object MergeEngine {
    /**
     * One global reset generation per user (W2). Every synced snapshot carries
     * it, so a device that missed a reset cannot resurrect old progress: the
     * higher epoch wins wholesale, and the loser's keys are tombstones.
     */
    const val RESET_EPOCH = "reset_epoch"

    private val CONSUMABLE_KEYS = setOf("skip_tokens", "total_coins_collected")

    fun merge(
        store: String,
        local: Map<String, SyncEntry>,
        cloud: Map<String, SyncEntry>,
    ): Map<String, SyncEntry> {
        // Validate (t,v) pairs before anything is merged or applied: a single
        // malformed cloud entry must never abort or poison a whole restore.
        val safeLocal = local.filterValues { it.isValidSyncEntry() }
        val safeCloud = cloud.filterValues { it.isValidSyncEntry() }
        val localEpoch = safeLocal[RESET_EPOCH]?.asLongOrNull() ?: 0L
        val cloudEpoch = safeCloud[RESET_EPOCH]?.asLongOrNull() ?: 0L
        return when {
            // Newer cloud epoch: cloud is authoritative, including deletions.
            cloudEpoch > localEpoch -> safeCloud

            // Stale cloud epoch: discard it entirely, including consumables —
            // those take the value from the higher epoch (local, in this case).
            cloudEpoch < localEpoch -> safeLocal

            else -> mergeSameEpoch(store, safeLocal, safeCloud)
        }
    }

    private fun mergeSameEpoch(
        store: String,
        local: Map<String, SyncEntry>,
        cloud: Map<String, SyncEntry>,
    ): Map<String, SyncEntry> {
        val result = local.toMutableMap()
        for ((key, cloudEntry) in cloud) {
            if (key == RESET_EPOCH) continue
            val localEntry = local[key]
            // Per-key merge is total: an unusable entry must not abort the
            // whole store restore — fall back to local ?? cloud.
            val merged =
                (
                    runCatching {
                        when (store) {
                            STORE_PROGRESS -> mergeProgressKey(key, localEntry, cloudEntry)
                            STORE_DAILY -> mergeDailyKey(key, localEntry, cloudEntry)
                            STORE_STATS -> maxInt(localEntry, cloudEntry)
                            STORE_ACHIEVEMENTS -> mergeAchievementKey(key, localEntry, cloudEntry)
                            STORE_SECRETS -> trueWins(localEntry, cloudEntry)
                            STORE_ENDLESS -> maxInt(localEntry, cloudEntry)
                            else -> localEntry ?: cloudEntry
                        }
                    }.getOrNull() ?: localEntry
                ) ?: cloudEntry
            result[key] = merged
        }
        val epoch = maxOf(local[RESET_EPOCH]?.asLongOrNull() ?: 0L, cloud[RESET_EPOCH]?.asLongOrNull() ?: 0L)
        if (epoch > 0L) result[RESET_EPOCH] = SyncEntry.ofLong(epoch)
        return result
    }

    /**
     * Progress (mirrors ProgressRepository.saveLevelResult and skipLevel):
     *  - `<level>_completed`, `<level>_skipped`: string "true" wins (OR);
     *  - `<level>_best_moves`, skip_tokens: lower wins (min / keep-best);
     *  - `<level>_stars`: higher wins;
     *  - `<level>_replay`: local run if one exists, else cloud (union);
     *  - anything else: local wins.
     */
    private fun mergeProgressKey(
        key: String,
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            key.endsWith("_completed") || key.endsWith("_skipped") -> trueStringWins(local, cloud)

            key.endsWith("_best_moves") -> minInt(local, cloud)

            key in CONSUMABLE_KEYS -> maxInt(local, cloud)

            // Coin rewards are credited once per (level, position). A stale
            // device restoring an older ledger must not replace the cloud's
            // entries — union keeps every credit and prevents re-crediting
            // coins after a cloud merge (audit carry-over from Task 9).
            key == "coin_ledger" -> unionSets(local, cloud)

            key == "coin_ledger_seeded" -> trueWins(local, cloud)

            key.endsWith("_stars") -> maxInt(local, cloud)

            key.endsWith("_replay") -> local ?: cloud

            else -> local
        }

    /** Daily (mirrors DailyRepository.recordResult): done max, moves min, stars max. */
    private fun mergeDailyKey(
        key: String,
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            key.endsWith("_done") -> maxInt(local, cloud)
            key.endsWith("_moves") -> minInt(local, cloud)
            key.endsWith("_stars") -> maxInt(local, cloud)
            else -> local
        }

    /** Achievements: unlocked set unions; monotonic counters keep the max. */
    private fun mergeAchievementKey(
        key: String,
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            key == "unlocked" -> unionSets(local, cloud)
            else -> maxInt(local, cloud)
        }

    private fun maxInt(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> {
                cloud
            }

            else -> {
                val l = local.asIntOrNull()
                val c = cloud.asIntOrNull()
                when {
                    c == null -> local

                    // malformed cloud — keep local
                    l == null -> cloud

                    // malformed local — cloud repairs it
                    c > l -> cloud

                    else -> local
                }
            }
        }

    private fun minInt(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> {
                cloud
            }

            else -> {
                val l = local.asIntOrNull()
                val c = cloud.asIntOrNull()
                when {
                    l == null -> cloud

                    // malformed local — cloud repairs it
                    c == null -> local

                    // malformed cloud — keep local
                    c in 1 until l -> cloud

                    else -> local
                }
            }
        }

    private fun trueWins(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> cloud
            cloud.asBoolean() -> cloud
            else -> local
        }

    private fun trueStringWins(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> cloud
            cloud.asString() == "true" -> cloud
            else -> local
        }

    private fun unionSets(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> {
                cloud
            }

            else -> {
                val l = runCatching { local.asStringSet() }.getOrNull()
                val c = runCatching { cloud.asStringSet() }.getOrNull()
                when {
                    l == null -> cloud

                    // malformed local — cloud repairs it
                    c == null -> local

                    // malformed cloud — keep local
                    else -> SyncEntry.ofStringSet(l + c)
                }
            }
        }

    const val STORE_PROGRESS = "turn_progress"
    const val STORE_STATS = "turn_stats"
    const val STORE_DAILY = "turn_daily"
    const val STORE_ACHIEVEMENTS = "turn_achievements"
    const val STORE_SETTINGS = "turn_settings"
    const val STORE_SECRETS = "turn_secrets"
    const val STORE_ENDLESS = "turn_endless"

    /** Stores synced to the cloud, in stable order (excludes turn_pending / turn_analytics). */
    val SYNCED_STORES =
        listOf(
            STORE_PROGRESS,
            STORE_STATS,
            STORE_DAILY,
            STORE_ACHIEVEMENTS,
            STORE_SETTINGS,
            STORE_SECRETS,
            STORE_ENDLESS,
        )
}
