package com.littlebridge.turn.ui.character

import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.character.MiloStory.Moment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/** FX-85: Milo's story beats are locale copy, selected by pure resource keys. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MiloStoryTest {
    @Test
    fun `start beats map to one resource key per chapter with a fallback`() {
        val expected =
            listOf(
                R.string.journey_milo_start_chapter_0,
                R.string.journey_milo_start_chapter_1,
                R.string.journey_milo_start_chapter_2,
                R.string.journey_milo_start_chapter_3,
                R.string.journey_milo_start_chapter_4,
                R.string.journey_milo_start_chapter_5,
                R.string.journey_milo_start_chapter_6,
                R.string.journey_milo_start_chapter_7,
                R.string.journey_milo_start_chapter_8,
                R.string.journey_milo_start_chapter_9,
                R.string.journey_milo_start_chapter_10,
            )
        expected.forEachIndexed { chapter, key ->
            assertEquals("chapter $chapter", key, MiloStory.beatRes(chapter, Moment.START))
        }
        assertEquals(R.string.journey_milo_start_default, MiloStory.beatRes(11, Moment.START))
        assertEquals(R.string.journey_milo_start_default, MiloStory.beatRes(-1, Moment.START))
    }

    @Test
    fun `every moment resolves to a stable resource key`() {
        assertEquals(R.string.journey_milo_first_turn_chapter_0, MiloStory.beatRes(0, Moment.FIRST_TURN))
        assertEquals(R.string.journey_milo_first_turn_default, MiloStory.beatRes(7, Moment.FIRST_TURN))
        assertEquals(R.string.journey_milo_win_chapter_0, MiloStory.beatRes(0, Moment.WIN))
        assertEquals(R.string.journey_milo_win_default, MiloStory.beatRes(7, Moment.WIN))
        assertEquals(R.string.journey_milo_perfect, MiloStory.beatRes(3, Moment.PERFECT))
        assertEquals(R.string.journey_milo_stuck, MiloStory.beatRes(3, Moment.STUCK))
        assertEquals(R.string.journey_milo_failed, MiloStory.beatRes(3, Moment.FAILED))
    }

    @Test
    fun `start beat renders the English locale copy`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertEquals(
            "Milo watches the world wake. \"Turn it,\" they whisper.",
            context.getString(MiloStory.beatRes(0, Moment.START)),
        )
    }

    @Test
    fun `start beat follows the German and Spanish locale tables`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val german =
            context.createConfigurationContext(
                Configuration(context.resources.configuration).apply { setLocale(Locale.GERMAN) },
            )
        val spanish =
            context.createConfigurationContext(
                Configuration(context.resources.configuration).apply { setLocale(Locale("es")) },
            )

        assertEquals(
            "Milo beobachtet, wie die Welt erwacht. \"Dreh sie,\" flüstern sie.",
            german.getString(MiloStory.beatRes(0, Moment.START)),
        )
        assertEquals(
            "Milo observa el mundo despertar. \"Gíralo,\" susurran.",
            spanish.getString(MiloStory.beatRes(0, Moment.START)),
        )
    }

    @Test
    fun `no beat key resolves to an unformatted placeholder`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val keys =
            (0..11).map { MiloStory.beatRes(it, Moment.START) } +
                Moment.entries.map { MiloStory.beatRes(0, it) }
        keys.distinct().forEach { key ->
            val text = context.getString(key)
            assertTrue("empty beat for $key", text.isNotBlank())
            assertTrue("unformatted beat for $key: $text", !text.contains("%1$"))
        }
    }
}
