package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.db.CommunityLevelValidation
import com.littlebridge.turn.backend.db.CommunityLevels
import com.littlebridge.turn.backend.models.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

private val json = Json { ignoreUnknownKeys = true }

fun Route.levelValidationRoutes() {
    route("/levels") {
        // Public: validate a level JSON
        post("/validate") {
            val request = call.receive<LevelValidationRequest>()

            val result = validateLevelJson(request.levelJson)
            call.respond(result)
        }
    }

    // Cron-triggered: validate all unvalidated community levels
    // Protected by VALIDATION_API_KEY env var (not JWT — for cron use)
    post("/cron/validate-community-levels") {
        val apiKey = call.request.headers["X-API-Key"]
        val expectedKey = System.getenv("VALIDATION_API_KEY") ?: ""

        if (expectedKey.isBlank() || apiKey != expectedKey) {
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid or missing API key"))
            return@post
        }

        val results = mutableListOf<Map<String, Any?>>()
        try {
            transaction {
                val allLevelIds = CommunityLevels
                    .select(CommunityLevels.id)
                    .map { it[CommunityLevels.id] }
                    .toSet()

                val validatedIds = CommunityLevelValidation
                    .select(CommunityLevelValidation.levelId)
                    .where { CommunityLevelValidation.validated eq true }
                    .map { it[CommunityLevelValidation.levelId] }
                    .toSet()

                val unvalidatedIds = allLevelIds - validatedIds

                for (levelId in unvalidatedIds) {
                    val levelRow = CommunityLevels.selectAll()
                        .where { CommunityLevels.id eq levelId }
                        .singleOrNull() ?: continue

                    val levelJson = levelRow[CommunityLevels.levelJson]
                    val result = validateLevelJson(levelJson)

                    CommunityLevelValidation.deleteWhere {
                        CommunityLevelValidation.levelId eq levelId
                    }
                    CommunityLevelValidation.insert {
                        it[CommunityLevelValidation.levelId] = levelId
                        it[validated] = true
                        it[solvable] = result.solvable
                        it[optimalMoves] = result.optimalMoves
                        it[validationError] = result.error
                        it[validatedAt] = System.currentTimeMillis()
                    }

                    results.add(mapOf(
                        "levelId" to levelId,
                        "solvable" to result.solvable,
                        "error" to result.error,
                    ))
                }
            }

            call.respond(mapOf(
                "status" to "ok",
                "validated" to results.size,
                "results" to results,
            ))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf(
                "status" to "error",
                "message" to (e.message ?: "Unknown error"),
            ))
        }
    }
}

fun validateLevelJson(levelJson: String): LevelValidationResponse {
    return try {
        val level = json.parseToJsonElement(levelJson).jsonObject

        val id = level["id"]?.jsonPrimitive?.contentOrNull
        val name = level["name"]?.jsonPrimitive?.contentOrNull
        val rows = level["rows"]?.jsonPrimitive?.intOrNull
        val columns = level["columns"]?.jsonPrimitive?.intOrNull
        val tiles = level["tiles"] as? JsonArray
        val objects = level["objects"] as? JsonArray
        val targets = level["targets"] as? JsonArray

        if (id.isNullOrBlank()) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Missing level id")
        }
        if (name.isNullOrBlank()) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Missing level name")
        }
        if (rows == null || rows <= 0 || rows > 50) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Invalid rows (must be 1-50)")
        }
        if (columns == null || columns <= 0 || columns > 50) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Invalid columns (must be 1-50)")
        }
        if (tiles == null || tiles.isEmpty()) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Missing tiles array")
        }
        if (objects == null) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Missing objects array")
        }
        if (targets == null || targets.isEmpty()) {
            return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Missing targets — level must have at least one target")
        }

        if (tiles.size != rows * columns) {
            return LevelValidationResponse(
                valid = false, solvable = false, optimalMoves = null,
                error = "Tiles count (${tiles.size}) doesn't match rows*columns (${rows * columns})",
            )
        }

        for ((index, obj) in objects.withIndex()) {
            val objMap = obj.jsonObject
            val objType = objMap["type"]?.jsonPrimitive?.contentOrNull
            val objRow = objMap["row"]?.jsonPrimitive?.intOrNull
            val objCol = objMap["column"]?.jsonPrimitive?.intOrNull

            if (objType.isNullOrBlank()) {
                return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Object $index missing type")
            }
            if (objRow == null || objRow < 0 || objRow >= rows) {
                return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Object $index has invalid row")
            }
            if (objCol == null || objCol < 0 || objCol >= columns) {
                return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Object $index has invalid column")
            }
        }

        for ((index, target) in targets.withIndex()) {
            val targetMap = target.jsonObject
            val targetRow = targetMap["row"]?.jsonPrimitive?.intOrNull
            val targetCol = targetMap["column"]?.jsonPrimitive?.intOrNull

            if (targetRow == null || targetRow < 0 || targetRow >= rows) {
                return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Target $index has invalid row")
            }
            if (targetCol == null || targetCol < 0 || targetCol >= columns) {
                return LevelValidationResponse(valid = false, solvable = false, optimalMoves = null, error = "Target $index has invalid column")
            }
        }

        val targetPositions = targets.map { t ->
            val tm = t.jsonObject
            (tm["row"]?.jsonPrimitive?.intOrNull ?: -1) to (tm["column"]?.jsonPrimitive?.intOrNull ?: -1)
        }.toSet()

        val objectPositions = objects.map { o ->
            val om = o.jsonObject
            (om["row"]?.jsonPrimitive?.intOrNull ?: -1) to (om["column"]?.jsonPrimitive?.intOrNull ?: -1)
        }.toSet()

        val hasMatchingObject = targetPositions.any { it in objectPositions }
        if (!hasMatchingObject) {
            return LevelValidationResponse(
                valid = true, solvable = false, optimalMoves = null,
                error = "No objects match target positions — level may be unsolvable",
            )
        }

        val rules = level["rules"]?.jsonObject
        val maxMoves = rules?.get("maxMoves")?.jsonPrimitive?.intOrNull

        LevelValidationResponse(
            valid = true,
            solvable = true,
            optimalMoves = maxMoves,
        )
    } catch (e: Exception) {
        LevelValidationResponse(
            valid = false, solvable = false, optimalMoves = null,
            error = "Invalid JSON: ${e.message}",
        )
    }
}
