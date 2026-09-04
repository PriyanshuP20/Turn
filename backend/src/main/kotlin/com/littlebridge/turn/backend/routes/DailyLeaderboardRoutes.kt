package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.config.AppConfig
import com.littlebridge.turn.backend.db.DailyScores
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.dailyLeaderboardRoutes(config: AppConfig) {
    route("/daily-scores") {
        get("/{epochDay}") {
            val epochDay = call.parameters["epochDay"]?.toLongOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid epochDay"))

            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
            val callerUid = call.principal<UserIdPrincipal>()?.name

            val scores = transaction {
                DailyScores
                    .selectAll()
                    .where { DailyScores.epochDay eq epochDay }
                    .orderBy(DailyScores.moves to SortOrder.ASC)
                    .limit(limit.coerceIn(1, 100))
                    .map { row ->
                        DailyScoreResponse(
                            uid = row[DailyScores.uid],
                            displayName = row[DailyScores.displayName],
                            moves = row[DailyScores.moves],
                            stars = row[DailyScores.stars],
                            submittedAt = row[DailyScores.submittedAt],
                            isYou = row[DailyScores.uid] == callerUid,
                        )
                    }
            }

            call.respond(scores)
        }

        authenticate("firebase") {
            post("/{epochDay}") {
                val epochDay = call.parameters["epochDay"]?.toLongOrNull()
                    ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid epochDay"))

                val principal = call.principal<UserIdPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Authentication required"))

                val request = call.receive<DailyScoreRequest>()

                if (request.uid != principal.name) {
                    return@post call.respond(HttpStatusCode.Forbidden, ErrorResponse("UID mismatch"))
                }

                if (request.moves <= 0 || request.stars !in 0..3) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid score values"))
                }

                val now = System.currentTimeMillis()
                val result = transaction {
                    val existing = DailyScores
                        .selectAll()
                        .where {
                            (DailyScores.epochDay eq epochDay) and
                                (DailyScores.uid eq request.uid)
                        }
                        .singleOrNull()

                    if (existing == null) {
                        DailyScores.insert {
                            it[DailyScores.epochDay] = epochDay
                            it[DailyScores.uid] = request.uid
                            it[DailyScores.displayName] = request.displayName
                            it[DailyScores.moves] = request.moves
                            it[DailyScores.stars] = request.stars
                            it[DailyScores.submittedAt] = now
                        }
                        DailyScoreSubmitResult(accepted = true, isPersonalBest = true, moves = request.moves)
                    } else if (request.moves < existing[DailyScores.moves]) {
                        val prevStars = existing[DailyScores.stars]
                        DailyScores.update({
                            (DailyScores.epochDay eq epochDay) and
                                (DailyScores.uid eq request.uid)
                        }) {
                            it[DailyScores.displayName] = request.displayName
                            it[DailyScores.moves] = request.moves
                            it[DailyScores.stars] = maxOf(prevStars, request.stars)
                            it[DailyScores.submittedAt] = now
                        }
                        DailyScoreSubmitResult(accepted = true, isPersonalBest = true, moves = request.moves)
                    } else {
                        DailyScoreSubmitResult(
                            accepted = false,
                            isPersonalBest = false,
                            moves = existing[DailyScores.moves],
                        )
                    }
                }

                call.respond(result)
            }
        }
    }
}
