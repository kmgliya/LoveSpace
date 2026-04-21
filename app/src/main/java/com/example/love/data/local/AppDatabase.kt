package com.example.love.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.love.data.local.dao.CompletedTaskDao
import com.example.love.data.local.dao.CoupleDao
import com.example.love.data.local.dao.TaskDao
import com.example.love.data.local.dao.TestAnswerDao
import com.example.love.data.local.dao.UserDao
import com.example.love.data.local.entity.CompletedTaskEntity
import com.example.love.data.local.entity.CoupleEntity
import com.example.love.data.local.entity.TaskEntity
import com.example.love.data.local.entity.TestAnswerEntity
import com.example.love.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CoupleEntity::class,
        TestAnswerEntity::class,
        TaskEntity::class,
        CompletedTaskEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun coupleDao(): CoupleDao
    abstract fun testAnswerDao(): TestAnswerDao
    abstract fun taskDao(): TaskDao
    abstract fun completedTaskDao(): CompletedTaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "love_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
