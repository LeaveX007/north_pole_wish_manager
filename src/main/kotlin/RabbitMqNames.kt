package com.michaelpfefferconsulting

internal object RabbitmqNames {
    // Queues
    const val STANDARD_GIFT_QUEUE = "standard-gift-queue"
    const val EXPRESS_GIFT_QUEUE = "express-gift-queue"
    const val SPECIAL_ELF_REVIEW_QUEUE = "special-elf-review-dlq"

    // Exchange
    const val GIFT_EXCHANGE = "gift-exchange"
    const val NORTHPOLE_EXCHANGE = "northpole-dlx"

    // KEys
    const val WISH_STANDARD_KEY = "wish.standard"
    const val WISH_EXPRESS_KEY = "wish.express"
}