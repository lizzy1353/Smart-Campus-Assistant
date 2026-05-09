package com.elizabeth.smartcampusassistant.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Message(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val receiverId: String = "", // Added receiverId for P2P chat
    val senderName: String = "",
    val senderProfileImageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: String = "CHAT", // Using String for better Firebase RTDB compatibility
    val status: String = "SENT"       // Using String for better Firebase RTDB compatibility
)

object MessageTypes {
    const val CHAT = "CHAT"
    const val ANNOUNCEMENT = "ANNOUNCEMENT"
    const val AI = "AI"
}

object MessageStatuses {
    const val SENDING = "SENDING"
    const val SENT = "SENT"
    const val DELIVERED = "DELIVERED"
    const val READ = "READ"
}
