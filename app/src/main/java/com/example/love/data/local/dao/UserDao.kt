package com.example.love.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.love.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: String): UserEntity?

    @Query("UPDATE users SET coupleId = :coupleId WHERE id = :userId")
    suspend fun updateCoupleId(userId: String, coupleId: String?)

    @Query("UPDATE users SET soloStage = :stage WHERE id = :userId")
    suspend fun updateSoloStage(userId: String, stage: String?)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}
