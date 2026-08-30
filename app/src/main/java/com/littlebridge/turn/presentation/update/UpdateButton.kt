package com.littlebridge.turn.presentation.update

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.Violet

/** Shared update button used by both force and soft update UIs. */
@Composable
fun UpdateButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isPrimary: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isPrimary) Violet.copy(alpha = if (enabled) 0.9f else 0.4f) else Color.Transparent,
        border = if (!isPrimary) BorderStroke(1.dp, OutlineSoft) else null,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isPrimary) Snow else Mist,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 20.dp),
        )
    }
}
