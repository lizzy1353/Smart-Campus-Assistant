package com.elizabeth.smartcampusassistant.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val bio: String = "Hey there! I'm using Smart Campus.",
    val role: String = "STUDENT", // Possible values: "STUDENT", "ADMIN"
    val isOnline: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis()
)
