package com.littlebridge.turn.backend

import com.littlebridge.turn.backend.auth.JwtService
import com.littlebridge.turn.backend.config.AppConfig
import com.littlebridge.turn.backend.db.DatabaseFactory
import com.littlebridge.turn.backend.routes.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import org.slf4j.event.Level

fun main() {
    val config = AppConfig.fromEnv()
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    val jwtService = JwtService()

    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configureSerialization()
        configureLogging()
        configureCORS()
        configureStatusPages()
        configureAuth(config, jwtService)
        configureRouting(config, jwtService)
    }.start(wait = true)
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        })
    }
}

fun Application.configureLogging() {
    install(CallLogging) {
        level = Level.INFO
    }
}

fun Application.configureCORS() {
    install(CORS) {
        anyHost()
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
    }
}

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to (cause.message ?: "Bad request")))
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }
}

fun Application.configureAuth(config: AppConfig, jwtService: JwtService) {
    install(Authentication) {
        // Firebase auth for app users
        bearer("firebase") {
            realm = "Turn API"
            authenticate { bearerCredential ->
                val token = bearerCredential.token
                config.firebaseAuthVerifier.verify(token)?.let { uid ->
                    UserIdPrincipal(uid)
                }
            }
        }

        // JWT auth for admin dashboard
        jwt("admin-jwt") {
            realm = "Turn Admin"
            verifier(jwtService.verifier())
            validate { credential ->
                if (credential.payload.subject != null) {
                    UserIdPrincipal(credential.payload.subject)
                } else {
                    null
                }
            }
        }
    }
}

fun Application.configureRouting(config: AppConfig, jwtService: JwtService) {
    DatabaseFactory.init(config.databaseUrl)

    routing {
        route("/api") {
            // Health
            healthRoute()

            // Daily leaderboard
            dailyLeaderboardRoutes(config)

            // Community levels
            communityLevelRoutes(config)

            // Campaign levels (dynamic)
            campaignLevelRoutes()

            // Characters (dynamic)
            characterRoutes()

            // Worlds (dynamic)
            worldRoutes()

            // Config (ads + premium)
            configRoutes()

            // Level validation
            levelValidationRoutes()

            // Asset serving + upload
            assetRoutes()

            // Admin auth
            adminAuthRoutes(jwtService)

            // Admin dashboard
            adminDashboardRoutes()
        }
    }
}
