package com.littlebridge.turn.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the version decision engine (PRD §37 — Testing Matrix).
 *
 * Canonical rules (PRD §3, §41):
 *   force_update_version = minimum versionCode required to use the app
 *   soft_update_version  = minimum versionCode recommended for users
 *   force_update_version <= soft_update_version (PRD §5)
 *
 *   versionCode < force_update_version         → FORCE
 *   force_update_version <= versionCode < soft_update_version → SOFT
 *   versionCode >= soft_update_version         → NONE
 *
 * Comparison is strictly `<` (not `<=`) — equal version codes do not trigger update.
 * Invalid config (force > soft) → NONE (fail-open, PRD §5).
 */
class UpdateCheckerTest {
    private fun checker(currentVersionCode: Long): UpdateChecker {
        return UpdateChecker(FakeVersionProvider(currentVersionCode))
    }

    // ── Test 1: current below force threshold → FORCE ──
    @Test
    fun `version below force threshold triggers FORCE`() {
        val config = UpdateConfig(forceUpdateVersion = 103, softUpdateVersion = 105)
        val decision = checker(100).evaluate(config)
        assertEquals(UpdateRequirement.FORCE, decision.requirement)
        assertEquals(103L, decision.targetVersionCode)
    }

    // ── Test 2: version equal to force threshold → SOFT (not FORCE) ──
    @Test
    fun `version equal to force threshold is SOFT not FORCE`() {
        val config = UpdateConfig(forceUpdateVersion = 103, softUpdateVersion = 105)
        val decision = checker(103).evaluate(config)
        assertEquals(UpdateRequirement.SOFT, decision.requirement)
    }

    // ── Test 3: version between force and soft → SOFT ──
    @Test
    fun `version between force and soft triggers SOFT`() {
        val config = UpdateConfig(forceUpdateVersion = 103, softUpdateVersion = 105)
        val decision = checker(104).evaluate(config)
        assertEquals(UpdateRequirement.SOFT, decision.requirement)
        assertEquals(105L, decision.targetVersionCode)
    }

    // ── Test 4: version equal to soft threshold → NONE ──
    @Test
    fun `version equal to soft threshold is NONE`() {
        val config = UpdateConfig(forceUpdateVersion = 103, softUpdateVersion = 105)
        val decision = checker(105).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Test 5: version above soft threshold → NONE ──
    @Test
    fun `version above soft threshold is NONE`() {
        val config = UpdateConfig(forceUpdateVersion = 103, softUpdateVersion = 105)
        val decision = checker(106).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Test 6: force and soft equal, version below → FORCE ──
    @Test
    fun `force and soft equal still triggers FORCE below threshold`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 100)
        val decision = checker(99).evaluate(config)
        assertEquals(UpdateRequirement.FORCE, decision.requirement)
    }

    // ── Test 7: invalid config (force > soft) → NONE (fail-open) ──
    @Test
    fun `invalid config with force greater than soft fails open to NONE`() {
        val config = UpdateConfig(forceUpdateVersion = 105, softUpdateVersion = 103)
        val decision = checker(100).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Null config → NONE (fail-open) ──
    @Test
    fun `null config results in NONE`() {
        val decision = checker(100).evaluate(null)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Zero values → invalid → NONE ──
    @Test
    fun `zero force version is invalid and results in NONE`() {
        val config = UpdateConfig(forceUpdateVersion = 0, softUpdateVersion = 100)
        val decision = checker(50).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    @Test
    fun `zero soft version is invalid and results in NONE`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 0)
        val decision = checker(50).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Scenario A: force=100, soft=98 is invalid (force > soft) → NONE ──
    @Test
    fun `scenario A invalid config fails open`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 98)
        val decision = checker(97).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Scenario B: valid config, version between force and soft → SOFT ──
    @Test
    fun `scenario B soft update with valid config`() {
        val config = UpdateConfig(forceUpdateVersion = 98, softUpdateVersion = 100)
        val decision = checker(99).evaluate(config)
        assertEquals(UpdateRequirement.SOFT, decision.requirement)
    }

    // ── Scenario C: version equal to soft → NONE ──
    @Test
    fun `scenario C already current`() {
        val config = UpdateConfig(forceUpdateVersion = 98, softUpdateVersion = 100)
        val decision = checker(100).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Scenario D: user is ahead → NONE ──
    @Test
    fun `scenario D user is ahead`() {
        val config = UpdateConfig(forceUpdateVersion = 98, softUpdateVersion = 100)
        val decision = checker(101).evaluate(config)
        assertEquals(UpdateRequirement.NONE, decision.requirement)
    }

    // ── Config validity ──
    @Test
    fun `valid config when force equals soft`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 100)
        assertTrue(config.isValid)
    }

    @Test
    fun `valid config when force less than soft`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 105)
        assertTrue(config.isValid)
    }

    @Test
    fun `invalid config when force greater than soft`() {
        val config = UpdateConfig(forceUpdateVersion = 105, softUpdateVersion = 100)
        assertFalse(config.isValid)
    }

    @Test
    fun `invalid config when force is zero`() {
        val config = UpdateConfig(forceUpdateVersion = 0, softUpdateVersion = 100)
        assertFalse(config.isValid)
    }

    @Test
    fun `invalid config when soft is zero`() {
        val config = UpdateConfig(forceUpdateVersion = 100, softUpdateVersion = 0)
        assertFalse(config.isValid)
    }

    // ── Negative values ──
    @Test
    fun `negative force version is invalid`() {
        val config = UpdateConfig(forceUpdateVersion = -1, softUpdateVersion = 100)
        assertFalse(config.isValid)
    }

    /** Fake version provider for testing. */
    private class FakeVersionProvider(private val versionCode: Long) : VersionProvider {
        override fun getVersionCode(): Long = versionCode

        override fun getVersionName(): String = "1.0.0"
    }
}
