package com.littlebridge.turn.ui.perf

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * FX-07: the frame-time history is a bounded ring buffer. The old list did
 * `removeAt(0)` on every frame past 1000 entries (O(n) memmove inside the
 * frame-metrics callback); these assertions pin the bounded, oldest-first
 * behaviour the snapshot feeds into P95/P99.
 */
class FrameTimeMonitorRingBufferTest {
    @Test
    fun retainsLastNCapacityEntriesInOrder() {
        val buffer = FrameTimeRingBuffer(capacity = 4)
        (1L..6L).forEach(buffer::add)

        assertEquals(4, buffer.size)
        assertEquals(listOf(3L, 4L, 5L, 6L), buffer.snapshot())
    }

    @Test
    fun wrapsWithoutLosingTheNewestFrame() {
        val buffer = FrameTimeRingBuffer(capacity = 3)
        repeat(10) { buffer.add(it.toLong()) }

        assertEquals(listOf(7L, 8L, 9L), buffer.snapshot())
        buffer.add(10L)
        assertEquals(listOf(8L, 9L, 10L), buffer.snapshot())
    }

    @Test
    fun emptyAndPartiallyFilledBuffersAreSafe() {
        val buffer = FrameTimeRingBuffer(capacity = 5)
        assertEquals(emptyList<Long>(), buffer.snapshot())

        buffer.add(42L)
        assertEquals(listOf(42L), buffer.snapshot())
        assertEquals(1, buffer.size)
    }

    @Test
    fun snapshotIsACopyAndDoesNotAliasInternalStorage() {
        val buffer = FrameTimeRingBuffer(capacity = 2)
        buffer.add(1L)
        buffer.add(2L)
        val snapshot = buffer.snapshot().toMutableList()
        snapshot[0] = 99L

        assertEquals(listOf(1L, 2L), buffer.snapshot())
    }
}
