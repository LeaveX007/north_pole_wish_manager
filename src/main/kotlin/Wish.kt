package com.michaelpfefferconsulting

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Wish(
    @SerialName("child_name")
    val childName: String,
    val gift: String,
    @SerialName("is_last_minute")
    val isLastMinute: Boolean = false
)