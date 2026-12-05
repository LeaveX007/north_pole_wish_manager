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
            queue = RabbitmqNames.DEAD_LETTER_QUEUE
            exchange = RabbitmqNames.DEAD_LETTER_EXCHANGE
            routingKey = RabbitmqNames.DEAD_LETTER_KEY
            exchangeDeclare {
                exchange = RabbitmqNames.DEAD_LETTER_EXCHANGE
                type = "direct"
            }
            queueDeclare {
                queue = RabbitmqNames.DEAD_LETTER_QUEUE
                durable = true
            }
        }
    }

    for ((queueName, key) in listOf(
        RabbitmqNames.STANDARD_QUEUE to RabbitmqNames.STANDARD_KEY,
        RabbitmqNames.EXPRESS_QUEUE to RabbitmqNames.EXPRESS_KEY
    )) {
        rabbitmq {
            queueBind {
                queue = queueName
                exchange = RabbitmqNames.SHIPPING_EXCHANGE
                routingKey = key
                exchangeDeclare {
                    exchange = RabbitmqNames.SHIPPING_EXCHANGE
                    type = "direct"
                }
                queueDeclare {
                    queue = queueName
                    arguments = mapOf(
                        "x-dead-letter-exchange" to RabbitmqNames.DEAD_LETTER_EXCHANGE,
                        "x-dead-letter-routing-key" to RabbitmqNames.DEAD_LETTER_KEY
                    )
                }
            }
        }
    }
}