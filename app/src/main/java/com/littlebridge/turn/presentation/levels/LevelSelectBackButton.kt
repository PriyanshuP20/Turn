package com.littlebridge.turn.presentation.levels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.ui.theme.MapTheme
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/**
 * The icon-only map back button. Kept in its own file so accessibility
 * semantics can be asserted directly without widening [MapTopBar]'s
 * detekt-baselined signature.
 */
@Composable
internal fun MapBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = rememberPressInteraction()
    val backDescription = stringResource(R.string.cd_back)
    Surface(
        shape = CircleShape,
        color = MapTheme.headerBubble.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier =
            modifier
                .size(48.dp)
                .pressScale(interaction, pressedScale = 0.9f),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onBack,
                    )
                    .semantics {
                        // The chevron is drawn on a Canvas — name the target
                        // on the very node that carries the click action.
                        contentDescription = backDescription
                        role = Role.Button
                    },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                drawPath(
                    path =
                        Path().apply {
                            moveTo(w * 0.62f, h * 0.14f)
                            lineTo(w * 0.26f, h * 0.5f)
                            lineTo(w * 0.62f, h * 0.86f)
                        },
                    color = MapTheme.textPrimary,
                    style =
                        Stroke(
                            width = w * 0.14f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                )
            }
        }
    }
}
