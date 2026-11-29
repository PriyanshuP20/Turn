package com.littlebridge.turn.domain.assets

import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

/**
 * Documentation gate: the generated world guides must agree with the shipped
 * level assets they describe. The guides are generated documents, so a drift
 * here means the generation step or the asset was edited without the other.
 */
class LevelDocsParityTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private val docsDir = File("../docs/levels")
    private val levelsDir = File("src/main/assets/levels")

    private data class DocEntry(
        val levelId: String,
        val displayName: String,
        val boardSize: String,
        val par: String,
        val solverOptimum: String,
        val file: String,
    )

    private fun docFiles(): List<File> =
        docsDir
            .listFiles { f -> f.name.matches(Regex("world_\\d+\\.md")) }
            ?.sortedBy { it.name }
            ?: emptyList()

    private fun levelFiles(): List<File> =
        levelsDir
            .listFiles { f -> f.name.matches(Regex("level_\\d+\\.json")) }
            ?.sortedBy { it.name }
            ?: emptyList()

    private fun decode(file: File): Level = json.decodeFromString(file.readText())

    private fun docEntries(): List<DocEntry> {
        val heading = Regex("^## Level (\\d{3})\\b", RegexOption.MULTILINE)
        val entries = mutableListOf<DocEntry>()
        for (file in docFiles()) {
            val text = file.readText()
            val headings = heading.findAll(text).toList()
            headings.forEachIndexed { index, match ->
                val end = headings.getOrNull(index + 1)?.range?.first ?: text.length
                val body = text.substring(match.range.last + 1, end)
                val id = "level_${match.groupValues[1]}"
                val context = "${file.name}: $id"
                entries +=
                    DocEntry(
                        levelId = id,
                        displayName = field(body, "Display name", context),
                        boardSize = field(body, "Board size", context),
                        par = field(body, "Par (maxMoves)", context),
                        solverOptimum = field(body, "Solver optimum", context),
                        file = file.name,
                    )
            }
        }
        return entries
    }

    private fun field(
        body: String,
        label: String,
        context: String,
    ): String {
        val line =
            body
                .lineSequence()
                .firstOrNull { it.trimStart().startsWith("| $label |") }
                ?: throw AssertionError("$context: missing '$label' table row")
        return line
            .substringAfter("| $label |")
            .trim()
            .trim('|')
            .trim()
    }

    @Test
    fun `documented levels match shipped assets one to one`() {
        val entries = docEntries()
        val levels = levelFiles().map(::decode)
        val context = "docs/levels vs app/src/main/assets/levels"

        assertEquals("$context: expected 100 documented levels, got ${entries.size}", 100, entries.size)
        assertEquals("$context: expected 100 assets, got ${levels.size}", 100, levels.size)
        assertEquals(
            "$context: duplicate documented level IDs",
            entries.size,
            entries.map { it.levelId }.toSet().size,
        )
        assertEquals(
            "$context: missing documented asset IDs ${levels.map { it.id }.toSet() - entries.map { it.levelId }.toSet()}",
            levels.map { it.id }.toSet(),
            entries.map { it.levelId }.toSet(),
        )
    }

    @Test
    fun `display name size par and solver optimum match each asset`() {
        val byId = levelFiles().map(::decode).associateBy { it.id }

        for (entry in docEntries()) {
            val level = byId[entry.levelId] ?: continue
            assertEntryMatchesAsset(entry, level)
        }
    }

    private fun assertEntryMatchesAsset(
        entry: DocEntry,
        level: Level,
    ) {
        val context = "${entry.file}: ${entry.levelId}"
        assertEquals("$context: display name", level.name, entry.displayName)

        val size =
            Regex("^(\\d+)\\s*[×xX]\\s*(\\d+)$").matchEntire(entry.boardSize)
                ?: throw AssertionError("$context: malformed board size '${entry.boardSize}'")
        assertEquals("$context: board rows", level.rows, size.groupValues[1].toInt())
        assertEquals("$context: board columns", level.columns, size.groupValues[2].toInt())

        val par = level.rules?.maxMoves ?: throw AssertionError("$context: asset has no maxMoves")
        assertEquals("$context: par (maxMoves)", par.toString(), entry.par)
        assertEquals("$context: solver optimum", par.toString(), entry.solverOptimum)
    }

    @Test
    fun `assets do not use generic level names`() {
        for (level in levelFiles().map(::decode)) {
            assertFalse(
                "${level.id}: generic display name '${level.name}'",
                level.name.matches(Regex("^Level \\d{3}$")),
            )
        }
    }
}
