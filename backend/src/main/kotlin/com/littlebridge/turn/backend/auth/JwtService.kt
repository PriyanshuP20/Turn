package com.littlebridge.turn.backend.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.JWTVerifier
import java.util.Date

data class AdminSession(
    val username: String,
    val role: String,
    val token: String,
)

class JwtService {
    private val secret: String = System.getenv("JWT_SECRET") ?: "turn-backend-secret-change-me"
    private val issuer: String = "turn-backend"
    private val validityInMs = 24 * 60 * 60 * 1000L // 24 hours

    private val algorithm = Algorithm.HMAC256(secret)
    private val verifier: JWTVerifier = JWT.require(algorithm).withIssuer(issuer).build()

    fun verifier(): JWTVerifier = verifier

    fun createToken(username: String, role: String): AdminSession {
        val token = JWT.create()
            .withIssuer(issuer)
            .withSubject(username)
            .withClaim("role", role)
            .withIssuedAt(Date())
            .withExpiresAt(Date(System.currentTimeMillis() + validityInMs))
            .sign(algorithm)

        return AdminSession(username = username, role = role, token = token)
    }

    fun verify(token: String): AdminSession? {
        return try {
            val decoded = verifier.verify(token)
            AdminSession(
                username = decoded.subject,
                role = decoded.getClaim("role").asString() ?: "admin",
                token = token,
            )
        } catch (e: Exception) {
            null
        }
    }
}
