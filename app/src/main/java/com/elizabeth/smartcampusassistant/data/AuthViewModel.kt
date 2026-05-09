package com.elizabeth.smartcampusassistant.data

import androidx.lifecycle.ViewModel
import com.elizabeth.smartcampusassistant.navigation.Routes
import com.elizabeth.smartcampusassistant.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.navigation.NavHostController

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val realtimeDb = FirebaseDatabase.getInstance().getReference("users")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun signup(name: String, email: String, pass: String, role: String, navController: NavHostController) {
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            _error.value = "All fields are required"
            return
        }

        _isLoading.value = true
        _error.value = null

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()

                    firebaseUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                        val user = User(
                            uid = firebaseUser.uid,
                            name = name,
                            email = email,
                            role = role
                        )

                        // Save user data only to Realtime Database
                        realtimeDb.child(firebaseUser.uid).setValue(user)
                            .addOnCompleteListener { dbTask ->
                                _isLoading.value = false
                                if (dbTask.isSuccessful) {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.SIGNUP) { inclusive = true }
                                    }
                                } else {
                                    _error.value = "Failed to save user data: ${dbTask.exception?.message}"
                                }
                            }
                    }
                } else {
                    _isLoading.value = false
                    _error.value = task.exception?.message
                }
            }
    }

    fun login(email: String, pass: String, navController: NavHostController) {
        if (email.isEmpty() || pass.isEmpty()) {
            _error.value = "All fields are required"
            return
        }

        _isLoading.value = true
        _error.value = null

        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                } else {
                    _error.value = task.exception?.message
                }
            }
    }

    fun logout(navController: NavHostController) {
        auth.signOut()
        navController.navigate(Routes.LOGIN) {
            popUpTo(Routes.HOME) { inclusive = true }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
