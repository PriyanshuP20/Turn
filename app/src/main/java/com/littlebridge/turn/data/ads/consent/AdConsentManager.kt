package com.littlebridge.turn.data.ads.consent

import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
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
 *  4. Providers query [canRequestPersonalizedAds] before making ad requests.
 *
 * For child-directed or under-age-of-consent apps, UMP handles the flow
 * automatically based on TFCD/TFTA flags set in AdMob settings.
 */
class AdConsentManager(context: Context) {
    private val applicationContext = context.applicationContext

    private val consentInformation: ConsentInformation? by lazy {
        runCatching { UserMessagingPlatform.getConsentInformation(applicationContext) }.getOrNull()
    }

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
        val ci = consentInformation ?: return true // No UMP available → assume consent

        val params =
            ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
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
                        _canRequestPersonalizedAds.value = true
                        _consentGathered.value = true
                        if (cont.isActive) cont.resume(true)
                    }
                },
                { _: FormError ->
                    _canRequestPersonalizedAds.value = false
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
                    _consentGathered.value = true
                    _canRequestPersonalizedAds.value = ci.canRequestAds()
                    if (cont.isActive) cont.resume(ci.canRequestAds())
                }
            },
            { _ ->
                _canRequestPersonalizedAds.value = false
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

    /** Whether consent has been gathered and ads can be requested. */
    fun canRequestAds(): Boolean {
        val ci = consentInformation ?: return true
        return ci.canRequestAds()
    }
}
