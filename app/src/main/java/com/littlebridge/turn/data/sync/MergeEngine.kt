package com.littlebridge.turn.data.sync

/**
 * One DataStore preference, tagged with its type so cloud round-trips keep
 * DataStore semantics ("i" Int, "l" Long, "f" Float, "b" Boolean, "s" String,
 * "ss" Set<String>). Firestore stores the Int/Float flavors as Long/Double.
 */
data class SyncEntry(val type: String, val value: Any) {
    fun asInt(): Int =
        when (type) {
            "i" -> value as Int
            "l" -> (value as Long).toInt()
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

/**
 * Pure per-store merge rules for cloud save (BACKEND_TRACKER §7 Phase C).
 *
 * The one hard rule: **a restore must never lose a best** — every rule here
 * mirrors what the local repositories already do on write, so merging a
 * cloud snapshot into local data behaves exactly like the player replaying
 * the same wins locally (stars max / moves min / unlocks OR-wins). Settings
 * are the one exception: the device in hand wins, because the player is
 * actively using it.
 */
object MergeEngine {
    fun merge(
        store: String,
        local: Map<String, SyncEntry>,
        cloud: Map<String, SyncEntry>,
    ): Map<String, SyncEntry> {
        val result = local.toMutableMap()
        for ((key, cloudEntry) in cloud) {
            val localEntry = local[key]
            val merged =
                when (store) {
                    STORE_PROGRESS -> mergeProgressKey(key, localEntry, cloudEntry)
                    STORE_DAILY -> mergeDailyKey(key, localEntry, cloudEntry)
                    STORE_STATS -> maxInt(localEntry, cloudEntry)
                    STORE_ACHIEVEMENTS -> mergeAchievementKey(key, localEntry, cloudEntry)
                    STORE_SECRETS -> trueWins(localEntry, cloudEntry)
                    STORE_ENDLESS -> maxInt(localEntry, cloudEntry)
                    else -> localEntry ?: cloudEntry
                } ?: cloudEntry
            if (merged != null) result[key] = merged
        }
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
            key == "skip_tokens" -> maxInt(local, cloud)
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
            local == null -> cloud
            cloud.asInt() > local.asInt() -> cloud
            else -> local
        }

    private fun minInt(
        local: SyncEntry?,
        cloud: SyncEntry,
    ): SyncEntry? =
        when {
            local == null -> cloud
            else -> {
                val l = local.asInt()
                val c = runCatching { cloud.asInt() }.getOrDefault(Int.MAX_VALUE)
                if (c in 1 until l) cloud else local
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
            local == null -> cloud
            else -> SyncEntry.ofStringSet(local.asStringSet() + cloud.asStringSet())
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
