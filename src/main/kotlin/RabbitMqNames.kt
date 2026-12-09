package com.michaelpfefferconsulting

internal object RabbitmqNames {
    // Queues
    const val STANDARD_WISH_QUEUE = "standard-wish-queue"
    const val EXPRESS_WISH_QUEUE = "express-wish-queue"
    const val SPECIAL_ELF_REVIEW_QUEUE = "special-elf-review-dlq"

    // Exchange
    const val WISH_EXCHANGE = "wish-exchange"
    const val NORTHPOLE_EXCHANGE = "northpole-dlx"

    // Keys
    const val WISH_STANDARD_KEY = "wish.standard"
    const val WISH_EXPRESS_KEY = "wish.express"
}