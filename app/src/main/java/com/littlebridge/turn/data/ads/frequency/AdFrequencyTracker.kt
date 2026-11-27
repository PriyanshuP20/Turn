package com.littlebridge.turn.data.ads.frequency

import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.core.AdType
import com.littlebridge.turn.data.ads.core.adType
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks ad timestamps for cooldown enforcement and daily limits (PRD §18, §19).
 * Daily counts are reset at midnight (local time).
 */
class AdFrequencyTracker {
    private val lastShownTimestamp = ConcurrentHashMap<AdPlacement, Long>()
    private val dailyCountByPlacement = ConcurrentHashMap<AdPlacement, Int>()
    private val dailyCountByType = ConcurrentHashMap<AdType, Int>()
    private var currentDay = currentDayMillis()

    /** Record that an ad was shown at a placement. */
    fun recordAdShown(
        placement: AdPlacement,
        timestamp: Long = System.currentTimeMillis(),
    ) {
        resetDailyIfNeeded()
        lastShownTimestamp[placement] = timestamp
        dailyCountByPlacement[placement] = (dailyCountByPlacement[placement] ?: 0) + 1
        dailyCountByType[placement.adType] = (dailyCountByType[placement.adType] ?: 0) + 1
    }

    /** Seconds since the last ad at this placement, or Long.MAX_VALUE if never shown. */
    fun secondsSinceLastAd(
        placement: AdPlacement,
        now: Long = System.currentTimeMillis(),
    ): Long {
        val last = lastShownTimestamp[placement] ?: return Long.MAX_VALUE
        return (now - last) / 1000L
    }

    /** Whether the cooldown has passed for this placement. */
    fun isCooldownPassed(
        placement: AdPlacement,
        cooldownSeconds: Long,
    ): Boolean {
        if (cooldownSeconds <= 0) return true
        return secondsSinceLastAd(placement) >= cooldownSeconds
    }

    /** Daily count for a placement. */
    fun dailyCount(placement: AdPlacement): Int {
        resetDailyIfNeeded()
        return dailyCountByPlacement[placement] ?: 0
    }

    /** Daily count for all placements of a type. */
    fun dailyCountByType(adType: AdType): Int {
        resetDailyIfNeeded()
        return dailyCountByType[adType] ?: 0
    }

    private fun resetDailyIfNeeded() {
        val today = currentDayMillis()
        if (today != currentDay) {
            currentDay = today
            dailyCountByPlacement.clear()
            dailyCountByType.clear()
        }
    }

    private fun currentDayMillis(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
