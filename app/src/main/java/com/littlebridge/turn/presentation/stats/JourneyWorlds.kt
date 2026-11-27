package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.JourneyTheme

/** WORLDS — a hexagon badge grid covering all 20 worlds. */
@Composable
fun WorldProgressCard(state: StatsUiState) {
    var expanded by remember { mutableStateOf(false) }
    val currentWorldIndex = state.worlds.firstOrNull { it.solved < it.total }?.index ?: state.worlds.size
    JourneyCard(glowA = JourneyTheme.violet, glowB = JourneyTheme.cyan) {
        Column(modifier = Modifier.padding(JourneyTheme.cardPadding)) {
            SectionHeader(title = stringResource(R.string.stats_world_progress))
            Spacer(modifier = Modifier.height(14.dp))
            val visible = if (expanded) state.worlds else state.worlds.take(VISIBLE_WORLD_ROWS)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val hexSize = (((maxWidth - HEX_SPACING * (HEX_PER_ROW - 1)) / HEX_PER_ROW).coerceIn(40.dp, 64.dp))
                HexGrid(
                    worlds = visible,
                    currentWorldIndex = currentWorldIndex,
                    hexSize = hexSize,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            if (state.worldsCompleted > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = pluralStringResource(R.plurals.worlds_conquered, state.worldsCompleted, state.worldsCompleted),
                    style = JourneyTheme.label,
                    color = JourneyTheme.emerald,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            ViewAllWorldsButton(
                expanded = expanded,
                total = state.worlds.size,
                onClick = { expanded = !expanded },
            )
        }
    }
}

/** Hexagon badges, five per row, centered. */
@Composable
private fun HexGrid(
    worlds: List<WorldProgress>,
    currentWorldIndex: Int,
    hexSize: Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        worlds.chunked(HEX_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(HEX_SPACING)) {
                row.forEach { world -> WorldHexBadge(world, currentWorldIndex, hexSize) }
            }
        }
    }
}

/** One hexagon world badge: painted art when unlocked, lock when sealed, dimmed for coming-soon. */
@Composable
private fun WorldHexBadge(
    world: WorldProgress,
    currentWorldIndex: Int,
    size: Dp,
) {
    val locked = !world.comingSoon && world.index > currentWorldIndex && world.solved == 0
    // Fixed badge width: captions can never widen the item past hexSize, so
    // five-per-row math stays exact and edge badges are never cropped.
    Column(
        modifier = Modifier.width(size),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(size).clip(HexShape)) {
            if (world.comingSoon) {
                // Coming-soon: dimmed art teaser with a soft tint.
                Image(
                    painter = painterResource(journeyWorldArt(world.index - 1)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                )
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(50))
                            .background(JourneyTheme.violet.copy(alpha = 0.30f))
                            .border(1.dp, JourneyTheme.violet.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = size * 0.12f, vertical = size * 0.06f),
                ) {
                    Text(
                        text = stringResource(R.string.world_coming_soon_short),
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.90f),
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                    )
                }
            } else if (locked) {
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(listOf(JourneyTheme.lockedHexTop, JourneyTheme.lockedHexBottom)),
                            ),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_set_lock),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.Center).size(size * 0.38f),
                )
            } else {
                Image(
                    painter = painterResource(journeyWorldArt(world.index - 1)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(JourneyTheme.royalPurple.copy(alpha = 0.18f)),
                )
            }
            // Number chip.
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .size(size * 0.34f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "%02d".format(world.index),
                    style = JourneyTheme.ribbon,
                    color = JourneyTheme.royalPurple,
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        if (world.comingSoon) {
            Text(
                text = stringResource(R.string.world_coming_soon_short),
                style = JourneyTheme.label,
                color = JourneyTheme.textMuted,
                maxLines = 1,
            )
        } else {
            Text(
                text = "★ ${world.stars}/${world.maxStars}",
                style = JourneyTheme.label,
                color = if (locked) JourneyTheme.textMuted else JourneyTheme.starGold,
                maxLines = 1,
            )
        }
    }
}

/** "VIEW ALL 20 WORLDS" expander pill. */
@Composable
private fun ViewAllWorldsButton(
    expanded: Boolean,
    total: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(JourneyTheme.royalPurple.copy(alpha = 0.10f))
                .clickable(onClick = onClick)
                .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text =
                if (expanded) {
                    stringResource(R.string.stats_show_less)
                } else {
                    stringResource(R.string.stats_view_all_worlds, total)
                },
            style = JourneyTheme.ribbon,
            color = JourneyTheme.royalPurple,
            textAlign = TextAlign.Center,
        )
    }
}

/** Pointy-top hexagon used by the world badges. */
internal object HexShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline =
        Outline.Generic(
            Path().apply {
                val w = size.width
                val h = size.height
                moveTo(w / 2f, 0f)
                lineTo(w, h * 0.25f)
                lineTo(w, h * 0.75f)
                lineTo(w / 2f, h)
                lineTo(0f, h * 0.75f)
                lineTo(0f, h * 0.25f)
                close()
            },
        )
}

private const val VISIBLE_WORLD_ROWS = 10
private const val HEX_PER_ROW = 5
private val HEX_SPACING = 6.dp
