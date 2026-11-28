package com.littlebridge.turn.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Navigation contract (audit P1-15): the game route is the only parameterized
 * destination, and the payload that cannot travel as a nav argument must
 * round-trip through the PendingGame snapshot used on process-death restore.
 */
class NavigationRouteTest {
    @Test
    fun `static routes are unique and the game route is parameterized`() {
        val staticRoutes =
            listOf(
                Routes.HOME,
                Routes.LEVELS,
                Routes.SETTINGS,
                Routes.ACHIEVEMENTS,
                Routes.DAILY,
                Routes.ENDLESS,
                Routes.CUSTOM,
                Routes.EDITOR,
                Routes.CHARACTERS,
                Routes.PREMIUM,
                Routes.PROFILE,
                Routes.CAMPAIGN_COMPLETE,
            )
        assertEquals(staticRoutes.size, staticRoutes.toSet().size)
        assertTrue(Routes.GAME.contains("{levelId}"))
        assertTrue(staticRoutes.none { it.contains("{") })
    }

    @Test
    fun `game route carries every supported level id verbatim`() {
        for (id in listOf("level_001", "level_100", "daily", "endless", "sandbox", "custom_1234")) {
            assertEquals("game/$id", Routes.game(id))
        }
    }

    @Test
    fun `pending payload restores after the in-memory singleton is wiped`() {
        val snapshot =
            PendingGameSnapshot(
                level = null,
                challenge = Challenge.FRAGILE,
                endlessDifficulty = 4,
                seedCode = "NAV123",
                sandbox = true,
                stackedChallenges = listOf(Challenge.MIRROR, Challenge.FOG),
            )
        PendingGame.restore(snapshot)
        val saved = PendingGame.snapshot()

        PendingGame.reset()
        assertEquals(null, PendingGame.level)
        assertEquals(null, PendingGame.challenge)

        PendingGame.restore(saved)
        assertEquals(snapshot, PendingGame.snapshot())
        assertEquals(listOf(Challenge.MIRROR, Challenge.FOG), PendingGame.stackedChallenges)
    }
}
