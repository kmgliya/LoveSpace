package com.example.love.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_answers", primaryKeys = ["userId", "questionId"])
data class TestAnswerEntity(
    val userId: String,
    val questionId: Int,
    val value: Int
)
