package com.littlebridge.turn.data.ads.revenue

import com.littlebridge.turn.data.ads.core.AdPlacement

/**
 * Ad revenue tracking (PRD §29).
 * Records revenue from ad impressions for reporting and analytics.
 *
 * Revenue values come from the provider SDK's paid event callback
 * (e.g. AdMob's onPaidEvent). Values are in USD.
 */
class AdRevenueTracker {
    private val totalRevenue =
        java.util.concurrent.atomic
            .AtomicReference(0.0)
    private val revenueByPlacement = java.util.concurrent.ConcurrentHashMap<AdPlacement, Double>()

    /**
     * Record revenue from an ad impression.
     * @param placement Where the ad was shown
     * @param valueMicros Revenue in micros (1 USD = 1,000,000 micros)
     * @param currency Currency code (e.g. "USD")
     * @param provider Which provider generated the revenue
     */
    fun recordRevenue(
        placement: AdPlacement,
        valueMicros: Long,
        currency: String,
        provider: String,
    ) {
        if (valueMicros <= 0) return
        val valueUsd = valueMicros / 1_000_000.0
        totalRevenue.updateAndGet { it + valueUsd }
        revenueByPlacement[placement] = (revenueByPlacement[placement] ?: 0.0) + valueUsd
    }

    /** Total revenue in USD. */
    fun totalRevenueUsd(): Double = totalRevenue.get()

    /** Revenue for a specific placement in USD. */
    fun revenueForPlacement(placement: AdPlacement): Double = revenueByPlacement[placement] ?: 0.0
}
