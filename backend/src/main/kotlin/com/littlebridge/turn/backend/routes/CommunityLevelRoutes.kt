package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.config.AppConfig
import com.littlebridge.turn.backend.db.*
import com.littlebridge.turn.backend.db.CommunityLevelValidation
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.minus
import org.jetbrains.exposed.sql.SqlExpressionBuilder.plus
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

fun Route.communityLevelRoutes(config: AppConfig) {
    route("/community-levels") {
        get {
            val sort = call.request.queryParameters["sort"] ?: "trending"
            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
            val callerUid = call.principal<UserIdPrincipal>()?.name

            val levels = transaction {
                val query = CommunityLevels.selectAll()

                val ordered = when (sort) {
                    "newest" -> query.orderBy(CommunityLevels.uploadedAt to SortOrder.DESC)
                    "best" -> query.orderBy(CommunityLevels.difficulty to SortOrder.ASC)
                    else -> query.orderBy(CommunityLevels.likes to SortOrder.DESC)
                }

                ordered.limit(limit.coerceIn(1, 100)).map { row ->
                    val levelId = row[CommunityLevels.id]
                    val likedByYou = callerUid?.let { uid ->
                        CommunityLikes.selectAll()
                            .where {
                                (CommunityLikes.levelId eq levelId) and
                                    (CommunityLikes.uid eq uid)
                            }
                            .count() > 0
                    } ?: false

                    val ratedByYou = callerUid?.let { uid ->
                        CommunityRatings.selectAll()
                            .where {
                                (CommunityRatings.levelId eq levelId) and
                                    (CommunityRatings.uid eq uid)
                            }
                            .singleOrNull()?.get(CommunityRatings.rating)
                    }

                    CommunityLevelResponse(
                        id = levelId,
                        name = row[CommunityLevels.name],
                        authorUid = row[CommunityLevels.authorUid],
                        authorName = row[CommunityLevels.authorName],
                        levelJson = row[CommunityLevels.levelJson],
                        likes = row[CommunityLevels.likes],
                        difficulty = row[CommunityLevels.difficulty],
                        ratingCount = row[CommunityLevels.ratingCount],
                        ratingAverage = if (row[CommunityLevels.ratingCount] > 0) {
                            row[CommunityLevels.ratingSum].toDouble() / row[CommunityLevels.ratingCount]
                        } else 0.0,
                        uploadedAt = row[CommunityLevels.uploadedAt],
                        likedByYou = likedByYou,
                        ratedByYou = ratedByYou,
                    )
                }
            }

            call.respond(levels)
        }

        get("/{id}") {
            val levelId = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

            val callerUid = call.principal<UserIdPrincipal>()?.name

            val level = transaction {
                CommunityLevels.selectAll()
                    .where { CommunityLevels.id eq levelId }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Level not found"))

            val likedByYou = callerUid?.let { uid ->
                transaction {
                    CommunityLikes.selectAll()
                        .where {
                            (CommunityLikes.levelId eq levelId) and
                                (CommunityLikes.uid eq uid)
                        }
                        .count() > 0
                }
            } ?: false

            val ratedByYou = callerUid?.let { uid ->
                transaction {
                    CommunityRatings.selectAll()
                        .where {
                            (CommunityRatings.levelId eq levelId) and
                                (CommunityRatings.uid eq uid)
                        }
                        .singleOrNull()?.get(CommunityRatings.rating)
                }
            }

            call.respond(
                CommunityLevelResponse(
                    id = level[CommunityLevels.id],
                    name = level[CommunityLevels.name],
                    authorUid = level[CommunityLevels.authorUid],
                    authorName = level[CommunityLevels.authorName],
                    levelJson = level[CommunityLevels.levelJson],
                    likes = level[CommunityLevels.likes],
                    difficulty = level[CommunityLevels.difficulty],
                    ratingCount = level[CommunityLevels.ratingCount],
                    ratingAverage = if (level[CommunityLevels.ratingCount] > 0) {
                        level[CommunityLevels.ratingSum].toDouble() / level[CommunityLevels.ratingCount]
                    } else 0.0,
                    uploadedAt = level[CommunityLevels.uploadedAt],
                    likedByYou = likedByYou,
                    ratedByYou = ratedByYou,
                ),
            )
        }

        authenticate("firebase") {
            post {
                val principal = call.principal<UserIdPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Authentication required"))

                val request = call.receive<CommunityLevelRequest>()

                if (request.name.isBlank() || request.name.length > 100) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid level name"))
                }
                if (request.levelJson.isBlank() || request.levelJson.length > 100_000) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid level data"))
                }

                val levelId = UUID.randomUUID().toString().take(20)
                val now = System.currentTimeMillis()

                transaction {
                    CommunityLevels.insert {
                        it[CommunityLevels.id] = levelId
                        it[CommunityLevels.name] = request.name
                        it[CommunityLevels.authorUid] = principal.name
                        it[CommunityLevels.authorName] = request.authorName
                        it[CommunityLevels.levelJson] = request.levelJson
                        it[CommunityLevels.uploadedAt] = now
                    }
                }

                call.respond(
                    HttpStatusCode.Created,
                    CommunityLevelResponse(
                        id = levelId,
                        name = request.name,
                        authorUid = principal.name,
                        authorName = request.authorName,
                        levelJson = request.levelJson,
                        likes = 0,
                        difficulty = 0.0,
                        ratingCount = 0,
                        ratingAverage = 0.0,
                        uploadedAt = now,
                    ),
                )
            }

            post("/{id}/likes") {
                val levelId = call.parameters["id"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

                val principal = call.principal<UserIdPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Authentication required"))

                val request = call.receive<LikeRequest>()

                if (request.uid != principal.name) {
                    return@post call.respond(HttpStatusCode.Forbidden, ErrorResponse("UID mismatch"))
                }

                val now = System.currentTimeMillis()
                val result = transaction {
                    val existing = CommunityLikes.selectAll()
                        .where {
                            (CommunityLikes.levelId eq levelId) and
                                (CommunityLikes.uid eq request.uid)
                        }
                        .singleOrNull()

                    if (existing == null) {
                        CommunityLikes.insert {
                            it[CommunityLikes.levelId] = levelId
                            it[CommunityLikes.uid] = request.uid
                            it[CommunityLikes.likedAt] = now
                        }
                        CommunityLevels.update({ CommunityLevels.id eq levelId }) {
                            it[likes] = likes + 1
                        }
                        val newCount = CommunityLevels.selectAll()
                            .where { CommunityLevels.id eq levelId }
                            .single()[CommunityLevels.likes]
                        LikeResponse(liked = true, likes = newCount)
                    } else {
                        CommunityLikes.deleteWhere {
                            (CommunityLikes.levelId eq levelId) and
                                (CommunityLikes.uid eq request.uid)
                        }
                        CommunityLevels.update({ CommunityLevels.id eq levelId }) {
                            it[likes] = likes - 1
                        }
                        val newCount = CommunityLevels.selectAll()
                            .where { CommunityLevels.id eq levelId }
                            .single()[CommunityLevels.likes]
                        LikeResponse(liked = false, likes = newCount)
                    }
                }

                call.respond(result)
            }

            post("/{id}/ratings") {
                val levelId = call.parameters["id"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

                val principal = call.principal<UserIdPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Authentication required"))

                val request = call.receive<RatingRequest>()

                if (request.uid != principal.name) {
                    return@post call.respond(HttpStatusCode.Forbidden, ErrorResponse("UID mismatch"))
                }
                if (request.rating !in 1..5) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Rating must be 1-5"))
                }

                val now = System.currentTimeMillis()
                val result = transaction {
                    val existing = CommunityRatings.selectAll()
                        .where {
                            (CommunityRatings.levelId eq levelId) and
                                (CommunityRatings.uid eq request.uid)
                        }
                        .singleOrNull()

                    val oldRating = existing?.get(CommunityRatings.rating)

                    if (existing == null) {
                        CommunityRatings.insert {
                            it[CommunityRatings.levelId] = levelId
                            it[CommunityRatings.uid] = request.uid
                            it[CommunityRatings.rating] = request.rating
                            it[CommunityRatings.ratedAt] = now
                        }
                        CommunityLevels.update({ CommunityLevels.id eq levelId }) {
                            it[ratingCount] = ratingCount + 1
                            it[ratingSum] = ratingSum + request.rating
                        }
                    } else {
                        CommunityRatings.update({
                            (CommunityRatings.levelId eq levelId) and
                                (CommunityRatings.uid eq request.uid)
                        }) {
                            it[CommunityRatings.rating] = request.rating
                        }
                        CommunityLevels.update({ CommunityLevels.id eq levelId }) {
                            it[ratingSum] = ratingSum + (request.rating - (oldRating ?: 0))
                        }
                    }

                    val level = CommunityLevels.selectAll()
                        .where { CommunityLevels.id eq levelId }
                        .single()
                    val count = level[CommunityLevels.ratingCount]
                    val sum = level[CommunityLevels.ratingSum]
                    val avg = if (count > 0) sum.toDouble() / count else 0.0

                    CommunityLevels.update({ CommunityLevels.id eq levelId }) {
                        it[difficulty] = avg
                    }

                    RatingResponse(rating = request.rating, ratingCount = count, ratingAverage = avg)
                }

                call.respond(result)
            }

            // Delete a community level (only by author)
            delete("/{id}") {
                val levelId = call.parameters["id"]
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

                val principal = call.principal<UserIdPrincipal>()
                    ?: return@delete call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Authentication required"))

                val deleted = transaction {
                    val level = CommunityLevels.selectAll()
                        .where { CommunityLevels.id eq levelId }
                        .singleOrNull()

                    if (level == null) {
                        false
                    } else if (level[CommunityLevels.authorUid] != principal.name) {
                        null // forbidden
                    } else {
                        CommunityLikes.deleteWhere { CommunityLikes.levelId eq levelId }
                        CommunityRatings.deleteWhere { CommunityRatings.levelId eq levelId }
                        CommunityLevels.deleteWhere { CommunityLevels.id eq levelId }
                        true
                    }
                }

                when (deleted) {
                    null -> call.respond(HttpStatusCode.Forbidden, ErrorResponse("You can only delete your own levels"))
                    false -> call.respond(HttpStatusCode.NotFound, ErrorResponse("Level not found"))
                    true -> call.respond(mapOf("deleted" to true))
                }
            }

            // Get levels by author
            get("/by-author/{uid}") {
                val authorUid = call.parameters["uid"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing author uid"))

                val principal = call.principal<UserIdPrincipal>()
                val isOwnProfile = principal?.name == authorUid

                val levels = transaction {
                    CommunityLevels.selectAll()
                        .where { CommunityLevels.authorUid eq authorUid }
                        .orderBy(CommunityLevels.uploadedAt to SortOrder.DESC)
                        .map { row ->
                            val levelId = row[CommunityLevels.id]
                            val validation = CommunityLevelValidation.selectAll()
                                .where { CommunityLevelValidation.levelId eq levelId }
                                .singleOrNull()

                            CommunityLevelByAuthorResponse(
                                id = levelId,
                                name = row[CommunityLevels.name],
                                authorName = row[CommunityLevels.authorName],
                                levelJson = row[CommunityLevels.levelJson],
                                likes = row[CommunityLevels.likes],
                                difficulty = row[CommunityLevels.difficulty],
                                uploadedAt = row[CommunityLevels.uploadedAt],
                                validated = validation?.get(CommunityLevelValidation.validated) ?: false,
                                solvable = validation?.get(CommunityLevelValidation.solvable) ?: false,
                            )
                        }
                }

                call.respond(levels)
            }
        }
    }
}
