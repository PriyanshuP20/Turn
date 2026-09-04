package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.dao.id.IntIdTable

// Original tables (community levels + daily leaderboard)

object DailyScores : Table("daily_scores") {
    val id = integer("id").autoIncrement()
    val epochDay = long("epoch_day").index()
    val uid = varchar("uid", 128).index()
    val displayName = varchar("display_name", 100)
    val moves = integer("moves")
    val stars = integer("stars")
    val submittedAt = long("submitted_at")

    init {
        uniqueIndex("daily_score_unique", epochDay, uid)
    }
}

object CommunityLevels : Table("community_levels") {
    val id = varchar("id", 64)
    val name = varchar("name", 100)
    val authorUid = varchar("author_uid", 128).index()
    val authorName = varchar("author_name", 100)
    val levelJson = text("level_json")
    val likes = integer("likes").default(0)
    val difficulty = double("difficulty").default(0.0)
    val ratingCount = integer("rating_count").default(0)
    val ratingSum = integer("rating_sum").default(0)
    val uploadedAt = long("uploaded_at").index()

    override val primaryKey = PrimaryKey(id)
}

object CommunityLikes : Table("community_likes") {
    val levelId = varchar("level_id", 64).index()
    val uid = varchar("uid", 128)
    val likedAt = long("liked_at")

    init {
        uniqueIndex("community_like_unique", levelId, uid)
    }
}

object CommunityRatings : Table("community_ratings") {
    val levelId = varchar("level_id", 64).index()
    val uid = varchar("uid", 128)
    val rating = integer("rating") // 1-5
    val ratedAt = long("rated_at")

    init {
        uniqueIndex("community_rating_unique", levelId, uid)
    }
}

// New tables (admin, dynamic content, config)

object AdminUsers : Table("admin_users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 50).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 20).default("admin") // "admin" or "super_admin"
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(id)
}

object CampaignLevels : Table("campaign_levels") {
    val id = varchar("id", 64)
    val worldId = integer("world_id").index()
    val levelNumber = integer("level_number")
    val name = varchar("name", 100)
    val levelJson = text("level_json")
    val optimalMoves = integer("optimal_moves").nullable()
    val isActive = bool("is_active").default(true)
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object Characters : Table("characters") {
    val id = varchar("id", 64)
    val name = varchar("name", 50)
    val displayName = varchar("display_name", 100)
    val spriteUrl = varchar("sprite_url", 255).nullable()
    val unlockType = varchar("unlock_type", 30) // "free", "rewarded_ad", "premium"
    val cost = integer("cost").default(0)
    val sortOrder = integer("sort_order").default(0)
    val isActive = bool("is_active").default(true)
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(id)
}

object Worlds : IntIdTable("worlds") {
    val worldNumber = integer("world_number").uniqueIndex()
    val themeName = varchar("theme_name", 100)
    val bannerUrl = varchar("banner_url", 255).nullable()
    val backgroundUrl = varchar("background_url", 255).nullable()
    val levelStart = integer("level_start")
    val levelEnd = integer("level_end")
    val comingSoon = bool("coming_soon").default(false)
    val sortOrder = integer("sort_order").default(0)
    val isActive = bool("is_active").default(true)
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")
}

object AdConfig : Table("ad_config") {
    val id = integer("id").autoIncrement()
    val placement = varchar("placement", 50).uniqueIndex()
    val enabled = bool("enabled").default(true)
    val cooldownSeconds = integer("cooldown_seconds").default(60)
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object PremiumConfig : Table("premium_config") {
    val id = integer("id").autoIncrement()
    val key = varchar("key", 50).uniqueIndex()
    val value = varchar("value", 255)
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object CommunityLevelValidation : Table("community_level_validation") {
    val levelId = varchar("level_id", 64)
    val validated = bool("validated").default(false)
    val solvable = bool("solvable").default(false)
    val optimalMoves = integer("optimal_moves").nullable()
    val validationError = text("validation_error").nullable()
    val validatedAt = long("validated_at").nullable()

    override val primaryKey = PrimaryKey(levelId)
}
