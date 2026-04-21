package com.example.love.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.love.data.local.AppDatabase
import com.example.love.data.local.TaskSeeder
import com.example.love.data.model.RelationshipStage
import com.example.love.data.repository.AuthRepository
import com.example.love.data.repository.CoupleRepository
import com.example.love.data.repository.MoodRepository
import com.example.love.data.repository.constellationName
import com.example.love.data.repository.constellationColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class HomeViewModel(
    private val appContext: Context,
    private val authRepository: AuthRepository = AuthRepository(),
    private val coupleRepository: CoupleRepository = CoupleRepository(),
    private val moodRepository: MoodRepository = MoodRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val user = authRepository.currentUser
            if (user == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Пользователь не авторизован.") }
                return@launch
            }

            val db = AppDatabase.getInstance(appContext)
            TaskSeeder.seedIfNeeded(db.taskDao())

            val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull()
            val coupleId = couple?.id
            val inviteCode = couple?.inviteCode
            val hasPartner = couple?.partner2Id != null
            val partnerId = if (user.uid == couple?.partner1Id) couple?.partner2Id else couple?.partner1Id

            val partnerMoodToday = if (coupleId != null && partnerId != null) {
                moodRepository.getPartnerMoodToday(coupleId, partnerId).getOrNull()
            } else null

            val stageName = if (coupleId != null) {
                db.coupleDao().getById(coupleId)?.stage ?: db.userDao().getById(user.uid)?.soloStage
            } else {
                db.userDao().getById(user.uid)?.soloStage
            }
            val stage = stageName?.let { name -> RelationshipStage.entries.find { it.name == name } }

            if (stage == null || coupleId == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        stage = stage,
                        inviteCode = inviteCode,
                        hasPartner = hasPartner,
                        partnerMoodToday = partnerMoodToday,
                        primaryCta = PrimaryCta.TAKE_TEST
                    )
                }
                return@launch
            }

            val tasksForStage = db.taskDao().getByStage(stage.name)
            val completed = db.completedTaskDao().getByCoupleId(coupleId)
            val completedIds = completed.map { it.taskId }.toSet()
            val total = tasksForStage.size
            val done = tasksForStage.count { it.id in completedIds }
            val withinStagePercent = if (total > 0) (done * 100) / total else 0
            val progressToStage4 = progressToStage4(stage, withinStagePercent)
            val todayTask = tasksForStage.firstOrNull { it.id !in completedIds }

            // --- ПУЛЬС ПАРЫ ---
            val lastActivityMs = db.completedTaskDao().getLastCompletedTime(coupleId) ?: 0L
            val daysSinceActivity = if (lastActivityMs > 0) {
                TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastActivityMs).toInt()
            } else 99
            val pulseLevel = calculateCouplePulse(daysSinceActivity, partnerMoodToday != null)

            _uiState.value = HomeUiState(
                isLoading = false,
                stage = stage,
                constellationName = stage.constellationName(),
                constellationColor = stage.constellationColor(),
                inviteCode = inviteCode,
                hasPartner = hasPartner,
                partnerMoodToday = partnerMoodToday,
                totalTasks = total,
                completedTasks = done,
                withinStagePercent = withinStagePercent,
                progressToStage4Percent = progressToStage4,
                motivatingMessage = motivatingMessage(withinStagePercent, stage),
                todayTaskTitle = todayTask?.title,
                todayTaskDescription = todayTask?.description,
                pulseLevel = pulseLevel,
                isPulseLow = pulseLevel < 40,
                daysSinceActivity = daysSinceActivity,
                primaryCta = if (stage != RelationshipStage.HARMONY) PrimaryCta.CONTINUE_PROGRAM else PrimaryCta.TAKE_TEST
            )
        }
    }

    /** Пульс пары 0..100: падает без активности, немного растёт от активности партнёра. */
    private fun calculateCouplePulse(daysInactive: Int, partnerLoggedMood: Boolean): Int {
        var basePulse = when {
            daysInactive == 0 -> 100
            daysInactive == 1 -> 85
            daysInactive == 2 -> 65
            else -> (40 - (daysInactive - 3) * 10).coerceAtLeast(10)
        }
        if (partnerLoggedMood && basePulse < 100) {
            basePulse = (basePulse + 10).coerceAtMost(100)
        }
        return basePulse
    }

    fun saveMood(coupleId: String, userId: String, mood: Mood) {
        viewModelScope.launch {
            moodRepository.setMoodToday(coupleId, userId, mood.name).onSuccess {
                refresh()
            }
        }
    }

    private fun progressToStage4(stage: RelationshipStage, withinStagePercent: Int): Int {
        if (stage == RelationshipStage.FOUNDATION || stage == RelationshipStage.HARMONY) return 100
        val base = when (stage) {
            RelationshipStage.SPARK      -> 0
            RelationshipStage.LANDING    -> 33
            RelationshipStage.TURBULENCE -> 66
            else                         -> 100
        }
        val add = (withinStagePercent / 3.0).toInt().coerceIn(0, 33)
        return (base + add).coerceIn(0, 100)
    }

    private fun motivatingMessage(withinStagePercent: Int, stage: RelationshipStage): String {
        val constellation = stage.constellationName()
        return when {
            withinStagePercent >= 100 ->
                "✦ Созвездие $constellation сложилось — вы готовы к следующему этапу."
            withinStagePercent >= 75 ->
                "✦ $constellation почти собрано — осталось зажечь последние звёзды."
            withinStagePercent >= 50 ->
                "✦ Половина созвездия $constellation светится. Продолжайте!"
            withinStagePercent >= 25 ->
                "✦ Первые звёзды $constellation зажжены. Каждый шаг сближает вас."
            else ->
                "✦ Зажгите первую звезду созвездия $constellation — она уже ждёт."
        }
    }

    data class HomeUiState(
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
        val stage: RelationshipStage? = null,
        val constellationName: String = "",        // "Феникс 🦅"
        val constellationColor: Long = 0xFFFF6B9D, // цвет стадии
        val inviteCode: String? = null,
        val hasPartner: Boolean = true,
        val partnerMoodToday: String? = null,
        val totalTasks: Int = 0,
        val completedTasks: Int = 0,
        val withinStagePercent: Int = 0,
        val progressToStage4Percent: Int = 0,
        val motivatingMessage: String? = null,
        val todayTaskTitle: String? = null,
        val todayTaskDescription: String? = null,
        val pulseLevel: Int = 100,      // 0..100%
        val isPulseLow: Boolean = false,
        val daysSinceActivity: Int = 0,
        val primaryCta: PrimaryCta = PrimaryCta.TAKE_TEST
    )

    enum class PrimaryCta { TAKE_TEST, CONTINUE_PROGRAM }

    class Factory(private val appContext: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(appContext.applicationContext) as T
        }
    }
}