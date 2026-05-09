package com.elizabeth.smartcampusassistant.aihelper

data class Message(
    val text: String,
    val sender: String, // "user" or "ai"
    val timestamp: Long = System.currentTimeMillis()
)
