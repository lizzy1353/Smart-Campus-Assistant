package com.elizabeth.smartcampusassistant.data

import androidx.lifecycle.ViewModel
import com.elizabeth.smartcampusassistant.models.Notification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NotificationViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("notifications")
    
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    init {
        fetchNotifications()
    }

    private fun fetchNotifications() {
        val userId = auth.currentUser?.uid ?: return
        database.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Notification>()
                for (child in snapshot.children) {
                    val notification = child.getValue(Notification::class.java)
                    notification?.let { list.add(it) }
                }
                _notifications.value = list.sortedByDescending { it.timestamp }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun markAsRead(notificationId: String) {
        val userId = auth.currentUser?.uid ?: return
        database.child(userId).child(notificationId).child("isRead").setValue(true)
    }
}
