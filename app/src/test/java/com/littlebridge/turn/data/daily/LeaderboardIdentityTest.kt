package com.littlebridge.turn.data.daily

import org.junit.Assert.assertEquals
import org.junit.Test

/** Anonymous identity normalization must not depend on any UI locale. */
class LeaderboardIdentityTest {
    @Test
    fun `repository normalizes anonymous identity independent of viewer locale`() {
        assertEquals("" to true, leaderboardIdentity(displayName = null, anonymous = null))
        assertEquals("" to true, leaderboardIdentity(displayName = "", anonymous = false))
        assertEquals("" to true, leaderboardIdentity(displayName = "Player", anonymous = null))
        assertEquals("" to true, leaderboardIdentity(displayName = "Spieler", anonymous = true))
        assertEquals("Milo" to false, leaderboardIdentity(displayName = "Milo", anonymous = false))
    }

    @Test
    fun `long display names are capped to the Firestore rules limit`() {
        val longName = "M".repeat(120)
        val (name, anonymous) = normalizeLeaderboardName(longName, false)
        assertEquals(40, name.length)
        assertEquals(false, anonymous)
        assertEquals("" to true, normalizeLeaderboardName("M".repeat(120), true))
    }
}
