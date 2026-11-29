package com.littlebridge.turn.data.custom

import android.content.Context
import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Player-created levels (doc: "Level Creator", "Community Levels").
 * Stored as JSON files locally; shareable as text so puzzles can travel
 * between players without a server.
 */
class CustomLevelRepository(
    context: Context,
) {
    private val dir: File = File(context.filesDir, "custom_levels").apply { mkdirs() }

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = false
        }

    fun list(): List<Level> =
        dir
            .listFiles { file -> file.extension == "json" }
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString<Level>(file.readText()) }
                    .getOrNull()
                    ?.takeIf { level -> runCatching { level.toGameState() }.isSuccess }
            }?.sortedByDescending { it.id }
            ?: emptyList()

    /**
     * Ids become filenames — keep them strictly path-safe so a hostile or
     * malformed id can never traverse out of the level directory.
     */
    private fun fileFor(id: String): File? = if (id.matches(ID_SAFE)) File(dir, "$id.json") else null

    fun load(id: String): Level? =
        fileFor(id)?.takeIf { it.exists() }?.let { file ->
            runCatching {
                val level = json.decodeFromString<Level>(file.readText())
                level.toGameState()
                level
            }.getOrNull()
        }

    fun save(level: Level): Level {
        val id = level.id.ifBlank { "custom_${System.currentTimeMillis()}" }
        val stored = level.copy(id = id)
        fileFor(id)?.writeText(json.encodeToString(Level.serializer(), stored))
            ?: throw IllegalArgumentException("Unsafe level id: $id")
        return stored
    }

    fun delete(id: String) {
        fileFor(id)?.delete()
    }

    fun export(level: Level): String = json.encodeToString(Level.serializer(), level)

    fun import(payload: String): Level? =
        runCatching {
            val level = json.decodeFromString<Level>(payload.trim())
            require(level.id.startsWith("custom_") || level.id.isBlank()) { "Not a TURN custom level" }
            // Reject boards that can't be played — an unsolvable or
            // malformed payload shouldn't land in the collection.
            val validation =
                com.littlebridge.turn.domain.validator
                    .LevelValidator()
                    .validate(level.copy(id = "x").toGameState())
            require(validation.valid) {
                "Invalid level: ${validation.errors.firstOrNull() ?: "unsolvable"}"
            }
            save(level.copy(id = "custom_${System.currentTimeMillis()}"))
        }.getOrNull()

    private companion object {
        val ID_SAFE = Regex("[A-Za-z0-9_-]+")
    }
}
