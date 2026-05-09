package com.elizabeth.smartcampusassistant.models

import kotlinx.serialization.Serializable

@Serializable
data class TimetableEntry(
    val subject: String,
    val time: String,
    val room: String,
    val day: String,
    val instructor: String = ""
)
