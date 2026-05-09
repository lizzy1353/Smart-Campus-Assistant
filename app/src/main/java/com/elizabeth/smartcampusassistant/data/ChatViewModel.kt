package com.elizabeth.smartcampusassistant.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elizabeth.smartcampusassistant.models.Message
import com.elizabeth.smartcampusassistant.models.MessageStatuses
import com.elizabeth.smartcampusassistant.models.MessageTypes
import com.elizabeth.smartcampusassistant.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel : ViewModel() {
    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val messagesRef = database.getReference("messages")
    private val typingRef = database.getReference("typing_indicators")
    private val presenceRef = database.getReference("presence")
    private val usersRef = database.getReference("users")

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _p2pMessages = MutableStateFlow<List<Message>>(emptyList())
    val p2pMessages: StateFlow<List<Message>> = _p2pMessages.asStateFlow()

    private val _userRole = MutableStateFlow("STUDENT")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isTyping = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isTyping: StateFlow<Map<String, Boolean>> = _isTyping.asStateFlow()

    private val _recentChatUsers = MutableStateFlow<List<UserWithUnread>>(emptyList())
    val recentChatUsers: StateFlow<List<UserWithUnread>> = _recentChatUsers.asStateFlow()

    init {
        listenForMessages()
        fetchUserRole()
        listenForTyping()
        setupPresence()
        fetchRecentChatUsersWithUnread()
    }

    private fun fetchRecentChatUsersWithUnread() {
        val currentUserId = auth.currentUser?.uid ?: return
        messagesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val interactedUserMap = mutableMapOf<String, Int>()
                val allMessages = mutableListOf<Message>()
                
                snapshot.children.forEach { doc ->
                    val message = doc.getValue(Message::class.java)
                    if (message != null) {
                        allMessages.add(message)
                        if (message.senderId == currentUserId && message.receiverId.isNotEmpty()) {
                            interactedUserMap[message.receiverId] = interactedUserMap.getOrDefault(message.receiverId, 0)
                        } else if (message.receiverId == currentUserId) {
                            val unreadCount = if (message.status != MessageStatuses.READ) 1 else 0
                            interactedUserMap[message.senderId] = interactedUserMap.getOrDefault(message.senderId, 0) + unreadCount
                        }
                    }
                }
                
                // Fetch user details for these IDs
                val usersWithUnread = mutableListOf<UserWithUnread>()
                val interactedUserIds = interactedUserMap.keys
                
                if (interactedUserIds.isEmpty()) {
                    _recentChatUsers.value = emptyList()
                    return
                }
                
                var count = 0
                interactedUserIds.forEach { uid ->
                    usersRef.child(uid).get().addOnSuccessListener { userSnapshot ->
                        userSnapshot.getValue(User::class.java)?.let { user ->
                            usersWithUnread.add(UserWithUnread(user, interactedUserMap[uid] ?: 0))
                        }
                        count++
                        if (count == interactedUserIds.size) {
                            _recentChatUsers.value = usersWithUnread.sortedByDescending { it.unreadCount > 0 }
                        }
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    data class UserWithUnread(
        val user: User,
        val unreadCount: Int
    )

    fun markAllAsRead(otherUserId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        messagesRef.get().addOnSuccessListener { snapshot ->
            snapshot.children.forEach { doc ->
                val message = doc.getValue(Message::class.java)
                if (message != null && 
                    message.senderId == otherUserId && 
                    message.receiverId == currentUserId && 
                    message.status != MessageStatuses.READ) {
                    doc.ref.child("status").setValue(MessageStatuses.READ)
                }
            }
        }
    }

    private fun setupPresence() {
        val uid = auth.currentUser?.uid ?: return
        val userPresenceRef = presenceRef.child(uid)
        
        database.getReference(".info/connected").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                if (connected) {
                    userPresenceRef.onDisconnect().setValue(
                        mapOf(
                            "isOnline" to false,
                            "lastSeen" to System.currentTimeMillis()
                        )
                    )
                    userPresenceRef.setValue(
                        mapOf(
                            "isOnline" to true,
                            "lastSeen" to System.currentTimeMillis()
                        )
                    )
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun listenForTyping() {
        typingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val typingMap = mutableMapOf<String, Boolean>()
                snapshot.children.forEach { doc ->
                    val uid = doc.key ?: return@forEach
                    val isTyping = doc.child("isTyping").getValue(Boolean::class.java) ?: false
                    val lastUpdate = doc.child("timestamp").getValue(Long::class.java) ?: 0L
                    
                    if (isTyping && System.currentTimeMillis() - lastUpdate < 5000) {
                        typingMap[uid] = true
                    }
                }
                _isTyping.value = typingMap
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun setTypingStatus(isTyping: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        typingRef.child(uid).setValue(
            mapOf(
                "isTyping" to isTyping,
                "timestamp" to System.currentTimeMillis()
            )
        )
    }

    private fun fetchUserRole() {
        val uid = auth.currentUser?.uid ?: return
        usersRef.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val role = snapshot.child("role").getValue(String::class.java) ?: "STUDENT"
                _userRole.value = role
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun listenForMessages() {
        messagesRef.orderByChild("timestamp").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messageList = mutableListOf<Message>()
                snapshot.children.forEach { doc ->
                    val message = doc.getValue(Message::class.java)
                    if (message != null) {
                        messageList.add(message)
                    }
                }
                _messages.value = messageList
            }
            override fun onCancelled(error: DatabaseError) {
                _error.value = "Failed to load messages: ${error.message}"
            }
        })
    }

    fun listenForP2PMessages(receiverId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        
        messagesRef.orderByChild("timestamp").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messageList = mutableListOf<Message>()
                snapshot.children.forEach { doc ->
                    val message = doc.getValue(Message::class.java)
                    if (message != null) {
                        // Filter for messages between current user and selected receiver
                        val isBetweenUsers = (message.senderId == currentUserId && message.receiverId == receiverId) ||
                                            (message.senderId == receiverId && message.receiverId == currentUserId)
                        
                        if (isBetweenUsers) {
                            messageList.add(message)
                        }
                    }
                }
                _p2pMessages.value = messageList
            }
            override fun onCancelled(error: DatabaseError) {
                _error.value = "Failed to load messages: ${error.message}"
            }
        })
    }

    fun sendMessage(text: String, senderId: String, senderName: String, receiverId: String = "", type: String = MessageTypes.CHAT) {
        if (text.isBlank()) return

        viewModelScope.launch {
            _isSending.value = true
            _error.value = null
            try {
                // Fetch profile data from Realtime Database
                val userSnapshot = usersRef.child(senderId).get().await()
                val profileImageUrl = userSnapshot.child("profileImageUrl").getValue(String::class.java) ?: ""

                val newMessageRef = messagesRef.push()
                val message = Message(
                    id = newMessageRef.key ?: "",
                    text = text.trim(),
                    senderId = senderId,
                    receiverId = receiverId,
                    senderName = senderName,
                    senderProfileImageUrl = profileImageUrl,
                    timestamp = System.currentTimeMillis(),
                    messageType = type,
                    status = MessageStatuses.SENT
                )
                newMessageRef.setValue(message).await()
            } catch (e: Exception) {
                _error.value = "Failed to send message: ${e.message}"
            } finally {
                _isSending.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
