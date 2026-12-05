package com.michaelpfefferconsulting

import kotlinx.serialization.Serializable

@Serializable
data class GiftWish(
    val eventId: String? = null,
    val childName: String,
    val gift: String,
    val isLastMinute: Boolean
)