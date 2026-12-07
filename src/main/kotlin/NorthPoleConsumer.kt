package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import kotlinx.coroutines.Dispatchers

fun Application.northPoleConsumer() {
    rabbitmq {
        basicConsume {
            autoAck = true
            queue = RabbitmqNames.EXPRESS_GIFT_QUEUE
            dispatcher = Dispatchers.rabbitMQ
            coroutinePollSize = 100

            deliverCallback<Wish> { item ->
                val wish = item.body
                log.info(wish.toLogMessage("🛷 Rentier-Express"))
            }

            deliverFailureCallback { message ->
                log.warn(
                    "Rentier-Express | Nachricht konnte nicht deserialisiert werden: {}",
                    message.body.toString(Charsets.UTF_8)
                )
            }
        }
    }
}