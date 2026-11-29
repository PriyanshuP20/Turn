package com.littlebridge.turn.ui.share

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

/**
 * FX-85: share-image copy must come from the locale tables, with TURN kept
 * as a brand mark. These tests exercise the exact resolver the renderer uses.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BoardImageRendererLocalizationTest {
    private val appContext: Context get() = ApplicationProvider.getApplicationContext()

    private fun localeContext(locale: Locale): Context =
        appContext.createConfigurationContext(
            Configuration(appContext.resources.configuration).apply { setLocale(locale) },
        )

    @Test
    fun englishCopyComesFromResources() {
        val copy = resolveDailyShareCopy(appContext, puzzleNumber = 42L, moves = 3, streak = 5)
        assertEquals("DAILY TURN", copy.dailyTitle)
        assertEquals("PUZZLE #42", copy.puzzleNumber)
        assertEquals("3 TURNS", copy.turns)
        assertEquals("🔥 5 day streak", copy.streak)
        assertEquals("Can you beat today's puzzle?", copy.cta)
        assertEquals("TURN", copy.brand)
        assertEquals("rotate the world", copy.tagline)
    }

    @Test
    fun germanCopyIsLocalized() {
        val copy = resolveDailyShareCopy(localeContext(Locale.GERMAN), puzzleNumber = 42L, moves = 3, streak = 5)
        assertEquals("TÄGLICHE DREHUNG", copy.dailyTitle)
        assertEquals("3 DREHUNGEN", copy.turns)
        assertEquals("🔥 5-Tage-Serie", copy.streak)
        assertEquals("Kannst du das heutige Rätsel schlagen?", copy.cta)
        assertEquals("TURN", copy.brand)
        assertEquals("drehe die Welt", copy.tagline)
    }

    @Test
    fun spanishCopyIsLocalized() {
        val copy = resolveDailyShareCopy(localeContext(Locale.forLanguageTag("es")), puzzleNumber = 42L, moves = 3, streak = 5)
        assertEquals("GIRO DIARIO", copy.dailyTitle)
        assertEquals("3 GIROS", copy.turns)
        assertEquals("🔥 Racha de 5 días", copy.streak)
        assertEquals("¿Puedes superar el puzzle de hoy?", copy.cta)
        assertEquals("TURN", copy.brand)
        assertEquals("gira el mundo", copy.tagline)
    }

    @Test
    fun zeroStreakHidesTheStreakLine() {
        val copy = resolveDailyShareCopy(appContext, puzzleNumber = 7L, moves = 2, streak = 0)
        assertNull(copy.streak)
    }

    @Test
    fun brandFooterKeepsTurnAndLocalizesTheTagline() {
        assertEquals("TURN — rotate the world", resolveBrandFooter(appContext))
        assertEquals("TURN — drehe die Welt", resolveBrandFooter(localeContext(Locale.GERMAN)))
    }

    @Test
    fun rendererHasNoHardcodedPlayerFacingEnglish() {
        val source = rendererSource().readText()
        listOf(
            "DAILY TURN",
            "rotate the world",
            "Puzzle #",
            "Can you beat today's puzzle?",
            "day streak",
            "moves turns",
            "TURN —",
        ).forEach { literal ->
            assertFalse("BoardImageRenderer still hardcodes \"$literal\"", source.contains(literal))
        }
    }

    private fun rendererSource(): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        val relative = "app/src/main/java/com/littlebridge/turn/ui/share/BoardImageRenderer.kt"
        repeat(6) {
            val current = directory ?: return@repeat
            val candidate = File(current, relative)
            if (candidate.isFile) return candidate
            val alternate = File(current, "src/main/java/com/littlebridge/turn/ui/share/BoardImageRenderer.kt")
            if (alternate.isFile) return alternate
            directory = current.parentFile
        }
        throw AssertionError("Could not locate BoardImageRenderer.kt")
    }
}
