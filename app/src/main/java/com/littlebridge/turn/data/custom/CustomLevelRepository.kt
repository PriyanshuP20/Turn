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
class CustomLevelRepository(context: Context) {
    private val dir: File = File(context.filesDir, "custom_levels").apply { mkdirs() }

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = false
        }

    fun list(): List<Level> =
        dir.listFiles { file -> file.extension == "json" }
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString<Level>(file.readText()) }.getOrNull()
            }
            ?.sortedByDescending { it.id }
            ?: emptyList()

    fun load(id: String): Level? =
        File(dir, "$id.json").takeIf { it.exists() }?.let { file ->
            runCatching { json.decodeFromString<Level>(file.readText()) }.getOrNull()
        }

    fun save(level: Level): Level {
        val id = level.id.ifBlank { "custom_${System.currentTimeMillis()}" }
        val stored = level.copy(id = id)
        File(dir, "$id.json").writeText(json.encodeToString(Level.serializer(), stored))
        return stored
    }

    fun delete(id: String) {
        File(dir, "$id.json").delete()
    }

    fun export(level: Level): String = json.encodeToString(Level.serializer(), level)

    fun import(payload: String): Level? =
        runCatching {
            val level = json.decodeFromString<Level>(payload.trim())
            require(level.id.startsWith("custom_") || level.id.isBlank()) { "Not a TURN custom level" }
            save(level.copy(id = "custom_${System.currentTimeMillis()}"))
        }.getOrNull()
}
