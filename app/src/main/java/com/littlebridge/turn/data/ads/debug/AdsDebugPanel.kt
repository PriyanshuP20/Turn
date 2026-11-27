package com.littlebridge.turn.data.ads.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement

/**
 * Debug diagnostics panel for ads (PRD §54 / B.15).
 *
 * Shows real-time state of:
 *  - Ads enabled/disabled
 *  - Consent status
 *  - Each placement's eligibility
 *  - Recent diagnostic entries (why ads were blocked)
 *
 * Only shown in debug builds or when explicitly triggered from Settings.
 */
@Composable
fun AdsDebugPanel() {
    val context = LocalContext.current
    val adsManager = remember { context.turnApp.adsManager }
    val config by adsManager.config.collectAsState()
    val diagnostics by adsManager.diagnostics().entries.collectAsState()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1A2E),
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = "Ads Debug Panel",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Global state
            DebugRow("Ads enabled", config.adsEnabled.toString())
            DebugRow("Consent", adsManager.consentManager().canRequestAds().toString())
            DebugRow("Premium", adsManager.eligibilityReason(AdPlacement.HOME_BOTTOM).name)

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Placements",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF8888AA),
                fontFamily = FontFamily.Monospace,
            )

            for (placement in AdPlacement.entries) {
                val reason = adsManager.eligibilityReason(placement)
                val color =
                    if (reason == com.littlebridge.turn.data.ads.core.AdEligibilityReason.ALLOWED) {
                        Color(0xFF4CAF50)
                    } else {
                        Color(0xFF8888AA)
                    }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = placement.name,
                        color = color,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = reason.name,
                        color = color,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Recent blocks (${diagnostics.size})",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF8888AA),
                fontFamily = FontFamily.Monospace,
            )

            diagnostics.takeLast(10).reversed().forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = entry.placement.name,
                        color = Color(0xFFFF6B6B),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = entry.reason,
                        color = Color(0xFFFF6B6B),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

@Composable
private fun DebugRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Color(0xFFAAAAFF),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun <T> remember(
    key: Any? = null,
    calculation: () -> T,
): T = androidx.compose.runtime.remember(key) { calculation() }
