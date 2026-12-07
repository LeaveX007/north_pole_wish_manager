package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.RabbitMQ
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicNack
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
            exchange = RabbitmqNames.GIFT_EXCHANGE
            queue = RabbitmqNames.STANDARD_GIFT_QUEUE
            routingKey = RabbitmqNames.WISH_STANDARD_KEY
            exchangeDeclare {
                exchange = RabbitmqNames.GIFT_EXCHANGE
                type = "direct"
            }
            queueDeclare {
                queue = RabbitmqNames.STANDARD_GIFT_QUEUE
                durable = true
                arguments = mapOf(
                    "x-dead-letter-exchange" to RabbitmqNames.NORTHPOLE_EXCHANGE,
                    "x-dead-letter-routing-key" to "dlq-dlx"
                )
            }
        }
        queueBind {
            exchange = RabbitmqNames.GIFT_EXCHANGE
            queue = RabbitmqNames.EXPRESS_GIFT_QUEUE
            routingKey = RabbitmqNames.WISH_EXPRESS_KEY
            queueDeclare {
                queue = RabbitmqNames.EXPRESS_GIFT_QUEUE
                durable = true
                arguments = mapOf(
                    "x-dead-letter-exchange" to RabbitmqNames.NORTHPOLE_EXCHANGE,
                    "x-dead-letter-routing-key" to "dlq-dlx"
                )
            }
        }
        queueBind {
            exchange = RabbitmqNames.NORTHPOLE_EXCHANGE
            queue = RabbitmqNames.SPECIAL_ELF_REVIEW_QUEUE
            routingKey = "dlq-dlx"
            exchangeDeclare {
                exchange = RabbitmqNames.NORTHPOLE_EXCHANGE
                type = "direct"
            }
            queueDeclare {
                queue = RabbitmqNames.SPECIAL_ELF_REVIEW_QUEUE
                durable = true
            }
        }

        expressConsumer()
        specialConsumer()
        standardConsumer()
    }

}