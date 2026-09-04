package com.littlebridge.turn.data.backend

/**
 * Configuration for the Render backend API.
 *
 * The base URL can be overridden via BuildConfig field for different
 * build variants. Defaults to the production Render service.
 */
object BackendConfig {
    /** Base URL of the Render backend (no trailing slash). */
    const val BASE_URL: String = "https://turn-api-1oup.onrender.com"

    /** API path prefix. */
    private const val API_PREFIX = "/api"

    /** Full API base URL. */
    val apiUrl: String get() = "$BASE_URL$API_PREFIX"

    /** Request timeout in seconds. */
    const val TIMEOUT_SECONDS: Long = 15
}
