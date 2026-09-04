package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.db.Worlds
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.worldRoutes() {
    route("/worlds") {
        // Public: get all active worlds
        get {
            val worlds = transaction {
                Worlds.selectAll()
                    .where { Worlds.isActive eq true }
                    .orderBy(Worlds.sortOrder to SortOrder.ASC)
                    .map { row ->
                        WorldResponse(
                            id = row[Worlds.id].value,
                            worldNumber = row[Worlds.worldNumber],
                            themeName = row[Worlds.themeName],
                            bannerUrl = row[Worlds.bannerUrl],
                            backgroundUrl = row[Worlds.backgroundUrl],
                            levelStart = row[Worlds.levelStart],
                            levelEnd = row[Worlds.levelEnd],
                            comingSoon = row[Worlds.comingSoon],
                            sortOrder = row[Worlds.sortOrder],
                            isActive = row[Worlds.isActive],
                        )
                    }
            }
            call.respond(worlds)
        }

        // Public: get a specific world
        get("/{worldNumber}") {
            val worldNum = call.parameters["worldNumber"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid world number"))

            val world = transaction {
                Worlds.selectAll()
                    .where { Worlds.worldNumber eq worldNum }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("World not found"))

            call.respond(
                WorldResponse(
                    id = world[Worlds.id].value,
                    worldNumber = world[Worlds.worldNumber],
                    themeName = world[Worlds.themeName],
                    bannerUrl = world[Worlds.bannerUrl],
                    backgroundUrl = world[Worlds.backgroundUrl],
                    levelStart = world[Worlds.levelStart],
                    levelEnd = world[Worlds.levelEnd],
                    comingSoon = world[Worlds.comingSoon],
                    sortOrder = world[Worlds.sortOrder],
                    isActive = world[Worlds.isActive],
                ),
            )
        }

        // Admin: add/update a world
        authenticate("admin-jwt") {
            post {
                val request = call.receive<WorldRequest>()

                if (request.themeName.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Theme name required"))
                }

                val now = System.currentTimeMillis()
                val id = transaction {
                    val existing = Worlds.selectAll()
                        .where { Worlds.worldNumber eq request.worldNumber }
                        .singleOrNull()

                    if (existing != null) {
                        Worlds.update({ Worlds.worldNumber eq request.worldNumber }) {
                            it[themeName] = request.themeName
                            it[bannerUrl] = request.bannerUrl
                            it[backgroundUrl] = request.backgroundUrl
                            it[levelStart] = request.levelStart
                            it[levelEnd] = request.levelEnd
                            it[comingSoon] = request.comingSoon
                            it[sortOrder] = request.sortOrder
                            it[updatedAt] = now
                        }
                        existing[Worlds.id].value
                    } else {
                        Worlds.insertAndGetId {
                            it[worldNumber] = request.worldNumber
                            it[themeName] = request.themeName
                            it[bannerUrl] = request.bannerUrl
                            it[backgroundUrl] = request.backgroundUrl
                            it[levelStart] = request.levelStart
                            it[levelEnd] = request.levelEnd
                            it[comingSoon] = request.comingSoon
                            it[sortOrder] = request.sortOrder
                            it[createdAt] = now
                            it[updatedAt] = now
                        }.value
                    }
                }

                call.respond(
                    HttpStatusCode.Created,
                    WorldResponse(
                        id = id,
                        worldNumber = request.worldNumber,
                        themeName = request.themeName,
                        bannerUrl = request.bannerUrl,
                        backgroundUrl = request.backgroundUrl,
                        levelStart = request.levelStart,
                        levelEnd = request.levelEnd,
                        comingSoon = request.comingSoon,
                        sortOrder = request.sortOrder,
                        isActive = true,
                    ),
                )
            }

            // Admin: deactivate a world
            delete("/{worldNumber}") {
                val worldNum = call.parameters["worldNumber"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid world number"))

                transaction {
                    Worlds.update({ Worlds.worldNumber eq worldNum }) {
                        it[isActive] = false
                        it[updatedAt] = System.currentTimeMillis()
                    }
                }

                call.respond(mapOf("deleted" to true))
            }
        }
    }
}
