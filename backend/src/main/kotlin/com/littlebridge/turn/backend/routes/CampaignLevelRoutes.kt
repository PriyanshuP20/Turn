package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.db.CampaignLevels
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.campaignLevelRoutes() {
    route("/levels") {
        // Public: get all active campaign levels
        get {
            val levels = transaction {
                CampaignLevels.selectAll()
                    .where { CampaignLevels.isActive eq true }
                    .orderBy(CampaignLevels.worldId to SortOrder.ASC, CampaignLevels.levelNumber to SortOrder.ASC)
                    .map { row ->
                        CampaignLevelResponse(
                            id = row[CampaignLevels.id],
                            worldId = row[CampaignLevels.worldId],
                            levelNumber = row[CampaignLevels.levelNumber],
                            name = row[CampaignLevels.name],
                            levelJson = row[CampaignLevels.levelJson],
                            optimalMoves = row[CampaignLevels.optimalMoves],
                            isActive = row[CampaignLevels.isActive],
                            createdAt = row[CampaignLevels.createdAt],
                            updatedAt = row[CampaignLevels.updatedAt],
                        )
                    }
            }
            call.respond(levels)
        }

        // Public: get a specific level
        get("/{id}") {
            val levelId = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

            val level = transaction {
                CampaignLevels.selectAll()
                    .where { CampaignLevels.id eq levelId }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Level not found"))

            call.respond(
                CampaignLevelResponse(
                    id = level[CampaignLevels.id],
                    worldId = level[CampaignLevels.worldId],
                    levelNumber = level[CampaignLevels.levelNumber],
                    name = level[CampaignLevels.name],
                    levelJson = level[CampaignLevels.levelJson],
                    optimalMoves = level[CampaignLevels.optimalMoves],
                    isActive = level[CampaignLevels.isActive],
                    createdAt = level[CampaignLevels.createdAt],
                    updatedAt = level[CampaignLevels.updatedAt],
                ),
            )
        }

        // Admin: create a level
        authenticate("admin-jwt") {
            post {
                val request = call.receive<CampaignLevelRequest>()

                if (request.id.isBlank() || request.levelJson.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Level id and JSON required"))
                }

                val now = System.currentTimeMillis()
                transaction {
                    val existing = CampaignLevels.selectAll()
                        .where { CampaignLevels.id eq request.id }
                        .singleOrNull()

                    if (existing != null) {
                        CampaignLevels.update({ CampaignLevels.id eq request.id }) {
                            it[worldId] = request.worldId
                            it[levelNumber] = request.levelNumber
                            it[name] = request.name
                            it[levelJson] = request.levelJson
                            it[optimalMoves] = request.optimalMoves
                            it[updatedAt] = now
                        }
                    } else {
                        CampaignLevels.insert {
                            it[id] = request.id
                            it[worldId] = request.worldId
                            it[levelNumber] = request.levelNumber
                            it[name] = request.name
                            it[levelJson] = request.levelJson
                            it[optimalMoves] = request.optimalMoves
                            it[createdAt] = now
                            it[updatedAt] = now
                        }
                    }
                }

                call.respond(
                    HttpStatusCode.Created,
                    CampaignLevelResponse(
                        id = request.id,
                        worldId = request.worldId,
                        levelNumber = request.levelNumber,
                        name = request.name,
                        levelJson = request.levelJson,
                        optimalMoves = request.optimalMoves,
                        isActive = true,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }

            // Admin: deactivate (soft delete) a level
            delete("/{id}") {
                val levelId = call.parameters["id"]
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing level id"))

                transaction {
                    CampaignLevels.update({ CampaignLevels.id eq levelId }) {
                        it[isActive] = false
                        it[updatedAt] = System.currentTimeMillis()
                    }
                }

                call.respond(mapOf("deleted" to true))
            }
        }
    }
}
