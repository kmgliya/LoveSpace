package com.example.love.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_tasks", primaryKeys = ["coupleId", "taskId"])
data class CompletedTaskEntity(
    val coupleId: String,
    val taskId: String,
    val completedBy: String,
    val completedAt: Long
)
