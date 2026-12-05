package com.michaelpfefferconsulting

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class WishlistRoutingTest {
    @Test
    fun `accepts a gift wish`() = testApplication {
        application {
            configureSerialization()
            configureRouting()
        }

        val response = client.post("/wishlist") {
            contentType(ContentType.Application.Json)
            setBody("""{"eventId":"christmas","childName":"Anna","gift":"Book","isLastMinute":false}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, World!", response.bodyAsText())
    }

    @Test
    fun `rejects a gift wish with missing fields`() = testApplication {
        application {
            configureSerialization()
            configureRouting()
        }

        val response = client.post("/wishlist") {
            contentType(ContentType.Application.Json)
            setBody("""{"eventId":"christmas"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}