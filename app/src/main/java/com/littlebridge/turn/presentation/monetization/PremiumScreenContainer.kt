package com.littlebridge.turn.presentation.monetization

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.monetization.billing.BillingProductDetails
import com.littlebridge.turn.data.monetization.billing.PurchaseState
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.Violet
import kotlinx.coroutines.launch

/**
 * Premium screen wrapper that connects PremiumScreen UI to MonetizationManager.
 *
 * Handles:
 * - Loading product details from Play Billing
 * - Launching purchase flow
 * - Showing purchase result dialog
 * - Restore purchases
 */
@Composable
fun PremiumScreenContainer(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val monetizationManager = remember(context) { context.turnApp.monetizationManager }
    val scope = rememberCoroutineScope()

    val productDetails by monetizationManager.purchaseProcessor.productDetails.collectAsState()
    val purchaseState by monetizationManager.purchaseProcessor.purchaseState.collectAsState()
    val entitlementType by monetizationManager.entitlementType.collectAsState()

    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showResultDialog by remember { mutableStateOf(false) }

    // Load product details on launch (with timeout so it never hangs)
    LaunchedEffect(Unit) {
        monetizationManager.monetizationAnalytics.logPremiumScreenViewed(entitlementType.name)
        // Timeout after 3 seconds — if billing can't connect, show screen anyway
        val result = kotlinx.coroutines.withTimeoutOrNull(3000L) {
            monetizationManager.loadProductDetails()
        } ?: emptyList()
        // Default-select yearly (best value) if available
        if (selectedProductId == null) {
            selectedProductId = result.firstOrNull { it.isBestValue }?.productId
                ?: result.firstOrNull()?.productId
        }
        isLoading = false
    }

    // Show result dialog when purchase completes
    LaunchedEffect(purchaseState) {
        showResultDialog = purchaseState == PurchaseState.SUCCESS ||
            purchaseState == PurchaseState.FAILED ||
            purchaseState == PurchaseState.PENDING
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = Violet, modifier = Modifier.size(40.dp))
        }
        return
    }

    PremiumScreen(
        productDetails = productDetails,
        selectedProductId = selectedProductId,
        onProductSelected = { selectedProductId = it },
        onContinue = {
            android.util.Log.d("PremiumScreen", "Continue tapped — selectedProductId=$selectedProductId, productDetails=${productDetails.size}")
            val productId = selectedProductId
            if (productId == null) {
                android.util.Log.w("PremiumScreen", "No product selected — cannot start purchase")
                return@PremiumScreen
            }
            val activity = context as? Activity
            if (activity == null) {
                android.util.Log.w("PremiumScreen", "Context is not an Activity — cannot start purchase")
                return@PremiumScreen
            }
            android.util.Log.d("PremiumScreen", "Starting purchase for $productId")
            scope.launch {
                monetizationManager.startPurchase(activity, productId)
            }
        },
        onRestorePurchases = {
            scope.launch {
                monetizationManager.restorePurchases()
            }
        },
        onDismiss = onDismiss,
    )

    if (showResultDialog) {
        PurchaseResultDialog(
            state = purchaseState,
            onDismiss = {
                showResultDialog = false
                monetizationManager.purchaseProcessor.resetState()
                if (purchaseState == PurchaseState.SUCCESS) {
                    onDismiss()
                }
            },
        )
    }
}
