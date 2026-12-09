package com.michaelpfefferconsulting

import io.ktor.server.application.*

fun Application.standardConsumer() {
    wishConsumer(RabbitmqNames.STANDARD_WISH_QUEUE, "Weihnachtswerkstatt", "Weihnachtswerkstatt")
}