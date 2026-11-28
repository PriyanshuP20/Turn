package com.littlebridge.turn.data.ads.consent

import android.os.Bundle
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.RequestConfiguration
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig

private const val NON_PERSONALIZED_KEY = "npa"
private const val NON_PERSONALIZED_VALUE = "1"

/**
 * Build a consent-aware Google Mobile Ads request (PRD §38 / P0-2).
 *
 * When personalized ads are not allowed, the AdMob network extras carry
 * `npa=1`. Callers must still gate loading on the consent flow — this extra
 * is defence in depth, not a substitute for the eligibility check.
 */
internal fun buildAdRequest(consentGranted: Boolean): AdRequest {
    val builder = AdRequest.Builder()
    if (!consentGranted) {
        builder.addNetworkExtrasBundle(
            AdMobAdapter::class.java,
            Bundle().apply { putString(NON_PERSONALIZED_KEY, NON_PERSONALIZED_VALUE) },
        )
    }
    return builder.build()
}

/**
 * Apply the Remote Config child-directed / under-age flags to the global
 * request configuration (GMA 23.x exposes these here, not on AdRequest).
 * Banner ads use this same configuration because their AdView is created in
 * the UI layer.
 */
internal fun buildRequestConfiguration(
    config: AdConfig,
    testDeviceIds: List<String> = emptyList(),
): RequestConfiguration =
    RequestConfiguration.Builder()
        .setTagForChildDirectedTreatment(
            if (config.tagForChildDirectedTreatment) {
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
            } else {
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE
            },
        )
        .setTagForUnderAgeOfConsent(
            if (config.tagForUnderAgeOfConsent) {
                RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE
            } else {
                RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE
            },
        )
        .setTestDeviceIds(testDeviceIds)
        .build()
