package com.littlebridge.turn.presentation

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Guards the locale contract for user-visible string resources.
 *
 * Every key present in `values/strings.xml` must exist in `values-de` and
 * `values-es`, and the ordered positional format arguments of each key must
 * match English so that `String.format`-style calls render correctly.
 */
class StringResourceParityTest {
    private val localeFiles =
        listOf(
            "values" to resourceFile("values/strings.xml"),
            "values-de" to resourceFile("values-de/strings.xml"),
            "values-es" to resourceFile("values-es/strings.xml"),
        )

    @Test
    fun allLocalesHaveTheSameKeysAndFormatArgs() {
        val resources = localeFiles.associate { (locale, file) -> locale to parse(file) }
        val english = resources.getValue("values")

        val problems = mutableListOf<String>()

        resources.forEach { (locale, entries) ->
            if (locale == "values") return@forEach

            (english.keys - entries.keys).sorted().forEach { key ->
                problems += "$locale is missing string \"$key\""
            }
            (entries.keys - english.keys).sorted().forEach { key ->
                problems += "$locale has string \"$key\" which is absent from values/strings.xml"
            }
        }

        english.keys.sorted().forEach { key ->
            val expected = english.getValue(key)
            resources.forEach { (locale, entries) ->
                val actual = entries[key] ?: return@forEach
                if (actual != expected) {
                    problems +=
                        "$locale \"$key\" has format args $actual but values/strings.xml has $expected"
                }
            }
        }

        assertTrue(
            "String resources are not in parity across locales:\n" +
                problems.joinToString(separator = "\n") { "  - $it" },
            problems.isEmpty(),
        )
    }

    /** Returns each `<string>`/`<plurals>` key mapped to its ordered format-argument indexes. */
    private fun parse(file: File): Map<String, List<Int>> {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                // Strings files are local build inputs; never resolve external entities.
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

    private fun formatArguments(text: String): List<Int> =
        ARGUMENT_PATTERN.findAll(text).map { it.groupValues[1].toInt() }.distinct().toList()

    private fun resourceFile(relativePath: String): File = File(resourceDir(), relativePath)

    /**
     * Locates `res/` from the `app/` module dir or from the repository root, which covers
     * Gradle, IDE and command-line test invocations.
     */
    private fun resourceDir(): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(MAX_SEARCH_DEPTH) {
            val current = directory ?: return@repeat
            listOf("app/src/main/res", "src/main/res").forEach { relativePath ->
                val candidate = File(current, relativePath)
                if (File(candidate, "values/strings.xml").isFile) return candidate
            }
            directory = current.parentFile
        }
        throw AssertionError(
            "Could not locate app/src/main/res from ${System.getProperty("user.dir")}",
        )
    }

    private companion object {
        const val MAX_SEARCH_DEPTH = 6
        val ARGUMENT_PATTERN = Regex("""%(\d+)\$[a-z]""")
    }
}
