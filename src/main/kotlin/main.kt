package com.michaelpfefferconsulting

import io.ktor.server.application.Application
import io.ktor.server.application.ServerReady

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.northPoleWelcome() {
    monitor.subscribe(ServerReady) {
        println(
            """
                    *          .        *          .
              .          *           .        *
                               _..._
                             .'     '.       *
                            /  .---.  \
                           |  /     \  |       .
              *            |  |     |  |
                           |  |_____|  |
                     /\    |   _   _   |        /\
                    /  \   |  | | | |  |       /  \
                   / /\ \  |__|_|_|_|__|      / /\ \
                  /______\    |     |        /______\
                     ||       |     |           ||
                 +---------------------+
                 |       NORDPOL       |
                 +---------------------+
                           |   |
              ~~~~~~~~~~~~~|   |~~~~~~~~~~~~~~~~~~~~
                 *    Willkommen am Nordpol!    *
            """.trimIndent()
        )
    }
}
