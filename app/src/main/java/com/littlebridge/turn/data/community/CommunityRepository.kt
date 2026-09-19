package com.littlebridge.turn.data.community

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.domain.model.Level
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

/**
 * Community levels (task 5.7): upload, browse, and like user-created
 * puzzles. Stored in Firestore `community_levels` collection.
 *
 * Collection: `community_levels/{levelId}`
 *   - levelJson: serialized Level
 *   - authorUid: uploader's UID
 *   - authorName: uploader's display name
 *   - name: level name
 *   - likes: like count
 *   - uploadedAt: timestamp
 *   - difficulty: player-rated difficulty (1-5, average)
 *
 * Subcollection: `community_levels/{levelId}/likes/{uid}`
 *   - Tracks which users have liked a level.
 *
 * All calls are guarded — with no backend configured the repository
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
) {
    private val firestore by lazy {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    /** Upload a custom level to the community. */
    suspend fun uploadLevel(
        level: Level,
        name: String,
    ): Boolean {
        val db = firestore ?: return false
        val uid = authRepository.currentUid() ?: return false
        // Enforce playability at the repository too — the editor gates this,
        // but anything reaching the community must be a real, solvable level.
        val valid =
            runCatching {
                com.littlebridge.turn.domain.validator.LevelValidator()
                    .validate(level.copy(id = "upload").toGameState()).valid
            }.getOrDefault(false)
        if (!valid) return false
        val levelJson =
            runCatching {
                Json.encodeToString(Level.serializer(), level)
            }.getOrNull() ?: return false

        val docRef = db.collection("community_levels").document()
        return runCatching {
            docRef.set(
                mapOf(
                    "id" to docRef.id,
                    "name" to name,
                    "authorUid" to uid,
                    "authorName" to (authRepository.currentDisplayName() ?: "Player"),
                    "levelJson" to levelJson,
                    "likes" to 0,
                    "difficulty" to 0.0,
                    "uploadedAt" to System.currentTimeMillis(),
                ),
            ).await()
            analytics.log(AnalyticsEvents.COMMUNITY_UPLOAD, mapOf("level_id" to docRef.id, "name" to name))
            true
        }.getOrDefault(false)
    }

    /** Browse community levels by sort order. */
    suspend fun browse(
        sort: SortOrder = SortOrder.TRENDING,
        limit: Int = 50,
    ): List<CommunityLevel> {
        val db = firestore ?: return emptyList()
        val myUid = authRepository.currentUid()
        return runCatching {
            val query =
                when (sort) {
                    SortOrder.TRENDING ->
                        db.collection("community_levels")
                            .orderBy("likes", Query.Direction.DESCENDING)
                            .limit(limit.toLong())
                    SortOrder.NEWEST ->
                        db.collection("community_levels")
                            .orderBy("uploadedAt", Query.Direction.DESCENDING)
                            .limit(limit.toLong())
                    SortOrder.BEST ->
                        db.collection("community_levels")
                            .orderBy("difficulty", Query.Direction.ASCENDING)
                            .limit(limit.toLong())
                }
            val snapshot = query.get().await()
            snapshot.documents.mapNotNull { doc ->
                val levelId = doc.id
                val likedByYou =
                    if (myUid != null) {
                        runCatching {
                            doc.reference.collection("likes").document(myUid).get().await().exists()
                        }.getOrDefault(false)
                    } else {
                        false
                    }
                CommunityLevel(
                    id = levelId,
                    name = doc.getString("name") ?: "Untitled",
                    authorName = doc.getString("authorName") ?: "Player",
                    authorUid = doc.getString("authorUid") ?: "",
                    likes = (doc.getLong("likes") ?: 0L).toInt(),
                    difficulty = (doc.getDouble("difficulty") ?: 0.0),
                    levelJson = doc.getString("levelJson") ?: "",
                    uploadedAt = (doc.getLong("uploadedAt") ?: 0L),
                    likedByYou = likedByYou,
                )
            }
        }.getOrDefault(emptyList())
    }

    /** Toggle like on a community level. */
    suspend fun toggleLike(levelId: String): Boolean {
        val db = firestore ?: return false
        val uid = authRepository.currentUid() ?: return false
        val levelRef = db.collection("community_levels").document(levelId)
        val likeRef = levelRef.collection("likes").document(uid)
        return runCatching {
            val batch = db.batch()
            val existing = likeRef.get().await()
            val liked: Boolean
            if (existing.exists()) {
                batch.delete(likeRef)
                batch.update(levelRef, "likes", com.google.firebase.firestore.FieldValue.increment(-1))
                liked = false
            } else {
                batch.set(likeRef, mapOf("uid" to uid, "likedAt" to System.currentTimeMillis()))
                batch.update(levelRef, "likes", com.google.firebase.firestore.FieldValue.increment(1))
                liked = true
            }
            batch.commit().await()
            analytics.log(AnalyticsEvents.COMMUNITY_LIKE, mapOf("level_id" to levelId, "liked" to liked))
            true
        }.getOrDefault(false)
    }

    /** Rate a community level's difficulty (1-5). */
    suspend fun rateDifficulty(
        levelId: String,
        rating: Int,
    ) {
        val db = firestore ?: return
        val uid = authRepository.currentUid() ?: return
        val levelRef = db.collection("community_levels").document(levelId)
        runCatching {
            levelRef.collection("ratings").document(uid).set(
                mapOf("uid" to uid, "rating" to rating.coerceIn(1, 5)),
            ).await()
            // Aggregate into the level doc so the BEST sort has data — the
            // rules allow counter-only updates by any signed-in player.
            val average =
                levelRef.collection("ratings").get().await()
                    .documents.mapNotNull { it.getLong("rating") }
                    .average()
            if (!average.isNaN()) {
                levelRef.update("difficulty", average).await()
            }
            analytics.log(AnalyticsEvents.COMMUNITY_RATE, mapOf("level_id" to levelId, "rating" to rating.coerceIn(1, 5)))
        }
    }
}

enum class SortOrder { TRENDING, NEWEST, BEST }
