package com.littlebridge.turn.presentation.monetization

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.monetization.billing.BillingProductDetails
import com.littlebridge.turn.data.monetization.billing.BillingProducts
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.PremiumTheme

/**
 * Premium upgrade screen ("Go Premium") — bright, magical, premium-game
 * paywall (PREMIUM_USER_FLOW_SPEC §9, visual redesign).
 *
 * Composition: light backdrop → close button → crown-orb hero → title +
 * subtitle → jewel feature card (five perks) → plan status (gift banner
 * while plans are pending, or priced plan cards once live) → Continue CTA →
 * restore purchases → legal.
 *
 * All state comes from [PremiumScreenContainer]: product details, selection,
 * purchase and restore callbacks are unchanged.
 */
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
    val reducedMotion = LocalReducedMotion.current
    val closeLabel = stringResource(R.string.cd_close)

    PremiumBackdrop(modifier = modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = PremiumTheme.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PremiumCloseButton(onDismiss = onDismiss, closeLabel = closeLabel)
            Spacer(modifier = Modifier.height(2.dp))
            PremiumHero(reducedMotion = reducedMotion)
            Spacer(modifier = Modifier.height(10.dp))
            PremiumTitle()
            Spacer(modifier = Modifier.height(6.dp))
            PremiumSubtitle()
            Spacer(modifier = Modifier.height(20.dp))
            PremiumFeatureCard()
            Spacer(modifier = Modifier.height(18.dp))
            if (productDetails.isEmpty()) {
                PremiumPlansPending()
            } else {
                productDetails.forEach { product ->
                    PremiumPlanCard(
                        product = product,
                        isSelected = selectedProductId == product.productId,
                        onClick = { onProductSelected(product.productId) },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            PremiumContinueButton(reducedMotion = reducedMotion, onClick = onContinue)
            Spacer(modifier = Modifier.height(14.dp))
            RestorePurchasesButton(onRestorePurchases = onRestorePurchases)
            Spacer(modifier = Modifier.height(14.dp))
            PremiumLegalText()
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/** Round translucent close button with a soft glow, top-right. */
@Composable
private fun PremiumCloseButton(
    onDismiss: () -> Unit,
    closeLabel: String,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            onClick = onDismiss,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, PremiumTheme.violet.copy(alpha = 0.25f)),
            shadowElevation = 10.dp,
            modifier =
                Modifier
                    .size(44.dp)
                    .semantics {
                        contentDescription = closeLabel
                        role = Role.Button
                    },
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    painter = painterResource(R.drawable.ic_prem_close),
                    contentDescription = null,
                    tint = PremiumTheme.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/** Crown-in-orb hero with a slow floating breath. */
@Composable
private fun PremiumHero(reducedMotion: Boolean) {
    val transition = rememberInfiniteTransition(label = "hero")
    val float by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec =
            infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heroFloat",
    )
    androidx.compose.foundation.Canvas(
        modifier =
            Modifier
                .size(PremiumTheme.orbSize)
                .graphicsLayer {
                    translationY = if (reducedMotion) 0f else float
                    scaleX = if (reducedMotion) 1f else 1f + 0.012f * (float + 5f) / 10f
                    scaleY = if (reducedMotion) 1f else 1f + 0.012f * (float + 5f) / 10f
                },
    ) {
        drawCrownOrb(size)
    }
}

/** "Go Premium" in a violet gradient display face. */
@Composable
private fun PremiumTitle() {
    androidx.compose.material3.Text(
        text = stringResource(R.string.premium_title),
        style = PremiumTheme.screenTitle.copy(brush = PremiumTheme.titleBrush),
        textAlign = TextAlign.Center,
    )
}

/** Subtitle with the LittleBridge brand highlighted in violet. */
@Composable
private fun PremiumSubtitle() {
    val subtitle = stringResource(R.string.premium_subtitle)
    val brand = "LittleBridge"
    val start = subtitle.indexOf(brand)
    val annotated: AnnotatedString =
        if (start >= 0) {
            buildAnnotatedString {
                append(subtitle.substring(0, start))
                withStyle(SpanStyle(color = PremiumTheme.royalPurple, fontWeight = FontWeight.Bold)) {
                    append(brand)
                }
                append(subtitle.substring(start + brand.length))
            }
        } else {
            AnnotatedString(subtitle)
        }
    Text(
        text = annotated,
        style = PremiumTheme.screenSubtitle,
        color = PremiumTheme.textSecondary,
        textAlign = TextAlign.Center,
    )
}

/** The dark jewel panel listing the five premium perks. */
@Composable
private fun PremiumFeatureCard() {
    val shape = RoundedCornerShape(PremiumTheme.cardCorner)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 22.dp,
                    shape = shape,
                    ambientColor = PremiumTheme.violet.copy(alpha = 0.45f),
                    spotColor = PremiumTheme.violet.copy(alpha = 0.5f),
                )
                .clip(shape)
                .background(PremiumTheme.jewelBrush)
                .border(2.dp, PremiumTheme.jewelBorderBrush, shape),
    ) {
        // Glass gloss across the top.
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                            startY = 0f,
                            endY = 320f,
                        ),
                    ),
        )
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_no_ads,
                title = stringResource(R.string.premium_perk_no_ads),
                subtitle = stringResource(R.string.premium_perk_no_ads_sub),
            )
            FeatureSeparator()
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_character,
                title = stringResource(R.string.premium_perk_characters),
                subtitle = stringResource(R.string.premium_perk_characters_sub),
            )
            FeatureSeparator()
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_undo,
                title = stringResource(R.string.premium_perk_undo),
                subtitle = stringResource(R.string.premium_perk_undo_sub),
            )
            FeatureSeparator()
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_hint,
                title = stringResource(R.string.premium_perk_hints),
                subtitle = stringResource(R.string.premium_perk_hints_sub),
            )
            FeatureSeparator()
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_star,
                title = stringResource(R.string.premium_perk_future),
                subtitle = stringResource(R.string.premium_perk_future_sub),
            )
        }
    }
}

/** One perk: violet icon disc, title + supporting line, gold check. */
@Composable
private fun PremiumFeatureRow(
    iconRes: Int,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PremiumTheme.discBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = PremiumTheme.perkTitle, color = PremiumTheme.jewelTitle)
            Text(text = subtitle, style = PremiumTheme.perkBody, color = PremiumTheme.jewelBody)
        }
        Spacer(modifier = Modifier.width(10.dp))
        GoldCheck()
    }
}

/** Low-contrast separator between perk rows. */
@Composable
private fun FeatureSeparator() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 58.dp)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.08f)),
    )
}

/** Circular gold checkmark with a soft glow. */
@Composable
private fun GoldCheck() {
    Box(
        modifier =
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(PremiumTheme.gold.copy(alpha = 0.16f))
                .border(1.5.dp, PremiumTheme.gold, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "✓",
            style = PremiumTheme.perkBody,
            color = PremiumTheme.gold,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Warm gift banner communicating that plans are still being set up. */
@Composable
private fun PremiumPlansPending() {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .shadow(
                    12.dp,
                    shape,
                    ambientColor = PremiumTheme.gold.copy(alpha = 0.35f),
                    spotColor = PremiumTheme.gold.copy(alpha = 0.4f),
                )
                .clip(shape)
                .background(Brush.verticalGradient(listOf(PremiumTheme.giftTop, PremiumTheme.giftBottom)))
                .border(1.dp, PremiumTheme.giftBorder, shape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(44.dp)) {
            drawGiftBox(size)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.premium_plans_pending_title),
                style = PremiumTheme.bannerTitle,
                color = PremiumTheme.giftTitle,
            )
            Text(
                text = stringResource(R.string.premium_plans_pending_body),
                style = PremiumTheme.bannerBody,
                color = PremiumTheme.textSecondary,
            )
        }
    }
}

/** A priced plan card (shown once plans are live), restyled for light UI. */
@Composable
private fun PremiumPlanCard(
    product: BillingProductDetails,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = if (isSelected) PremiumTheme.violet.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.9f),
        border =
            BorderStroke(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) PremiumTheme.royalPurple else PremiumTheme.violet.copy(alpha = 0.25f),
            ),
        shadowElevation = 8.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = planTitle(product.productId),
                        style = PremiumTheme.perkTitle,
                        color = PremiumTheme.textPrimary,
                    )
                    if (product.isBestValue) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = PremiumTheme.gold.copy(alpha = 0.22f)) {
                            Text(
                                text = stringResource(R.string.premium_best_value),
                                style = PremiumTheme.bannerBody,
                                color = PremiumTheme.goldDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = planSubtitle(product.productId),
                    style = PremiumTheme.bannerBody,
                    color = PremiumTheme.textSecondary,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = product.price,
                style = PremiumTheme.perkTitle,
                color = if (isSelected) PremiumTheme.royalPurple else PremiumTheme.textPrimary,
            )
        }
    }
}

/** Huge premium CTA: violet gradient, gold border, gloss and a glow pulse. */
@Composable
private fun PremiumContinueButton(
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "cta")
    val glow by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec =
            infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ctaGlow",
    )
    val shape = RoundedCornerShape(50)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        // Soft outer glow.
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .graphicsLayer { alpha = if (reducedMotion) 0.4f else glow }
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(PremiumTheme.violet.copy(alpha = 0.5f), PremiumTheme.magenta.copy(alpha = 0.5f)),
                        ),
                    ),
        )
        Surface(
            onClick = onClick,
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, PremiumTheme.ctaBorder),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth().height(58.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(PremiumTheme.ctaBrush),
                contentAlignment = Alignment.Center,
            ) {
                // Glossy highlight across the top half.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.55f)
                            .background(
                                Brush.verticalGradient(
                                    listOf(PremiumTheme.ctaGloss, Color.Transparent),
                                ),
                            ),
                )
                Text(
                    text = stringResource(R.string.premium_continue),
                    style = PremiumTheme.ctaLabel,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Secondary restore action with the restore glyph. */
@Composable
private fun RestorePurchasesButton(onRestorePurchases: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onRestorePurchases)
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_set_restore),
            contentDescription = null,
            tint = PremiumTheme.royalPurple,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.premium_restore),
            style = PremiumTheme.bannerTitle,
            color = PremiumTheme.royalPurple,
        )
    }
}

/** Muted subscription legal line. */
@Composable
private fun PremiumLegalText() {
    Text(
        text = stringResource(R.string.premium_disclaimer),
        style = PremiumTheme.legal,
        color = PremiumTheme.textMuted,
        textAlign = TextAlign.Center,
    )
}

private fun planTitle(productId: String): String =
    when (productId) {
        BillingProducts.PREMIUM_MONTHLY -> "Monthly"
        BillingProducts.PREMIUM_YEARLY -> "Yearly"
        BillingProducts.PREMIUM_LIFETIME -> "Lifetime"
        BillingProducts.REMOVE_ADS -> "Remove Ads"
        else -> "Premium"
    }

private fun planSubtitle(productId: String): String =
    when (productId) {
        BillingProducts.PREMIUM_MONTHLY -> "Cancel anytime"
        BillingProducts.PREMIUM_YEARLY -> "Save ~41% vs monthly"
        BillingProducts.PREMIUM_LIFETIME -> "Pay once, forever"
        BillingProducts.REMOVE_ADS -> "Ads removed only"
        else -> ""
    }
