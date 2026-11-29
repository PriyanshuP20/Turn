package com.littlebridge.turn.data.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Merge-rule tests for cloud save (BACKEND_TRACKER §7 D.1). The hard
 * invariant: a restore never loses a best — same keep-best semantics as
 * ProgressRepository.saveLevelResult (stars max, moves min).
 */
class MergeEngineTest {
    @Test
    fun `progress stars keep the maximum`() {
        val local = mapOf("level_007_stars" to SyncEntry.ofInt(2))
        val cloud = mapOf("level_007_stars" to SyncEntry.ofInt(3))
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals(3, merged["level_007_stars"]!!.asInt())
    }

    @Test
    fun `progress best moves keep the minimum`() {
        val local = mapOf("level_007_best_moves" to SyncEntry.ofInt(4))
        val cloud = mapOf("level_007_best_moves" to SyncEntry.ofInt(6))
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals(4, merged["level_007_best_moves"]!!.asInt())
    }

    @Test
    fun `progress completed wins when either side is true`() {
        val local = mapOf("level_003_completed" to SyncEntry.ofString("false"))
        val cloud = mapOf("level_003_completed" to SyncEntry.ofString("true"))
        assertEquals(
            "true",
            MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)["level_003_completed"]!!.asString(),
        )
        val reverse = MergeEngine.merge(MergeEngine.STORE_PROGRESS, cloud, local)
        assertEquals("true", reverse["level_003_completed"]!!.asString())
    }

    @Test
    fun `progress skipped and skip tokens merge with OR and max`() {
        val local =
            mapOf(
                "level_004_skipped" to SyncEntry.ofString("true"),
                "skip_tokens" to SyncEntry.ofInt(1),
            )
        val cloud =
            mapOf(
                "level_004_skipped" to SyncEntry.ofString("false"),
                "skip_tokens" to SyncEntry.ofInt(2),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals("true", merged["level_004_skipped"]!!.asString())
        assertEquals(2, merged["skip_tokens"]!!.asInt())
    }

    @Test
    fun `cloud-only level fills the local gap`() {
        val local = mapOf("level_001_stars" to SyncEntry.ofInt(3))
        val cloud =
            mapOf(
                "level_001_stars" to SyncEntry.ofInt(1),
                "level_002_stars" to SyncEntry.ofInt(2),
                "level_002_best_moves" to SyncEntry.ofInt(5),
                "level_002_completed" to SyncEntry.ofString("true"),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals(3, merged["level_001_stars"]!!.asInt())
        assertEquals(2, merged["level_002_stars"]!!.asInt())
        assertEquals(5, merged["level_002_best_moves"]!!.asInt())
        assertEquals("true", merged["level_002_completed"]!!.asString())
    }

    @Test
    fun `progress replays prefer the local recording`() {
        val local = mapOf("level_009_replay" to SyncEntry.ofString("CCW"))
        val cloud = mapOf("level_009_replay" to SyncEntry.ofString("WCC"))
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals("CCW", merged["level_009_replay"]!!.asString())
        val empty = MergeEngine.merge(MergeEngine.STORE_PROGRESS, emptyMap(), cloud)
        assertEquals("WCC", empty["level_009_replay"]!!.asString())
    }

    @Test
    fun `daily done max moves min stars max`() {
        val local =
            mapOf(
                "daily_20000_done" to SyncEntry.ofInt(1),
                "daily_20000_moves" to SyncEntry.ofInt(7),
                "daily_20000_stars" to SyncEntry.ofInt(1),
            )
        val cloud =
            mapOf(
                "daily_20000_done" to SyncEntry.ofInt(1),
                "daily_20000_moves" to SyncEntry.ofInt(9),
                "daily_20000_stars" to SyncEntry.ofInt(3),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_DAILY, local, cloud)
        assertEquals(7, merged["daily_20000_moves"]!!.asInt())
        assertEquals(3, merged["daily_20000_stars"]!!.asInt())
    }

    @Test
    fun `stats counters never go backwards`() {
        val local = mapOf("total_turns" to SyncEntry.ofInt(120))
        val cloud = mapOf("total_turns" to SyncEntry.ofInt(100))
        assertEquals(120, MergeEngine.merge(MergeEngine.STORE_STATS, local, cloud)["total_turns"]!!.asInt())
        val otherWay = MergeEngine.merge(MergeEngine.STORE_STATS, cloud, local)
        assertEquals(120, otherWay["total_turns"]!!.asInt())
    }

    @Test
    fun `achievements unlock sets union and counters max`() {
        val local =
            mapOf(
                "unlocked" to SyncEntry.ofStringSet(setOf("first_turn")),
                "perfect_count" to SyncEntry.ofInt(3),
            )
        val cloud =
            mapOf(
                "unlocked" to SyncEntry.ofStringSet(setOf("first_turn", "streak_7")),
                "perfect_count" to SyncEntry.ofInt(6),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_ACHIEVEMENTS, local, cloud)
        assertEquals(setOf("first_turn", "streak_7"), merged["unlocked"]!!.asStringSet())
        assertEquals(6, merged["perfect_count"]!!.asInt())
    }

    @Test
    fun `secrets stay unlocked once either device knows them`() {
        val local = mapOf("secret_world_unlocked" to SyncEntry.ofBoolean(true))
        val cloud = mapOf("secret_world_unlocked" to SyncEntry.ofBoolean(false))
        val merged = MergeEngine.merge(MergeEngine.STORE_SECRETS, local, cloud)
        assertTrue(merged["secret_world_unlocked"]!!.asBoolean())
    }

    @Test
    fun `endless best run keeps the maximum`() {
        val local = mapOf("endless_best_run" to SyncEntry.ofInt(2))
        val cloud = mapOf("endless_best_run" to SyncEntry.ofInt(5))
        assertEquals(5, MergeEngine.merge(MergeEngine.STORE_ENDLESS, local, cloud)["endless_best_run"]!!.asInt())
    }

    @Test
    fun `settings keep the device in hand but adopt unknown cloud keys`() {
        val local =
            mapOf(
                "theme" to SyncEntry.ofString("aurora"),
                "sound_enabled" to SyncEntry.ofBoolean(true),
            )
        val cloud =
            mapOf(
                "theme" to SyncEntry.ofString("sunset"),
                "selected_character" to SyncEntry.ofString("MILO"),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_SETTINGS, local, cloud)
        assertEquals("aurora", merged["theme"]!!.asString())
        assertEquals("MILO", merged["selected_character"]!!.asString())
        assertTrue(merged["sound_enabled"]!!.asBoolean())
    }

    @Test
    fun `empty local with full cloud is a clean restore`() {
        val cloud =
            mapOf(
                "level_001_completed" to SyncEntry.ofString("true"),
                "level_001_stars" to SyncEntry.ofInt(3),
                "level_001_best_moves" to SyncEntry.ofInt(2),
            )
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, emptyMap(), cloud)
        assertEquals(3, merged["level_001_stars"]!!.asInt())
        assertEquals(2, merged["level_001_best_moves"]!!.asInt())
    }

    @Test
    fun `both empty stays empty`() {
        assertTrue(MergeEngine.merge(MergeEngine.STORE_PROGRESS, emptyMap(), emptyMap()).isEmpty())
    }
}

// ── Regression: per-key resilience + lifetime counters (doc #12/#28) ──

class MergeEngineFixTest {
    @Test
    fun `malformed cloud entry falls back to the local value`() {
        val local = mapOf("level_007_stars" to SyncEntry.ofInt(2))
        // A string where a number belongs — merge must not throw or write junk.
        val cloud = mapOf("level_007_stars" to SyncEntry.ofString("not-a-number"))
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals(2, merged["level_007_stars"]!!.asInt())
    }

    @Test
    fun `malformed local entry still allows a valid cloud value`() {
        val local = mapOf("level_007_stars" to SyncEntry.ofString("junk"))
        val cloud = mapOf("level_007_stars" to SyncEntry.ofInt(3))
        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)
        assertEquals(3, merged["level_007_stars"]!!.asInt())
    }

    @Test
    fun `coin ledger unions across devices so stale credits never re-credit`() {
        // The local device lagged behind the cloud: it knows about reward A
        // but not B. A replace-style merge would drop B and let the next
        // replay credit it a second time. Both entries must survive.
        val local =
            mapOf(
                "coin_ledger" to SyncEntry.ofStringSet(setOf("level_001|1,2", "level_002|3,4")),
                "coin_ledger_seeded" to SyncEntry.ofBoolean(true),
            )
        val cloud =
            mapOf(
                "coin_ledger" to SyncEntry.ofStringSet(setOf("level_002|3,4", "level_003|2,2|2x")),
                "coin_ledger_seeded" to SyncEntry.ofBoolean(false),
            )

        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)

        assertEquals(
            setOf("level_001|1,2", "level_002|3,4", "level_003|2,2|2x"),
            merged["coin_ledger"]!!.asStringSet(),
        )
        assertTrue(merged["coin_ledger_seeded"]!!.asBoolean())

        // Symmetry: the other device restoring this snapshot keeps all credits.
        val reverse = MergeEngine.merge(MergeEngine.STORE_PROGRESS, cloud, local)
        assertEquals(
            setOf("level_001|1,2", "level_002|3,4", "level_003|2,2|2x"),
            reverse["coin_ledger"]!!.asStringSet(),
        )
        assertTrue(reverse["coin_ledger_seeded"]!!.asBoolean())
    }

    @Test
    fun `equal epoch push merge is symmetric and keeps both devices keys`() {
        val deviceA =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(4),
                "level_001_stars" to SyncEntry.ofInt(3),
                "only_a_stars" to SyncEntry.ofInt(2),
            )
        val deviceB =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(4),
                "level_001_stars" to SyncEntry.ofInt(1),
                "only_b_stars" to SyncEntry.ofInt(5),
            )

        val ab = MergeEngine.merge(MergeEngine.STORE_PROGRESS, deviceA, deviceB)
        val ba = MergeEngine.merge(MergeEngine.STORE_PROGRESS, deviceB, deviceA)

        assertEquals(3, ab["level_001_stars"]!!.asInt())
        assertEquals(2, ab["only_a_stars"]!!.asInt())
        assertEquals(5, ab["only_b_stars"]!!.asInt())
        assertEquals(ab, ba)
    }

    @Test
    fun `total_coins_collected merges by maximum`() {
        val local = mapOf("total_coins_collected" to SyncEntry.ofInt(40))
        val cloud = mapOf("total_coins_collected" to SyncEntry.ofInt(15))
        assertEquals(
            40,
            MergeEngine.merge(MergeEngine.STORE_STATS, local, cloud)["total_coins_collected"]!!.asInt(),
        )
        assertEquals(
            40,
            MergeEngine.merge(MergeEngine.STORE_STATS, cloud, local)["total_coins_collected"]!!.asInt(),
        )
    }
}
