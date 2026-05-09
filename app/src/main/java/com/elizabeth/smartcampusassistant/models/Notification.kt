package com.elizabeth.smartcampusassistant.models

data class Notification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "GENERAL" // e.g., "ASSIGNMENT", "MESSAGE", "CAMPUS_NEWS"
)
