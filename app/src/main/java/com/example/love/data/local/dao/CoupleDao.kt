package com.example.love.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.love.data.local.entity.CoupleEntity

@Dao
interface CoupleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(couple: CoupleEntity)

    @Query("SELECT * FROM couples WHERE id = :id")
    suspend fun getById(id: String): CoupleEntity?

    @Query("UPDATE couples SET stage = :stage WHERE id = :id")
    suspend fun updateStage(id: String, stage: String)

    @Query("DELETE FROM couples WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM couples")
    suspend fun deleteAll()
}
