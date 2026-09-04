package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory

object DatabaseFactory {
    private val logger = LoggerFactory.getLogger(DatabaseFactory::class.java)

    fun init(databaseUrl: String) {
        // Render provides postgres:// URLs; JDBC needs jdbc:postgresql://
        val jdbcUrl = when {
            databaseUrl.startsWith("postgres://") ->
                databaseUrl.replace("postgres://", "jdbc:postgresql://")
            databaseUrl.startsWith("postgresql://") ->
                databaseUrl.replace("postgresql://", "jdbc:postgresql://")
            else -> databaseUrl
        }

        try {
            // Render Postgres requires SSL
            val sslUrl = if (!jdbcUrl.contains("sslmode")) {
                "$jdbcUrl?sslmode=require"
            } else {
                jdbcUrl
            }

            Database.connect(
                url = sslUrl,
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
            logger.info("Database initialized successfully")
        } catch (e: Exception) {
            logger.warn("Database initialization failed — API will return errors until DB is available: ${e.message}")
        }
    }
}
