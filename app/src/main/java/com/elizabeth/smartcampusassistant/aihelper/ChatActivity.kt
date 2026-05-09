package com.elizabeth.smartcampusassistant.aihelper

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elizabeth.smartcampusassistant.R
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var editTextMessage: EditText
    private lateinit var btnSend: FloatingActionButton
    private lateinit var adapter: ChatAdapter
    private val messages = mutableListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        recyclerView = findViewById(R.id.recyclerViewChat)
        editTextMessage = findViewById(R.id.editTextMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Welcome message
        addMessage(Message("Hello! I'm your AI Campus Assistant. How can I help you today?", "ai"))

        btnSend.setOnClickListener {
            val text = editTextMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(Message(text, "user"))
                editTextMessage.setText("")
                
                // Simulate AI Response
                simulateAIResponse(text)
            }
        }

        // Handle back navigation
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun addMessage(message: Message) {
        messages.add(message)
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.smoothScrollToPosition(messages.size - 1)
    }

    private fun simulateAIResponse(userQuery: String) {
        // Here you would normally call your Gemini API
        // For now, let's provide a mock response
        val response = "I'm processing your request: \"$userQuery\". I'll be able to give you more detailed answers once the API integration is fully configured."
        addMessage(Message(response, "ai"))
    }
}
