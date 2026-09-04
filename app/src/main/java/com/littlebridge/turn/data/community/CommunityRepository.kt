package com.littlebridge.turn.data.community

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.backend.BackendClient
import com.littlebridge.turn.data.backend.BackendCommunityRepository
import com.littlebridge.turn.domain.model.Level
import kotlinx.serialization.json.Json

/**
 * Community levels (task 5.7): upload, browse, like, and rate
 * user-created puzzles. Backed by the Render backend API.
 *
 * Replaces the previous Firestore implementation. Firebase remains
 * for auth, cloud sync, remote config, analytics, and crashlytics.
 *
 * All calls are guarded — with no backend reachable the repository
 * returns empty lists and uploads are no-ops.
 */
data class CommunityLevel(
    val id: String,
    val name: String,
    val authorName: String,
    val authorUid: String,
    val likes: Int,
    val difficulty: Double,
    val levelJson: String,
    val uploadedAt: Long,
    val likedByYou: Boolean,
) {
    /** Deserialize the embedded Level. */
    fun toLevel(): Level? =
        runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString(Level.serializer(), levelJson)
        }.getOrNull()
}

class CommunityRepository(
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
    private val backendClient: BackendClient = BackendClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val backend = BackendCommunityRepository(backendClient, authRepository, analytics)

    /** Upload a custom level to the community. */
    suspend fun uploadLevel(
        level: Level,
        name: String,
    ): Boolean = backend.uploadLevel(level, name)

    /** Browse community levels by sort order. */
    suspend fun browse(
        sort: SortOrder = SortOrder.TRENDING,
        limit: Int = 50,
    ): List<CommunityLevel> = backend.browse(sort, limit)

    /** Get a specific community level by ID. */
    suspend fun getLevel(levelId: String): CommunityLevel? = backend.getLevel(levelId)

    /** Toggle like on a community level. */
    suspend fun toggleLike(levelId: String): Boolean = backend.toggleLike(levelId)

    /** Rate a community level's difficulty (1-5). */
    suspend fun rateDifficulty(
        levelId: String,
        rating: Int,
    ) {
        backend.rateDifficulty(levelId, rating)
    }

    /** Get levels by a specific author. */
    suspend fun getLevelsByAuthor(uid: String): List<CommunityLevel> =
        backend.getLevelsByAuthor(uid)

    /** Delete a community level (only by author). */
    suspend fun deleteLevel(levelId: String): Boolean = backend.deleteLevel(levelId)
}

enum class SortOrder { TRENDING, NEWEST, BEST }
