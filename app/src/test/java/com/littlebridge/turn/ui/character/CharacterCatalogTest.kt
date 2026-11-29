package com.littlebridge.turn.ui.character

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Character roster guarantees (task: "12 new characters"): every id maps to
 * a persona, personas are visually distinct, and the roster size adds up.
 */
class CharacterCatalogTest {
    @Test
    fun `roster holds the classic pair plus twelve new characters`() {
        assertEquals(14, CharacterId.entries.size)
        val newRoster =
            setOf(
                CharacterId.WISP,
                CharacterId.SPROUT,
                CharacterId.BOUNCE,
                CharacterId.MAGMA,
                CharacterId.FROST,
                CharacterId.GLOOP,
                CharacterId.NOVA,
                CharacterId.UMBRA,
                CharacterId.BIT,
                CharacterId.BUMBLE,
                CharacterId.BUBBLES,
                CharacterId.ASTRA,
            )
        assertEquals(12, newRoster.size)
        assertTrue(CharacterId.entries.containsAll(newRoster))
    }

    @Test
    fun `base characters are unlocked and ad-locked characters are not`() {
        // Only Classic and Milo are free; all others are ad-locked
        val alwaysUnlocked =
            setOf(
                CharacterId.CLASSIC_BALL,
                CharacterId.MILO,
            )
        alwaysUnlocked.forEach { id ->
            assertTrue("${id.name} should be unlocked by default", id.unlocked)
        }
        // Remaining 12 are ad-locked (unlock via rewarded ad for 3 hours)
        val adLocked =
            setOf(
                CharacterId.WISP,
                CharacterId.SPROUT,
                CharacterId.BOUNCE,
                CharacterId.MAGMA,
                CharacterId.FROST,
                CharacterId.GLOOP,
                CharacterId.NOVA,
                CharacterId.UMBRA,
                CharacterId.BIT,
                CharacterId.BUMBLE,
                CharacterId.BUBBLES,
                CharacterId.ASTRA,
            )
        adLocked.forEach { id ->
            assertTrue("${id.name} should be ad-locked by default", !id.unlocked)
        }
    }

    @Test
    fun `every character resolves to a persona with a real name`() {
        CharacterId.entries.forEach { id ->
            assertTrue(id.nameRes != 0)
            assertTrue(characterPersona(id).identityColor.alpha > 0f)
        }
    }

    @Test
    fun `personas are visually distinct by identity color`() {
        val colors = CharacterId.entries.map { characterPersona(it).identityColor }
        assertEquals(colors.size, colors.toSet().size)
    }

    @Test
    fun `personas differ in animation physics - not only color`() {
        // At least four distinct squash personalities across the roster.
        val squashGains = CharacterId.entries.map { characterPersona(it).squashGain }.toSet()
        assertTrue("expected varied squash physics, got $squashGains", squashGains.size >= 4)
        // At least four distinct trails.
        val trails = CharacterId.entries.map { characterPersona(it).trail }.toSet()
        assertTrue(trails.size >= 4)
    }

    @Test
    fun `unknown stored raw falls back to classic`() {
        assertEquals(CharacterId.CLASSIC_BALL, CharacterId.from(null))
        assertEquals(CharacterId.CLASSIC_BALL, CharacterId.from("GONE"))
        assertEquals(CharacterId.MILO, CharacterId.from("MILO"))
    }

    @Test
    fun `bounce is springier than magma`() {
        assertTrue(
            characterPersona(CharacterId.BOUNCE).squashGain >
                characterPersona(CharacterId.MAGMA).squashGain,
        )
    }

    @Test
    fun `floaters hover while grounders do not`() {
        assertTrue(characterPersona(CharacterId.WISP).bobAmp > 0f)
        assertTrue(characterPersona(CharacterId.BUBBLES).bobAmp > 0f)
        assertEquals(0f, characterPersona(CharacterId.GLOOP).bobAmp, 0.0001f)
        assertNotEquals(
            characterPersona(CharacterId.WISP).face,
            characterPersona(CharacterId.BIT).face,
        )
    }
}
