package com.littlebridge.turn.data.monetization

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Regression guard for FX-88: Firebase Auth persists its refresh token in
 * SharedPreferences. A backup/restore must never carry that session to another
 * device, on any API level or transfer mode. The entitlement DataStore is
 * also excluded because it is not re-verified against Play on restore.
 */
class BackupConfigTest {
    @Test
    fun `pre-API-31 rules exclude auth prefs and entitlement cache`() {
        val document = parse("backup_rules.xml")
        assertEquals("full-backup-content", document.documentElement.tagName)
        val rules = excludes(document.documentElement)
        assertExcludes(rules, "datastore/entitlement.preferences_pb")
        assertExcludes(rules, "sharedpref" to ".")
    }

    @Test
    fun `cloud backup and device transfer both exclude auth prefs`() {
        val document = parse("data_extraction_rules.xml")
        assertEquals("data-extraction-rules", document.documentElement.tagName)
        for (section in listOf("cloud-backup", "device-transfer")) {
            val nodes = document.getElementsByTagName(section)
            assertEquals("Missing $section section", 1, nodes.length)
            val rules = excludes(nodes.item(0) as Element)
            assertExcludes(rules, "datastore/entitlement.preferences_pb")
            assertExcludes(rules, "sharedpref" to ".")
        }
    }

    private fun assertExcludes(
        rules: List<Pair<String, String>>,
        expectation: Pair<String, String>,
    ) {
        assertTrue(
            "Backup rules must exclude domain=${expectation.first} path=${expectation.second}; found $rules",
            expectation in rules,
        )
    }

    private fun assertExcludes(
        rules: List<Pair<String, String>>,
        rootPath: String,
    ) {
        assertExcludes(rules, "root" to rootPath)
    }

    private fun excludes(parent: Element): List<Pair<String, String>> =
        parent.childNodes
            .elements()
            .filter { it.tagName == "exclude" }
            .map { it.getAttribute("domain") to it.getAttribute("path") }

    private fun NodeList.elements(): List<Element> = (0 until length).mapNotNull { item(it) as? Element }

    private fun parse(name: String): Document {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
        return factory.newDocumentBuilder().parse(File(resourceDir(), "xml/$name"))
    }

    private fun resourceDir(): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            val current = directory ?: return@repeat
            listOf("app/src/main/res", "src/main/res").forEach { relative ->
                val candidate = File(current, relative)
                if (File(candidate, "values/strings.xml").isFile) return candidate
            }
            directory = current.parentFile
        }
        throw AssertionError("Could not locate app/src/main/res from ${System.getProperty("user.dir")}")
    }
}
