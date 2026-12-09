package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicAck
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicNack
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import kotlinx.coroutines.Dispatchers

fun Application.giftConsumer(queueName: String, logName: String, failureLogName: String) {
    val specialGifts = environment.config.property("gifts.special").getList().toSet()
    rabbitmq {
        basicConsume {
            autoAck = false
            queue = queueName
            dispatcher = Dispatchers.rabbitMQ
            coroutinePollSize = 100

            deliverCallback<Wish> { item ->
                val wish = item.body
                if (wish.gift in specialGifts) {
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