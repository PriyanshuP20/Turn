package com.littlebridge.turn.data.ads.consent

import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Consent manager using Google User Messaging Platform (UMP) (PRD §38 / B.7).
 *
 * Flow:
 *  1. On app start, request consent info.
 *  2. If required, load and show the consent form.
 *  3. Persist consent state — can be re-shown from Settings ("Privacy choices").
 *  4. AdsManager gates every load/show on [canRequestPersonalizedAds];
 *     providers attach `npa=1` when it is false.
 *
 * Fail closed (P0-2): if UMP cannot initialize, the flow stays false and no
 * ad is requested. There is no region heuristic or non-personalized fallback.
 *
 * For child-directed or under-age-of-consent apps, UMP handles the flow
 * automatically based on TFCD/TFTA flags set in AdMob settings.
 */
class AdConsentManager(
    context: Context,
    private val consentInformationProvider: () -> ConsentInformation? = {
        runCatching { UserMessagingPlatform.getConsentInformation(context.applicationContext) }.getOrNull()
    },
    private val configProvider: () -> AdConfig = { AdConfig() },
) {
    private val consentInformation: ConsentInformation? by lazy { consentInformationProvider() }

    private val _canRequestPersonalizedAds = MutableStateFlow(false)
    val canRequestPersonalizedAds: StateFlow<Boolean> = _canRequestPersonalizedAds.asStateFlow()

    private val _isConsentRequired = MutableStateFlow(false)
    val isConsentRequired: StateFlow<Boolean> = _isConsentRequired.asStateFlow()

    private val _consentGathered = MutableStateFlow(false)
    val consentGathered: StateFlow<Boolean> = _consentGathered.asStateFlow()

    /**
     * Request and gather consent if required. Call on app start (TurnApplication).
     * If consent is not required (e.g. outside EEA), this is a no-op.
     * Never blocks the UI thread — UMP handles its own UI.
     */
    suspend fun requestConsent(activity: android.app.Activity): Boolean {
        // Fail closed: without UMP there is no reliable region signal, so no
        // ad request is allowed — not even a non-personalized one (P0-2).
        val ci =
            consentInformation ?: run {
                _canRequestPersonalizedAds.value = false
                _consentGathered.value = true
                return false
            }

        val params =
            ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(configProvider().tagForUnderAgeOfConsent)
                .build()

        return suspendCancellableCoroutine { cont ->
            ci.requestConsentInfoUpdate(
                activity,
                params,
                {
                    _isConsentRequired.value =
                        ci.isConsentFormAvailable &&
                        ci.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED

                    if (ci.isConsentFormAvailable) {
                        loadAndShowForm(activity, ci, cont)
                    } else {
                        // UMP says ads are allowed (e.g. no consent required):
                        // respect its decision via canRequestAds(), never
                        // silently grant permission ourselves.
                        val allowed = ci.canRequestAds()
                        _canRequestPersonalizedAds.value = allowed
                        _consentGathered.value = true
                        if (cont.isActive) cont.resume(allowed)
                    }
                },
                { _: FormError ->
                    _canRequestPersonalizedAds.value = false
                    _consentGathered.value = true
                    if (cont.isActive) cont.resume(false)
                },
            )
        }
    }

    private fun loadAndShowForm(
        activity: android.app.Activity,
        ci: ConsentInformation,
        cont: kotlinx.coroutines.CancellableContinuation<Boolean>,
    ) {
        UserMessagingPlatform.loadConsentForm(
            activity,
            { form ->
                form.show(activity) {
                    val allowed = ci.canRequestAds()
                    _consentGathered.value = true
                    _canRequestPersonalizedAds.value = allowed
                    if (cont.isActive) cont.resume(allowed)
                }
            },
            { _ ->
                _canRequestPersonalizedAds.value = false
                _consentGathered.value = true
                if (cont.isActive) cont.resume(false)
            },
        )
    }

    /**
     * Re-show the privacy options form from Settings ("Privacy choices" button).
     * Returns true if the form was shown, false if not available.
     */
    fun showPrivacyOptionsForm(
        activity: android.app.Activity,
        onComplete: (Boolean) -> Unit,
    ) {
        val ci = consentInformation
        if (ci == null || ci.privacyOptionsRequirementStatus != PrivacyOptionsRequirementStatus.REQUIRED) {
            if (ci == null) _canRequestPersonalizedAds.value = false
            onComplete(false)
            return
        }

        UserMessagingPlatform.showPrivacyOptionsForm(
            activity,
            { _ ->
                _canRequestPersonalizedAds.value = ci.canRequestAds()
                onComplete(ci.canRequestAds())
            },
        )
    }

    /**
     * Whether ads can be requested right now. Single fail-closed source of
     * truth: the flow is false until UMP produces a decision, and stays false
     * if UMP is unavailable or errors out.
     */
    fun canRequestAds(): Boolean = canRequestPersonalizedAds.value
}
