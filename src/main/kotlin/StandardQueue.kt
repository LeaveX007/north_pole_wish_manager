package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import java.nio.file.Path

fun Application.standardQueue() {
    routing {
        rabbitmq {
            basicConsume {
                autoAck = true
                queue = RabbitmqNames.STANDARD_GIFT_QUEUE
                dispatcher = Dispatchers.rabbitMQ
                coroutinePollSize = 100

                deliverCallback<GiftWish> { item ->
                    val wish = item.body
                    println("🎄 Weihnachtswerkstatt: ${wish.childName} wünscht sich ${wish.gift} 🎁 | Wunschzettel: ${wish.eventId} | ${if (wish.isLastMinute) "⏰ Last Minute" else "✨ Rechtzeitig angekommen"}")
                }

                deliverFailureCallback { message ->
                    log.info(
                        "Received undeliverable message (deserialization failed): ${message.body.toString(Charsets.UTF_8)}"
                    )
                }
            }
        }
    }
}