package com.littlebridge.turn.backend.models

import kotlinx.serialization.Serializable

@Serializable
data class AdminLoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class AdminLoginResponse(
    val token: String,
    val username: String,
    val role: String,
)

@Serializable
data class CampaignLevelRequest(
    val id: String,
    val worldId: Int,
    val levelNumber: Int,
    val name: String,
    val levelJson: String,
    val optimalMoves: Int? = null,
)

@Serializable
data class CampaignLevelResponse(
    val id: String,
    val worldId: Int,
    val levelNumber: Int,
    val name: String,
    val levelJson: String,
    val optimalMoves: Int?,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
data class CharacterRequest(
    val id: String,
    val name: String,
    val displayName: String,
    val spriteUrl: String? = null,
    val unlockType: String, // "free", "rewarded_ad", "premium"
    val cost: Int = 0,
    val sortOrder: Int = 0,
)

@Serializable
data class CharacterResponse(
    val id: String,
    val name: String,
    val displayName: String,
    val spriteUrl: String?,
    val unlockType: String,
    val cost: Int,
    val sortOrder: Int,
    val isActive: Boolean,
)

@Serializable
data class WorldRequest(
    val worldNumber: Int,
    val themeName: String,
    val bannerUrl: String? = null,
    val backgroundUrl: String? = null,
    val levelStart: Int,
    val levelEnd: Int,
    val comingSoon: Boolean = false,
    val sortOrder: Int = 0,
)

@Serializable
data class WorldResponse(
    val id: Int,
    val worldNumber: Int,
    val themeName: String,
    val bannerUrl: String?,
    val backgroundUrl: String?,
    val levelStart: Int,
    val levelEnd: Int,
    val comingSoon: Boolean,
    val sortOrder: Int,
    val isActive: Boolean,
)

@Serializable
data class AdConfigResponse(
    val placement: String,
    val enabled: Boolean,
    val cooldownSeconds: Int,
    val updatedAt: Long,
)

@Serializable
data class AdConfigUpdateRequest(
    val placement: String,
    val enabled: Boolean? = null,
    val cooldownSeconds: Int? = null,
)

@Serializable
data class PremiumConfigResponse(
    val key: String,
    val value: String,
    val updatedAt: Long,
)

@Serializable
data class PremiumConfigUpdateRequest(
    val key: String,
    val value: String,
)

@Serializable
data class LevelValidationRequest(
    val levelJson: String,
)

@Serializable
data class LevelValidationResponse(
    val valid: Boolean,
    val solvable: Boolean,
    val optimalMoves: Int?,
    val error: String? = null,
)

@Serializable
data class CommunityLevelByAuthorResponse(
    val id: String,
    val name: String,
    val authorName: String,
    val levelJson: String,
    val likes: Int,
    val difficulty: Double,
    val uploadedAt: Long,
    val validated: Boolean,
    val solvable: Boolean,
)

@Serializable
data class CronValidationResult(
    val levelId: String,
    val solvable: Boolean,
    val error: String?,
)

@Serializable
data class CronValidationResponse(
    val status: String,
    val validated: Int,
    val results: List<CronValidationResult>,
)
