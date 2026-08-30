package com.littlebridge.turn.presentation.monetization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.monetization.billing.BillingProductDetails
import com.littlebridge.turn.data.monetization.billing.BillingProducts
import com.littlebridge.turn.data.monetization.billing.ProductType
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet

/**
 * Premium upgrade screen (PREMIUM_USER_FLOW_SPEC §9).
 *
 * Shows plan cards with localized prices from Play Billing,
 * perks list, restore purchases, and Continue button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    productDetails: List<BillingProductDetails>,
    selectedProductId: String?,
    onProductSelected: (String) -> Unit,
    onContinue: () -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightElevated)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top bar with close button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = OutlineSoft.copy(alpha = 0.5f),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(text = "✕", color = Mist, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Header
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "✨", fontSize = 26.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.premium_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Snow,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.premium_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Mist,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Perks card
        PerksCard()

        Spacer(modifier = Modifier.height(20.dp))

        // Plan cards
        if (productDetails.isEmpty()) {
            Text(
                text = "Plans are being set up. Please check back soon!",
                style = MaterialTheme.typography.bodyMedium,
                color = Mist,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {
            for (product in productDetails) {
                PlanCard(
                    product = product,
                    isSelected = selectedProductId == product.productId,
                    onClick = { onProductSelected(product.productId) },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Continue button
        Surface(
            onClick = onContinue,
            shape = RoundedCornerShape(14.dp),
            color = Violet,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.premium_continue),
                style = MaterialTheme.typography.titleMedium,
                color = Snow,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Restore purchases
        Surface(
            onClick = onRestorePurchases,
            color = Color.Transparent,
        ) {
            Text(
                text = stringResource(R.string.premium_restore),
                style = MaterialTheme.typography.labelLarge,
                color = Mist.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.premium_disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = Mist.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PerksCard() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NightElevated.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PerkRow(text = stringResource(R.string.premium_perk_no_ads))
            PerkRow(text = stringResource(R.string.premium_perk_characters))
            PerkRow(text = stringResource(R.string.premium_perk_undo))
            PerkRow(text = stringResource(R.string.premium_perk_hints))
            PerkRow(text = stringResource(R.string.premium_perk_future))
        }
    }
}

@Composable
private fun PerkRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "✓", color = Mint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = Mist)
    }
}

@Composable
private fun PlanCard(
    product: BillingProductDetails,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) Violet else OutlineSoft
    val bgColor = if (isSelected) Violet.copy(alpha = 0.08f) else NightElevated.copy(alpha = 0.5f)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = planTitle(product.productId),
                        style = MaterialTheme.typography.titleSmall,
                        color = Snow,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (product.isBestValue) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Gold.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = stringResource(R.string.premium_best_value),
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = planSubtitle(product.productId),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = product.price,
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) Violet else Snow,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private fun planTitle(productId: String): String = when (productId) {
    BillingProducts.PREMIUM_MONTHLY -> "Monthly"
    BillingProducts.PREMIUM_YEARLY -> "Yearly"
    BillingProducts.PREMIUM_LIFETIME -> "Lifetime"
    BillingProducts.REMOVE_ADS -> "Remove Ads"
    else -> "Premium"
}

private fun planSubtitle(productId: String): String = when (productId) {
    BillingProducts.PREMIUM_MONTHLY -> "Cancel anytime"
    BillingProducts.PREMIUM_YEARLY -> "Save ~41% vs monthly"
    BillingProducts.PREMIUM_LIFETIME -> "Pay once, forever"
    BillingProducts.REMOVE_ADS -> "Ads removed only"
    else -> ""
}
