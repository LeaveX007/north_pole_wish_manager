package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.RabbitMQ
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.exchangeDeclare
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.queueBind
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.queueDeclare
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.ktor.server.application.*
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

fun Application.configureRabbitmq() {
    val connectionUri = environment.config.property("rabbitmq.url").getString()
    val connectionName = environment.config.property("rabbitmq.name").getString()
    val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        log.error("Weihnachtswerkstatt | Fehler bei der Verarbeitung von Geschenkewünschen", throwable)
    }
    val rabbitMQScope = CoroutineScope(SupervisorJob() + exceptionHandler)

    install(RabbitMQ) {
        uri = connectionUri
        defaultConnectionName = connectionName
        dispatcherThreadPollSize = 4
        tlsEnabled = false
        scope = rabbitMQScope
    }

    rabbitmq {
        queueBind {
            queue = RabbitmqNames.SPECIAL_ELF_REVIEW_DLQ
            exchange = RabbitmqNames.SPECIAL_ELF_REVIEW_DLX
            routingKey = RabbitmqNames.SPECIAL_ELF_REVIEW_DEAD_LETTER
            exchangeDeclare {
                exchange = RabbitmqNames.SPECIAL_ELF_REVIEW_DLX
                type = "direct"
            }
            queueDeclare {
                queue = RabbitmqNames.SPECIAL_ELF_REVIEW_DLQ
                durable = true
            }
        }
    }

    for ((queueName, key) in listOf(
        RabbitmqNames.STANDARD_GIFT_QUEUE to RabbitmqNames.WISH_STANDARD_KEY,
        RabbitmqNames.EXPRESS_GIFT_QUEUE to RabbitmqNames.WISH_EXPRESS_KEY
    )) {
        rabbitmq {
            queueBind {
                queue = queueName
                exchange = RabbitmqNames.GIFT_WISH_EXCHANGE
                routingKey = key
                exchangeDeclare {
                    exchange = RabbitmqNames.GIFT_WISH_EXCHANGE
                    type = "direct"
                }
                queueDeclare {
                    queue = queueName
                    arguments = mapOf(
                        "x-dead-letter-exchange" to RabbitmqNames.SPECIAL_ELF_REVIEW_DLX,
                        "x-dead-letter-routing-key" to RabbitmqNames.SPECIAL_ELF_REVIEW_DEAD_LETTER
                    )
                }
            }
        }
    }
}