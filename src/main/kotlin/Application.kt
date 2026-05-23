package com.example

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
        })
    }

    // Создаём движок здесь, внутри модуля
    val engine = ComputationEngine()

    // Определяем маршруты прямо здесь
    routing {
        get("/") {
            call.respondText("Matrix computation service is running. Use POST /compute and GET /result/{id}")
        }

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