package com.littlebridge.turn.presentation.stats

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Locale contract for the Journey resources introduced by FX-85 (stats copy
 * plus Milo story beats).
 *
 * Every key in `values/strings_journey.xml` must exist in `values-de` and
 * `values-es`, with the same ordered positional format arguments and the same
 * escaped percent signs so `stringResource` formats every locale identically.
 */
class StringsJourneyParityTest {
    private val localeFiles =
        listOf(
            "values" to resourceFile("values/strings_journey.xml"),
            "values-de" to resourceFile("values-de/strings_journey.xml"),
            "values-es" to resourceFile("values-es/strings_journey.xml"),
        )

    @Test
    fun journeyResourcesHaveSameKeysAndFormatArgsAcrossLocales() {
        val resources = localeFiles.associate { (locale, file) -> locale to parse(file) }
        val english = resources.getValue("values")

        val problems = mutableListOf<String>()
        resources.forEach { (locale, entries) ->
            if (locale == "values") return@forEach
            (english.keys - entries.keys).sorted().forEach { key ->
                problems += "$locale is missing string \"$key\""
            }
            (entries.keys - english.keys).sorted().forEach { key ->
                problems += "$locale has string \"$key\" which is absent from values/strings_journey.xml"
            }
        }

        english.forEach { (key, value) ->
            val expected = formatArguments(value)
            resources.forEach { (locale, entries) ->
                val actual = formatArguments(entries[key] ?: return@forEach)
                if (actual != expected) {
                    problems += "$locale \"$key\" has format args $actual but values has $expected"
                }
                if (percentEscapes(entries.getValue(key)) != percentEscapes(value)) {
                    problems += "$locale \"$key\" changes the escaped percent signs"
                }
            }
        }

        assertTrue(
            "strings_journey.xml is not in parity:\n" +
                problems.joinToString(separator = "\n") { "  - $it" },
            problems.isEmpty(),
        )
    }

    @Test
    fun everyLocaleDefinesAllJourneyStatsCopy() {
        val requiredKeys =
            listOf(
                "journey_stats_rank_first_steps_title",
                "journey_stats_rank_explorer_title",
                "journey_stats_rank_pathfinder_title",
                "journey_stats_rank_world_bender_title",
                "journey_stats_rank_turn_machine_title",
                "journey_stats_rank_convergence_royal_title",
                "journey_stats_rank_void_touched_title",
                "journey_stats_style_newcomer_title",
                "journey_stats_style_planner_title",
                "journey_stats_style_rebel_title",
                "journey_stats_style_machine_title",
                "journey_stats_style_devoted_title",
                "journey_stats_style_explorer_title",
                "journey_stats_style_turner_title",
                "journey_stats_insight_begin",
                "journey_stats_insight_total_turns",
                "journey_stats_insight_streak",
                "journey_stats_insight_perfect_rate",
                "journey_stats_insight_endless_best",
                "journey_stats_insight_achievements",
                "journey_stats_insight_default",
                "journey_stats_coins_collected",
                "journey_milo_start_chapter_0",
                "journey_milo_start_chapter_1",
                "journey_milo_start_chapter_2",
                "journey_milo_start_chapter_3",
                "journey_milo_start_chapter_4",
                "journey_milo_start_chapter_5",
                "journey_milo_start_chapter_6",
                "journey_milo_start_chapter_7",
                "journey_milo_start_chapter_8",
                "journey_milo_start_chapter_9",
                "journey_milo_start_chapter_10",
                "journey_milo_start_default",
                "journey_milo_first_turn_chapter_0",
                "journey_milo_first_turn_default",
                "journey_milo_win_chapter_0",
                "journey_milo_win_default",
                "journey_milo_perfect",
                "journey_milo_stuck",
                "journey_milo_failed",
            )
        localeFiles.forEach { (locale, file) ->
            val keys = parse(file).keys
            requiredKeys.forEach { key ->
                assertTrue("$locale missing string \"$key\"", key in keys)
            }
        }
    }

    /** Returns each `<string>` key mapped to its raw text. */
    private fun parse(file: File): Map<String, String> {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                // Local build input; never resolve external entities.
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
        val document = factory.newDocumentBuilder().parse(file)
        val entries = linkedMapOf<String, String>()
        val children = document.documentElement.childNodes
        (0 until children.length)
            .mapNotNull { children.item(it) as? Element }
            .filter { it.tagName == "string" }
            .filter { it.getAttribute("name").isNotEmpty() }
            .forEach { entries[it.getAttribute("name")] = it.textContent }
        return entries
    }

    private fun formatArguments(text: String): List<Int> = Regex("""%(\d+)\$""").findAll(text).map { it.groupValues[1].toInt() }.toList()

    private fun percentEscapes(text: String): Int = Regex("%%").findAll(text).count()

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
