package com.littlebridge.turn.ui.theme

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * True while the composable's lifecycle owner is RESUMED (perf task 1.5b).
 * Ambient animations consult this instead of ticking forever while the app
 * is hidden — no Choreographer work, no redraws in the background. Under
 * navigation the owner is the current destination, so covered screens also
 * stop animating.
 */
@Composable
fun rememberAppResumed(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                resumed = event == Lifecycle.Event.ON_RESUME
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return resumed
}

/**
 * An ambient infinite transition that runs only while [enabled] and the app
 * is RESUMED (perf task 1.5b — the gate from `rememberDrift`, task 1.5,
 * applied to the remaining `rememberInfiniteTransition` call sites). Pass
 * `enabled = !reducedMotion` so reduced-motion users get a static frame.
 *
 * Returns null while gated; callers keep the animated `State` nullable and
 * read it during the draw phase with a static rest value:
 * `state?.value ?: rest` — so a gated transition costs zero frames.
 */
@Composable
fun rememberAmbientTransition(
    enabled: Boolean,
    label: String,
): InfiniteTransition? {
    if (!enabled) return null
    if (!rememberAppResumed()) return null
    return rememberInfiniteTransition(label = label)
}
