package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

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
