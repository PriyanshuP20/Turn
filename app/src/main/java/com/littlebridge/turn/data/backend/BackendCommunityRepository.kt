package com.littlebridge.turn.data.backend

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.community.CommunityLevel
import com.littlebridge.turn.data.community.SortOrder
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.validator.LevelValidator
import kotlinx.serialization.json.Json

/**
 * Backend-backed community levels repository.
 *
 * Replaces the Firestore CommunityRepository for community level
 * upload, browse, like, and rate operations. Falls back gracefully
 * (returns empty lists / false) when the backend is unreachable.
 *
 * Level uploads are validated on-device via [LevelValidator] before
 * being sent to the backend, ensuring only solvable levels are shared.
 */
class BackendCommunityRepository(
    private val client: BackendClient,
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val validator = LevelValidator()

    /**
     * Upload a custom level to the community via backend.
     * Validates the level on-device first; returns false if invalid.
     */
    suspend fun uploadLevel(level: Level, name: String): Boolean {
        val uid = authRepository.currentUid() ?: return false

        // On-device validation before upload (PRD requirement).
        val gameState = runCatching { level.toGameState() }.getOrNull() ?: return false
        val validationResult = validator.validate(gameState)
        if (!validationResult.valid) return false

        val levelJson = runCatching {
            json.encodeToString(Level.serializer(), level)
        }.getOrNull() ?: return false

        val request = CommunityLevelUploadRequest(
            id = level.id.ifBlank { "community_${System.currentTimeMillis()}" },
            name = name,
            authorUid = uid,
            authorName = authRepository.currentDisplayName() ?: "Player",
            levelJson = levelJson,
        )

        val response = client.postAuthed(
            "/community-levels",
            client.encode(request),
            authRepository,
        )

        val success = response != null
        if (success) {
            analytics.log(AnalyticsEvents.COMMUNITY_UPLOAD, mapOf("name" to name))
        }
        return success
    }

    /** Browse community levels by sort order. */
    suspend fun browse(sort: SortOrder = SortOrder.TRENDING, limit: Int = 50): List<CommunityLevel> {
        val sortParam = when (sort) {
            SortOrder.TRENDING -> "trending"
            SortOrder.NEWEST -> "newest"
            SortOrder.BEST -> "best"
        }
        val response = client.get("/community-levels?sort=$sortParam&limit=$limit")
        val levels = client.decode<List<BackendCommunityLevel>>(response) ?: return emptyList()

        return levels.map { it.toCommunityLevel() }
    }

    /** Get a specific community level by ID. */
    suspend fun getLevel(levelId: String): CommunityLevel? {
        val response = client.get("/community-levels/$levelId")
        return client.decode<BackendCommunityLevel>(response)?.toCommunityLevel()
    }

    /** Toggle like on a community level. */
    suspend fun toggleLike(levelId: String): Boolean {
        val uid = authRepository.currentUid() ?: return false
        val body = client.encode(mapOf("uid" to uid))
        val response = client.postAuthed(
            "/community-levels/$levelId/likes",
            body,
            authRepository,
        )
        val success = response != null
        if (success) {
            analytics.log(AnalyticsEvents.COMMUNITY_LIKE, mapOf("level_id" to levelId))
        }
        return success
    }

    /** Rate a community level's difficulty (1-5). */
    suspend fun rateDifficulty(levelId: String, rating: Int): Boolean {
        val uid = authRepository.currentUid() ?: return false
        val request = RatingRequest(uid = uid, rating = rating.coerceIn(1, 5))
        val response = client.postAuthed(
            "/community-levels/$levelId/ratings",
            client.encode(request),
            authRepository,
        )
        val success = response != null
        if (success) {
            analytics.log(AnalyticsEvents.COMMUNITY_RATE, mapOf("level_id" to levelId, "rating" to rating))
        }
        return success
    }

    /** Get levels by a specific author. */
    suspend fun getLevelsByAuthor(uid: String): List<CommunityLevel> {
        val response = client.get("/community-levels/by-author/$uid")
        val levels = client.decode<List<BackendCommunityLevel>>(response) ?: return emptyList()
        return levels.map { it.toCommunityLevel() }
    }

    /** Delete a community level (only by author). */
    suspend fun deleteLevel(levelId: String): Boolean {
        val success = client.deleteAuthed("/community-levels/$levelId", authRepository)
        return success
    }

    private fun BackendCommunityLevel.toCommunityLevel(): CommunityLevel =
        CommunityLevel(
            id = id,
            name = name,
            authorName = authorName,
            authorUid = authorUid,
            likes = likes,
            difficulty = difficulty,
            levelJson = levelJson,
            uploadedAt = uploadedAt,
            likedByYou = likedByYou,
        )
}
