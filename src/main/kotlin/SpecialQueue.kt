package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import java.nio.file.Path

fun Application.specialQueue() {
    routing {
        rabbitmq {
            basicConsume {
                autoAck = true
                queue = RabbitmqNames.SPECIAL_ELF_REVIEW_DLQ
                dispatcher = Dispatchers.rabbitMQ
                coroutinePollSize = 100

                deliverCallback<GiftWish> { item ->
                    val wish = item.body
                    log.info(wish.toLogMessage("🧝 Wichtelprüfung"))
                }

                deliverFailureCallback { message ->
                    log.warn(
                        "Wichtelprüfung | Nachricht konnte nicht deserialisiert werden: {}", message.body.toString(Charsets.UTF_8)
                    )
                }
            }
        }
    }
}