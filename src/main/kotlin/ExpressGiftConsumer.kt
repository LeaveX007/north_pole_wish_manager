package com.michaelpfefferconsulting

import io.ktor.server.application.*

fun Application.expressConsumer() {
    giftConsumer(RabbitmqNames.EXPRESS_GIFT_QUEUE, "🛷 Rentier-Express", "Rentier-Express")
}