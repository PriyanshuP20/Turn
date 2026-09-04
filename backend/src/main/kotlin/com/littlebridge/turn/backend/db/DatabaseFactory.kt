package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory
import java.util.Properties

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

        // The DATABASE_URL from Render has the format:
        // postgresql://user:host:port/db  (password is in a separate DATABASE_PASSWORD env var)
        // We need to reconstruct it properly for JDBC.
        // Parse out user, host, port, dbname from the URL.
        val password = System.getenv("DATABASE_PASSWORD")

        try {
            val (url, props) = buildConnection(jdbcUrl, password)

            Database.connect(
                url = url,
                driver = "org.postgresql.Driver",
                user = props.getProperty("user"),
                password = props.getProperty("password"),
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

    /**
     * Parses the Render DATABASE_URL and combines it with DATABASE_PASSWORD.
     * Render's URL format: postgresql://user:host:port/dbname
     * (where the "password" position is actually the hostname)
     * Returns a proper JDBC URL with SSL and a Properties object with user/password.
     */
    private fun buildConnection(jdbcUrl: String, password: String?): Pair<String, Properties> {
        // Strip the jdbc:postgresql:// prefix for parsing
        val raw = jdbcUrl.removePrefix("jdbc:postgresql://")

        // Format: user:host:port/dbname
        val slashIdx = raw.indexOf('/')
        val dbName = if (slashIdx >= 0) raw.substring(slashIdx + 1) else "turn_db"
        val credentials = if (slashIdx >= 0) raw.substring(0, slashIdx) else raw

        // Split user from the rest: user:host:port
        val parts = credentials.split(":")
        val user = parts.getOrNull(0) ?: "turn_db_user"
        val host = parts.getOrNull(1) ?: "localhost"
        val port = parts.getOrNull(2) ?: "5432"

        val props = Properties().apply {
            setProperty("user", user)
            if (password != null) setProperty("password", password)
        }

        val url = "jdbc:postgresql://$host:$port/$dbName?sslmode=require"
        return url to props
    }
}
