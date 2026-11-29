package com.littlebridge.turn.data.level

import android.content.Context
import android.util.Log
import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json

class LevelRepository(
    private val context: Context,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private var cachedLevels: List<Level>? = null

    fun getAllLevels(): List<Level> {
        cachedLevels?.let { return it }

        // Enumerate actual assets instead of assuming a 1..100 range —
        // shipped level count can grow without a code change.
        val filenames =
            runCatching { context.assets.list("levels")?.toList() ?: emptyList() }
                .getOrDefault(emptyList())
                .filter { LEVEL_FILE.matches(it) }
                .sorted()

        val levels = mutableListOf<Level>()
        for (filename in filenames) {
            try {
                val content =
                    context.assets
                        .open("levels/$filename")
                        .bufferedReader()
                        .readText()
                levels.add(json.decodeFromString<Level>(content))
            } catch (e: Exception) {
                // A malformed level is a shipped defect — log it instead of
                // vanishing silently (chapters below stay aligned anyway).
                Log.w(TAG, "Skipping malformed level asset $filename", e)
            }
        }

        cachedLevels = levels
        return levels
    }

    fun getLevelById(id: String): Level? = getAllLevels().find { it.id == id }

    /**
     * Loads a single level asset without scanning all files — for
     * lightweight consumers (e.g. the home board preview) that need exactly
     * one level. Returns null when the asset is missing or malformed.
     */
    fun getLevelByNumber(number: Int): Level? {
        cachedLevels?.find { it.id == "level_%03d".format(number) }?.let { return it }
        return try {
            val filename = "level_%03d.json".format(number)
            val content =
                context.assets
                    .open("levels/$filename")
                    .bufferedReader()
                    .readText()
            json.decodeFromString<Level>(content)
        } catch (e: Exception) {
            Log.w(TAG, "Level asset level_%03d missing/malformed".format(number), e)
            null
        }
    }

    fun getLevelsByChapter(): Map<Int, List<Level>> {
        // Group by level NUMBER, not list position — a missing/corrupt
        // level must not shift every later level into the wrong chapter.
        return getAllLevels()
            .groupBy { level ->
                val number =
                    level.id.removePrefix("level_").toIntOrNull()
                        ?: (getAllLevels().indexOf(level) + 1)
                ((number - 1) / LEVELS_PER_CHAPTER) + 1
            }.toSortedMap()
    }

    private companion object {
        const val TAG = "LevelRepository"
        const val LEVELS_PER_CHAPTER = 10
        val LEVEL_FILE = Regex("level_\\d+\\.json")
    }
}
