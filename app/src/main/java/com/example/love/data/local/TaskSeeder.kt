package com.example.love.data.local

import com.example.love.data.model.RelationshipStage
import com.example.love.data.repository.ProgramRepository
import com.example.love.data.local.dao.TaskDao
import com.example.love.data.local.entity.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TaskSeeder {

    suspend fun seedIfNeeded(taskDao: TaskDao) = withContext(Dispatchers.IO) {
        // Если таблица уже заполнена "старыми" задачами (не под текущие stage.name),
        // на главной получится 0/0 звёзд. Поэтому проверяем, что для каждой стадии
        // есть ожидаемое количество упражнений (сейчас 5). Если нет — пересеиваем.

        val expectedPerStage = RelationshipStage.entries.associateWith { stage ->
            ProgramRepository.getProgramForStage(stage)?.exercises?.size ?: 0
        }

        val needsReseed = expectedPerStage.any { (stage, expected) ->
            if (expected == 0) false else taskDao.getByStage(stage.name).size != expected
        }

        if (taskDao.getAll().isEmpty() || needsReseed) {
            taskDao.deleteAll()
            val tasks = mutableListOf<TaskEntity>()
            RelationshipStage.entries.forEach { stage ->
                ProgramRepository.getProgramForStage(stage)?.exercises?.forEachIndexed { index, ex ->
                    tasks.add(
                        TaskEntity(
                            id = "${stage.name}_$index",
                            stage = stage.name,
                            title = ex.title,
                            description = ex.description
                        )
                    )
                }
            }
            taskDao.insertAll(tasks)
        }
    }
}