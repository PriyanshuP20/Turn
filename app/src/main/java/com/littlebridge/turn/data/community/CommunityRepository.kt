package com.littlebridge.turn.data.community

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.domain.model.Level
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import java.util.Date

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

class CommunityRepository internal constructor(
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
    private val firestoreProvider: () -> FirebaseFirestore?,
    private val browseSource: suspend (FirebaseFirestore?, SortOrder, Int) -> QuerySnapshot?,
) {
    /** Production wiring; the injected constructor above is the test seam. */
    constructor(
        authRepository: AuthRepository,
        analytics: Analytics,
    ) : this(
        authRepository,
        analytics,
        { runCatching { FirebaseFirestore.getInstance() }.getOrNull() },
        { db, sort, limit -> queryCommunityLevels(db, sort, limit) },
    )

    private val firestore by lazy { firestoreProvider() }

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
                    // Safe defaults required by the rules: clients cannot
                    // seed a level with fabricated likes or a high rating.
                    "likes" to 0,
                    "difficulty" to 0.0,
                    "ratingSum" to 0,
                    "ratingCount" to 0,
                    "uploadedAt" to FieldValue.serverTimestamp(),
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
        val myUid = authRepository.currentUid()
        return runCatching {
            val snapshot = browseSource(firestore, sort, limit) ?: return@runCatching emptyList()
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
                    uploadedAt = readUploadedAt(doc),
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
            // Like doc and counter move in one transaction: the rules require
            // the doc's presence/absence to match the increment/decrement.
            val liked =
                db.runTransaction { tx ->
                    val existing = tx.get(likeRef)
                    if (existing.exists()) {
                        tx.delete(likeRef)
                        tx.update(levelRef, "likes", FieldValue.increment(-1))
                        false
                    } else {
                        tx.set(
                            likeRef,
                            mapOf("uid" to uid, "likedAt" to FieldValue.serverTimestamp()),
                        )
                        tx.update(levelRef, "likes", FieldValue.increment(1))
                        true
                    }
                }.await()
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
        val safeRating = rating.coerceIn(1, 5)
        val levelRef = db.collection("community_levels").document(levelId)
        val ratingRef = levelRef.collection("ratings").document(uid)
        runCatching {
            // Sum/count move in the same transaction as the caller's rating
            // doc. Rules verify the delta and derive difficulty from it, so
            // a client cannot post an arbitrary average.
            db.runTransaction { tx ->
                val level = tx.get(levelRef)
                val previous = tx.get(ratingRef)
                val previousRating = if (previous.exists()) previous.getLong("rating")?.toInt() else null
                val sumBefore = (level.getLong("ratingSum") ?: 0L).toDouble()
                val countBefore = (level.getLong("ratingCount") ?: 0L).toInt()
                val delta = safeRating - (previousRating ?: 0)
                val newSum = sumBefore + delta
                val newCount = countBefore + if (previousRating == null) 1 else 0
                tx.set(ratingRef, mapOf("uid" to uid, "rating" to safeRating))
                tx.update(
                    levelRef,
                    mapOf(
                        "ratingSum" to FieldValue.increment(delta.toLong()),
                        "ratingCount" to FieldValue.increment(if (previousRating == null) 1L else 0L),
                        "difficulty" to if (newCount > 0) newSum / newCount else 0.0,
                    ),
                )
            }.await()
            analytics.log(AnalyticsEvents.COMMUNITY_RATE, mapOf("level_id" to levelId, "rating" to safeRating))
        }
    }

    /**
     * Reads the server timestamp written by [uploadLevel], tolerating legacy
     * client-clock values and Date-backed snapshots.
     */
    private fun readUploadedAt(doc: DocumentSnapshot): Long =
        when (val value = doc.get("uploadedAt")) {
            is Timestamp -> value.toDate().time
            is Date -> value.time
            is Number -> value.toLong()
            else -> 0L
        }

    companion object {
        private suspend fun queryCommunityLevels(
            db: FirebaseFirestore?,
            sort: SortOrder,
            limit: Int,
        ): QuerySnapshot? {
            db ?: return null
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
            return query.get().await()
        }
    }
}

enum class SortOrder { TRENDING, NEWEST, BEST }
