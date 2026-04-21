package com.example.love.data.repository

import com.example.love.data.local.AppDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private const val COUPLES_COLLECTION = "couples"

class LeaveCoupleRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /** Покинуть пару: удалить пару в Firestore, обнулить данные в Room. */
    suspend fun leaveCouple(context: android.content.Context, coupleId: String, userId: String) {
        val db = AppDatabase.getInstance(context)
        firestore.collection(COUPLES_COLLECTION).document(coupleId).delete().await()
        db.coupleDao().deleteById(coupleId)
        db.completedTaskDao().deleteByCoupleId(coupleId)
        db.testAnswerDao().deleteByUserId(userId)
        db.userDao().updateCoupleId(userId, null)
    }
}
