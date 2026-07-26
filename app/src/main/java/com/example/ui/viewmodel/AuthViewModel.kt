package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.User
import com.example.data.repository.NirobRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Unauthenticated : AuthState()
    data class AuthenticatedUser(val user: User) : AuthState()
    data class AuthenticatedAdmin(val user: User) : AuthState()
}

class AuthViewModel(
    private val repository: NirobRepository
) : ViewModel() {

    private val auth: FirebaseAuth? = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _adminLoginError = MutableStateFlow<String?>(null)
    val adminLoginError: StateFlow<String?> = _adminLoginError.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Auto sign-in or attach listener
        checkCurrentSession()
    }

    private fun checkCurrentSession() {
        val firebaseUser = auth?.currentUser
        if (firebaseUser != null) {
            handleGoogleUser(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: "user@gmail.com",
                displayName = firebaseUser.displayName ?: "Gamer User",
                photoUrl = firebaseUser.photoUrl?.toString() ?: ""
            )
        } else {
            // Default demo Google User for preview / first launch if not logged in
            val defaultUser = User(
                uid = "google_user_default",
                displayName = "Nirob Gamer (Google)",
                email = "nirobgamer11@gmail.com",
                photoUrl = "https://lh3.googleusercontent.com/a/default-user",
                isAdmin = false,
                balanceBdt = 0.0,
                totalSpentBdt = 0.0
            )
            _currentUser.value = defaultUser
            _authState.value = AuthState.AuthenticatedUser(defaultUser)
        }
    }

    fun handleGoogleUser(uid: String, email: String, displayName: String, photoUrl: String) {
        val existing = repository.users.value.find { it.uid == uid || it.email == email }
        val user = existing?.copy(
            displayName = displayName.ifBlank { existing.displayName },
            photoUrl = photoUrl.ifBlank { existing.photoUrl }
        ) ?: User(
            uid = uid,
            displayName = displayName.ifBlank { "Gamer User" },
            email = email,
            photoUrl = photoUrl,
            isAdmin = (email.lowercase() == "nirobrohman11@gmail.com"),
            createdAt = System.currentTimeMillis()
        )

        if (user.isDisabled) {
            _adminLoginError.value = "Your account has been disabled by admin."
            _authState.value = AuthState.Unauthenticated
            return
        }

        repository.saveUser(user)
        _currentUser.value = user
        _authState.value = if (user.isAdmin) AuthState.AuthenticatedAdmin(user) else AuthState.AuthenticatedUser(user)
    }

    // Google Sign-In simulation / integration handler
    fun performGoogleSignIn(accountName: String = "User Gmail") {
        viewModelScope.launch {
            val generatedUid = "google_user_" + accountName.hashCode()
            val gmail = if (accountName.contains("@")) accountName else "${accountName.lowercase().replace(" ", "")}@gmail.com"
            handleGoogleUser(
                uid = generatedUid,
                email = gmail,
                displayName = accountName,
                photoUrl = ""
            )
        }
    }

    // Separate Admin Login
    fun loginAdmin(usernameInput: String, passwordInput: String): Boolean {
        _adminLoginError.value = null
        if (usernameInput.isBlank() || passwordInput.isBlank()) {
            _adminLoginError.value = "Please enter both admin username and password."
            return false
        }

        val isValid = repository.verifyAdminCredentials(usernameInput, passwordInput)
        if (isValid) {
            val adminUser = User(
                uid = "admin_master_11",
                displayName = "Main Admin",
                email = "nirobrohman11@gmail.com",
                photoUrl = "",
                isAdmin = true
            )
            repository.saveUser(adminUser)
            _currentUser.value = adminUser
            _authState.value = AuthState.AuthenticatedAdmin(adminUser)
            _adminLoginError.value = null
            return true
        } else {
            _adminLoginError.value = "Invalid Admin Username or Password!"
            return false
        }
    }

    fun exitAdminPanel() {
        val current = _currentUser.value
        if (current != null && current.isAdmin) {
            val normalUser = current.copy(isAdmin = false)
            _currentUser.value = normalUser
            _authState.value = AuthState.AuthenticatedUser(normalUser)
        }
    }

    fun logout() {
        auth?.signOut()
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
    }

    fun clearAdminError() {
        _adminLoginError.value = null
    }
}
