package com.example.love.data.repository

import android.content.Context
import com.example.love.data.local.AppDatabase
import com.example.love.data.local.TaskSeeder
import com.example.love.data.local.entity.CompletedTaskEntity
import com.example.love.data.model.RelationshipStage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProgressRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val taskDao = db.taskDao()
    private val completedTaskDao = db.completedTaskDao()
    private val coupleDao = db.coupleDao()

    suspend fun ensureTasksSeeded() {
        TaskSeeder.seedIfNeeded(taskDao)
    }

    fun progressForCouple(coupleId: String): Flow<ProgressState> = flow {
        if (coupleId.isBlank()) return@flow
        ensureTasksSeeded()

        val couple = coupleDao.getById(coupleId) ?: return@flow

        val stage = RelationshipStage.entries.find { it.name == couple.stage }
            ?: RelationshipStage.SPARK

        val tasksForStage = taskDao.getByStage(couple.stage)
        val completed = completedTaskDao.getByCoupleId(coupleId)
        val completedIds = completed.map { it.taskId }.toSet()

        val total = tasksForStage.size
        val done = tasksForStage.count { it.id in completedIds }
        val percent = if (total > 0) (done * 100) / total else 0

        emit(
            ProgressState(
                stage = stage,
                constellationName = stage.constellationName(),
                constellationColor = stage.constellationColor(),
                totalTasks = total,
                completedCount = done,
                percentComplete = percent,
                isStageComplete = done >= total && total > 0,
                motivatingMessage = getMotivatingMessage(percent, stage)
            )
        )
    }

    private fun getMotivatingMessage(percent: Int, stage: RelationshipStage): String = when (stage) {
        RelationshipStage.SPARK ->
            if (percent >= 100) "Созвездие Близнецы сложилось — вы собрали основу близости. ✦"
            else "✦ Близнецы: наслаждайтесь романтикой и узнавайте друг друга глубже."
        RelationshipStage.LANDING ->
            if (percent >= 100) "Созвездие Лира сложилось — вы научились беречь связь в быту. ✦"
            else "✦ Лира: маленькие ритуалы помогают не потерять тепло."
        RelationshipStage.TURBULENCE ->
            if (percent >= 100) "Созвездие Феникс сложилось — вы прошли через огонь и стали крепче. ✦"
            else "✦ Феникс: говорите про чувства, не ищите виноватых."
        RelationshipStage.FOUNDATION ->
            if (percent >= 100) "Созвездие Орион сложилось — вы построили устойчивый фундамент. ✦"
            else "✦ Орион: договорённости и привычки превращают любовь в действие."
        RelationshipStage.HARMONY ->
            if (percent >= 100) "Созвездие Лебедь сложилось — вы Мастера Отношений. ✦"
            else "✦ Лебедь: укрепляйте общую миссию и берегите ритуалы."
    }

    suspend fun completeTask(coupleId: String, taskId: String, completedBy: String) {
        completedTaskDao.insert(
            CompletedTaskEntity(coupleId, taskId, completedBy, System.currentTimeMillis())
        )
    }

    suspend fun updateCoupleStage(coupleId: String, stage: RelationshipStage) {
        coupleDao.updateStage(coupleId, stage.name)
    }

    data class ProgressState(
        val stage: RelationshipStage,
        val constellationName: String,       // "Феникс 🦅"
        val constellationColor: Long,        // цвет стадии как Long (0xFFEF4444)
        val totalTasks: Int,
        val completedCount: Int,
        val percentComplete: Int,
        val isStageComplete: Boolean,        // все звёзды зажжены
        val motivatingMessage: String
    )
}

// Extension-функции стадий — используются везде в приложении
fun RelationshipStage.constellationName(): String = when (this) {
    RelationshipStage.SPARK      -> "Близнецы ♊"
    RelationshipStage.LANDING    -> "Лира 🎵"
    RelationshipStage.TURBULENCE -> "Феникс 🦅"
    RelationshipStage.FOUNDATION -> "Орион ⚔️"
    RelationshipStage.HARMONY    -> "Лебедь 🦢"
}

fun RelationshipStage.constellationColor(): Long = when (this) {
    RelationshipStage.SPARK      -> 0xFFFF6B9D
    RelationshipStage.LANDING    -> 0xFFA78BFA
    RelationshipStage.TURBULENCE -> 0xFFEF4444
    RelationshipStage.FOUNDATION -> 0xFF3B82F6
    RelationshipStage.HARMONY    -> 0xFF14B8A6
}