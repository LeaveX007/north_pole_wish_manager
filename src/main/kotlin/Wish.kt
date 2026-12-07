package com.michaelpfefferconsulting

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Wish(
    @SerialName("event_id")
    val eventId: String,
    @SerialName("child_name")
    val childName: String,
    val gift: String,
    @SerialName("is_last_minute")
    val isLastMinute: Boolean
)