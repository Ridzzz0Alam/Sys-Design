package com.sysdesign.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import java.security.MessageDigest

private val log = LoggerFactory.getLogger("SysDesignServer")

fun main() {
    val config = ServerConfig.fromEnv()
    val db = Db.connect(config.databaseUrl)
    val service = SyncService(db)
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module(config.apiToken, service)
    }.start(wait = true)
}

data class ServerConfig(val databaseUrl: String, val apiToken: String, val port: Int) {
    companion object {
        fun fromEnv(): ServerConfig {
            val url = System.getenv("DATABASE_URL") ?: error("DATABASE_URL is not set (see server/.env.example)")
            val token = System.getenv("API_TOKEN") ?: error("API_TOKEN is not set (see server/.env.example)")
            require(token.length >= 16) { "API_TOKEN should be at least 16 characters" }
            return ServerConfig(url, token, System.getenv("PORT")?.toIntOrNull() ?: 8080)
        }
    }
}

fun Application.module(apiToken: String, service: SyncService) {
    install(CallLogging)
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; encodeDefaults = true })
    }
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            log.error("Request failed", cause)
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (cause.message ?: "server error")))
        }
    }
    install(Authentication) {
        bearer("token") {
            authenticate { credential ->
                // Constant-time comparison so the token can't be guessed by timing.
                if (MessageDigest.isEqual(credential.token.toByteArray(), apiToken.toByteArray())) UserIdPrincipal("me") else null
            }
        }
    }
    routing {
        get("/health") { call.respondText("ok") }
        authenticate("token") {
            get("/api/sync") { call.respond(service.snapshot()) }
            post("/api/sync") {
                val incoming = call.receive<SyncPayload>()
                call.respond(service.mergeAndSnapshot(incoming))
            }
        }
    }
}
