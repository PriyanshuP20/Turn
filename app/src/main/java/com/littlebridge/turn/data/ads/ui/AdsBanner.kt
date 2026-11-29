package com.littlebridge.turn.data.ads.ui

import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.consent.buildAdRequest
import com.littlebridge.turn.data.ads.core.AdPlacement

/**
 * Provider-independent banner ad Composable (PRD §8 / B.4).
 *
 * Usage:
 * ```
 * if (adsManager.canShow(AdPlacement.HOME_BOTTOM)) {
 *     AdsBanner(placement = AdPlacement.HOME_BOTTOM)
 * }
 * ```
 *
 * The Composable creates an AdView internally — screens never touch AdMob SDK.
 * If the ad fails to load, the container collapses (no blank space).
 * Premium users never see this (caller checks canShow first).
 */
@Composable
fun AdsBanner(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val adsManager = context.turnApp.adsManager
    val config by adsManager.config.collectAsState()
    // Collect as state: UMP resolves after first composition on a cold start.
    // The ad-request gate and the personalization flag are separate signals.
    val adsAllowed by adsManager.consentManager().canRequestAdsFlow.collectAsState(initial = false)
    val personalizedAllowed by adsManager.consentManager().personalizedAllowed.collectAsState(initial = false)

    // Don't render if ads disabled, placement disabled, or consent missing —
    // creating the AdView itself is an ad request (P0-2).
    if (!config.adsEnabled || !config.placementConfig(placement).enabled) return
    if (!adsAllowed) return

    // Skip for premium users
    if (adsManager.eligibilityReason(placement) ==
        com.littlebridge.turn.data.ads.core.AdEligibilityReason.PREMIUM
    ) {
        return
    }

    var adLoaded by remember { mutableStateOf(false) }

    // Smooth fade once the creative arrives — no white-box pop. The layout
    // slot is already reserved by the caller, so this never shifts content.
    val contentAlpha by animateFloatAsState(
        targetValue = if (adLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "adFade",
    )

    val adUnitId =
        if (com.littlebridge.turn.BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/6300978111"
        } else {
            "ca-app-pub-3483434340240364/5563021668"
        }

    // Create the AdView in the factory — destroyed in onRelease to prevent leaks
    AndroidView(
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                setAdUnitId(adUnitId)
                layoutParams =
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    )
                adListener =
                    object : com.google.android.gms.ads.AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                            Log.d("AdsBanner", "Ad loaded for ${placement.name}")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                            Log.w("AdsBanner", "Ad failed to load for ${placement.name}: ${error.code} ${error.message}")
                        }
                    }
                loadAd(buildAdRequest(personalizedAllowed))
                Log.d("AdsBanner", "loadAd called for ${placement.name}")
            }
        },
        modifier = modifier.graphicsLayer { alpha = contentAlpha },
        onRelease = { adView ->
            adView.destroy()
            Log.d("AdsBanner", "AdView destroyed for ${placement.name}")
        },
    )
}
