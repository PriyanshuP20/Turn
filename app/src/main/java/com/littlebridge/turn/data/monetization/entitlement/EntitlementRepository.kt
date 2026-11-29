package com.littlebridge.turn.data.monetization.entitlement

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.entitlementStore: DataStore<Preferences> by preferencesDataStore(name = "entitlement")

/**
 * Persists entitlement state locally (PREMIUM_USER_FLOW_SPEC §6, §13).
 *
 * This is NOT the source of truth — Google Play purchases are.
 * This cache is used for fast UI rendering on app launch before
 * the billing client finishes querying purchases.
 *
 * Security: never stores a bare "isPremium = true". Stores the
 * purchase token, entitlement type and the timestamp of the last
 * successful Play verification, which are re-validated on every
 * app launch. The timestamp bounds offline grace to 24 hours;
 * a cache with no timestamp is treated as unverified.
 */
class EntitlementRepository internal constructor(
    private val store: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.applicationContext.entitlementStore)

    companion object {
        private const val TAG = "EntitlementRepo"
    }

    private object Keys {
        val entitlementType = stringPreferencesKey("entitlement_type")
        val purchaseToken = stringPreferencesKey("purchase_token")
        val productId = stringPreferencesKey("product_id")
        val lastVerifiedAt = longPreferencesKey("last_verified_at")
    }

    /** Cached entitlement type — used for fast UI render on launch. */
    val cachedEntitlementType: Flow<EntitlementType> =
        store.data.map { prefs ->
            when (prefs[Keys.entitlementType]) {
                "PREMIUM" -> EntitlementType.PREMIUM
                "REMOVE_ADS" -> EntitlementType.REMOVE_ADS
                else -> EntitlementType.NONE
            }
        }

    /**
     * Epoch millis of the last successful Play verification. Zero when no
     * verified grant exists — a cache without this value is never trusted.
     */
    val lastVerifiedAt: Flow<Long> =
        store.data.map { prefs -> prefs[Keys.lastVerifiedAt] ?: 0L }

    /** Save entitlement and the timestamp it was verified at. */
    suspend fun saveEntitlement(
        type: EntitlementType,
        purchaseToken: String,
        productId: String,
        verifiedAt: Long,
    ) {
        Log.d(TAG, "Saving entitlement: $type (product=$productId)")
        store.edit { prefs ->
            prefs[Keys.entitlementType] = type.name
            prefs[Keys.purchaseToken] = purchaseToken
            prefs[Keys.productId] = productId
            prefs[Keys.lastVerifiedAt] = verifiedAt
        }
    }

    /** Clear entitlement when subscription expires or purchase is revoked. */
    suspend fun clearEntitlement() {
        Log.d(TAG, "Clearing entitlement")
        store.edit { prefs ->
            prefs.remove(Keys.entitlementType)
            prefs.remove(Keys.purchaseToken)
            prefs.remove(Keys.productId)
            prefs.remove(Keys.lastVerifiedAt)
        }
    }
}
