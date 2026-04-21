package com.example.love.data.model

// Задание = звезда в созвездии
data class StageTask(
    val id: String,
    val stageId: String,
    val title: String,
    val description: String,
    val starIndex: Int,           // позиция звезды в созвездии (0..4)
    val isCompletedByMe: Boolean = false,
    val isCompletedByPartner: Boolean = false,
    val isUnlocked: Boolean = false
) {
    val isFullyCompleted: Boolean
        get() = isCompletedByMe && isCompletedByPartner
}

