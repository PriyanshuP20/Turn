package com.littlebridge.turn.backend.config

import com.littlebridge.turn.backend.auth.FirebaseAuthVerifier
import redis.clients.jedis.Jedis

data class AppConfig(
    val databaseUrl: String,
    val redisUrl: String?,
    val firebaseProjectId: String,
    val firebaseAuthVerifier: FirebaseAuthVerifier,
    val jedis: Jedis?,
) {
    companion object {
        fun fromEnv(): AppConfig {
            val databaseUrl = System.getenv("DATABASE_URL")
                ?: throw IllegalStateException("DATABASE_URL environment variable is required")

            val redisUrl = System.getenv("REDIS_URL")
            val jedis = redisUrl?.let { Jedis(it) }

            val firebaseProjectId = System.getenv("FIREBASE_PROJECT_ID") ?: "turn-b4f1c"
            val verifier = FirebaseAuthVerifier(firebaseProjectId)

            return AppConfig(
                databaseUrl = databaseUrl,
                redisUrl = redisUrl,
                firebaseProjectId = firebaseProjectId,
                firebaseAuthVerifier = verifier,
                jedis = jedis,
            )
        }
    }
}
