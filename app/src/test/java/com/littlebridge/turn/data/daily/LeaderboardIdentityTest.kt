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
}
