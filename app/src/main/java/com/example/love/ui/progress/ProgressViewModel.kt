package com.example.love.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.love.data.local.StageTasksData
import com.example.love.data.model.RelationshipStage
import com.example.love.data.model.StageProgress
import com.example.love.data.model.StageTask
import com.example.love.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    /** Реальная стадия пары с главного экрана (из Room после теста). */
    initialStage: RelationshipStage = RelationshipStage.SPARK
) : ViewModel() {

    private val _allStagesProgress = MutableStateFlow<List<StageProgress>>(emptyList())
    val allStagesProgress: StateFlow<List<StageProgress>> = _allStagesProgress.asStateFlow()

    private val _currentStage = MutableStateFlow(initialStage)
    val currentStage: StateFlow<RelationshipStage> = _currentStage.asStateFlow()

    init {
        viewModelScope.launch {
            val current = _currentStage.value
            val stages = RelationshipStage.values().map { stage ->
                val tasks = StageTasksData.getTasksForStage(stage)
                val stageIndex = RelationshipStage.values().indexOf(stage)
                val currentIndex = RelationshipStage.values().indexOf(current)
                val isCurrentStage = stage == current
                val isCompleted = stageIndex < currentIndex || tasks.all { it.isFullyCompleted }
                StageProgress(
                    stage = stage,
                    tasks = tasks,
                    isCurrentStage = isCurrentStage,
                    isCompleted = isCompleted
                )
            }
            _allStagesProgress.value = stages
        }
    }

    fun markTaskCompleted(taskId: String) {
        val updated = _allStagesProgress.value.map { stageProgress ->
            val tasks = stageProgress.tasks.map { task ->
                if (task.id == taskId) task.copy(isCompletedByMe = true, isUnlocked = true)
                else task
            }
            stageProgress.copy(
                tasks = tasks,
                isCompleted = tasks.all { it.isFullyCompleted }
            )
        }
        _allStagesProgress.value = updated
    }

    fun isConstellationComplete(stage: RelationshipStage): Boolean {
        return _allStagesProgress.value.firstOrNull { it.stage == stage }?.isCompleted == true
    }

    fun tasksForCurrentStage(): List<StageTask> {
        val stage = _currentStage.value
        return _allStagesProgress.value.firstOrNull { it.stage == stage }?.tasks
            ?: StageTasksData.getTasksForStage(stage)
    }
}

