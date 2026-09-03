package com.littlebridge.turn.data.level

import android.content.Context
import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json

class LevelRepository(private val context: Context) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private var cachedLevels: List<Level>? = null

    fun getAllLevels(): List<Level> {
        cachedLevels?.let { return it }

        val levels = mutableListOf<Level>()

        for (i in 1..100) {
            val filename = "level_%03d.json".format(i)
            try {
                val content = context.assets.open("levels/$filename").bufferedReader().readText()
                val level = json.decodeFromString<Level>(content)
                levels.add(level)
            } catch (e: Exception) {
                // Skip missing levels
            }
        }

        cachedLevels = levels
        return levels
    }

    fun getLevelById(id: String): Level? {
        return getAllLevels().find { it.id == id }
    }

    fun getLevelsByChapter(): Map<Int, List<Level>> {
        return getAllLevels().chunked(10).mapIndexed { index, levels ->
            (index + 1) to levels
        }.toMap()
    }
}
