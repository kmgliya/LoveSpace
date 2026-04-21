package com.example.love.data.model

enum class DateInviteStatus { PENDING, ACCEPTED, DECLINED }

data class DateInvite(
    val id: String,
    val coupleId: String,
    val createdByUserId: String,
    val title: String,
    val dateText: String,
    val timeText: String,
    val moodText: String,
    val status: DateInviteStatus = DateInviteStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

