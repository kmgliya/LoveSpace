package com.example.love.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.love.data.local.entity.CompletedTaskEntity

@Dao
interface CompletedTaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completed: CompletedTaskEntity)

    @Query("SELECT * FROM completed_tasks WHERE coupleId = :coupleId")
    suspend fun getByCoupleId(coupleId: String): List<CompletedTaskEntity>

    @Query("DELETE FROM completed_tasks WHERE coupleId = :coupleId")
    suspend fun deleteByCoupleId(coupleId: String)

    @Query("DELETE FROM completed_tasks")
    suspend fun deleteAll()

    @Query("SELECT MAX(completedAt) FROM completed_tasks WHERE coupleId = :coupleId")
    suspend fun getLastCompletedTime(coupleId: String): Long?
}
