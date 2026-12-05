package com.michaelpfefferconsulting

import kotlin.test.Test
import kotlin.test.assertEquals

class RabbitMqNamesTest {
    @Test
    fun `routes wishes by urgency`() {
        assertEquals("wish.standard", RabbitmqNames.shippingKey(false))
        assertEquals("wish.express", RabbitmqNames.shippingKey(true))
        assertEquals("standard-gift-queue", RabbitmqNames.STANDARD_QUEUE)
        assertEquals("express-gift-queue", RabbitmqNames.EXPRESS_QUEUE)
        assertEquals("special-elf-review-dlq", RabbitmqNames.DEAD_LETTER_QUEUE)
    }

    @Test
    fun `routes special wishes to review regardless of urgency`() {
        for (isLastMinute in listOf(false, true)) {
            assertEquals(
                RabbitmqNames.DEAD_LETTER_EXCHANGE to RabbitmqNames.DEAD_LETTER_KEY,
                RabbitmqNames.wishDestination(true, isLastMinute)
            )
            assertEquals(
                RabbitmqNames.SHIPPING_EXCHANGE to RabbitmqNames.shippingKey(isLastMinute),
                RabbitmqNames.wishDestination(false, isLastMinute)
            )
        }
    }
}