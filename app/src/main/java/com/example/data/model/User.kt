package com.example.data.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isAdmin: Boolean = false,
    val balanceBdt: Double = 0.0,
    val totalSpentBdt: Double = 0.0,
    val isDisabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
