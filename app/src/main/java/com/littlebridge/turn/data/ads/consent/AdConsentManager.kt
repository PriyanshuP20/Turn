package com.littlebridge.turn.data.ads.consent

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.littlebridge.turn.data.ads.remoteconfig.AdConfig
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume

/**
 * Consent manager using Google User Messaging Platform (UMP) (PRD §38 / B.7).
 *
 * Flow:
 *  1. On app start, request consent info.
 *  2. If required, load and show the consent form.
 *  3. Persist consent state — can be re-shown from Settings ("Privacy choices").
 *  4. [canRequestAdsFlow] gates every ad request; [personalizedAllowed]
 *     controls whether that request carries `npa=1`.
 *
 * The two signals are deliberately separate: UMP's `canRequestAds()` only
 * says a choice was made (it is true after "Reject all" too). Personalization
 * additionally needs an affirmative UMP status AND an explicit app-side
 * acceptance flag, which defaults to false (P0-2 fix round).
 *
 * Fail closed: UMP-unavailable / UMP-error keeps [canRequestAdsFlow] false.
 * A null UMP result is re-resolved on the next foreground attempt (bounded to
 * [MAX_ATTEMPTS] per process) so a transient failure can recover in-process.
 */
class AdConsentManager(
    context: Context,
    private val consentInformationProvider: () -> ConsentInformation? = {
        runCatching { UserMessagingPlatform.getConsentInformation(context.applicationContext) }.getOrNull()
    },
    private val configProvider: () -> AdConfig = { AdConfig() },
) {
    @Volatile
    private var resolvedConsentInformation: ConsentInformation? = null

    /** Ad-request gate. False until UMP makes a successful decision. */
    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAdsFlow: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    /** Whether AdMob may personalize. False by default; drives `npa=1`. */
    private val _personalizedAllowed = MutableStateFlow(false)
    val personalizedAllowed: StateFlow<Boolean> = _personalizedAllowed.asStateFlow()

    private val _userAcceptedPersonalization = MutableStateFlow(false)

    private val _isConsentRequired = MutableStateFlow(false)
    val isConsentRequired: StateFlow<Boolean> = _isConsentRequired.asStateFlow()

    private val _consentGathered = MutableStateFlow(false)
    val consentGathered: StateFlow<Boolean> = _consentGathered.asStateFlow()

    private val consentMutex = Mutex()
    private var consentDecided = false
    private var failedAttempts = 0

    /**
     * Explicit app-side opt-in to personalized ads. UMP's own form does not
     * expose accept vs reject to the app, so this stays false unless the app
     * records an affirmative choice. Rechecked whenever consent changes.
     */
    fun setPersonalizationAccepted(accepted: Boolean) {
        _userAcceptedPersonalization.value = accepted
        refreshPersonalization()
    }

    /**
     * Request and gather consent. Idempotent once a decision exists; call on
     * app start. Never blocks the UI thread — UMP handles its own UI.
     */
    suspend fun requestConsent(activity: Activity): Boolean =
        consentMutex.withLock {
            if (consentDecided) canRequestAds() else performConsentRequest(activity)
        }

    /**
     * Foreground retry after a transient UMP failure. At most [MAX_ATTEMPTS]
     * attempts happen in this process; the gate stays false while unresolved.
     */
    suspend fun retryConsentIfNeeded(activity: Activity): Boolean =
        consentMutex.withLock {
            if (consentDecided || failedAttempts >= MAX_ATTEMPTS) {
                canRequestAds()
            } else {
                performConsentRequest(activity)
            }
        }

    private fun currentConsentInformation(): ConsentInformation? {
        resolvedConsentInformation?.let { return it }
        // Null is deliberately not cached — UMP can become available later in
        // the same process (e.g. once Google Play services connects).
        return consentInformationProvider().also { resolvedConsentInformation = it }
    }

    private suspend fun performConsentRequest(activity: Activity): Boolean {
        val ci =
            currentConsentInformation()
                ?: run {
                    recordFailure()
                    return false
                }

        val params =
            ConsentRequestParameters
                .Builder()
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
                        applyDecision(ci)
                        if (cont.isActive) cont.resume(canRequestAds())
                    }
                },
                { _: FormError ->
                    recordFailure()
                    if (cont.isActive) cont.resume(false)
                },
            )
        }
    }

    private fun loadAndShowForm(
        activity: Activity,
        ci: ConsentInformation,
        cont: CancellableContinuation<Boolean>,
    ) {
        UserMessagingPlatform.loadConsentForm(
            activity,
            { form ->
                form.show(activity) {
                    applyDecision(ci)
                    if (cont.isActive) cont.resume(canRequestAds())
                }
            },
            { _ ->
                recordFailure()
                if (cont.isActive) cont.resume(false)
            },
        )
    }

    private fun applyDecision(ci: ConsentInformation) {
        consentDecided = true
        failedAttempts = 0
        _canRequestAds.value = ci.canRequestAds()
        _consentGathered.value = true
        refreshPersonalization(ci)
    }

    private fun recordFailure() {
        failedAttempts++
        consentDecided = false
        _canRequestAds.value = false
        _personalizedAllowed.value = false
        _consentGathered.value = true
    }

    private fun refreshPersonalization(ci: ConsentInformation? = resolvedConsentInformation) {
        val affirmative = ci?.consentStatus == ConsentInformation.ConsentStatus.OBTAINED
        _personalizedAllowed.value = affirmative && _userAcceptedPersonalization.value && _canRequestAds.value
    }

    /**
     * Re-show the privacy options form from Settings ("Privacy choices" button).
     * Returns true if the form was shown, false if not available.
     */
    fun showPrivacyOptionsForm(
        activity: Activity,
        onComplete: (Boolean) -> Unit,
    ) {
        val ci = currentConsentInformation()
        if (ci == null || ci.privacyOptionsRequirementStatus != PrivacyOptionsRequirementStatus.REQUIRED) {
            if (ci == null) {
                _canRequestAds.value = false
                _personalizedAllowed.value = false
                consentDecided = false
            }
            onComplete(false)
            return
        }

        UserMessagingPlatform.showPrivacyOptionsForm(
            activity,
            { _ ->
                applyDecision(ci)
                onComplete(canRequestAds())
            },
        )
    }

    /** Whether ads can be requested right now — the fail-closed ad-request gate. */
    fun canRequestAds(): Boolean = _canRequestAds.value

    private companion object {
        const val MAX_ATTEMPTS = 3
    }
}
