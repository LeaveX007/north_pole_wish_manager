package com.michaelpfefferconsulting

import io.ktor.server.application.*

fun Application.standardConsumer() {
    giftConsumer(RabbitmqNames.STANDARD_GIFT_QUEUE, "Weihnachtswerkstatt", "Weihnachtswerkstatt")
}