package com.michaelpfefferconsulting

internal object RabbitmqNames {
    const val STANDARD_GIFT_QUEUE = "standard-gift-queue"
    const val EXPRESS_GIFT_QUEUE = "express-gift-queue"
    const val GIFT_WISH_EXCHANGE = "gift-wish-exchange"
    const val WISH_STANDARD_KEY = "wish.standard"
    const val WISH_EXPRESS_KEY = "wish.express"
    const val SPECIAL_ELF_REVIEW_DLQ = "special-elf-review-dlq"
    const val SPECIAL_ELF_REVIEW_DLX = "special-elf-review-dlx"
    const val SPECIAL_ELF_REVIEW_DEAD_LETTER = "special-elf-review-dead-letter"

    fun shippingKey(isLastMinute: Boolean) = if (isLastMinute) WISH_EXPRESS_KEY else WISH_STANDARD_KEY

    fun wishDestination(isSpecial: Boolean, isLastMinute: Boolean) = if (isSpecial) {
        SPECIAL_ELF_REVIEW_DLX to SPECIAL_ELF_REVIEW_DEAD_LETTER
    } else {
        GIFT_WISH_EXCHANGE to shippingKey(isLastMinute)
    }
}