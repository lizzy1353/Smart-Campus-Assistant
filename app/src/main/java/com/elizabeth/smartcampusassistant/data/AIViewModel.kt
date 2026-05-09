package com.elizabeth.smartcampusassistant.data

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elizabeth.smartcampusassistant.BuildConfig
import com.elizabeth.smartcampusassistant.models.Message
import com.elizabeth.smartcampusassistant.models.MessageTypes
import com.google.ai.client.generativeai.GenerativeModel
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

class AIViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val currentUserId = auth.currentUser?.uid ?: "anonymous"
    
    // Node for AI chats: ai_chats/userId
    private val aiChatRef = database.getReference("ai_chats").child(currentUserId)

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private var timetableContext: String = ""

    init {
        loadTimetableContext()
        listenForMessages()
    }

    private fun loadTimetableContext() {
        try {
            timetableContext = getApplication<Application>().assets.open("timetable.json")
                .bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.e("AIViewModel", "Error loading timetable", e)
        }
    }

    private fun listenForMessages() {
        aiChatRef.orderByChild("timestamp").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messageList = mutableListOf<Message>()
                snapshot.children.forEach { doc ->
                    doc.getValue(Message::class.java)?.let { messageList.add(it) }
                }
                if (messageList.isEmpty()) {
                    // Add initial greeting if no messages exist
                    _messages.value = listOf(
                        Message(
                            id = "initial",
                            text = "Hello! I'm your AI Campus Assistant. I have access to the latest campus timetable. How can I help you today?",
                            senderId = "AI",
                            senderName = "AI Tutor",
                            messageType = MessageTypes.AI,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                } else {
                    _messages.value = messageList
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _error.value = error.message
            }
        })
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Save user message to RTDB
                val userMsgRef = aiChatRef.push()
                val userMessage = Message(
                    id = userMsgRef.key ?: "",
                    text = text,
                    senderId = currentUserId,
                    senderName = "Me",
                    messageType = MessageTypes.CHAT,
                    timestamp = System.currentTimeMillis()
                )
                userMsgRef.setValue(userMessage).await()

                // 2. Generate AI response
                if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "null") {
                    saveAIResponse("API Key missing. Please check local.properties.")
                } else {
                    val fullPrompt = """
                        You are a helpful Smart Campus Assistant. 
                        Here is the current campus timetable in JSON format:
                        $timetableContext
                        
                        Please answer the student's question based on this information if relevant.
                        If the information isn't in the timetable, answer to the best of your ability as a campus assistant.
                        
                        Student Question: $text
                    """.trimIndent()

                    val response = generativeModel.generateContent(fullPrompt)
                    val aiResponseText = response.text ?: "No response received."
                    saveAIResponse(aiResponseText)
                }
            } catch (e: Exception) {
                Log.e("AIViewModel", "Error", e)
                saveAIResponse("Error: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun saveAIResponse(text: String) {
        val aiMsgRef = aiChatRef.push()
        val aiMessage = Message(
            id = aiMsgRef.key ?: "",
            text = text,
            senderId = "AI",
            senderName = "AI Tutor",
            messageType = MessageTypes.AI,
            timestamp = System.currentTimeMillis()
        )
        aiMsgRef.setValue(aiMessage).await()
    }

    fun clearChat() {
        viewModelScope.launch {
            try {
                aiChatRef.removeValue().await()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
