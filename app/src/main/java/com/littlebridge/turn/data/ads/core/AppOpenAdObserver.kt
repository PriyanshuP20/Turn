package com.littlebridge.turn.data.ads.core

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.littlebridge.turn.app.turnApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * App-open ad lifecycle observer (PRD §14 / B.10).
 *
 * Shows an app-open ad when the app returns to the foreground (ON_START).
 *
 * **Disabled by default** — controlled by `app_open_enabled` in Remote Config.
 * The architecture is ready so it can be enabled with a Remote Config change
 * without an app release.
 *
 * Key rules:
 *  - Only shows after a minimum cooldown (default 10 minutes)
 *  - Never shows on cold start (first launch)
 *  - Never shows if the user is premium
 *  - Never shows if consent is not gathered
 *  - Respects all frequency caps
 */
class AppOpenAdObserver(
    private val context: Context,
) : DefaultLifecycleObserver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var lastShowTime = 0L
    private var hasShownOnColdStart = false

    fun register() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)

        // Skip cold start (first ON_START is the app launching)
        if (!hasShownOnColdStart) {
            hasShownOnColdStart = true
            return
        }

        val adsManager = context.turnApp.adsManager
        val config = adsManager.config.value

        // Check if app-open ads are enabled
        if (!config.appOpenEnabled) return
        if (!config.placementConfig(AdPlacement.APP_FOREGROUND).enabled) return

        // Cooldown check (minimum 10 minutes between app-open ads)
        val now = System.currentTimeMillis()
        if (now - lastShowTime < APP_OPEN_MIN_COOLDOWN_MS) return

        // Check eligibility
        if (!adsManager.canShow(AdPlacement.APP_FOREGROUND)) return

        // Warm the app-open cache on foreground, then show. Both calls are
        // consent-gated inside AdsManager (P0-2).
        scope.launch {
            adsManager.preload(AdPlacement.APP_FOREGROUND)
            adsManager.showInterstitial(
                placement = AdPlacement.APP_FOREGROUND,
                onShown = { lastShowTime = System.currentTimeMillis() },
                onDismissed = { },
                onFailed = { },
            )
        }
    }

    companion object {
        private const val APP_OPEN_MIN_COOLDOWN_MS = 10 * 60 * 1000L // 10 minutes
    }
}
