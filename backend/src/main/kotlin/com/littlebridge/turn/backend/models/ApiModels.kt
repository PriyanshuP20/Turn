package com.littlebridge.turn.backend.models

import kotlinx.serialization.Serializable

@Serializable
data class DailyScoreRequest(
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
)

@Serializable
data class DailyScoreResponse(
    val uid: String,
    val displayName: String,
    val moves: Int,
    val stars: Int,
    val submittedAt: Long,
    val isYou: Boolean = false,
)

@Serializable
data class DailyScoreSubmitResult(
    val accepted: Boolean,
    val isPersonalBest: Boolean,
    val moves: Int,
)

@Serializable
data class CommunityLevelRequest(
    val name: String,
    val authorName: String,
    val levelJson: String,
)

@Serializable
data class CommunityLevelResponse(
    val id: String,
    val name: String,
    val authorUid: String,
    val authorName: String,
    val levelJson: String,
    val likes: Int,
    val difficulty: Double,
    val ratingCount: Int,
    val ratingAverage: Double,
    val uploadedAt: Long,
    val likedByYou: Boolean = false,
    val ratedByYou: Int? = null,
)

@Serializable
data class LikeRequest(
    val uid: String,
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

@Serializable
data class ErrorResponse(
    val error: String,
)
