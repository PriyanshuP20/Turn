package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init(databaseUrl: String) {
        // Render provides postgres:// URLs; JDBC needs jdbc:postgresql://
        val jdbcUrl = if (databaseUrl.startsWith("postgres://")) {
            databaseUrl.replace("postgres://", "jdbc:postgresql://")
        } else if (databaseUrl.startsWith("postgresql://")) {
            databaseUrl.replace("postgresql://", "jdbc:postgresql://")
        } else {
            databaseUrl
        }

        Database.connect(
            url = jdbcUrl,
            driver = "org.postgresql.Driver",
        )

        transaction {
            SchemaUtils.create(
                DailyScores,
                CommunityLevels,
                CommunityLikes,
                CommunityRatings,
            )
        }
    }
}
