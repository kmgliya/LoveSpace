package com.example.love.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Locale

private const val COUPLES = "couples"
private const val MOODS = "moods"

/** Сохраняет настроение пользователя за день в Firestore (для отображения партнёру). */
class MoodRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private fun todayKey(): String {
        val c = java.util.Calendar.getInstance()
        return "%04d-%02d-%02d".format(Locale.US, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1, c.get(java.util.Calendar.DAY_OF_MONTH))
    }

    /**
     * Сохранить настроение за сегодня.
     * Структура: couples/{coupleId}/moods/{date} с полем mood_{userId} = имя enum (например GREAT).
     */
    suspend fun setMoodToday(coupleId: String, userId: String, moodName: String): Result<Unit> = runCatching {
        val date = todayKey()
        firestore.collection(COUPLES).document(coupleId).collection(MOODS).document(date)
            .set(mapOf("mood_$userId" to moodName), com.google.firebase.firestore.SetOptions.merge())
            .await()
    }

    /**
     * Получить настроение партнёра за сегодня (если есть).
     * partnerId — uid второго пользователя в паре.
     */
    suspend fun getPartnerMoodToday(coupleId: String, partnerId: String): Result<String?> = runCatching {
        val date = todayKey()
        val doc = firestore.collection(COUPLES).document(coupleId).collection(MOODS).document(date)
            .get()
            .await()
        doc.getString("mood_$partnerId")
    }
}
