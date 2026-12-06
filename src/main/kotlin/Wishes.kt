package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicProperties
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicPublish
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import kotlin.time.Duration.Companion.seconds

fun Application.northPoleRouting() {
    val children = environment.config.property("northPole.children").getList()
    val gifts = environment.config.property("northPole.gifts").getList()
    val specialGifts = environment.config.property("northPole.specialGifts").getList()
    routing {
        rabbitmq {
            get("/wish/{times}") {
                val times = call.parameters["times"]?.toInt() ?: 1
                val scope = CoroutineScope(Dispatchers.Default)
                scope.launch {
                    repeat(times) {
                        delay(2.seconds)
                        val eventId = UUID.randomUUID().toString()
                        val isLastMinute = kotlin.random.Random.nextBoolean()
                        val isSpecial = kotlin.random.Random.nextBoolean()
                        val gift = if (isSpecial) specialGifts.random() else gifts.random()
                        val (exchangeName, key) = RabbitmqNames.wishDestination(isSpecial, isLastMinute)
                        val wish = GiftWish(
                            eventId = eventId,
                            childName = children.random(),
                            gift = gift,
                            isLastMinute = isLastMinute,
                        )
                        basicPublish {
                            exchange = exchangeName
                            routingKey = key
                            properties = basicProperties {
                                correlationId = "jetbrains"
                                type = "plugin"
                                headers = mapOf("ktor" to "rabbitmq")
                            }
                            message {
                                wish
                            }
                        }
                        log.info("🎄 ${wish.childName} wünscht sich ${wish.gift} 🎁 | Wunschzettel: ${wish.eventId} | ${if (wish.isLastMinute) "⏰ Last Minute" else "✨ Rechtzeitig angekommen"}")
                    }
                }
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}