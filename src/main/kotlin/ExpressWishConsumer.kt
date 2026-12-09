package com.michaelpfefferconsulting

import io.ktor.server.application.*

fun Application.expressConsumer() {
    wishConsumer(RabbitmqNames.EXPRESS_WISH_QUEUE, "🛷 Rentier-Express", "Rentier-Express")
}