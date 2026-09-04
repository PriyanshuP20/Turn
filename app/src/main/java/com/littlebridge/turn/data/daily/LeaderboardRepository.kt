package com.littlebridge.turn.data.daily

import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.backend.BackendClient
import com.littlebridge.turn.data.backend.BackendLeaderboardRepository

/**
 * Single daily leaderboard entry.
 */
data class LeaderboardEntry(
    val rank: Int,
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
    val isYou: Boolean,
)

/**
 * Daily puzzle global leaderboard. Backed by the Render backend API.
 *
 * Replaces the previous Firestore implementation. Firebase remains
 * for auth, cloud sync, remote config, analytics, and crashlytics.
 *
 * All calls are guarded — with no backend reachable the repository
 * returns an empty list and the UI shows an "offline" state.
 */
class LeaderboardRepository(
    private val authRepository: AuthRepository,
    private val analytics: Analytics,
    private val backendClient: BackendClient = BackendClient(),
) {
    private val backend = BackendLeaderboardRepository(backendClient, authRepository, analytics)

    /**
     * Posts (or updates) the player's score for today's puzzle. Called
     * from the GameScreen daily-win flow. The backend enforces best-of:
     * only keeps the lowest move count per user per day.
     */
    suspend fun submitScore(
        epochDay: Long,
        moves: Int,
        stars: Int,
        displayName: String,
    ) = backend.submitScore(epochDay, moves, stars, displayName)

    /**
     * Fetches the top [limit] scores for the given day, ordered by
     * moves ascending. Returns a list of [LeaderboardEntry] with ranks
     * and `isYou` flags.
     */
    suspend fun getTopScores(
        epochDay: Long,
        limit: Int = 20,
    ): List<LeaderboardEntry> = backend.getTopScores(epochDay, limit)
}
