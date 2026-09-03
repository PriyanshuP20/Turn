package com.littlebridge.turn.presentation.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.JourneyTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/** One stat tile's content: label, accent, icon and the live value. */
private class StatSpec(
    val label: String,
    val accent: Color,
    val iconRes: Int,
    val value: @Composable () -> Unit,
)

/** CRAFT — four signature stats, each with its own accent identity. */
@Composable
internal fun StatsGrid(state: StatsUiState) {
    val tiles =
        listOf(
            StatSpec(
                label = stringResource(R.string.stat_turns_taken),
                accent = JourneyTheme.royalPurple,
                iconRes = R.drawable.ic_stat_turns,
            ) {
                CountUpText(target = state.totalTurns, style = JourneyTheme.tileNumber, color = JourneyTheme.textPrimary)
            },
            StatSpec(
                label = stringResource(R.string.stat_endless_best),
                accent = JourneyTheme.emerald,
                iconRes = R.drawable.ic_stat_infinity,
            ) {
                CountUpText(target = state.endlessBest, style = JourneyTheme.tileNumber, color = JourneyTheme.textPrimary)
            },
            StatSpec(
                label = stringResource(R.string.stat_perfect_rate),
                accent = JourneyTheme.teal,
                iconRes = R.drawable.ic_stat_target,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CountUpText(target = state.perfectRate, style = JourneyTheme.tileNumber, color = JourneyTheme.teal)
                    Text(text = "%", style = JourneyTheme.label, color = JourneyTheme.teal)
                }
            },
            StatSpec(
                label = stringResource(R.string.stat_avg_turns),
                accent = JourneyTheme.orange,
                iconRes = R.drawable.ic_stat_bolt,
            ) {
                Text(
                    text = state.averageTurns?.toString() ?: stringResource(R.string.stat_empty),
                    style = JourneyTheme.tileNumber,
                    color = JourneyTheme.textPrimary,
                )
            },
        )
    BoxWithConstraints {
        if (maxWidth >= 340.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.forEach { spec -> StatTile(spec, Modifier.weight(1f)) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { spec -> StatTile(spec, Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** One compact stat tile: tinted icon disc, big number, small label. */
@Composable
private fun StatTile(
    spec: StatSpec,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier =
            modifier
                .shadow(10.dp, shape, ambientColor = spec.accent.copy(alpha = 0.16f), spotColor = spec.accent.copy(alpha = 0.22f))
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color.White, JourneyTheme.cardBottom)))
                .border(1.dp, JourneyTheme.cardBorder, shape),
    ) {
        CardGlowBackdrop(
            accentA = spec.accent,
            accentB = JourneyTheme.violet,
            modifier = Modifier.matchParentSize(),
        )
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Box(
                modifier =
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(spec.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(spec.iconRes),
                    contentDescription = null,
                    tint = spec.accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            spec.value()
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = spec.label,
                style = JourneyTheme.label,
                color = JourneyTheme.textSecondary,
                maxLines = 2,
            )
        }
    }
}

/**
 * ROTATION BALANCE — the clockwise/counter-clockwise energy ring. Tap the
 * ring to flip between the clockwise and counter-clockwise share; the active
 * side label lights up and the ring pulses on every flip.
 */
@Composable
internal fun RotationBalanceCard(
    state: StatsUiState,
    onRingTap: () -> Unit = {},
) {
    var showCounter by remember { mutableStateOf(false) }
    val pulse = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current
    val ringDescription = stringResource(R.string.stat_rotation_balance)
    val clockwiseShare = state.rotationBalance
    val activeShare =
        when {
            clockwiseShare == null -> null
            showCounter -> 100 - clockwiseShare
            else -> clockwiseShare
        }
    JourneyCard(glowA = JourneyTheme.cyan, glowB = JourneyTheme.magenta) {
        Column(modifier = Modifier.padding(JourneyTheme.cardPadding)) {
            SectionHeader(title = stringResource(R.string.stat_rotation_balance))
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RotationSideLabel(
                    label = stringResource(R.string.stat_clockwise),
                    count = state.clockwise,
                    active = !showCounter,
                    activeColor = JourneyTheme.royalPurple,
                    modifier = Modifier.weight(1f),
                )
                RotationRing(
                    activeShare = activeShare,
                    showCounter = showCounter,
                    pulse = pulse,
                    ringDescription = ringDescription,
                    onRingTap = {
                        onRingTap()
                        showCounter = !showCounter
                        if (!reducedMotion) {
                            scope.launch {
                                pulse.snapTo(1.07f)
                                pulse.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                            }
                        }
                    },
                )
                RotationSideLabel(
                    label = stringResource(R.string.stat_counter),
                    count = state.counterClockwise,
                    active = showCounter,
                    activeColor = JourneyTheme.magenta,
                    modifier = Modifier.weight(1f),
                    alignEnd = true,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/** One side of the rotation card: direction label + turn count. */
@Composable
private fun RotationSideLabel(
    label: String,
    count: Int,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        Text(
            text = label,
            style = JourneyTheme.label,
            color = if (active) activeColor else JourneyTheme.textMuted,
        )
        Text(
            text = "%,d".format(count),
            style = JourneyTheme.body,
            color = JourneyTheme.textSecondary,
        )
    }
}

/** The tappable energy ring with the active share in its glass center. */
@Composable
private fun RotationRing(
    activeShare: Int?,
    showCounter: Boolean,
    pulse: androidx.compose.animation.core.Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
    ringDescription: String,
    onRingTap: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(150.dp)
                .graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                }
                .clip(CircleShape)
                .clickable(onClick = onRingTap)
                .semantics {
                    role = Role.Button
                    contentDescription = ringDescription
                },
    ) {
        EnergyRing(modifier = Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = activeShare?.let { "$it%" } ?: stringResource(R.string.stat_empty),
                style = JourneyTheme.rankTitle,
                color = if (showCounter) JourneyTheme.magenta else JourneyTheme.royalPurple,
            )
            Text(
                text =
                    stringResource(
                        if (showCounter) R.string.stat_counter else R.string.stat_clockwise,
                    ),
                style = JourneyTheme.label,
                color = JourneyTheme.textSecondary,
            )
        }
    }
}

/** Flowing spectrum ring with layered glow, glass center — and a halo. */
@Composable
internal fun EnergyRing(modifier: Modifier = Modifier) {
    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "ring")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "ringSpin",
    )
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val stroke = size.minDimension * 0.16f
        val radius = (size.minDimension - stroke * 1.6f) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val arcTopLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)
        // Outer halo.
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(JourneyTheme.violet.copy(alpha = 0.30f), Color.Transparent),
                    center = center,
                ),
            radius = size.minDimension / 2f,
            center = center,
        )
        // Track.
        drawArc(
            color = JourneyTheme.cardTrack,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = stroke * 0.72f, cap = StrokeCap.Round),
        )
        // Spectrum ring — slowly flowing, with layered bloom.
        rotate(degrees = if (reducedMotion) 0f else spin) {
            drawSpectrumArc(arcTopLeft, arcSize, stroke)
        }
        // Glass center with a soft inner tint.
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(JourneyTheme.violet.copy(alpha = 0.08f), Color.Transparent),
                    center = center,
                ),
            radius = radius - stroke,
            center = center,
        )
        drawCircle(Color.White, radius = radius - stroke * 1.15f, center = center)
        drawCircle(
            Color.White.copy(alpha = 0.65f),
            radius = radius - stroke * 1.15f,
            center = center,
            style = Stroke(width = 1.5f),
        )
        // Orbiting sparkle riding the ring.
        val sparkleAngle = Math.toRadians((if (reducedMotion) 45f else spin + 45f).toDouble())
        drawSparkle(
            center =
                Offset(
                    center.x + cos(sparkleAngle).toFloat() * radius,
                    center.y + sin(sparkleAngle).toFloat() * radius,
                ),
            radius = stroke * 0.85f,
            color = Color.White.copy(alpha = 0.9f),
        )
    }
}

/** The spectrum ring drawn three times — wide bloom, mid bloom, crisp core. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpectrumArc(
    topLeft: Offset,
    arcSize: Size,
    stroke: Float,
) {
    listOf(
        Pair(2.6f, 0.14f),
        Pair(1.7f, 0.30f),
        Pair(1f, 1f),
    ).forEach { (widthFactor, alpha) ->
        drawArc(
            brush = Brush.sweepGradient(JourneyTheme.ringColors),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            alpha = alpha,
            style = Stroke(width = stroke * widthFactor, cap = StrokeCap.Round),
        )
    }
}
