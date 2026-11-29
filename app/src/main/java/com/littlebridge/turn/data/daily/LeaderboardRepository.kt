package com.littlebridge.turn.data.daily

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import kotlinx.coroutines.tasks.await

/** Legacy guest marker written before scores carried an explicit anonymous flag. */
private const val LEGACY_ANONYMOUS_NAME = "Player"

/** Matches the Firestore rules cap so a long profile name cannot be rejected at write time. */
private const val MAX_DISPLAY_NAME = 40

/*
 * NOTE (FX-64): Firestore rules bind the score to the server clock and validate
 * its shape/range, but they cannot replay a rotation log to prove that `moves`
 * was actually achieved. Server-side replay validation requires a trusted
 * Cloud Function (outside this repository — see the external-action runbook);
 * no function is invented here. Until then this repository only submits the
 * result of a real, locally completed daily run.
 */

/**
 * Normalizes stored identity to a locale-independent pair: anonymous entries
 * carry an empty name so the viewer's locale supplies the label. Only the
 * stable legacy marker is compared — never a translated player-facing name.
 */
internal fun leaderboardIdentity(
    displayName: String?,
    anonymous: Boolean?,
): Pair<String, Boolean> {
    val stored = displayName.orEmpty()
    val isAnonymous = anonymous == true || stored.isBlank() || stored == LEGACY_ANONYMOUS_NAME
    return if (isAnonymous) "" to true else stored to false
}

/** Applies the rules' display-name cap before the document is written. */
internal fun normalizeLeaderboardName(
    displayName: String?,
    anonymous: Boolean?,
): Pair<String, Boolean> {
    val (name, isAnonymous) = leaderboardIdentity(displayName, anonymous)
    return name.take(MAX_DISPLAY_NAME) to isAnonymous
}

/**
 * Single daily leaderboard entry stored at `daily_scores/{epochDay}/scores/{uid}`.
 */
data class LeaderboardEntry(
    val rank: Int,
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
    val isYou: Boolean,
    /** Explicit, locale-independent guest marker (legacy rows are normalized on read). */
    val isAnonymous: Boolean = false,
    /** Epoch ms — deterministic tie-break on equal move counts. */
    val submittedAt: Long = 0L,
)

/**
 * Daily puzzle global leaderboard (task 5.5). Firestore collection
 * `daily_scores/{epochDay}/scores/{uid}` ordered by moves ascending.
 *
 * All calls are guarded — with no backend configured the repository
 * returns an empty list and the UI shows an "offline" state.
 */
class LeaderboardRepository(
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
) {
    private val firestore by lazy {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    /**
     * Posts (or updates) the player's score for today's puzzle. Called
     * from the GameScreen daily-win flow. Uses best-of: only keeps the
     * lowest move count.
     */
    suspend fun submitScore(
        epochDay: Long,
        moves: Int,
        stars: Int,
        displayName: String,
        anonymous: Boolean = false,
    ) {
        val db = firestore ?: return
        val uid = authRepository.currentUid() ?: return
        if (moves !in 1..200 || stars !in 1..3) return
        val (storedName, anonymousFlag) = normalizeLeaderboardName(displayName, anonymous)
        val scoreRef =
            db
                .collection("daily_scores")
                .document(epochDay.toString())
                .collection("scores")
                .document(uid)
        // Transactional best-of: read-then-write in one transaction so two
        // simultaneous submits can't overwrite each other with a worse score.
        val improved =
            runCatching {
                db
                    .runTransaction { tx ->
                        val existing = tx.get(scoreRef)
                        val existingMoves = existing.getLong("moves")?.toInt() ?: Int.MAX_VALUE
                        val existingStars = existing.getLong("stars")?.toInt() ?: 0
                        // Improvement: fewer moves, or equal moves with more stars
                        // (the firestore rule mirrors this pair exactly).
                        if (moves < existingMoves || (moves == existingMoves && stars > existingStars)) {
                            tx.set(
                                scoreRef,
                                mapOf(
                                    "uid" to uid,
                                    "displayName" to storedName,
                                    "anonymous" to anonymousFlag,
                                    "moves" to moves,
                                    "stars" to stars,
                                    "epochDay" to epochDay,
                                    // Server clock: rules pin this to request.time,
                                    // so a tampered/rolled-back client clock can't
                                    // win tie-breaks.
                                    "submittedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                            true
                        } else {
                            false
                        }
                    }.await() == true
            }.getOrDefault(false)
        if (improved) {
            analytics.log(AnalyticsEvents.LEADERBOARD_SCORE, mapOf("moves" to moves, "stars" to stars, "is_best" to true))
        }
    }

    /**
     * Fetches the top [limit] scores for the given day, ordered by moves
     * ascending then server-submittedAt ascending (the tie-break is applied
     * by the query, before the limit). Returns [LeaderboardEntry] with ranks
     * and `isYou` flags.
     */
    suspend fun getTopScores(
        epochDay: Long,
        limit: Int = 20,
    ): List<LeaderboardEntry> {
        val db = firestore ?: return emptyList()
        val myUid = authRepository.currentUid()
        return runCatching {
            db
                .collection("daily_scores")
                .document(epochDay.toString())
                .collection("scores")
                .orderBy("moves", Query.Direction.ASCENDING)
                .orderBy("submittedAt", Query.Direction.ASCENDING)
                .limit(limit.toLong())
                .get()
                .await()
                .documents
                .map { doc ->
                    val (name, anonymous) =
                        leaderboardIdentity(doc.getString("displayName"), doc.getBoolean("anonymous"))
                    LeaderboardEntry(
                        rank = 0,
                        uid = doc.getString("uid") ?: "",
                        displayName = name,
                        moves = (doc.getLong("moves") ?: 0L).toInt(),
                        stars = (doc.getLong("stars") ?: 0L).toInt(),
                        isYou = myUid != null && doc.getString("uid") == myUid,
                        isAnonymous = anonymous,
                        submittedAt = readSubmittedAt(doc),
                    )
                }
                // The composite orderBy applies the tie-break before the
                // limit, so rank follows the server-authoritative order.
                .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
        }.getOrDefault(emptyList())
    }

    /** Reads the server timestamp, tolerating legacy client-clock values. */
    private fun readSubmittedAt(doc: DocumentSnapshot): Long =
        when (val value = doc.get("submittedAt")) {
            is Timestamp -> value.seconds * 1_000L + value.nanoseconds / 1_000_000L
            is java.util.Date -> value.time
            is Number -> value.toLong()
            else -> 0L
        }
}
