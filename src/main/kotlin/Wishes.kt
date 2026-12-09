package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicProperties
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicPublish
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.post
import io.ktor.server.routing.routing

fun Application.northPoleRouting() {
    routing {
        rabbitmq {
            post("/wish") {
                val wish = call.receive<Wish>()
                val exchangeName = when (wish.isLastMinute) {
                    true -> RabbitmqNames.WISH_EXPRESS_KEY
                    else -> RabbitmqNames.WISH_STANDARD_KEY
                }
                basicPublish {
                    exchange = RabbitmqNames.WISH_EXCHANGE
                    routingKey = exchangeName
                    properties = basicProperties {
                        correlationId = "jetbrains"
                        type = "plugin"
                        headers = mapOf("ktor" to "rabbitmq")
                    }
                    message {
                        wish
                    }
                    log.info(wish.toLogMessage("Wunsch versendet"))
                }
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}