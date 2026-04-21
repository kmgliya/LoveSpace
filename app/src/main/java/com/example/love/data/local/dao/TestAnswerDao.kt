package com.example.love.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.love.data.local.entity.TestAnswerEntity

@Dao
interface TestAnswerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(answer: TestAnswerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(answers: List<TestAnswerEntity>)

    @Query("SELECT * FROM test_answers WHERE userId = :userId")
    suspend fun getByUserId(userId: String): List<TestAnswerEntity>

    @Query("DELETE FROM test_answers WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)

    @Query("DELETE FROM test_answers")
    suspend fun deleteAll()
}
