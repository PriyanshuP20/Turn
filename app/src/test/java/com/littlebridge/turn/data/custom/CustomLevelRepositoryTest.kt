package com.littlebridge.turn.data.custom

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Persisted custom levels can predate strict entity parsing. A malformed file
 * must be skipped on load/list so one bad payload cannot break the collection
 * or crash the custom-level load path.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class CustomLevelRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dir = File(context.filesDir, "custom_levels")
    private lateinit var repository: CustomLevelRepository

    @Before
    fun setUp() {
        dir.deleteRecursively()
        repository = CustomLevelRepository(context)
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun malformedPersistedLevelIsSkipped() {
        File(dir, "bad.json").writeText("{ this is not json")

        assertTrue(repository.list().isEmpty())
    }

    @Test
    fun persistedLevelWithUnknownColorIsSkipped() {
        File(dir, "custom_octarine.json").writeText(
            """
            {"id":"custom_octarine","tiles":["###","#.#","###"],"objects":[{"id":"b1","type":"ball","color":"octarine","row":1,"column":1}]}
            """.trimIndent(),
        )

        assertTrue(repository.list().isEmpty())
        assertNull(repository.load("custom_octarine"))
    }

    @Test
    fun validPersistedLevelLoads() {
        File(dir, "custom_good.json").writeText(
            """
            {"id":"custom_good","tiles":["###","#.#","###"]}
            """.trimIndent(),
        )

        val levels = repository.list()
        assertEquals(1, levels.size)
        assertEquals("custom_good", levels.first().id)
        assertEquals("custom_good", repository.load("custom_good")?.id)
    }
}
