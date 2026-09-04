package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.db.AdConfig
import com.littlebridge.turn.backend.db.PremiumConfig
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

fun Route.configRoutes() {
    route("/config") {
        // Public: get all ad config
        get("/ads") {
            val configs = transaction {
                AdConfig.selectAll()
                    .orderBy(AdConfig.placement to SortOrder.ASC)
                    .map { row ->
                        AdConfigResponse(
                            placement = row[AdConfig.placement],
                            enabled = row[AdConfig.enabled],
                            cooldownSeconds = row[AdConfig.cooldownSeconds],
                            updatedAt = row[AdConfig.updatedAt],
                        )
                    }
            }
            call.respond(configs)
        }

        // Public: get a specific ad placement config
        get("/ads/{placement}") {
            val placement = call.parameters["placement"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing placement"))

            val config = transaction {
                AdConfig.selectAll()
                    .where { AdConfig.placement eq placement }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Placement not found"))

            call.respond(
                AdConfigResponse(
                    placement = config[AdConfig.placement],
                    enabled = config[AdConfig.enabled],
                    cooldownSeconds = config[AdConfig.cooldownSeconds],
                    updatedAt = config[AdConfig.updatedAt],
                ),
            )
        }

        // Admin: update ad config
        authenticate("admin-jwt") {
            put("/ads") {
                val request = call.receive<AdConfigUpdateRequest>()

                if (request.placement.isBlank()) {
                    return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Placement required"))
                }

                transaction {
                    val existing = AdConfig.selectAll()
                        .where { AdConfig.placement eq request.placement }
                        .singleOrNull()

                    if (existing != null) {
                        AdConfig.update({ AdConfig.placement eq request.placement }) {
                            request.enabled?.let { e -> it[enabled] = e }
                            request.cooldownSeconds?.let { c -> it[cooldownSeconds] = c }
                            it[updatedAt] = System.currentTimeMillis()
                        }
                    } else {
                        AdConfig.insert {
                            it[placement] = request.placement
                            it[enabled] = request.enabled ?: true
                            it[cooldownSeconds] = request.cooldownSeconds ?: 60
                            it[updatedAt] = System.currentTimeMillis()
                        }
                    }
                }

                call.respond(mapOf("updated" to true))
            }
        }

        // Public: get all premium config
        get("/premium") {
            val configs = transaction {
                PremiumConfig.selectAll()
                    .orderBy(PremiumConfig.key to SortOrder.ASC)
                    .map { row ->
                        PremiumConfigResponse(
                            key = row[PremiumConfig.key],
                            value = row[PremiumConfig.value],
                            updatedAt = row[PremiumConfig.updatedAt],
                        )
                    }
            }
            call.respond(configs)
        }

        // Public: get a specific premium config value
        get("/premium/{key}") {
            val key = call.parameters["key"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing key"))

            val config = transaction {
                PremiumConfig.selectAll()
                    .where { PremiumConfig.key eq key }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Key not found"))

            call.respond(
                PremiumConfigResponse(
                    key = config[PremiumConfig.key],
                    value = config[PremiumConfig.value],
                    updatedAt = config[PremiumConfig.updatedAt],
                ),
            )
        }

        // Admin: update premium config
        authenticate("admin-jwt") {
            put("/premium") {
                val request = call.receive<PremiumConfigUpdateRequest>()

                if (request.key.isBlank()) {
                    return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Key required"))
                }

                transaction {
                    val existing = PremiumConfig.selectAll()
                        .where { PremiumConfig.key eq request.key }
                        .singleOrNull()

                    if (existing != null) {
                        PremiumConfig.update({ PremiumConfig.key eq request.key }) {
                            it[value] = request.value
                            it[updatedAt] = System.currentTimeMillis()
                        }
                    } else {
                        PremiumConfig.insert {
                            it[key] = request.key
                            it[value] = request.value
                            it[updatedAt] = System.currentTimeMillis()
                        }
                    }
                }

                call.respond(mapOf("updated" to true))
            }
        }
    }
}
