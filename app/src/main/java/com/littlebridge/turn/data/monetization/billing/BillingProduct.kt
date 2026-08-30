package com.littlebridge.turn.data.monetization.billing

/**
 * Product definitions for Google Play Billing (PREMIUM_USER_FLOW_SPEC §2).
 *
 * Product IDs must match what's configured in Google Play Console.
 * Remote Config can override these IDs, but defaults are defined here.
 */
object BillingProducts {
    const val PREMIUM_MONTHLY = "premium_monthly"
    const val PREMIUM_YEARLY = "premium_yearly"
    const val PREMIUM_LIFETIME = "premium_lifetime"
    const val REMOVE_ADS = "remove_ads"

    /** All subscription product IDs. */
    val SUBSCRIPTION_IDS = listOf(PREMIUM_MONTHLY, PREMIUM_YEARLY)

    /** All one-time (non-consumable) product IDs. */
    val ONE_TIME_IDS = listOf(PREMIUM_LIFETIME, REMOVE_ADS)

    /** All product IDs. */
    val ALL_IDS = SUBSCRIPTION_IDS + ONE_TIME_IDS
}

/**
 * Type of billing product.
 */
enum class ProductType {
    SUBSCRIPTION,
    ONE_TIME,
}

/**
 * A billing product with details retrieved from Google Play.
 * Prices are localized — retrieved from Play Billing API, never hardcoded.
 */
data class BillingProductDetails(
    val productId: String,
    val title: String,
    val description: String,
    val price: String,
    val priceAmountMicros: Long,
    val priceCurrencyCode: String,
    val productType: ProductType,
    val subscriptionPeriod: String? = null,
    val isBestValue: Boolean = false,
)
