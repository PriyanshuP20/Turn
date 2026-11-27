package com.littlebridge.turn.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/**
 * "Go Premium" upgrade card, shared by the home and settings screens.
 * Gold crown medallion, benefit line and a purple UPGRADE pill; the whole
 * card is one tap target. Shown only to free users (caller gates).
 *
 * @param compact Slightly denser padding/medallion for short viewports —
 * title, description, crown and UPGRADE button all stay fully visible.
 */
@Composable
fun PremiumUpgradeCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val interaction = rememberPressInteraction()
    val verticalPadding = if (compact) 8.dp else 12.dp
    val medallionSize = if (compact) 34.dp else 42.dp
    val crownSize = if (compact) 18.dp else 22.dp
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        // Frosted glass — translucent white over the blurred art.
        color = Color.White.copy(alpha = 0.68f),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
        modifier =
            modifier
                .fillMaxWidth()
                .pressScale(interaction, pressedScale = 0.98f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Crown medallion.
            Box(
                modifier =
                    Modifier
                        .size(medallionSize)
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    listOf(HomeTheme.premiumCrownTop, HomeTheme.premiumCrownBottom),
                                ),
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                HomeIcon(
                    kind = HomeIconKind.CROWN,
                    tint = Color.White,
                    modifier = Modifier.size(crownSize),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.premium_title),
                    style = HomeTheme.premiumTitleStyle,
                    color = HomeTheme.premiumTitle,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.home_premium_subtitle),
                    style = HomeTheme.premiumBodyStyle,
                    color = HomeTheme.premiumBody,
                    maxLines = 2,
                )
            }
            UpgradePill(compact = compact)
        }
    }
}

@Composable
private fun UpgradePill(compact: Boolean = false) {
    // Rich gold worthy of the premium promise: deep gold gradient with dark
    // plum glyph + label for contrast.
    Box(
        modifier =
            Modifier
                .background(
                    brush =
                        Brush.verticalGradient(
                            listOf(HomeTheme.premiumCrownTop, HomeTheme.premiumCrownBottom),
                        ),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 14.dp, vertical = if (compact) 6.dp else 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HomeIcon(
                kind = HomeIconKind.CROWN,
                tint = HomeTheme.premiumTitle,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(R.string.home_premium_upgrade),
                style = HomeTheme.premiumUpgradeStyle,
                color = HomeTheme.premiumTitle,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact UPGRADE pill for the home screen's top premium row. Tapping opens
 * premium; the pill announces itself with the premium title for TalkBack.
 */
@Composable
fun PremiumPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val label = stringResource(R.string.premium_title)
    Box(
        modifier =
            modifier
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = null, onClickLabel = label, onClick = onClick),
    ) {
        UpgradePill(compact = true)
    }
}
