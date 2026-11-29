package com.littlebridge.turn.presentation.daily

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.data.daily.LeaderboardEntry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Regression for the Task 10 review: a guest score written in one locale
 * must render with the *viewer's* localized anonymous label, never with the
 * stored (possibly localized) name from the submitting device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LeaderboardAnonymousNameTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun guestEntryUsesViewerLocaleForAnonymousLabel() {
        val appContext = ApplicationProvider.getApplicationContext<Context>()

        fun localized(locale: Locale): Context =
            appContext.createConfigurationContext(
                Configuration(appContext.resources.configuration).apply { setLocale(locale) },
            )

        // Stored by a guest in another locale; the explicit flag is what the
        // row must branch on, not the stored (localized) display name.
        val entry =
            LeaderboardEntry(
                rank = 5,
                uid = "another-device",
                displayName = "Spieler",
                moves = 12,
                stars = 3,
                isYou = false,
                isAnonymous = true,
            )
        var viewerContext by mutableStateOf(localized(Locale.GERMAN))

        composeRule.setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalContext provides viewerContext) {
                LeaderboardRow(entry)
            }
        }

        composeRule.onNodeWithText("Spieler 5").assertIsDisplayed()
        composeRule.runOnIdle { viewerContext = localized(Locale("es")) }
        composeRule.onNodeWithText("Jugador 5").assertIsDisplayed()
    }
}
