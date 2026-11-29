package com.littlebridge.turn.presentation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Player-facing copy must describe what the engine actually does (final review).
 * Every locale is checked: MIRROR flips the balls, ICE turns once, MAGNET pulls
 * every ball, PORTAL ends the ball's path at the exit.
 */
class MechanicsCopyTest {
    private data class Words(
        val balls: String,
        val ball: String,
        val world: String,
        val horizontal: String,
        val turn: String,
        val slide: String,
        val stop: String,
        val every: String,
        val nearest: String,
        val magnet: String,
        val exit: String,
        val land: String,
        val end: String,
        val forbidden: List<String>,
    )

    private val words =
        mapOf(
            "values" to
                Words(
                    balls = "balls",
                    ball = "ball",
                    world = "world",
                    horizontal = "horizontal",
                    turn = "turn",
                    slide = "slide",
                    stop = "stops",
                    every = "every",
                    nearest = "nearest",
                    magnet = "magnet",
                    exit = "exit",
                    land = "lands",
                    end = "end",
                    forbidden = listOf("entire world", "left becomes right", "until", "nearest ball", "continues"),
                ),
            "values-es" to
                Words(
                    balls = "bolas",
                    ball = "bola",
                    world = "mundo",
                    horizontal = "horizontal",
                    turn = "gira",
                    slide = "desliza",
                    stop = "termina",
                    every = "cada",
                    nearest = "más cercano",
                    magnet = "imán",
                    exit = "salida",
                    land = "llega",
                    end = "termina",
                    forbidden = listOf("mundo", "hasta", "bola más cercana", "continúa", "sigue"),
                ),
            "values-de" to
                Words(
                    balls = "bälle",
                    ball = "ball",
                    world = "welt",
                    horizontal = "horizontal",
                    turn = "dreht",
                    slide = "rutscht",
                    stop = "beendet",
                    every = "jeder",
                    nearest = "nächsten",
                    magnet = "magnet",
                    exit = "ausgang",
                    land = "landet",
                    end = "endet",
                    forbidden = listOf("welt", "bis", "nächsten ball", "weiter", "setzt"),
                ),
        )

    @Test
    fun mirrorCopySaysBallsFlipHorizontallyNotTheWorld() {
        words.forEach { (locale, w) ->
            val descriptions = copy(locale, "modifier_desc_mirror", "challenge_mirror_description")
            descriptions.forEach { (key, text) ->
                val lower = text.lowercase()
                assertTrue("$locale $key must name the balls: '$text'", lower.contains(w.balls))
                assertTrue("$locale $key must say horizontal: '$text'", lower.contains(w.horizontal))
                assertFalse("$locale $key must not claim the world flips: '$text'", lower.contains(w.world))
                assertFalse("$locale $key must not claim left/right swap: '$text'", lower.contains("left") || lower.contains("izquierda"))
            }
        }
    }

    @Test
    fun iceCopySaysOneNinetyDegreeTurnThenSlide() {
        words.forEach { (locale, w) ->
            val text = copy(locale, "element_desc_ice").getValue("element_desc_ice").lowercase()
            assertTrue("$locale ICE must mention 90°: '$text'", text.contains("90"))
            assertTrue("$locale ICE must describe a turn: '$text'", text.contains(w.turn))
            assertTrue("$locale ICE must describe a slide: '$text'", text.contains(w.slide))
            assertFalse("$locale ICE must not claim sliding until a wall: '$text'", text.contains(w.forbidden[2]))
        }
    }

    @Test
    fun magnetCopySaysEveryBallIsPulledToItsNearestMagnet() {
        words.forEach { (locale, w) ->
            val text = copy(locale, "element_desc_magnet").getValue("element_desc_magnet").lowercase()
            assertTrue("$locale MAGNET must apply to every ball: '$text'", text.contains(w.every))
            assertTrue("$locale MAGNET must name the nearest magnet: '$text'", text.contains(w.nearest) && text.contains(w.magnet))
            assertFalse(
                "$locale MAGNET must not pull only the nearest ball: '$text'",
                text.contains(w.forbidden[3]),
            )
        }
    }

    @Test
    fun portalCopySaysTheBallEndsAtTheExit() {
        words.forEach { (locale, w) ->
            val text = copy(locale, "element_desc_portal").getValue("element_desc_portal").lowercase()
            assertTrue("$locale PORTAL must name the exit: '$text'", text.contains(w.exit))
            assertTrue("$locale PORTAL must say the ball lands there: '$text'", text.contains(w.land))
            assertTrue("$locale PORTAL must say the path ends there: '$text'", text.contains(w.end))
            assertFalse("$locale PORTAL must not claim it keeps going: '$text'", text.contains(w.forbidden[4]))
        }
    }

    private fun copy(
        locale: String,
        vararg keys: String,
    ): Map<String, String> {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
        val document = factory.newDocumentBuilder().parse(resourceFile(locale))
        val entries = mutableMapOf<String, String>()
        val children = document.documentElement.childNodes
        (0 until children.length)
            .mapNotNull { children.item(it) as? Element }
            .filter { it.tagName == "string" && it.getAttribute("name") in keys }
            .forEach { entries[it.getAttribute("name")] = it.textContent }
        keys.forEach { key -> assertTrue("$locale missing '$key'", key in entries) }
        return entries
    }

    private fun resourceFile(locale: String): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            val current = directory ?: return@repeat
            val candidate = File(current, "app/src/main/res/$locale/strings.xml")
            if (candidate.isFile) return candidate
            directory = current.parentFile
        }
        throw AssertionError("Could not locate $locale/strings.xml")
    }
}
