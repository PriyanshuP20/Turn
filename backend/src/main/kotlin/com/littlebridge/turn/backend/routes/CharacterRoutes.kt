package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.db.Characters
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.characterRoutes() {
    route("/characters") {
        // Public: get all active characters
        get {
            val characters = transaction {
                Characters.selectAll()
                    .where { Characters.isActive eq true }
                    .orderBy(Characters.sortOrder to SortOrder.ASC)
                    .map { row ->
                        CharacterResponse(
                            id = row[Characters.id],
                            name = row[Characters.name],
                            displayName = row[Characters.displayName],
                            spriteUrl = row[Characters.spriteUrl],
                            unlockType = row[Characters.unlockType],
                            cost = row[Characters.cost],
                            sortOrder = row[Characters.sortOrder],
                            isActive = row[Characters.isActive],
                        )
                    }
            }
            call.respond(characters)
        }

        // Public: get a specific character
        get("/{id}") {
            val charId = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing character id"))

            val char = transaction {
                Characters.selectAll()
                    .where { Characters.id eq charId }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Character not found"))

            call.respond(
                CharacterResponse(
                    id = char[Characters.id],
                    name = char[Characters.name],
                    displayName = char[Characters.displayName],
                    spriteUrl = char[Characters.spriteUrl],
                    unlockType = char[Characters.unlockType],
                    cost = char[Characters.cost],
                    sortOrder = char[Characters.sortOrder],
                    isActive = char[Characters.isActive],
                ),
            )
        }

        // Admin: add/update a character
        authenticate("admin-jwt") {
            post {
                val request = call.receive<CharacterRequest>()

                if (request.id.isBlank() || request.name.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Character id and name required"))
                }

                val now = System.currentTimeMillis()
                transaction {
                    val existing = Characters.selectAll()
                        .where { Characters.id eq request.id }
                        .singleOrNull()

                    if (existing != null) {
                        Characters.update({ Characters.id eq request.id }) {
                            it[name] = request.name
                            it[displayName] = request.displayName
                            it[spriteUrl] = request.spriteUrl
                            it[unlockType] = request.unlockType
                            it[cost] = request.cost
                            it[sortOrder] = request.sortOrder
                        }
                    } else {
                        Characters.insert {
                            it[id] = request.id
                            it[name] = request.name
                            it[displayName] = request.displayName
                            it[spriteUrl] = request.spriteUrl
                            it[unlockType] = request.unlockType
                            it[cost] = request.cost
                            it[sortOrder] = request.sortOrder
                            it[isActive] = true
                            it[createdAt] = now
                        }
                    }
                }

                call.respond(
                    HttpStatusCode.Created,
                    CharacterResponse(
                        id = request.id,
                        name = request.name,
                        displayName = request.displayName,
                        spriteUrl = request.spriteUrl,
                        unlockType = request.unlockType,
                        cost = request.cost,
                        sortOrder = request.sortOrder,
                        isActive = true,
                    ),
                )
            }

            // Admin: deactivate a character
            delete("/{id}") {
                val charId = call.parameters["id"]
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing character id"))

                transaction {
                    Characters.update({ Characters.id eq charId }) {
                        it[isActive] = false
                    }
                }

                call.respond(mapOf("deleted" to true))
            }
        }
    }
}
