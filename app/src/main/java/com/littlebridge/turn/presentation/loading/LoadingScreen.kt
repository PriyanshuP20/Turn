package com.littlebridge.turn.presentation.loading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.backend.BackendPreloader
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Snow

/**
 * Loading screen shown at app startup while backend data preloads.
 *
 * Fetches all static data (levels, characters, worlds, ad/premium config)
 * in parallel, then calls [onComplete] to proceed to the main app.
 *
 * If preload fails or times out, proceeds anyway with local fallbacks.
 */
@Composable
fun LoadingScreen(onComplete: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preloader = remember { context.turnApp.backendPreloader }
    val preloadState by preloader.state.collectAsState()

    LaunchedEffect(Unit) {
        preloader.preload()
    }

    // Navigate to main app when preload completes (success or failure)
    LaunchedEffect(preloadState) {
        if (preloadState is BackendPreloader.PreloadState.Ready ||
            preloadState is BackendPreloader.PreloadState.Failed
        ) {
            onComplete()
        }
    }

    val progress = when (preloadState) {
        is BackendPreloader.PreloadState.Loading ->
            (preloadState as BackendPreloader.PreloadState.Loading).progress
        BackendPreloader.PreloadState.Ready -> 1f
        else -> 0f
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        LoadingContent(progress = progress)
    }
}

@Composable
private fun LoadingContent(progress: Float) {
    // Animated spinning ball — same visual language as the game.
    // Uses infiniteRepeatable so it loops without spawning coroutines per frame.
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            ),
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(32.dp),
    ) {
        // Spinning ball
        Canvas(modifier = Modifier.size(72.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 8f
            drawCircle(
                color = Mint.copy(alpha = 0.15f),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = Mint,
                radius = radius,
                center = center,
                style = Stroke(width = 4f, cap = StrokeCap.Round),
            )
            // Ball dot
            val angle = rotation.value * (Math.PI.toFloat() / 180f)
            val dotX = center.x + radius * kotlin.math.cos(angle)
            val dotY = center.y + radius * kotlin.math.sin(angle)
            drawCircle(
                color = Snow,
                radius = 8f,
                center = Offset(dotX, dotY),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "TURN",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 8.sp,
            color = Snow,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Loading...",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Snow.copy(alpha = 0.6f),
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Progress bar
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.size(width = 200.dp, height = 6.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val barWidth = size.width * progress.coerceIn(0f, 1f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Mint, Snow),
                        ),
                        size = androidx.compose.ui.geometry.Size(barWidth, size.height),
                    )
                }
            }
        }
    }
}
