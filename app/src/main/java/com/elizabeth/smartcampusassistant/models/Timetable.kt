package com.elizabeth.smartcampusassistant.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable")
data class Timetable(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String = "",
    val day: String = "", // e.g., Monday, Tuesday
    val startTime: String = "", // e.g., 08:00 AM
    val endTime: String = "", // e.g., 10:00 AM
    val room: String = "",
    val instructor: String = ""
)
