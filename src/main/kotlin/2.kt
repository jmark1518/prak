package com.example

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(engine: ComputationEngine) {
    routing {
        post("/compute") {
            val request = call.receive<ComputeRequest>()
            val id = engine.submit(request)
            call.respond(ComputeResponse(id))
        }

        get("/result/{id}") {
            val id = call.parameters["id"] ?: throw IllegalArgumentException("Missing id")
            val result = engine.getResult(id)
            if (result != null) {
                call.respond(result)
            } else {
                call.respondText("Result not found", status = io.ktor.http.HttpStatusCode.NotFound)
            }
        }
    }
}