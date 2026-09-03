package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.JourneyTheme

/** DRIVE — daily streak with flame mascot, best tally and the week strip. */
@Composable
internal fun StreakCard(state: StatsUiState) {
    val shape = RoundedCornerShape(JourneyTheme.cardCorner)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = JourneyTheme.flameOrange.copy(alpha = 0.20f),
                    spotColor = JourneyTheme.flameOrange.copy(alpha = 0.26f),
                )
                .background(
                    brush = Brush.verticalGradient(listOf(JourneyTheme.streakTop, JourneyTheme.streakBottom)),
                )
                .border(1.dp, JourneyTheme.streakBorder, shape),
    ) {
        CardGlowBackdrop(
            accentA = JourneyTheme.flameOrange,
            accentB = JourneyTheme.flameCoral,
            modifier = Modifier.matchParentSize(),
        )
        Column(modifier = Modifier.padding(JourneyTheme.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FlameMascot(modifier = Modifier.size(58.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.stats_streak, state.streakCurrent),
                        style = JourneyTheme.rankTitle,
                        color = JourneyTheme.streakTitle,
                    )
                    Text(
                        text = stringResource(R.string.stats_best_streak, state.streakBest, state.dailiesPlayed),
                        style = JourneyTheme.body,
                        color = JourneyTheme.textSecondary,
                    )
                }
                Text(
                    text = stringResource(R.string.stats_week_dailies),
                    style = JourneyTheme.label,
                    color = JourneyTheme.streakTitle,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(104.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                state.weekCompleted.forEachIndexed { index, done ->
                    val isToday = index == state.weekCompleted.lastIndex
                    WeekDot(done = done, isToday = isToday)
                }
            }
        }
    }
}

/** One day of the weekly strip: filled / today-ring / upcoming. */
@Composable
private fun WeekDot(
    done: Boolean,
    isToday: Boolean,
) {
    val size = 22.dp
    Box(
        modifier =
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    when {
                        done -> Brush.verticalGradient(listOf(JourneyTheme.flameYellow, JourneyTheme.flameOrange))
                        else -> Brush.verticalGradient(listOf(Color.White, Color.White))
                    },
                )
                .border(
                    width = if (isToday && !done) 2.dp else 1.dp,
                    color =
                        when {
                            done -> JourneyTheme.flameOrange
                            isToday -> JourneyTheme.royalPurple
                            else -> JourneyTheme.streakBorder
                        },
                    shape = CircleShape,
                ),
    )
}

/** Cute flame mascot — flat storybook vector, drawn in one pass. */
@Composable
internal fun FlameMascot(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val bulbR = w * 0.30f
        val bulbCy = h * 0.60f

        // Warm glow behind the flame.
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(JourneyTheme.flameOrange.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(cx, bulbCy),
                ),
            radius = w * 0.52f,
            center = Offset(cx, bulbCy),
        )

        // Outer flame — teardrop with a leaning tip.
        val tipX = cx + w * 0.10f
        val tipY = h * 0.06f
        val body =
            Path().apply {
                moveTo(tipX, tipY)
                quadraticTo(cx - w * 0.46f, h * 0.36f, cx - bulbR * 0.95f, bulbCy + bulbR * 0.25f)
                quadraticTo(cx - bulbR * 1.08f, bulbCy + bulbR * 1.05f, cx, bulbCy + bulbR * 1.05f)
                quadraticTo(cx + bulbR * 1.08f, bulbCy + bulbR * 1.05f, cx + bulbR * 0.95f, bulbCy + bulbR * 0.25f)
                quadraticTo(cx + w * 0.56f, h * 0.32f, tipX, tipY)
                close()
            }
        drawPath(
            path = body,
            brush =
                Brush.verticalGradient(
                    listOf(JourneyTheme.flameYellow, JourneyTheme.flameOrange),
                    startY = tipY,
                    endY = bulbCy + bulbR,
                ),
        )

        // Inner core.
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE9B8), JourneyTheme.flameYellow),
                    center = Offset(cx - bulbR * 0.1f, bulbCy + bulbR * 0.25f),
                ),
            radius = bulbR * 0.72f,
            center = Offset(cx - bulbR * 0.1f, bulbCy + bulbR * 0.25f),
        )

        // Face.
        val eye = Color(0xFF5A3A28)
        drawCircle(eye, bulbR * 0.10f, Offset(cx - bulbR * 0.34f, bulbCy - bulbR * 0.02f))
        drawCircle(eye, bulbR * 0.10f, Offset(cx + bulbR * 0.30f, bulbCy - bulbR * 0.02f))
        drawArc(
            color = eye,
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - bulbR * 0.34f, bulbCy + bulbR * 0.02f),
            size = Size(bulbR * 0.68f, bulbR * 0.5f),
            style = Stroke(width = bulbR * 0.09f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
    }
}
