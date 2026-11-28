package com.littlebridge.turn.data.ads.session

import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.adType
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tracks ad events within the current app session (PRD §20).
 * Reset when the app process is killed/restarted.
 */
class AdSessionTracker(
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val sessionStart = clock()
    private val actionCount = AtomicInteger(0)
    private val shownAdsByPlacement = mutableMapOf<AdPlacement, AtomicInteger>()
    private val shownAdsByType = mutableMapOf<AdType, AtomicInteger>()

    /** Minutes since the session started. */
    val minutesSinceStart: Long
        get() = (clock() - sessionStart) / 60_000L

    /** Total user actions (level starts, taps, etc.) — used for first-session grace. */
    val totalActions: Int get() = actionCount.get()

    /** Record a user action (e.g. starting a level). */
    fun recordAction() {
        actionCount.incrementAndGet()
    }

    /** Record that an ad was shown at a placement. */
    fun recordAdShown(placement: AdPlacement) {
        shownAdsByPlacement.getOrPut(placement) { AtomicInteger(0) }.incrementAndGet()
        shownAdsByType.getOrPut(placement.adType) { AtomicInteger(0) }.incrementAndGet()
    }

    /** Count of ads shown at a placement this session. */
    fun sessionCount(placement: AdPlacement): Int = shownAdsByPlacement[placement]?.get() ?: 0

    /** Count of ads shown of a type this session. */
    fun sessionCountByType(adType: AdType): Int = shownAdsByType[adType]?.get() ?: 0
}
