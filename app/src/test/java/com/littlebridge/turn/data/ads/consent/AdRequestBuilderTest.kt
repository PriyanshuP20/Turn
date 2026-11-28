package com.littlebridge.turn.data.ads.consent

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Verifies consent-aware AdMob request construction (P0-2). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdRequestBuilderTest {
    /**
     * UMP fake for a "Reject all" style choice: a decision was made, so
     * canRequestAds() is true, but no affirmative personalization opt-in was
     * recorded by the app (the default state).
     */
    private class RejectingInformation : ConsentInformation {
        override fun getConsentStatus(): Int = ConsentInformation.ConsentStatus.OBTAINED

        override fun getPrivacyOptionsRequirementStatus(): ConsentInformation.PrivacyOptionsRequirementStatus =
            ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED

        override fun requestConsentInfoUpdate(
            activity: Activity,
            params: ConsentRequestParameters,
            successListener: ConsentInformation.OnConsentInfoUpdateSuccessListener,
            failureListener: ConsentInformation.OnConsentInfoUpdateFailureListener,
        ) {
            successListener.onConsentInfoUpdateSuccess()
        }

        override fun reset() {}

        override fun canRequestAds(): Boolean = true

        override fun isConsentFormAvailable(): Boolean = false
    }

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
    fun rejectingPersonalizationAddsNonPersonalizedExtras() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val consentManager = AdConsentManager(context, consentInformationProvider = { RejectingInformation() })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

            assertTrue(consentManager.requestConsent(activity))
            assertTrue(consentManager.canRequestAdsFlow.value)
            assertFalse(consentManager.personalizedAllowed.value)

            val request = buildAdRequest(consentManager.personalizedAllowed.value)

            assertEquals("1", request.getNetworkExtrasBundle(AdMobAdapter::class.java)?.getString("npa"))
        }

    @Test
    fun explicitPersonalizationAcceptanceRemovesNonPersonalizedExtras() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val consentManager = AdConsentManager(context, consentInformationProvider = { RejectingInformation() })
            val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
            assertTrue(consentManager.requestConsent(activity))

            consentManager.setPersonalizationAccepted(true)

            assertTrue(consentManager.personalizedAllowed.value)
            assertNull(
                buildAdRequest(consentManager.personalizedAllowed.value)
                    .getNetworkExtrasBundle(AdMobAdapter::class.java),
            )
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
