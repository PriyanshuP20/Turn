package com.littlebridge.turn.backend.routes

import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.healthRoute() {
    get("/health") {
        call.respond(mapOf("status" to "ok", "service" to "turn-backend"))
    }
}
