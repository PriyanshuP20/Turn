package com.littlebridge.turn.backend.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import org.slf4j.LoggerFactory
import java.util.Properties

object DatabaseFactory {
    private val logger = LoggerFactory.getLogger(DatabaseFactory::class.java)

    fun init(databaseUrl: String) {
        val jdbcUrl = when {
            databaseUrl.startsWith("postgres://") ->
                databaseUrl.replace("postgres://", "jdbc:postgresql://")
            databaseUrl.startsWith("postgresql://") ->
                databaseUrl.replace("postgresql://", "jdbc:postgresql://")
            else -> databaseUrl
        }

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
                    AdminUsers,
                    CampaignLevels,
                    Characters,
                    Worlds,
                    AdConfig,
                    PremiumConfig,
                    CommunityLevelValidation,
                )
            }

            seedDefaultData()

            logger.info("Database initialized successfully")
        } catch (e: Exception) {
            logger.warn("Database initialization failed — API will return errors until DB is available: ${e.message}")
        }
    }

    private fun seedDefaultData() {
        transaction {
            // Seed default admin user if none exists
            if (AdminUsers.selectAll().count() == 0L) {
                val adminPassword = System.getenv("ADMIN_PASSWORD") ?: "admin123"
                AdminUsers.insert {
                    it[username] = "admin"
                    it[passwordHash] = BCrypt.hashpw(adminPassword, BCrypt.gensalt())
                    it[role] = "super_admin"
                    it[createdAt] = System.currentTimeMillis()
                }
                logger.info("Seeded default admin user (username: admin, password from ADMIN_PASSWORD env or 'admin123')")
            }

            // Seed default ad config placements
            if (AdConfig.selectAll().count() == 0L) {
                val placements = listOf(
                    "HOME_BOTTOM", "STATS_BOTTOM", "GAME_BOTTOM",
                    "LEVEL_COMPLETE", "DAILY_COMPLETE", "ENDLESS_RUN_END",
                    "DOUBLE_REWARD", "EXTRA_LIFE", "CHARACTER_UNLOCK",
                    "HINT_REFRESH", "APP_FOREGROUND",
                )
                placements.forEach { placement ->
                    AdConfig.insert {
                        it[AdConfig.placement] = placement
                        it[enabled] = true
                        it[cooldownSeconds] = 60
                        it[updatedAt] = System.currentTimeMillis()
                    }
                }
                logger.info("Seeded ${placements.size} default ad placements")
            }

            // Seed default premium config
            if (PremiumConfig.selectAll().count() == 0L) {
                val defaults = mapOf(
                    "payments_enabled" to "false",
                    "premium_enabled" to "false",
                    "subscriptions_enabled" to "false",
                    "lifetime_enabled" to "false",
                    "remove_ads_enabled" to "false",
                    "premium_monthly_id" to "premium_monthly",
                    "premium_yearly_id" to "premium_yearly",
                    "premium_lifetime_id" to "premium_lifetime",
                    "remove_ads_id" to "remove_ads",
                )
                defaults.forEach { (key, value) ->
                    PremiumConfig.insert {
                        it[PremiumConfig.key] = key
                        it[PremiumConfig.value] = value
                        it[updatedAt] = System.currentTimeMillis()
                    }
                }
                logger.info("Seeded ${defaults.size} default premium config values")
            }
        }
    }

    private fun buildConnection(jdbcUrl: String, password: String?): Pair<String, Properties> {
        val raw = jdbcUrl.removePrefix("jdbc:postgresql://")
        val slashIdx = raw.indexOf('/')
        val dbName = if (slashIdx >= 0) raw.substring(slashIdx + 1) else "turn_db"
        val credentials = if (slashIdx >= 0) raw.substring(0, slashIdx) else raw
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
