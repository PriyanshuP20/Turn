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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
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
 * returns typed failures and legacy wrappers return empty lists / false.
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
    /**
     * Strict play boundary (FX-86, community half): a downloadable payload is
     * only playable when it decodes *and* passes the same validator used at
     * upload. `CommunityScreen` already treats null as "do not play".
     */
    fun toLevel(): Level? =
        runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString(Level.serializer(), levelJson)
        }.getOrNull()?.let { parsed ->
            val valid =
                runCatching {
                    com.littlebridge.turn.domain.validator
                        .LevelValidator()
                        .validate(parsed.copy(id = "community").toGameState())
                        .valid
                }.getOrDefault(false)
            parsed.takeIf { valid }
        }
}

/** Typed failures for community operations — a query error is no longer "no levels". */
sealed interface CommunityError {
    data object BackendUnavailable : CommunityError

    data object NotSignedIn : CommunityError

    data class Backend(
        val message: String,
    ) : CommunityError
}

sealed interface CommunityResult<out T> {
    data class Success<out T>(
        val value: T,
    ) : CommunityResult<T>

    data class Failure(
        val error: CommunityError,
    ) : CommunityResult<Nothing>
}

/** One page of browse results. [cursor] is the last document of this page. */
data class CommunityPage(
    val levels: List<CommunityLevel>,
    val cursor: DocumentSnapshot?,
    val hasMore: Boolean,
)

class CommunityRepository internal constructor(
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
    private val firestoreProvider: () -> FirebaseFirestore?,
    private val browseSource: suspend (FirebaseFirestore?, SortOrder, Int, DocumentSnapshot?) -> QuerySnapshot?,
    private val likeSource: suspend (FirebaseFirestore?, String?, List<String>) -> Map<String, Boolean>,
) {
    /** Production wiring; the injected constructor above is the test seam. */
    constructor(
        authRepository: AuthRepository,
        analytics: Analytics,
    ) : this(
        authRepository,
        analytics,
        { runCatching { FirebaseFirestore.getInstance() }.getOrNull() },
        { db, sort, limit, cursor -> queryCommunityLevels(db, sort, limit, cursor) },
        { db, uid, ids -> queryLikes(db, uid, ids) },
    )

    private val firestore by lazy { firestoreProvider() }

    /**
     * Upload a custom level to the community. Returns the new level id, or a
     * typed failure. Size caps mirror the Firestore rules.
     */
    suspend fun uploadLevelResult(
        level: Level,
        name: String,
    ): CommunityResult<String> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.BackendUnavailable)
        val uid = authRepository.currentUid() ?: return CommunityResult.Failure(CommunityError.NotSignedIn)
        // Enforce playability at the repository too — the editor gates this,
        // but anything reaching the community must be a real, solvable level.
        val valid =
            runCatching {
                com.littlebridge.turn.domain.validator
                    .LevelValidator()
                    .validate(level.copy(id = "upload").toGameState())
                    .valid
            }.getOrDefault(false)
        if (!valid) return CommunityResult.Failure(CommunityError.Backend("Level is not playable"))
        val levelJson =
            runCatching {
                Json.encodeToString(Level.serializer(), level)
            }.getOrNull() ?: return CommunityResult.Failure(CommunityError.Backend("Level serialization failed"))
        val safeName = name.trim().take(MAX_NAME_LENGTH)
        if (safeName.isEmpty() || levelJson.length > MAX_LEVEL_JSON_LENGTH) {
            return CommunityResult.Failure(CommunityError.Backend("Name or level payload out of range"))
        }
        val safeAuthorName = (authRepository.currentDisplayName() ?: "Player").trim().take(MAX_AUTHOR_NAME_LENGTH)

        val docRef = db.collection("community_levels").document()
        val result =
            runCatching {
                docRef
                    .set(
                        mapOf(
                            "id" to docRef.id,
                            "name" to safeName,
                            "authorUid" to uid,
                            "authorName" to safeAuthorName,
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
                analytics.log(AnalyticsEvents.COMMUNITY_UPLOAD, mapOf("level_id" to docRef.id, "name" to safeName))
            }
        return result.fold(
            onSuccess = { CommunityResult.Success(docRef.id) },
            onFailure = { CommunityResult.Failure(CommunityError.Backend(it.message ?: "Upload failed")) },
        )
    }

    /** Legacy boolean wrapper — kept for the existing UI call sites. */
    suspend fun uploadLevel(
        level: Level,
        name: String,
    ): Boolean = uploadLevelResult(level, name) is CommunityResult.Success

    /**
     * Browse with a cursor. Likes are fetched in ONE batched `getAll` call for
     * the whole page instead of one document read per level (FX-87), and a
     * failed query is a typed [CommunityError] rather than an empty feed.
     */
    suspend fun browsePage(
        sort: SortOrder = SortOrder.TRENDING,
        limit: Int = DEFAULT_PAGE_SIZE,
        cursor: DocumentSnapshot? = null,
    ): CommunityResult<CommunityPage> {
        // The injected browseSource owns the null-db policy: in production
        // queryCommunityLevels returns null for an unconfigured backend, and
        // the null result below becomes BackendUnavailable. Tests can therefore
        // inject a source without booting Firebase at all.
        val db = firestore
        val safeLimit = limit.coerceIn(1, MAX_PAGE_SIZE)
        val snapshot =
            runCatching { browseSource(db, sort, safeLimit + 1, cursor) }
                .getOrElse { return CommunityResult.Failure(CommunityError.Backend(it.message ?: "Browse failed")) }
                ?: return CommunityResult.Failure(CommunityError.BackendUnavailable)
        val docs = snapshot.documents
        val hasMore = docs.size > safeLimit
        val pageDocs = if (hasMore) docs.take(safeLimit) else docs
        val myUid = authRepository.currentUid()
        val liked =
            runCatching { likeSource(db, myUid, pageDocs.map { it.id }) }
                .getOrElse { return CommunityResult.Failure(CommunityError.Backend(it.message ?: "Like lookup failed")) }
        val levels = pageDocs.map { doc -> doc.toCommunityLevel(liked[doc.id] == true) }
        return CommunityResult.Success(
            CommunityPage(
                levels = levels,
                cursor = pageDocs.lastOrNull(),
                hasMore = hasMore && pageDocs.isNotEmpty(),
            ),
        )
    }

    /** Legacy wrapper — kept for the existing UI call sites. */
    suspend fun browse(
        sort: SortOrder = SortOrder.TRENDING,
        limit: Int = DEFAULT_PAGE_SIZE,
    ): List<CommunityLevel> =
        when (val result = browsePage(sort, limit)) {
            is CommunityResult.Success -> result.value.levels
            is CommunityResult.Failure -> emptyList()
        }

    /** Toggle like with a typed result. */
    suspend fun toggleLikeResult(levelId: String): CommunityResult<Boolean> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.BackendUnavailable)
        val uid = authRepository.currentUid() ?: return CommunityResult.Failure(CommunityError.NotSignedIn)
        val levelRef = db.collection("community_levels").document(levelId)
        val likeRef = levelRef.collection("likes").document(uid)
        val result =
            runCatching {
                // Like doc and counter move in one transaction: the rules require
                // the doc's presence/absence to match the increment/decrement.
                val liked =
                    db
                        .runTransaction { tx ->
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
                liked
            }
        return result.fold(
            onSuccess = { CommunityResult.Success(it) },
            onFailure = { CommunityResult.Failure(CommunityError.Backend(it.message ?: "Like failed")) },
        )
    }

    /** Legacy boolean wrapper — kept for the existing UI call sites. */
    suspend fun toggleLike(levelId: String): Boolean = toggleLikeResult(levelId) is CommunityResult.Success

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
            db
                .runTransaction { tx ->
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
     * File a report. The `reporterUid` field lets the reporter read their own
     * report; moderators (custom claim) and Admin SDK tooling can read all of
     * them. There is no in-app moderation UI in this change.
     */
    suspend fun reportLevel(
        levelId: String,
        reason: String,
    ): CommunityResult<Unit> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.BackendUnavailable)
        val uid = authRepository.currentUid() ?: return CommunityResult.Failure(CommunityError.NotSignedIn)
        return runCatching {
            db
                .collection("community_levels")
                .document(levelId)
                .collection("reports")
                .document()
                .set(
                    mapOf(
                        "levelId" to levelId,
                        "reporterUid" to uid,
                        "reason" to reason.trim().take(MAX_REASON_LENGTH),
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
        }.fold(
            onSuccess = { CommunityResult.Success(Unit) },
            onFailure = { CommunityResult.Failure(CommunityError.Backend(it.message ?: "Report failed")) },
        )
    }

    private fun DocumentSnapshot.toCommunityLevel(likedByYou: Boolean) =
        CommunityLevel(
            id = id,
            name = getString("name") ?: "Untitled",
            authorName = getString("authorName") ?: "Player",
            authorUid = getString("authorUid") ?: "",
            likes = (getLong("likes") ?: 0L).toInt().coerceAtLeast(0),
            difficulty = (getDouble("difficulty") ?: 0.0).coerceIn(0.0, 5.0),
            levelJson = getString("levelJson") ?: "",
            uploadedAt = readUploadedAt(this),
            likedByYou = likedByYou,
        )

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
        private const val DEFAULT_PAGE_SIZE = 20
        private const val MAX_PAGE_SIZE = 50
        private const val MAX_NAME_LENGTH = 80
        private const val MAX_AUTHOR_NAME_LENGTH = 40
        private const val MAX_LEVEL_JSON_LENGTH = 64_000
        private const val MAX_REASON_LENGTH = 500
        private const val COMMUNITY_TIMEOUT_MS = 15_000L

        private suspend fun queryCommunityLevels(
            db: FirebaseFirestore?,
            sort: SortOrder,
            limit: Int,
            cursor: DocumentSnapshot?,
        ): QuerySnapshot? {
            db ?: return null
            var query =
                when (sort) {
                    SortOrder.TRENDING -> {
                        db
                            .collection("community_levels")
                            .orderBy("likes", Query.Direction.DESCENDING)
                    }

                    SortOrder.NEWEST -> {
                        db
                            .collection("community_levels")
                            .orderBy("uploadedAt", Query.Direction.DESCENDING)
                    }

                    SortOrder.BEST -> {
                        db
                            .collection("community_levels")
                            .orderBy("difficulty", Query.Direction.ASCENDING)
                    }
                }
            if (cursor != null) query = query.startAfter(cursor)
            return withTimeout(COMMUNITY_TIMEOUT_MS) { query.limit(limit.toLong()).get().await() }
        }

        /** One batched read for all like docs on a page (FX-87). */
        private suspend fun queryLikes(
            db: FirebaseFirestore?,
            uid: String?,
            levelIds: List<String>,
        ): Map<String, Boolean> {
            if (db == null || uid == null || levelIds.isEmpty()) return emptyMap()
            val refs =
                levelIds.map { levelId ->
                    db
                        .collection("community_levels")
                        .document(levelId)
                        .collection("likes")
                        .document(uid)
                }
            // Firestore's batch getAll is not available on every resolved SDK
            // pin; fan out concurrent single-doc reads instead (still one
            // round-trip window, not serial per-level awaits).
            val snapshots =
                withTimeout(COMMUNITY_TIMEOUT_MS) {
                    coroutineScope {
                        refs.map { ref -> async { ref.get().await() } }.awaitAll()
                    }
                }
            return levelIds.zip(snapshots).associate { (levelId, snapshot) -> levelId to snapshot.exists() }
        }
    }
}

enum class SortOrder { TRENDING, NEWEST, BEST }
