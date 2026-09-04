package com.littlebridge.turn.data.backend

import com.littlebridge.turn.data.auth.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * HTTP client wrapper for the Render backend.
 *
 * Handles:
 * - JSON serialization/deserialization via kotlinx.serialization
 * - Firebase ID token injection for authenticated endpoints
 * - Timeouts and error handling
 * - All calls are guarded — network failures return null or empty
 *
 * Usage:
 *   val response = backendClient.get("/health")
 *   val response = backendClient.postAuthed("/daily-scores/20000", bodyJson, authRepository)
 */
class BackendClient(
    private val client: OkHttpClient = defaultClient(),
) {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()

        private fun defaultClient(): OkHttpClient =
            OkHttpClient.Builder()
                .connectTimeout(BackendConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(BackendConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(BackendConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
    }

    /** GET request (no auth). Returns response body string or null on failure. */
    suspend fun get(path: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        }.getOrNull()
    }

    /** POST request with JSON body (no auth). Returns response body string or null. */
    suspend fun post(path: String, body: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .post(body.toRequestBody(JSON_MEDIA_TYPE))
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        }.getOrNull()
    }

    /** PUT request with JSON body (no auth). Returns response body string or null. */
    suspend fun put(path: String, body: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .put(body.toRequestBody(JSON_MEDIA_TYPE))
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        }.getOrNull()
    }

    /** DELETE request (no auth). Returns true on success. */
    suspend fun delete(path: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .delete()
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        }.getOrDefault(false)
    }

    /** POST request with Firebase ID token auth. Returns response body string or null. */
    suspend fun postAuthed(
        path: String,
        body: String,
        authRepository: AuthRepository,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val token = authRepository.getIdToken() ?: return@runCatching null
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .post(body.toRequestBody(JSON_MEDIA_TYPE))
                .header("Authorization", "Bearer $token")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        }.getOrNull()
    }

    /** DELETE request with Firebase ID token auth. Returns true on success. */
    suspend fun deleteAuthed(
        path: String,
        authRepository: AuthRepository,
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val token = authRepository.getIdToken() ?: return@runCatching false
            val request = Request.Builder()
                .url("${BackendConfig.apiUrl}$path")
                .delete()
                .header("Authorization", "Bearer $token")
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        }.getOrDefault(false)
    }

    /** Inline reified JSON deserialization helper. */
    inline fun <reified T> decode(response: String?): T? =
        response?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    /** Inline reified JSON serialization helper. */
    inline fun <reified T> encode(value: T): String =
        json.encodeToString(kotlinx.serialization.serializer<T>(), value)
}
