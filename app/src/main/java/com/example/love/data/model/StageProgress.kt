package com.example.love.data.model

// Прогресс пары по стадии
data class StageProgress(
    val stage: RelationshipStage,
    val tasks: List<StageTask>,
    val isCurrentStage: Boolean,
    val isCompleted: Boolean
) {
    val completedCount: Int get() = tasks.count { it.isFullyCompleted }
    val totalCount: Int get() = tasks.size
    val progressPercent: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
}

