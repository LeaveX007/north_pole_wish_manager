package com.michaelpfefferconsulting

internal object RabbitmqNames {
    const val STANDARD_QUEUE = "standard-gift-queue"
    const val EXPRESS_QUEUE = "express-gift-queue"
    const val SHIPPING_EXCHANGE = "gift-wish-exchange"
    const val STANDARD_KEY = "wish.standard"
    const val EXPRESS_KEY = "wish.express"
    const val DEAD_LETTER_QUEUE = "special-elf-review-dlq"
    const val DEAD_LETTER_EXCHANGE = "special-elf-review-dlx"
    const val DEAD_LETTER_KEY = "special-elf-review-dead-letter"

    fun shippingKey(isLastMinute: Boolean) = if (isLastMinute) EXPRESS_KEY else STANDARD_KEY

    fun wishDestination(isSpecial: Boolean, isLastMinute: Boolean) = if (isSpecial) {
        DEAD_LETTER_EXCHANGE to DEAD_LETTER_KEY
    } else {
        SHIPPING_EXCHANGE to shippingKey(isLastMinute)
    }
}