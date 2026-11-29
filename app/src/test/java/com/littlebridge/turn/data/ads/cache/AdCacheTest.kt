package com.littlebridge.turn.data.ads.cache

import com.littlebridge.turn.data.ads.core.AdPlacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdCacheTest {
    @Test
    fun putAndGetReturnsAdObject() {
        val cache = AdCache()
        val adObject = Any()
        cache.put(AdPlacement.LEVEL_COMPLETE, adObject, "admob")
        assertEquals(adObject, cache.get(AdPlacement.LEVEL_COMPLETE)?.adObject)
    }

    @Test
    fun getReturnsNullWhenNotCached() {
        val cache = AdCache()
        assertNull(cache.get(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun hasValidReturnsTrueAfterPut() {
        val cache = AdCache()
        cache.put(AdPlacement.LEVEL_COMPLETE, Any(), "admob")
        assertTrue(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun hasValidReturnsFalseWhenNotCached() {
        val cache = AdCache()
        assertFalse(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun takeRemovesAdFromCache() {
        val cache = AdCache()
        val adObject = Any()
        cache.put(AdPlacement.LEVEL_COMPLETE, adObject, "admob")
        assertEquals(adObject, cache.take(AdPlacement.LEVEL_COMPLETE)?.adObject)
        assertFalse(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun takeReturnsNullWhenNotCached() {
        val cache = AdCache()
        assertNull(cache.take(AdPlacement.LEVEL_COMPLETE))
    }

    @Test
    fun invalidateRemovesSpecificPlacement() {
        val cache = AdCache()
        cache.put(AdPlacement.LEVEL_COMPLETE, Any(), "admob")
        cache.put(AdPlacement.EXTRA_LIFE, Any(), "admob")
        cache.invalidate(AdPlacement.LEVEL_COMPLETE)
        assertFalse(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
        assertTrue(cache.hasValid(AdPlacement.EXTRA_LIFE))
    }

    @Test
    fun clearRemovesAllEntries() {
        val cache = AdCache()
        cache.put(AdPlacement.LEVEL_COMPLETE, Any(), "admob")
        cache.put(AdPlacement.EXTRA_LIFE, Any(), "admob")
        cache.clear()
        assertFalse(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
        assertFalse(cache.hasValid(AdPlacement.EXTRA_LIFE))
    }

    @Test
    fun expiredEntryReturnsNull() {
        // Deterministic clock: no Thread.sleep and no wall-clock race.
        var now = 1_000L
        val cache = AdCache(ttlMillis = 1L, clock = { now })
        cache.put(AdPlacement.LEVEL_COMPLETE, Any(), "admob")
        assertTrue(cache.hasValid(AdPlacement.LEVEL_COMPLETE))
        now += 10L
        assertNull(cache.get(AdPlacement.LEVEL_COMPLETE))
    }
}
