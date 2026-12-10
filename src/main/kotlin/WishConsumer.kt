package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicAck
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicNack
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import kotlinx.coroutines.Dispatchers

fun Application.wishConsumer(queueName: String, logName: String, failureLogName: String) {
    val specialWishes = environment.config.property("wishes.special").getList().toSet()
    rabbitmq {
        basicConsume {
            autoAck = false
            queue = queueName
            dispatcher = Dispatchers.rabbitMQ
            coroutinePollSize = 100

            deliverCallback<Wish> { item ->
                val wish = item.body
                if (wish.wish in specialWishes) {
                    basicNack {
                        deliveryTag = item.envelope.deliveryTag
                        requeue = false
                    }
                } else {
                    log.info(wish.toLogMessage(logName))
                    basicAck {
                        deliveryTag = item.envelope.deliveryTag
                    }
                }
            }

            deliverFailureCallback { message ->
                log.warn(
                    "$failureLogName | Nachricht konnte nicht deserialisiert werden: {}",
                    message.body.toString(Charsets.UTF_8)
                )
            }
        }
    }
}