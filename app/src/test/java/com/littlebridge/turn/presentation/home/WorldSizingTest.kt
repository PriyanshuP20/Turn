package com.littlebridge.turn.presentation.home

import com.littlebridge.turn.data.progress.SettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Test

/** Task 9: worlds are 10 levels wide everywhere, including home and Milo beats. */
class WorldSizingTest {
    @Test
    fun worldIndexUsesTenLevelsPerWorld() {
        assertEquals(10, SettingsRepository.LEVELS_PER_WORLD)
        assertEquals(0, SettingsRepository.worldIndexOf(1))
        assertEquals(0, SettingsRepository.worldIndexOf(10))
        assertEquals(1, SettingsRepository.worldIndexOf(11))
        assertEquals(6, SettingsRepository.worldIndexOf(61))
    }
}
