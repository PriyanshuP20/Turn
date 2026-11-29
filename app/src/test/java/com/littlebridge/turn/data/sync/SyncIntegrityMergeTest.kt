package com.littlebridge.turn.data.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sync integrity (P1-3/P1-4): malformed `(t,v)` pairs must never reach a
 * merged snapshot, and a reset must be able to tombstone older progress
 * instead of losing to keep-best merge rules.
 */
class SyncIntegrityMergeTest {
    @Test
    fun malformedCloudEntriesDropped() {
        val local = mapOf("level_007_stars" to SyncEntry.ofInt(2))
        val cloud =
            mapOf(
                "level_007_stars" to SyncEntry("i", "not-a-number"),
                "level_008_stars" to SyncEntry("unknown", 3),
                "level_009_stars" to SyncEntry("ss", listOf(1, 2)),
                "level_010_stars" to SyncEntry.ofInt(3),
            )

        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)

        assertEquals(2, merged["level_007_stars"]!!.asInt())
        assertFalse(merged.containsKey("level_008_stars"))
        assertFalse(merged.containsKey("level_009_stars"))
        assertEquals(3, merged["level_010_stars"]!!.asInt())
        assertTrue(merged.values.all { it.isValidSyncEntry() })
    }

    @Test
    fun lowerResetEpochDiscarded() {
        val local =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(7),
                "level_001_stars" to SyncEntry.ofInt(3),
                "skip_tokens" to SyncEntry.ofInt(2),
                "total_coins_collected" to SyncEntry.ofInt(40),
            )
        val cloud =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(4),
                "level_001_stars" to SyncEntry.ofInt(5),
                "skip_tokens" to SyncEntry.ofInt(9),
                "total_coins_collected" to SyncEntry.ofInt(99),
            )

        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)

        assertEquals(7, merged[MergeEngine.RESET_EPOCH]!!.asInt())
        // A stale device cannot resurrect progress or consumables.
        assertEquals(3, merged["level_001_stars"]!!.asInt())
        assertEquals(2, merged["skip_tokens"]!!.asInt())
        assertEquals(40, merged["total_coins_collected"]!!.asInt())
    }

    @Test
    fun higherResetEpochReplacesLocalSnapshot() {
        val local =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(2),
                "level_001_stars" to SyncEntry.ofInt(3),
                "level_002_stars" to SyncEntry.ofInt(3),
            )
        val cloud =
            mapOf(
                MergeEngine.RESET_EPOCH to SyncEntry.ofLong(6),
                "level_001_stars" to SyncEntry.ofInt(1),
            )

        val merged = MergeEngine.merge(MergeEngine.STORE_PROGRESS, local, cloud)

        assertEquals(6, merged[MergeEngine.RESET_EPOCH]!!.asInt())
        assertEquals(1, merged["level_001_stars"]!!.asInt())
        assertFalse(merged.containsKey("level_002_stars"))
    }
}
