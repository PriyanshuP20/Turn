package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.PlayBottom
import com.littlebridge.turn.ui.theme.PlayTop
import com.littlebridge.turn.ui.theme.Snow

/** Glyph drawn in a feature row's icon container. */
enum class UpdateFeatureIcon { STAR, SPEED, SHIELD }

/** One row of the update highlights card. */
data class UpdateFeatureItem(
    val title: String,
    val subtitle: String?,
    val icon: UpdateFeatureIcon,
    val accentTop: Color,
    val accentBottom: Color,
)

/**
 * Premium highlights card — a rounded glass surface where every update
 * perk gets its own accent-colored icon and a subtle check indicator.
 */
@Composable
fun UpdateFeatureCard(
    items: List<UpdateFeatureItem>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = UpdateSheetTokens.CardShape,
        color = UpdateSheetTokens.CardSurface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, UpdateSheetTokens.CardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items.forEach { UpdateFeatureRow(it) }
        }
    }
}

@Composable
private fun UpdateFeatureRow(item: UpdateFeatureItem) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                item.accentTop.copy(alpha = 0.30f),
                                item.accentBottom.copy(alpha = 0.18f),
                            ),
                        ),
                    ).border(1.dp, item.accentTop.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            UpdateFeatureGlyph(
                icon = item.icon,
                accent = item.accentTop,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style =
                    MaterialTheme.typography.bodyMedium.copy(
                        color = Snow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    ),
            )
            if (item.subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = item.subtitle,
                    style =
                        MaterialTheme.typography.bodySmall.copy(
                            color = Mist.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        ),
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Check indicator in the row's accent gradient.
        Box(
            modifier =
                Modifier
                    .size(22.dp)
                    .clip(UpdateSheetTokens.PillShape)
                    .background(
                        Brush.verticalGradient(listOf(item.accentTop, item.accentBottom)),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(11.dp)) {
                drawPath(
                    path =
                        Path().apply {
                            moveTo(size.width * 0.15f, size.height * 0.52f)
                            lineTo(size.width * 0.38f, size.height * 0.75f)
                            lineTo(size.width * 0.85f, size.height * 0.25f)
                        },
                    color = Snow,
                    style =
                        Stroke(
                            width = size.width * 0.14f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                )
            }
        }
    }
}

@Composable
private fun UpdateFeatureGlyph(
    icon: UpdateFeatureIcon,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    when (icon) {
        UpdateFeatureIcon.STAR -> {
            Canvas(modifier = modifier) {
                drawFourPointStar(
                    c = Offset(size.width / 2f, size.height / 2f),
                    outer = size.minDimension * 0.48f,
                    inner = size.minDimension * 0.19f,
                    color = Snow,
                )
            }
        }

        UpdateFeatureIcon.SPEED -> {
            Canvas(modifier = modifier) {
                val inset = size.minDimension * 0.10f
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                drawArc(
                    Snow,
                    startAngle = 150f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(size.width * 0.10f, cap = StrokeCap.Round),
                )
                drawLine(
                    Snow,
                    start = Offset(size.width * 0.5f, size.height * 0.55f),
                    end = Offset(size.width * 0.72f, size.height * 0.33f),
                    strokeWidth = size.width * 0.09f,
                    cap = StrokeCap.Round,
                )
                drawCircle(accent, size.width * 0.08f, Offset(size.width * 0.5f, size.height * 0.55f))
            }
        }

        UpdateFeatureIcon.SHIELD -> {
            Canvas(modifier = modifier) {
                val w = size.width
                val h = size.height
                val shield =
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.06f)
                        lineTo(w * 0.88f, h * 0.20f)
                        lineTo(w * 0.88f, h * 0.50f)
                        cubicTo(w * 0.88f, h * 0.74f, w * 0.70f, h * 0.88f, w * 0.5f, h * 0.95f)
                        cubicTo(w * 0.30f, h * 0.88f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.50f)
                        lineTo(w * 0.12f, h * 0.20f)
                        close()
                    }
                drawPath(shield, accent.copy(alpha = 0.35f))
                drawPath(shield, Snow, style = Stroke(w * 0.09f, join = StrokeJoin.Round))
                drawPath(
                    Path().apply {
                        moveTo(w * 0.34f, h * 0.50f)
                        lineTo(w * 0.46f, h * 0.62f)
                        lineTo(w * 0.68f, h * 0.38f)
                    },
                    Snow,
                    style = Stroke(w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/**
 * Version comparison card — "Your version" flowing to "Latest version"
 * through a small transition indicator, with the latest side crowned by
 * a gradient NEW pill.
 */
@Composable
fun VersionComparisonCard(
    currentVersionName: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = UpdateSheetTokens.CardSurface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, PlayTop.copy(alpha = 0.22f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.update_version_current).uppercase(),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            color = Mist.copy(alpha = 0.55f),
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "v$currentVersionName",
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            color = Snow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        ),
                )
            }

            // Transition indicator.
            Box(
                modifier =
                    Modifier
                        .size(30.dp)
                        .clip(UpdateSheetTokens.PillShape)
                        .background(PlayTop.copy(alpha = 0.12f))
                        .border(1.dp, PlayTop.copy(alpha = 0.25f), UpdateSheetTokens.PillShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val w = size.width
                    val h = size.height
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.18f, h * 0.5f)
                            lineTo(w * 0.78f, h * 0.5f)
                            moveTo(w * 0.55f, h * 0.24f)
                            lineTo(w * 0.80f, h * 0.5f)
                            lineTo(w * 0.55f, h * 0.76f)
                        },
                        color = Snow.copy(alpha = 0.85f),
                        style =
                            Stroke(
                                width = w * 0.14f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.update_version_latest).uppercase(),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            color = Mist.copy(alpha = 0.55f),
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier =
                        Modifier
                            .clip(UpdateSheetTokens.PillShape)
                            .background(Brush.horizontalGradient(listOf(PlayTop, PlayBottom)))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.update_version_new).uppercase(),
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                color = Snow,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                            ),
                    )
                }
            }
        }
    }
}
