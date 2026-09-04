package com.littlebridge.turn.backend.routes

import com.littlebridge.turn.backend.models.ErrorResponse
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.receiveMultipart
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.utils.io.jvm.javaio.toInputStream
import java.io.File

fun Route.assetRoutes() {
    route("/assets") {
        // Public: serve static assets
        get("/{filename}") {
            val filename = call.parameters["filename"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing filename"))

            val assetsDir = File(System.getenv("ASSETS_DIR") ?: "/data/assets")
            val file = File(assetsDir, filename)

            if (!file.exists() || !file.isFile) {
                return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Asset not found"))
            }

            // Prevent path traversal
            if (!file.canonicalPath.startsWith(assetsDir.canonicalPath)) {
                return@get call.respond(HttpStatusCode.Forbidden, ErrorResponse("Access denied"))
            }

            val contentType = when {
                filename.endsWith(".png") -> ContentType.Image.PNG
                filename.endsWith(".jpg") || filename.endsWith(".jpeg") -> ContentType.Image.JPEG
                filename.endsWith(".webp") -> ContentType.parse("image/webp")
                filename.endsWith(".svg") -> ContentType.Image.SVG
                else -> ContentType.Application.OctetStream
            }

            call.respondBytes(file.readBytes(), contentType)
        }

        // Admin: upload an asset
        authenticate("admin-jwt") {
            post("/upload") {
                val multipart = call.receiveMultipart()
                var uploadedFile: File? = null

                multipart.forEachPart { part ->
                    if (part is PartData.FileItem) {
                        val originalFileName = part.originalFileName ?: "asset_${System.currentTimeMillis()}"
                        val assetsDir = File(System.getenv("ASSETS_DIR") ?: "/data/assets")
                        assetsDir.mkdirs()

                        val safeFileName = originalFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                        val file = File(assetsDir, safeFileName)

                        part.provider().toInputStream().use { input ->
                            file.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }

                        uploadedFile = file
                    }
                    part.dispose()
                }

                val file = uploadedFile
                    ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("No file uploaded"))

                val baseUrl = System.getenv("BASE_URL") ?: "https://turn-api-1oup.onrender.com"
                val assetUrl = "$baseUrl/api/assets/${file.name}"

                call.respond(mapOf(
                    "url" to assetUrl,
                    "filename" to file.name,
                ))
            }
        }
    }
}
