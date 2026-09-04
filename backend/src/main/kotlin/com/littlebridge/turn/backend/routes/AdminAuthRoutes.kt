package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.auth.JwtService
import com.littlebridge.turn.backend.db.AdminUsers
import com.littlebridge.turn.backend.models.AdminLoginRequest
import com.littlebridge.turn.backend.models.AdminLoginResponse
import com.littlebridge.turn.backend.models.ErrorResponse
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

fun Route.adminAuthRoutes(jwtService: JwtService) {
    route("/admin") {
        post("/login") {
            val request = call.receive<AdminLoginRequest>()

            if (request.username.isBlank() || request.password.isBlank()) {
                return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Username and password required"))
            }

            val admin = transaction {
                AdminUsers.selectAll()
                    .where { AdminUsers.username eq request.username }
                    .singleOrNull()
            }

            if (admin == null || !BCrypt.checkpw(request.password, admin[AdminUsers.passwordHash])) {
                return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
            }

            val session = jwtService.createToken(
                username = admin[AdminUsers.username],
                role = admin[AdminUsers.role],
            )

            call.respond(
                AdminLoginResponse(
                    token = session.token,
                    username = session.username,
                    role = session.role,
                ),
            )
        }

        // Verify token is valid
        authenticate("admin-jwt") {
            get("/me") {
                val principal = call.principal<UserIdPrincipal>()
                call.respond(
                    mapOf(
                        "username" to (principal?.name ?: "unknown"),
                        "authenticated" to true,
                    ),
                )
            }
        }
    }
}
