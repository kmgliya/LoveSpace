package com.example.love.data.model

data class UserProfile(
    val userId: String,
    val email: String? = null,
    val displayName: String = "",
    val about: String = "",
    val funFact: String = "",
    val avatarEmoji: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

