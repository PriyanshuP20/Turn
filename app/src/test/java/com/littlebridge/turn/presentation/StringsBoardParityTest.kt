package com.littlebridge.turn.presentation

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Locale contract for [strings_board.xml]: every key and every ordered
 * positional format argument must match English. Guards the FX-71 board
 * descriptions and the FX-85 plural/localised copy added in this workstream.
 */
class StringsBoardParityTest {
    private val localeFiles =
        listOf(
            "values" to resourceFile("values/strings_board.xml"),
            "values-de" to resourceFile("values-de/strings_board.xml"),
            "values-es" to resourceFile("values-es/strings_board.xml"),
        )

    @Test
    fun boardResourcesHaveSameKeysAndFormatArgsAcrossLocales() {
        val resources = localeFiles.associate { (locale, file) -> locale to parse(file) }
        val english = resources.getValue("values")

        val problems = mutableListOf<String>()
        resources.forEach { (locale, entries) ->
            if (locale == "values") return@forEach
            (english.keys - entries.keys).sorted().forEach { key ->
                problems += "$locale is missing string \"$key\""
            }
            (entries.keys - english.keys).sorted().forEach { key ->
                problems += "$locale has string \"$key\" which is absent from values/strings_board.xml"
            }
        }
        english.keys.sorted().forEach { key ->
            val expected = english.getValue(key)
            resources.forEach { (locale, entries) ->
                val actual = entries[key] ?: return@forEach
                if (actual != expected) {
                    problems += "$locale \"$key\" has format args $actual but values has $expected"
                }
            }
        }

        assertTrue(
            "strings_board.xml is not in parity:\n" +
                problems.joinToString(separator = "\n") { "  - $it" },
            problems.isEmpty(),
        )
    }

    @Test
    fun everyBallColourHasBothAWordAndAShapeCueInEveryLocale() {
        val colours = listOf("red", "blue", "green", "yellow", "neutral")
        localeFiles.forEach { (locale, file) ->
            val keys = parse(file).keys
            colours.forEach { colour ->
                assertTrue("$locale missing board_color_$colour", "board_color_$colour" in keys)
                assertTrue("$locale missing board_cue_$colour", "board_cue_$colour" in keys)
            }
        }
    }

    /** Returns each `<string>`/`<plurals>` key mapped to its ordered format args. */
    private fun parse(file: File): Map<String, List<Int>> {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
        val document = factory.newDocumentBuilder().parse(file)
        val entries = linkedMapOf<String, List<Int>>()
        val children = document.documentElement.childNodes
        (0 until children.length)
            .mapNotNull { children.item(it) as? Element }
            .filter { it.tagName == "string" || it.tagName == "plurals" }
            .filter { it.getAttribute("name").isNotEmpty() }
            .forEach { entries[it.getAttribute("name")] = formatArguments(it.textContent) }
        return entries
    }

    private fun formatArguments(text: String): List<Int> = Regex("""%(\d+)\$""").findAll(text).map { it.groupValues[1].toInt() }.toList()

    private fun resourceFile(relativePath: String): File = File(resourceDir(), relativePath)

    private fun resourceDir(): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            val current = directory ?: return@repeat
            listOf("app/src/main/res", "src/main/res").forEach { relativePath ->
                val candidate = File(current, relativePath)
                if (File(candidate, "values/strings.xml").isFile) return candidate
            }
            directory = current.parentFile
        }
        throw AssertionError("Could not locate app/src/main/res from ${System.getProperty("user.dir")}")
    }
}
