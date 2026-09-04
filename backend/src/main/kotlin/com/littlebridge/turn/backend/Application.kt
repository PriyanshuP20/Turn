package com.littlebridge.turn.backend

import com.littlebridge.turn.backend.config.AppConfig
import com.littlebridge.turn.backend.db.DatabaseFactory
import com.littlebridge.turn.backend.routes.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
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

    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configureSerialization()
        configureLogging()
        configureCORS()
        configureStatusPages()
        configureAuth(config)
        configureRouting(config)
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

fun Application.configureAuth(config: AppConfig) {
    install(Authentication) {
        bearer("firebase") {
            realm = "Turn API"
            authenticate { bearerCredential ->
                val token = bearerCredential.token
                config.firebaseAuthVerifier.verify(token)?.let { uid ->
                    UserIdPrincipal(uid)
                }
            }
        }
    }
}

fun Application.configureRouting(config: AppConfig) {
    DatabaseFactory.init(config.databaseUrl)

    routing {
        route("/api") {
            healthRoute()
            dailyLeaderboardRoutes(config)
            communityLevelRoutes(config)
        }
    }
}
