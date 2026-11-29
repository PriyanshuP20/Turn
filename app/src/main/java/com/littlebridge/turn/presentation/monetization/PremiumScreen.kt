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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.data.monetization.billing.BillingProductDetails
import com.littlebridge.turn.data.monetization.billing.BillingProducts
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.PremiumTheme

// Responsive budget anchors — every dimension lerps continuously between
// the compact floor (small phones / landscape) and the full layout, so the
// paywall never scrolls on any screen.
private val PremiumCompactHeight = 560.dp
private val PremiumFullHeight = 880.dp

/** Figure interpolated into the localized yearly-plan subtitle (FX-85). */
private const val YEARLY_SAVINGS_PERCENT = 41

private class PremiumLayout(
    val closeSize: Dp,
    val orbSize: Dp,
    val afterHero: Dp,
    val titleSize: TextUnit,
    val titleLine: TextUnit,
    val afterTitle: Dp,
    val subtitleSize: TextUnit,
    val subtitleLine: TextUnit,
    val afterSubtitle: Dp,
    val perkIcon: Dp,
    val perkVPad: Dp,
    val perkTitleSize: TextUnit,
    val perkBodySize: TextUnit,
    val perkBodyLine: TextUnit,
    val checkSize: Dp,
    val cardVPad: Dp,
    val afterCard: Dp,
    val plansInline: Boolean,
    val planVPad: Dp,
    val planGap: Dp,
    val afterPlans: Dp,
    val ctaHeight: Dp,
    val ctaGlowHeight: Dp,
    val ctaSize: TextUnit,
    val afterCta: Dp,
    val restoreVPad: Dp,
    val afterRestore: Dp,
    val legalSize: TextUnit,
    val legalLine: TextUnit,
)

private fun premiumLayout(
    availableHeight: Dp,
    planCount: Int,
): PremiumLayout {
    val t =
        ((availableHeight - PremiumCompactHeight) / (PremiumFullHeight - PremiumCompactHeight))
            .coerceIn(0f, 1f)
    return PremiumLayout(
        closeSize = lerpDp(36.dp, 44.dp, t),
        orbSize = lerpDp(56.dp, 120.dp, t),
        afterHero = lerpDp(4.dp, 10.dp, t),
        titleSize = lerpSp(24, 34, t),
        titleLine = lerpSp(28, 40, t),
        afterTitle = lerpDp(2.dp, 6.dp, t),
        subtitleSize = lerpSp(11, 14, t),
        subtitleLine = lerpSp(15, 19, t),
        afterSubtitle = lerpDp(8.dp, 16.dp, t),
        perkIcon = lerpDp(30.dp, 40.dp, t),
        perkVPad = lerpDp(4.dp, 10.dp, t),
        perkTitleSize = lerpSp(12, 15, t),
        perkBodySize = lerpSp(9, 11, t),
        perkBodyLine = lerpSp(12, 15, t),
        checkSize = lerpDp(19.dp, 26.dp, t),
        cardVPad = lerpDp(4.dp, 8.dp, t),
        afterCard = lerpDp(8.dp, 14.dp, t),
        // 3+ plan cards never fit stacked — they switch to one compact row.
        plansInline = planCount >= 3 || t < 0.35f,
        planVPad = lerpDp(6.dp, 12.dp, t),
        planGap = lerpDp(6.dp, 10.dp, t),
        afterPlans = lerpDp(8.dp, 16.dp, t),
        ctaHeight = lerpDp(46.dp, 58.dp, t),
        ctaGlowHeight = lerpDp(58.dp, 74.dp, t),
        ctaSize = lerpSp(15, 18, t),
        afterCta = lerpDp(6.dp, 14.dp, t),
        restoreVPad = lerpDp(4.dp, 8.dp, t),
        afterRestore = lerpDp(4.dp, 14.dp, t),
        legalSize = lerpSp(9, 11, t),
        legalLine = lerpSp(12, 15, t),
    )
}

private fun lerpDp(
    a: Dp,
    b: Dp,
    t: Float,
): Dp = a + (b - a) * t

private fun lerpSp(
    a: Int,
    b: Int,
    t: Float,
): TextUnit = (a + (b - a) * t).sp

/**
 * Premium upgrade screen ("Go Premium") — bright, magical, premium-game
 * paywall (PREMIUM_USER_FLOW_SPEC §9, visual redesign).
 *
 * Single-screen responsive layout: a [BoxWithConstraints] budget lerps every
 * dimension between a compact floor and the full layout, so the whole paywall
 * always fits without scrolling.  Three or more priced plans switch to one
 * horizontal row instead of a column.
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
        // maxHeight already excludes status/nav bars via the backdrop's
        // safeDrawing inset — this is the fixed vertical budget.
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = PremiumTheme.screenPadding),
        ) {
            val layout = premiumLayout(maxHeight, productDetails.size)
            // Escape hatch: below the compact floor even the smallest
            // layout can't fit — allow scrolling rather than clipping the
            // CTA/legal off-screen.
            val mustScroll = maxHeight < PremiumCompactHeight

            PremiumCloseButton(
                onDismiss = onDismiss,
                closeLabel = closeLabel,
                size = layout.closeSize,
                modifier = Modifier.align(Alignment.TopEnd),
            )

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (mustScroll) Modifier.verticalScroll(rememberScrollState()) else Modifier,
                        ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (mustScroll) Arrangement.Top else Arrangement.Center,
            ) {
                PremiumHero(reducedMotion = reducedMotion, orbSize = layout.orbSize)
                Spacer(modifier = Modifier.height(layout.afterHero))
                PremiumTitle(size = layout.titleSize, lineHeight = layout.titleLine)
                Spacer(modifier = Modifier.height(layout.afterTitle))
                PremiumSubtitle(size = layout.subtitleSize, lineHeight = layout.subtitleLine)
                Spacer(modifier = Modifier.height(layout.afterSubtitle))
                PremiumFeatureCard(layout)
                Spacer(modifier = Modifier.height(layout.afterCard))
                PremiumPlans(
                    productDetails = productDetails,
                    selectedProductId = selectedProductId,
                    onProductSelected = onProductSelected,
                    layout = layout,
                )
                Spacer(modifier = Modifier.height(layout.afterPlans))
                PremiumContinueButton(
                    reducedMotion = reducedMotion,
                    onClick = onContinue,
                    height = layout.ctaHeight,
                    glowHeight = layout.ctaGlowHeight,
                    labelSize = layout.ctaSize,
                )
                Spacer(modifier = Modifier.height(layout.afterCta))
                RestorePurchasesButton(
                    onRestorePurchases = onRestorePurchases,
                    vPadding = layout.restoreVPad,
                )
                Spacer(modifier = Modifier.height(layout.afterRestore))
                PremiumLegalText(size = layout.legalSize, lineHeight = layout.legalLine)
            }
        }
    }
}

/** Round translucent close button with a soft glow, top-right. */
@Composable
private fun PremiumCloseButton(
    onDismiss: () -> Unit,
    closeLabel: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onDismiss,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, PremiumTheme.violet.copy(alpha = 0.25f)),
        shadowElevation = 10.dp,
        modifier =
            modifier
                .size(size)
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
                modifier = Modifier.size(size * 0.4f),
            )
        }
    }
}

/** Crown-in-orb hero with a slow floating breath. */
@Composable
private fun PremiumHero(
    reducedMotion: Boolean,
    orbSize: Dp,
) {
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
                .size(orbSize)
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
private fun PremiumTitle(
    size: TextUnit,
    lineHeight: TextUnit,
) {
    androidx.compose.material3.Text(
        text = stringResource(R.string.premium_title),
        style =
            PremiumTheme.screenTitle.copy(
                brush = PremiumTheme.titleBrush,
                fontSize = size,
                lineHeight = lineHeight,
            ),
        textAlign = TextAlign.Center,
    )
}

/** Subtitle with the LittleBridge brand highlighted in violet. */
@Composable
private fun PremiumSubtitle(
    size: TextUnit,
    lineHeight: TextUnit,
) {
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
        style = PremiumTheme.screenSubtitle.copy(fontSize = size, lineHeight = lineHeight),
        color = PremiumTheme.textSecondary,
        textAlign = TextAlign.Center,
    )
}

/** The dark jewel panel listing the five premium perks. */
@Composable
private fun PremiumFeatureCard(layout: PremiumLayout) {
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
                ).clip(shape)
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
        Column(
            modifier =
                Modifier.padding(horizontal = 18.dp, vertical = layout.cardVPad),
        ) {
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_no_ads,
                title = stringResource(R.string.premium_perk_no_ads),
                subtitle = stringResource(R.string.premium_perk_no_ads_sub),
                layout = layout,
            )
            FeatureSeparator(layout)
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_character,
                title = stringResource(R.string.premium_perk_characters),
                subtitle = stringResource(R.string.premium_perk_characters_sub),
                layout = layout,
            )
            FeatureSeparator(layout)
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_undo,
                title = stringResource(R.string.premium_perk_undo),
                subtitle = stringResource(R.string.premium_perk_undo_sub),
                layout = layout,
            )
            FeatureSeparator(layout)
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_hint,
                title = stringResource(R.string.premium_perk_hints),
                subtitle = stringResource(R.string.premium_perk_hints_sub),
                layout = layout,
            )
            FeatureSeparator(layout)
            PremiumFeatureRow(
                iconRes = R.drawable.ic_prem_star,
                title = stringResource(R.string.premium_perk_future),
                subtitle = stringResource(R.string.premium_perk_future_sub),
                layout = layout,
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
    layout: PremiumLayout,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = layout.perkVPad),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(layout.perkIcon)
                    .clip(CircleShape)
                    .background(PremiumTheme.discBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(layout.perkIcon * 0.48f),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = PremiumTheme.perkTitle.copy(fontSize = layout.perkTitleSize),
                color = PremiumTheme.jewelTitle,
            )
            Text(
                text = subtitle,
                style =
                    PremiumTheme.perkBody.copy(
                        fontSize = layout.perkBodySize,
                        lineHeight = layout.perkBodyLine,
                    ),
                color = PremiumTheme.jewelBody,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        GoldCheck(layout.checkSize)
    }
}

/** Low-contrast separator between perk rows. */
@Composable
private fun FeatureSeparator(layout: PremiumLayout) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = layout.perkIcon + 14.dp)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.08f)),
    )
}

/** Circular gold checkmark with a soft glow. */
@Composable
private fun GoldCheck(size: Dp) {
    Box(
        modifier =
            Modifier
                .size(size)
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

/** Plan section: pending banner, a compact row for 3+, or stacked cards. */
@Composable
private fun PremiumPlans(
    productDetails: List<BillingProductDetails>,
    selectedProductId: String?,
    onProductSelected: (String) -> Unit,
    layout: PremiumLayout,
) {
    when {
        productDetails.isEmpty() -> {
            PremiumPlansPending(layout)
        }

        layout.plansInline -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.planGap),
            ) {
                productDetails.forEach { product ->
                    PremiumPlanPill(
                        product = product,
                        isSelected = selectedProductId == product.productId,
                        onClick = { onProductSelected(product.productId) },
                        layout = layout,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(layout.planGap)) {
                productDetails.forEach { product ->
                    PremiumPlanCard(
                        product = product,
                        isSelected = selectedProductId == product.productId,
                        onClick = { onProductSelected(product.productId) },
                        layout = layout,
                    )
                }
            }
        }
    }
}

/** Warm gift banner communicating that plans are still being set up. */
@Composable
private fun PremiumPlansPending(layout: PremiumLayout) {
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
                ).clip(shape)
                .background(Brush.verticalGradient(listOf(PremiumTheme.giftTop, PremiumTheme.giftBottom)))
                .border(1.dp, PremiumTheme.giftBorder, shape)
                .padding(horizontal = 16.dp, vertical = layout.planVPad),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier.size(layout.perkIcon),
        ) {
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
    layout: PremiumLayout,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = if (isSelected) PremiumTheme.gold.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.55f),
        border =
            BorderStroke(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) PremiumTheme.goldDeep else Color.White.copy(alpha = 0.7f),
            ),
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
    ) {
        Box {
            // Glass sheen — a soft highlight across the top half of the card.
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                            ),
                        ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(layout.planVPad + 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = planTitle(product.productId),
                            style = PremiumTheme.perkTitle.copy(fontSize = layout.perkTitleSize),
                            color = PremiumTheme.textPrimary,
                        )
                        if (product.isBestValue) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = PremiumTheme.gold.copy(alpha = 0.22f)) {
                                Text(
                                    text = stringResource(R.string.premium_best_value),
                                    style = PremiumTheme.bannerBody.copy(fontSize = layout.perkBodySize),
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
                        style = PremiumTheme.bannerBody.copy(fontSize = layout.perkBodySize),
                        color = PremiumTheme.textSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = product.price,
                    style = PremiumTheme.perkTitle.copy(fontSize = layout.perkTitleSize),
                    color = if (isSelected) PremiumTheme.goldDeep else PremiumTheme.textPrimary,
                )
            }
        }
    }
}

/** Compact plan pill for the horizontal row when three or more plans exist. */
@Composable
private fun PremiumPlanPill(
    product: BillingProductDetails,
    isSelected: Boolean,
    onClick: () -> Unit,
    layout: PremiumLayout,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        shape = shape,
        color = if (isSelected) PremiumTheme.gold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.55f),
        border =
            BorderStroke(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) PremiumTheme.goldDeep else Color.White.copy(alpha = 0.7f),
            ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = layout.planVPad),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (product.isBestValue) {
                Surface(shape = RoundedCornerShape(6.dp), color = PremiumTheme.gold.copy(alpha = 0.22f)) {
                    Text(
                        text = stringResource(R.string.premium_best_value),
                        style = PremiumTheme.bannerBody.copy(fontSize = layout.perkBodySize),
                        color = PremiumTheme.goldDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = planTitle(product.productId),
                style = PremiumTheme.perkTitle.copy(fontSize = layout.perkTitleSize),
                color = PremiumTheme.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.price,
                style =
                    PremiumTheme.bannerTitle.copy(fontSize = layout.perkTitleSize),
                color = if (isSelected) PremiumTheme.goldDeep else PremiumTheme.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** Huge premium CTA: liquid-gold body, travelling shimmer, warm glow pulse. */
@Composable
private fun PremiumContinueButton(
    reducedMotion: Boolean,
    onClick: () -> Unit,
    height: Dp,
    glowHeight: Dp,
    labelSize: TextUnit,
) {
    val transition = rememberInfiniteTransition(label = "cta")
    val glow by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec =
            infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ctaGlow",
    )
    // A bright band that sweeps left → right across the button forever —
    // the "shiny" tell.
    val shimmer by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec =
            infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ctaShimmer",
    )
    val shape = RoundedCornerShape(50)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        // Warm gold halo behind the button.
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(glowHeight)
                    .graphicsLayer { alpha = if (reducedMotion) 0.45f else glow }
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PremiumTheme.goldGlow.copy(alpha = 0.55f),
                                PremiumTheme.goldCtaTop.copy(alpha = 0.7f),
                                PremiumTheme.goldGlow.copy(alpha = 0.55f),
                            ),
                        ),
                    ),
        )
        Surface(
            onClick = onClick,
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, PremiumTheme.goldEdgeBrush),
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth().height(height),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(PremiumTheme.goldCtaBrush),
                contentAlignment = Alignment.Center,
            ) {
                // Top-half metallic sheen.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.5f)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                                ),
                            ),
                )
                if (!reducedMotion) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val bandWidth = maxWidth * 0.45f
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .width(bandWidth)
                                    .graphicsLayer {
                                        translationX = shimmer * (maxWidth.toPx() + bandWidth.toPx()) - bandWidth.toPx()
                                        rotationZ = 18f
                                        scaleY = 1.6f
                                    }.background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                PremiumTheme.goldShimmer.copy(alpha = 0.65f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.premium_continue),
                    style = PremiumTheme.ctaLabel.copy(fontSize = labelSize),
                    color = PremiumTheme.goldText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Secondary restore action with the restore glyph. */
@Composable
private fun RestorePurchasesButton(
    onRestorePurchases: () -> Unit,
    vPadding: Dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onRestorePurchases)
                .padding(horizontal = 16.dp, vertical = vPadding),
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
private fun PremiumLegalText(
    size: TextUnit,
    lineHeight: TextUnit,
) {
    Text(
        text = stringResource(R.string.premium_disclaimer),
        style = PremiumTheme.legal.copy(fontSize = size, lineHeight = lineHeight),
        color = PremiumTheme.textMuted,
        textAlign = TextAlign.Center,
    )
}

/** Plan labels come from strings_premium.xml (FX-85); product IDs are unchanged. */
@Composable
private fun planTitle(productId: String): String =
    when (productId) {
        BillingProducts.PREMIUM_MONTHLY -> stringResource(R.string.premium_plan_monthly)
        BillingProducts.PREMIUM_YEARLY -> stringResource(R.string.premium_plan_yearly)
        BillingProducts.PREMIUM_LIFETIME -> stringResource(R.string.premium_plan_lifetime)
        BillingProducts.REMOVE_ADS -> stringResource(R.string.premium_plan_remove_ads)
        else -> stringResource(R.string.premium_plan_premium)
    }

@Composable
private fun planSubtitle(productId: String): String =
    when (productId) {
        BillingProducts.PREMIUM_MONTHLY -> {
            stringResource(R.string.premium_plan_monthly_sub)
        }

        BillingProducts.PREMIUM_YEARLY -> {
            stringResource(R.string.premium_plan_yearly_sub, YEARLY_SAVINGS_PERCENT)
        }

        BillingProducts.PREMIUM_LIFETIME -> {
            stringResource(R.string.premium_plan_lifetime_sub)
        }

        BillingProducts.REMOVE_ADS -> {
            stringResource(R.string.premium_plan_remove_ads_sub)
        }

        else -> {
            ""
        }
    }
