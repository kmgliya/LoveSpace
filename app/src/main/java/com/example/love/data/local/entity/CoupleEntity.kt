package com.example.love.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "couples")
data class CoupleEntity(
    @PrimaryKey val id: String,
    val stage: String,
    val createdAt: Long
)
