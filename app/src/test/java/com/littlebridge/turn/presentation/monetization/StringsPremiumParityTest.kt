package com.littlebridge.turn.presentation.monetization

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Locale contract for `strings_premium.xml` (FX-85): every key and every
 * ordered positional format argument must match English in de and es.
 *
 * The yearly subtitle carries a `%1$d` savings figure, so format-arg parity
 * is asserted explicitly here rather than only key parity.
 */
class StringsPremiumParityTest {
    private val localeFiles =
        listOf(
            "values" to resourceFile("values/strings_premium.xml"),
            "values-de" to resourceFile("values-de/strings_premium.xml"),
            "values-es" to resourceFile("values-es/strings_premium.xml"),
        )

    private val expectedKeys =
        setOf(
            "premium_plan_monthly",
            "premium_plan_monthly_sub",
            "premium_plan_yearly",
            "premium_plan_yearly_sub",
            "premium_plan_lifetime",
            "premium_plan_lifetime_sub",
            "premium_plan_remove_ads",
            "premium_plan_remove_ads_sub",
            "premium_plan_premium",
            "share_tagline",
        )

    @Test
    fun premiumResourcesHaveSameKeysAndFormatArgsAcrossLocales() {
        val resources = localeFiles.associate { (locale, file) -> locale to parse(file) }
        val english = resources.getValue("values")

        val problems = mutableListOf<String>()
        resources.forEach { (locale, entries) ->
            val missing = expectedKeys - entries.keys
            val unexpected = entries.keys - expectedKeys
            missing.sorted().forEach { problems += "$locale is missing string \"$it\"" }
            unexpected.sorted().forEach { problems += "$locale has unexpected string \"$it\"" }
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
            "strings_premium.xml is not in parity:\n" +
                problems.joinToString(separator = "\n") { "  - $it" },
            problems.isEmpty(),
        )
    }

    @Test
    fun yearlySubtitleKeepsItsPositionalArgument() {
        localeFiles.forEach { (locale, file) ->
            assertTrue("$locale yearly subtitle lost its format arg", parse(file)["premium_plan_yearly_sub"] == listOf(1))
        }
    }

    @Test
    fun premiumScreenUsesResourcesForPlanCopy() {
        val source = sourceFile("app/src/main/java/com/littlebridge/turn/presentation/monetization/PremiumScreen.kt").readText()
        listOf(
            "\"Monthly\"",
            "\"Yearly\"",
            "\"Lifetime\"",
            "\"Remove Ads\"",
            "\"Cancel anytime\"",
            "\"Save ~41%",
            "\"Pay once, forever\"",
            "\"Ads removed only\"",
        ).forEach { literal ->
            assertFalse("PremiumScreen still hardcodes $literal", source.contains(literal))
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

    private fun sourceFile(relativePath: String): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            val current = directory ?: return@repeat
            val candidate = File(current, relativePath)
            if (candidate.isFile) return candidate
            directory = current.parentFile
        }
        throw AssertionError("Could not locate $relativePath")
    }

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
        throw AssertionError("Could not locate app/src/main/res")
    }
}
