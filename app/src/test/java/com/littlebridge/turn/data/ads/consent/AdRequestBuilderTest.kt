package com.littlebridge.turn.data.ads.consent

import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.RequestConfiguration
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Verifies consent-aware AdMob request construction (P0-2). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdRequestBuilderTest {
    @Test
    fun deniedConsentAddsNonPersonalizedExtras() {
        val request = buildAdRequest(consentGranted = false)

        assertEquals("1", request.getNetworkExtrasBundle(AdMobAdapter::class.java)?.getString("npa"))
    }

    @Test
    fun grantedConsentDoesNotAddNonPersonalizedExtras() {
        val request = buildAdRequest(consentGranted = true)

        assertNull(request.getNetworkExtrasBundle(AdMobAdapter::class.java))
    }

    @Test
    fun rcPrivacyFlagsAreAppliedToRequestConfiguration() {
        val config = AdConfig(tagForChildDirectedTreatment = true, tagForUnderAgeOfConsent = true)

        val requestConfiguration = buildRequestConfiguration(config)

        assertEquals(
            RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE,
            requestConfiguration.tagForChildDirectedTreatment,
        )
        assertEquals(
            RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE,
            requestConfiguration.tagForUnderAgeOfConsent,
        )
    }
}
