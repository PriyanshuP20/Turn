package com.littlebridge.turn.app

import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StringResolverTest {
    @Test
    fun resolvesLocalizedTextAndFormatsPositionalArguments() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val resolver = stringResolver(context)

        assertEquals("Think about where gravity pulls after the next rotation.", resolver.get(R.string.hint_gravity))
        assertEquals("by Milo", resolver.get(R.string.community_author, "Milo"))
        assertEquals("1 / 14", resolver.get(R.string.count_format, 1, 14))
    }

    @Test
    fun followsTheContextLocale() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val german =
            context.createConfigurationContext(
                Configuration(context.resources.configuration).apply { setLocale(Locale.GERMAN) },
            )

        assertEquals(
            "Denk darüber nach, wohin die Schwerkraft nach der nächsten Drehung zieht.",
            stringResolver(german).get(R.string.hint_gravity),
        )
    }
}
