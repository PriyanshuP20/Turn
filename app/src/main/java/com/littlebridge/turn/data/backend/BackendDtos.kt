package com.littlebridge.turn.data.backend

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Health ---

@Serializable
data class HealthResponse(
    val status: String,
    val service: String,
)

// --- Daily Leaderboard ---

@Serializable
data class DailyScoreResponse(
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
    val submittedAt: Long,
)

@Serializable
data class DailyScoreRequest(
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
)

// --- Community Levels ---

@Serializable
data class BackendCommunityLevel(
    val id: String,
    val name: String,
    val authorName: String,
    val authorUid: String,
    val likes: Int,
    val difficulty: Double,
    val levelJson: String,
    val uploadedAt: Long,
    val likedByYou: Boolean = false,
)

@Serializable
data class CommunityLevelUploadRequest(
    val id: String,
    val name: String,
    val authorUid: String,
    val authorName: String,
    val levelJson: String,
)

@Serializable
data class LikeResponse(
    val liked: Boolean,
    val likes: Int,
)

@Serializable
data class RatingRequest(
    val uid: String,
    val rating: Int,
)

@Serializable
data class RatingResponse(
    val rating: Int,
    val ratingCount: Int,
    val ratingAverage: Double,
)

// --- Campaign Levels (dynamic) ---

@Serializable
data class BackendCampaignLevel(
    val id: String,
    val worldId: Int,
    val levelNumber: Int,
    val name: String,
    val levelJson: String,
    val optimalMoves: Int? = null,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

// --- Characters (dynamic) ---

@Serializable
data class BackendCharacter(
    val id: String,
    val name: String,
    val displayName: String,
    val spriteUrl: String? = null,
    val unlockType: String, // "free", "rewarded_ad", "premium"
    val cost: Int,
    val sortOrder: Int,
    val isActive: Boolean,
)

// --- Worlds (dynamic) ---

@Serializable
data class BackendWorld(
    val id: Int,
    val worldNumber: Int,
    val themeName: String,
    val bannerUrl: String? = null,
    val backgroundUrl: String? = null,
    val levelStart: Int,
    val levelEnd: Int,
    val comingSoon: Boolean,
    val sortOrder: Int,
    val isActive: Boolean,
)

// --- Ad Config ---

@Serializable
data class BackendAdConfig(
    val placement: String,
    val enabled: Boolean,
    val cooldownSeconds: Int,
    val updatedAt: Long,
)

// --- Premium Config ---

@Serializable
data class BackendPremiumConfig(
    val key: String,
    val value: String,
    val updatedAt: Long,
)

// --- Level Validation ---

@Serializable
data class LevelValidationRequest(
    val levelJson: String,
)

@Serializable
data class LevelValidationResponse(
    val valid: Boolean,
    val solvable: Boolean,
    val optimalMoves: Int? = null,
    val error: String? = null,
)
