package com.littlebridge.turn.data.monetization.entitlement

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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
 * purchase token and entitlement type, which are re-validated
 * against Play Billing on every app launch.
 */
class EntitlementRepository(context: Context) {
    companion object {
        private const val TAG = "EntitlementRepo"
    }

    private val store = context.applicationContext.entitlementStore

    private object Keys {
        val entitlementType = stringPreferencesKey("entitlement_type")
        val purchaseToken = stringPreferencesKey("purchase_token")
        val productId = stringPreferencesKey("product_id")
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

    /** Save entitlement after successful purchase verification. */
    suspend fun saveEntitlement(
        type: EntitlementType,
        purchaseToken: String,
        productId: String,
    ) {
        Log.d(TAG, "Saving entitlement: $type (product=$productId)")
        store.edit { prefs ->
            prefs[Keys.entitlementType] = type.name
            prefs[Keys.purchaseToken] = purchaseToken
            prefs[Keys.productId] = productId
        }
    }

    /** Clear entitlement when subscription expires or purchase is revoked. */
    suspend fun clearEntitlement() {
        Log.d(TAG, "Clearing entitlement")
        store.edit { prefs ->
            prefs.remove(Keys.entitlementType)
            prefs.remove(Keys.purchaseToken)
            prefs.remove(Keys.productId)
        }
    }
}
