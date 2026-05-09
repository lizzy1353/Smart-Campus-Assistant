package com.elizabeth.smartcampusassistant.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class AssignmentStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED
}

enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val deadline: Long = System.currentTimeMillis(),
    val priority: Priority = Priority.MEDIUM,
    val status: AssignmentStatus = AssignmentStatus.PENDING,
    val fileUrl: String? = null,
    val fileName: String? = null
) {
    fun getFormattedDate(): String {
        return Instant.ofEpochMilli(deadline)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    }

    fun isOverdue(): Boolean {
        return deadline < System.currentTimeMillis() && status != AssignmentStatus.COMPLETED
    }
}
