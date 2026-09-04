package com.littlebridge.turn.data.backend

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * Loads a world asset image from the backend URL, falling back to a
 * local drawable resource if the backend URL is null or fails to load.
 *
 * Used for world banners and backgrounds that can be dynamically
 * configured via the admin dashboard. World asset URLs are preloaded
 * at startup via [BackendPreloader] and read from cache at render time.
 *
 * @param backendUrl Optional URL from the backend (e.g. bannerUrl, backgroundUrl)
 * @param localDrawableRes Local drawable resource ID to use as fallback
 * @param contentDescription Accessibility description
 * @param modifier Modifier for the image
 * @param fallback Optional composable to render if both URL and drawable are null
 */
@Composable
fun BackendAssetImage(
    backendUrl: String?,
    localDrawableRes: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable (() -> Unit)? = null,
) {
    var useBackend by remember(backendUrl) { mutableStateOf(!backendUrl.isNullOrBlank()) }

    if (useBackend && !backendUrl.isNullOrBlank()) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(backendUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            onError = { useBackend = false },
        )
    } else if (localDrawableRes != null) {
        Image(
            painter = painterResource(localDrawableRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else if (fallback != null) {
        fallback()
    }
}

data class WorldAssets(
    val bannerUrl: String?,
    val backgroundUrl: String?,
)
