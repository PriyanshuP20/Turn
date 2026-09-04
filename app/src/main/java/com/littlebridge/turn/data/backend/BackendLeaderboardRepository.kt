package com.littlebridge.turn.data.backend

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.daily.LeaderboardEntry

/**
 * Backend-backed daily leaderboard repository.
 *
 * Replaces the Firestore LeaderboardRepository. The backend enforces
 * best-score-per-user logic server-side. Falls back to empty list
 * when the backend is unreachable.
 */
class BackendLeaderboardRepository(
    private val client: BackendClient,
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
) {
    /** Submit a score to the daily leaderboard. Backend keeps best per user/day. */
    suspend fun submitScore(
        epochDay: Long,
        moves: Int,
        stars: Int,
        displayName: String,
    ) {
        val uid = authRepository.currentUid() ?: return
        val request = DailyScoreRequest(
            uid = uid,
            displayName = displayName,
            moves = moves,
            stars = stars,
        )
        val response = client.postAuthed(
            "/daily-scores/$epochDay",
            client.encode(request),
            authRepository,
        )
        if (response != null) {
            analytics.log(AnalyticsEvents.LEADERBOARD_SCORE, mapOf("moves" to moves, "stars" to stars))
        }
    }

    /** Fetch top scores for a given day. */
    suspend fun getTopScores(epochDay: Long, limit: Int = 20): List<LeaderboardEntry> {
        val myUid = authRepository.currentUid()
        val response = client.get("/daily-scores/$epochDay?limit=$limit")
        val scores = client.decode<List<DailyScoreResponse>>(response) ?: return emptyList()

        return scores
            .sortedBy { it.moves }
            .mapIndexed { index, score ->
                LeaderboardEntry(
                    rank = index + 1,
                    uid = score.uid,
                    displayName = score.displayName,
                    moves = score.moves,
                    stars = score.stars,
                    isYou = myUid != null && score.uid == myUid,
                )
            }
    }
}
