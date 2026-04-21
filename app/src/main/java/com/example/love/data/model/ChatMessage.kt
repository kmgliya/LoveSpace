package com.example.love.data.model

/**
 * Сообщение в общем чате пары.
 */
data class ChatMessage(
    val id: String = "",
    val coupleId: String = "",
    val senderId: String = "",
    val text: String = "",
    val createdAt: Long = 0L
)

