package com.littlebridge.turn.presentation.game.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

/**
 * The game's full-screen background.
 *
 * Uses the raw fantasy artwork `res/drawable-nodpi/game_bg_fantasy.*`
 * full-screen (cropped) when it exists in the project. Until that file is
 * added, a quiet dark gradient keeps the screen presentable. A soft vignette
 * keeps the HUD readable over the art.
 */
@Composable
fun GameBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val artId =
        remember {
            context.resources.getIdentifier("game_bg_fantasy", "drawable", context.packageName)
        }
    Box(modifier = modifier.fillMaxSize()) {
        if (artId != 0) {
            Image(
                painter =
                    androidx.compose.ui.res
                        .painterResource(artId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            listOf(Color(0xFF171238), Color(0xFF241A4D), Color(0xFF120B28)),
                        ),
                )
            }
        }
        // Soft vignette keeps HUD text readable over the art.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush =
                    Brush.radialGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.38f)),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = size.width * 0.85f,
                    ),
            )
        }
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            content()
        }
    }
}
